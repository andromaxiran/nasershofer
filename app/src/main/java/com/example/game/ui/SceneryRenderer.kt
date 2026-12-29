package com.example.game.ui

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.engine.RoadProp
import com.example.game.engine.RoadsideType
import com.example.game.model.RoadBiome
import com.example.game.model.WeatherType
import kotlin.math.cos
import kotlin.math.sin

internal data class BiomeVisualPalette(
    val skyDay: List<Color>,
    val farMountainLit: Color,
    val farMountainShade: Color,
    val snowCap: Color,
    val midRidgeTop: Color,
    val midRidgeBottom: Color,
    val groundA: Color,
    val groundB: Color,
    val verge: Color,
    val foliageDark: Color,
    val foliageLit: Color,
    val coastWater: Boolean = false
)

internal fun biomePalette(biome: RoadBiome): BiomeVisualPalette = when (biome) {
    RoadBiome.DESERT_HIGHWAY -> BiomeVisualPalette(
        skyDay = listOf(Color(0xFF0C618E), Color(0xFF38BDF8), Color(0xFFFEF3C7)),
        farMountainLit = Color(0xFFB59A80),
        farMountainShade = Color(0xFF786255),
        snowCap = Color(0xFFFFFBEB),
        midRidgeTop = Color(0xFFD18E52),
        midRidgeBottom = Color(0xFFA86234),
        groundA = Color(0xFFDCA15C),
        groundB = Color(0xFFC68642),
        verge = Color(0xFF8D6E4E),
        foliageDark = Color(0xFF14532D),
        foliageLit = Color(0xFF228B44)
    )
    RoadBiome.NORTH_FOREST -> BiomeVisualPalette(
        skyDay = listOf(Color(0xFF155E75), Color(0xFF67E8F9), Color(0xFFECFDF5)),
        farMountainLit = Color(0xFF3F6A58),
        farMountainShade = Color(0xFF1E3A34),
        snowCap = Color(0xFFD1FAE5),
        midRidgeTop = Color(0xFF15803D),
        midRidgeBottom = Color(0xFF14532D),
        groundA = Color(0xFF1F7A3E),
        groundB = Color(0xFF166534),
        verge = Color(0xFF3F6212),
        foliageDark = Color(0xFF064E3B),
        foliageLit = Color(0xFF16A34A)
    )
    RoadBiome.ZAGROS_MOUNTAIN -> BiomeVisualPalette(
        skyDay = listOf(Color(0xFF1E3A8A), Color(0xFF60A5FA), Color(0xFFE0F2FE)),
        farMountainLit = Color(0xFF78869B),
        farMountainShade = Color(0xFF334155),
        snowCap = Color(0xFFF8FAFC),
        midRidgeTop = Color(0xFF64748B),
        midRidgeBottom = Color(0xFF334155),
        groundA = Color(0xFF8C7B65),
        groundB = Color(0xFF6E5E4A),
        verge = Color(0xFF57534E),
        foliageDark = Color(0xFF14532D),
        foliageLit = Color(0xFF2F855A)
    )
    RoadBiome.PERSIAN_GULF_COAST -> BiomeVisualPalette(
        skyDay = listOf(Color(0xFF0369A1), Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        farMountainLit = Color(0xFFD4B996),
        farMountainShade = Color(0xFF9C7E5C),
        snowCap = Color(0xFFFFF7ED),
        midRidgeTop = Color(0xFFD9A773),
        midRidgeBottom = Color(0xFFB5804A),
        groundA = Color(0xFFEAD2A8),
        groundB = Color(0xFFD6BA8A),
        verge = Color(0xFFB89E72),
        foliageDark = Color(0xFF166534),
        foliageLit = Color(0xFF22C55E),
        coastWater = true
    )
    RoadBiome.CANYON_PASS -> BiomeVisualPalette(
        skyDay = listOf(Color(0xFF0E4A7B), Color(0xFFEA580C).copy(alpha = 0.72f), Color(0xFFFDE68A)),
        farMountainLit = Color(0xFFC25B3A),
        farMountainShade = Color(0xFF7C2D12),
        snowCap = Color(0xFFFED7AA),
        midRidgeTop = Color(0xFFB45309),
        midRidgeBottom = Color(0xFF78350F),
        groundA = Color(0xFFC2643A),
        groundB = Color(0xFFA04B28),
        verge = Color(0xFF7C3A1E),
        foliageDark = Color(0xFF3F6212),
        foliageLit = Color(0xFF65A30D)
    )
    RoadBiome.SNOW_PASS -> BiomeVisualPalette(
        skyDay = listOf(Color(0xFF334155), Color(0xFF93C5FD), Color(0xFFF1F5F9)),
        farMountainLit = Color(0xFFE2E8F0),
        farMountainShade = Color(0xFF64748B),
        snowCap = Color(0xFFFFFFFF),
        midRidgeTop = Color(0xFFCBD5E1),
        midRidgeBottom = Color(0xFF64748B),
        groundA = Color(0xFFF1F5F9),
        groundB = Color(0xFFDCE6F2),
        verge = Color(0xFF94A3B8),
        foliageDark = Color(0xFF1E3A5F),
        foliageLit = Color(0xFFE2E8F0)
    )
}

internal fun skyPaletteForBiome(dayTime: Float, weather: WeatherType, biome: RoadBiome): List<Color> {
    val pal = biomePalette(biome)
    val base = when {
        dayTime < 0.18f || dayTime > 0.85f -> listOf(Color(0xFF060E1F), Color(0xFF162C4E), Color(0xFF234268))
        dayTime < 0.28f -> listOf(Color(0xFF1F3B73), Color(0xFFB45309), Color(0xFFFDE68A))
        dayTime < 0.68f -> pal.skyDay
        else -> listOf(Color(0xFF1E1B4B), Color(0xFF9A3412), Color(0xFFF59E0B), Color(0xFFFDE68A))
    }
    return when (weather) {
        WeatherType.DUSTY -> base.map { lerp(it, Color(0xFFD99B52), 0.34f) }
        WeatherType.SNOWY -> base.map { lerp(it, Color(0xFFCBD5E1), 0.25f) }
        else -> base
    }
}

internal fun DrawScope.drawGiantRoadsideProp(
    prop: RoadProp,
    biome: RoadBiome,
    x: Float,
    y: Float,
    baseScale: Float,
    nightAlpha: Float,
    signPaint: Paint,
    elapsedSec: Float,
    sirenFlash: Boolean
) {
    val s = baseScale * prop.scaleMul
    val pal = biomePalette(biome)

    // Grounded contact shadow under every roadside object
    val shadowW = when (prop.type) {
        RoadsideType.MOUNTAIN_PEAK -> 360f * s
        RoadsideType.APARTMENT_BUILDING, RoadsideType.MOSQUE_DOME, RoadsideType.SILO_FACTORY -> 210f * s
        RoadsideType.POWER_PYLON -> 95f * s
        else -> 150f * s
    }
    drawOval(Color(0x440D1B2A), Offset(x - shadowW * 0.5f, y - 8f * s), Size(shadowW, 20f * s))

    when (prop.type) {
        RoadsideType.MOUNTAIN_PEAK -> {
            val mh = (360f + (prop.variant % 3) * 65f) * s
            val mw = (320f + (prop.variant % 2) * 85f) * s
            // Full shaded side of giant rocky mountain
            val fullPath = Path().apply {
                moveTo(x - mw * 0.5f, y + 6f * s)
                lineTo(x - mw * 0.22f, y - mh * 0.56f)
                lineTo(x - mw * 0.04f, y - mh)
                lineTo(x + mw * 0.18f, y - mh * 0.64f)
                lineTo(x + mw * 0.5f, y + 6f * s)
                close()
            }
            drawPath(fullPath, lerp(pal.farMountainShade, Color(0xFF0F172A), nightAlpha * 0.65f))
            // Sunlit left facet
            val litPath = Path().apply {
                moveTo(x - mw * 0.5f, y + 6f * s)
                lineTo(x - mw * 0.22f, y - mh * 0.56f)
                lineTo(x - mw * 0.04f, y - mh)
                lineTo(x + mw * 0.02f, y + 6f * s)
                close()
            }
            drawPath(litPath, lerp(pal.farMountainLit, Color(0xFF1E293B), nightAlpha * 0.6f))
            // Red canyon strata lines or bright snow cap depending on biome
            if (biome == RoadBiome.CANYON_PASS) {
                for (band in listOf(0.32f, 0.52f, 0.70f)) {
                    drawLine(
                        color = lerp(Color(0xFF9A3412), Color(0xFF451A03), nightAlpha * 0.5f),
                        start = Offset(x - mw * (0.48f - band * 0.36f), y - mh * band),
                        end = Offset(x + mw * (0.46f - band * 0.34f), y - mh * band),
                        strokeWidth = 8f * s
                    )
                }
            } else if (biome == RoadBiome.ZAGROS_MOUNTAIN || biome == RoadBiome.SNOW_PASS) {
                val cap = Path().apply {
                    moveTo(x - mw * 0.04f, y - mh)
                    lineTo(x - mw * 0.18f, y - mh * 0.66f)
                    lineTo(x - mw * 0.08f, y - mh * 0.72f)
                    lineTo(x + mw * 0.02f, y - mh * 0.64f)
                    lineTo(x + mw * 0.14f, y - mh * 0.68f)
                    close()
                }
                drawPath(cap, lerp(pal.snowCap, Color(0xFF475569), nightAlpha * 0.55f))
            } else if (biome == RoadBiome.NORTH_FOREST) {
                // Lush green forested slopes wrapping base of mountain
                drawOval(
                    color = lerp(Color(0xFF14532D), Color(0xFF061E10), nightAlpha * 0.6f),
                    topLeft = Offset(x - mw * 0.44f, y - mh * 0.38f),
                    size = Size(mw * 0.88f, mh * 0.42f)
                )
            }
            // Sunlit crest rim edge + soft atmospheric haze grounding the mountain base
            drawLine(
                color = lerp(Color(0x66FEF3C7), Color(0x3364748B), nightAlpha),
                start = Offset(x - mw * 0.04f, y - mh),
                end = Offset(x - mw * 0.22f, y - mh * 0.56f),
                strokeWidth = (3.5f * s).coerceIn(1f, 7f),
                cap = StrokeCap.Round
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, lerp(Color(0x40FDE68A), Color(0x301E3A5F), nightAlpha)),
                    startY = y - mh * 0.24f,
                    endY = y + 8f * s
                ),
                topLeft = Offset(x - mw * 0.5f, y - mh * 0.24f),
                size = Size(mw, mh * 0.26f + 8f * s)
            )
        }

        RoadsideType.APARTMENT_BUILDING -> {
            val bw = 162f * s
            val bh = (265f + (prop.variant % 3) * 52f) * s
            val baseCols = listOf(Color(0xFFE2E8F0), Color(0xFFF3E2C7), Color(0xFFD6CFC7), Color(0xFFCBD5E1))
            val wall = lerp(baseCols[prop.variant % baseCols.size], Color(0xFF1E293B), nightAlpha * 0.62f)
            val sideShade = lerp(wall, Color(0xFF0F172A), 0.25f)
            // Side 3D wall extrusion
            drawRect(sideShade, Offset(x + bw * 0.38f, y - bh), Size(bw * 0.18f, bh))
            // Main facade
            drawRoundRect(wall, Offset(x - bw * 0.5f, y - bh), Size(bw * 0.9f, bh), CornerRadius(6f * s, 6f * s))
            // Roof cornice & classic rooftop water tank
            drawRect(Color(0xFF334155), Offset(x - bw * 0.52f, y - bh - 10f * s), Size(bw * 1.08f, 12f * s))
            drawRoundRect(Color(0xFF64748B), Offset(x - bw * 0.28f, y - bh - 34f * s), Size(28f * s, 26f * s), CornerRadius(4f * s, 4f * s))
            // Multi-story grid of glowing windows with recessed frames & AC units
            val floors = 5 + (prop.variant % 2)
            val cols = 3
            val winW = bw * 0.19f
            val winH = (bh * 0.68f) / floors
            for (r in 0 until floors) {
                for (c in 0 until cols) {
                    val lit = ((r * 7 + c * 3 + prop.variant) % 3 == 0)
                    val wc = when {
                        nightAlpha > 0.28f && lit -> Color(0xFFFDE047)
                        nightAlpha > 0.28f -> Color(0xFF0F172A)
                        else -> Color(0xFF38BDF8).copy(alpha = 0.78f)
                    }
                    val wx = x - bw * 0.42f + c * (winW + bw * 0.08f)
                    val wy = y - bh + 22f * s + r * (winH + 8f * s)
                    // Deep recessed frame
                    drawRoundRect(Color(0xFF334155), Offset(wx - 2.2f * s, wy - 2f * s), Size(winW + 4.4f * s, winH * 0.76f + 3f * s), CornerRadius(3.5f * s, 3.5f * s))
                    drawRoundRect(wc, Offset(wx, wy), Size(winW, winH * 0.72f), CornerRadius(2.5f * s, 2.5f * s))
                    // Diagonal window sky glare
                    if (nightAlpha <= 0.28f) {
                        drawLine(Color(0x88FFFFFF), Offset(wx + 3f * s, wy + winH * 0.56f), Offset(wx + winW * 0.55f, wy + 3f * s), 2f * s)
                    }
                    // Balcony railing strip
                    drawLine(Color(0xFF475569), Offset(wx - 2f * s, wy + winH * 0.74f), Offset(wx + winW + 2f * s, wy + winH * 0.74f), 2.5f * s)
                    // Occasional mini split AC box next to balcony
                    if ((r + c + prop.variant) % 4 == 0 && c < cols - 1) {
                        drawRect(Color(0xFFCBD5E1), Offset(wx + winW + 3f * s, wy + winH * 0.36f), Size(8f * s, 6f * s))
                        drawCircle(Color(0xFF334155), 2f * s, Offset(wx + winW + 7f * s, wy + winH * 0.36f + 3f * s))
                    }
                }
            }
            // Ground-floor Iranian storefront awning + warm doorway light spill
            if (nightAlpha > 0.25f) {
                drawOval(Color(0x33FEF08A), Offset(x - bw * 0.48f, y - 16f * s), Size(bw * 0.90f, 34f * s))
            }
            drawRect(Color(0xFF0E7C7B), Offset(x - bw * 0.50f, y - 42f * s), Size(bw * 0.90f, 12f * s))
            drawRect(Color(0xFF1E293B), Offset(x - bw * 0.36f, y - 30f * s), Size(bw * 0.62f, 30f * s))
            drawRect(if (nightAlpha > 0.25f) Color(0xFFFDE68A) else Color(0xFF0284C7).copy(alpha = 0.6f), Offset(x - bw * 0.28f, y - 24f * s), Size(bw * 0.46f, 20f * s))
        }

        RoadsideType.MOSQUE_DOME -> {
            val bw = 178f * s
            val bh = 128f * s
            // Warm sandbrick base building
            drawRoundRect(
                lerp(Color(0xFFE7C89E), Color(0xFF33271D), nightAlpha * 0.58f),
                Offset(x - bw * 0.5f, y - bh),
                Size(bw, bh),
                CornerRadius(6f * s, 6f * s)
            )
            // Twin towering minarets with turquoise caps & gold finials
            for (side in listOf(-1f, 1f)) {
                val mx = x + side * bw * 0.48f
                val mh = 250f * s
                drawRect(lerp(Color(0xFFE2BE8F), Color(0xFF2D231A), nightAlpha * 0.55f), Offset(mx - 12f * s, y - mh), Size(24f * s, mh))
                drawRect(Color(0xFF0E7C7B), Offset(mx - 13f * s, y - mh + 18f * s), Size(26f * s, 16f * s))
                drawRect(Color(0xFF0E7C7B), Offset(mx - 15f * s, y - mh + 48f * s), Size(30f * s, 12f * s))
                drawCircle(Color(0xFF0E7C7B), 13f * s, Offset(mx, y - mh))
                drawLine(Color(0xFFFACC15), Offset(mx, y - mh - 10f * s), Offset(mx, y - mh - 32f * s), 3f * s)
            }
            // Grand iconic turquoise tiled dome
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFF2DD4BF), Color(0xFF0E7C7B), Color(0xFF064E52))),
                radius = 58f * s,
                center = Offset(x, y - bh - 34f * s)
            )
            drawLine(Color(0xFFFACC15), Offset(x, y - bh - 92f * s), Offset(x, y - bh - 122f * s), 4f * s)
            // Arched central iwan doorway
            drawRoundRect(Color(0xFF0E7C7B), Offset(x - 30f * s, y - 78f * s), Size(60f * s, 78f * s), CornerRadius(30f * s, 30f * s))
            drawRoundRect(if (nightAlpha > 0.3f) Color(0xFFFDE68A) else Color(0xFF1E293B), Offset(x - 20f * s, y - 58f * s), Size(40f * s, 58f * s), CornerRadius(20f * s, 20f * s))
        }

        RoadsideType.SILO_FACTORY -> {
            val bw = 190f * s
            val bh = 165f * s
            // Tall concrete twin silos
            for (k in listOf(-0.34f, 0f, 0.34f)) {
                val sx = x + bw * k
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(
                            lerp(Color(0xFF94A3B8), Color(0xFF1E293B), nightAlpha * 0.55f),
                            lerp(Color(0xFFE2E8F0), Color(0xFF334155), nightAlpha * 0.55f),
                            lerp(Color(0xFF64748B), Color(0xFF0F172A), nightAlpha * 0.55f)
                        )
                    ),
                    topLeft = Offset(sx - 28f * s, y - bh),
                    size = Size(56f * s, bh)
                )
                drawOval(Color(0xFFCBD5E1), Offset(sx - 28f * s, y - bh - 10f * s), Size(56f * s, 20f * s))
            }
            // Tall industrial striped smokestack
            val stackX = x + bw * 0.42f
            val stackH = 265f * s
            drawRect(Color(0xFF94A3B8), Offset(stackX - 10f * s, y - stackH), Size(20f * s, stackH))
            drawRect(Color(0xFFDC2626), Offset(stackX - 11f * s, y - stackH + 14f * s), Size(22f * s, 18f * s))
            drawRect(Color(0xFFDC2626), Offset(stackX - 11f * s, y - stackH + 48f * s), Size(22f * s, 18f * s))
            val ph = (elapsedSec * 0.55f + prop.variant * 0.25f) % 1f
            drawCircle(Color(0x77F1F5F9), (12f + ph * 22f) * s, Offset(stackX - ph * 38f * s, y - stackH - 12f * s - ph * 46f * s))
            // Industrial lattice tower crane beside silos
            val craneX = x - bw * 0.56f
            val craneH = 290f * s
            val craneCol = lerp(Color(0xFFD97706), Color(0xFF78350F), nightAlpha * 0.55f)
            drawRect(craneCol, Offset(craneX - 6f * s, y - craneH), Size(12f * s, craneH))
            for (lv in 1..6) {
                val ly = y - craneH * (lv / 7f)
                drawLine(Color(0xFF451A03), Offset(craneX - 6f * s, ly), Offset(craneX + 6f * s, ly + 18f * s), 1.8f * s)
            }
            // Horizontal jib arm + counter-jib + swaying hook cable
            drawRect(craneCol, Offset(craneX - 42f * s, y - craneH), Size(158f * s, 9f * s))
            val jibHookX = craneX + (56f + sin(elapsedSec * 0.7f + prop.variant) * 24f) * s
            drawLine(Color(0xFF1E293B), Offset(jibHookX, y - craneH + 9f * s), Offset(jibHookX, y - craneH * 0.54f), 2f * s)
            drawRoundRect(Color(0xFF0E7C7B), Offset(jibHookX - 18f * s, y - craneH * 0.54f), Size(36f * s, 20f * s), CornerRadius(3f * s, 3f * s))
            // Stacked corrugated shipping containers in freight yard
            val contColors = listOf(Color(0xFF0E7C7B), Color(0xFFB45309))
            for (ci in 0..1) {
                val cy = y - (28f + ci * 28f) * s
                val cx = x - bw * 0.52f
                drawRoundRect(
                    lerp(contColors[ci], Color(0xFF1E293B), nightAlpha * 0.55f),
                    Offset(cx, cy),
                    Size(68f * s, 26f * s),
                    CornerRadius(2.5f * s, 2.5f * s)
                )
                for (rib in 1..4) {
                    val rx = cx + rib * 13.6f * s
                    drawLine(Color(0x44000000), Offset(rx, cy + 2f * s), Offset(rx, cy + 24f * s), 1.4f * s)
                }
            }
        }

        RoadsideType.POWER_PYLON -> {
            val th = 278f * s
            val steel = lerp(Color(0xFF475569), Color(0xFF1E293B), nightAlpha * 0.5f)
            // Tapered steel lattice A-frame
            drawLine(steel, Offset(x - 42f * s, y), Offset(x - 8f * s, y - th), 5.5f * s)
            drawLine(steel, Offset(x + 42f * s, y), Offset(x + 8f * s, y - th), 5.5f * s)
            // Cross bracing
            for (lvl in 1..4) {
                val frac = lvl / 5f
                val wAt = (42f * (1f - frac) + 8f * frac) * s
                val py = y - th * frac
                drawLine(steel, Offset(x - wAt, py), Offset(x + wAt, py), 3.5f * s)
                drawLine(steel, Offset(x - wAt, py), Offset(x + wAt * 1.15f, py + th * 0.16f), 2.5f * s)
                drawLine(steel, Offset(x + wAt, py), Offset(x - wAt * 1.15f, py + th * 0.16f), 2.5f * s)
            }
            // Wide horizontal power cable arms
            drawLine(steel, Offset(x - 76f * s, y - th * 0.80f), Offset(x + 76f * s, y - th * 0.80f), 5f * s)
            drawLine(steel, Offset(x - 56f * s, y - th * 0.94f), Offset(x + 56f * s, y - th * 0.94f), 4.5f * s)
            // Red aviation warning light at peak
            val warnOn = ((elapsedSec * 2.2f).toInt() % 2 == 0)
            drawCircle(if (warnOn) Color(0xFFEF4444) else Color(0xFF7F1D1D), 4.5f * s, Offset(x, y - th - 4f * s))
        }

        RoadsideType.TALL_FOREST_TREE -> {
            val th = (232f + (prop.variant % 3) * 32f) * s
            val cw = 132f * s
            // Grounded tuft of shrubs/grass at trunk base
            drawOval(lerp(pal.foliageDark, Color(0xFF051A0E), nightAlpha * 0.5f), Offset(x - 32f * s, y - 10f * s), Size(64f * s, 18f * s))
            // Sturdy bark trunk with vertical sunlit grain highlight
            drawRect(Color(0xFF4E342E), Offset(x - 11f * s, y - th * 0.36f), Size(22f * s, th * 0.36f))
            drawLine(Color(0xFF795548), Offset(x - 5f * s, y - th * 0.34f), Offset(x - 5f * s, y - 2f * s), 3.5f * s)
            // Layered towering pine / lush multi-cluster forest canopy
            val dark = lerp(pal.foliageDark, Color(0xFF061E10), nightAlpha * 0.55f)
            val lit = lerp(pal.foliageLit, Color(0xFF1E293B), nightAlpha * 0.5f)
            if (biome == RoadBiome.NORTH_FOREST || biome == RoadBiome.SNOW_PASS) {
                for (tier in 0..3) {
                    val ty = y - th * (0.24f + tier * 0.19f)
                    val tw = cw * (1.06f - tier * 0.20f)
                    val peak = ty - th * 0.32f
                    val tri = Path().apply {
                        moveTo(x, peak)
                        lineTo(x - tw * 0.5f, ty)
                        quadraticTo(x, ty + 10f * s, x + tw * 0.5f, ty)
                        close()
                    }
                    drawPath(tri, if (tier == 3 && biome == RoadBiome.SNOW_PASS) Color(0xFFF8FAFC) else dark)
                    // Sunlit left rim
                    val rim = Path().apply {
                        moveTo(x, peak)
                        lineTo(x - tw * 0.5f, ty)
                        lineTo(x - tw * 0.04f, ty + 5f * s)
                        close()
                    }
                    drawPath(rim, lit)
                }
            } else {
                drawCircle(dark, radius = cw * 0.48f, center = Offset(x, y - th * 0.56f))
                drawCircle(dark, radius = cw * 0.34f, center = Offset(x + cw * 0.28f, y - th * 0.48f))
                drawCircle(lit, radius = cw * 0.38f, center = Offset(x - cw * 0.16f, y - th * 0.64f))
                drawCircle(lit, radius = cw * 0.28f, center = Offset(x + cw * 0.18f, y - th * 0.56f))
                drawCircle(lerp(lit, Color.White, 0.18f), radius = cw * 0.16f, center = Offset(x - cw * 0.24f, y - th * 0.72f))
            }
        }

        RoadsideType.PALM_TREE -> {
            val th = (220f + (prop.variant % 2) * 35f) * s
            val lean = (if (prop.variant % 2 == 0) 24f else -24f) * s
            val crownX = x + lean
            val crownY = y - th
            // Gently curving segmented trunk
            val trunk = Path().apply {
                moveTo(x, y)
                quadraticTo(x + lean * 0.2f, y - th * 0.5f, crownX, crownY)
            }
            drawPath(trunk, Color(0xFF78350F), style = Stroke(width = 16f * s, cap = StrokeCap.Round))
            // 7 arching swaying palm fronds
            val sway = sin(elapsedSec * 1.8f + prop.variant) * 8f * s
            for (i in 0 until 7) {
                val angle = -2.7f + i * 0.9f
                val fx = crownX + cos(angle) * 78f * s + sway
                val fy = crownY + sin(angle) * 36f * s + 34f * s
                val frond = Path().apply {
                    moveTo(crownX, crownY)
                    quadraticTo(crownX + cos(angle) * 44f * s, crownY - 26f * s, fx, fy)
                }
                drawPath(frond, lerp(Color(0xFF15803D), Color(0xFF064E3B), nightAlpha * 0.5f), style = Stroke(width = 10f * s, cap = StrokeCap.Round))
            }
        }

        RoadsideType.CYPRESS_TREE -> {
            val th = 175f * s
            val tw = 52f * s
            drawRect(Color(0xFF4E342E), Offset(x - 7f * s, y - th * 0.22f), Size(14f * s, th * 0.22f))
            drawOval(lerp(pal.foliageDark, Color(0xFF061E10), nightAlpha), Offset(x - tw * 0.5f, y - th), Size(tw, th * 0.85f))
            drawOval(lerp(pal.foliageLit, Color(0xFF0E381D), nightAlpha), Offset(x - tw * 0.42f, y - th * 0.96f), Size(tw * 0.56f, th * 0.72f))
        }

        RoadsideType.POLICE_CHECKPOINT -> {
            val bw = 158f * s
            val bh = 108f * s
            drawRoundRect(Color(0xFFF8FAFC), Offset(x - bw * 0.5f, y - bh), Size(bw, bh), CornerRadius(7f * s, 7f * s))
            drawRect(Color(0xFF15803D), Offset(x - bw * 0.5f, y - bh * 0.42f), Size(bw, bh * 0.24f))
            val leftColor = if (sirenFlash) Color(0xFFEF4444) else Color(0xFF1E3A8A)
            val rightColor = if (sirenFlash) Color(0xFF1E3A8A) else Color(0xFFEF4444)
            drawCircle(leftColor, radius = 11f * s, center = Offset(x - 28f * s, y - bh - 10f * s))
            drawCircle(rightColor, radius = 11f * s, center = Offset(x + 28f * s, y - bh - 10f * s))
            drawCircle(leftColor.copy(alpha = 0.35f), radius = 26f * s, center = Offset(x - 28f * s, y - bh - 10f * s))
            drawCircle(rightColor.copy(alpha = 0.35f), radius = 26f * s, center = Offset(x + 28f * s, y - bh - 10f * s))
            if (s > 0.28f) {
                drawRoundRect(Color(0xFF0F172A), Offset(x - bw * 0.42f, y - bh + 8f * s), Size(bw * 0.84f, 26f * s), CornerRadius(5f * s, 5f * s))
                signPaint.textSize = (15f * s).coerceAtLeast(8f)
                drawContext.canvas.nativeCanvas.drawText("پلیس راه", x, y - bh + 26f * s, signPaint)
            }
        }

        RoadsideType.DIRECTION_SIGN -> {
            val postH = 132f * s
            val boardW = 142f * s
            val boardH = 52f * s
            drawRect(Color(0xFFCBD5E1), Offset(x - 5.5f * s, y - postH), Size(11f * s, postH))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF14B8A6), Color(0xFF0E7C7B), Color(0xFF064E52))),
                topLeft = Offset(x - boardW * 0.5f, y - postH),
                size = Size(boardW, boardH),
                cornerRadius = CornerRadius(8f * s, 8f * s)
            )
            drawRoundRect(Color.White, Offset(x - boardW * 0.45f, y - postH + 4f * s), Size(boardW * 0.90f, boardH - 8f * s), CornerRadius(6f * s, 6f * s), style = Stroke(width = 2.6f * s))
            if (s > 0.28f) {
                signPaint.textSize = (15f * s).coerceAtLeast(8f)
                drawContext.canvas.nativeCanvas.drawText(prop.signText, x, y - postH + boardH * 0.65f, signPaint)
            }
        }

        RoadsideType.GAS_STATION -> {
            val bw = 186f * s
            val bh = 128f * s
            // Paved concrete apron, painted parking bay stripes & illuminated warm canopy ground spill
            drawRoundRect(
                color = lerp(Color(0xFF64748B), Color(0xFF1E293B), nightAlpha * 0.65f),
                topLeft = Offset(x - bw * 0.64f, y - 14f * s),
                size = Size(bw * 1.28f, 22f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s)
            )
            for (st in listOf(-0.42f, -0.14f, 0.14f, 0.42f)) {
                drawLine(
                    color = lerp(Color(0xFFFACC15), Color(0xFF92400E), nightAlpha * 0.5f),
                    start = Offset(x + bw * st, y - 12f * s),
                    end = Offset(x + bw * st, y + 6f * s),
                    strokeWidth = 2.6f * s
                )
            }
            drawOval(
                color = if (nightAlpha > 0.2f) Color(0x55FEF08A) else Color(0x2864748B),
                topLeft = Offset(x - bw * 0.62f, y - 18f * s),
                size = Size(bw * 1.24f, 34f * s)
            )
            // Twin structural columns
            drawRect(Color(0xFFE2E8F0), Offset(x - bw * 0.38f, y - bh), Size(14f * s, bh))
            drawRect(Color(0xFFE2E8F0), Offset(x + bw * 0.30f, y - bh), Size(14f * s, bh))
            // Dual Iranian fuel dispensers with hoses
            for (dx in listOf(-26f, 18f)) {
                val px = x + dx * s
                drawRoundRect(Color(0xFFDC2626), Offset(px - 16f * s, y - 48f * s), Size(32f * s, 48f * s), CornerRadius(5f * s, 5f * s))
                drawRect(Color(0xFFFEF08A), Offset(px - 11f * s, y - 40f * s), Size(22f * s, 11f * s))
                drawLine(Color(0xFF0F172A), Offset(px + 16f * s, y - 34f * s), Offset(px + 21f * s, y - 16f * s), 2.8f * s)
            }
            // Tall price pylon sign on left corner
            val pyX = x - bw * 0.54f
            drawRect(Color(0xFF334155), Offset(pyX - 3f * s, y - bh * 1.15f), Size(6f * s, bh * 1.15f))
            drawRoundRect(Color(0xFF0F172A), Offset(pyX - 18f * s, y - bh * 1.15f), Size(36f * s, 46f * s), CornerRadius(5f * s, 5f * s))
            drawRoundRect(Color(0xFF94A3B8), Offset(pyX - 18f * s, y - bh * 1.15f), Size(36f * s, 46f * s), CornerRadius(5f * s, 5f * s), style = Stroke(width = 1.6f * s))
            drawRect(Color(0xFF22C55E), Offset(pyX - 12f * s, y - bh * 1.07f), Size(24f * s, 6f * s))
            drawRect(Color(0xFFFACC15), Offset(pyX - 12f * s, y - bh * 0.96f), Size(24f * s, 6f * s))
            // Sweeping glowing canopy fascia
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF14B8A6), Color(0xFF0E7C7B), Color(0xFF064E52))),
                topLeft = Offset(x - bw * 0.56f, y - bh - 26f * s),
                size = Size(bw * 1.12f, 36f * s),
                cornerRadius = CornerRadius(7f * s, 7f * s)
            )
            // White under-canopy fluorescent strip lights
            drawRect(Color(0xBBFEF9C3), Offset(x - bw * 0.48f, y - bh + 6f * s), Size(bw * 0.96f, 8f * s))
            if (s > 0.28f) {
                signPaint.textSize = (16f * s).coerceAtLeast(8f)
                drawContext.canvas.nativeCanvas.drawText(prop.signText, x, y - bh - 3f * s, signPaint)
            }
        }

        else -> {
            val bw = 152f * s
            val bh = 112f * s
            val wallTop = when (prop.type) {
                RoadsideType.REPAIR_SHOP -> Color(0xFFD97706)
                RoadsideType.BAKERY -> Color(0xFFE09F67)
                RoadsideType.SUPERMARKET -> Color(0xFF2563EB)
                RoadsideType.BUS_STATION -> Color(0xFF475569)
                else -> Color(0xFFE3B986)
            }
            val wallBot = lerp(wallTop, Color(0xFF3E2723), 0.35f)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(lerp(wallTop, Color(0xFF1E293B), nightAlpha * 0.55f), lerp(wallBot, Color(0xFF0F172A), nightAlpha * 0.55f))
                ),
                topLeft = Offset(x - bw * 0.5f, y - bh),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(7f * s, 7f * s)
            )
            // Windcatcher tower (بادگیر) on Iranian village houses
            if (prop.type == RoadsideType.VILLAGE_HOUSE) {
                drawRect(lerp(Color(0xFFC99B67), Color(0xFF1E293B), nightAlpha * 0.5f), Offset(x - 20f * s, y - bh - 46f * s), Size(40f * s, 48f * s))
                drawLine(Color(0xFF5D4037), Offset(x - 10f * s, y - bh - 40f * s), Offset(x - 10f * s, y - bh - 5f * s), 3f * s)
                drawLine(Color(0xFF5D4037), Offset(x, y - bh - 40f * s), Offset(x, y - bh - 5f * s), 3f * s)
                drawLine(Color(0xFF5D4037), Offset(x + 10f * s, y - bh - 40f * s), Offset(x + 10f * s, y - bh - 5f * s), 3f * s)
            }
            if (prop.type == RoadsideType.BAKERY) {
                val ph = (elapsedSec * 0.6f) % 1f
                drawCircle(Color(0x88F8FAFC), (10f + ph * 14f) * s, Offset(x + 34f * s, y - bh - 22f * s - ph * 38f * s))
            }
            drawRoundRect(
                color = if (prop.type == RoadsideType.SUPERMARKET) Color(0xFFF59E0B) else Color(0xFF78350F),
                topLeft = Offset(x - bw * 0.56f, y - bh - 14f * s),
                size = Size(bw * 1.12f, 20f * s),
                cornerRadius = CornerRadius(5f * s, 5f * s)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    if (nightAlpha > 0.28f) listOf(Color(0xFFFEF08A), Color(0xFFD97706)) else listOf(Color(0xFF38BDF8), Color(0xFF0F2942))
                ),
                topLeft = Offset(x - bw * 0.30f, y - bh * 0.52f),
                size = Size(bw * 0.60f, bh * 0.36f),
                cornerRadius = CornerRadius(7f * s, 7f * s)
            )
            if (s > 0.28f && prop.signText.isNotEmpty()) {
                drawRoundRect(Color(0xFF0D1B2A), Offset(x - bw * 0.44f, y - bh + 7f * s), Size(bw * 0.88f, 26f * s), CornerRadius(6f * s, 6f * s))
                signPaint.textSize = (14.5f * s).coerceAtLeast(8f)
                drawContext.canvas.nativeCanvas.drawText(prop.signText, x, y - bh + 25f * s, signPaint)
            }
        }
    }
}
