package com.prayerhome.tv.ui.themes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prayerhome.tv.core.DateText
import com.prayerhome.tv.football.Match
import com.prayerhome.tv.football.MatchState
import com.prayerhome.tv.ui.AppArt
import com.prayerhome.tv.ui.Ar
import com.prayerhome.tv.ui.Dot
import com.prayerhome.tv.ui.Focusable
import com.prayerhome.tv.ui.Fonts
import com.prayerhome.tv.ui.HomeModel
import com.prayerhome.tv.ui.HomeTheme
import com.prayerhome.tv.ui.Ico
import com.prayerhome.tv.ui.Icon
import com.prayerhome.tv.ui.Nav
import com.prayerhome.tv.ui.PageStyle
import com.prayerhome.tv.ui.T
import com.prayerhome.tv.ui.box
import com.prayerhome.tv.ui.dashed
import com.prayerhome.tv.ui.hex
import java.time.Duration
import java.time.Instant

private data class AlUlaPalette(
    val bg: Color,
    val card: Color,
    val cardHi: Color,
    val line: Color,
    val pillar: Color,
    val pillarBorder: Color,
    val pillarUrgent: Color,
    val pillarText: Color,
    val pillarMuted: Color,
    val pillarSub: Color,
    val accent: Color,
    val accentLight: Color,
    val ink: Color,
    val muted: Color,
    val past: Color,
    val track: Color,
    val drop: Color,
    val dash: Color,
    val red: Color,
    val redBg: Color,
    val focusBg: Color,
    val focusText: Color,
    val focusRing: Color,
)

private val ALULA_PALETTE = AlUlaPalette(
    bg = hex(0xEFE8DD),
    card = hex(0xFAF7F2),
    cardHi = hex(0xEDE1D0),
    line = hex(0xD8CBB8),
    pillar = hex(0x241C16),
    pillarBorder = Color.Transparent,
    pillarUrgent = hex(0x6E1418),
    pillarText = hex(0xFAF7F2),
    pillarMuted = hex(0xCBBBA8),
    pillarSub = hex(0xA89989),
    accent = hex(0xC46E3B),
    accentLight = hex(0xE8A87C),
    ink = hex(0x231B15),
    muted = hex(0x7D6E60),
    past = hex(0x9C8F80),
    track = hex(0xCBBBA6),
    drop = hex(0xC4B4A0),
    dash = hex(0xB5A694),
    red = hex(0xC62828),
    redBg = hex(0xF6D9D5),
    focusBg = hex(0x241C16),
    focusText = hex(0xFAF7F2),
    focusRing = hex(0xC46E3B),
)

private val OBSIDIAN_GOLD_PALETTE = AlUlaPalette(
    bg = hex(0x0F1014),
    card = hex(0x181A20),
    cardHi = hex(0x23262F),
    line = hex(0x2B2E38),
    pillar = hex(0x1D170E),
    pillarBorder = hex(0x4A3A20),
    pillarUrgent = hex(0x521216),
    pillarText = hex(0xFBF6EC),
    pillarMuted = hex(0xBDA782),
    pillarSub = hex(0x968160),
    accent = hex(0xD4A34F),
    accentLight = hex(0xF2CD82),
    ink = hex(0xF3EFE8),
    muted = hex(0x9A948A),
    past = hex(0x6D6860),
    track = hex(0x343742),
    drop = hex(0x3A3E4B),
    dash = hex(0x3D414F),
    red = hex(0xE05252),
    redBg = hex(0x3D181A),
    focusBg = hex(0x231C11),
    focusText = hex(0xFBF6EC),
    focusRing = hex(0xF2CD82),
)

private fun alUlaTheme(name: String, p: AlUlaPalette) = HomeTheme(
    name = name,
    style = PageStyle(
        bg = p.bg, surface = p.card, surfaceFocus = p.cardHi, border = p.line, accent = p.accent, text = p.ink, muted = p.muted,
        red = p.red, redBg = p.redBg,
        display = Fonts.Manrope, displayWeight = 300, body = Fonts.Manrope, arabic = Fonts.Alexandria, arabicWeight = 600,
        radius = 24,
    ),
    home = { m, nav, first -> HomeAlUla(m, nav, first, p) },
)

