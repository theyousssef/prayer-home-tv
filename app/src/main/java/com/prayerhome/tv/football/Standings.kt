package com.prayerhome.tv.football

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private const val TAG = "Standings"

/** One team's line in a league table (or a cup group table). */
data class TableRow(
    val teamId: String,
    val name: String,
    val short: String,
    val img: String,
    val rank: Int,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDiff: Int,
    val points: Int,
)

/** One table. A stage can hold more than one (a league split into championship / relegation groups). */
data class TableGroup(val name: String, val rows: List<TableRow>)

/** A stage of a competition: the league itself, or one group of a cup's group phase. */
data class TableStage(val id: String, val name: String, val groups: List<TableGroup>) {
    /** "Scottish League Cup: Group A" → "Group A", "Premier League" → "Premier League". */
    val shortName: String get() = name.substringAfterLast(':').trim().ifEmpty { name }
}

/** One knockout tie. Sides are empty ("TBD") until the draw fills them in; byes have one side only. */
data class Tie(
    val id: String,
    val home: Side,
    val away: Side,
    val homeScore: String,
    val awayScore: String,
    val homePens: String,
    val awayPens: String,
    val status: String,
    val statusCode: Int,
    val kickoff: Instant,
    /** 1 = home won, 2 = away won, 0 = not decided (or unknown). */
    val winner: Int,
) {
    val state: MatchState get() = stateOf(status, statusCode)
    val isLive: Boolean get() = state == MatchState.LIVE
    val hasScore: Boolean get() = homeScore.isNotEmpty() && state != MatchState.UPCOMING
    val statusLabel: String get() = statusText(status)

    /** "4–3 pens" when the tie went to a shoot-out. */
    val pens: String get() = if (homePens.isNotEmpty() && awayPens.isNotEmpty()) "$homePens–$awayPens pens" else ""
}

data class BracketRound(val number: Int, val name: String, val ties: List<Tie>)
data class BracketDraw(val name: String, val rounds: List<BracketRound>)
data class Bracket(val draws: List<BracketDraw>)

/** A goal or status change for one live tie. */
data class LiveEvent(val homeScore: String, val awayScore: String, val status: String, val statusCode: Int)

/** What is happening right now in one competition: which teams are on the pitch, and the live ties. */
data class LiveNow(
    /** team id → its live label ("67'", "HT", "45+2'"). */
    val teams: Map<String, String> = emptyMap(),
    /** match id → its live score and status. */
    val events: Map<String, LiveEvent> = emptyMap(),
) {
    val isEmpty: Boolean get() = teams.isEmpty() && events.isEmpty()
}

private const val STAGE_PREFIX = "stage:"
private const val LEAGUE_PREFIX = "league:"

/**
 * What the panel opens for this match: its competition id when the feed has one, otherwise its stage
 * as `stage:{category}/{slug}`, or `league:{name}` for fallback-only competitions.
 */
fun standingsKey(m: Match): String = when {
    m.comp.isNotEmpty() -> m.comp
    m.cat.isNotEmpty() && m.scd.isNotEmpty() -> "$STAGE_PREFIX${m.cat}/${m.scd}"
    m.league.isNotEmpty() -> "$LEAGUE_PREFIX${m.league}"
    else -> ""
}

/** True for a `stage:{category}/{slug}` key, i.e. a competition the feed lists without an id. */
fun isStageKey(key: String): Boolean = key.startsWith(STAGE_PREFIX)

/** True for a `league:{name}` key when LiveScore gave neither a competition id nor a stage slug. */
fun isLeagueKey(key: String): Boolean = key.startsWith(LEAGUE_PREFIX)

/** A stage's siblings share its slug up to the group letter: "…-group-" from "…-group-c". */
private fun groupPrefix(scd: String): String? =
    Regex("^(.*-group-)([a-z])$").find(scd)?.groupValues?.get(1)

private fun splitStage(key: String): Pair<String, String> {
    val rest = key.removePrefix(STAGE_PREFIX)
    val at = rest.indexOf('/')
    return if (at < 0) rest to "" else rest.substring(0, at) to rest.substring(at + 1)
}

/**
 * Everything the standings panel shows for one competition: its table (if it has one), its cup
 * draw (if it has one), and who is playing right now.
 */
