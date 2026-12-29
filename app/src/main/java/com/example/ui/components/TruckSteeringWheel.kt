package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Interactive heavy-duty Iranian/European truck steering wheel (Volvo FH / Scania inspired).
 * Supports smooth drag steering with self-centering power steering feel and center horn pad tap.
 */
@Composable
fun RealisticTruckSteeringWheel(
    steerAngle: Float,
    onSteerChange: (Float) -> Unit,
    onHornTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val distFromCenter = hypot(down.position.x - cx, down.position.y - cy)
                    val hornRadius = size.width.coerceAtMost(size.height) * 0.165f
                    var moved = false
                    var hornTriggered = false

                    if (distFromCenter <= hornRadius) {
                        onHornTap()
                        hornTriggered = true
                    } else {
                        val rel = ((down.position.x - cx) / (size.width * 0.44f)).coerceIn(-1f, 1f)
                        onSteerChange(sign(rel) * abs(rel).pow(1.12f))
                    }

                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            break
                        }
                        val dx = change.position.x - down.position.x
                        val dy = change.position.y - down.position.y
                        if (!moved && hypot(dx, dy) > 8f) moved = true
                        if (!hornTriggered || moved) {
                            change.consume()
                            val rel = ((change.position.x - cx) / (size.width * 0.44f)).coerceIn(-1f, 1f)
                            onSteerChange(sign(rel) * abs(rel).pow(1.12f))
                        }
                    }
                    onSteerChange(0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.5f)
            val radius = size.minDimension * 0.42f
            drawRealisticTruckWheel(
                center = center,
                radius = radius,
                steerAngle = steerAngle,
                ambientBacking = true
            )
        }
    }
}

/**
 * Shared hyper-detailed Canvas renderer for the 4-spoke heavy-duty truck steering wheel
 * used in both the touch HUD and the interior cabin dashboard view.
 */
