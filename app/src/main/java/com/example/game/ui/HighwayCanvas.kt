package com.example.game.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.local.GraphicsQuality
import com.example.game.engine.DrivingSnapshot
import com.example.game.engine.HazardType
import com.example.game.engine.RoadHazard
import com.example.game.engine.RoadPhysicsEngine
import com.example.game.engine.RoadProp
import com.example.game.engine.RoadSpline
import com.example.game.engine.RoadsideType
import com.example.game.model.CameraMode
import com.example.game.model.CargoCategory
import com.example.game.model.GameCatalog
import com.example.game.model.RoadBiome
import com.example.game.model.WeatherType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun HighwayCanvas(
    engine: RoadPhysicsEngine,
    snapshot: DrivingSnapshot,
    cameraMode: CameraMode,
    truckColorIndex: Int,
    cargoCategory: CargoCategory?,
    graphicsQuality: GraphicsQuality,
    brakePressed: Boolean,
    modifier: Modifier = Modifier
) {
    val colorOption = GameCatalog.truckColors.getOrElse(truckColorIndex) { GameCatalog.truckColors.first() }
    val signPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.WHITE
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val biome = snapshot.biome
        val pal = biomePalette(biome)

        val baseHorizon = when (cameraMode) {
            CameraMode.THIRD_PERSON -> h * 0.41f
            CameraMode.CABIN -> h * 0.44f
            CameraMode.FREE -> h * 0.35f
        }
        // Subtle horizon pitch reacts strongly to uphill/downhill climbs!
        val horizonY = baseHorizon - snapshot.hillPhase * h * 0.085f + snapshot.bumpOffset * 0.6f
        val orbitShift = if (cameraMode == CameraMode.FREE) snapshot.cameraOrbitX * w * 0.14f else 0f
        val vanishX = w * 0.5f + orbitShift
        val nightAlpha = nightStrength(snapshot.dayTime)

        // 1. Biome-Specific Atmospheric Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = skyPaletteForBiome(snapshot.dayTime, snapshot.weather, biome),
                startY = 0f,
                endY = (horizonY + h * 0.16f).coerceAtLeast(10f)
            ),
            size = Size(w, (horizonY + h * 0.18f).coerceAtLeast(10f))
        )

        // Twinkling night stars
        if (nightAlpha > 0.15f) {
            for (i in 0 until 36) {
                val sx = ((i * 73 + 17) % 100) / 100f * w
                val sy = ((i * 41 + 9) % 82) / 100f * horizonY.coerceAtLeast(100f) * 0.88f
                val twinkle = 0.55f + 0.45f * sin(snapshot.elapsedSec * 2.5f + i)
                drawCircle(
                    color = Color.White.copy(alpha = nightAlpha * twinkle * (0.4f + (i % 3) * 0.2f)),
                    radius = if (i % 5 == 0) 3.4f else 1.8f,
                    center = Offset(sx, sy)
                )
            }
        }

        // Sun / Moon with atmospheric bloom
        val celestialAngle = snapshot.dayTime * 2f * PI.toFloat() - PI.toFloat() / 2f
        val celestialX = w * 0.5f + cos(celestialAngle) * w * 0.40f
        val celestialY = horizonY * 0.82f - sin(celestialAngle).coerceAtLeast(-0.22f) * horizonY * 0.72f
        if (nightAlpha < 0.62f) {
            if (graphicsQuality != GraphicsQuality.LOW) {
                for (r in 0..4) {
                    val rayAngle = -0.35f + r * 0.18f
                    val rayPath = Path().apply {
                        moveTo(celestialX, celestialY)
                        lineTo(celestialX + cos(rayAngle + 1.2f) * w * 0.9f, horizonY + h * 0.2f)
                        lineTo(celestialX + cos(rayAngle + 1.05f) * w * 0.9f, horizonY + h * 0.2f)
                        close()
                    }
                    drawPath(
                        rayPath,
                        brush = Brush.verticalGradient(
                            listOf(Color(0x22FEF08A), Color.Transparent),
                            startY = celestialY,
                            endY = horizonY + h * 0.18f
                        )
                    )
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xCCFEF9C3), Color(0x55FDE68A), Color.Transparent),
                    center = Offset(celestialX, celestialY),
                    radius = w * 0.26f
                ),
                radius = w * 0.26f,
                center = Offset(celestialX, celestialY)
            )
            drawCircle(Color(0xFFFFFBEB), radius = w * 0.052f, center = Offset(celestialX, celestialY))
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x55E2E8F0), Color.Transparent),
                    center = Offset(celestialX, celestialY),
                    radius = w * 0.14f
                ),
                radius = w * 0.14f,
                center = Offset(celestialX, celestialY)
            )
            drawCircle(Color(0xFFF1F5F9), radius = w * 0.042f, center = Offset(celestialX, celestialY))
        }

        // Layered Volumetric Clouds
        val cloudTop = lerp(Color(0xF5FFFFFF), Color(0x6664748B), nightAlpha)
        val cloudBottom = lerp(Color(0xCCE2D6C8), Color(0x55334155), nightAlpha)
        for (cloud in engine.clouds) {
            val cx = cloud.x * w
            val cy = cloud.y * horizonY.coerceAtLeast(160f) * 1.15f
            val r = 26f * cloud.scale
            drawOval(cloudBottom, Offset(cx - r * 1.55f, cy + r * 0.22f), Size(r * 3.1f, r * 1.0f))
            drawOval(cloudTop, Offset(cx - r * 1.45f, cy), Size(r * 2.9f, r * 0.95f))
            drawCircle(cloudTop, r * 0.88f, Offset(cx - r * 0.35f, cy + r * 0.06f))
            drawCircle(cloudTop, r * 0.72f, Offset(cx + r * 0.55f, cy + r * 0.16f))
        }

        // Flapping bird silhouettes
        val birdColor = lerp(Color(0xFF1E293B), Color(0xFF94A3B8), nightAlpha)
        for (bird in engine.birds) {
            val bx = bird.x * w
            val by = bird.y * horizonY.coerceAtLeast(160f) * 1.25f
            val flap = sin(bird.flapPhase) * 6.5f
            drawPath(
                Path().apply {
                    moveTo(bx - 12f, by + flap)
                    quadraticTo(bx - 5f, by - 5f, bx, by)
                    quadraticTo(bx + 5f, by - 5f, bx + 12f, by + flap)
                },
                birdColor,
                style = Stroke(width = 2.6f, cap = StrokeCap.Round)
            )
        }

        // 2. Towering Two-Layer Parallax Mountains (reacting to curve!)
        val mtnShift = -snapshot.curveAtPlayer * w * 0.16f - snapshot.roadX * 26f
        val peakHeightMul = when (biome) {
            RoadBiome.ZAGROS_MOUNTAIN, RoadBiome.SNOW_PASS -> 1.38f
            RoadBiome.CANYON_PASS -> 1.25f
            RoadBiome.NORTH_FOREST -> 1.15f
            else -> 1.0f
        }
        val farLeftLit = lerp(pal.farMountainLit, Color(0xFF283548), nightAlpha)
        val farRightShade = lerp(pal.farMountainShade, Color(0xFF162030), nightAlpha)
        val peakX = w * 0.50f + mtnShift
        val farBaseY = horizonY + h * 0.12f

        val farMtn = Path().apply {
            moveTo(-w * 0.25f, farBaseY)
            lineTo(w * 0.04f + mtnShift, horizonY - h * 0.15f * peakHeightMul)
            lineTo(w * 0.22f + mtnShift, horizonY - h * 0.05f * peakHeightMul)
            lineTo(peakX, horizonY - h * 0.22f * peakHeightMul)
            lineTo(w * 0.72f + mtnShift, horizonY - h * 0.07f * peakHeightMul)
            lineTo(w * 0.90f + mtnShift, horizonY - h * 0.18f * peakHeightMul)
            lineTo(w * 1.25f, horizonY - h * 0.04f)
            lineTo(w * 1.25f, farBaseY)
            close()
        }
        drawPath(farMtn, farRightShade)

        // Sunlit left facets on tall peaks
        drawPath(
            Path().apply {
                moveTo(peakX, horizonY - h * 0.22f * peakHeightMul)
                lineTo(w * 0.22f + mtnShift, horizonY - h * 0.05f * peakHeightMul)
                lineTo(peakX - w * 0.04f, farBaseY)
                close()
            },
            farLeftLit
        )
        drawPath(
            Path().apply {
                moveTo(w * 0.90f + mtnShift, horizonY - h * 0.18f * peakHeightMul)
                lineTo(w * 0.72f + mtnShift, horizonY - h * 0.07f * peakHeightMul)
                lineTo(w * 0.87f + mtnShift, farBaseY)
                close()
            },
            farLeftLit
        )
        // Snow caps on tall mountains
        if (biome != RoadBiome.PERSIAN_GULF_COAST && biome != RoadBiome.CANYON_PASS) {
            drawPath(
                Path().apply {
                    moveTo(peakX, horizonY - h * 0.22f * peakHeightMul)
                    lineTo(peakX - w * 0.08f, horizonY - h * 0.125f * peakHeightMul)
                    lineTo(peakX - w * 0.025f, horizonY - h * 0.14f * peakHeightMul)
                    lineTo(peakX + w * 0.02f, horizonY - h * 0.12f * peakHeightMul)
                    lineTo(peakX + w * 0.085f, horizonY - h * 0.128f * peakHeightMul)
                    close()
                },
                lerp(pal.snowCap, Color(0xFF475569), nightAlpha)
            )
        }

        // Mid-layer rolling hills / green forested slopes / canyon mesas
        val midHill = Path().apply {
            moveTo(-w * 0.2f, farBaseY)
            quadraticTo(w * 0.18f + mtnShift * 0.65f, horizonY - h * 0.105f * peakHeightMul, w * 0.44f, horizonY - h * 0.03f)
            quadraticTo(w * 0.74f + mtnShift * 0.65f, horizonY - h * 0.112f * peakHeightMul, w * 1.2f, horizonY - h * 0.02f)
            lineTo(w * 1.2f, farBaseY)
            close()
        }
        drawPath(
            midHill,
            brush = Brush.verticalGradient(
                listOf(
                    lerp(pal.midRidgeTop, Color(0xFF1F2937), nightAlpha * 0.7f),
                    lerp(pal.midRidgeBottom, Color(0xFF0F172A), nightAlpha * 0.7f)
                ),
                startY = horizonY - h * 0.12f,
                endY = farBaseY
            )
        )

        // Base fallback floor fill below horizon
        drawRect(
            color = lerp(pal.groundB, Color(0xFF0E0B08), nightAlpha * 0.78f),
            topLeft = Offset(0f, horizonY.coerceAtLeast(0f)),
            size = Size(w, (h - horizonY + 20f).coerceAtLeast(0f))
        )

        // 3. True Curved & Undulating Uphill/Downhill 3D Highway Strips (Back-to-Front!)
        val roadStrips = if (graphicsQuality == GraphicsQuality.LOW) 28 else 46
        val bottomRoadHalf = when (cameraMode) {
            CameraMode.THIRD_PERSON -> w * 0.45f
            CameraMode.CABIN -> w * 0.58f
            CameraMode.FREE -> w * 0.35f
        }
        val playerOffsetPx = -snapshot.roadX * bottomRoadHalf * 0.68f

        for (i in 0 until roadStrips) {
            // t = 0 at far horizon (z = 1.0), t = 1 at bottom near player (z = 0.0)
            val t0 = i.toFloat() / roadStrips
            val t1 = (i + 1).toFloat() / roadStrips
            val z0 = 1f - t0
            val z1 = 1f - t1

            val (cx0, y0, hw0) = roadSlice(z0, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
            val (cx1, y1, hw1) = roadSlice(z1, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)

            // Skip strips folded behind a crest for true hill-occlusion feel
            if (y1 <= y0 - 1f && i < roadStrips - 2) continue

            val stripePhase = ((snapshot.scrollZ * 6.5f + z0 * 11f).toInt() % 2 == 0)

            // Alternating terrain bands (gives unmistakable hill & speed depth!)
            val groundBandColor = lerp(
                if (stripePhase) pal.groundA else pal.groundB,
                Color(0xFF14181F),
                nightAlpha * 0.72f
            )
            // Left terrain strip
            drawRect(
                color = groundBandColor,
                topLeft = Offset(0f, y0),
                size = Size(w, (y1 - y0 + 2.5f).coerceAtLeast(1f))
            )
            // Sparkling Turquoise Persian Gulf Sea on the right side for coastal map!
            if (pal.coastWater) {
                val seaStart0 = (cx0 + hw0 * 1.18f).coerceAtLeast(0f)
                val seaCol = lerp(
                    if (stripePhase) Color(0xFF0284C7) else Color(0xFF0369A1),
                    Color(0xFF082F49),
                    nightAlpha * 0.7f
                )
                drawRect(
                    color = seaCol,
                    topLeft = Offset(seaStart0, y0),
                    size = Size((w - seaStart0 + 10f).coerceAtLeast(0f), (y1 - y0 + 2.5f).coerceAtLeast(1f))
                )
                // Sunlit whitecap wave glint
                if (stripePhase && i % 2 == 0 && w - seaStart0 > 40f) {
                    val waveX = seaStart0 + ((i * 37 + (snapshot.elapsedSec * 40f).toInt()) % (w - seaStart0).toInt().coerceAtLeast(1))
                    drawLine(Color(0x88E0F2FE), Offset(waveX, y0 + 1f), Offset(waveX + 26f * t1, y0 + 1f), 2.5f * t1 + 1f)
                }
            }

            // Outer shoulder verge blending asphalt into terrain
            val vergeColor = lerp(pal.verge, Color(0xFF1F1A15), nightAlpha * 0.75f)
            drawPath(
                Path().apply {
                    moveTo(cx0 - hw0 * 1.24f, y0)
                    lineTo(cx0 + hw0 * 1.24f, y0)
                    lineTo(cx1 + hw1 * 1.24f, y1 + 2f)
                    lineTo(cx1 - hw1 * 1.24f, y1 + 2f)
                    close()
                },
                vergeColor
            )

            // Painted Iranian red-white curb rumble strips
            val shoulderColor = if (stripePhase) {
                lerp(Color(0xFFC84B31), Color(0xFF471A12), nightAlpha)
            } else {
                lerp(Color(0xFFF6EBD5), Color(0xFF475569), nightAlpha)
            }
            drawPath(
                Path().apply {
                    moveTo(cx0 - hw0 * 1.11f, y0)
                    lineTo(cx0 + hw0 * 1.11f, y0)
                    lineTo(cx1 + hw1 * 1.11f, y1 + 2f)
                    lineTo(cx1 - hw1 * 1.11f, y1 + 2f)
                    close()
                },
                shoulderColor
            )

            // Multi-tone asphalt surface (frosted slightly on Snow Pass!)
            val asphaltDayA = if (biome == RoadBiome.SNOW_PASS) Color(0xFF475569) else Color(0xFF39404A)
            val asphaltDayB = if (biome == RoadBiome.SNOW_PASS) Color(0xFF3B4758) else Color(0xFF303740)
            val asphaltColor = if (stripePhase) {
                lerp(asphaltDayA, Color(0xFF161B23), nightAlpha)
            } else {
                lerp(asphaltDayB, Color(0xFF12161D), nightAlpha)
            }
            drawPath(
                Path().apply {
                    moveTo(cx0 - hw0, y0)
                    lineTo(cx0 + hw0, y0)
                    lineTo(cx1 + hw1, y1 + 2f)
                    lineTo(cx1 - hw1, y1 + 2f)
                    close()
                },
                asphaltColor
            )

            // Crisp white outer edge lines
            val edgeColor = lerp(Color(0xFFE2E8F0), Color(0xFF64748B), nightAlpha)
            for (side in listOf(-0.94f, 0.94f)) {
                val ew0 = hw0 * 0.032f
                val ew1 = hw1 * 0.032f
                drawPath(
                    Path().apply {
                        moveTo(cx0 + hw0 * side - ew0, y0)
                        lineTo(cx0 + hw0 * side + ew0, y0)
                        lineTo(cx1 + hw1 * side + ew1, y1 + 1.5f)
                        lineTo(cx1 + hw1 * side - ew1, y1 + 1.5f)
                        close()
                    },
                    edgeColor
                )
            }

            // Golden dashed lane lines
            if (stripePhase && i > 2) {
                val dashW0 = hw0 * 0.04f
                val dashW1 = hw1 * 0.04f
                for (laneOffset in listOf(-0.33f, 0.33f)) {
                    drawPath(
                        Path().apply {
                            moveTo(cx0 + hw0 * laneOffset - dashW0, y0)
                            lineTo(cx0 + hw0 * laneOffset + dashW0, y0)
                            lineTo(cx1 + hw1 * laneOffset + dashW1, y1 + 1.5f)
                            lineTo(cx1 + hw1 * laneOffset - dashW1, y1 + 1.5f)
                            close()
                        },
                        lerp(Color(0xFFFACC15), Color(0xFF92400E), nightAlpha)
                    )
                }
            }

            // Reflective steel guardrail posts hugging curves & hills
            if (i % 5 == 0 && i > 4) {
                val postH = 22f * (0.2f + t1.pow(1.4f))
                for (side in listOf(-1.14f, 1.14f)) {
                    val px = cx1 + hw1 * side
                    drawRect(Color(0xFFE2E8F0), Offset(px - 2f, y1 - postH), Size(4f, postH))
                    drawCircle(if (side < 0) Color(0xFFEF4444) else Color(0xFFFACC15), 3f, Offset(px, y1 - postH + 4f))
                }
            }
        }

        // 4. Pooled Giant Roadside Landmarks (back-to-front, grounded on curved uphill/downhill spline!)
        val sortedProps = engine.propsPool.filter { it.active }.sortedByDescending { it.z }
        for (prop in sortedProps) {
            if (prop.type == RoadsideType.OVERHEAD_GANTRY) {
                val (lx, ly, s) = projectRoadSpline(prop.z, -1.25f, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
                val (rx, _, _) = projectRoadSpline(prop.z, 1.25f, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
                val gantryH = 215f * s
                val barTop = ly - gantryH
                val beamH = 15f * s
                drawRect(Color(0xFF94A3B8), Offset(lx - 6f * s, barTop), Size(12f * s, gantryH))
                drawRect(Color(0xFF94A3B8), Offset(rx - 6f * s, barTop), Size(12f * s, gantryH))
                drawRect(Color(0xFFCBD5E1), Offset(lx - 6f * s, barTop), Size((rx - lx) + 12f * s, beamH))
                val bw = ((rx - lx) * 0.62f).coerceAtLeast(54f * s)
                val bh = 48f * s
                val bx = (lx + rx) * 0.5f - bw * 0.5f
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF0E7C7B), Color(0xFF065F46))),
                    topLeft = Offset(bx, barTop - bh * 0.35f),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(6f * s, 6f * s)
                )
                drawRoundRect(Color.White, Offset(bx + 3f * s, barTop - bh * 0.35f + 3f * s), Size(bw - 6f * s, bh - 6f * s), CornerRadius(4f * s, 4f * s), style = Stroke(width = 2f * s))
                if (s > 0.26f) {
                    signPaint.textSize = (15f * s).coerceAtLeast(9f)
                    drawContext.canvas.nativeCanvas.drawText(prop.signText, (lx + rx) * 0.5f, barTop + bh * 0.28f, signPaint)
                }
            } else {
                val lateral = prop.side * (1.58f + prop.extraOffset + (prop.variant % 2) * 0.18f)
                val (px, py, ps) = projectRoadSpline(prop.z, lateral, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
                drawGiantRoadsideProp(prop, biome, px, py, ps, nightAlpha, signPaint, snapshot.elapsedSec, snapshot.policeSirenFlash)
            }
        }

        // 5. Rival Freight Truck racing on the curved & sloped highway
        if (snapshot.rivalVisibleZ in 0.12f..0.98f) {
            val (rx, ry, rs) = projectRoadSpline(snapshot.rivalVisibleZ, snapshot.rivalLaneX, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
            drawRearPlayerTruck(
                centerX = rx,
                groundY = ry,
                scale = rs * 0.72f,
                bodyColor = Color(0xFFB91C1C),
                accentColor = Color(0xFF7F1D1D),
                cargoCategory = CargoCategory.STEEL,
                headlightsOn = nightAlpha > 0.35f,
                brakeActive = false,
                tiltDeg = snapshot.curveAtPlayer * 3.5f,
                bumpY = 0f,
                wheelSpin = snapshot.scrollZ * 10f
            )
            val badgeY = ry - 135f * rs
            drawRoundRect(
                color = Color(0xDDDC2626),
                topLeft = Offset(rx - 30f * rs.coerceAtLeast(0.5f), badgeY - 12f),
                size = Size(60f * rs.coerceAtLeast(0.5f), 22f),
                cornerRadius = CornerRadius(11f, 11f)
            )
            signPaint.textSize = (13f * rs.coerceAtLeast(0.75f)).coerceAtMost(15f)
            drawContext.canvas.nativeCanvas.drawText("رقیب", rx, badgeY + 4f, signPaint)
        }

        // 6. Road Hazards, Sheep, Tractor, Police Patrol & Iranian Cars
        val sortedHazards = engine.hazardsPool.filter { it.active }.sortedByDescending { it.z }
        for (hazard in sortedHazards) {
            val (hx, hy, hs) = projectRoadSpline(hazard.z, hazard.laneX, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
            drawRoadHazard(hazard, hx, hy, hs, nightAlpha, snapshot.scrollZ, snapshot.policeSirenFlash)
        }

        // 7. Camera Mode: Third-Person Truck, Free Orbit, or Luxury Cockpit Cabin
        when (cameraMode) {
            CameraMode.THIRD_PERSON -> drawRearPlayerTruck(
                centerX = w * 0.5f,
                groundY = h * 0.86f,
                scale = (w / 445f).coerceIn(0.76f, 1.38f),
                bodyColor = colorOption.primary,
                accentColor = colorOption.accent,
                cargoCategory = cargoCategory,
                headlightsOn = snapshot.headlightsOn,
                brakeActive = brakePressed || snapshot.handbrakeOn,
                tiltDeg = snapshot.steerAngle * 5.6f - snapshot.curveAtPlayer * 2.8f,
                bumpY = snapshot.bumpOffset,
                wheelSpin = snapshot.scrollZ * 12f
            )
            CameraMode.FREE -> drawRearPlayerTruck(
                centerX = w * 0.5f + orbitShift * 0.35f,
                groundY = h * 0.72f,
                scale = (w / 540f).coerceIn(0.56f, 1.04f),
                bodyColor = colorOption.primary,
                accentColor = colorOption.accent,
                cargoCategory = cargoCategory,
                headlightsOn = snapshot.headlightsOn,
                brakeActive = brakePressed || snapshot.handbrakeOn,
                tiltDeg = snapshot.steerAngle * 4.5f + snapshot.cameraOrbitX * 6f,
                bumpY = snapshot.bumpOffset * 0.6f,
                wheelSpin = snapshot.scrollZ * 12f
            )
            CameraMode.CABIN -> drawLuxuryCabinInterior(
                speedKmh = snapshot.speedKmh,
                rpmRatio = snapshot.rpmRatio,
                steerAngle = snapshot.steerAngle,
                bumpOffset = snapshot.bumpOffset,
                headlightsOn = snapshot.headlightsOn,
                bodyColor = colorOption.primary,
                scrollZ = snapshot.scrollZ,
                nightAlpha = nightAlpha,
                turnSignal = snapshot.turnSignal,
                blinkOn = snapshot.blinkOn
            )
        }

        // 8. Speed Lines during high velocity (>75 km/h)
        if (abs(snapshot.speedKmh) > 74f && graphicsQuality != GraphicsQuality.LOW) {
            val intensity = ((abs(snapshot.speedKmh) - 74f) / 48f).coerceIn(0f, 1f)
            for (s in 0..7) {
                val side = if (s % 2 == 0) -1f else 1f
                val phase = ((snapshot.scrollZ * 12f + s * 0.37f) % 1f)
                val sx = w * 0.5f + side * w * (0.28f + phase * 0.24f)
                val sy = horizonY + phase * h * 0.62f
                drawLine(
                    color = Color.White.copy(alpha = intensity * 0.22f * (1f - phase)),
                    start = Offset(sx, sy),
                    end = Offset(sx + side * 26f, sy + 42f),
                    strokeWidth = 2.4f
                )
            }
        }

        // 9. Atmospheric Snowfall (Snow Pass) or Dust Motes
        if (snapshot.weather == WeatherType.SNOWY) {
            for (p in engine.dustParticles) {
                drawCircle(Color.White.copy(alpha = 0.85f), radius = p.size * 1.15f, center = Offset(p.x * w, p.y * h))
            }
        } else if (graphicsQuality.drawDust) {
            val dustTint = if (snapshot.weather == WeatherType.DUSTY) Color(0x66E2B370) else Color(0x33FEF08A)
            for (p in engine.dustParticles) {
                drawCircle(dustTint, radius = p.size * (if (snapshot.weather == WeatherType.DUSTY) 1.6f else 1.1f), center = Offset(p.x * w, p.y * h))
            }
            if (snapshot.weather == WeatherType.DUSTY) {
                drawRect(Color(0x28D97706))
            }
        }

        // 10. Impact Vignette Flash
        if (snapshot.hitFlash > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xFFFF1E1E).copy(alpha = snapshot.hitFlash * 0.48f)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.78f
                )
            )
        }
    }
}

