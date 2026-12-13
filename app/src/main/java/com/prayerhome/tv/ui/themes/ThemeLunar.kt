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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.prayerhome.tv.ui.AppImage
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
import com.prayerhome.tv.ui.hexA
import kotlin.math.PI
import kotlin.math.cos

private val SKY_TOP = hex(0x070A17)
private val SKY_MID = hex(0x171530)
private val SKY_LOW = hex(0x291D38)
private val GLASS = hexA(0xD4100E20)
private val GLASS_HI = hex(0x252042)
private val LINE = hexA(0x3CF2C97D)
private val GOLD = hex(0xF2C97D)
private val INK = hex(0xF2F4FA)
private val MUTED = hex(0xA8B2D1)
private val RED = hex(0xFF6B6B)

private val STARS = listOf(
    Offset(180f, 84f), Offset(560f, 136f), Offset(820f, 72f), Offset(1080f, 156f),
    Offset(1240f, 88f), Offset(1780f, 104f), Offset(980f, 280f), Offset(680f, 240f),
    Offset(1360f, 380f), Offset(320f, 440f), Offset(1640f, 480f),
)

// Constellation star positions for the 6 prayers arching gracefully over the dunes
private val PRAYER_STARS = listOf(
    Offset(190f, 696f),
    Offset(480f, 644f),
    Offset(790f, 610f),
    Offset(1110f, 616f),
    Offset(1430f, 652f),
    Offset(1730f, 704f),
)

