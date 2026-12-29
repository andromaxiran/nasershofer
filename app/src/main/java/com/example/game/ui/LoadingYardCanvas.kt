package com.example.game.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.lerp
import com.example.game.model.CargoCategory
import com.example.game.model.GameCatalog
import com.example.game.model.TruckSpec
import kotlin.math.abs
import kotlin.math.sin

/**
 * Cinema-grade animated Iranian Freight Terminal & Loading Yard scene shown during
 * Cargo PICKUP (overhead gantry crane lowering cargo onto truck bed with suspension bounce)
 * and UNLOADING (animated yellow forklift lifting pallets & dust clouds).
 */
@Composable
fun LoadingYardScene(
    truckSpec: TruckSpec,
    truckColorIndex: Int,
    wheelIndex: Int,
    cargoCategory: CargoCategory,
    progress: Float,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val colorOption = GameCatalog.truckColors.getOrElse(truckColorIndex) { GameCatalog.truckColors.first() }
    val wheelOption = GameCatalog.wheelOptions.getOrElse(wheelIndex) { GameCatalog.wheelOptions.first() }

    val anim = rememberInfiniteTransition(label = "yard_anim")
    val cycle by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "yard_cycle"
    )
    val beacon by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, easing = LinearEasing), RepeatMode.Reverse),
        label = "yard_beacon"
    )

    // Suspension dip right when crane drops cargo onto the bed or forklift sets it down
    val dropBounce = if (cycle in 0.62f..0.78f) {
        sin(((cycle - 0.62f) / 0.16f) * Math.PI).toFloat() * 7.5f
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val groundY = h * 0.80f

        // 1. Warm golden Iranian terminal sky
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0C4A6E), Color(0xFF38BDF8), Color(0xFFFDE68A)),
                startY = 0f,
                endY = groundY * 0.85f
            ),
            size = Size(w, groundY)
        )
        // Soft sunlit god-ray diagonally across yard
        drawPath(
            Path().apply {
                moveTo(w * 0.08f, 0f)
                lineTo(w * 0.34f, 0f)
                lineTo(w * 0.72f, groundY)
                lineTo(w * 0.28f, groundY)
                close()
            },
            brush = Brush.verticalGradient(listOf(Color(0x2EFEF08A), Color.Transparent))
        )

        // Distant industrial warehouse & corrugated bay doors
        val whLeft = w * 0.04f
        val whW = w * 0.92f
        val whTop = h * 0.26f
        val whH = groundY - whTop
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8), Color(0xFF64748B))),
            topLeft = Offset(whLeft, whTop),
            size = Size(whW, whH),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Corrugated fascia teal stripe ("Iran Freight Terminal")
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF14B8A6), Color(0xFF0E7C7B), Color(0xFF064E52))),
            topLeft = Offset(whLeft - 4f, whTop - 10f),
            size = Size(whW + 8f, h * 0.075f)
        )
        // Three roll-up steel warehouse doors
        for (i in 0..2) {
            val dx = whLeft + whW * (0.06f + i * 0.31f)
            val dw = whW * 0.24f
            val doorTop = whTop + h * 0.16f
            val doorH = groundY - doorTop
            drawRoundRect(Color(0xFF1E293B), Offset(dx, doorTop), Size(dw, doorH), CornerRadius(6f, 6f))
            // Roll-up shutter slats
            val openRatio = if (i == 1) 0.70f else 0.15f
            val shutterH = doorH * (1f - openRatio)
            drawRect(Color(0xFF475569), Offset(dx + 3f, doorTop + 3f), Size(dw - 6f, shutterH))
            var sy = doorTop + 10f
            while (sy < doorTop + shutterH) {
                drawLine(Color(0xFF334155), Offset(dx + 3f, sy), Offset(dx + dw - 3f, sy), 1.8f)
                sy += 9f
            }
            // Warm interior warehouse light glow inside open center bay
            if (i == 1) {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0x55FEF08A), Color(0x18FEF08A))),
                    topLeft = Offset(dx + 4f, doorTop + shutterH),
                    size = Size(dw - 8f, doorH - shutterH)
                )
                // Stacked waiting crates inside bay
                for (c in 0..2) {
                    drawRoundRect(
                        color = lerp(cargoCategory.badgeColor, Color(0xFF78350F), 0.35f),
                        topLeft = Offset(dx + 14f + c * dw * 0.26f, groundY - 26f - (c % 2) * 14f),
                        size = Size(dw * 0.22f, 26f + (c % 2) * 14f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }

        // Stacked industrial shipping containers on far left & right
        drawContainerStack(x = w * 0.02f, groundY = groundY, cw = w * 0.14f, ch = h * 0.14f, color = Color(0xFFB91C1C))
        drawContainerStack(x = w * 0.85f, groundY = groundY, cw = w * 0.13f, ch = h * 0.13f, color = Color(0xFF0369A1))

        // Concrete yard slab with diagonal yellow safety hazard stripes
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF64748B), Color(0xFF475569), Color(0xFF334155))),
            topLeft = Offset(0f, groundY),
            size = Size(w, h - groundY)
        )
        drawLine(Color(0xFFFACC15), Offset(0f, groundY + 2f), Offset(w, groundY + 2f), 4f)
        for (i in 0..10) {
            val sx = i * (w / 9f)
            drawLine(Color(0x55FACC15), Offset(sx, groundY + 14f), Offset(sx + 26f, groundY + 14f), 3f)
        }

        // 2. Parked Detailed Player Truck in center-left receiving/unloading cargo
        val truckW = w * 0.62f
        val truckLeft = w * 0.10f
        val bedLeft = truckLeft + truckW * 0.06f
        val bedRight = truckLeft + truckW * 0.58f
        val bedTop = groundY - h * 0.34f + dropBounce
        val bedBottom = groundY - h * 0.12f + dropBounce

        // Soft ambient occlusion shadow beneath parked truck
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xAA020617), Color(0x44020617), Color.Transparent),
                Offset(truckLeft + truckW * 0.50f, groundY + 4f),
                truckW * 0.56f
            ),
            topLeft = Offset(truckLeft - 10f, groundY - 10f),
            size = Size(truckW + 20f, 28f)
        )
        // Chassis rail & fuel tank
        drawRoundRect(Color(0xFF0F172A), Offset(bedLeft, bedBottom - 4f), Size(truckW * 0.80f, h * 0.07f), CornerRadius(6f, 6f))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF64748B))),
            topLeft = Offset(bedLeft + truckW * 0.36f, bedBottom + 2f),
            size = Size(truckW * 0.14f, h * 0.06f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Progressive loaded cargo level on bed (fills up when LOADING, empties when UNLOADING!)
        val fillRatio = if (isLoading) progress.coerceIn(0f, 1f) else (1f - progress).coerceIn(0f, 1f)
        val crateCount = (fillRatio * 5f).toInt().coerceIn(0, 5)
        for (i in 0 until crateCount) {
            val cx = bedLeft + 6f + i * ((bedRight - bedLeft - 14f) / 5f)
            val cw = (bedRight - bedLeft - 22f) / 5f
            drawCargoLoadBlock(Offset(cx, bedTop - h * 0.09f), Size(cw, h * 0.11f), cargoCategory)
        }

        // Slatted wooden/steel bed walls
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFF92400E))),
            topLeft = Offset(bedLeft, bedTop),
            size = Size(bedRight - bedLeft, bedBottom - bedTop),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRect(Color(0xFF0E7C7B), Offset(bedLeft + 4f, bedTop + (bedBottom - bedTop) * 0.42f), Size(bedRight - bedLeft - 8f, 6f))

        // Painted glossy truck cab
        val cabLeft = bedRight + 4f
        val cabW = truckW * 0.31f
        val cabTop = groundY - h * 0.45f + dropBounce
        val hiPaint = lerp(colorOption.primary, Color.White, 0.35f)
        val darkPaint = lerp(colorOption.accent, Color.Black, 0.3f)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(hiPaint, colorOption.primary, darkPaint)),
            topLeft = Offset(cabLeft, cabTop),
            size = Size(cabW, bedBottom - cabTop + 6f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Cab glossy window & chrome bumper
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7), Color(0xFF0F172A))),
            topLeft = Offset(cabLeft + cabW * 0.24f, cabTop + h * 0.05f),
            size = Size(cabW * 0.58f, h * 0.14f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(Color(0xFFE2E8F0), Offset(cabLeft + cabW - 8f, bedBottom - 10f), Size(16f, 18f), CornerRadius(4f, 4f))

        // Tires
        val wheelR = h * 0.092f
        val wheelY = groundY - wheelR + 4f
        for (wx in listOf(bedLeft + truckW * 0.12f, bedLeft + truckW * 0.27f, cabLeft + cabW * 0.68f)) {
            drawStylizedWheel(Offset(wx, wheelY), wheelR, wheelOption.rimColor, if (isLoading) 0f else progress * 6f)
        }

        // Dust puff impact when cargo lands on the truck bed
        if (cycle in 0.62f..0.82f) {
            val puffP = (cycle - 0.62f) / 0.20f
            for (side in listOf(-1f, 1f)) {
                drawCircle(
                    color = Color(0xFFE7E5E4).copy(alpha = (1f - puffP) * 0.55f),
                    radius = 8f + puffP * 18f,
                    center = Offset((bedLeft + bedRight) * 0.5f + side * (22f + puffP * 28f), bedTop + 4f)
                )
            }
        }

        // 3. Animated Overhead Gantry Crane (Loading) OR Yellow Forklift (Unloading)
        if (isLoading) {
            val gantryY = h * 0.11f
            // Overhead yellow industrial steel I-beam spanning yard
            drawRect(Color(0xFFD97706), Offset(0f, gantryY), Size(w, 16f))
            drawRect(Color(0xFFFACC15), Offset(0f, gantryY), Size(w, 6f))
            // Diagonal steel hazard end ticks
            for (x in 0 until 14) {
                val tx = x * (w / 12f)
                drawLine(Color(0xFF1F2937), Offset(tx, gantryY), Offset(tx + 8f, gantryY + 16f), 4f)
            }
            // Traveling trolley moving between warehouse (right) and truck bed (left-center)
            val pickX = w * 0.72f
            val dropX = (bedLeft + bedRight) * 0.5f
            val trolleyX = when {
                cycle < 0.30f -> lerpFloat(pickX, dropX, cycle / 0.30f)
                cycle < 0.65f -> dropX
                else -> lerpFloat(dropX, pickX, (cycle - 0.65f) / 0.35f)
            }
            val cableLen = when {
                cycle < 0.30f -> h * 0.18f
                cycle < 0.62f -> lerpFloat(h * 0.18f, bedTop - gantryY - h * 0.11f, (cycle - 0.30f) / 0.32f)
                cycle < 0.75f -> lerpFloat(bedTop - gantryY - h * 0.11f, h * 0.18f, (cycle - 0.62f) / 0.13f)
                else -> h * 0.18f
            }
            drawRoundRect(Color(0xFF1E293B), Offset(trolleyX - 24f, gantryY - 6f), Size(48f, 26f), CornerRadius(5f, 5f))
            // Flashing amber crane warning beacon
            drawCircle(Color(0xFFFACC15).copy(alpha = 0.4f + beacon * 0.5f), 11f, Offset(trolleyX, gantryY - 12f))
            drawCircle(Color(0xFFF59E0B), 5f, Offset(trolleyX, gantryY - 12f))
            // Steel cable & hook block
            drawLine(Color(0xFF0F172A), Offset(trolleyX - 5f, gantryY + 20f), Offset(trolleyX - 5f, gantryY + cableLen), 2.5f)
            drawLine(Color(0xFF0F172A), Offset(trolleyX + 5f, gantryY + 20f), Offset(trolleyX + 5f, gantryY + cableLen), 2.5f)
            drawRoundRect(Color(0xFFFACC15), Offset(trolleyX - 12f, gantryY + cableLen - 4f), Size(24f, 12f), CornerRadius(3f, 3f))
            // Swinging suspended cargo load while traveling/lowering
            if (cycle < 0.66f) {
                val sway = sin(cycle * Math.PI * 6f).toFloat() * 3.5f
                drawCargoLoadBlock(
                    topLeft = Offset(trolleyX - 22f + sway, gantryY + cableLen + 8f),
                    size = Size(44f, h * 0.105f),
                    category = cargoCategory
                )
            }
        } else {
            // Animated yellow Iranian warehouse forklift shuttling pallets off the truck!
            val nearX = bedRight + w * 0.10f
            val farX = w * 0.88f
            val travel = if (cycle < 0.5f) cycle / 0.5f else (1f - (cycle - 0.5f) / 0.5f)
            val fx = lerpFloat(nearX, farX, travel)
            val forkLiftY = groundY - h * 0.06f - (if (cycle in 0.1f..0.4f) h * 0.12f * (1f - abs(cycle - 0.25f) / 0.15f) else 0f)

            // Forklift shadow
            drawOval(Color(0x77000000), Offset(fx - 30f, groundY - 6f), Size(68f, 14f))
            // Vertical lift mast & steel forks pointing left toward truck
            drawRect(Color(0xFF1E293B), Offset(fx - 26f, groundY - h * 0.30f), Size(7f, h * 0.28f))
            drawLine(Color(0xFF334155), Offset(fx - 26f, forkLiftY), Offset(fx - 64f, forkLiftY), 5f, cap = StrokeCap.Round)
            // Carried pallet/cargo moving away
            if (cycle < 0.55f) {
                drawCargoLoadBlock(Offset(fx - 64f, forkLiftY - h * 0.095f), Size(40f, h * 0.095f), cargoCategory)
            }
            // Yellow body + counterweight + safety cage
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFB45309))),
                topLeft = Offset(fx - 20f, groundY - h * 0.15f),
                size = Size(54f, h * 0.12f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(Color(0xFF1F2937), Offset(fx - 14f, groundY - h * 0.29f), Size(38f, h * 0.15f), CornerRadius(6f, 6f), style = Stroke(4.5f))
            // Flashing amber roof strobe
            drawCircle(Color(0xFFFACC15).copy(alpha = 0.4f + beacon * 0.5f), 10f, Offset(fx + 6f, groundY - h * 0.31f))
            drawCircle(Color(0xFFF59E0B), 4.5f, Offset(fx + 6f, groundY - h * 0.31f))
            // Forklift rubber tires
            drawCircle(Color(0xFF0F172A), 14f, Offset(fx - 10f, groundY - 12f))
            drawCircle(Color(0xFFFACC15), 6f, Offset(fx - 10f, groundY - 12f))
            drawCircle(Color(0xFF0F172A), 11f, Offset(fx + 24f, groundY - 10f))
            drawCircle(Color(0xFFFACC15), 5f, Offset(fx + 24f, groundY - 10f))
        }
    }
}

