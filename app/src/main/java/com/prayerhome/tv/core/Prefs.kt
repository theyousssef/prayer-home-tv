package com.prayerhome.tv.core

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class TeamRef(val id: String, val name: String, val img: String = "")

data class Location(
    val name: String,
    val lat: Double,
    val lng: Double,
    /** IANA zone id; empty means "follow the TV's timezone". */
    val zone: String = "",
)

/**
 * All user settings, backed by one SharedPreferences file.
 * Every setter bumps [version] so screens observing it can refresh.
 */
class Prefs(context: Context) {
    private val sp: SharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    init {
        // v1.9 dropped the old live-data switcher (it stored a source name and a host). Anything this
        // build no longer knows is swept out once, so an upgraded TV keeps no leftovers.
        val ver = sp.getInt("settingsVersion", 1)
        if (ver < SETTINGS_VERSION) {
            val unknown = sp.all.keys.filter { it !in KEYS }
            if (unknown.isNotEmpty()) sp.edit().apply { unknown.forEach { remove(it) } }.apply()
            // v2.4 replaced 5 themes and made Hijri Lunar Oasis (index 0) the default.
            if (ver < 3) sp.edit().putInt("theme", 0).apply()
            sp.edit().putInt("settingsVersion", SETTINGS_VERSION).apply()
        }
    }

    var themeIndex: Int
        get() = sp.getInt("theme", 0)
        set(v) = edit { putInt("theme", v) }

    var location: Location
        get() = sp.getString("location", null)?.let(::parseLocation) ?: Cities.default
        set(v) = edit {
            putString("location", JSONObject().put("name", v.name).put("lat", v.lat).put("lng", v.lng).put("zone", v.zone).toString())
        }

    var methodId: String
        get() = sp.getString("method", CalcMethod.EGYPT.id)!!
        set(v) = edit { putString("method", v) }

    var hanafiAsr: Boolean
        get() = sp.getBoolean("hanafi", false)
        set(v) = edit { putBoolean("hanafi", v) }

    /** Per-prayer minute adjustments, index = Prayer.ordinal. */
    var offsets: IntArray
        get() = IntArray(6) { sp.getInt("off$it", 0) }
        set(v) = edit { v.forEachIndexed { i, m -> putInt("off$i", m) } }

    var hijriOffset: Int
        get() = sp.getInt("hijriOffset", 0)
        set(v) = edit { putInt("hijriOffset", v) }

    var chimeEnabled: Boolean
        get() = sp.getBoolean("chime", true)
        set(v) = edit { putBoolean("chime", v) }

    /** Minutes before each prayer that the chime sounds; also when the countdown turns red. */
    var chimeMinutes: Int
        get() = sp.getInt("chimeMinutes", 10).let { if (it in CHIME_CHOICES) it else 10 }
        set(v) = edit { putInt("chimeMinutes", v) }

    /** 20..100, a percentage of the TV's current volume. Older builds allowed 10, which reads as 20. */
    var chimeVolume: Int
        get() = sp.getInt("chimeVolume", 100).coerceIn(20, 100)
        set(v) = edit { putInt("chimeVolume", v.coerceIn(20, 100)) }

    var chimeOverApps: Boolean
        get() = sp.getBoolean("chimeOverApps", true)
        set(v) = edit { putBoolean("chimeOverApps", v) }

    /** Prayer names and the Hijri date in English (Latin digits) instead of Arabic. */
    var english: Boolean
        get() = sp.getBoolean("english", false)
        set(v) = edit { putBoolean("english", v) }

    /** Keep the TV's screensaver (Backdrop / TCL gallery) from starting; see [com.prayerhome.tv.core.Screensaver]. */
    var screensaverOff: Boolean
        get() = sp.getBoolean("screensaverOff", true)
        set(v) = edit { putBoolean("screensaverOff", v) }

    /** Kick-off and goal banners for your teams' matches. */
    var matchAlerts: Boolean
        get() = sp.getBoolean("matchAlerts", true)
        set(v) = edit { putBoolean("matchAlerts", v) }

    /** Per-match override of [matchAlerts]: null = follow it. */
    fun matchAlertOverride(id: String): Boolean? =
        overrides().optJSONObject(id)?.let { if (it.has("on")) it.getBoolean("on") else null }

    fun matchAlertsFor(id: String): Boolean = matchAlertOverride(id) ?: matchAlerts

    /** Sets (or with null clears) one match's override. Overrides for matches over 2 days old are dropped. */
    fun setMatchAlertOverride(id: String, kickoffEpoch: Long, on: Boolean?) = edit {
        val o = overrides()
        if (on == null) o.remove(id) else o.put(id, JSONObject().put("on", on).put("k", kickoffEpoch))
        val stale = System.currentTimeMillis() / 1000 - 2 * 86400
        o.keys().asSequence().toList().forEach { k -> if (o.optJSONObject(k)?.optLong("k", 0L)?.let { it < stale } != false) o.remove(k) }
        putString("matchOverrides", o.toString())
    }

    private fun overrides(): JSONObject = runCatching { JSONObject(sp.getString("matchOverrides", "{}")!!) }.getOrDefault(JSONObject())

    var pinnedApps: List<String>
        get() = sp.getString("pinned", null)?.split('|')?.filter { it.isNotEmpty() }
            ?: listOf("com.google.android.youtube.tv", "net.mbc.shahidTV", "com.locflix.tv.debug")
        set(v) = edit { putString("pinned", v.joinToString("|")) }