val ThemeAlUla = alUlaTheme("Al-Ula Pavilion", ALULA_PALETTE)
val ThemeObsidianGold = alUlaTheme("Obsidian & Gold", OBSIDIAN_GOLD_PALETTE)

/** Quadratic Bézier y on our horizon solar arch for t in [0, 1]. */
private fun solarY(t: Float, baseY: Float, peakY: Float): Float {
    val u = 1f - t
    // Control point y for a quadratic Bézier whose midpoint hits peakY:
    val ctrlY = 2f * peakY - baseY
    return u * u * baseY + 2f * u * t * ctrlY + t * t * baseY
}

@Composable
private fun HomeAlUla(m: HomeModel, nav: Nav, first: FocusRequester, pal: AlUlaPalette) {
    val c = m.clock
    val n = m.next
    val sunColor = if (n.urgent) pal.red else pal.accent
    val cycle = m.cycle
    val rows = cycle.prayers

    // Accurate 24-hour proportional timeline from cycle start (Islamic midnight, t = 0) to cycle end (next Islamic midnight, t = 1)
    val tStart = cycle.start
    val tEnd = cycle.end
    val totalSec = Duration.between(tStart, tEnd).seconds.coerceAtLeast(1L)
    fun timeToT(at: Instant): Float =
        (Duration.between(tStart, at).seconds.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)

    val slots = rows.map { timeToT(it.at) }
    val nowT = timeToT(m.now)
    val ishaAt = rows.lastOrNull()?.at
    val isMidnightNext = ishaAt != null && !m.now.isBefore(ishaAt) && m.now.isBefore(tEnd)
    val isMidnightPast = !m.now.isBefore(tEnd)

    Column(Modifier.fillMaxSize().background(pal.bg)) {
        // UPPER 52%: Expansive Architectural Horizon + Edge-to-Edge Live Solar Elevation Curve
        Box(Modifier.fillMaxWidth().height(564.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 72.dp, vertical = 38.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Ico.PIN, pal.accent, 22)
                Spacer(Modifier.width(10.dp))
                T("${m.location.uppercase()} · ${m.methodLabel.uppercase()}", Fonts.Manrope, 21, pal.muted, weight = 600, spacing = 0.16f)
                Spacer(Modifier.weight(1f))
                val bellColor = if (n.urgent) pal.red else pal.muted
                Icon(Ico.BELL, bellColor, 22)
                Spacer(Modifier.width(10.dp))
                AlertLine(m, Fonts.Manrope, 21, bellColor, Fonts.Alexandria)
            }

            // Solar Arch Canvas
            Canvas(Modifier.fillMaxSize()) {
                val rulePadX = 72.dp.toPx()
                val arcLeft = 72.dp.toPx()
                val arcRight = size.width - 128.dp.toPx()
                val w = arcRight - arcLeft
                val midX = (arcLeft + arcRight) / 2f
                val baseY = 430.dp.toPx()
                val peakY = 172.dp.toPx()

                // Baseline horizon rule
                drawLine(pal.line, Offset(rulePadX, baseY), Offset(size.width - rulePadX, baseY), 2.dp.toPx())

                // Soft sunlit fill under the solar arch
                val fillPath = Path().apply {
                    moveTo(arcLeft, baseY)
                    quadraticTo(midX, 2f * peakY - baseY, arcRight, baseY)
                    close()
                }
                drawPath(
                    fillPath,
                    Brush.verticalGradient(listOf(sunColor.copy(alpha = 0.18f), Color.Transparent), peakY, baseY),
                )

                // Full curve track
                val track = Path().apply {
                    moveTo(arcLeft, baseY)
                    quadraticTo(midX, 2f * peakY - baseY, arcRight, baseY)
                }
                drawPath(track, pal.track, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))

                // Elapsed sunlit path up to nowT
                if (nowT > 0.0005f) {
                    val steps = 64
                    val active = Path().apply {
                        moveTo(arcLeft, baseY)
                        for (s in 1..steps) {
                            val t = nowT * s / steps
                            lineTo(arcLeft + w * t, solarY(t, baseY, peakY))
                        }
                    }
                    drawPath(active, sunColor, style = Stroke(5.5.dp.toPx(), cap = StrokeCap.Round))
                }

                // Vertical drop-lines & nodes for the 6 prayers
                val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))
                rows.forEachIndexed { i, p ->
                    val t = slots.getOrElse(i) { 0f }
                    val px = arcLeft + w * t
                    val py = solarY(t, baseY, peakY)
                    if (baseY - py > 1.dp.toPx()) {
                        drawLine(
                            if (p.isNext) sunColor else pal.drop,
                            Offset(px, py),
                            Offset(px, baseY),
                            strokeWidth = if (p.isNext) 3.5.dp.toPx() else 1.8.dp.toPx(),
                            pathEffect = if (p.isNext) null else dash,
                        )
                    }
                    val r = if (p.isNext) 11.dp.toPx() else 8.dp.toPx()
                    drawCircle(if (p.isNext) sunColor else pal.bg, r, Offset(px, py))
                    drawCircle(if (p.isNext) sunColor else pal.muted, r, Offset(px, py), style = Stroke(3.5.dp.toPx()))
                }

                // Extreme-right node for Islamic Midnight (t = 1)
                val mr = if (isMidnightNext) 11.dp.toPx() else 8.dp.toPx()
                drawCircle(if (isMidnightNext) sunColor else pal.bg, mr, Offset(arcRight, baseY))
                drawCircle(if (isMidnightNext) sunColor else pal.muted, mr, Offset(arcRight, baseY), style = Stroke(3.5.dp.toPx()))

                // Live Sun Disc
                val sx = arcLeft + w * nowT
                val sy = solarY(nowT, baseY, peakY)
                drawCircle(sunColor.copy(alpha = 0.25f), 14.dp.toPx(), Offset(sx, sy))
                drawCircle(sunColor, 6.5.dp.toPx(), Offset(sx, sy))
            }

            // Prayer Labels Seated Along Horizon Baseline
            val arcLeftDp = 72f
            val arcRightDp = 1920f - 128f
            val spanDp = arcRightDp - arcLeftDp
            rows.forEachIndexed { i, p ->
                val t = slots.getOrElse(i) { 0f }
                val cx = arcLeftDp + spanDp * t
                val nameColor = if (p.isNext) sunColor else if (p.isPast) pal.past else pal.muted
                val timeColor = if (p.isNext) pal.ink else if (p.isPast) pal.past else pal.muted
                Column(
                    Modifier.offset((cx - 48f).dp, 446.dp).width(96.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Ar(
                        p.name, Fonts.Alexandria, 26, nameColor,
                        weight = 600, latin = Fonts.Manrope, latinSize = 21, latinWeight = 600, fit = true,
                    )
                    T(p.time, Fonts.Manrope, 19, timeColor, weight = if (p.isNext) 600 else 500)
                }
            }

            // Islamic Midnight Label at Extreme Right (t = 1)
            val midName = if (m.english) "Midnight" else "منتصف الليل"
            val midTime = DateText.time(tEnd, c.zone)
            val midNameColor = if (isMidnightNext) sunColor else if (isMidnightPast) pal.past else pal.muted
            val midTimeColor = if (isMidnightNext) pal.ink else if (isMidnightPast) pal.past else pal.muted
            Column(
                Modifier.offset((arcRightDp - 100f).dp, 446.dp).width(200.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Ar(
                    midName, Fonts.Alexandria, 26, midNameColor,
                    weight = 600, latin = Fonts.Manrope, latinSize = 21, latinWeight = 600, fit = true,
                )
                T(midTime, Fonts.Manrope, 19, midTimeColor, weight = if (isMidnightNext) 600 else 500)
            }
        }

        // LOWER 48%: 3 Sculptural Architectural Monoliths
        Row(
            Modifier.weight(1f).fillMaxWidth().padding(start = 72.dp, end = 72.dp, top = 16.dp, bottom = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            // Monolith 1: Clock Block
            Column(
                Modifier.weight(1.08f).fillMaxHeight().box(pal.card, pal.line, 1.5.dp, RoundedCornerShape(30.dp)).padding(horizontal = 40.dp, vertical = 34.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                T("LOCAL TIME", Fonts.Manrope, 19, pal.muted, weight = 600, spacing = 0.22f)
                Row(verticalAlignment = Alignment.Bottom) {
                    T(c.time, Fonts.Manrope, 144, pal.ink, weight = 300, lineHeight = 0.9f, spacing = -0.04f)
                    Spacer(Modifier.width(12.dp))
                    T(c.ampm, Fonts.Manrope, 42, sunColor, weight = 600, modifier = Modifier.padding(bottom = 16.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    T(c.date, Fonts.Manrope, 28, pal.ink, weight = 400)
                    Ar(c.hijri.full, Fonts.Alexandria, 38, sunColor, weight = 600, latin = Fonts.Manrope, latinSize = 32, latinWeight = 500)
                }
            }

            // Monolith 2: Countdown Pillar
            val pillarBorderWidth = if (pal.pillarBorder == Color.Transparent) 0.dp else 1.5.dp
            Column(
                Modifier.weight(0.95f).fillMaxHeight().box(if (n.urgent) pal.pillarUrgent else pal.pillar, if (n.urgent) Color.Transparent else pal.pillarBorder, pillarBorderWidth, RoundedCornerShape(30.dp))
                    .padding(horizontal = 36.dp, vertical = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                T("${n.heading} · ${n.time}", Fonts.Manrope, 19, pal.pillarMuted, weight = 600, spacing = 0.22f)
                Ar(
                    n.name, Fonts.Alexandria, 92, pal.pillarText, weight = 600, lineHeight = 1.15f,
                    latin = Fonts.Manrope, latinSize = 80, latinWeight = 400, fit = true,
                )
                CountdownGroups(
                    n.groups,
                    if (n.urgent) hex(0xFF9E9E) else pal.accentLight,
                    Fonts.Manrope, 92, 300, Fonts.Manrope, 17, 0.24f, sepSize = 80, gap = 14,
                    labelColor = pal.pillarSub,
                )
            }

            // Monolith 3: Expanded Multi-Match Scoreboard + 16:9 Pinned Apps + Compact Tools
            Column(Modifier.weight(1.26f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                MatchesCard(nav, Modifier.weight(1f).fillMaxWidth(), radius = 24, bg = pal.card, bgFocus = pal.cardHi, border = pal.line, focusBorder = pal.accent) {
                    MatchesAlUla(m, pal)
                }
                Row(Modifier.fillMaxWidth().height(114.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    val pinned = m.pinned.take(3)
                    pinned.forEachIndexed { idx, app ->
                        Focusable(Modifier.weight(1f).fillMaxHeight(), onClick = { nav.launch(app) }, focusRequester = if (idx == 0) first else null) { f ->
                            Box(
                                Modifier.matchParentSize()
                                    .zIndex(if (f) 1f else 0f)
                                    .scale(if (f) 1.06f else 1f)
                                    .let {
                                        if (f) it.box(pal.bg, pal.focusRing, 4.dp, RoundedCornerShape(21.dp)).padding(7.dp)
                                        else it.box(pal.card, pal.line, 1.5.dp, RoundedCornerShape(18.dp))
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                AppArt(app, Fonts.Manrope, 21, if (f) pal.focusText else pal.ink, if (f) 14 else 18, wide = false, labelWeight = 600)
                            }
                        }
                    }
                    repeat(3 - pinned.size) { Spacer(Modifier.weight(1f)) }
                }
                Row(Modifier.fillMaxWidth().height(68.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AlUlaToolBtn(Modifier.weight(1f).fillMaxHeight(), if (m.pinned.isEmpty()) first else null, Ico.GRID, "All apps", false, pal, nav.apps)
                    AlUlaToolBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.MUSHAF, "Quran", true, pal, nav.quran)
                    AlUlaToolBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.GEAR, "Settings", false, pal, nav.settings)
                }
            }
        }
    }
}

@Composable
private fun AlUlaToolBtn(modifier: Modifier, fr: FocusRequester?, ico: String, label: String, accent: Boolean, pal: AlUlaPalette, onClick: () -> Unit) {
    Focusable(modifier, onClick = onClick, focusRequester = fr) { f ->
        val shape = RoundedCornerShape(16.dp)
        Box(
            Modifier.matchParentSize()
                .zIndex(if (f) 1f else 0f)
                .scale(if (f) 1.05f else 1f)
                .let {
                    when {
                        f -> it.box(pal.bg, pal.focusRing, 3.5.dp, RoundedCornerShape(18.dp)).padding(6.dp)
                            .box(pal.accent, Color.Transparent, 0.dp, RoundedCornerShape(12.dp))
                        accent -> it.box(lerp(pal.card, pal.accent, 0.11f), pal.accent.copy(alpha = 0.28f), 1.dp, shape)
                        else -> it.dashed(pal.dash, 16.dp)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Icon(ico, if (f) pal.bg else if (accent) pal.accent else pal.muted, 21, stroke = if (f) 2.0f else 1.6f)
                T(label, Fonts.Manrope, 19, if (f) pal.bg else if (accent) pal.ink else pal.muted, weight = if (f) 700 else 600)
            }
        }
    }
}

@Composable
private fun MatchesAlUla(m: HomeModel, pal: AlUlaPalette) {
    val list = m.homeMatches.take(3)
    if (list.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
            NoMatches(m, Fonts.Manrope, 22, pal.muted)
        }
        return
    }
    val liveCount = list.count { it.isLive }
    if (liveCount == 1) {
        // Style 2: Featured Hero (single live match) + Compact Queue (up to 2 closest)
        val hero = list.first { it.isLive }
        val queue = list.filter { it.id != hero.id }.take(2)
        MatchesAlUlaHeroQueue(m, pal, hero, queue)
    } else {
        // Style 5: Swiss Stadium Board (0 live matches, all past, or 2+ live matches)
        MatchesAlUlaSwissBoard(m, pal, list)
    }
}

@Composable
private fun MatchesAlUlaHeroQueue(m: HomeModel, pal: AlUlaPalette, hero: Match, queue: List<Match>) {
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(if (queue.isEmpty()) 1f else 1.25f).fillMaxWidth()
                .background(pal.cardHi)
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                T(hero.league.uppercase(), Fonts.Manrope, 14, pal.muted, weight = 700, spacing = 0.14f, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                Row(
                    Modifier.background(pal.redBg, RoundedCornerShape(999.dp)).padding(horizontal = 11.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Dot(pal.red, 8)
                    T("LIVE · ${hero.statusLabel}", Fonts.Manrope, 14, pal.red, weight = 700, spacing = 0.06f)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                    T(hero.home.name, Fonts.Manrope, 26, pal.ink, weight = 700, align = TextAlign.End, modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(10.dp))
                    TeamLogoSafe(hero.home, 38)
                }
                Box(
                    Modifier.background(pal.redBg, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    T("${hero.homeScore} – ${hero.awayScore}", Fonts.Manrope, 38, pal.red, weight = 700)
                }
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start) {
                    TeamLogoSafe(hero.away, 38)
                    Spacer(Modifier.width(10.dp))
                    T(hero.away.name, Fonts.Manrope, 26, pal.ink, weight = 700, modifier = Modifier.weight(1f, fill = false))
                }
            }
        }
        if (queue.isNotEmpty()) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(pal.line))
            Column(Modifier.weight(1f).fillMaxWidth()) {
                queue.forEachIndexed { idx, x ->
                    Row(
                        Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TeamLogoSafe(x.home, 28)
                            T(x.home.name, Fonts.Manrope, 21, pal.ink, weight = 600, modifier = Modifier.weight(1f, fill = false))
                            T(
                                if (x.hasScore) "${x.homeScore}–${x.awayScore}" else "vs",
                                Fonts.Manrope, 16, if (x.hasScore) pal.accent else pal.muted, weight = if (x.hasScore) 700 else 500,
                            )
                            TeamLogoSafe(x.away, 28)
                            T(x.away.name, Fonts.Manrope, 21, pal.ink, weight = 600, modifier = Modifier.weight(1f, fill = false))
                        }
                        val rightText = if (x.state == MatchState.UPCOMING) m.matchTime(x) else x.statusLabel
                        val rightColor = if (x.state == MatchState.UPCOMING) pal.accent else pal.muted
                        T(rightText, Fonts.Manrope, 17, rightColor, weight = 700, align = TextAlign.End)
                    }
                    if (idx < queue.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(pal.line))
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchesAlUlaSwissBoard(m: HomeModel, pal: AlUlaPalette, list: List<Match>) {
    Column(Modifier.fillMaxSize()) {
        list.forEachIndexed { idx, x ->
            val railColor = when (x.state) {
                MatchState.LIVE -> pal.red
                MatchState.UPCOMING -> pal.accent
                else -> pal.line
            }
            Row(
                Modifier.weight(1f).fillMaxWidth().padding(end = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    Modifier.width(5.dp).height(48.dp)
                        .background(railColor, RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)),
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        TeamLogoSafe(x.home, 34)
                        T(x.home.name, Fonts.Manrope, 25, pal.ink, weight = 600, modifier = Modifier.weight(1f, fill = false))
                        T("vs", Fonts.Manrope, 18, pal.muted, weight = 500)
                        TeamLogoSafe(x.away, 34)
                        T(x.away.name, Fonts.Manrope, 25, pal.ink, weight = 600, modifier = Modifier.weight(1f, fill = false))
                    }
                    if (x.league.isNotEmpty()) {
                        T(x.league.uppercase(), Fonts.Manrope, 13, pal.muted, weight = 600, spacing = 0.1f)
                    }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    when (x.state) {
                        MatchState.LIVE -> {
                            T("${x.homeScore} – ${x.awayScore}", Fonts.Manrope, 30, pal.red, weight = 700, align = TextAlign.End)
                            T("LIVE · ${x.statusLabel}", Fonts.Manrope, 14, pal.red, weight = 700, spacing = 0.08f, align = TextAlign.End)
                        }
                        MatchState.UPCOMING -> {
                            T(m.matchTimeOnly(x), Fonts.Manrope, 25, pal.accent, weight = 700, align = TextAlign.End)
                            T(m.matchDay(x).uppercase(), Fonts.Manrope, 14, pal.muted, weight = 700, spacing = 0.08f, align = TextAlign.End)
                        }
                        else -> {
                            if (x.hasScore) {
                                T("${x.homeScore} – ${x.awayScore}", Fonts.Manrope, 30, pal.ink, weight = 700, align = TextAlign.End)
                                val tag = if (x.status == "FT") "FULL TIME" else x.statusLabel.uppercase()
                                T(tag, Fonts.Manrope, 14, pal.muted, weight = 700, spacing = 0.08f, align = TextAlign.End)
                            } else {
                                T(x.statusLabel.uppercase(), Fonts.Manrope, 18, pal.muted, weight = 700, align = TextAlign.End)
                            }
                        }
                    }
                }
            }
            if (idx < list.lastIndex) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(pal.line))
            }
        }
    }
}
