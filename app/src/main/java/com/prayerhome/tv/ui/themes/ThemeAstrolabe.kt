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
import androidx.compose.ui.geometry.Size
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
import kotlin.math.cos
import kotlin.math.sin

private val BG = hex(0x080B13)
private val CARD = hex(0x101522)
private val CARD_HI = hex(0x1C2336)
private val LINE = hex(0x283044)
private val BRASS = hex(0xE0B254)
private val VERDIGRIS = hex(0x3CA391)
private val VERDIGRIS_HI = hex(0x6EE0CC)
private val INK = hex(0xF5ECD8)
private val MUTED = hex(0x9E907A)
private val PAST = hex(0x635C50)
private val RED = hex(0xFF6259)

// Orbital angles along the lower hemisphere of the central astrolabe (165° left .. 15° right)
private val ORBIT_DEGS = listOf(165.0, 138.0, 108.0, 72.0, 42.0, 15.0)
private const val ACX = 960f
private const val ACY = 486f
private const val ARAD = 380f

@Composable
private fun AstrolabeBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height * 0.45f)
        drawCircle(BRASS.copy(alpha = 0.08f), 460f, c, style = Stroke(1.5f))
        drawCircle(VERDIGRIS.copy(alpha = 0.08f), 340f, c, style = Stroke(1.2f))
    }
}

val ThemeAstrolabe = HomeTheme(
    name = "Celestial Astrolabe",
    style = PageStyle(
        bg = BG, surface = CARD, surfaceFocus = CARD_HI, border = LINE, accent = BRASS, text = INK, muted = MUTED,
        red = RED, redBg = hex(0x381518),
        display = Fonts.Italiana, displayWeight = 400, body = Fonts.Karla, arabic = Fonts.Amiri, arabicWeight = 700,
        numbers = Fonts.JetBrains, numbersWeight = 400, radius = 20, backdrop = { AstrolabeBackdrop() },
    ),
    home = { m, nav, first -> HomeAstrolabe(m, nav, first) },
)