fun DrawScope.drawRealisticTruckWheel(
    center: Offset,
    radius: Float,
    steerAngle: Float,
    ambientBacking: Boolean = false
) {
    val rimThick = radius * 0.23f

    if (ambientBacking) {
        // Subtle recessed steering column shadow halo behind wheel (keeps road visible around spokes)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66050B14), Color(0x44050B14), Color.Transparent),
                center = center,
                radius = radius * 1.24f
            ),
            radius = radius * 1.24f,
            center = center
        )
    }

    // Soft offset drop shadow under entire wheel rim
    drawCircle(
        color = Color(0x66000000),
        radius = radius,
        center = Offset(center.x, center.y + rimThick * 0.28f),
        style = Stroke(width = rimThick * 1.05f)
    )

    rotate(degrees = steerAngle * 145f, pivot = center) {
        // --- 4 SCULPTED BRUSHED-ALUMINUM HEAVY TRUCK SPOKES (drawn beneath center pad) ---
        val spokeAngles = listOf(168f, 12f, 126f, 54f)
        for (deg in spokeAngles) {
            val rad = Math.toRadians(deg.toDouble())
            val ux = cos(rad).toFloat()
            val uy = sin(rad).toFloat()
            val px = -uy
            val py = ux

            val isUpper = deg == 168f || deg == 12f
            val baseHalfW = if (isUpper) radius * 0.14f else radius * 0.115f
            val tipHalfW = if (isUpper) radius * 0.105f else radius * 0.088f
            val innerR = radius * 0.22f
            val outerR = radius * 0.96f

            val spokePath = Path().apply {
                moveTo(center.x + ux * innerR + px * baseHalfW, center.y + uy * innerR + py * baseHalfW)
                lineTo(center.x + ux * outerR + px * tipHalfW, center.y + uy * outerR + py * tipHalfW)
                lineTo(center.x + ux * outerR - px * tipHalfW, center.y + uy * outerR - py * tipHalfW)
                lineTo(center.x + ux * innerR - px * baseHalfW, center.y + uy * innerR - py * baseHalfW)
                close()
            }
            drawPath(
                spokePath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF475569), Color(0xFF94A3B8), Color(0xFF1E293B)),
                    start = Offset(center.x + px * baseHalfW, center.y + py * baseHalfW),
                    end = Offset(center.x - px * baseHalfW, center.y - py * baseHalfW)
                )
            )
            // Recessed metallic trim inset line along spoke spine
            val insetStart = innerR + (outerR - innerR) * 0.18f
            val insetEnd = innerR + (outerR - innerR) * 0.84f
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(center.x + ux * insetStart, center.y + uy * insetStart),
                end = Offset(center.x + ux * insetEnd, center.y + uy * insetEnd),
                strokeWidth = tipHalfW * 0.45f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xAAFFFFFF),
                start = Offset(center.x + ux * insetStart + px * tipHalfW * 0.48f, center.y + uy * insetStart + py * tipHalfW * 0.48f),
                end = Offset(center.x + ux * insetEnd + px * tipHalfW * 0.42f, center.y + uy * insetEnd + py * tipHalfW * 0.42f),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )

            // Multifunction cruise/audio thumb controls on left & right horizontal spokes
            if (isUpper) {
                val btnDist = radius * 0.62f
                val bx = center.x + ux * btnDist
                val by = center.y + uy * btnDist
                drawCircle(Color(0xFF0F172A), radius = radius * 0.085f, center = Offset(bx, by))
                drawCircle(Color(0xFF334155), radius = radius * 0.068f, center = Offset(bx, by))
                drawCircle(
                    color = if (deg == 168f) Color(0xFF38BDF8) else Color(0xFFF59E0B),
                    radius = radius * 0.024f,
                    center = Offset(bx, by)
                )
            }
        }

        // --- OUTER WHEEL RIM: DEEP MOLDED LEATHER + CYLINDRICAL SHADING ---
        drawCircle(
            color = Color(0xFF090D14),
            radius = radius,
            center = center,
            style = Stroke(width = rimThick * 1.08f)
        )
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFF27303F),
                    Color(0xFF111827),
                    Color(0xFF334155),
                    Color(0xFF0B111C),
                    Color(0xFF1F2937),
                    Color(0xFF27303F)
                ),
                center = center
            ),
            radius = radius,
            center = center,
            style = Stroke(width = rimThick * 0.90f)
        )

        // Polished burled walnut wood inlays (top arc & bottom arc)
        val rimTopLeft = Offset(center.x - radius, center.y - radius)
        val rimArcSize = Size(radius * 2f, radius * 2f)
        val woodBrush = Brush.sweepGradient(
            colors = listOf(Color(0xFF78350F), Color(0xFFD97706), Color(0xFF92400E), Color(0xFFB45309), Color(0xFF78350F)),
            center = center
        )
        drawArc(
            brush = woodBrush,
            startAngle = -138f,
            sweepAngle = 96f,
            useCenter = false,
            topLeft = rimTopLeft,
            size = rimArcSize,
            style = Stroke(width = rimThick * 0.62f, cap = StrokeCap.Round)
        )
        drawArc(
            brush = woodBrush,
            startAngle = 42f,
            sweepAngle = 96f,
            useCenter = false,
            topLeft = rimTopLeft,
            size = rimArcSize,
            style = Stroke(width = rimThick * 0.62f, cap = StrokeCap.Round)
        )

        // Subtle inner rim highlight bevel (glossy 3D curvature)
        drawCircle(
            color = Color(0x38FFFFFF),
            radius = radius + rimThick * 0.20f,
            center = center,
            style = Stroke(width = (rimThick * 0.14f).coerceAtLeast(1.8f))
        )
        drawCircle(
            color = Color(0x28FFFFFF),
            radius = radius - rimThick * 0.22f,
            center = center,
            style = Stroke(width = (rimThick * 0.12f).coerceAtLeast(1.5f))
        )

        // Ergonomic perforated leather grip stitching at 9-and-3 o'clock
        for (startDeg in listOf(148f, -32f)) {
            for (k in 0..8) {
                val a = Math.toRadians((startDeg + k * 7.5f).toDouble())
                val ix = center.x + cos(a).toFloat() * (radius - rimThick * 0.26f)
                val iy = center.y + sin(a).toFloat() * (radius - rimThick * 0.26f)
                drawCircle(Color(0xFF94A3B8).copy(alpha = 0.45f), radius = (rimThick * 0.06f).coerceAtLeast(1.3f), center = Offset(ix, iy))
                // Fine gold cross-stitch on leather inside edge
                val sx = center.x + cos(a).toFloat() * (radius - rimThick * 0.38f)
                val sy = center.y + sin(a).toFloat() * (radius - rimThick * 0.38f)
                drawCircle(Color(0xFFF59E0B).copy(alpha = 0.6f), radius = (rimThick * 0.048f).coerceAtLeast(1.1f), center = Offset(sx, sy))
            }
        }

        // Red motorsport top-dead-center leather stripe (lets driver read angle instantly!)
        drawArc(
            color = Color(0xFFDC2626),
            startAngle = -96f,
            sweepAngle = 12f,
            useCenter = false,
            topLeft = rimTopLeft,
            size = rimArcSize,
            style = Stroke(width = rimThick * 0.94f, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0x66FFFFFF),
            startAngle = -95f,
            sweepAngle = 10f,
            useCenter = false,
            topLeft = rimTopLeft,
            size = rimArcSize,
            style = Stroke(width = rimThick * 0.22f, cap = StrokeCap.Butt)
        )

        // Chrome trim collars separating wood from leather grips
        for (collarDeg in listOf(-141f, -39f, 39f, 141f)) {
            val rad = Math.toRadians(collarDeg.toDouble())
            val x0 = center.x + cos(rad).toFloat() * (radius - rimThick * 0.44f)
            val y0 = center.y + sin(rad).toFloat() * (radius - rimThick * 0.44f)
            val x1 = center.x + cos(rad).toFloat() * (radius + rimThick * 0.44f)
            val y1 = center.y + sin(rad).toFloat() * (radius + rimThick * 0.44f)
            drawLine(Color(0xFFE2E8F0), Offset(x0, y0), Offset(x1, y1), strokeWidth = (rimThick * 0.16f).coerceAtLeast(2.5f))
        }

        // --- SCULPTED AIRBAG HORN CENTER PAD ---
        val hubR = radius * 0.37f
        val padPath = Path().apply {
            moveTo(center.x - hubR * 0.94f, center.y - hubR * 0.56f)
            quadraticTo(center.x, center.y - hubR * 0.86f, center.x + hubR * 0.94f, center.y - hubR * 0.56f)
            quadraticTo(center.x + hubR * 1.12f, center.y + hubR * 0.10f, center.x + hubR * 0.62f, center.y + hubR * 0.78f)
            quadraticTo(center.x, center.y + hubR * 0.96f, center.x - hubR * 0.62f, center.y + hubR * 0.78f)
            quadraticTo(center.x - hubR * 1.12f, center.y + hubR * 0.10f, center.x - hubR * 0.94f, center.y - hubR * 0.56f)
            close()
        }
        drawPath(
            padPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF374151), Color(0xFF151C26), Color(0xFF070A10)),
                startY = center.y - hubR,
                endY = center.y + hubR
            )
        )
        drawPath(
            padPath,
            color = Color(0xFF64748B).copy(alpha = 0.7f),
            style = Stroke(width = (radius * 0.025f).coerceAtLeast(1.8f))
        )

        // Recessed chrome horn bezel bolts
        for (i in 0..3) {
            val a = Math.toRadians(45.0 + i * 90.0)
            val hx = center.x + cos(a).toFloat() * hubR * 0.62f
            val hy = center.y + sin(a).toFloat() * hubR * 0.52f
            drawCircle(Color(0xFF94A3B8), radius = (radius * 0.024f).coerceAtLeast(1.6f), center = Offset(hx, hy))
        }

        // Embossed gold truck horn emblem ring + stylized winged chevron crest
        val emR = hubR * 0.44f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF1E293B), Color(0xFF05080E)),
                center = center,
                radius = emR
            ),
            radius = emR,
            center = center
        )
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFF92400E), Color(0xFFFDE68A)),
                center = center
            ),
            radius = emR,
            center = center,
            style = Stroke(width = (radius * 0.032f).coerceAtLeast(2.2f))
        )
        // Winged chrome-gold emblem chevron inside hub
        val wing = Path().apply {
            moveTo(center.x - emR * 0.56f, center.y - emR * 0.16f)
            lineTo(center.x, center.y + emR * 0.34f)
            lineTo(center.x + emR * 0.56f, center.y - emR * 0.16f)
            lineTo(center.x + emR * 0.34f, center.y - emR * 0.16f)
            lineTo(center.x, center.y + emR * 0.12f)
            lineTo(center.x - emR * 0.34f, center.y - emR * 0.16f)
            close()
        }
        drawPath(wing, Color(0xFFFACC15))
        // Tiny horn wave bar on bottom of pad
        drawRoundRect(
            color = Color(0xFF64748B).copy(alpha = 0.65f),
            topLeft = Offset(center.x - emR * 0.45f, center.y + hubR * 0.54f),
            size = Size(emR * 0.90f, (radius * 0.03f).coerceAtLeast(2f)),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }

    // Fixed overhead glossy specular sheen (stays upright relative to sun/cab roof as wheel spins!)
    drawArc(
        brush = Brush.verticalGradient(
            listOf(Color(0x45FFFFFF), Color.Transparent),
            startY = center.y - radius - rimThick * 0.4f,
            endY = center.y
        ),
        startAngle = -145f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = rimThick * 0.28f, cap = StrokeCap.Round)
    )
}
