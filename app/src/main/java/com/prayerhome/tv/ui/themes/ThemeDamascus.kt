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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import com.prayerhome.tv.ui.box
import com.prayerhome.tv.ui.dashed
import com.prayerhome.tv.ui.hex

private val BG = hex(0x13161A)
private val CARD = hex(0x1B2026)
private val CARD_HI = hex(0x183436)
private val LINE = hex(0x2F3840)
private val WATER = hex(0x1B948F)
private val WATER_BRIGHT = hex(0x52C4BE)
private val WATER_DEEP = hex(0x0E3336)
private val GOLD = hex(0xCFA355)
private val GOLD_BRIGHT = hex(0xE8C478)
private val INK = hex(0xF4EFE6)
private val MUTED = hex(0x9BA6B0)
private val PAST = hex(0x646D77)
private val RED = hex(0xFF5A5F)

@Composable
private fun AbluqBands() {
    Canvas(Modifier.fillMaxSize()) {
        val band = 22f
        val tile = 48f
        var x = 0f
        var alt = false
        while (x < size.width) {
            val c = if (alt) hex(0x0A0C0E).copy(alpha = 0.55f) else INK.copy(alpha = 0.14f)
            drawRect(c, Offset(x, 0f), Size(tile, band))
            drawRect(c, Offset(x, size.height - band), Size(tile, band))
            x += tile
            alt = !alt
        }
    }
}

@Composable
private fun CourtyardFountain(urgent: Boolean) {
    val ring = if (urgent) RED else WATER
    val basin = if (urgent) hex(0x361318) else WATER_DEEP
    Canvas(Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val guide = GOLD.copy(alpha = 0.14f)
        drawLine(guide, Offset(0f, 0f), Offset(size.width, size.height), 1.2f)
        drawLine(guide, Offset(size.width, 0f), Offset(0f, size.height), 1.2f)
        drawLine(guide, Offset(cx, 0f), Offset(cx, size.height), 1.2f)
        drawLine(guide, Offset(0f, cy), Offset(size.width, cy), 1.2f)

        val sq = 576f
        val topLeft = Offset(cx - sq / 2f, cy - sq / 2f)
        val sz = Size(sq, sq)
        val cr = CornerRadius(28f, 28f)
        drawRoundRect(hex(0x1C2228), topLeft, sz, cr)
        drawRoundRect(GOLD, topLeft, sz, cr, style = Stroke(4f))
        rotate(45f, Offset(cx, cy)) {
            drawRoundRect(hex(0x182026), topLeft, sz, cr)
            drawRoundRect(GOLD, topLeft, sz, cr, style = Stroke(4f))
        }
        drawCircle(basin, 266f, Offset(cx, cy))
        drawCircle(ring, 266f, Offset(cx, cy), style = Stroke(5f))
        drawCircle(
            INK.copy(alpha = 0.35f),
            236f,
            Offset(cx, cy),
            style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f))),
        )
        drawCircle(ring.copy(alpha = 0.35f), 192f, Offset(cx, cy), style = Stroke(2f))
    }
}

val ThemeDamascus = HomeTheme(
    name = "Damascus Fountain",
    style = PageStyle(
        bg = BG, surface = CARD, surfaceFocus = CARD_HI, border = LINE, accent = WATER_BRIGHT, text = INK, muted = MUTED,
        red = RED, redBg = hex(0x361318),
        display = Fonts.Cormorant, displayWeight = 600, body = Fonts.Jost, arabic = Fonts.Amiri, arabicWeight = 700,
        radius = 20, backdrop = { AbluqBands() },
    ),
    home = { m, nav, first -> HomeDamascus(m, nav, first) },
)