data class Competition(
    val id: String,
    val name: String,
    val country: String,
    val tables: List<TableStage> = emptyList(),
    val bracket: Bracket? = null,
    val live: LiveNow = LiveNow(),
) {
    val hasTable: Boolean get() = tables.any { it.groups.any { g -> g.rows.isNotEmpty() } }
    val hasBracket: Boolean get() = bracket?.draws?.any { it.rounds.isNotEmpty() } == true

    /**
     * Merges a 30-second live poll into this snapshot and reports whether a match it was showing
     * as live has since ended (which means the table / draw itself is now out of date).
     */
    fun applyLive(now: LiveNow): Pair<Competition, Boolean> {
        val ended = live.teams.keys.any { it !in now.teams } || live.events.keys.any { it !in now.events }
        if (now == live) return this to ended
        // A tie that was live in the previous poll and is no longer in the feed has finished: show the
        // final whistle with the last score we saw rather than leaving a stuck "80'".
        val finished = live.events.keys - now.events.keys
        val b = bracket?.let { br ->
            br.copy(draws = br.draws.map { d ->
                if (d.rounds.none { r -> r.ties.any { it.id in now.events || it.id in finished } }) d
                else d.copy(rounds = d.rounds.map { r ->
                    r.copy(ties = r.ties.map { t ->
                        val e = now.events[t.id]
                        when {
                            e != null -> t.copy(
                                homeScore = e.homeScore.ifEmpty { t.homeScore },
                                awayScore = e.awayScore.ifEmpty { t.awayScore },
                                status = e.status.ifEmpty { t.status },
                                statusCode = if (e.statusCode != 0) e.statusCode else t.statusCode,
                            )
                            t.id in finished && t.isLive -> t.copy(status = "FT", statusCode = 6)
                            else -> t
                        }
                    })
                })
            })
        }
        return copy(live = now, bracket = b) to ended
    }
}

/**
 * Downloads a competition's standings and draw, keeps the last few in memory and saves a copy on
 * disk for a week, so the panel opens instantly (then refreshes in the background) even after a
 * restart. The week is per competition and restarts every time that competition is opened.
 */
class StandingsRepo(private val context: Context) {
    private class Entry(val data: Competition, val at: Instant)

    private val dir = File(context.filesDir, "standings").apply { mkdirs() }
    private val mem = HashMap<String, Entry>()
    private val mutex = Mutex()
    private var swept = false

    /** What is in memory right now, for an immediate first frame. */
    fun cached(key: String): Competition? = mem[key]?.data

    /**
     * The saved copy of [key] (memory first, then disk), or null when there is none or it is
     * older than [WEEK_MS]. Opening it restarts that week.
     */
    suspend fun loadCached(key: String): Competition? = withContext(Dispatchers.IO) {
        if (key.isEmpty()) return@withContext null
        mem[key]?.data?.let { touch(key); return@withContext it }
        mutex.withLock {
            mem[key]?.data?.let { touch(key); return@withLock it }
            if (!swept) { sweep(); swept = true }
            val f = file(key)
            if (!f.exists()) return@withLock null
            if (System.currentTimeMillis() - f.lastModified() > WEEK_MS) {
                f.delete()
                return@withLock null
            }
            val o = runCatching { JSONObject(f.readText()) }.getOrNull() ?: return@withLock null
            val data = runCatching { readCache(key, o) }.getOrNull()
            if (data == null || (!data.hasTable && !data.hasBracket)) return@withLock null
            mem[key] = Entry(data, Instant.now())
            touch(key)
            data
        }
    }

    /** Downloads the competition now (the panel does this once per open) and saves it for a week. */
    suspend fun refresh(match: Match): Competition = withContext(Dispatchers.IO) {
        val key = standingsKey(match)
        mutex.withLock {
            val got = fetch(key, match)
            save(key, got.table, got.draw, got.espn)
            mem[key] = Entry(got.data, Instant.now())
            if (mem.size > KEEP) mem.entries.minByOrNull { it.value.at }?.let { mem.remove(it.key) }
            got.data
        }
    }

    /** The matches of [key] in play right now; a ~10–30 KB request. */
    suspend fun live(key: String): LiveNow = withContext(Dispatchers.IO) {
        liveOf(LiveScore.liveAll(), key)
    }

    private fun liveOf(all: List<Match>, key: String): LiveNow {
        val matches = all.filter {
            when {
                isStageKey(key) -> inStage(it, key)
                isLeagueKey(key) -> it.league == key.removePrefix(LEAGUE_PREFIX)
                else -> it.comp == key
            }
        }
        val teams = HashMap<String, String>(matches.size * 2)
        val events = HashMap<String, LiveEvent>(matches.size)
        for (m in matches) {
            teams[m.home.id] = m.statusLabel
            teams[m.away.id] = m.statusLabel
            events[m.id] = LiveEvent(m.homeScore, m.awayScore, m.status, m.statusCode)
        }
        return LiveNow(teams, events)
    }

