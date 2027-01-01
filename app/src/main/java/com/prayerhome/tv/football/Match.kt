package com.prayerhome.tv.football

import java.time.Instant

data class Side(val id: String, val name: String, val short: String, val img: String) {
    /**
     * livescore.com's own badge host. It serves both "enet/…" and the newer "teambadge/…" images
     * (Chelsea, Liverpool, Spurs…); the older lsm-static host only has the enet ones.
     */
    val logoUrl get() = when {
        img.isEmpty() -> ""
        img.startsWith("http://") || img.startsWith("https://") -> img
        else -> "https://storage.lsmedia1.com/images/team/medium/$img"
    }
    val logoUrlOld get() = when {
        img.isEmpty() || img.startsWith("http://") || img.startsWith("https://") -> ""
        else -> "https://lsm-static-prod.livescore.com/medium/$img"
    }
}

enum class MatchState { UPCOMING, LIVE, FINISHED, OFF }

/** LiveScore's status text and numeric status code → the state shown on screen. */
fun stateOf(status: String, statusCode: Int): MatchState = when {
    status.endsWith("'") || status == "HT" || statusCode in LIVE_CODES -> MatchState.LIVE
    status == "NS" || statusCode == 1 -> MatchState.UPCOMING
    status == "FT" || status == "AET" || status == "AP" || statusCode in DONE_CODES -> MatchState.FINISHED
    else -> MatchState.OFF
}

/** "67'", "HT", "FT", "Postponed" ... */
fun statusText(status: String): String = when (status) {
    "Postp." -> "Postponed"
    "Canc." -> "Cancelled"
    "Aband." -> "Abandoned"
    "AP" -> "FT (pens)"
    "Int." -> "Interrupted"
    else -> status
}

// 2 = 1st half, 3 = 2nd half, 4/7/8/9 = extra time & penalties, 10 = half time, 12 = interrupted
private val LIVE_CODES = setOf(2, 3, 4, 7, 8, 9, 10, 12)
private val DONE_CODES = setOf(6, 11, 13, 91)

