package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.game.model.CargoCategory
import com.example.game.model.GameCatalog
import com.example.game.model.TruckBodyStyle
import com.example.game.model.TruckSpec
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cinema-grade stylized 3D-shaded Iranian truck renderer with metallic clearcoat paint,
 * chrome reflections, detailed cargo loads, ambient occlusion, animated exhaust puffs,
 * and reflective ground bounce used in Main Menu, Garage, and Upgrade screens.
 */
@Composable
fun TruckShowcaseCanvas(
    spec: TruckSpec,
    colorIndex: Int,
    wheelIndex: Int,
    wheelSpinRad: Float = 0f,
    bobOffset: Float = 0f,
    cargoCategory: CargoCategory? = CargoCategory.WATERMELON,
    headlightsOn: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colorOption = GameCatalog.truckColors.getOrElse(colorIndex) { GameCatalog.truckColors.first() }
    val wheelOption = GameCatalog.wheelOptions.getOrElse(wheelIndex) { GameCatalog.wheelOptions.first() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val groundY = h * 0.81f
        val yOff = bobOffset
        val truckBaseY = groundY - h * 0.03f + yOff

        // Multi-layer soft ambient occlusion contact shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x99060D14), Color(0x440D1B2A), Color.Transparent),
                center = Offset(w * 0.50f, groundY + h * 0.02f),
                radius = w * 0.44f
            ),
            topLeft = Offset(w * 0.06f, groundY - h * 0.04f),
            size = Size(w * 0.88f, h * 0.14f)
        )

        val primary = colorOption.primary
        val highlightPaint = lerp(primary, Color.White, 0.42f)
        val deepShadow = lerp(colorOption.accent, Color(0xFF0A0F14), 0.35f)
        val isLongNose = spec.bodyStyle == TruckBodyStyle.BENZ_1924 || spec.bodyStyle == TruckBodyStyle.BENZ_10_TON
        val isModern = spec.bodyStyle == TruckBodyStyle.VOLVO_FH || spec.bodyStyle == TruckBodyStyle.SCANIA
        val isMini = spec.bodyStyle == TruckBodyStyle.MINI_TRUCK

        val bedLeft = if (isMini) w * 0.16f else w * 0.09f
        val bedRight = if (isLongNose) w * 0.55f else w * 0.60f
        val bedBottom = truckBaseY - h * 0.15f
        val bedTop = truckBaseY - (if (isModern) h * 0.53f else h * 0.45f)

        // Subtle warm ground reflection of truck paint
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w * 0.66f, groundY + h * 0.03f),
                radius = w * 0.24f
            ),
            topLeft = Offset(w * 0.44f, groundY - h * 0.01f),
            size = Size(w * 0.44f, h * 0.10f)
        )

        // Animated diesel exhaust smoke puffs behind cab
        val exhaustX = bedRight + w * 0.002f
        val exhaustTopY = truckBaseY - (if (isModern) h * 0.59f else h * 0.52f)
        for (i in 0..3) {
            val phase = ((wheelSpinRad * 0.22f + i * 0.28f) % 1f)
            val puffX = exhaustX - phase * w * 0.12f - sin(phase * 6f) * 8f
            val puffY = exhaustTopY - phase * h * 0.16f
            val puffR = (7f + phase * 18f) * (h / 200f).coerceIn(0.6f, 1.4f)
            drawCircle(
                color = Color(0xFFE2E8F0).copy(alpha = (1f - phase) * 0.28f),
                radius = puffR,
                center = Offset(puffX, puffY)
            )
        }

        // Heavy steel chassis ladder frame & air tanks
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))),
            topLeft = Offset(bedLeft + w * 0.01f, bedBottom - h * 0.02f),
            size = Size(w * 0.72f, h * 0.085f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Side underrun guard bars
        drawLine(Color(0xFFCBD5E1), Offset(w * 0.36f, bedBottom + h * 0.035f), Offset(w * 0.54f, bedBottom + h * 0.035f), 4f)
        drawLine(Color(0xFF94A3B8), Offset(w * 0.36f, bedBottom + h * 0.06f), Offset(w * 0.54f, bedBottom + h * 0.06f), 4f)

        // Polished cylindrical aluminum fuel tank with straps
        val tankLeft = w * 0.38f
        val tankW = w * 0.15f
        val tankTop = bedBottom - h * 0.01f
        val tankH = h * 0.095f
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF475569), Color(0xFF1E293B))
            ),
            topLeft = Offset(tankLeft, tankTop),
            size = Size(tankW, tankH),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Mounting straps
        drawRect(Color(0xFF0F172A), Offset(tankLeft + tankW * 0.22f, tankTop), Size(4f, tankH))
        drawRect(Color(0xFF0F172A), Offset(tankLeft + tankW * 0.74f, tankTop), Size(4f, tankH))

        // Vertical chrome exhaust stack + heat shield holes
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFF8FAFC), Color(0xFF334155))),
            topLeft = Offset(bedRight - w * 0.012f, exhaustTopY),
            size = Size(w * 0.025f, bedBottom - exhaustTopY),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // --- HIGH-DETAIL CARGO BED ---
        if (cargoCategory == CargoCategory.FUEL) {
            val tankBodyTop = bedTop + h * 0.03f
            val tankBodyH = bedBottom - tankBodyTop - h * 0.01f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFF451A03))
                ),
                topLeft = Offset(bedLeft, tankBodyTop),
                size = Size(bedRight - bedLeft, tankBodyH),
                cornerRadius = CornerRadius(42f, 42f)
            )
            // Specular sky reflection band across fuel tanker
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xAAFFFFFF), Color.Transparent)),
                topLeft = Offset(bedLeft + 18f, tankBodyTop + 8f),
                size = Size(bedRight - bedLeft - 36f, tankBodyH * 0.22f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            // Hazard chevrons & reinforcing rings
            drawRect(
                color = Color(0xFFDC2626),
                topLeft = Offset(bedLeft + (bedRight - bedLeft) * 0.42f, tankBodyTop),
                size = Size((bedRight - bedLeft) * 0.14f, tankBodyH)
            )
            drawRect(
                color = Color(0xFFFACC15),
                topLeft = Offset(bedLeft + (bedRight - bedLeft) * 0.47f, tankBodyTop),
                size = Size((bedRight - bedLeft) * 0.04f, tankBodyH)
            )
            for (r in listOf(0.24f, 0.76f)) {
                val rx = bedLeft + (bedRight - bedLeft) * r
                drawLine(Color(0xFF451A03), Offset(rx, tankBodyTop + 3f), Offset(rx, tankBodyTop + tankBodyH - 3f), 5f)
            }
            // Top dome hatches
            for (hx in listOf(0.30f, 0.68f)) {
                drawRoundRect(
                    Color(0xFFCBD5E1),
                    Offset(bedLeft + (bedRight - bedLeft) * hx - 12f, tankBodyTop - 10f),
                    Size(24f, 14f),
                    CornerRadius(4f, 4f)
                )
            }
        } else {
            val boxTop = bedTop + h * 0.09f
            val boxH = bedBottom - boxTop
            val boxW = bedRight - bedLeft

            // Detailed cargo peeking above rails
            when (cargoCategory) {
                CargoCategory.WATERMELON -> {
                    for (i in 0..5) {
                        val cx = bedLeft + w * 0.055f + i * (boxW - w * 0.11f) / 5f
                        val r = h * 0.058f
                        drawCircle(Color(0xFF14532D), radius = r, center = Offset(cx, boxTop + r * 0.18f))
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF4ADE80), Color(0xFF15803D)),
                                center = Offset(cx - r * 0.25f, boxTop - r * 0.1f),
                                radius = r
                            ),
                            radius = r * 0.88f,
                            center = Offset(cx, boxTop + r * 0.18f)
                        )
                        // Stripes
                        drawArc(Color(0xFF052E16), 200f, 140f, false, Offset(cx - r * 0.7f, boxTop - r * 0.6f), Size(r * 1.4f, r * 1.4f), style = Stroke(3.5f))
                    }
                }
                CargoCategory.BRICK -> {
                    for (row in 0..1) {
                        for (col in 0..5) {
                            val bx = bedLeft + w * 0.025f + col * (boxW - w * 0.05f) / 6f
                            val by = boxTop - h * 0.08f + row * h * 0.042f
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(Color(0xFFEA580C), Color(0xFF9A3412))),
                                topLeft = Offset(bx, by),
                                size = Size(boxW / 6.7f, h * 0.036f),
                                cornerRadius = CornerRadius(3f, 3f)
                            )
                        }
                    }
                }
                CargoCategory.CEMENT -> {
                    for (i in 0..3) {
                        val sx = bedLeft + w * 0.03f + i * (boxW - w * 0.06f) / 4f
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFF94A3B8))),
                            topLeft = Offset(sx, boxTop - h * 0.075f),
                            size = Size(boxW / 4.5f, h * 0.09f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawLine(Color(0xFFDC2626), Offset(sx + 6f, boxTop - h * 0.03f), Offset(sx + boxW / 4.5f - 6f, boxTop - h * 0.03f), 3f)
                    }
                }
                CargoCategory.STEEL -> {
                    // Stacked strapped steel I-beams & rebar gleaming along bed
                    for (row in 0..2) {
                        val by = boxTop - h * 0.022f - row * h * 0.028f
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFF334155))),
                            topLeft = Offset(bedLeft + 4f, by),
                            size = Size(boxW - 8f, h * 0.024f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    // Heavy orange ratchet tie-down straps
                    for (frac in listOf(0.26f, 0.50f, 0.74f)) {
                        val sx = bedLeft + boxW * frac
                        drawLine(Color(0xFFEA580C), Offset(sx, boxTop - h * 0.085f), Offset(sx, boxTop + 8f), 4f)
                    }
                }
                CargoCategory.MINERAL -> {
                    // Crushed gravel & quarry stone mound peeking high above bed
                    val mound = Path().apply {
                        moveTo(bedLeft + 8f, boxTop + 4f)
                        quadraticTo(bedLeft + boxW * 0.30f, boxTop - h * 0.14f, bedLeft + boxW * 0.52f, boxTop - h * 0.11f)
                        quadraticTo(bedLeft + boxW * 0.78f, boxTop - h * 0.15f, bedRight - 8f, boxTop + 4f)
                        close()
                    }
                    drawPath(mound, brush = Brush.verticalGradient(listOf(Color(0xFF94A3B8), Color(0xFF57534E), Color(0xFF292524))))
                    for (k in 0..9) {
                        val px = bedLeft + boxW * (0.14f + k * 0.075f)
                        val py = boxTop - h * (0.02f + (k % 3) * 0.028f)
                        drawCircle(if (k % 2 == 0) Color(0xFFD6D3D1) else Color(0xFF44403C), 3.5f, Offset(px, py))
                    }
                }
                CargoCategory.AGRICULTURE -> {
                    // Golden burlap wheat/rice sacks stacked tightly
                    for (i in 0..4) {
                        val sx = bedLeft + w * 0.022f + i * (boxW - w * 0.044f) / 5f
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFFE7C896), Color(0xFFB4854E), Color(0xFF785127))),
                            topLeft = Offset(sx, boxTop - h * 0.078f),
                            size = Size(boxW / 5.4f, h * 0.095f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        drawLine(Color(0xFF15803D), Offset(sx + 6f, boxTop - h * 0.032f), Offset(sx + boxW / 5.4f - 6f, boxTop - h * 0.032f), 2.5f)
                    }
                }
                CargoCategory.APPLIANCES -> {
                    // Tall corrugated appliance cartons with fragile tape
                    for (i in 0..2) {
                        val cx = bedLeft + 10f + i * ((boxW - 20f) / 3f)
                        val cw = ((boxW - 28f) / 3f)
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1))),
                            topLeft = Offset(cx, boxTop - h * 0.11f),
                            size = Size(cw, h * 0.12f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawRect(Color(0xFF0E7C7B), Offset(cx + cw * 0.18f, boxTop - h * 0.065f), Size(cw * 0.64f, 8f))
                    }
                }
                CargoCategory.LIVESTOCK -> {
                    // Raised slatted wooden livestock carrier rail
                    drawRoundRect(
                        color = Color(0xFF78350F),
                        topLeft = Offset(bedLeft + 4f, boxTop - h * 0.11f),
                        size = Size(boxW - 8f, h * 0.12f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 4.5f)
                    )
                    drawLine(Color(0xFF92400E), Offset(bedLeft + 6f, boxTop - h * 0.055f), Offset(bedRight - 6f, boxTop - h * 0.055f), 5f)
                    for (p in 1..4) {
                        val px = bedLeft + boxW * (p / 5f)
                        drawLine(Color(0xFF78350F), Offset(px, boxTop - h * 0.11f), Offset(px, boxTop + 2f), 4f)
                    }
                }
                else -> {
                    val tarpBase = cargoCategory?.badgeColor ?: Color(0xFF0E7C7B)
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(lerp(tarpBase, Color.White, 0.25f), tarpBase, lerp(tarpBase, Color.Black, 0.3f))),
                        topLeft = Offset(bedLeft + 4f, bedTop),
                        size = Size(boxW - 8f, h * 0.14f),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    // Tarp rope lines
                    for (i in 1..4) {
                        val rx = bedLeft + boxW * (i / 5f)
                        drawLine(Color(0x66000000), Offset(rx, bedTop + 4f), Offset(rx - 6f, boxTop + 6f), 2.5f)
                    }
                }
            }

            // Wooden/steel Iranian slatted cargo box
            val boxLight = if (isModern) Color(0xFFF1F5F9) else Color(0xFFD97706)
            val boxMid = if (isModern) Color(0xFFCBD5E1) else Color(0xFFB45309)
            val boxDark = if (isModern) Color(0xFF64748B) else Color(0xFF78350F)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(boxLight, boxMid, boxDark)),
                topLeft = Offset(bedLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Persian decorative turquoise trim stripe along cargo body
            drawRect(
                color = Color(0xFF0E7C7B),
                topLeft = Offset(bedLeft + 4f, boxTop + boxH * 0.44f),
                size = Size(boxW - 8f, boxH * 0.14f)
            )
            drawRect(
                color = Color(0xFFFACC15),
                topLeft = Offset(bedLeft + 4f, boxTop + boxH * 0.44f),
                size = Size(boxW - 8f, 3f)
            )
            drawRect(
                color = Color(0xFFFACC15),
                topLeft = Offset(bedLeft + 4f, boxTop + boxH * 0.58f - 3f),
                size = Size(boxW - 8f, 3f)
            )
            // Vertical structural ribs + rivets
            for (i in 1..5) {
                val sx = bedLeft + boxW * (i / 6f)
                drawLine(Color(0x55000000), Offset(sx, boxTop + 4f), Offset(sx, bedBottom - 4f), 3.5f)
                drawLine(Color(0x33FFFFFF), Offset(sx + 3f, boxTop + 4f), Offset(sx + 3f, bedBottom - 4f), 1.5f)
            }
            // Side amber LED marker lights along bottom rail
            for (m in 0..3) {
                val mx = bedLeft + boxW * (0.14f + m * 0.24f)
                drawCircle(Color(0xFFFDE047), radius = 3.5f, center = Offset(mx, bedBottom - 5f))
            }
            // Outline bevel
            drawRoundRect(
                color = Color(0x550F172A),
                topLeft = Offset(bedLeft, boxTop),
                size = Size(boxW, boxH),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 2.5f)
            )
        }

        // --- HIGH-DETAIL CAB ---
        val cabLeft = bedRight + w * 0.015f
        val cabRight = if (isLongNose) w * 0.88f else w * 0.85f
        val cabW = cabRight - cabLeft
        val cabTop = truckBaseY - (if (isModern) h * 0.59f else h * 0.50f)

        if (isLongNose) {
            // Classic Benz 1924 / 10-Ton sculpted cab
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(highlightPaint, primary, deepShadow)),
                topLeft = Offset(cabLeft, cabTop),
                size = Size(cabW * 0.62f, bedBottom - cabTop + h * 0.03f),
                cornerRadius = CornerRadius(22f, 22f)
            )
            // Classic rounded engine snout with highlight
            val hoodTop = cabTop + h * 0.19f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(highlightPaint, primary, deepShadow)),
                topLeft = Offset(cabLeft + cabW * 0.46f, hoodTop),
                size = Size(cabW * 0.54f, bedBottom - hoodTop + h * 0.03f),
                cornerRadius = CornerRadius(26f, 26f)
            )
            // Hood specular crease
            drawLine(
                color = Color(0x88FFFFFF),
                start = Offset(cabLeft + cabW * 0.50f, hoodTop + 7f),
                end = Offset(cabRight - 14f, hoodTop + 10f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            // Iconic Iranian turquoise cab visor / crown
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF14B8A6), Color(0xFF0E7C7B), Color(0xFF064E52))),
                topLeft = Offset(cabLeft + 6f, cabTop - h * 0.032f),
                size = Size(cabW * 0.66f, h * 0.052f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Roof orange marker lamps
            for (l in 0..2) {
                drawCircle(Color(0xFFFDE047), radius = 3.5f, center = Offset(cabLeft + 18f + l * 18f, cabTop - h * 0.01f))
            }
            // Radiator grill chrome slats
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFF64748B))),
                topLeft = Offset(cabRight - w * 0.025f, hoodTop + h * 0.05f),
                size = Size(w * 0.026f, h * 0.13f),
                cornerRadius = CornerRadius(5f, 5f)
            )
        } else {
            // Flat-face aero Volvo FH / Scania / Kamaz / Mini-truck cab
            val cabPath = Path().apply {
                moveTo(cabLeft, bedBottom + h * 0.03f)
                lineTo(cabLeft, cabTop + h * 0.06f)
                quadraticTo(cabLeft, cabTop, cabLeft + cabW * 0.22f, cabTop)
                lineTo(cabLeft + cabW * 0.72f, cabTop)
                quadraticTo(cabRight - w * 0.01f, cabTop + h * 0.06f, cabRight, cabTop + h * 0.20f)
                lineTo(cabRight, bedBottom + h * 0.03f)
                close()
            }
            drawPath(
                cabPath,
                brush = Brush.verticalGradient(listOf(highlightPaint, primary, deepShadow))
            )
            drawPath(cabPath, Color(0x550F172A), style = Stroke(width = 2.2f))

            // Aerodynamic roof spoiler
            if (isModern) {
                val spoiler = Path().apply {
                    moveTo(cabLeft + 4f, cabTop + 10f)
                    lineTo(cabLeft + 4f, cabTop - h * 0.07f)
                    lineTo(cabLeft + cabW * 0.62f, cabTop + 2f)
                    close()
                }
                drawPath(spoiler, brush = Brush.verticalGradient(listOf(highlightPaint, primary)))
            }
            // Sleek side metallic livery stripe + clearcoat horizon reflection
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(Color(0xBBFFFFFF), Color(0x33FFFFFF), Color(0x66FDE68A))),
                topLeft = Offset(cabLeft + 8f, cabTop + h * 0.29f),
                size = Size(cabW * 0.86f, h * 0.038f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Front aero grille bars
            val grillTop = cabTop + h * 0.28f
            for (g in 0..2) {
                drawRoundRect(
                    Color(0xFF0F172A),
                    Offset(cabRight - w * 0.042f, grillTop + g * h * 0.038f),
                    Size(w * 0.038f, h * 0.022f),
                    CornerRadius(4f, 4f)
                )
            }
        }

        // Twin chrome roof air horns on heavy Iranian trucks
        if (!isMini) {
            val hornY = cabTop - h * 0.022f
            drawLine(Color(0xFFE2E8F0), Offset(cabLeft + cabW * 0.18f, hornY), Offset(cabLeft + cabW * 0.56f, hornY), 5f, cap = StrokeCap.Round)
            drawCircle(Color(0xFF475569), 4f, Offset(cabLeft + cabW * 0.56f, hornY))
        }

        // Curved tinted cabin glass with crisp sky reflection
        val winW = if (isLongNose) cabW * 0.38f else cabW * 0.56f
        val winLeft = cabLeft + w * 0.022f
        val winTop = cabTop + h * 0.055f
        val winH = h * 0.16f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7), Color(0xFF0C2238))),
            topLeft = Offset(winLeft, winTop),
            size = Size(winW, winH),
            cornerRadius = CornerRadius(12f, 12f)
        )
        // Diagonal glossy glass highlight
        drawPath(
            Path().apply {
                moveTo(winLeft + 6f, winTop + 4f)
                lineTo(winLeft + winW * 0.42f, winTop + 4f)
                lineTo(winLeft + winW * 0.20f, winTop + winH - 4f)
                lineTo(winLeft + 6f, winTop + winH - 4f)
                close()
            },
            color = Color(0x55FFFFFF)
        )
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(winLeft, winTop),
            size = Size(winW, winH),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 3f)
        )
        // Side door seam + chrome handle
        drawLine(Color(0x44000000), Offset(winLeft + winW * 0.92f, winTop + winH + 4f), Offset(winLeft + winW * 0.92f, bedBottom - 4f), 2.5f)
        drawRoundRect(Color(0xFFE2E8F0), Offset(winLeft + winW * 0.12f, winTop + winH + h * 0.045f), Size(16f, 5f), CornerRadius(3f, 3f))

        // Side wing mirror mounted on bracket
        drawLine(Color(0xFF1F2937), Offset(cabLeft + winW + 4f, winTop + 14f), Offset(cabLeft + winW + 18f, winTop + 14f), 4f)
        drawRoundRect(Color(0xFF0F172A), Offset(cabLeft + winW + 14f, winTop + 4f), Size(11f, h * 0.11f), CornerRadius(4f, 4f))

        // Heavy sculpted chrome bumper
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF475569))),
            topLeft = Offset(cabRight - w * 0.045f, bedBottom - h * 0.04f),
            size = Size(w * 0.075f, h * 0.095f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Volumetric Headlight glow cone
        val hlCenter = Offset(cabRight - w * 0.008f, bedBottom - h * 0.068f)
        if (headlightsOn) {
            val beam = Path().apply {
                moveTo(hlCenter.x, hlCenter.y - 10f)
                lineTo(w * 1.08f, hlCenter.y - 68f)
                lineTo(w * 1.08f, hlCenter.y + 68f)
                lineTo(hlCenter.x, hlCenter.y + 10f)
                close()
            }
            drawPath(
                beam,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xAAFEF08A), Color(0x33FEF08A), Color.Transparent),
                    startX = hlCenter.x,
                    endX = w * 1.08f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xCCFEF9C3), Color.Transparent), hlCenter, 34f),
                radius = 34f,
                center = hlCenter
            )
        }
        drawCircle(color = Color(0xFFFFFBEB), radius = h * 0.036f, center = hlCenter)
        drawCircle(color = Color(0xFF334155), radius = h * 0.036f, center = hlCenter, style = Stroke(width = 3f))

        // Wheel arch shadow wells
        val wheelRadius = if (isMini) h * 0.115f else h * 0.142f
        val wheelY = groundY - wheelRadius + h * 0.015f
        val rearX1 = bedLeft + w * 0.115f
        val rearX2 = bedLeft + w * 0.258f
        val frontX = cabRight - (if (isLongNose) w * 0.088f else w * 0.105f)

        drawCircle(Color(0xAA070B12), wheelRadius * 1.15f, Offset(rearX1, wheelY - 4f))
        if (!isMini) drawCircle(Color(0xAA070B12), wheelRadius * 1.15f, Offset(rearX2, wheelY - 4f))
        drawCircle(Color(0xAA070B12), wheelRadius * 1.15f, Offset(frontX, wheelY - 4f))

        drawStylizedWheel(Offset(rearX1, wheelY), wheelRadius, wheelOption.rimColor, wheelSpinRad)
        if (!isMini) drawStylizedWheel(Offset(rearX2, wheelY), wheelRadius, wheelOption.rimColor, wheelSpinRad)
        drawStylizedWheel(Offset(frontX, wheelY), wheelRadius, wheelOption.rimColor, wheelSpinRad)
    }
}