    /** True for a match of the stage the key names — that group, or any of its sibling groups. */
    private fun inStage(m: Match, key: String): Boolean {
        val (cat, scd) = splitStage(key)
        if (m.cat != cat || m.scd.isEmpty()) return false
        val prefix = groupPrefix(scd)
        return if (prefix != null) m.scd.startsWith(prefix) else m.scd == scd
    }

    // ------------------------------------------------------------------ disk cache

    /** A key like `stage:egypt/league-cup-group-a` has to become a plain file name. */
    private fun file(key: String) = File(dir, key.replace(Regex("[^A-Za-z0-9._-]"), "_") + ".json")

    /** Pushes the week out again, so a competition you keep opening never gets swept. */
    private fun touch(key: String) {
        runCatching { file(key).setLastModified(System.currentTimeMillis()) }
    }

    private fun sweep() {
        val now = System.currentTimeMillis()
        dir.listFiles()?.forEach { if (now - it.lastModified() > WEEK_MS) it.delete() }
    }

    private fun save(key: String, table: String?, draw: String?, espn: String?) {
        runCatching {
            val o = JSONObject()
                .put("v", 2)
                .put("at", Instant.now().epochSecond)
                .put("table", table.orEmpty())
                .put("draw", draw.orEmpty())
                .put("espn", espn.orEmpty())
            val f = file(key)
            val tmp = File(dir, f.name.removeSuffix(".json") + ".part")
            tmp.writeText(o.toString())
            tmp.renameTo(f)
        }
    }

    private fun readCache(key: String, o: JSONObject): Competition {
        val table = o.optString("table")
        val draw = o.optString("draw")
        val espn = o.optString("espn")
        var tables = if (table.isNotEmpty()) parseTables(table) else emptyList()
        if (tables.isEmpty() && espn.isNotEmpty()) tables = parseEspnTables(espn, "")
        var bracket = if (draw.isNotEmpty()) parseBracket(draw) else null
        if (tables.isEmpty() && bracket == null && table.isNotEmpty()) {
            bracket = parseEventsBracket(table)
        }
        val (name, country) = names(table)
        return Competition(key, name, country, tables, bracket)
    }

    // ------------------------------------------------------------------ network

    private class Fetched(val data: Competition, val table: String?, val draw: String?, val espn: String? = null)

    private suspend fun fetch(key: String, match: Match): Fetched = when {
        isStageKey(key) -> fetchStage(key, match)
        isLeagueKey(key) -> fetchFallbackOnly(key, match)
        else -> fetchCompetition(key, match)
    }