/**
 * Exact 3D curved & uphill/downhill slice projection shared by road strips and all world objects.
 * Returns Triple(centerX, screenY, halfWidth).
 */
private fun roadSlice(
    z: Float,
    horizonY: Float,
    bottomY: Float,
    vanishX: Float,
    playerOffsetPx: Float,
    bottomRoadHalf: Float,
    snapshot: DrivingSnapshot,
    screenWidth: Float
): Triple<Float, Float, Float> {
    val depth = (1f - z).coerceIn(0f, 1.05f)
    val persp = depth.pow(1.85f)
    val bendX = RoadSpline.roadBendOffsetX(snapshot.scrollZ, z, snapshot.biome.curveIntensity) * screenWidth * 0.52f
    val hillY = RoadSpline.hillElevationOffset(snapshot.scrollZ, z, snapshot.biome.hillIntensity) * (bottomY - horizonY) * 0.28f
    val y = horizonY + persp * (bottomY - horizonY) - hillY * (1f - persp * 0.85f)
    val cx = vanishX + playerOffsetPx * persp + bendX
    val halfW = bottomRoadHalf * (0.04f + persp * 0.96f)
    return Triple(cx, y, halfW)
}

private fun projectRoadSpline(
    z: Float,
    lateralRatio: Float,
    horizonY: Float,
    bottomY: Float,
    vanishX: Float,
    playerOffsetPx: Float,
    bottomRoadHalf: Float,
    snapshot: DrivingSnapshot,
    screenWidth: Float
): Triple<Float, Float, Float> {
    val (cx, y, halfW) = roadSlice(z, horizonY, bottomY, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, screenWidth)
    val depth = (1f - z).coerceIn(0f, 1.05f)
    val persp = depth.pow(1.85f)
    return Triple(cx + lateralRatio * halfW, y, 0.14f + persp * 0.92f)
}

