package com.prayerhome.tv.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.prayerhome.tv.App
import com.prayerhome.tv.apps.AppEntry
import com.prayerhome.tv.core.ChimeTarget
import com.prayerhome.tv.core.Countdown
import com.prayerhome.tv.core.DateText
import com.prayerhome.tv.core.Prayer
import com.prayerhome.tv.core.PrayerDay
import com.prayerhome.tv.core.PrayerSchedule
import com.prayerhome.tv.football.Match
import com.prayerhome.tv.football.MatchRepo
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

@Immutable
data class ClockView(
    val time: String,       // "1:58"
    val ampm: String,       // "PM"
    val date: String,       // "Saturday, 24 October 2026"
    val hijri: DateText.Hijri,
    val zone: ZoneId,
)

/** One row of the prayer table, with its display state relative to now. */
@Immutable
data class PrayerRow(
    val prayer: Prayer,
    val name: String,       // Arabic, or English when the language setting says so
    val time: String,       // "3:51 PM"
    val timeShort: String,  // "3:51"
    val ampm: String,
    val at: Instant,
    val isNext: Boolean,
    val isPast: Boolean,
)

@Immutable
data class IslamicCycle(
    val start: Instant,
    val end: Instant,
    val prayers: List<PrayerRow>,
)

@Immutable
data class NextView(
    val heading: String,    // "NEXT PRAYER", or what the midnight / sunrise countdown is
    val name: String,       // Arabic or English
    val time: String,       // "3:51 PM"
    val chimeAt: String,    // "3:41 PM": the next chime, which after Isha is the one before midnight, after Fajr before sunrise
    val chimeName: String,  // what that chime announces: the next prayer, sunrise or midnight
    val chimeLead: Int,     // and how many minutes ahead of it
    val leadMinutes: Int,   // the next prayer's red phase (Isha's is longer)
    val groups: List<Pair<String, String>>,
    val urgent: Boolean,
    val short: String,      // "1h 53m"
    /** 0..1 progress from the previous prayer to the next one (used by the sundial / timelines). */
    val progress: Float,
)

/**
 * Everything the home screens show, derived from a single ticking clock.
 * Each value is a derived state, so a screen only recomposes when the *text* it shows changes
 * (the clock once a minute, the countdown once a minute — or every second in the last 10 minutes).
 */
class HomeModel(private val app: App) {
    var now by mutableStateOf(Instant.now())
    private var prefsVersion by mutableIntStateOf(0)

    var allMatches by mutableStateOf<List<Match>>(emptyList())
    var allApps by mutableStateOf<List<AppEntry>>(emptyList())
    var pinnedIds by mutableStateOf(app.prefs.pinnedApps)
    var themeIndex by mutableIntStateOf(app.prefs.themeIndex)
    var scoresStatus by mutableStateOf("")
    /** Prayer names and Hijri date in English. */
    var english by mutableStateOf(app.prefs.english)
        private set
    /** A short themed message shown at the bottom of the screen (e.g. "Quran Reader isn't installed"). */
    var toast by mutableStateOf<String?>(null)

    val location: String get() = app.prefs.location.name
    val methodLabel: String get() = com.prayerhome.tv.core.CalcMethod.byId(app.prefs.methodId).label
    val coordsText: String
        get() = app.prefs.location.let {
            "%.2f°%s %.2f°%s".format(java.util.Locale.ENGLISH, kotlin.math.abs(it.lat), if (it.lat >= 0) "N" else "S", kotlin.math.abs(it.lng), if (it.lng >= 0) "E" else "W")
        }

    init {
        app.prefs.addListener {
            prefsVersion++
            pinnedIds = app.prefs.pinnedApps
            themeIndex = app.prefs.themeIndex
            english = app.prefs.english
        }
    }

    private val minute: Long by derivedStateOf { now.epochSecond / 60 }

    val day: PrayerDay by derivedStateOf {
        prefsVersion
        // recompute every minute: cheap (a few trig calls) and keeps "next" and the date correct across midnight & DST
        minute
        PrayerSchedule.dayAt(app.prefs, now)
    }

    /**
     * Active 24-hour Islamic-midnight-to-Islamic-midnight cycle containing [now].
     * Advances immediately at Islamic midnight (even before 00:00 in winter or after 00:00 in summer)
     * so the solar timeline wraps smoothly to the left without stalling until civil midnight.
     */
    val cycle: IslamicCycle by derivedStateOf {
        prefsVersion
        val d = day
        val en = english
        val mPrev = PrayerSchedule.midnightAfter(app.prefs, d.date.minusDays(1))
        val mToday = PrayerSchedule.midnightAfter(app.prefs, d.date)
        val (cycleDate, start, end) = when {
            !now.isBefore(mToday) -> Triple(d.date.plusDays(1), mToday, PrayerSchedule.midnightAfter(app.prefs, d.date.plusDays(1)))
            now.isBefore(mPrev) -> Triple(d.date.minusDays(1), PrayerSchedule.midnightAfter(app.prefs, d.date.minusDays(2)), mPrev)
            else -> Triple(d.date, mPrev, mToday)
        }
        val slots = if (cycleDate == d.date) d.slots else PrayerSchedule.slotsFor(app.prefs, cycleDate)
        val rows = slots.map { s ->
            PrayerRow(
                prayer = s.prayer,
                name = s.prayer.label(en),
                time = DateText.time(s.at, d.zone),
                timeShort = DateText.timeNoAmPm(s.at, d.zone),
                ampm = DateText.ampm(s.at, d.zone),
                at = s.at,
                isNext = s.at == d.next.at,
                isPast = s.at <= now && s.at != d.next.at,
            )
        }
        IslamicCycle(start, end, rows)
    }