    /** A competition with an id: its table and its draw, in parallel, with stage & ESPN fallbacks. */
    private suspend fun fetchCompetition(key: String, match: Match): Fetched = coroutineScope {
        val tableBody = async { runCatching { LiveScore.competitionTable(key) } }
        val drawBody = async { runCatching { LiveScore.competitionDraw(key) } }
        val liveAll = async { runCatching { LiveScore.liveAll() }.getOrNull() }
        val t = tableBody.await()
        val d = drawBody.await()
        var table = t.getOrNull()
        var draw = d.getOrNull()
        var espn: String? = null
        var tables = table?.let { b -> runCatching { parseTables(b) }.getOrDefault(emptyList()) } ?: emptyList()
        var bracket = draw?.let { b -> runCatching { parseBracket(b) }.getOrNull() }

        // Cross-fallback inside LiveScore: stage draw or stage endpoint when competition endpoints are empty.
        if (tables.isEmpty() && bracket == null && match.stage.isNotEmpty()) {
            val sd = runCatching { LiveScore.stageDraw(match.stage) }.getOrNull()
            val sb = sd?.let { runCatching { parseBracket(it) }.getOrNull() }
            if (sb != null) { draw = sd; bracket = sb }
        }
        if (tables.isEmpty() && bracket == null && match.cat.isNotEmpty() && match.scd.isNotEmpty()) {
            val bodies = runCatching { stageBodies(match.cat, match.scd) }.getOrDefault(emptyList())
            if (bodies.isNotEmpty()) {
                val merged = mergeBodies(bodies)
                val stTables = runCatching { parseTables(merged) }.getOrDefault(emptyList())
                if (stTables.isNotEmpty()) {
                    table = merged
                    tables = stTables
                } else {
                    val sid = stageIdForDraw(merged, match.stage)
                    val sd = if (sid.isNotEmpty()) runCatching { LiveScore.stageDraw(sid) }.getOrNull() else null
                    val sb = sd?.let { runCatching { parseBracket(it) }.getOrNull() }
                    if (sb != null) {
                        table = merged; draw = sd; bracket = sb
                    } else {
                        val evBracket = runCatching { parseEventsBracket(merged) }.getOrNull()
                        if (evBracket != null) { table = merged; bracket = evBracket }
                    }
                }
            }
        }

        // External fallback: ESPN public standings when LiveScore has neither table nor bracket.
        if (tables.isEmpty() && bracket == null) {
            val espnRes = fetchEspnFallback(match)
            if (espnRes != null) {
                espn = espnRes.first
                tables = espnRes.second
            }
        }

        // A competition that answers "nothing" is fine (LiveScore does that for some cups); one that
        // failed while yielding nothing at all is an error the panel can offer to retry.
        if (tables.isEmpty() && bracket == null) {
            (t.exceptionOrNull() ?: d.exceptionOrNull())?.let { throw it }
        }
        val (name, country) = names(table)
        val live = liveAll.await()?.let { liveOf(it, key) } ?: LiveNow()
        Log.i(TAG, "competition $key: ${tables.size} stages, ${bracket?.draws?.size ?: 0} draws, espn=${espn != null}, ${live.teams.size / 2} live teams")
        Fetched(Competition(key, name.ifEmpty { match.league }, country, tables, bracket, live), table, draw, espn)
    }

    /**
     * A competition the feed lists with no id: its table is the stage's own, reached by category and
     * slug. Also checks `/stage/{Sid}/draw` for knockout cups (e.g. Egypt Cup), synthesizes a
     * bracket from stage events when no draw endpoint exists (e.g. Super Cups), and falls back to
     * ESPN standings when LiveScore has neither.
     */
    private suspend fun fetchStage(key: String, match: Match): Fetched = coroutineScope {
        val (cat, scd) = splitStage(key)
        val bodies = stageBodies(cat, scd)
        // One body for the cache as well, so the saved copy re-parses into the same stages.
        val table = if (bodies.isEmpty()) null else mergeBodies(bodies)
        var tables = table?.let { b -> runCatching { parseTables(b) }.getOrDefault(emptyList()) } ?: emptyList()

        // Try LiveScore's stage draw endpoint (e.g. /stage/26727/draw for Egypt Cup).
        val sid = stageIdForDraw(table, match.stage)
        val draw = if (sid.isNotEmpty()) runCatching { LiveScore.stageDraw(sid) }.getOrNull() else null
        var bracket = draw?.let { b -> runCatching { parseBracket(b) }.getOrNull() }

        // If no table and no official draw, synthesize a bracket from the stage's Events (e.g. Super Cups).
        if (tables.isEmpty() && bracket == null && table != null) {
            bracket = runCatching { parseEventsBracket(table) }.getOrNull()
        }

        // External fallback: ESPN public standings.
        var espn: String? = null
        if (tables.isEmpty() && bracket == null) {
            val espnRes = fetchEspnFallback(match)
            if (espnRes != null) {
                espn = espnRes.first
                tables = espnRes.second
            }
        }

        val liveAll = async { runCatching { LiveScore.liveAll() }.getOrNull() }
        val (name, country) = names(table)
        val live = liveAll.await()?.let { liveOf(it, key) } ?: LiveNow()
        Log.i(
            TAG,
            "stage $key: ${tables.sumOf { it.groups.size }} groups, ${bracket?.draws?.size ?: 0} draws, " +
                "espn=${espn != null}, from ${bodies.size} stages, ${live.teams.size / 2} live teams",
        )
        Fetched(Competition(key, name.ifEmpty { match.league }, country, tables, bracket, live), table, draw, espn)
    }

    /** Fallback-only fetch when LiveScore provided neither a competition id nor a stage slug. */
    private suspend fun fetchFallbackOnly(key: String, match: Match): Fetched = coroutineScope {
        val espnRes = fetchEspnFallback(match)
        val liveAll = async { runCatching { LiveScore.liveAll() }.getOrNull() }
        val live = liveAll.await()?.let { liveOf(it, key) } ?: LiveNow()
        Fetched(
            Competition(key, match.league, "", espnRes?.second ?: emptyList(), null, live),
            table = null,
            draw = null,
            espn = espnRes?.first,
        )
    }