fun DrawScope.drawStylizedWheel(
    center: Offset,
    radius: Float,
    rimColor: Color,
    spinRad: Float
) {
    // Deep rubber tire with subtle metallic sidewall sheen
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF374151), Color(0xFF111827), Color(0xFF030712)),
            center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
            radius = radius * 1.25f
        ),
        radius = radius,
        center = center
    )
    // Tread ring
    drawCircle(color = Color(0xFF334155), radius = radius * 0.84f, center = center, style = Stroke(width = radius * 0.11f))

    // Deep-dish metallic alloy rim
    drawCircle(
        brush = Brush.radialGradient(
            listOf(lerp(rimColor, Color.White, 0.55f), rimColor, lerp(rimColor, Color.Black, 0.45f)),
            center = Offset(center.x - radius * 0.16f, center.y - radius * 0.18f),
            radius = radius * 0.72f
        ),
        radius = radius * 0.58f,
        center = center
    )
    // Inner hub drum
    drawCircle(color = Color(0xFF1E293B), radius = radius * 0.23f, center = center)
    drawCircle(color = Color(0xFF94A3B8), radius = radius * 0.10f, center = center)

    // Rotating spokes & lug nuts
    val degrees = Math.toDegrees(spinRad.toDouble()).toFloat()
    rotate(degrees = degrees, pivot = center) {
        for (i in 0..5) {
            val angle = i * (Math.PI / 3.0)
            val dx = (cos(angle) * radius * 0.40f).toFloat()
            val dy = (sin(angle) * radius * 0.40f).toFloat()
            drawCircle(color = Color(0xFF0F172A), radius = radius * 0.085f, center = Offset(center.x + dx, center.y + dy))
            drawCircle(color = Color(0x99FFFFFF), radius = radius * 0.03f, center = Offset(center.x + dx * 0.85f, center.y + dy * 0.85f))
        }
    }
}

