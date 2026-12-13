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

private val STONE = hex(0xEFE8DD)
private val CARD = hex(0xFAF7F2)
private val CARD_HI = hex(0xEDE1D0)
private val LINE = hex(0xD8CBB8)
private val ESPRESSO = hex(0x241C16)
private val COPPER = hex(0xC46E3B)
private val COPPER_LIGHT = hex(0xE8A87C)
private val INK = hex(0x231B15)
private val MUTED = hex(0x7D6E60)
private val PAST = hex(0x9C8F80)
private val RED = hex(0xC62828)

val ThemeAlUla = HomeTheme(
    name = "Al-Ula Pavilion",
    style = PageStyle(
        bg = STONE, surface = CARD, surfaceFocus = CARD_HI, border = LINE, accent = COPPER, text = INK, muted = MUTED,
        red = RED, redBg = hex(0xF6D9D5),
        display = Fonts.Manrope, displayWeight = 300, body = Fonts.Manrope, arabic = Fonts.Alexandria, arabicWeight = 600,
        radius = 24,
    ),
    home = { m, nav, first -> HomeAlUla(m, nav, first) },
)

/** Quadratic Bézier y on our horizon solar arch for t in [0, 1]. */
private fun solarY(t: Float, baseY: Float, peakY: Float): Float {
    val u = 1f - t
    // Control point y for a quadratic Bézier whose midpoint hits peakY:
    val ctrlY = 2f * peakY - baseY
    return u * u * baseY + 2f * u * t * ctrlY + t * t * baseY
}