    /** Picks the best stage id to query `/stage/{Sid}/draw` (preferring a stage with `hasDraw=true`). */
    private fun stageIdForDraw(table: String?, fallbackStageId: String): String {
        if (!table.isNullOrEmpty()) {
            val stages = runCatching { JSONObject(table).optJSONArray("Stages") }.getOrNull()
            if (stages != null) {
                var firstSid = ""
                for (i in 0 until stages.length()) {
                    val s = stages.optJSONObject(i) ?: continue
                    val sid = s.optString("Sid")
                    if (sid.isNotEmpty() && firstSid.isEmpty()) firstSid = sid
                    if (s.optBoolean("hasDraw") && sid.isNotEmpty()) return sid
                }
                if (firstSid.isNotEmpty()) return firstSid
            }
        }
        return fallbackStageId
    }

    /** The stage's body, or — for a group stage — every group of it, in order, up to the first gap. */
    private suspend fun stageBodies(cat: String, scd: String): List<String> = coroutineScope {
        val prefix = groupPrefix(scd)
        if (prefix == null) {
            listOfNotNull(async { LiveScore.stageTable(cat, scd) }.await())
        } else {
            val bodies = ('a'..'h').map { letter -> async { LiveScore.stageTable(cat, prefix + letter) } }.awaitAll()
            bodies.takeWhile { it != null }.filterNotNull()
        }
    }

    /** Several stage bodies as one, so [parseTables] reads them as the stages of a single competition. */
    private fun mergeBodies(bodies: List<String>): String {
        val stages = JSONArray()
        bodies.forEach { body ->
            val a = runCatching { JSONObject(body).optJSONArray("Stages") }.getOrNull() ?: return@forEach
            for (i in 0 until a.length()) stages.put(a.getJSONObject(i))
        }
        return JSONObject().put("Stages", stages).toString()
    }

    private fun names(table: String?): Pair<String, String> {
        if (table.isNullOrEmpty()) return "" to ""
        return runCatching {
            val stage = JSONObject(table).optJSONArray("Stages")?.optJSONObject(0)
            // A competition's body names it; a stage's body only carries its own name and country.
            val name = stage?.optString("CompN").orEmpty().ifEmpty { stage?.optString("Snm").orEmpty().substringBefore(':').trim() }
            val country = stage?.optString("CompD").orEmpty().ifEmpty { stage?.optString("Cnm").orEmpty() }
            name to country
        }.getOrDefault("" to "")
    }

    private fun parseTables(body: String): List<TableStage> {
        val out = ArrayList<TableStage>()
        val stages = JSONObject(body).optJSONArray("Stages") ?: return out
        for (i in 0 until stages.length()) {
            val s = stages.getJSONObject(i)
            val l = s.optJSONObject("LeagueTable")?.optJSONArray("L") ?: continue
            val groups = ArrayList<TableGroup>()
            for (j in 0 until l.length()) {
                val item = l.getJSONObject(j)
                val tables = item.optJSONArray("Tables") ?: continue
                // 1 = overall, 2 = home, 3 = away; the overall one is the interesting one.
                var pick: JSONObject? = null
                for (k in 0 until tables.length()) {
                    val t = tables.getJSONObject(k)
                    if (t.optInt("LTT", 0) == 1) { pick = t; break }
                }
                if (pick == null && tables.length() > 0) pick = tables.getJSONObject(0)
                val rows = pick?.optJSONArray("team")?.let { teamRows(it) } ?: emptyList()
                if (rows.isNotEmpty()) {
                    val stageName = s.optString("Snm").ifEmpty { s.optString("CompN") }
                    val name = if (l.length() > 1) "${stageName.ifEmpty { "Table" }} ${j + 1}" else stageName
                    groups += TableGroup(name, rows)
                }
            }
            if (groups.isNotEmpty()) {
                out += TableStage(s.optString("Sid"), s.optString("Snm").ifEmpty { s.optString("CompN") }, groups)
            }
        }
        return mergeGroups(out)
    }