@Composable
private fun HomeDamascus(m: HomeModel, nav: Nav, first: FocusRequester) {
    val c = m.clock
    val n = m.next
    val cd = if (n.urgent) RED else GOLD_BRIGHT
    val water = if (n.urgent) RED else WATER

    Box(Modifier.fillMaxSize().background(BG)) {
        AbluqBands()
        CourtyardFountain(n.urgent)

        // CENTERPIECE: Octagonal Fountain Content (Clock + Next Prayer + Countdown)
        Column(
            Modifier.align(Alignment.Center).size(500.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                T(c.time, Fonts.Cormorant, 96, INK, weight = 600, lineHeight = 0.9f)
                Spacer(Modifier.width(8.dp))
                T(c.ampm, Fonts.Cormorant, 30, GOLD, weight = 600, modifier = Modifier.padding(bottom = 12.dp))
            }
            Box(Modifier.padding(vertical = 14.dp).width(160.dp).height(1.5.dp).background(GOLD.copy(alpha = 0.55f)))
            T("${n.heading} · ${n.time}", Fonts.Jost, 18, WATER_BRIGHT, spacing = 0.24f)
            Ar(
                n.name, Fonts.Amiri, 92, INK, weight = 700, lineHeight = 1.15f,
                latin = Fonts.Cormorant, latinSize = 84, latinWeight = 600, fit = true,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            CountdownGroups(n.groups, cd, Fonts.Cormorant, 82, 600, Fonts.Jost, 16, 0.24f, sepSize = 72, gap = 12)
        }

        // QUADRANT 1: TOP-LEFT (Location, Dates & Chime Pill)
        Column(
            Modifier.align(Alignment.TopStart).padding(start = 64.dp, top = 56.dp).width(580.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Ico.PIN, GOLD, 22)
                Spacer(Modifier.width(10.dp))
                T("${m.location.uppercase()} · ${m.methodLabel.uppercase()}", Fonts.Jost, 20, GOLD, weight = 600, spacing = 0.16f)
            }
            T(c.date, Fonts.Jost, 38, INK, weight = 400)
            Ar(c.hijri.full, Fonts.Amiri, 52, WATER_BRIGHT, weight = 700, latin = Fonts.Cormorant, latinSize = 44, latinWeight = 600)
            val bellColor = if (n.urgent) RED else MUTED
            Row(
                Modifier.padding(top = 6.dp).box(CARD, LINE, 1.dp, RoundedCornerShape(999.dp)).padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Ico.BELL, bellColor, 20)
                Spacer(Modifier.width(10.dp))
                AlertLine(m, Fonts.Jost, 20, bellColor, Fonts.Amiri, withName = true)
            }
        }

        // QUADRANT 2: TOP-RIGHT (Courtyard Match Plaque)
        Column(
            Modifier.align(Alignment.TopEnd).padding(end = 64.dp, top = 56.dp).width(580.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader("MY TEAMS", Fonts.Jost, 18, MUTED, GOLD, spacing = 0.24f)
            MatchesCard(nav, Modifier.fillMaxWidth().height(236.dp), radius = 22, bg = CARD, bgFocus = CARD_HI, border = LINE, focusBorder = WATER_BRIGHT) {
                MatchesDamascus(m)
            }
        }

        // QUADRANT 3: BOTTOM-LEFT (2x3 Prayer Courtyard Grid)
        Column(
            Modifier.align(Alignment.BottomStart).padding(start = 64.dp, bottom = 54.dp).width(588.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            T("DAILY PRAYERS", Fonts.Jost, 18, MUTED, spacing = 0.24f)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                m.prayers.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { p ->
                            val bg = if (p.isNext) (if (n.urgent) hex(0x361318) else WATER_DEEP) else CARD
                            val bd = if (p.isNext) water else LINE
                            val nameColor = if (p.isNext) WATER_BRIGHT else if (p.isPast) PAST else INK
                            val timeColor = if (p.isNext) INK else if (p.isPast) PAST else MUTED
                            Row(
                                Modifier.weight(1f).height(76.dp).box(bg, bd, if (p.isNext) 2.5.dp else 1.dp, RoundedCornerShape(16.dp)).padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Ar(
                                    p.name, Fonts.Amiri, 36, nameColor,
                                    weight = 700, latin = Fonts.Jost, latinSize = 24, latinWeight = 600,
                                )
                                T(p.time, Fonts.Jost, 24, timeColor, weight = if (p.isNext) 600 else 500)
                            }
                        }
                    }
                }
            }
        }

        // QUADRANT 4: BOTTOM-RIGHT (Inlaid Apps + Quran + Settings)
        Column(
            Modifier.align(Alignment.BottomEnd).padding(end = 64.dp, bottom = 54.dp).width(580.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            T("APPS & TOOLS", Fonts.Jost, 18, MUTED, spacing = 0.24f)
            Row(Modifier.fillMaxWidth().height(152.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                val pinned = m.pinned.take(3)
                pinned.forEachIndexed { idx, app ->
                    Focusable(Modifier.weight(1f).fillMaxHeight(), onClick = { nav.launch(app) }, focusRequester = if (idx == 0) first else null) { f ->
                        Box(
                            Modifier.matchParentSize().scale(if (f) 1.04f else 1f)
                                .box(if (f) CARD_HI else CARD, if (f) WATER_BRIGHT else LINE, if (f) 3.dp else 1.dp, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            AppArt(app, Fonts.Jost, 20, INK, 16, wide = false, labelWeight = 500)
                        }
                    }
                }
                repeat(3 - pinned.size) { Spacer(Modifier.weight(1f)) }
            }
            Row(Modifier.fillMaxWidth().height(72.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                DamascusToolBtn(Modifier.weight(1f).fillMaxHeight(), if (m.pinned.isEmpty()) first else null, Ico.GRID, "All apps", false, nav.apps)
                DamascusToolBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.MUSHAF, "Quran", true, nav.quran)
                DamascusToolBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.GEAR, "Settings", false, nav.settings)
            }
        }
    }
}