data class Match(
    val id: String,
    val kickoff: Instant,
    val home: Side,
    val away: Side,
    val homeScore: String,
    val awayScore: String,
    /** LiveScore's status text: "NS", "67'", "45+2'", "HT", "FT", "AET", "AP", "Postp." ... */
    val status: String,
    val statusCode: Int,
    /** Ready-to-show competition name, e.g. "LaLiga", "Egypt Premier League", "CAF Champions League". */
    val league: String,
    /** LiveScore competition id ("65" for the Premier League), for the standings panel. Empty on old caches. */
    val comp: String = "",
    /** The stage's LiveScore id (a league's group or a cup's round), so the panel opens on the right one. */
    val stage: String = "",
    /** LiveScore's category slug ("spain", "england", "africa"...), used to find the match's own page. */
    val cat: String = "",
    /**
     * The stage's slug ("league-cup-group-a"). Some competitions are listed without a competition id,
     * and their table can only be found by category + stage slug; see [standingsKey].
     */
    val scd: String = "",
    /** Competition crest filename from LiveScore's stage `badgeUrl`, e.g. "2023-italian-super-cup.png". */
    val badge: String = "",
) {
    val state: MatchState get() = stateOf(status, statusCode)

    val isLive get() = state == MatchState.LIVE
    val hasScore get() = homeScore.isNotEmpty() && (state == MatchState.LIVE || state == MatchState.FINISHED)

    /** "67'", "HT", "FT", "Postponed" ... */
    val statusLabel: String get() = statusText(status)

    /** Bundled official competition crest in `assets/leagues/`, matched from country/slug/league name. */
    val leagueAsset: String get() {
        val c = cat.lowercase()
        val l = league.lowercase()
        val s = scd.lowercase()
        return when {
            // Egypt
            c == "egypt" || l.contains("egypt") -> when {
                l.contains("super") || s.contains("super") -> "egy_super.png"
                l.contains("league cup") || l.contains("rabta") || l.contains("capital") || s.contains("league-cup") || s.contains("capital") -> "egy_rabta.png"
                l.contains("cup") || s.contains("cup") -> "egy_cup.png"
                else -> "egy_league.png"
            }
            // CAF / Africa
            l.contains("caf") || c == "africa" || c == "caf" -> when {
                l.contains("confederation") || s.contains("confederation") -> "caf_cc.png"
                l.contains("super") || s.contains("super") -> "caf_super.png"
                l.contains("nations") || l.contains("afcon") || s.contains("nations") -> "afcon.png"
                else -> "caf_cl.png"
            }
            // UEFA
            l.contains("champions league") || s.contains("champions-league") -> "ucl.png"
            l.contains("europa league") || s.contains("europa-league") -> "uel.png"
            l.contains("conference league") || s.contains("conference-league") -> "uecl.png"
            l.contains("uefa super") || s.contains("uefa-super") -> "uefa_super.png"
            // FIFA
            l.contains("club world") || s.contains("club-world") -> "fifa_cwc.png"
            l.contains("world cup") || s.contains("world-cup") -> "fifa_wc.png"
            // England
            c == "england" -> when {
                l.contains("fa cup") || s.contains("fa-cup") -> "eng_fa.png"
                l.contains("efl") || l.contains("carabao") || l.contains("league cup") || s.contains("efl-cup") || s.contains("league-cup") -> "eng_efl.png"
                l.contains("community") || l.contains("shield") || s.contains("community") -> "eng_shield.png"
                l.contains("premier") || s.contains("premier-league") -> "eng_pl.png"
                else -> ""
            }
            // Spain
            c == "spain" -> when {
                l.contains("copa del rey") || s.contains("copa-del-rey") -> "esp_cdr.png"
                l.contains("super") || s.contains("super") -> "esp_super.png"
                l.contains("laliga") || l.contains("la liga") || s.contains("laliga") -> "esp_laliga.png"
                else -> ""
            }
            // Italy
            c == "italy" -> when {
                l.contains("super") || s.contains("super") -> "ita_super.png"
                l.contains("coppa") || s.contains("coppa") -> "ita_coppa.png"
                l.contains("serie a") || s.contains("serie-a") -> "ita_sa.png"
                else -> ""
            }
            // Germany
            c == "germany" -> when {
                l.contains("super") || s.contains("super") -> "ger_super.png"
                l.contains("pokal") || l.contains("cup") || s.contains("pokal") -> "ger_pokal.png"
                l.contains("bundesliga") || s.contains("bundesliga") -> "ger_buli.png"
                else -> ""
            }
            // France
            c == "france" -> when {
                l.contains("troph") || l.contains("super") || s.contains("trophee") || s.contains("super") -> "fra_super.png"
                l.contains("coupe") || l.contains("cup") || s.contains("coupe") -> "fra_cdf.png"
                l.contains("ligue 1") || s.contains("ligue-1") -> "fra_l1.png"
                else -> ""
            }
            // Turkey
            c == "turkey" || c == "turkiye" -> when {
                l.contains("super cup") || l.contains("süper kupa") || s.contains("super-cup") -> "tur_super.png"
                l.contains("cup") || l.contains("kupas") || s.contains("cup") -> "tur_cup.png"
                l.contains("super lig") || l.contains("süper lig") || s.contains("super-lig") -> "tur_sl.png"
                else -> ""
            }
            else -> ""
        }
    }

    val leagueLogoUrl get() = if (badge.isEmpty()) "" else "https://storage.lsmedia1.com/images/competition/medium/$badge"
    val leagueFlagUrl get() = if (cat.isEmpty()) "" else "https://static.livescore.com/i2/fh/$cat.jpg"
    val leagueLogoKey get() = when {
        leagueAsset.isNotEmpty() -> "asset_$leagueAsset"
        badge.isNotEmpty() -> "comp_$badge"
        cat.isNotEmpty() -> "flag_$cat.jpg"
        else -> ""
    }
}