private fun nightStrength(dayTime: Float): Float = when {
    dayTime in 0.28f..0.72f -> 0f
    dayTime in 0.72f..0.85f -> (dayTime - 0.72f) / 0.13f
    dayTime in 0.15f..0.28f -> 1f - (dayTime - 0.15f) / 0.13f
    else -> 1f
}

private fun DrawScope.drawRoadHazard(
    hazard: RoadHazard,
    x: Float,
    y: Float,
    s: Float,
    nightAlpha: Float,
    scrollZ: Float,
    sirenFlash: Boolean
) {
    when (hazard.type) {
        HazardType.POLICE_PATROL -> {
            val cw = 82f * s
            val ch = 48f * s
            drawOval(Color(0x77000000), Offset(x - cw * 0.56f, y - 8f * s), Size(cw * 1.12f, 16f * s))
            drawRoundRect(Color(0xFFF8FAFC), Offset(x - cw * 0.5f, y - ch), Size(cw, ch * 0.72f), CornerRadius(10f * s, 10f * s))
            drawRect(Color(0xFF15803D), Offset(x - cw * 0.5f, y - ch * 0.58f), Size(cw, ch * 0.22f))
            drawRoundRect(Color(0xFFF8FAFC), Offset(x - cw * 0.36f, y - ch * 1.48f), Size(cw * 0.72f, ch * 0.58f), CornerRadius(10f * s, 10f * s))
            drawRoundRect(Color(0xFF0F172A), Offset(x - cw * 0.28f, y - ch * 1.38f), Size(cw * 0.56f, ch * 0.36f), CornerRadius(5f * s, 5f * s))
            val leftCol = if (sirenFlash) Color(0xFFEF4444) else Color(0xFF2563EB)
            val rightCol = if (sirenFlash) Color(0xFF2563EB) else Color(0xFFEF4444)
            drawRoundRect(leftCol, Offset(x - 20f * s, y - ch * 1.62f), Size(18f * s, 8f * s), CornerRadius(3f, 3f))
            drawRoundRect(rightCol, Offset(x + 2f * s, y - ch * 1.62f), Size(18f * s, 8f * s), CornerRadius(3f, 3f))
            drawCircle(leftCol.copy(alpha = 0.42f), radius = 24f * s, center = Offset(x - 11f * s, y - ch * 1.58f))
            drawCircle(rightCol.copy(alpha = 0.42f), radius = 24f * s, center = Offset(x + 11f * s, y - ch * 1.58f))
        }
        HazardType.POTHOLE -> {
            drawOval(Color(0xFF0B0F17), Offset(x - 40f * s, y - 12f * s), Size(80f * s, 24f * s))
            drawOval(Color(0xFF64748B), Offset(x - 40f * s, y - 12f * s), Size(80f * s, 24f * s), style = Stroke(width = 3f * s))
            drawOval(Color(0xFF020617), Offset(x - 24f * s, y - 7f * s), Size(48f * s, 14f * s))
        }
        HazardType.CRACK -> {
            drawPath(
                Path().apply {
                    moveTo(x - 48f * s, y)
                    lineTo(x - 18f * s, y - 7f * s)
                    lineTo(x + 8f * s, y + 5f * s)
                    lineTo(x + 44f * s, y - 4f * s)
                },
                Color(0xFF090D14),
                style = Stroke(width = 4.5f * s, cap = StrokeCap.Round)
            )
        }
        HazardType.SHEEP_CROSSING -> {
            for (k in -1..1) {
                val sx = x + k * 30f * s
                val hop = sin(scrollZ * 26f + k * 1.4f) * 3.5f * s
                drawOval(Color(0x55000000), Offset(sx - 18f * s, y - 5f * s), Size(36f * s, 10f * s))
                drawLine(Color(0xFF27272A), Offset(sx - 9f * s, y), Offset(sx - 9f * s, y - 14f * s + hop), 3.5f * s)
                drawLine(Color(0xFF27272A), Offset(sx + 9f * s, y), Offset(sx + 9f * s, y - 14f * s + hop), 3.5f * s)
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFD6D3D1))),
                    topLeft = Offset(sx - 20f * s, y - 36f * s + hop),
                    size = Size(40f * s, 26f * s)
                )
                val headX = sx + (if (hazard.moveDir >= 0) 17f else -17f) * s
                drawCircle(Color(0xFF27272A), 9.5f * s, Offset(headX, y - 28f * s + hop))
            }
        }
        HazardType.AI_TRACTOR -> {
            val tw = 74f * s
            val th = 76f * s
            drawOval(Color(0x66000000), Offset(x - tw * 0.56f, y - 8f * s), Size(tw * 1.12f, 18f * s))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF14532D))),
                topLeft = Offset(x - tw * 0.44f, y - th * 0.85f),
                size = Size(tw * 0.88f, th * 0.65f),
                cornerRadius = CornerRadius(8f * s, 8f * s)
            )
            drawRect(Color(0xFF1F2937), Offset(x - tw * 0.30f, y - th * 1.18f), Size(tw * 0.60f, th * 0.35f), style = Stroke(width = 4f * s))
            for (side in listOf(-1f, 1f)) {
                drawCircle(Color(0xFF0F172A), 20f * s, Offset(x + side * tw * 0.44f, y - 20f * s))
                drawCircle(Color(0xFFFACC15), 8f * s, Offset(x + side * tw * 0.44f, y - 20f * s))
            }
        }
        HazardType.AI_TRUCK -> drawRearPlayerTruck(
            centerX = x,
            groundY = y,
            scale = s * 0.64f,
            bodyColor = Color(0xFF0284C7),
            accentColor = Color(0xFF0369A1),
            cargoCategory = CargoCategory.CEMENT,
            headlightsOn = nightAlpha > 0.35f,
            brakeActive = false,
            tiltDeg = 0f,
            bumpY = 0f,
            wheelSpin = scrollZ * 9f
        )
        HazardType.AI_PAYKAN, HazardType.AI_PRIDE -> {
            val palette = listOf(Color(0xFFE5E7EB), Color(0xFFDC2626), Color(0xFF2563EB), Color(0xFFF59E0B))
            val c = palette[hazard.colorVariant % palette.size]
            val cLit = lerp(c, Color.White, 0.3f)
            val cDark = lerp(c, Color.Black, 0.35f)
            val cw = 78f * s
            val ch = 46f * s
            drawOval(Color(0x77000000), Offset(x - cw * 0.56f, y - 8f * s), Size(cw * 1.12f, 16f * s))
            drawRoundRect(Color(0xFF0B0F17), Offset(x - cw * 0.46f, y - 18f * s), Size(14f * s, 20f * s), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF0B0F17), Offset(x + cw * 0.46f - 14f * s, y - 18f * s), Size(14f * s, 20f * s), CornerRadius(3f, 3f))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(lerp(cLit, Color(0xFF1E293B), nightAlpha * 0.45f), lerp(cDark, Color(0xFF0F172A), nightAlpha * 0.45f))),
                topLeft = Offset(x - cw * 0.5f, y - ch),
                size = Size(cw, ch * 0.72f),
                cornerRadius = CornerRadius(10f * s, 10f * s)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(cLit, c)),
                topLeft = Offset(x - cw * 0.37f, y - ch * 1.50f),
                size = Size(cw * 0.74f, ch * 0.60f),
                cornerRadius = CornerRadius(10f * s, 10f * s)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0F172A))),
                topLeft = Offset(x - cw * 0.29f, y - ch * 1.38f),
                size = Size(cw * 0.58f, ch * 0.38f),
                cornerRadius = CornerRadius(5f * s, 5f * s)
            )
            drawRoundRect(Color(0xFFEF4444), Offset(x - cw * 0.46f, y - ch * 0.80f), Size(16f * s, 8.5f * s), CornerRadius(2f, 2f))
            drawRoundRect(Color(0xFFEF4444), Offset(x + cw * 0.46f - 16f * s, y - ch * 0.80f), Size(16f * s, 8.5f * s), CornerRadius(2f, 2f))
            drawRect(Color.White, Offset(x - 14f * s, y - ch * 0.74f), Size(28f * s, 7f * s))
        }
    }
}