@Composable
private fun DamascusToolBtn(modifier: Modifier, fr: FocusRequester?, ico: String, label: String, goldAccent: Boolean, onClick: () -> Unit) {
    Focusable(modifier, onClick = onClick, focusRequester = fr) { f ->
        val shape = RoundedCornerShape(14.dp)
        Box(
            Modifier.matchParentSize().scale(if (f) 1.04f else 1f).let {
                when {
                    f -> it.box(CARD_HI, WATER_BRIGHT, 3.dp, shape)
                    goldAccent -> it.box(hex(0x1F2830), GOLD, 1.5.dp, shape)
                    else -> it.dashed(hex(0x4E5B66), 14.dp)
                }
            },
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(ico, if (f) WATER_BRIGHT else if (goldAccent) GOLD else MUTED, 24, stroke = 1.6f)
                T(label, Fonts.Jost, 22, if (f) INK else if (goldAccent) GOLD else MUTED, weight = if (goldAccent) 600 else 500)
            }
        }
    }
}

@Composable
private fun MatchesDamascus(m: HomeModel) {
    val list = m.homeMatches
    Column(Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 20.dp), verticalArrangement = Arrangement.SpaceBetween) {
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                NoMatches(m, Fonts.Jost, 24, MUTED)
            }
            return
        }
        val first = list.first()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StatusChip(first, m, Fonts.Jost, 19, RED, RED, hex(0x38151B), MUTED, WATER_BRIGHT)
            Spacer(Modifier.weight(1f))
            T(first.league.uppercase(), Fonts.Jost, 17, MUTED, spacing = 0.14f)
        }
        BigScoreLine(first, Modifier.fillMaxWidth(), Fonts.Jost, 26, INK, Fonts.Cormorant, 40, 600, WATER_BRIGHT, MUTED, logo = 36, nameWeight = 500)
        val second = list.getOrNull(1)
        if (second != null) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(LINE))
            SmallMatchLine(second, m, Fonts.Jost, 20, INK, MUTED, logo = 24, scoreColor = GOLD, liveColor = RED)
        } else {
            Spacer(Modifier.height(4.dp))
        }
    }
}