    var teams: List<TeamRef>
        get() = sp.getString("teams", null)?.let(::parseTeams) ?: DEFAULT_TEAMS
        set(v) = edit {
            val a = JSONArray()
            v.forEach { a.put(JSONObject().put("id", it.id).put("name", it.name).put("img", it.img)) }
            putString("teams", a.toString())
        }

    private inline fun edit(block: SharedPreferences.Editor.() -> Unit) {
        sp.edit().apply(block).apply()
        listeners.forEach { it() }
    }

    private val listeners = mutableListOf<() -> Unit>()
    fun addListener(l: () -> Unit) { listeners += l }
    fun removeListener(l: () -> Unit) { listeners -= l }

    private fun parseLocation(s: String): Location? = runCatching {
        val o = JSONObject(s)
        Location(o.getString("name"), o.getDouble("lat"), o.getDouble("lng"), o.optString("zone"))
    }.getOrNull()

    private fun parseTeams(s: String): List<TeamRef> = runCatching {
        val a = JSONArray(s)
        List(a.length()) { a.getJSONObject(it).let { o -> TeamRef(o.getString("id"), o.getString("name"), o.optString("img")) } }
    }.getOrDefault(DEFAULT_TEAMS)

    companion object {
        val CHIME_CHOICES = listOf(5, 10, 15, 20, 30)

        /** Bumped when a build stops using a setting or migrates defaults, so init runs once on upgrade. */
        private const val SETTINGS_VERSION = 3

        /** Every key this class writes. A key that isn't here is a leftover from an older build. */
        private val KEYS: Set<String> = setOf(
            "theme", "location", "method", "hanafi", "hijriOffset", "chime", "chimeMinutes",
            "chimeVolume", "chimeOverApps", "english", "screensaverOff", "matchAlerts",
            "matchOverrides", "pinned", "teams", "settingsVersion",
        ) + (0..5).map { "off$it" }

        // LiveScore team ids
        val DEFAULT_TEAMS = listOf(
            TeamRef("456", "Zamalek", "enet/80591.png"),
            TeamRef("4009", "Real Madrid", "enet/8633.png"),
            TeamRef("2911", "Barcelona", "enet/8634.png"),
            TeamRef("3340", "Liverpool", "teambadge/liverpool-2024.png"),
            TeamRef("3910", "Paris Saint-Germain", "enet/9847.png"),
            TeamRef("12633", "Manchester City", "enet/8456.png"),
            TeamRef("2773", "Arsenal", "enet/9825.png"),
            TeamRef("2940", "Bayern Munich", "enet/9823.png"),
            TeamRef("2860", "Al Ahly", "enet/101745.png"),
            TeamRef("2881", "Chelsea", "teambadge/chelsea.png"),
            TeamRef("2810", "Manchester United", "enet/10260.png"),
            TeamRef("378", "Trabzonspor", "enet/9752.png"),
            TeamRef("4192", "Pyramids FC", "enet/517894.png"),
            TeamRef("3339", "Tottenham Hotspur", "teambadge/tottenham-hotspur-2024.png"),
            TeamRef("2912", "Atletico Madrid", "teambadge/atletico-madrid-2024.png"),
            TeamRef("2988", "AC Milan", "enet/8564.png"),
            TeamRef("4238", "Juventus", "enet/9885.png"),
            TeamRef("3415", "Inter", "enet/8636.png"),
        )
    }
}

object Cities {
    val all = listOf(
        Location("Giza, Egypt", 30.0131, 31.2089, "Africa/Cairo"),
        Location("Cairo, Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        Location("Alexandria, Egypt", 31.2001, 29.9187, "Africa/Cairo"),
        Location("Mansoura, Egypt", 31.0409, 31.3785, "Africa/Cairo"),
        Location("Tanta, Egypt", 30.7865, 31.0004, "Africa/Cairo"),
        Location("Port Said, Egypt", 31.2653, 32.3019, "Africa/Cairo"),
        Location("Suez, Egypt", 29.9668, 32.5498, "Africa/Cairo"),
        Location("Ismailia, Egypt", 30.5965, 32.2715, "Africa/Cairo"),
        Location("Asyut, Egypt", 27.1783, 31.1859, "Africa/Cairo"),
        Location("Luxor, Egypt", 25.6872, 32.6396, "Africa/Cairo"),
        Location("Aswan, Egypt", 24.0889, 32.8998, "Africa/Cairo"),
        Location("Hurghada, Egypt", 27.2579, 33.8116, "Africa/Cairo"),
        Location("Sharm El Sheikh, Egypt", 27.9158, 34.3300, "Africa/Cairo"),
        Location("Makkah, Saudi Arabia", 21.3891, 39.8579, "Asia/Riyadh"),
        Location("Madinah, Saudi Arabia", 24.5247, 39.5692, "Asia/Riyadh"),
        Location("Riyadh, Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        Location("Dubai, UAE", 25.2048, 55.2708, "Asia/Dubai"),
        Location("Kuwait City, Kuwait", 29.3759, 47.9774, "Asia/Kuwait"),
        Location("Doha, Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        Location("Amman, Jordan", 31.9454, 35.9284, "Asia/Amman"),
        Location("Istanbul, Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        Location("London, UK", 51.5072, -0.1276, "Europe/London"),
    )
    val default = all[0]
}
