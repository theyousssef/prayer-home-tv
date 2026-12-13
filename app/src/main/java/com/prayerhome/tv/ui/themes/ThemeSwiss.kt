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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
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

private val PAPER = hex(0xF6F3EC)
private val EMERALD = hex(0x0E3C2D)
private val URGENT_BG = hex(0x7A151B)
private val OBSIDIAN = hex(0x121212)
private val CARD_DARK = hex(0x1A1A1A)
private val CARD_DARK_HI = hex(0x1F352D)
private val LINE_DARK = hex(0x282828)
private val GOLD = hex(0xD9B25F)
private val INK_DARK = hex(0x121212)
private val MUTED_LIGHT = hex(0x5A564E)
private val MUTED_DARK = hex(0x949494)
private val PAST = hex(0x636363)
private val RED = hex(0xDC453E)

val ThemeSwiss = HomeTheme(
    name = "Swiss Muqarnas",
    style = PageStyle(
        bg = OBSIDIAN, surface = CARD_DARK, surfaceFocus = CARD_DARK_HI, border = LINE_DARK, accent = GOLD, text = PAPER, muted = MUTED_DARK,
        red = RED, redBg = hex(0x3B1114),
        display = Fonts.Archivo, displayWeight = 600, body = Fonts.Archivo, arabic = Fonts.Kufam, arabicWeight = 600,
        numbers = Fonts.JetBrains, numbersWeight = 500, radius = 0, labelSpacing = 0.24f,
    ),
    home = { m, nav, first -> HomeSwiss(m, nav, first) },
)

@Composable
private fun MuqarnasFooter(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val outer = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.7f); lineTo(w * 0.14f, h * 0.7f)
            lineTo(w * 0.14f, h * 0.46f); lineTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.32f, h * 0.22f); lineTo(w * 0.68f, h * 0.22f)
            lineTo(w * 0.68f, h * 0.46f); lineTo(w * 0.86f, h * 0.46f)
            lineTo(w * 0.86f, h * 0.7f); lineTo(w, h * 0.7f)
            lineTo(w, h); close()
        }
        val inner = Path().apply {
            moveTo(w * 0.08f, h)
            lineTo(w * 0.08f, h * 0.8f); lineTo(w * 0.24f, h * 0.8f)
            lineTo(w * 0.24f, h * 0.58f); lineTo(w * 0.76f, h * 0.58f)
            lineTo(w * 0.76f, h * 0.8f); lineTo(w * 0.92f, h * 0.8f)
            lineTo(w * 0.92f, h); close()
        }
        drawPath(outer, GOLD.copy(alpha = 0.18f))
        drawPath(inner, GOLD.copy(alpha = 0.30f))
    }
}

