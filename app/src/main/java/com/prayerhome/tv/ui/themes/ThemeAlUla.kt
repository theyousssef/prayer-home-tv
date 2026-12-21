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
import com.prayerhome.tv.ui.AppArt
import com.prayerhome.tv.ui.Ar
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
    val rows = m.prayers

    // Accurate proportional timeline from today's Fajr (t = 0) to Islamic midnight (t = 1)
    val tStart = rows.firstOrNull()?.at
    val tEnd = m.midnight
    val totalSec = if (tStart != null) Duration.between(tStart, tEnd).seconds.coerceAtLeast(1L) else 1L
    fun timeToT(at: Instant): Float = if (tStart != null) {
        (Duration.between(tStart, at).seconds.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)
    } else 0f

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
                val arcPadX = 128.dp.toPx()
                val w = size.width - arcPadX * 2f
                val baseY = 430.dp.toPx()
                val peakY = 172.dp.toPx()

                // Baseline horizon rule
                drawLine(pal.line, Offset(rulePadX, baseY), Offset(size.width - rulePadX, baseY), 2.dp.toPx())

                // Soft sunlit fill under the solar arch
                val fillPath = Path().apply {
                    moveTo(arcPadX, baseY)
                    quadraticTo(size.width / 2f, 2f * peakY - baseY, size.width - arcPadX, baseY)
                    close()
                }
                drawPath(
                    fillPath,
                    Brush.verticalGradient(listOf(sunColor.copy(alpha = 0.18f), Color.Transparent), peakY, baseY),
                )

                // Full curve track
                val track = Path().apply {
                    moveTo(arcPadX, baseY)
                    quadraticTo(size.width / 2f, 2f * peakY - baseY, size.width - arcPadX, baseY)
                }
                drawPath(track, pal.track, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))

                // Elapsed sunlit path up to nowT
                if (nowT > 0.0005f) {
                    val steps = 64
                    val active = Path().apply {
                        moveTo(arcPadX, baseY)
                        for (s in 1..steps) {
                            val t = nowT * s / steps
                            lineTo(arcPadX + w * t, solarY(t, baseY, peakY))
                        }
                    }
                    drawPath(active, sunColor, style = Stroke(5.5.dp.toPx(), cap = StrokeCap.Round))
                }

                // Vertical drop-lines & nodes for the 6 prayers
                val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))
                rows.forEachIndexed { i, p ->
                    val t = slots.getOrElse(i) { 0f }
                    val px = arcPadX + w * t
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
                val mx = arcPadX + w
                val mr = if (isMidnightNext) 11.dp.toPx() else 8.dp.toPx()
                drawCircle(if (isMidnightNext) sunColor else pal.bg, mr, Offset(mx, baseY))
                drawCircle(if (isMidnightNext) sunColor else pal.muted, mr, Offset(mx, baseY), style = Stroke(3.5.dp.toPx()))

                // Live Sun Disc
                val sx = arcPadX + w * nowT
                val sy = solarY(nowT, baseY, peakY)
                drawCircle(sunColor.copy(alpha = 0.22f), 32.dp.toPx(), Offset(sx, sy))
                drawCircle(sunColor, 14.dp.toPx(), Offset(sx, sy))
            }

            // Prayer Labels Seated Along Horizon Baseline
            val arcPadDp = 128f
            val spanDp = 1920f - arcPadDp * 2f
            rows.forEachIndexed { i, p ->
                val t = slots.getOrElse(i) { 0f }
                val cx = arcPadDp + spanDp * t
                val nameColor = if (p.isNext) sunColor else if (p.isPast) pal.past else pal.muted
                val timeColor = if (p.isNext) pal.ink else if (p.isPast) pal.past else pal.muted
                Column(
                    Modifier.offset((cx - 68f).dp, 446.dp).width(136.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Ar(
                        p.name, Fonts.Alexandria, 32, nameColor,
                        weight = 600, latin = Fonts.Manrope, latinSize = 25, latinWeight = 600, fit = true,
                    )
                    T(p.time, Fonts.Manrope, 23, timeColor, weight = if (p.isNext) 600 else 500)
                }
            }

            // Islamic Midnight Label at Extreme Right (t = 1)
            val midName = if (m.english) "Midnight" else "منتصف الليل"
            val midTime = DateText.time(tEnd, c.zone)
            val midNameColor = if (isMidnightNext) sunColor else if (isMidnightPast) pal.past else pal.muted
            val midTimeColor = if (isMidnightNext) pal.ink else if (isMidnightPast) pal.past else pal.muted
            val midCx = arcPadDp + spanDp
            Column(
                Modifier.offset((midCx - 110f).dp, 446.dp).width(220.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Ar(
                    midName, Fonts.Alexandria, 32, midNameColor,
                    weight = 600, latin = Fonts.Manrope, latinSize = 25, latinWeight = 600, fit = true,
                )
                T(midTime, Fonts.Manrope, 23, midTimeColor, weight = if (isMidnightNext) 600 else 500)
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

            // Monolith 3: Live Match Ticker + Clean Pinned Apps + Tools
            Column(Modifier.weight(1.26f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                MatchesCard(nav, Modifier.fillMaxWidth().height(144.dp), radius = 22, bg = pal.card, bgFocus = pal.cardHi, border = pal.line, focusBorder = pal.accent) {
                    MatchesAlUla(m, pal)
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val pinned = m.pinned.take(3)
                    pinned.forEachIndexed { idx, app ->
                        Focusable(Modifier.weight(1f).fillMaxHeight(), onClick = { nav.launch(app) }, focusRequester = if (idx == 0) first else null) { f ->
                            Box(
                                Modifier.matchParentSize().scale(if (f) 1.04f else 1f)
                                    .box(if (f) pal.focusBg else pal.card, if (f) pal.accent else pal.line, if (f) 3.dp else 1.5.dp, RoundedCornerShape(22.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppArt(app, Fonts.Manrope, 21, if (f) pal.focusText else pal.ink, 18, wide = false, labelWeight = 600)
                            }
                        }
                    }
                    repeat(3 - pinned.size) { Spacer(Modifier.weight(1f)) }
                }
                Row(Modifier.fillMaxWidth().height(100.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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
        val shape = RoundedCornerShape(18.dp)
        Box(
            Modifier.matchParentSize().scale(if (f) 1.04f else 1f).let {
                when {
                    f -> it.box(pal.focusBg, pal.accent, 3.dp, shape)
                    accent -> it.box(pal.card, pal.accent, 2.dp, shape)
                    else -> it.dashed(pal.dash, 18.dp)
                }
            },
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(ico, if (f) pal.accentLight else if (accent) pal.accent else pal.muted, 26, stroke = 1.6f)
                T(label, Fonts.Manrope, 22, if (f) pal.focusText else if (accent) pal.accent else pal.muted, weight = 600)
            }
        }
    }
}

@Composable
private fun MatchesAlUla(m: HomeModel, pal: AlUlaPalette) {
    val list = m.homeMatches
    Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
        if (list.isEmpty()) {
            NoMatches(m, Fonts.Manrope, 22, pal.muted)
        } else {
            val x = list.first()
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatusChip(x, m, Fonts.Manrope, 18, pal.red, pal.red, pal.redBg, pal.muted, pal.accent)
                BigScoreLine(x, Modifier.weight(1f), Fonts.Manrope, 23, pal.ink, Fonts.Manrope, 30, 600, pal.accent, pal.muted, logo = 30, nameWeight = 600)
                T("›", Fonts.Manrope, 30, pal.accent, weight = 600, align = TextAlign.End)
            }
        }
    }
}
