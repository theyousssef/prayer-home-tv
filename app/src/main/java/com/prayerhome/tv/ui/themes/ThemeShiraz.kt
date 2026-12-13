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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.prayerhome.tv.ui.archShape
import com.prayerhome.tv.ui.box
import com.prayerhome.tv.ui.dashed
import com.prayerhome.tv.ui.hex
import com.prayerhome.tv.ui.hexA

private val BG = hex(0x110B16)
private val ARCH_BG = hex(0x1B1024)
private val CARD = hexA(0x14FFFFFF)
private val CARD_HI = hex(0x2F1B38)
private val LINE = hexA(0x28FFFFFF)
private val ROSE = hex(0xE05A8A)
private val TEAL = hex(0x28B8B8)
private val AMBER = hex(0xF2B441)
private val VIOLET = hex(0x8B5CF6)
private val GOLD_RIM = hex(0xD9A443)
private val INK = hex(0xFAF2EA)
private val MUTED = hex(0xB7A4C2)
private val PAST = hex(0x6E5F7A)
private val RED = hex(0xFF4E5B)

private val PRAYER_GEMS = listOf(
    hex(0x6366F1), // Fajr — Indigo
    hex(0xF59E0B), // Sunrise — Amber
    hex(0xEAB308), // Dhuhr — Saffron Gold
    hex(0x2DD4BF), // Asr — Persian Turquoise
    hex(0xF472B6), // Maghrib — Shiraz Rose
    hex(0xA78BFA), // Isha — Amethyst Violet
)

@Composable
private fun PrismLightShafts() {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val beam1 = Path().apply {
            moveTo(w * 0.32f, h * 0.08f); lineTo(w * 0.86f, h); lineTo(w * 0.60f, h); lineTo(w * 0.29f, h * 0.37f); close()
        }
        val beam2 = Path().apply {
            moveTo(w * 0.32f, h * 0.30f); lineTo(w * 0.69f, h); lineTo(w * 0.48f, h); lineTo(w * 0.29f, h * 0.60f); close()
        }
        val beam3 = Path().apply {
            moveTo(w * 0.32f, h * 0.50f); lineTo(w * 0.56f, h); lineTo(w * 0.39f, h); lineTo(w * 0.29f, h * 0.76f); close()
        }
        drawPath(beam1, ROSE.copy(alpha = 0.09f))
        drawPath(beam2, TEAL.copy(alpha = 0.09f))
        drawPath(beam3, AMBER.copy(alpha = 0.08f))
    }
}

val ThemeShiraz = HomeTheme(
    name = "Shiraz Stained Glass",
    style = PageStyle(
        bg = BG, surface = hex(0x1D1326), surfaceFocus = CARD_HI, border = hex(0x39254A), accent = ROSE, text = INK, muted = MUTED,
        red = RED, redBg = hex(0x3B1220),
        display = Fonts.Fraunces, displayWeight = 400, body = Fonts.Figtree, arabic = Fonts.ElMessiri, arabicWeight = 700,
        radius = 22, backdrop = { PrismLightShafts() },
    ),
    home = { m, nav, first -> HomeShiraz(m, nav, first) },
)