@Composable
private fun HomeSwiss(m: HomeModel, nav: Nav, first: FocusRequester) {
    val c = m.clock
    val n = m.next
    val parts = c.time.split(":")
    val hh = parts.getOrElse(0) { "12" }.padStart(2, '0')
    val mm = parts.getOrElse(1) { "00" }

    Row(Modifier.fillMaxSize()) {
        // COLUMN 1: ALABASTER WHITE (Stacked Monumental Poster Clock + Editorial Match Block)
        Column(
            Modifier.width(720.dp).fillMaxHeight().background(PAPER).padding(horizontal = 56.dp, vertical = 52.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            T("${m.location.uppercase()} · ${m.methodLabel.uppercase()}", Fonts.Archivo, 20, MUTED_LIGHT, weight = 600, spacing = 0.22f)

            Column {
                Row(verticalAlignment = Alignment.Top) {
                    T(hh, Fonts.Archivo, 236, INK_DARK, weight = 600, lineHeight = 0.84f, spacing = -0.05f)
                    Spacer(Modifier.width(20.dp))
                    Box(Modifier.padding(top = 12.dp).background(INK_DARK).padding(horizontal = 18.dp, vertical = 8.dp)) {
                        T(c.ampm, Fonts.Archivo, 28, PAPER, weight = 600, spacing = 0.14f)
                    }
                }
                T(mm, Fonts.Archivo, 236, EMERALD, weight = 400, lineHeight = 0.86f, spacing = -0.05f)
                Box(Modifier.padding(top = 28.dp, bottom = 20.dp).fillMaxWidth().height(3.dp).background(INK_DARK))
                T(c.date, Fonts.Archivo, 30, INK_DARK, weight = 600)
                Ar(c.hijri.full, Fonts.Kufam, 40, EMERALD, weight = 600, latin = Fonts.Archivo, latinSize = 32, latinWeight = 500, modifier = Modifier.padding(top = 6.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.fillMaxWidth().height(3.dp).background(INK_DARK))
                MatchesCard(nav, Modifier.fillMaxWidth().height(176.dp), radius = 0, bg = Color.Transparent, bgFocus = hex(0xEAE5D9), border = Color.Transparent, focusBorder = EMERALD, shape = RectangleShape) {
                    MatchesSwiss(m)
                }
            }
        }

        // COLUMN 2: DEEP FOREST EMERALD (Monumental Next Prayer Tower + Stepped Muqarnas)
        Box(Modifier.width(592.dp).fillMaxHeight().background(if (n.urgent) URGENT_BG else EMERALD)) {
            MuqarnasFooter(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(210.dp))
            Column(
                Modifier.fillMaxSize().padding(start = 48.dp, end = 48.dp, top = 52.dp, bottom = 200.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                T("${n.heading} · ${n.time}", Fonts.Archivo, 20, GOLD, weight = 600, spacing = 0.24f)
                Column {
                    Ar(
                        n.name, Fonts.Kufam, 128, PAPER, weight = 600, lineHeight = 1.15f,
                        latin = Fonts.Archivo, latinSize = 108, latinWeight = 600, fit = true,
                    )
                    Box(Modifier.padding(vertical = 28.dp).fillMaxWidth().height(2.dp).background(GOLD.copy(alpha = 0.45f)))
                    CountdownGroups(
                        n.groups, GOLD, Fonts.JetBrains, 114, 500, Fonts.Archivo, 18, 0.24f, sepSize = 98, gap = 14,
                        labelColor = PAPER.copy(alpha = 0.72f),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Ico.BELL, PAPER.copy(alpha = 0.85f), 22)
                    Spacer(Modifier.width(12.dp))
                    AlertLine(m, Fonts.Archivo, 21, PAPER.copy(alpha = 0.88f), Fonts.Kufam, withName = false)
                }
            }
        }

        // COLUMN 3: MATTE OBSIDIAN (Vertical Prayer Schedule + Sharp 0px Launcher Grid)
        Column(
            Modifier.weight(1f).fillMaxHeight().background(OBSIDIAN).padding(horizontal = 46.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                T("SCHEDULE", Fonts.Archivo, 19, MUTED_DARK, weight = 600, spacing = 0.24f, modifier = Modifier.padding(bottom = 8.dp))
                m.prayers.forEach { p ->
                    val rowBg = if (p.isNext) (if (n.urgent) hex(0x3B1114) else hex(0x1B3128)) else Color.Transparent
                    val bar = if (p.isNext) GOLD else Color.Transparent
                    val nameColor = if (p.isNext) GOLD else if (p.isPast) PAST else PAPER
                    val timeColor = if (p.isNext) PAPER else if (p.isPast) PAST else MUTED_DARK
                    Column {
                        Row(
                            Modifier.fillMaxWidth().height(72.dp).background(rowBg),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.width(8.dp).fillMaxHeight().background(bar))
                            Row(
                                Modifier.weight(1f).padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Ar(
                                    p.name, Fonts.Kufam, 34, nameColor,
                                    weight = 600, latin = Fonts.Archivo, latinSize = 26, latinWeight = 600,
                                )
                                T(p.time, Fonts.JetBrains, 26, timeColor, weight = if (p.isNext) 500 else 400)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(LINE_DARK))
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                T("LAUNCHER", Fonts.Archivo, 19, MUTED_DARK, weight = 600, spacing = 0.24f)
                val pinned = m.pinned.take(3)
                Row(Modifier.fillMaxWidth().height(126.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (i in 0..1) {
                        val app = pinned.getOrNull(i)
                        if (app != null) {
                            SwissAppBox(Modifier.weight(1f).fillMaxHeight(), if (i == 0) first else null, app) { nav.launch(app) }
                        } else Spacer(Modifier.weight(1f))
                    }
                }
                Row(Modifier.fillMaxWidth().height(126.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val third = pinned.getOrNull(2)
                    if (third != null) {
                        SwissAppBox(Modifier.weight(1f).fillMaxHeight(), null, third) { nav.launch(third) }
                    } else Spacer(Modifier.weight(1f))
                    Focusable(Modifier.weight(1f).fillMaxHeight(), onClick = nav.quran) { f ->
                        Box(
                            Modifier.matchParentSize().scale(if (f) 1.03f else 1f)
                                .box(if (f) CARD_DARK_HI else EMERALD, GOLD, if (f) 3.dp else 1.5.dp, RectangleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Ico.MUSHAF, GOLD, 28, stroke = 1.6f)
                                T("Quran", Fonts.Archivo, 24, GOLD, weight = 600)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().height(68.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SwissSysBtn(Modifier.weight(1f).fillMaxHeight(), if (pinned.isEmpty()) first else null, Ico.GRID, "ALL APPS", nav.apps)
                    SwissSysBtn(Modifier.weight(1f).fillMaxHeight(), null, Ico.GEAR, "SETTINGS", nav.settings)
                }
            }
        }
    }
}

@Composable
private fun SwissAppBox(modifier: Modifier, fr: FocusRequester?, app: com.prayerhome.tv.apps.AppEntry, onClick: () -> Unit) {
    Focusable(modifier, onClick = onClick, focusRequester = fr) { f ->
        Box(
            Modifier.matchParentSize().scale(if (f) 1.03f else 1f)
                .box(if (f) hex(0x222222) else CARD_DARK, if (f) GOLD else LINE_DARK, if (f) 3.dp else 1.dp, RectangleShape),
            contentAlignment = Alignment.Center,
        ) {
            AppArt(app, Fonts.Archivo, 21, PAPER, 0, wide = true, labelWeight = 600)
        }
    }
}

@Composable
private fun SwissSysBtn(modifier: Modifier, fr: FocusRequester?, ico: String, label: String, onClick: () -> Unit) {
    Focusable(modifier, onClick = onClick, focusRequester = fr) { f ->
        Box(
            Modifier.matchParentSize().scale(if (f) 1.03f else 1f).let {
                if (f) it.box(CARD_DARK_HI, GOLD, 3.dp, RectangleShape) else it.dashed(hex(0x464646), 0.dp)
            },
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(ico, if (f) GOLD else MUTED_DARK, 22)
                T(label, Fonts.Archivo, 19, if (f) PAPER else MUTED_DARK, weight = 600, spacing = 0.16f)
            }
        }
    }
}

@Composable
private fun MatchesSwiss(m: HomeModel) {
    val list = m.homeMatches
    Column(Modifier.fillMaxSize().padding(vertical = 14.dp, horizontal = 8.dp), verticalArrangement = Arrangement.SpaceBetween) {
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                NoMatches(m, Fonts.Archivo, 24, MUTED_LIGHT)
            }
            return
        }
        val first = list.first()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StatusChip(first, m, Fonts.Archivo, 19, RED, RED, hex(0xF6D9D5), MUTED_LIGHT, EMERALD)
            Spacer(Modifier.weight(1f))
            T("ALL MATCHES  ›", Fonts.Archivo, 18, INK_DARK, weight = 600, spacing = 0.16f)
        }
        BigScoreLine(first, Modifier.fillMaxWidth(), Fonts.Archivo, 26, INK_DARK, Fonts.JetBrains, 36, 500, EMERALD, MUTED_LIGHT, logo = 32, nameWeight = 600)
        val second = list.getOrNull(1)
        if (second != null) {
            SmallMatchLine(second, m, Fonts.Archivo, 21, INK_DARK, MUTED_LIGHT, logo = 22, scoreColor = EMERALD, liveColor = RED)
        }
    }
}