@Composable
private fun HomeAstrolabe(m: HomeModel, nav: Nav, first: FocusRequester) {
    val c = m.clock
    val n = m.next
    val accent = if (n.urgent) RED else BRASS
    val rows = m.prayers
    val nextIdx = rows.indexOfFirst { it.isNext }.coerceAtLeast(0)
    // Sweep clockwise-downward along bottom hemisphere from Fajr (165°) to active prayer
    val targetDeg = ORBIT_DEGS.getOrElse(nextIdx) { 72.0 }

    Box(Modifier.fillMaxSize().background(BG)) {
        // CENTERED ENGRAVED BRASS ASTROLABE
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(ACX, ACY)
            // Soft observatory radial glow
            drawCircle(
                Brush.radialGradient(listOf(accent.copy(alpha = 0.16f), Color.Transparent), center, 490f),
                490f,
                center,
            )
            // Hanging Throne (Kursi) & Suspension Ring
            drawCircle(BRASS, 26f, Offset(ACX, 50f), style = Stroke(4f))
            val kursi = Path().apply {
                moveTo(ACX - 62f, ACY - ARAD + 4f)
                quadraticTo(ACX, ACY - ARAD - 54f, ACX + 62f, ACY - ARAD + 4f)
            }
            drawPath(kursi, hex(0x131826))
            drawPath(kursi, BRASS, style = Stroke(4f))

            // Main Brass Rim & Degree Ring
            drawCircle(hex(0x0E1320), ARAD, center)
            drawCircle(BRASS, ARAD, center, style = Stroke(5f))
            drawCircle(
                BRASS.copy(alpha = 0.55f),
                ARAD - 22f,
                center,
                style = Stroke(1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f))),
            )

            // Rete Ecliptic Ring & Inner Altitude Circle
            drawCircle(VERDIGRIS.copy(alpha = 0.5f), 228f, Offset(ACX, ACY - 72f), style = Stroke(2.4f))
            drawCircle(BRASS.copy(alpha = 0.28f), 268f, center, style = Stroke(1.8f))

            // Cardinal Crosshairs
            drawLine(BRASS.copy(alpha = 0.25f), Offset(ACX - ARAD, ACY), Offset(ACX + ARAD, ACY), 1.6f)
            drawLine(BRASS.copy(alpha = 0.25f), Offset(ACX, ACY - ARAD), Offset(ACX, ACY + ARAD), 1.6f)

            // Active Orbital Progress Arc along lower hemisphere (165° -> targetDeg)
            val sweep = (targetDeg - 165.0).toFloat() // negative = counter-clockwise from 165° toward 15°
            drawArc(
                accent,
                startAngle = 165f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(ACX - ARAD, ACY - ARAD),
                size = Size(ARAD * 2f, ARAD * 2f),
                style = Stroke(8f, cap = StrokeCap.Round),
            )

            // 6 Orbital Prayer Nodes on the Brass Rim
            rows.forEachIndexed { i, p ->
                val deg = ORBIT_DEGS.getOrElse(i) { 90.0 }
                val rad = Math.toRadians(deg)
                val pt = Offset(ACX + ARAD * cos(rad).toFloat(), ACY + ARAD * sin(rad).toFloat())
                when {
                    p.isNext -> {
                        drawCircle(accent.copy(alpha = 0.25f), 28f, pt)
                        drawCircle(accent, 16f, pt)
                        drawCircle(INK, 16f, pt, style = Stroke(3.5f))
                    }
                    p.isPast -> {
                        drawCircle(BG, 10f, pt)
                        drawCircle(MUTED, 10f, pt, style = Stroke(3f))
                    }
                    else -> {
                        drawCircle(BG, 11f, pt)
                        drawCircle(BRASS, 11f, pt, style = Stroke(3.5f))
                    }
                }
            }
        }

        // CENTER APERTURE: Coords, Next Prayer, Countdown & Chime
        Column(
            Modifier.offset((ACX - 270f).dp, 232.dp).width(540.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            T("${m.coordsText}  ·  ${m.location.uppercase()}", Fonts.JetBrains, 19, VERDIGRIS, spacing = 0.14f)
            Spacer(Modifier.height(10.dp))
            T("${n.heading}  ·  ${n.time}", Fonts.Karla, 20, MUTED, spacing = 0.26f)
            Ar(
                n.name, Fonts.Amiri, 116, INK, weight = 700, lineHeight = 1.1f,
                latin = Fonts.Italiana, latinSize = 98, latinWeight = 400, fit = true,
            )
            CountdownGroups(n.groups, accent, Fonts.Italiana, 106, 400, Fonts.JetBrains, 16, 0.24f, sepSize = 92, gap = 14)
            val bell = if (n.urgent) RED else MUTED
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Ico.BELL, bell, 20)
                Spacer(Modifier.width(8.dp))
                AlertLine(m, Fonts.JetBrains, 18, bell, Fonts.Amiri, withName = false)
            }
        }

        // LOWER HEMISPHERE PRAYER LABELS
        rows.forEachIndexed { i, p ->
            val deg = ORBIT_DEGS.getOrElse(i) { 90.0 }
            val rad = Math.toRadians(deg)
            val labelR = ARAD + 74f
            val x = ACX + labelR * cos(rad).toFloat()
            val y = ACY + labelR * sin(rad).toFloat()
            val nameColor = if (p.isNext) accent else if (p.isPast) PAST else INK
            val timeColor = if (p.isNext) INK else if (p.isPast) PAST else MUTED
            Column(
                Modifier.offset((x - 95f).dp, (y - 38f).dp).width(190.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Ar(
                    p.name, Fonts.Amiri, 36, nameColor,
                    weight = 700, latin = Fonts.Karla, latinSize = 24, latinWeight = 600,
                )
                T(p.time, Fonts.JetBrains, 21, timeColor)
            }
        }

        // LEFT INSTRUMENT WING: Clock + Dates + Vertical Pinned Apps
        Column(
            Modifier.align(Alignment.TopStart).padding(start = 56.dp, top = 52.dp, bottom = 52.dp).width(440.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                T("OBSERVATORY TIME", Fonts.JetBrains, 18, BRASS, spacing = 0.22f)
                Row(verticalAlignment = Alignment.Bottom) {
                    T(c.time, Fonts.Italiana, 146, INK, lineHeight = 0.88f)
                    Spacer(Modifier.width(10.dp))
                    T(c.ampm, Fonts.Italiana, 40, BRASS, modifier = Modifier.padding(bottom = 16.dp))
                }
                T(c.date, Fonts.Karla, 28, INK.copy(alpha = 0.85f), weight = 300)
                Ar(c.hijri.full, Fonts.Amiri, 46, VERDIGRIS, weight = 700, latin = Fonts.Italiana, latinSize = 36, latinWeight = 400)
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                T("PINNED APPS", Fonts.JetBrains, 18, MUTED, spacing = 0.22f)
                val pinned = m.pinned.take(3)
                Row(Modifier.fillMaxWidth().height(104.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pinned.forEachIndexed { idx, app ->
                        Focusable(Modifier.weight(1f).fillMaxHeight(), onClick = { nav.launch(app) }, focusRequester = if (idx == 0) first else null) { f ->
                            Box(
                                Modifier.matchParentSize().scale(if (f) 1.04f else 1f)
                                    .box(if (f) CARD_HI else CARD, if (f) BRASS else LINE, if (f) 3.dp else 1.5.dp, RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                AppArt(app, Fonts.Karla, 22, INK, 18, wide = true, labelWeight = 600)
                            }
                        }
                    }
                    repeat(3 - pinned.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        // RIGHT INSTRUMENT WING: Observatory Match Card + Pill Instrument Controls
        Column(
            Modifier.align(Alignment.TopEnd).padding(end = 56.dp, top = 52.dp, bottom = 52.dp).width(440.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader("MY TEAMS", Fonts.JetBrains, 18, MUTED, BRASS, spacing = 0.22f)
                MatchesCard(nav, Modifier.fillMaxWidth().height(340.dp), radius = 22, bg = CARD, bgFocus = CARD_HI, border = LINE, focusBorder = BRASS) {
                    MatchesAstrolabe(m)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Focusable(Modifier.fillMaxWidth().height(92.dp), onClick = nav.quran) { f ->
                    Box(
                        Modifier.matchParentSize().scale(if (f) 1.03f else 1f)
                            .box(if (f) hex(0x1C363B) else hex(0x122428), if (f) BRASS else VERDIGRIS, if (f) 3.dp else 2.dp, RoundedCornerShape(999.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Icon(Ico.MUSHAF, if (f) BRASS else VERDIGRIS_HI, 30, stroke = 1.6f)
                            T("Open Quran", Fonts.Karla, 26, if (f) INK else VERDIGRIS_HI, weight = 600)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().height(82.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AstrolabePill(Modifier.weight(1f).fillMaxHeight(), if (m.pinned.isEmpty()) first else null, Ico.GRID, "All apps", nav.apps)
                    AstrolabePill(Modifier.weight(1f).fillMaxHeight(), null, Ico.GEAR, "Settings", nav.settings)
                }
            }
        }
    }
}

@Composable
private fun AstrolabePill(modifier: Modifier, fr: FocusRequester?, ico: String, label: String, onClick: () -> Unit) {
    Focusable(modifier, onClick = onClick, focusRequester = fr) { f ->
        val shape = RoundedCornerShape(999.dp)
        Box(
            Modifier.matchParentSize().scale(if (f) 1.03f else 1f).let {
                if (f) it.box(CARD_HI, BRASS, 3.dp, shape) else it.dashed(hex(0x4A5468), 41.dp)
            },
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(ico, if (f) BRASS else MUTED, 24)
                T(label, Fonts.Karla, 22, if (f) INK else MUTED, weight = 600)
            }
        }
    }
}

@Composable
private fun MatchesAstrolabe(m: HomeModel) {
    val list = m.homeMatches
    Column(Modifier.fillMaxSize().padding(26.dp), verticalArrangement = Arrangement.SpaceBetween) {
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                NoMatches(m, Fonts.Karla, 24, MUTED)
            }
            return
        }
        val first = list.first()
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StatusChip(first, m, Fonts.JetBrains, 18, RED, RED, hex(0x381518), MUTED, BRASS)
            Spacer(Modifier.weight(1f))
            T(first.league.uppercase(), Fonts.JetBrains, 15, MUTED, spacing = 0.1f)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TeamLogoSafe(first.home, 34)
                Spacer(Modifier.width(12.dp))
                T(first.home.name, Fonts.Karla, 26, INK, weight = 600, modifier = Modifier.weight(1f))
                if (first.hasScore) T("${first.homeScore}", Fonts.JetBrains, 34, BRASS, weight = 500, align = TextAlign.End)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TeamLogoSafe(first.away, 34)
                Spacer(Modifier.width(12.dp))
                T(first.away.name, Fonts.Karla, 26, INK.copy(alpha = 0.8f), weight = 400, modifier = Modifier.weight(1f))
                if (first.hasScore) T("${first.awayScore}", Fonts.JetBrains, 34, MUTED, weight = 500, align = TextAlign.End)
            }
        }
        val second = list.getOrNull(1)
        if (second != null) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(LINE))
            SmallMatchLine(second, m, Fonts.Karla, 20, INK, MUTED, logo = 22, scoreColor = VERDIGRIS, liveColor = RED, rightSize = 18)
        } else {
            Spacer(Modifier.height(4.dp))
        }
    }
}