    /**
     * LiveScore gives some group phases one stage per group ("Group A", "Group B"...). Merge those into
     * one table so a World Cup's twelve groups are one scroll instead of twelve tabs. Split seasons
     * (a championship round and a relegation round) keep their stage picker.
     */
    private fun mergeGroups(stages: List<TableStage>): List<TableStage> {
        if (stages.size < 2) return stages
        if (stages.any { it.groups.size != 1 }) return stages
        if (stages.any { !it.shortName.startsWith("Group ", ignoreCase = true) }) return stages
        val groups = stages.mapIndexed { i, st -> st.groups[0].copy(name = stages[i].shortName) }
        val title = stages.first().name.substringBefore(':').trim().ifEmpty { "Groups" }
        return listOf(TableStage(stages.first().id, title, groups))
    }

    private fun teamRows(a: JSONArray): List<TableRow> {
        val rows = ArrayList<TableRow>(a.length())
        for (i in 0 until a.length()) {
            val t = a.getJSONObject(i)
            val won = t.optInt("win")
            val drawn = t.optInt("drw")
            val lost = t.optInt("lst")
            rows += TableRow(
                teamId = t.optString("Tid"),
                name = t.optString("Tnm"),
                short = t.optString("Snm"),
                img = t.optString("Img"),
                rank = t.optInt("rnk", i + 1),
                played = t.optInt("pld", won + drawn + lost),
                won = won,
                drawn = drawn,
                lost = lost,
                goalsFor = t.optInt("gf"),
                goalsAgainst = t.optInt("ga"),
                goalDiff = t.optInt("gd"),
                points = t.optInt("pts"),
            )
        }
        return rows
    }

    private fun parseBracket(body: String): Bracket? {
        val draws = JSONObject(body).optJSONArray("Draws") ?: return null
        val out = ArrayList<BracketDraw>()
        for (i in 0 until draws.length()) {
            val d = draws.getJSONObject(i)
            val rounds = ArrayList<BracketRound>()
            val rs = d.optJSONArray("Draw") ?: continue
            for (j in 0 until rs.length()) {
                val r = rs.getJSONObject(j)
                val evs = r.optJSONArray("Events") ?: continue
                val ties = ArrayList<Tie>(evs.length())
                for (k in 0 until evs.length()) {
                    val e = evs.getJSONObject(k)
                    val home = side(e.optJSONArray("T1"))
                    val away = side(e.optJSONArray("T2"))
                    val hs = e.optString("Tr1")
                    val as_ = e.optString("Tr2")
                    val hp = e.optString("Trp1")
                    val ap = e.optString("Trp2")
                    val code = e.optInt("Esid")
                    val status = e.optString("Eps")
                    ties += Tie(
                        id = e.optString("Eid"),
                        home = home,
                        away = away,
                        homeScore = hs,
                        awayScore = as_,
                        homePens = hp,
                        awayPens = ap,
                        status = status,
                        statusCode = code,
                        kickoff = kickoff(e.optLong("Esd", 0L)),
                        winner = winnerOf(e.optInt("Ewt"), hs, as_, hp, ap, status, code),
                    )
                }
                if (ties.isNotEmpty()) rounds += BracketRound(r.optInt("Rnd"), r.optString("RndTx"), ties)
            }
            if (rounds.isNotEmpty()) out += BracketDraw(d.optString("Nm"), rounds)
        }
        return if (out.isEmpty()) null else Bracket(out)
    }

    private fun side(a: JSONArray?): Side {
        val o = a?.optJSONObject(0) ?: return Side("", "TBD", "", "")
        return Side(o.optString("ID"), o.optString("Nm").ifEmpty { "TBD" }, o.optString("Abr"), o.optString("Img"))
    }

    private val ESD = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")

    private fun kickoff(esd: Long): Instant =
        if (esd <= 0) Instant.EPOCH else runCatching {
            LocalDateTime.parse(esd.toString(), ESD).toInstant(ZoneOffset.UTC)
        }.getOrDefault(Instant.EPOCH)

    private fun winnerOf(ewt: Int, hs: String, as_: String, hp: String, ap: String, status: String, code: Int): Int {
        if (ewt == 1 || ewt == 2) return ewt
        if (stateOf(status, code) != MatchState.FINISHED) return 0
        val hPens = hp.toIntOrNull()
        val aPens = ap.toIntOrNull()
        if (hPens != null && aPens != null && hPens != aPens) return if (hPens > aPens) 1 else 2
        val h = hs.toIntOrNull()
        val a = as_.toIntOrNull()
        return if (h != null && a != null && h != a) (if (h > a) 1 else 2) else 0
    }