@Composable
private fun LunarSkyBackdrop(hijriDay: Int, urgent: Boolean, nextIdx: Int = -1) {
    val glow = if (urgent) RED else GOLD
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Night Sky Gradient
        drawRect(Brush.verticalGradient(listOf(SKY_TOP, SKY_MID, SKY_LOW)))

        // Moon halo
        val moonCenter = Offset(w * 0.805f, h * 0.27f)
        drawCircle(
            Brush.radialGradient(listOf(glow.copy(alpha = 0.30f), Color.Transparent), moonCenter, 360f),
            360f,
            moonCenter,
        )

        // Subtle starfield
        STARS.forEachIndexed { idx, pt ->
            val r = if (idx % 3 == 0) 3.2f else 2.2f
            drawCircle(INK.copy(alpha = 0.55f), r, pt)
        }

        // Realistic Hijri Moon Disc with Live Lunar Phase (day 1..30)
        val moonR = 148f
        val discPath = Path().apply {
            addOval(Rect(moonCenter.x - moonR, moonCenter.y - moonR, moonCenter.x + moonR, moonCenter.y + moonR))
        }
        drawPath(
            discPath,
            Brush.radialGradient(
                listOf(hex(0xFFFDF7), hex(0xEAE2D0), hex(0xBFB39B)),
                Offset(moonCenter.x - 42f, moonCenter.y - 42f),
                moonR * 1.4f,
            ),
        )
        // Subtle maria craters
        clipPath(discPath) {
            drawCircle(hex(0xC9BEA8).copy(alpha = 0.35f), 28f, Offset(moonCenter.x - 38f, moonCenter.y - 38f))
            drawCircle(hex(0xB8AC95).copy(alpha = 0.28f), 40f, Offset(moonCenter.x + 52f, moonCenter.y + 24f))
            drawCircle(hex(0xB8AC95).copy(alpha = 0.30f), 20f, Offset(moonCenter.x - 16f, moonCenter.y + 60f))

            // Shadow terminator based on Hijri day (1 = thin crescent, 15 = full moon, 29 = waning crescent)
            val d = hijriDay.coerceIn(1, 30)
            val phase = (d - 1) / 29.53 // 0 = new, 0.5 = full, 1 = new
            val lit = (1.0 - cos(phase * 2.0 * PI)) / 2.0 // 0..1 illumination
            if (lit < 0.96) {
                val waxing = phase < 0.5
                val shift = ((lit * 2.0 - 0.12) * moonR).toFloat()
                val shadowX = if (waxing) moonCenter.x - shift - moonR * 0.22f else moonCenter.x + shift + moonR * 0.22f
                drawCircle(hex(0x0B0F22).copy(alpha = 0.82f), moonR * 1.03f, Offset(shadowX, moonCenter.y))
            }
        }

        // Desert Dune Silhouettes along bottom
        val duneBack = Path().apply {
            moveTo(0f, h * 0.76f)
            quadraticTo(w * 0.25f, h * 0.67f, w * 0.54f, h * 0.75f)
            quadraticTo(w * 0.78f, h * 0.80f, w, h * 0.72f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(duneBack, hex(0x131024))

        val duneFront = Path().apply {
            moveTo(0f, h * 0.83f)
            quadraticTo(w * 0.36f, h * 0.76f, w * 0.70f, h * 0.82f)
            quadraticTo(w * 0.88f, h * 0.85f, w, h * 0.80f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(duneFront, hex(0x0B0916))

        // Constellation Line & Stars for the 6 Prayers (only on Home screen when nextIdx >= 0)
        if (nextIdx >= 0) {
            val poly = Path().apply {
                PRAYER_STARS.forEachIndexed { idx, pt ->
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }
            drawPath(
                poly,
                GOLD.copy(alpha = 0.36f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 2.4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                ),
            )
            PRAYER_STARS.forEachIndexed { idx, pt ->
                val isN = idx == nextIdx
                if (isN) {
                    drawCircle(glow.copy(alpha = 0.28f), 28f, pt)
                    drawCircle(glow, 12f, pt)
                } else {
                    drawCircle(INK.copy(alpha = if (idx < nextIdx) 0.45f else 0.9f), 7f, pt)
                }
            }
        }
    }
}

val ThemeLunar = HomeTheme(
    name = "Hijri Lunar Oasis",
    style = PageStyle(
        bg = SKY_TOP, surface = GLASS, surfaceFocus = GLASS_HI, border = LINE, accent = GOLD, text = INK, muted = MUTED,
        red = RED, redBg = hex(0x3A1620),
        display = Fonts.Cormorant, displayWeight = 400, body = Fonts.Sora, arabic = Fonts.Ruwudu, arabicWeight = 700,
        radius = 22, backdrop = { LunarSkyBackdrop(14, false) },
    ),
    home = { m, nav, first -> HomeLunar(m, nav, first) },
)

@Composable
private fun HomeLunar(m: HomeModel, nav: Nav, first: FocusRequester) {
    val c = m.clock
    val n = m.next
    val accent = if (n.urgent) RED else GOLD
    val rows = m.prayers
    val nextIdx = rows.indexOfFirst { it.isNext }.coerceAtLeast(0)

    Box(Modifier.fillMaxSize().background(SKY_TOP)) {
        LunarSkyBackdrop(c.hijri.dayNum, n.urgent, nextIdx = nextIdx)

        // UPPER-LEFT: Serene Floating Clock & Dates
        Column(Modifier.align(Alignment.TopStart).padding(start = 80.dp, top = 56.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Ico.PIN, GOLD, 20)
                Spacer(Modifier.width(10.dp))
                T("${m.location.uppercase()}  ·  NIGHT ${c.hijri.dayNum} OF LUNAR MONTH", Fonts.Sora, 20, MUTED, spacing = 0.2f)
            }
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.Bottom) {
                T(c.time, Fonts.Cormorant, 206, INK, weight = 400, lineHeight = 0.86f)
                Spacer(Modifier.width(16.dp))
                T(c.ampm, Fonts.Cormorant, 56, accent, modifier = Modifier.padding(bottom = 22.dp))
            }
            T(c.date, Fonts.Sora, 32, INK.copy(alpha = 0.88f), weight = 300, modifier = Modifier.padding(top = 18.dp))
            Ar(c.hijri.full, Fonts.Ruwudu, 56, accent, weight = 700, latin = Fonts.Cormorant, latinSize = 46, latinWeight = 500, modifier = Modifier.padding(top = 6.dp))
        }

        // UPPER CENTER-RIGHT: Next Prayer Halo beside the Moon
        Column(
            Modifier.align(Alignment.TopEnd).padding(end = 532.dp, top = 128.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            T("${n.heading}  ·  ${n.time}", Fonts.Sora, 19, MUTED, spacing = 0.24f)
            Ar(
                n.name, Fonts.Ruwudu, 126, INK, weight = 700, lineHeight = 1.2f,
                latin = Fonts.Cormorant, latinSize = 104, latinWeight = 500,
            )
            CountdownGroups(n.groups, accent, Fonts.Cormorant, 102, 500, Fonts.Sora, 15, 0.24f, sepSize = 88, gap = 12)
            val bell = if (n.urgent) RED else MUTED
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Ico.BELL, bell, 20)
                Spacer(Modifier.width(8.dp))
                AlertLine(m, Fonts.Sora, 19, bell, Fonts.Ruwudu, withName = false)
            }
        }

        // CONSTELLATION PRAYER LABELS perched beneath each star across the dune ridge
        rows.forEachIndexed { i, p ->
            val pt = PRAYER_STARS.getOrElse(i) { Offset(960f, 650f) }
            val alpha = if (p.isPast) 0.45f else 1f
            Column(
                Modifier.offset((pt.x - 105f).dp, (pt.y + 22f).dp).width(210.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Ar(
                    p.name, Fonts.Ruwudu, 38, (if (p.isNext) accent else INK).copy(alpha = alpha),
                    weight = 600, latin = Fonts.Sora, latinSize = 24, latinWeight = 600,
                )
                T(p.time, Fonts.Sora, 22, (if (p.isNext) INK else MUTED).copy(alpha = alpha), weight = if (p.isNext) 600 else 400)
            }
        }

        // UNIFIED BOTTOM OASIS GLASS DOCK
        Row(
            Modifier.align(Alignment.BottomCenter)
                .padding(start = 64.dp, end = 64.dp, bottom = 42.dp)
                .fillMaxWidth()
                .height(166.dp)
                .box(GLASS, LINE, 1.5.dp, RoundedCornerShape(32.dp))
                .padding(horizontal = 28.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Left: Pinned Apps + Quran + All Apps + Settings
            Row(Modifier.fillMaxHeight(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                val pinned = m.pinned.take(3)
                pinned.forEachIndexed { idx, app ->
                    Focusable(Modifier.width(176.dp).fillMaxHeight(), onClick = { nav.launch(app) }, focusRequester = if (idx == 0) first else null) { f ->
                        Row(
                            Modifier.matchParentSize().scale(if (f) 1.04f else 1f)
                                .box(if (f) GOLD.copy(alpha = 0.20f) else hexA(0x14FFFFFF), if (f) GOLD else hexA(0x28FFFFFF), if (f) 3.dp else 1.dp, RoundedCornerShape(22.dp))
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            AppImage(app, Modifier.size(56.dp, 42.dp), radius = 8)
                            Spacer(Modifier.width(10.dp))
                            T(app.label, Fonts.Sora, 20, INK, weight = 600, modifier = Modifier.weight(1f, fill = false))
                        }
                    }
                }
                // Quran Pill
                Focusable(Modifier.width(148.dp).fillMaxHeight(), onClick = nav.quran) { f ->
                    Box(
                        Modifier.matchParentSize().scale(if (f) 1.04f else 1f)
                            .box(if (f) GLASS_HI else GOLD.copy(alpha = 0.12f), GOLD, if (f) 3.dp else 1.5.dp, RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Ico.MUSHAF, GOLD, 30, stroke = 1.6f)
                            T("Quran", Fonts.Sora, 19, GOLD, weight = 600)
                        }
                    }
                }
                // All Apps
                Focusable(Modifier.width(124.dp).fillMaxHeight(), onClick = nav.apps, focusRequester = if (pinned.isEmpty()) first else null) { f ->
                    Box(
                        Modifier.matchParentSize().scale(if (f) 1.04f else 1f).let {
                            if (f) it.box(GLASS_HI, GOLD, 3.dp, RoundedCornerShape(22.dp)) else it.dashed(hexA(0x48FFFFFF), 22.dp)
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Ico.GRID, if (f) GOLD else MUTED, 28)
                            T("Apps", Fonts.Sora, 18, if (f) INK else MUTED)
                        }
                    }
                }
                // Settings
                Focusable(Modifier.width(96.dp).fillMaxHeight(), onClick = nav.settings) { f ->
                    Box(
                        Modifier.matchParentSize().scale(if (f) 1.04f else 1f).let {
                            if (f) it.box(GLASS_HI, GOLD, 3.dp, RoundedCornerShape(22.dp)) else it.dashed(hexA(0x48FFFFFF), 22.dp)
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Ico.GEAR, if (f) GOLD else MUTED, 30)
                    }
                }
            }

            // Right: Live Match Pill
            MatchesCard(nav, Modifier.weight(1f).fillMaxHeight(), radius = 22, bg = hexA(0x12FFFFFF), bgFocus = GLASS_HI, border = hexA(0x22FFFFFF), focusBorder = GOLD) {
                MatchesLunar(m)
            }
        }
    }
}

@Composable
private fun MatchesLunar(m: HomeModel) {
    val list = m.homeMatches
    Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
        if (list.isEmpty()) {
            NoMatches(m, Fonts.Sora, 22, MUTED)
        } else {
            val x = list.first()
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    StatusChip(x, m, Fonts.Sora, 17, RED, RED, hex(0x3D1822), MUTED, GOLD)
                    Spacer(Modifier.weight(1f))
                    T("ALL MATCHES  ›", Fonts.Sora, 16, GOLD, spacing = 0.14f)
                }
                BigScoreLine(x, Modifier.fillMaxWidth(), Fonts.Sora, 22, INK, Fonts.Cormorant, 34, 600, GOLD, MUTED, logo = 30, nameWeight = 500)
            }
        }
    }
}