private fun DrawScope.drawLuxuryCabinInterior(
    speedKmh: Float,
    rpmRatio: Float,
    steerAngle: Float,
    bumpOffset: Float,
    headlightsOn: Boolean,
    bodyColor: Color,
    scrollZ: Float,
    nightAlpha: Float,
    turnSignal: Int,
    blinkOn: Boolean
) {
    val w = size.width
    val h = size.height
    val dashY = h * 0.73f + bumpOffset * 0.7f

    drawPath(
        Path().apply {
            moveTo(w * 0.08f, 0f)
            lineTo(w * 0.24f, 0f)
            lineTo(w * 0.06f, dashY)
            lineTo(0f, dashY)
            close()
        },
        color = Color(0x16FFFFFF)
    )

    for (side in listOf(-1f, 1f)) {
        val mx = if (side < 0) w * 0.01f else w * 0.87f
        drawRoundRect(Color(0xFF0F172A), Offset(mx, h * 0.36f), Size(w * 0.12f, h * 0.18f), CornerRadius(12f, 12f))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(lerp(Color(0xFF7DD3FC), Color(0xFF0F172A), nightAlpha), Color(0xFF334155))),
            topLeft = Offset(mx + 6f, h * 0.36f + 6f),
            size = Size(w * 0.12f - 12f, h * 0.18f - 12f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }

    drawRect(brush = Brush.horizontalGradient(listOf(lerp(bodyColor, Color.Black, 0.35f), bodyColor)), topLeft = Offset(0f, 0f), size = Size(w * 0.046f, h))
    drawRect(brush = Brush.horizontalGradient(listOf(bodyColor, lerp(bodyColor, Color.Black, 0.35f))), topLeft = Offset(w * 0.954f, 0f), size = Size(w * 0.046f, h))
    drawRect(brush = Brush.verticalGradient(listOf(Color(0xFF064E52), Color(0xFF0E7C7B))), topLeft = Offset(0f, 0f), size = Size(w, h * 0.072f))

    drawRoundRect(Color(0xFF0B0F17), Offset(w * 0.36f, h * 0.075f), Size(w * 0.28f, h * 0.056f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF334155), Offset(w * 0.37f, h * 0.082f), Size(w * 0.26f, h * 0.042f), CornerRadius(10f, 10f))
    val sway = sin(scrollZ * 6f) * 14f + steerAngle * -24f
    drawLine(Color(0xFFFACC15), Offset(w * 0.50f, h * 0.131f), Offset(w * 0.50f + sway, h * 0.225f), strokeWidth = 3f)
    drawCircle(Color(0xFF0284C7), radius = 12f, center = Offset(w * 0.50f + sway, h * 0.225f))
    drawCircle(Color.White, radius = 6.5f, center = Offset(w * 0.50f + sway, h * 0.225f))
    drawCircle(Color(0xFF0F172A), radius = 3.5f, center = Offset(w * 0.50f + sway, h * 0.225f))

    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF273240), Color(0xFF111827), Color(0xFF070B12))),
        topLeft = Offset(0f, dashY),
        size = Size(w, h - dashY),
        cornerRadius = CornerRadius(34f, 34f)
    )
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C), Color(0xFF7F1D1D))),
        topLeft = Offset(w * 0.08f, dashY + 4f),
        size = Size(w * 0.84f, 16f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawLine(Color(0xFFFACC15), Offset(w * 0.09f, dashY + 20f), Offset(w * 0.91f, dashY + 20f), strokeWidth = 2.5f)

    val gaugeGlow = if (headlightsOn) Color(0xFF22D3EE) else Color(0xFF94A3B8)
    val speedRatio = (abs(speedKmh) / 130f).coerceIn(0f, 1f)
    drawCabinGauge(Offset(w * 0.34f, dashY + 62f), 30f, speedRatio, gaugeGlow, Color(0xFFFACC15))
    drawCabinGauge(Offset(w * 0.66f, dashY + 62f), 30f, rpmRatio, gaugeGlow, Color(0xFFEF4444))

    val leftActive = (turnSignal == -1 || turnSignal == 2) && blinkOn
    val rightActive = (turnSignal == 1 || turnSignal == 2) && blinkOn
    drawCircle(if (leftActive) Color(0xFF22C55E) else Color(0xFF1F2937), radius = 9f, center = Offset(w * 0.45f, dashY + 46f))
    drawCircle(if (rightActive) Color(0xFF22C55E) else Color(0xFF1F2937), radius = 9f, center = Offset(w * 0.55f, dashY + 46f))

    val wc = Offset(w * 0.50f, dashY + h * 0.135f)
    val wr = w * 0.19f
    rotate(degrees = steerAngle * 95f, pivot = wc) {
        drawCircle(Color(0xFF111827), radius = wr, center = wc, style = Stroke(width = 28f))
        drawCircle(
            brush = Brush.sweepGradient(listOf(Color(0xFF92400E), Color(0xFFD97706), Color(0xFF78350F), Color(0xFF92400E))),
            radius = wr,
            center = wc,
            style = Stroke(width = 14f)
        )
        drawLine(Color(0xFFCBD5E1), Offset(wc.x - wr, wc.y), Offset(wc.x + wr, wc.y), 16f)
        drawLine(Color(0xFFCBD5E1), wc, Offset(wc.x, wc.y + wr), 16f)
        drawCircle(brush = Brush.radialGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))), radius = 28f, center = wc)
        drawCircle(Color(0xFFF59E0B), radius = 14f, center = wc, style = Stroke(width = 3.5f))
    }
}

private fun DrawScope.drawCabinGauge(center: Offset, radius: Float, valueRatio: Float, ringColor: Color, needleColor: Color) {
    drawCircle(Color(0xFF020617), radius = radius, center = center)
    drawCircle(ringColor, radius = radius, center = center, style = Stroke(width = 3.5f))
    drawArc(
        color = needleColor.copy(alpha = 0.7f),
        startAngle = 135f,
        sweepAngle = 270f * valueRatio,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.78f),
        size = Size(radius * 1.56f, radius * 1.56f),
        style = Stroke(width = 4f, cap = StrokeCap.Round)
    )
    val angleRad = Math.toRadians((135.0 + 270.0 * valueRatio))
    val tip = Offset(center.x + (cos(angleRad) * radius * 0.72f).toFloat(), center.y + (sin(angleRad) * radius * 0.72f).toFloat())
    drawLine(needleColor, center, tip, strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawCircle(Color.White, radius = 4f, center = center)
}