@Composable
private fun HomeShiraz(m: HomeModel, nav: Nav, first: FocusRequester) {
    val c = m.clock
    val n = m.next
    val hi = if (n.urgent) RED else ROSE
    val cdColor = if (n.urgent) RED else AMBER

    Box(Modifier.fillMaxSize().background(BG)) {
        PrismLightShafts()

        Row(Modifier.fillMaxSize()) {
            // LEFT 35%: Tall Arched Kaleidoscope Stained-Glass Window
            Box(Modifier.width(672.dp).fillMaxHeight().padding(start = 52.dp, top = 44.dp, bottom = 44.dp, end = 28.dp)) {
                val windowShape = archShape(300f, 300f, 32f)
                Box(
                    Modifier.fillMaxSize().box(ARCH_BG, GOLD_RIM, 4.dp, windowShape).clip(windowShape),
                ) {
                    // Kaleidoscope Stained-Glass Mosaic Panes
                    Canvas(Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val p1 = Path().apply { moveTo(w * 0.5f, h * 0.02f); lineTo(w * 0.90f, h * 0.24f); lineTo(w * 0.5f, h * 0.42f); lineTo(w * 0.10f, h * 0.24f); close() }
                        val p2 = Path().apply { moveTo(w * 0.5f, h * 0.02f); lineTo(w * 0.74f, h * 0.15f); lineTo(w * 0.5f, h * 0.28f); lineTo(w * 0.26f, h * 0.15f); close() }
                        val p3 = Path().apply { moveTo(w * 0.10f, h * 0.24f); lineTo(w * 0.5f, h * 0.42f); lineTo(w * 0.10f, h * 0.62f); close() }
                        val p4 = Path().apply { moveTo(w * 0.90f, h * 0.24f); lineTo(w * 0.5f, h * 0.42f); lineTo(w * 0.90f, h * 0.62f); close() }
                        val p5 = Path().apply { moveTo(w * 0.5f, h * 0.58f); lineTo(w * 0.94f, h * 0.80f); lineTo(w * 0.5f, h * 0.98f); lineTo(w * 0.06f, h * 0.80f); close() }
                        drawPath(p1, ROSE.copy(alpha = 0.26f))
                        drawPath(p2, AMBER.copy(alpha = 0.30f))
                        drawPath(p3, TEAL.copy(alpha = 0.22f))
                        drawPath(p4, hex(0x6366F1).copy(alpha = 0.24f))
                        drawPath(p5, ROSE.copy(alpha = 0.18f))
                        drawCircle(hex(0xF8E1B4).copy(alpha = 0.45f), w * 0.18f, Offset(w * 0.5f, h * 0.22f), style = Stroke(2.5f))
                        drawCircle(AMBER.copy(alpha = 0.35f), w * 0.10f, Offset(w * 0.5f, h * 0.22f), style = Stroke(2f))
                    }

                    // Window Foreground: Top Label, Inset Glowing Next Prayer, Chime Line
                    Column(
                        Modifier.fillMaxSize().padding(horizontal = 36.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        T("${n.heading}  ·  ${n.time}", Fonts.Figtree, 20, hex(0xF8E1B4), weight = 600, spacing = 0.24f, modifier = Modifier.padding(top = 64.dp))

                        Column(
                            Modifier.fillMaxWidth().box(hexA(0xBF110B16), hi, 2.5.dp, RoundedCornerShape(28.dp)).padding(horizontal = 28.dp, vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Ar(
                                n.name, Fonts.ElMessiri, 108, INK, weight = 700, lineHeight = 1.15f,
                                latin = Fonts.Fraunces, latinSize = 90, latinWeight = 500, fit = true,
                            )
                            CountdownGroups(n.groups, cdColor, Fonts.Fraunces, 98, 500, Fonts.Figtree, 17, 0.24f, sepSize = 86, gap = 14)
                        }

                        val bell = if (n.urgent) RED else hex(0xE8D5EE)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Ico.BELL, bell, 22)
                            Spacer(Modifier.width(10.dp))
                            AlertLine(m, Fonts.Figtree, 20, bell, Fonts.ElMessiri, withName = false)
                        }
                    }
                }
            }

            // RIGHT 65%: Sunlit Prismatic Sanctuary Wall
            Column(
                Modifier.weight(1f).fillMaxHeight().padding(start = 24.dp, end = 64.dp, top = 52.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top Row: Clock on Left, Dates on Right
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Ico.PIN, ROSE, 20)
                            Spacer(Modifier.width(10.dp))
                            T("${m.location.uppercase()}  ·  ${m.methodLabel.uppercase()}", Fonts.Figtree, 20, hex(0xD898B8), weight = 600, spacing = 0.18f)
                        }
                        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Bottom) {
                            T(c.time, Fonts.Fraunces, 184, INK, weight = 400, lineHeight = 0.88f)
                            Spacer(Modifier.width(14.dp))
                            T(c.ampm, Fonts.Fraunces, 52, TEAL, modifier = Modifier.padding(bottom = 20.dp))
                        }
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                        T(c.date, Fonts.Figtree, 30, INK.copy(alpha = 0.88f), weight = 400)
                        Ar(c.hijri.full, Fonts.ElMessiri, 48, AMBER, weight = 700, latin = Fonts.Fraunces, latinSize = 40, latinWeight = 400)
                    }
                }

                // Prismatic Rainbow Glass Divider
                Box(
                    Modifier.fillMaxWidth().height(3.dp)
                        .background(Brush.horizontalGradient(listOf(ROSE, AMBER, TEAL, VIOLET))),
                )

                // 6 Gemstone Prayers (Each Prayer Has Its Own Stained-Glass Diamond Hue)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    m.prayers.forEachIndexed { i, p ->
                        val gem = PRAYER_GEMS.getOrElse(i) { TEAL }
                        val borderC = if (p.isNext) (if (n.urgent) RED else gem) else LINE
                        val cardBg = if (p.isNext) gem.copy(alpha = 0.16f) else CARD
                        val gemAlpha = if (p.isPast) 0.45f else 1f
                        val nameColor = if (p.isNext) INK else if (p.isPast) PAST else hex(0xE2D4E8)
                        val timeColor = if (p.isNext) gem else if (p.isPast) PAST else MUTED
                        Column(
                            Modifier.weight(1f).height(166.dp)
                                .box(cardBg, borderC, if (p.isNext) 3.dp else 1.dp, RoundedCornerShape(22.dp))
                                .padding(vertical = 18.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Canvas(Modifier.size(18.dp)) {
                                rotate(45f) { drawRect(gem.copy(alpha = gemAlpha)) }
                            }
                            Ar(
                                p.name, Fonts.ElMessiri, 36, nameColor,
                                weight = 700, latin = Fonts.Figtree, latinSize = 24, latinWeight = 600,
                            )
                            T(p.time, Fonts.Figtree, 24, timeColor, weight = 600)
                        }
                    }
                }

                // Bottom Row: Apps + Matches
                Row(Modifier.fillMaxWidth().height(238.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    // Apps + Tools
                    Column(Modifier.weight(1.18f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            val pinned = m.pinned.take(3)
                            pinned.forEachIndexed { idx, app ->
                                Focusable(Modifier.weight(1f).fillMaxHeight(), onClick = { nav.launch(app) }, focusRequester = if (idx == 0) first else null) { f ->
                                    Box(
                                        Modifier.matchParentSize().scale(if (f) 1.04f else 1f)
                                            .box(if (f) ROSE.copy(alpha = 0.24f) else CARD, if (f) ROSE else LINE, if (f) 3.dp else 1.dp, RoundedCornerShape(22.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        AppArt(app, Fonts.Figtree, 21, INK, 18, wide = false, labelWeight = 600)
                                    }
                                }
                            }
                            repeat(3 - pinned.size) { Spacer(Modifier.weight(1f)) }
                        }
                        Row(Modifier.fillMaxWidth().height(72.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            ShirazToolBtn(Modifier.weight(1f).fillMaxHeight(), if (m.pinned.isEmpty()) first else null, Ico.GRID, "All apps", false, nav.apps)
                            ShirazToolBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.MUSHAF, "Quran", true, nav.quran)
                            ShirazToolBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.GEAR, "Settings", false, nav.settings)
                        }
                    }

                    // Translucent Stained-Glass Matches Card
                    MatchesCard(nav, Modifier.weight(1f).fillMaxHeight(), radius = 24, bg = CARD, bgFocus = CARD_HI, border = LINE, focusBorder = TEAL) {
                        MatchesShiraz(m)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShirazToolBtn(modifier: Modifier, fr: FocusRequester?, ico: String, label: String, amber: Boolean, onClick: () -> Unit) {
    Focusable(modifier, onClick = onClick, focusRequester = fr) { f ->
        val shape = RoundedCornerShape(18.dp)
        Box(
            Modifier.matchParentSize().scale(if (f) 1.04f else 1f).let {
                when {
                    f -> it.box(CARD_HI, ROSE, 3.dp, shape)
                    amber -> it.box(AMBER.copy(alpha = 0.14f), AMBER, 1.5.dp, shape)
                    else -> it.dashed(hexA(0x42FFFFFF), 18.dp)
                }
            },
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(ico, if (f) ROSE else if (amber) AMBER else MUTED, 24, stroke = 1.6f)
                T(label, Fonts.Figtree, 21, if (f) INK else if (amber) AMBER else MUTED, weight = 600)
            }
        }
    }
}

@Composable
private fun MatchesShiraz(m: HomeModel) {
    val list = m.homeMatches
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.SpaceBetween) {
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                NoMatches(m, Fonts.Figtree, 23, MUTED)
            }
            return
        }
        val first = list.first()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StatusChip(first, m, Fonts.Figtree, 18, RED, RED, hex(0x3B1220), MUTED, TEAL)
            Spacer(Modifier.weight(1f))
            T("ALL MATCHES  ›", Fonts.Figtree, 17, TEAL, weight = 600, spacing = 0.16f)
        }
        BigScoreLine(first, Modifier.fillMaxWidth(), Fonts.Figtree, 24, INK, Fonts.Fraunces, 36, 500, AMBER, MUTED, logo = 32, nameWeight = 600)
        val second = list.getOrNull(1)
        if (second != null) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(LINE))
            SmallMatchLine(second, m, Fonts.Figtree, 20, INK, MUTED, logo = 22, scoreColor = AMBER, liveColor = RED)
        } else {
            Spacer(Modifier.height(4.dp))
        }
    }
}