    /**
     * Synthesizes a knockout bracket from a stage's `Events` when LiveScore has neither a league
     * table nor a `/draw` endpoint (e.g. Super Cups and smaller national cups).
     */
    private fun parseEventsBracket(body: String): Bracket? {
        val stages = JSONObject(body).optJSONArray("Stages") ?: return null
        val draws = ArrayList<BracketDraw>()
        for (i in 0 until stages.length()) {
            val s = stages.getJSONObject(i)
            val evs = s.optJSONArray("Events") ?: continue
            if (evs.length() == 0) continue
            val grouped = LinkedHashMap<String, MutableList<Tie>>()
            for (k in 0 until evs.length()) {
                val e = evs.getJSONObject(k)
                val hs = e.optString("Tr1")
                val as_ = e.optString("Tr2")
                val hp = e.optString("Trp1")
                val ap = e.optString("Trp2")
                val code = e.optInt("Esid")
                val status = e.optString("Eps")
                val tie = Tie(
                    id = e.optString("Eid"),
                    home = side(e.optJSONArray("T1")),
                    away = side(e.optJSONArray("T2")),
                    homeScore = hs,
                    awayScore = as_,
                    homePens = hp,
                    awayPens = ap,
                    status = status,
                    statusCode = code,
                    kickoff = kickoff(e.optLong("Esd", 0L)),
                    winner = winnerOf(e.optInt("Ewt"), hs, as_, hp, ap, status, code),
                )
                val roundName = normalizeRoundName(e.optString("ErnInf").ifEmpty { e.optString("Ernm") })
                grouped.getOrPut(roundName) { ArrayList() }.add(tie)
            }
            if (grouped.isEmpty()) continue
            val ordered = grouped.entries.sortedWith(
                compareBy<Map.Entry<String, MutableList<Tie>>> { roundOrder(it.key) }
                    .thenBy { entry -> entry.value.minOfOrNull { it.kickoff } ?: Instant.MAX },
            )
            val rounds = ordered.mapIndexed { idx, (rName, ties) ->
                BracketRound(idx + 1, rName, ties.sortedBy { it.kickoff })
            }
            val drawName = s.optString("Snm").ifEmpty { s.optString("CompN") }.ifEmpty { "Knockout" }
            draws += BracketDraw(drawName, rounds)
        }
        return if (draws.isEmpty()) null else Bracket(draws)
    }

    private fun normalizeRoundName(raw: String): String = when (raw.trim().lowercase()) {
        "" -> "Knockout"
        "1/64" -> "Round of 128"
        "1/32" -> "Round of 64"
        "1/16" -> "Round of 32"
        "1/8" -> "Round of 16"
        "1/4", "qf", "quarter-final", "quarter finals" -> "Quarter-finals"
        "1/2", "sf", "semi-final", "semi finals", "semifinals" -> "Semi-finals"
        "3rd", "3rd place", "third place" -> "3rd Place"
        "final" -> "Final"
        else -> raw.trim()
    }

    private fun roundOrder(name: String): Int = when (name.lowercase()) {
        "round of 128" -> 1
        "round of 64" -> 2
        "round of 32" -> 3
        "round of 16" -> 4
        "quarter-finals" -> 5
        "semi-finals" -> 6
        "3rd place" -> 7
        "final" -> 8
        else -> 50
    }

    // ------------------------------------------------------------------ ESPN fallback

    /** Public no-key ESPN soccer standings fallback when LiveScore returns no table or draw. */
    private fun fetchEspnFallback(match: Match): Pair<String, List<TableStage>>? {
        val slug = espnSlugFor(match) ?: return null
        val r = Http.get("https://site.api.espn.com/apis/v2/sports/soccer/$slug/standings", json = true, label = "espn $slug")
        if (!r.ok || r.body.isNullOrEmpty()) return null
        val tables = runCatching { parseEspnTables(r.body, match.league) }.getOrDefault(emptyList())
        return if (tables.isEmpty()) null else r.body to tables
    }