/**
 * Ultra-detailed 3D-perspective rear truck drawn in Third-Person & Free Camera driving views.
 * Includes dynamic side-wall extrusion during steering, billowing exhaust puffs, tire dust,
 * dual LED brake halo blooms, mudflaps, chrome bar, and reflective cargo straps!
 */
fun DrawScope.drawRearPlayerTruck(
    centerX: Float,
    groundY: Float,
    scale: Float,
    bodyColor: Color,
    accentColor: Color,
    cargoCategory: CargoCategory?,
    headlightsOn: Boolean,
    brakeActive: Boolean,
    tiltDeg: Float,
    bumpY: Float,
    wheelSpin: Float,
    wetRoad: Boolean = false
) {
    val tw = 176f * scale
    val th = 158f * scale
    val y = groundY + bumpY
    val sideShift = (tiltDeg * 2.2f * scale).coerceIn(-22f * scale, 22f * scale)
    val hiBody = lerp(bodyColor, Color.White, 0.36f)
    val darkBody = lerp(accentColor, Color.Black, 0.38f)

    // Wide diffused contact shadow beneath truck
    drawOval(
        brush = Brush.radialGradient(
            listOf(Color(0xBB050A10), Color(0x66050A10), Color.Transparent),
            center = Offset(centerX, y + 2f * scale),
            radius = tw * 0.72f
        ),
        topLeft = Offset(centerX - tw * 0.66f, y - 16f * scale),
        size = Size(tw * 1.32f, 36f * scale)
    )

    // Rear tire plumes: cool white-blue mist spray on wet roads, warm dust on dry highways
    val plumeColor = if (wetRoad) Color(0xFFE0F2FE) else Color(0xFFD6B98C)
    for (side in listOf(-1f, 1f)) {
        val dustX = centerX + side * tw * 0.39f
        for (p in 0..2) {
            val ph = ((wheelSpin * 0.4f + p * 0.33f) % 1f)
            drawCircle(
                color = plumeColor.copy(alpha = (1f - ph) * (if (wetRoad) 0.34f else 0.24f)),
                radius = (10f + ph * (if (wetRoad) 26f else 20f)) * scale,
                center = Offset(dustX + side * ph * 19f * scale, y - 6f * scale - ph * 14f * scale)
            )
        }
    }

    // Dynamic headlight pools shining ahead onto the asphalt
    if (headlightsOn) {
        for (side in listOf(-1f, 1f)) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FEF08A), Color(0x18FEF08A), Color.Transparent),
                    center = Offset(centerX + side * tw * 0.36f, y - 135f * scale),
                    radius = tw * 0.85f
                ),
                topLeft = Offset(centerX + side * tw * 0.36f - tw * 0.72f, y - 245f * scale),
                size = Size(tw * 1.44f, 220f * scale)
            )
        }
    }

    rotate(degrees = tiltDeg, pivot = Offset(centerX, y)) {
        // Billowing diesel exhaust stack puff on right corner
        val exX = centerX + tw * 0.43f
        val exY = y - th - 14f * scale
        for (i in 0..2) {
            val ph = ((wheelSpin * 0.25f + i * 0.33f) % 1f)
            drawCircle(
                color = Color(0xFFE2E8F0).copy(alpha = (1f - ph) * 0.26f),
                radius = (8f + ph * 16f) * scale,
                center = Offset(exX + sin(ph * 5f) * 8f * scale, exY - ph * 34f * scale)
            )
        }

        // Twin rear dual tires with deep treads
        for (side in listOf(-1f, 1f)) {
            val tx = if (side < 0) centerX - tw * 0.49f else centerX + tw * 0.49f - 36f * scale
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0B0F17))),
                topLeft = Offset(tx, y - 44f * scale),
                size = Size(36f * scale, 46f * scale),
                cornerRadius = CornerRadius(7f * scale, 7f * scale)
            )
            // Moving tread notches
            for (n in 0..2) {
                val ty = y - 36f * scale + ((wheelSpin * 16f + n * 14f) % 32f) * scale
                drawLine(Color(0xFF020617), Offset(tx + 3f * scale, ty), Offset(tx + 33f * scale, ty), 3f * scale)
            }
            // Rubber mudflap behind wheel
            drawRoundRect(
                color = Color(0xFF18181B),
                topLeft = Offset(tx + 2f * scale, y - 14f * scale),
                size = Size(32f * scale, 18f * scale),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }

        // Differential axle & hanging spare tire silhouette under frame
        drawLine(Color(0xFF1E293B), Offset(centerX - tw * 0.34f, y - 28f * scale), Offset(centerX + tw * 0.34f, y - 28f * scale), 10f * scale)
        drawCircle(Color(0xFF0F172A), radius = 16f * scale, center = Offset(centerX, y - 26f * scale))

        // 3D-extruded side wall (gives authentic turning depth!)
        val boxTop = y - th
        val boxBottom = y - 38f * scale
        val boxLeft = centerX - tw * 0.47f
        val boxRight = centerX + tw * 0.47f

        if (sideShift < -1f) {
            val sideWall = Path().apply {
                moveTo(boxRight, boxTop)
                lineTo(boxRight - sideShift, boxTop + 12f * scale)
                lineTo(boxRight - sideShift, boxBottom - 6f * scale)
                lineTo(boxRight, boxBottom)
                close()
            }
            drawPath(sideWall, darkBody)
        } else if (sideShift > 1f) {
            val sideWall = Path().apply {
                moveTo(boxLeft, boxTop)
                lineTo(boxLeft - sideShift, boxTop + 12f * scale)
                lineTo(boxLeft - sideShift, boxBottom - 6f * scale)
                lineTo(boxLeft, boxBottom)
                close()
            }
            drawPath(sideWall, darkBody)
        }

        // Roof edge receding slightly toward horizon (true 3D top face)
        val roofPath = Path().apply {
            moveTo(boxLeft, boxTop)
            lineTo(boxRight, boxTop)
            lineTo(boxRight - 14f * scale - sideShift * 0.6f, boxTop - 16f * scale)
            lineTo(boxLeft + 14f * scale - sideShift * 0.6f, boxTop - 16f * scale)
            close()
        }
        drawPath(
            roofPath,
            brush = Brush.verticalGradient(listOf(lerp(hiBody, Color.White, 0.3f), hiBody))
        )

        // Main cargo rear door / tanker bulkhead
        val corner = if (cargoCategory == CargoCategory.FUEL) 50f * scale else 14f * scale
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(
                    if (cargoCategory == CargoCategory.FUEL) Color(0xFFFDE68A) else hiBody,
                    if (cargoCategory == CargoCategory.FUEL) Color(0xFFD97706) else bodyColor,
                    if (cargoCategory == CargoCategory.FUEL) Color(0xFF78350F) else darkBody
                )
            ),
            topLeft = Offset(boxLeft, boxTop),
            size = Size(tw * 0.94f, boxBottom - boxTop),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Glossy metallic sheen highlight across rear doors
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0x44FFFFFF), Color.Transparent)),
            topLeft = Offset(boxLeft + 8f * scale, boxTop + 6f * scale),
            size = Size(tw * 0.94f - 16f * scale, (boxBottom - boxTop) * 0.25f),
            cornerRadius = CornerRadius(10f * scale, 10f * scale)
        )

        if (cargoCategory != CargoCategory.FUEL) {
            // Subtle corrugated steel vertical container ribs across rear doors
            val ribCount = 8
            for (r in 1 until ribCount) {
                val rx = boxLeft + (boxRight - boxLeft) * (r.toFloat() / ribCount)
                drawLine(Color(0x28000000), Offset(rx, boxTop + 12f * scale), Offset(rx, boxBottom - 10f * scale), 3f * scale)
                drawLine(Color(0x22FFFFFF), Offset(rx + 2.5f * scale, boxTop + 12f * scale), Offset(rx + 2.5f * scale, boxBottom - 10f * scale), 1.4f * scale)
            }
            // Double cargo door seam + heavy steel locking cam bars + hinges
            drawLine(Color(0x880F172A), Offset(centerX, boxTop + 8f * scale), Offset(centerX, boxBottom - 8f * scale), 3.4f * scale)
            for (barOff in listOf(-12f, 12f)) {
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFF8FAFC), Color(0xFF334155))),
                    start = Offset(centerX + barOff * scale, boxTop + 10f * scale),
                    end = Offset(centerX + barOff * scale, boxBottom - 10f * scale),
                    strokeWidth = 5f * scale
                )
                // Latch handle
                drawRoundRect(
                    Color(0xFF1E293B),
                    Offset(centerX + barOff * scale - 6f * scale, boxBottom - 36f * scale),
                    Size(12f * scale, 10f * scale),
                    CornerRadius(2f, 2f)
                )
            }
            // Heavy side door hinges
            for (hy in listOf(0.24f, 0.54f, 0.80f)) {
                val hingeY = boxTop + (boxBottom - boxTop) * hy
                drawRoundRect(Color(0xFF334155), Offset(boxLeft + 3f * scale, hingeY), Size(14f * scale, 6f * scale), CornerRadius(2f, 2f))
                drawRoundRect(Color(0xFF334155), Offset(boxRight - 17f * scale, hingeY), Size(14f * scale, 6f * scale), CornerRadius(2f, 2f))
            }

            // Decorative Persian turquoise & gold border panel
            drawRoundRect(
                color = Color(0xFF0E7C7B),
                topLeft = Offset(centerX - tw * 0.39f, boxTop + 16f * scale),
                size = Size(tw * 0.78f, th * 0.44f),
                cornerRadius = CornerRadius(10f * scale, 10f * scale),
                style = Stroke(width = 4.5f * scale)
            )
            // Gold pinstripe inside panel
            drawRoundRect(
                color = Color(0xCCFACC15),
                topLeft = Offset(centerX - tw * 0.36f, boxTop + 21f * scale),
                size = Size(tw * 0.72f, th * 0.38f),
                cornerRadius = CornerRadius(7f * scale, 7f * scale),
                style = Stroke(width = 1.6f * scale)
            )
            // Cargo emblem bar
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(
                        lerp(cargoCategory?.badgeColor ?: Color(0xFFFACC15), Color.Black, 0.18f),
                        cargoCategory?.badgeColor ?: Color(0xFFFACC15),
                        lerp(cargoCategory?.badgeColor ?: Color(0xFFFACC15), Color.White, 0.2f),
                        cargoCategory?.badgeColor ?: Color(0xFFFACC15)
                    )
                ),
                topLeft = Offset(centerX - tw * 0.27f, boxTop + 34f * scale),
                size = Size(tw * 0.54f, 18f * scale),
                cornerRadius = CornerRadius(9f * scale, 9f * scale)
            )
            // Reflective white/red ECE-104 safety tape along lower rear door edge
            for (sIdx in 0..7) {
                val tx = boxLeft + 10f * scale + sIdx * ((tw * 0.94f - 20f * scale) / 8f)
                val sw = ((tw * 0.94f - 20f * scale) / 8f) - 2f * scale
                drawRect(
                    color = if (sIdx % 2 == 0) Color(0xFFEF4444) else Color(0xFFF8FAFC),
                    topLeft = Offset(tx, boxBottom - 9f * scale),
                    size = Size(sw, 5f * scale)
                )
            }
            // Rubber dock bumpers
            drawRoundRect(Color(0xFF0B0F17), Offset(boxLeft + 8f * scale, boxBottom - 6f * scale), Size(14f * scale, 12f * scale), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF0B0F17), Offset(boxRight - 22f * scale, boxBottom - 6f * scale), Size(14f * scale, 12f * scale), CornerRadius(3f, 3f))
        } else {
            // Fuel tanker rear catwalk ladder & pressure gauge detail
            for (r in 0..4) {
                val ry = boxTop + 14f * scale + r * 18f * scale
                drawLine(Color(0xFF334155), Offset(boxRight - 26f * scale, ry), Offset(boxRight - 10f * scale, ry), 2.5f * scale)
            }
            drawLine(Color(0xFF475569), Offset(boxRight - 26f * scale, boxTop + 10f * scale), Offset(boxRight - 26f * scale, boxBottom - 10f * scale), 3f * scale)
            drawLine(Color(0xFF475569), Offset(boxRight - 10f * scale, boxTop + 10f * scale), Offset(boxRight - 10f * scale, boxBottom - 10f * scale), 3f * scale)
            // Reflective red-white hazard diamond on fuel tanker
            val diamond = Path().apply {
                val cy = boxTop + (boxBottom - boxTop) * 0.45f
                moveTo(centerX, cy - 22f * scale)
                lineTo(centerX + 24f * scale, cy)
                lineTo(centerX, cy + 22f * scale)
                lineTo(centerX - 24f * scale, cy)
                close()
            }
            drawPath(diamond, Color(0xFFDC2626))
            drawPath(diamond, Color.White, style = Stroke(width = 3f * scale))
        }

        // Top red LED clearance lights + subtle halo glow
        for (lx in listOf(-0.40f, -0.14f, 0.14f, 0.40f)) {
            val cPos = Offset(centerX + tw * lx, boxTop + 5f * scale)
            drawCircle(Color(0x44FF3B30), radius = 9f * scale, center = cPos)
            drawCircle(Color(0xFFFF3B30), radius = 3.8f * scale, center = cPos)
        }
        // Overhead warm amber roof beacon flasher bar
        val amberGlow = 0.55f + 0.45f * sin(wheelSpin * 2.5f)
        drawRoundRect(Color(0xFFF59E0B).copy(alpha = 0.35f * amberGlow), Offset(centerX - 22f * scale, boxTop - 22f * scale), Size(44f * scale, 10f * scale), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFFFACC15), Offset(centerX - 16f * scale, boxTop - 20f * scale), Size(32f * scale, 6f * scale), CornerRadius(3f, 3f))

        // Chrome rear bumper with diagonal red/white chevron end caps
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF1E293B))),
            topLeft = Offset(centerX - tw * 0.49f, y - 42f * scale),
            size = Size(tw * 0.98f, 20f * scale),
            cornerRadius = CornerRadius(5f * scale, 5f * scale)
        )
        // Subtle coiled air brake lines below bumper edge
        drawArc(Color(0xFF0F172A), 10f, 160f, false, Offset(centerX - 42f * scale, y - 26f * scale), Size(22f * scale, 16f * scale), style = Stroke(2.5f * scale))
        drawArc(Color(0xFFB91C1C), 10f, 160f, false, Offset(centerX + 20f * scale, y - 26f * scale), Size(22f * scale, 16f * scale), style = Stroke(2.5f * scale))

        // Iranian yellow freight license plate + white plate lamp illumination
        drawOval(Color(0x33FEF9C3), Offset(centerX - 30f * scale, y - 44f * scale), Size(60f * scale, 12f * scale))
        drawRoundRect(Color(0xFFFACC15), Offset(centerX - 27f * scale, y - 38f * scale), Size(54f * scale, 12f * scale), CornerRadius(3f, 3f))
        drawRect(Color(0xFF1D4ED8), Offset(centerX - 27f * scale, y - 38f * scale), Size(9f * scale, 12f * scale))
        drawLine(Color(0xFF0F172A), Offset(centerX - 14f * scale, y - 32f * scale), Offset(centerX + 22f * scale, y - 32f * scale), 2f * scale)

        // Glowing dual multi-chamber LED tail/brake light clusters with volumetric asphalt bloom
        val tailCore = if (brakeActive) Color(0xFFFF453A) else Color(0xFFB91C1C)
        if (brakeActive) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x77FF2D20), Color(0x28FF2D20), Color.Transparent),
                    center = Offset(centerX, y + 6f * scale),
                    radius = tw * 0.60f
                ),
                topLeft = Offset(centerX - tw * 0.60f, y - 16f * scale),
                size = Size(tw * 1.20f, 48f * scale)
            )
        }
        for (side in listOf(-1f, 1f)) {
            val lx = if (side < 0) centerX - tw * 0.46f else centerX + tw * 0.46f - 32f * scale
            val lc = Offset(lx + 16f * scale, y - 32f * scale)
            // Dark housing bezel
            drawRoundRect(Color(0xFF090D14), Offset(lx - 2f * scale, y - 39f * scale), Size(36f * scale, 14f * scale), CornerRadius(3.5f, 3.5f))
            if (brakeActive) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xDDFF2D20), Color.Transparent), lc, 44f * scale),
                    radius = 44f * scale,
                    center = lc
                )
            }
            // Brake LED bar
            drawRoundRect(tailCore, Offset(lx, y - 37f * scale), Size(20f * scale, 10f * scale), CornerRadius(2.5f, 2.5f))
            // Crisp white reverse lens sliver
            drawRoundRect(Color(0xFFE2E8F0), Offset(lx + 21f * scale, y - 37f * scale), Size(5f * scale, 10f * scale), CornerRadius(1.5f, 1.5f))
            // Amber turn signal lens
            drawRoundRect(Color(0xFFF59E0B), Offset(lx + 27f * scale, y - 37f * scale), Size(5f * scale, 10f * scale), CornerRadius(1.5f, 1.5f))
        }
    }
}