@Composable
private fun HomeAlUla(m: HomeModel, nav: Nav, first: FocusRequester) {
    val c = m.clock
    val n = m.next
    val sunColor = if (n.urgent) RED else COPPER
    val rows = m.prayers

    // Compute normalized position t in [0.06, 0.94] for current time across Fajr..Isha
    val tStart = rows.firstOrNull()?.at
    val tEnd = rows.lastOrNull()?.at
    val nowT = if (tStart != null && tEnd != null) {
        val total = Duration.between(tStart, tEnd).seconds.coerceAtLeast(1)
        val elapsed = Duration.between(tStart, m.now).seconds
        (0.06f + 0.88f * (elapsed.toFloat() / total.toFloat())).coerceIn(0.04f, 0.96f)
    } else 0.55f

    // Normalized x slots for the 6 prayers along the full-width solar horizon
    val slots = listOf(0.08f, 0.23f, 0.45f, 0.63f, 0.79f, 0.92f)

    Column(Modifier.fillMaxSize().background(STONE)) {
        // UPPER 52%: Expansive Sunlit Limestone + Edge-to-Edge Live Solar Elevation Curve
        Box(Modifier.fillMaxWidth().height(564.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 72.dp, vertical = 38.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Ico.PIN, COPPER, 22)
                Spacer(Modifier.width(10.dp))
                T("${m.location.uppercase()} · ${m.methodLabel.uppercase()}", Fonts.Manrope, 21, MUTED, weight = 600, spacing = 0.16f)
                Spacer(Modifier.weight(1f))
                val bellColor = if (n.urgent) RED else MUTED
                Icon(Ico.BELL, bellColor, 22)
                Spacer(Modifier.width(10.dp))
                AlertLine(m, Fonts.Manrope, 21, bellColor, Fonts.Alexandria)
            }

            // Solar Arch Canvas
            Canvas(Modifier.fillMaxSize()) {
                val padX = 72f
                val w = size.width - padX * 2f
                val baseY = 430f
                val peakY = 172f

                // Baseline horizon rule
                drawLine(LINE, Offset(padX, baseY), Offset(size.width - padX, baseY), 2f)

                // Soft sunlit fill under the solar arch
                val fillPath = Path().apply {
                    moveTo(padX, baseY)
                    quadraticTo(size.width / 2f, 2f * peakY - baseY, size.width - padX, baseY)
                    close()
                }
                drawPath(
                    fillPath,
                    Brush.verticalGradient(listOf(sunColor.copy(alpha = 0.16f), Color.Transparent), peakY, baseY),
                )

                // Full curve track
                val track = Path().apply {
                    moveTo(padX, baseY)
                    quadraticTo(size.width / 2f, 2f * peakY - baseY, size.width - padX, baseY)
                }
                drawPath(track, hex(0xCBBBA6), style = Stroke(3.5f, cap = StrokeCap.Round))

                // Elapsed sunlit path up to nowT
                val steps = 40
                val active = Path().apply {
                    moveTo(padX, baseY)
                    for (s in 1..steps) {
                        val t = nowT * s / steps
                        lineTo(padX + w * t, solarY(t, baseY, peakY))
                    }
                }
                drawPath(active, sunColor, style = Stroke(5.5f, cap = StrokeCap.Round))

                // Vertical drop-lines & nodes for the 6 prayers
                rows.forEachIndexed { i, p ->
                    val t = slots.getOrElse(i) { 0.5f }
                    val px = padX + w * t
                    val py = solarY(t, baseY, peakY)
                    drawLine(
                        if (p.isNext) sunColor else hex(0xC4B4A0),
                        Offset(px, py),
                        Offset(px, baseY),
                        strokeWidth = if (p.isNext) 3.5f else 1.8f,
                        pathEffect = if (p.isNext) null else PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                    )
                    drawCircle(if (p.isNext) sunColor else STONE, if (p.isNext) 11f else 8f, Offset(px, py))
                    drawCircle(if (p.isNext) sunColor else MUTED, if (p.isNext) 11f else 8f, Offset(px, py), style = Stroke(3.5f))
                }

                // Live Sun Disc
                val sx = padX + w * nowT
                val sy = solarY(nowT, baseY, peakY)
                drawCircle(sunColor.copy(alpha = 0.2f), 32f, Offset(sx, sy))
                drawCircle(sunColor, 14f, Offset(sx, sy))
            }

            // Prayer Labels Seated Along Horizon Baseline
            val padX = 72f
            val span = 1920f - padX * 2f
            rows.forEachIndexed { i, p ->
                val t = slots.getOrElse(i) { 0.5f }
                val cx = padX + span * t
                val nameColor = if (p.isNext) sunColor else if (p.isPast) PAST else INK
                val timeColor = if (p.isNext) INK else if (p.isPast) PAST else MUTED
                Column(
                    Modifier.offset((cx - 110f).dp, 446.dp).width(220.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Ar(
                        p.name, Fonts.Alexandria, 34, nameColor,
                        weight = 600, latin = Fonts.Manrope, latinSize = 26, latinWeight = 600,
                    )
                    T(p.time, Fonts.Manrope, 24, timeColor, weight = if (p.isNext) 600 else 500)
                }
            }
        }

        // LOWER 48%: 3 Sculptural Architectural Monoliths
        Row(
            Modifier.weight(1f).fillMaxWidth().padding(start = 72.dp, end = 72.dp, top = 16.dp, bottom = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            // Monolith 1: Limestone Clock Block
            Column(
                Modifier.weight(1.08f).fillMaxHeight().box(CARD, LINE, 1.5.dp, RoundedCornerShape(30.dp)).padding(horizontal = 40.dp, vertical = 34.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                T("LOCAL TIME", Fonts.Manrope, 19, MUTED, weight = 600, spacing = 0.22f)
                Row(verticalAlignment = Alignment.Bottom) {
                    T(c.time, Fonts.Manrope, 144, INK, weight = 300, lineHeight = 0.9f, spacing = -0.04f)
                    Spacer(Modifier.width(12.dp))
                    T(c.ampm, Fonts.Manrope, 42, sunColor, weight = 600, modifier = Modifier.padding(bottom = 16.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    T(c.date, Fonts.Manrope, 28, INK, weight = 400)
                    Ar(c.hijri.full, Fonts.Alexandria, 38, sunColor, weight = 600, latin = Fonts.Manrope, latinSize = 32, latinWeight = 500)
                }
            }

            // Monolith 2: Smoked Espresso Bronze Countdown Pillar
            Column(
                Modifier.weight(0.95f).fillMaxHeight().box(if (n.urgent) hex(0x6E1418) else ESPRESSO, Color.Transparent, 0.dp, RoundedCornerShape(30.dp))
                    .padding(horizontal = 36.dp, vertical = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                T("${n.heading} · ${n.time}", Fonts.Manrope, 19, hex(0xCBBBA8), weight = 600, spacing = 0.22f)
                Ar(
                    n.name, Fonts.Alexandria, 92, hex(0xFAF7F2), weight = 600, lineHeight = 1.15f,
                    latin = Fonts.Manrope, latinSize = 80, latinWeight = 400, fit = true,
                )
                CountdownGroups(
                    n.groups,
                    if (n.urgent) hex(0xFF9E9E) else COPPER_LIGHT,
                    Fonts.Manrope, 92, 300, Fonts.Manrope, 17, 0.24f, sepSize = 80, gap = 14,
                    labelColor = hex(0xA89989),
                )
            }

            // Monolith 3: Live Match Ticker + Clean Pinned Apps + Tools
            Column(Modifier.weight(1.26f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                MatchesCard(nav, Modifier.fillMaxWidth().height(114.dp), radius = 22, bg = CARD, bgFocus = CARD_HI, border = LINE, focusBorder = COPPER) {
                    MatchesAlUla(m)
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    val pinned = m.pinned.take(3)
                    pinned.forEachIndexed { idx, app ->
                        Focusable(Modifier.weight(1f).fillMaxHeight(), onClick = { nav.launch(app) }, focusRequester = if (idx == 0) first else null) { f ->
                            Box(
                                Modifier.matchParentSize().scale(if (f) 1.04f else 1f)
                                    .box(if (f) ESPRESSO else CARD, if (f) COPPER else LINE, if (f) 3.dp else 1.5.dp, RoundedCornerShape(22.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppArt(app, Fonts.Manrope, 21, if (f) CARD else INK, 18, wide = false, labelWeight = 600)
                            }
                        }
                    }
                    repeat(3 - pinned.size) { Spacer(Modifier.weight(1f)) }
                }
                Row(Modifier.fillMaxWidth().height(72.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AlUlaToolBtn(Modifier.weight(1f).fillMaxHeight(), if (m.pinned.isEmpty()) first else null, Ico.GRID, "All apps", false, nav.apps)
                    AlUlaToolBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.MUSHAF, "Quran", true, nav.quran)
                    AlUlaToolBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.GEAR, "Settings", false, nav.settings)
                }
            }
        }
    }
}

@Composable
private fun AlUlaToolBtn(modifier: Modifier, fr: FocusRequester?, ico: String, label: String, accent: Boolean, onClick: () -> Unit) {
    Focusable(modifier, onClick = onClick, focusRequester = fr) { f ->
        val shape = RoundedCornerShape(18.dp)
        Box(
            Modifier.matchParentSize().scale(if (f) 1.04f else 1f).let {
                when {
                    f -> it.box(ESPRESSO, COPPER, 3.dp, shape)
                    accent -> it.box(CARD, COPPER, 2.dp, shape)
                    else -> it.dashed(hex(0xB5A694), 18.dp)
                }
            },
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(ico, if (f) COPPER_LIGHT else if (accent) COPPER else MUTED, 24, stroke = 1.6f)
                T(label, Fonts.Manrope, 21, if (f) CARD else if (accent) COPPER else MUTED, weight = 600)
            }
        }
    }
}

@Composable
private fun MatchesAlUla(m: HomeModel) {
    val list = m.homeMatches
    Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
        if (list.isEmpty()) {
            NoMatches(m, Fonts.Manrope, 22, MUTED)
        } else {
            val x = list.first()
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StatusChip(x, m, Fonts.Manrope, 18, RED, RED, hex(0xF6D9D5), MUTED, COPPER)
                BigScoreLine(x, Modifier.weight(1f), Fonts.Manrope, 23, INK, Fonts.Manrope, 30, 600, COPPER, MUTED, logo = 30, nameWeight = 600)
                T("›", Fonts.Manrope, 30, COPPER, weight = 600, align = TextAlign.End)
            }
        }
    }
}