    private fun espnSlugFor(m: Match): String? {
        val c = m.cat.lowercase()
        val l = m.league.lowercase()
        val s = m.scd.lowercase()
        return when {
            l.contains("caf champions") || s.contains("caf-champions") -> "caf.champions"
            l.contains("confederation cup") || s.contains("confederation-cup") -> "caf.confed"
            l.contains("africa cup of nations") || l.contains("afcon") || s.contains("africa-cup") -> "caf.nations"
            l.contains("champions league") || s.contains("champions-league") -> "uefa.champions"
            l.contains("europa league") || s.contains("europa-league") -> "uefa.europa"
            l.contains("conference league") || s.contains("conference-league") -> "uefa.europa.conf"
            l.contains("club world") || s.contains("club-world") -> "fifa.cwc"
            l.contains("world cup") || s.contains("world-cup") -> "fifa.world"
            c == "england" && (l.contains("premier") || s.contains("premier-league")) -> "eng.1"
            c == "spain" && (l.contains("laliga") || l.contains("la liga") || s.contains("laliga")) -> "esp.1"
            c == "italy" && (l.contains("serie a") || s.contains("serie-a")) -> "ita.1"
            c == "germany" && (l.contains("bundesliga") || s.contains("bundesliga")) -> "ger.1"
            c == "france" && (l.contains("ligue 1") || s.contains("ligue-1")) -> "fra.1"
            (c == "saudi-arabia" || l.contains("saudi")) && (l.contains("pro league") || l.contains("roshn") || s.contains("pro-league")) -> "ksa.1"
            (c == "turkey" || c == "turkiye") && (l.contains("super lig") || l.contains("süper lig") || s.contains("super-lig")) -> "tur.1"
            c == "portugal" && (l.contains("primeira") || l.contains("liga portugal") || s.contains("primeira")) -> "por.1"
            c == "netherlands" && (l.contains("eredivisie") || s.contains("eredivisie")) -> "ned.1"
            c == "belgium" && (l.contains("pro league") || s.contains("pro-league")) -> "bel.1"
            c == "scotland" && (l.contains("premiership") || s.contains("premiership")) -> "sco.1"
            (c == "usa" || l.contains("mls")) -> "usa.1"
            c == "brazil" && l.contains("serie a") -> "bra.1"
            c == "argentina" && l.contains("liga") -> "arg.1"
            else -> null
        }
    }

    private fun parseEspnTables(body: String, fallbackName: String): List<TableStage> {
        val root = JSONObject(body)
        val compName = root.optString("name").ifEmpty { fallbackName.ifEmpty { "Standings" } }
        val children = root.optJSONArray("children") ?: return emptyList()
        val groups = ArrayList<TableGroup>()
        for (i in 0 until children.length()) {
            val child = children.optJSONObject(i) ?: continue
            val entries = child.optJSONObject("standings")?.optJSONArray("entries") ?: continue
            if (entries.length() == 0) continue
            val rows = ArrayList<TableRow>(entries.length())
            for (j in 0 until entries.length()) {
                val entry = entries.optJSONObject(j) ?: continue
                val team = entry.optJSONObject("team") ?: continue
                val statsArr = entry.optJSONArray("stats") ?: JSONArray()
                val stats = HashMap<String, Int>()
                for (k in 0 until statsArr.length()) {
                    val st = statsArr.optJSONObject(k) ?: continue
                    val n = st.optString("name")
                    if (n.isNotEmpty() && !st.isNull("value")) stats[n] = st.optDouble("value", 0.0).toInt()
                }
                val won = stats["wins"] ?: 0
                val drawn = stats["ties"] ?: 0
                val lost = stats["losses"] ?: 0
                val logo = team.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
                rows += TableRow(
                    teamId = "espn:${team.optString("id")}",
                    name = team.optString("displayName").ifEmpty { team.optString("name") },
                    short = team.optString("abbreviation"),
                    img = logo,
                    rank = stats["rank"] ?: (j + 1),
                    played = stats["gamesPlayed"] ?: (won + drawn + lost),
                    won = won,
                    drawn = drawn,
                    lost = lost,
                    goalsFor = stats["pointsFor"] ?: 0,
                    goalsAgainst = stats["pointsAgainst"] ?: 0,
                    goalDiff = stats["pointDifferential"] ?: ((stats["pointsFor"] ?: 0) - (stats["pointsAgainst"] ?: 0)),
                    points = stats["points"] ?: 0,
                )
            }
            if (rows.isNotEmpty()) {
                val rawName = child.optString("name").ifEmpty { compName }
                val cleanName = rawName.substringAfterLast(" - ").trim().ifEmpty { rawName }
                groups += TableGroup(cleanName, rows.sortedBy { it.rank })
            }
        }
        return if (groups.isEmpty()) emptyList() else listOf(TableStage("espn", compName, groups))
    }

    companion object {
        /** How long a competition's saved table / draw lives after it was last opened. */
        private const val WEEK_MS = 7L * 24 * 3600 * 1000

        /** How many competitions' tables / draws stay in memory as well. */
        private const val KEEP = 3
    }
}