    val clock: ClockView by derivedStateOf {
        prefsVersion
        val z = now.atZone(day.zone)
        ClockView(DateText.clock(z), DateText.ampm(z), DateText.longDate(z), DateText.hijri(z.toLocalDate(), app.prefs.hijriOffset, english), day.zone)
    }

    val seconds: String by derivedStateOf { DateText.seconds(now.atZone(day.zone)) }

    val prayers: List<PrayerRow> by derivedStateOf {
        val d = day
        val en = english
        d.slots.map { s ->
            PrayerRow(
                prayer = s.prayer,
                name = s.prayer.label(en),
                time = DateText.time(s.at, d.zone),
                timeShort = DateText.timeNoAmPm(s.at, d.zone),
                ampm = DateText.ampm(s.at, d.zone),
                at = s.at,
                isNext = s.at == d.next.at,
                isPast = s.at <= now && s.at != d.next.at,
            )
        }
    }

    val next: NextView by derivedStateOf {
        prefsVersion
        val d = day
        // only moves when a chime passes, so once a minute is enough
        val at = Instant.ofEpochSecond(minute * 60)
        val chime = PrayerSchedule.nextChime(app.prefs, at)
        // from Isha until the middle of the night, the countdown is to midnight instead of Fajr;
        // from Fajr until sunrise, to sunrise instead of Dhuhr
        val night = PrayerSchedule.midnightAhead(app.prefs, at)?.takeIf { now < it.second }
        val dawn = PrayerSchedule.sunriseAhead(app.prefs, at)?.takeIf { now < it.second }
        val target = night?.let { ChimeTarget(null, it.second, app.prefs.chimeMinutes) }
            ?: dawn?.let { ChimeTarget(Prayer.SUNRISE, it.second, PrayerSchedule.leadFor(app.prefs, Prayer.SUNRISE)) }
            ?: ChimeTarget(d.next.prayer, d.next.at, PrayerSchedule.leadFor(app.prefs, d.next.prayer))
        val lead = target.leadMinutes
        val cd = Countdown(Duration.between(now, target.at), lead)
        val prev = (night ?: dawn)?.first ?: d.slots.lastOrNull { it.prayer.isPrayer && it.at <= now }?.at ?: d.next.at.minus(Duration.ofHours(9))
        val span = Duration.between(prev, target.at).seconds.coerceAtLeast(1)
        val done = Duration.between(prev, now).seconds
        NextView(
            heading = if (night != null) "ISHA TIME ENDS" else if (dawn != null) "FAJR TIME ENDS" else "NEXT PRAYER",
            name = target.label(english),
            time = DateText.time(target.at, d.zone),
            chimeAt = DateText.time(chime.chimeAt, d.zone),
            chimeName = chime.label(english),
            chimeLead = chime.leadMinutes,
            leadMinutes = lead,
            groups = cd.groups,
            urgent = cd.urgent,
            short = cd.short,
            progress = ((done.toFloat() / span) * 100).toInt() / 100f,
        )
    }

    /** "Chime at 3:41 PM" (AlertLine adds "· 10 min before العصر") or, once inside the window, "Chime played · ...". */
    val alertText: String by derivedStateOf {
        prefsVersion
        val n = next
        if (!app.prefs.chimeEnabled) "Chime off"
        else if (n.urgent) "Chime played · under ${n.leadMinutes} minutes"
        else "Chime at ${n.chimeAt}"
    }

    val homeMatches: List<Match> by derivedStateOf { MatchRepo.closest(allMatches, Instant.ofEpochSecond(minute * 60)) }
    val windowMatches: List<Match> by derivedStateOf { MatchRepo.window(allMatches, Instant.ofEpochSecond(minute * 60)) }

    val pinned: List<AppEntry> by derivedStateOf {
        pinnedIds.mapNotNull { id -> allApps.firstOrNull { it.pkg == id } }
    }

    fun matchTime(m: Match): String = DateText.dayLabel(m.kickoff, day.zone, now) + " · " + DateText.time(m.kickoff, day.zone)
    fun matchTimeOnly(m: Match): String = DateText.time(m.kickoff, day.zone)
    fun matchDay(m: Match): String = DateText.dayLabel(m.kickoff, day.zone, now)
}