private fun DrawScope.drawCargoLoadBlock(topLeft: Offset, size: Size, category: CargoCategory) {
    val base = category.badgeColor
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(lerp(base, Color.White, 0.28f), base, lerp(base, Color.Black, 0.28f))),
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawRoundRect(
        color = Color(0x550F172A),
        topLeft = topLeft,
        size = size,
        cornerRadius = CornerRadius(5f, 5f),
        style = Stroke(width = 1.6f)
    )
    when (category) {
        CargoCategory.BRICK -> {
            drawLine(Color(0xFF451A03), Offset(topLeft.x, topLeft.y + size.height * 0.5f), Offset(topLeft.x + size.width, topLeft.y + size.height * 0.5f), 1.8f)
        }
        CargoCategory.CEMENT -> {
            drawRect(Color(0xFFF8FAFC), Offset(topLeft.x + 4f, topLeft.y + size.height * 0.38f), Size(size.width - 8f, 5f))
        }
        CargoCategory.STEEL -> {
            drawLine(Color(0xFFE2E8F0), Offset(topLeft.x + 3f, topLeft.y + size.height * 0.3f), Offset(topLeft.x + size.width - 3f, topLeft.y + size.height * 0.3f), 3f)
            drawLine(Color(0xFFE2E8F0), Offset(topLeft.x + 3f, topLeft.y + size.height * 0.7f), Offset(topLeft.x + size.width - 3f, topLeft.y + size.height * 0.7f), 3f)
        }
        else -> {
            drawLine(Color(0x66FFFFFF), Offset(topLeft.x + 4f, topLeft.y + 4f), Offset(topLeft.x + size.width - 4f, topLeft.y + 4f), 2f)
        }
    }
    // Wooden pallet underneath every lifted unit
    drawRect(Color(0xFF78350F), Offset(topLeft.x - 1f, topLeft.y + size.height - 3f), Size(size.width + 2f, 4f))
}

private fun DrawScope.drawContainerStack(x: Float, groundY: Float, cw: Float, ch: Float, color: Color) {
    val topCol = lerp(color, Color.White, 0.2f)
    val botCol = lerp(color, Color.Black, 0.35f)
    for (row in 0..1) {
        val cy = groundY - (row + 1) * ch
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(topCol, color, botCol)),
            topLeft = Offset(x, cy),
            size = Size(cw, ch - 2f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        for (i in 1..4) {
            val rx = x + cw * (i / 5f)
            drawLine(Color(0x33000000), Offset(rx, cy + 3f), Offset(rx, cy + ch - 4f), 2f)
        }
    }
}

private fun lerpFloat(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)
