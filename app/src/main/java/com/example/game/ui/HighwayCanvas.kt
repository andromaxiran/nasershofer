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
import com.example.game.engine.RoadCoin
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
import com.example.ui.components.drawRealisticTruckWheel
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
            CameraMode.THIRD_PERSON -> h * 0.39f
            CameraMode.CABIN -> h * 0.43f
            CameraMode.FREE -> h * 0.33f
        }
        val speedRatioNorm = (abs(snapshot.speedKmh) / 140f).coerceIn(0f, 1f)
        val idleVibe = sin(snapshot.elapsedSec * 34f) * (if (abs(snapshot.speedKmh) < 6f) 0.55f else 0.18f)
        val horizonY = baseHorizon - snapshot.hillPhase * h * 0.085f + snapshot.bumpOffset * 0.6f + idleVibe
        val orbitShift = if (cameraMode == CameraMode.FREE) snapshot.cameraOrbitX * w * 0.14f else 0f
        val vanishX = w * 0.5f + orbitShift
        val nightAlpha = nightStrength(snapshot.dayTime)
        val isWetRoad = snapshot.weather == WeatherType.CLOUDY

        // 1. Biome-Specific Atmospheric Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = skyPaletteForBiome(snapshot.dayTime, snapshot.weather, biome),
                startY = 0f,
                endY = (horizonY + h * 0.18f).coerceAtLeast(10f)
            ),
            size = Size(w, (horizonY + h * 0.20f).coerceAtLeast(10f))
        )

        // Twinkling night stars
        if (nightAlpha > 0.15f) {
            for (i in 0 until 44) {
                val sx = ((i * 73 + 17) % 100) / 100f * w
                val sy = ((i * 41 + 9) % 84) / 100f * horizonY.coerceAtLeast(120f) * 0.9f
                val twinkle = 0.50f + 0.50f * sin(snapshot.elapsedSec * 2.8f + i)
                drawCircle(
                    color = Color.White.copy(alpha = nightAlpha * twinkle * (0.45f + (i % 3) * 0.2f)),
                    radius = if (i % 5 == 0) 3.8f else 2.0f,
                    center = Offset(sx, sy)
                )
            }
        }

        // Sun / Moon with god-rays and subtle cinema lens flare
        val celestialAngle = snapshot.dayTime * 2f * PI.toFloat() - PI.toFloat() / 2f
        val celestialX = w * 0.5f + cos(celestialAngle) * w * 0.40f
        val celestialY = horizonY * 0.80f - sin(celestialAngle).coerceAtLeast(-0.22f) * horizonY * 0.72f
        if (nightAlpha < 0.62f) {
            if (graphicsQuality != GraphicsQuality.LOW) {
                for (r in 0..5) {
                    val rayAngle = -0.45f + r * 0.18f
                    val rayPath = Path().apply {
                        moveTo(celestialX, celestialY)
                        lineTo(celestialX + cos(rayAngle + 1.2f) * w * 0.95f, horizonY + h * 0.24f)
                        lineTo(celestialX + cos(rayAngle + 1.04f) * w * 0.95f, horizonY + h * 0.24f)
                        close()
                    }
                    drawPath(
                        rayPath,
                        brush = Brush.verticalGradient(
                            listOf(Color(0x28FEF08A), Color.Transparent),
                            startY = celestialY,
                            endY = horizonY + h * 0.22f
                        )
                    )
                }
                // Soft diagonal cinema lens flare orbs
                val flareVecX = (w * 0.5f - celestialX) * 0.42f
                val flareVecY = (h * 0.45f - celestialY) * 0.42f
                drawCircle(Color(0x22FDE68A), radius = 26f, center = Offset(celestialX + flareVecX, celestialY + flareVecY))
                drawCircle(Color(0x1A67E8F9), radius = 14f, center = Offset(celestialX + flareVecX * 1.6f, celestialY + flareVecY * 1.6f))
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xDDFEF9C3), Color(0x66FDE68A), Color.Transparent),
                    center = Offset(celestialX, celestialY),
                    radius = w * 0.30f
                ),
                radius = w * 0.30f,
                center = Offset(celestialX, celestialY)
            )
            drawCircle(Color(0xFFFFFBEB), radius = w * 0.056f, center = Offset(celestialX, celestialY))
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x66E2E8F0), Color.Transparent),
                    center = Offset(celestialX, celestialY),
                    radius = w * 0.16f
                ),
                radius = w * 0.16f,
                center = Offset(celestialX, celestialY)
            )
            drawCircle(Color(0xFFF1F5F9), radius = w * 0.044f, center = Offset(celestialX, celestialY))
        }

        // Volumetric Clouds with sunlit upper rims
        val cloudTop = lerp(Color(0xF8FFFFFF), Color(0x6664748B), nightAlpha)
        val cloudBottom = lerp(Color(0xD0DFD3C3), Color(0x55334155), nightAlpha)
        for (cloud in engine.clouds) {
            val cx = cloud.x * w
            val cy = cloud.y * horizonY.coerceAtLeast(160f) * 1.15f
            val r = 30f * cloud.scale
            drawOval(cloudBottom, Offset(cx - r * 1.6f, cy + r * 0.24f), Size(r * 3.2f, r * 1.05f))
            drawOval(cloudTop, Offset(cx - r * 1.48f, cy), Size(r * 2.95f, r * 0.98f))
            drawCircle(cloudTop, r * 0.92f, Offset(cx - r * 0.35f, cy + r * 0.06f))
            drawCircle(cloudTop, r * 0.76f, Offset(cx + r * 0.56f, cy + r * 0.16f))
        }

        // Flapping bird silhouettes
        val birdColor = lerp(Color(0xFF1E293B), Color(0xFF94A3B8), nightAlpha)
        for (bird in engine.birds) {
            val bx = bird.x * w
            val by = bird.y * horizonY.coerceAtLeast(160f) * 1.25f
            val flap = sin(bird.flapPhase) * 7f
            drawPath(
                Path().apply {
                    moveTo(bx - 13f, by + flap)
                    quadraticTo(bx - 5f, by - 5.5f, bx, by)
                    quadraticTo(bx + 5f, by - 5.5f, bx + 13f, by + flap)
                },
                birdColor,
                style = Stroke(width = 2.8f, cap = StrokeCap.Round)
            )
        }

        // 2. Towering Two-Layer Parallax Mountains
        val mtnShift = -snapshot.curveAtPlayer * w * 0.16f - snapshot.roadX * 26f
        val peakHeightMul = when (biome) {
            RoadBiome.ZAGROS_MOUNTAIN, RoadBiome.SNOW_PASS -> 1.42f
            RoadBiome.CANYON_PASS -> 1.28f
            RoadBiome.NORTH_FOREST -> 1.18f
            else -> 1.05f
        }
        val farLeftLit = lerp(pal.farMountainLit, Color(0xFF283548), nightAlpha)
        val farRightShade = lerp(pal.farMountainShade, Color(0xFF162030), nightAlpha)
        val peakX = w * 0.50f + mtnShift
        val farBaseY = horizonY + h * 0.12f

        val farMtn = Path().apply {
            moveTo(-w * 0.25f, farBaseY)
            lineTo(w * 0.04f + mtnShift, horizonY - h * 0.16f * peakHeightMul)
            lineTo(w * 0.22f + mtnShift, horizonY - h * 0.055f * peakHeightMul)
            lineTo(peakX, horizonY - h * 0.23f * peakHeightMul)
            lineTo(w * 0.72f + mtnShift, horizonY - h * 0.075f * peakHeightMul)
            lineTo(w * 0.90f + mtnShift, horizonY - h * 0.19f * peakHeightMul)
            lineTo(w * 1.25f, horizonY - h * 0.04f)
            lineTo(w * 1.25f, farBaseY)
            close()
        }
        drawPath(farMtn, farRightShade)
        drawPath(
            Path().apply {
                moveTo(peakX, horizonY - h * 0.23f * peakHeightMul)
                lineTo(w * 0.22f + mtnShift, horizonY - h * 0.055f * peakHeightMul)
                lineTo(peakX - w * 0.04f, farBaseY)
                close()
            },
            farLeftLit
        )
        drawPath(
            Path().apply {
                moveTo(w * 0.90f + mtnShift, horizonY - h * 0.19f * peakHeightMul)
                lineTo(w * 0.72f + mtnShift, horizonY - h * 0.075f * peakHeightMul)
                lineTo(w * 0.87f + mtnShift, farBaseY)
                close()
            },
            farLeftLit
        )
        if (biome != RoadBiome.PERSIAN_GULF_COAST && biome != RoadBiome.CANYON_PASS) {
            drawPath(
                Path().apply {
                    moveTo(peakX, horizonY - h * 0.23f * peakHeightMul)
                    lineTo(peakX - w * 0.085f, horizonY - h * 0.13f * peakHeightMul)
                    lineTo(peakX - w * 0.025f, horizonY - h * 0.145f * peakHeightMul)
                    lineTo(peakX + w * 0.02f, horizonY - h * 0.125f * peakHeightMul)
                    lineTo(peakX + w * 0.088f, horizonY - h * 0.132f * peakHeightMul)
                    close()
                },
                lerp(pal.snowCap, Color(0xFF475569), nightAlpha)
            )
        }

        // Mid-layer rolling hills / green forested slopes / canyon mesas
        val midHill = Path().apply {
            moveTo(-w * 0.2f, farBaseY)
            quadraticTo(w * 0.18f + mtnShift * 0.65f, horizonY - h * 0.11f * peakHeightMul, w * 0.44f, horizonY - h * 0.03f)
            quadraticTo(w * 0.74f + mtnShift * 0.65f, horizonY - h * 0.118f * peakHeightMul, w * 1.2f, horizonY - h * 0.02f)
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

        // Soft atmospheric scattering mist separating mountains from road
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    lerp(Color(0x58FEF3C7), Color(0x401E3A5F), nightAlpha),
                    Color.Transparent
                ),
                startY = horizonY - h * 0.06f,
                endY = horizonY + h * 0.08f
            ),
            topLeft = Offset(0f, horizonY - h * 0.06f),
            size = Size(w, h * 0.14f)
        )

        // Base fallback floor fill below horizon
        drawRect(
            color = lerp(pal.groundB, Color(0xFF0E0B08), nightAlpha * 0.78f),
            topLeft = Offset(0f, horizonY.coerceAtLeast(0f)),
            size = Size(w, (h - horizonY + 20f).coerceAtLeast(0f))
        )

        // 3. WIDE Curved & Undulating Uphill/Downhill 3D Highway Strips (Back-to-Front!)
        val roadStrips = if (graphicsQuality == GraphicsQuality.LOW) 28 else 48
        val bottomRoadHalf = when (cameraMode) {
            CameraMode.THIRD_PERSON -> w * (0.82f + speedRatioNorm * 0.045f) // Extra-wide multi-lane commanding highway with dynamic speed FOV feel!
            CameraMode.CABIN -> w * (0.92f + speedRatioNorm * 0.04f)
            CameraMode.FREE -> w * (0.68f + speedRatioNorm * 0.03f)
        }
        val playerOffsetPx = -snapshot.roadX * bottomRoadHalf * 0.56f

        for (i in 0 until roadStrips) {
            val t0 = i.toFloat() / roadStrips
            val t1 = (i + 1).toFloat() / roadStrips
            val z0 = 1f - t0
            val z1 = 1f - t1

            val (cx0, y0, hw0) = roadSlice(z0, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
            val (cx1, y1, hw1) = roadSlice(z1, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)

            if (y1 <= y0 - 1f && i < roadStrips - 2) continue

            val stripePhase = ((snapshot.scrollZ * 6.5f + z0 * 11f).toInt() % 2 == 0)

            // Alternating terrain bands
            val groundBandColor = lerp(
                if (stripePhase) pal.groundA else pal.groundB,
                Color(0xFF14181F),
                nightAlpha * 0.72f
            )
            drawRect(
                color = groundBandColor,
                topLeft = Offset(0f, y0),
                size = Size(w, (y1 - y0 + 2.5f).coerceAtLeast(1f))
            )

            // Animated turquoise Persian Gulf Sea on right side for coastal map
            if (pal.coastWater) {
                val seaStart0 = (cx0 + hw0 * 1.15f).coerceAtLeast(0f)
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
                if (stripePhase && i % 2 == 0 && w - seaStart0 > 40f) {
                    val waveX = seaStart0 + ((i * 37 + (snapshot.elapsedSec * 40f).toInt()) % (w - seaStart0).toInt().coerceAtLeast(1))
                    drawLine(Color(0x99E0F2FE), Offset(waveX, y0 + 1f), Offset(waveX + 30f * t1, y0 + 1f), 2.8f * t1 + 1f)
                }
            }

            // Outer gravel verge blending asphalt into terrain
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

            // Bold Iranian red-white safety curb rumble strips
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

            // High-detail asphalt with worn grain tone variation & glistening wet-road darkening
            val asphaltDayA = when {
                biome == RoadBiome.SNOW_PASS -> Color(0xFF475569)
                isWetRoad -> Color(0xFF28313D)
                else -> Color(0xFF3A414C)
            }
            val asphaltDayB = when {
                biome == RoadBiome.SNOW_PASS -> Color(0xFF3B4758)
                isWetRoad -> Color(0xFF1F2732)
                else -> Color(0xFF2D333C)
            }
            val asphaltColor = if (stripePhase) {
                lerp(asphaltDayA, Color(0xFF161B23), nightAlpha)
            } else {
                lerp(asphaltDayB, Color(0xFF11151B), nightAlpha)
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

            // Darker worn tire track sheen + glistening wet rain sky reflection pools
            if (graphicsQuality != GraphicsQuality.LOW && i > 4) {
                val trackColor = lerp(Color(0x1E000000), Color(0x1494A3B8), nightAlpha)
                for (tr in listOf(-0.62f, 0f, 0.62f)) {
                    drawPath(
                        Path().apply {
                            moveTo(cx0 + hw0 * (tr - 0.16f), y0)
                            lineTo(cx0 + hw0 * (tr + 0.16f), y0)
                            lineTo(cx1 + hw1 * (tr + 0.16f), y1 + 1.5f)
                            lineTo(cx1 + hw1 * (tr - 0.16f), y1 + 1.5f)
                            close()
                        },
                        trackColor
                    )
                }
                if (isWetRoad && stripePhase && i % 3 == 0) {
                    val sheenCol = lerp(Color(0x28BAE6FD), Color(0x22FEF08A), nightAlpha)
                    drawPath(
                        Path().apply {
                            moveTo(cx0 - hw0 * 0.44f, y0)
                            lineTo(cx0 + hw0 * 0.44f, y0)
                            lineTo(cx1 + hw1 * 0.44f, y1 + 1.5f)
                            lineTo(cx1 - hw1 * 0.44f, y1 + 1.5f)
                            close()
                        },
                        sheenCol
                    )
                }
            }

            // Crisp white outer edge lines
            val edgeColor = lerp(Color(0xFFF1F5F9), Color(0xFF64748B), nightAlpha)
            for (side in listOf(-0.94f, 0.94f)) {
                val ew0 = hw0 * 0.036f
                val ew1 = hw1 * 0.036f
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

            // Bold golden dashed lane dividers + glowing cat's-eye reflectors
            if (stripePhase && i > 2) {
                val dashW0 = hw0 * 0.040f
                val dashW1 = hw1 * 0.040f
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
                    // Reflective cat's-eye road stud shining brightly at night/dusk
                    if (i % 4 == 0 && i > 6) {
                        val studCol = lerp(Color(0xFFFDE047), Color(0xFFFFFFFF), nightAlpha * 0.5f)
                        val studR = (2.6f * t1 + 0.8f)
                        if (nightAlpha > 0.25f) {
                            drawCircle(Color(0x55FEF08A), radius = studR * 2.5f, center = Offset(cx1 + hw1 * laneOffset, y1))
                        }
                        drawCircle(studCol, radius = studR, center = Offset(cx1 + hw1 * laneOffset, y1))
                    }
                }
            }

            // Continuous steel W-beam highway guardrails hugging curves and slopes!
            val railCol = lerp(Color(0xFFE2E8F0), Color(0xFF475569), nightAlpha * 0.7f)
            if (i > 4) {
                for (side in listOf(-1.14f, 1.14f)) {
                    val h0 = 13f * (0.2f + t0.pow(1.4f))
                    val h1 = 13f * (0.2f + t1.pow(1.4f))
                    drawLine(
                        color = railCol,
                        start = Offset(cx0 + hw0 * side, y0 - h0),
                        end = Offset(cx1 + hw1 * side, y1 - h1),
                        strokeWidth = (3.5f * t1 + 1f)
                    )
                }
            }
            if (i % 5 == 0 && i > 4) {
                val postH = 26f * (0.2f + t1.pow(1.4f))
                for (side in listOf(-1.14f, 1.14f)) {
                    val px = cx1 + hw1 * side
                    drawRect(Color(0xFF94A3B8), Offset(px - 2.5f, y1 - postH), Size(5f, postH))
                    drawCircle(if (side < 0) Color(0xFFEF4444) else Color(0xFFFACC15), 3.6f, Offset(px, y1 - postH + 4f))
                }
            }
        }

        // Volumetric golden headlight beam sweeping across highway at dusk/night!
        if (snapshot.headlightsOn && nightAlpha > 0.18f) {
            val beamTop = projectRoadSpline(0.75f, 0f, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
            val beamBot = Offset(w * 0.5f, h * 0.88f)
            drawPath(
                Path().apply {
                    moveTo(beamBot.x - bottomRoadHalf * 0.36f, beamBot.y)
                    lineTo(beamBot.x + bottomRoadHalf * 0.36f, beamBot.y)
                    lineTo(beamTop.first + beamTop.third * 0.9f, beamTop.second)
                    lineTo(beamTop.first - beamTop.third * 0.9f, beamTop.second)
                    close()
                },
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0x44FEF08A), Color(0x66FEF9C3)),
                    startY = beamTop.second,
                    endY = beamBot.y
                )
            )
        }

        // Specular sunlight sheen running down center highway
        if (nightAlpha < 0.7f) {
            drawPath(
                Path().apply {
                    moveTo(vanishX - w * 0.04f, horizonY)
                    lineTo(vanishX + w * 0.04f, horizonY)
                    lineTo(w * 0.5f + w * 0.22f, h)
                    lineTo(w * 0.5f - w * 0.22f, h)
                    close()
                },
                brush = Brush.verticalGradient(
                    listOf(Color(0x28FDE68A), Color.Transparent),
                    startY = horizonY,
                    endY = h * 0.88f
                )
            )
        }

        // 4. Pooled Giant Roadside Landmarks (back-to-front) + continuous power cables
        //    Overhead gantries are separated so they depth-sort accurately with vehicles and pass OVER the truck.
        val sortedProps = engine.propsPool.filter { it.active && it.type != RoadsideType.OVERHEAD_GANTRY }.sortedByDescending { it.z }
        val overheadGantries = engine.propsPool.filter { it.active && it.type == RoadsideType.OVERHEAD_GANTRY }.sortedByDescending { it.z }
        val prevPylonTop = mutableMapOf<Float, Offset>()
        for (prop in sortedProps) {
            val lateral = prop.side * (1.58f + prop.extraOffset + (prop.variant % 2) * 0.18f)
            val (px, py, ps) = projectRoadSpline(prop.z, lateral, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
            if (prop.type == RoadsideType.POWER_PYLON) {
                val topCenter = Offset(px, py - 278f * ps * prop.scaleMul * 0.80f)
                prevPylonTop[prop.side]?.let { prev ->
                    val cableCol = lerp(Color(0x881E293B), Color(0x4494A3B8), nightAlpha)
                    for (dx in listOf(-46f, 46f)) {
                        val wire = Path().apply {
                            moveTo(prev.x + dx * 0.4f, prev.y)
                            quadraticTo((prev.x + topCenter.x) * 0.5f, (prev.y + topCenter.y) * 0.5f + 32f * ps, topCenter.x + dx * ps, topCenter.y)
                        }
                        drawPath(wire, cableCol, style = Stroke(width = (1.6f * ps + 0.8f)))
                    }
                }
                prevPylonTop[prop.side] = topCenter
            }
            drawGiantRoadsideProp(prop, biome, px, py, ps, nightAlpha, signPaint, snapshot.elapsedSec, snapshot.policeSirenFlash)
        }

        // 5A. Flat ground-level markings/hazards (potholes, cracks) & overhead gantry shadows ALWAYS under wheels
        val sortedHazards = engine.hazardsPool.filter { it.active && it.z <= 0.95f }.sortedByDescending { it.z }
        for (hazard in sortedHazards) {
            if (hazard.type == HazardType.POTHOLE || hazard.type == HazardType.CRACK) {
                val (hx, hy, hs) = projectVehicleSpline(hazard.z, hazard.laneX, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
                drawRoadHazard(hazard, hx, hy, hs, nightAlpha, snapshot.scrollZ, snapshot.policeSirenFlash)
            }
        }
        for (gantry in overheadGantries) {
            drawOverheadGantryShadow(gantry, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w, nightAlpha)
        }

        // 5B. Unified back-to-front depth sort for vehicles, sheep, rival truck, player truck & overhead gantries
        //     Ties sort gantries AFTER vehicles so any gantry reaching a vehicle sweeps OVER its roof.
        val playerGroundY = when (cameraMode) {
            CameraMode.THIRD_PERSON -> h * 0.88f
            CameraMode.FREE -> h * 0.75f
            CameraMode.CABIN -> h * 0.88f
        }
        val playerDepthRatio = ((playerGroundY - horizonY) / (h - horizonY).coerceAtLeast(1f)).coerceIn(0.01f, 1f)
        val playerZ = 1f - playerDepthRatio.pow(1f / 1.80f)

        val renderQueue = ArrayList<RoadLayerItem>(overheadGantries.size + sortedHazards.size + engine.coinsPool.size + 2)
        for (gantry in overheadGantries) {
            renderQueue.add(RoadLayerItem.Gantry(gantry))
        }
        for (hazard in sortedHazards) {
            if (hazard.type != HazardType.POTHOLE && hazard.type != HazardType.CRACK) {
                renderQueue.add(RoadLayerItem.Hazard(hazard))
            }
        }
        for (coin in engine.coinsPool) {
            if (coin.active && coin.z in 0.02f..0.98f) {
                renderQueue.add(RoadLayerItem.GoldCoin(coin))
            }
        }
        if (snapshot.rivalVisibleZ in 0.12f..0.95f) {
            renderQueue.add(RoadLayerItem.Rival(snapshot.rivalVisibleZ))
        }
        if (cameraMode != CameraMode.CABIN) {
            renderQueue.add(RoadLayerItem.Player(playerZ))
        }
        renderQueue.sortWith(compareByDescending<RoadLayerItem> { it.z }.thenBy { it.drawOrder })

        for (item in renderQueue) {
            when (item) {
                is RoadLayerItem.Gantry -> drawOverheadGantry(
                    prop = item.prop,
                    cameraMode = cameraMode,
                    horizonY = horizonY,
                    bottomY = h,
                    vanishX = vanishX,
                    playerOffsetPx = playerOffsetPx,
                    bottomRoadHalf = bottomRoadHalf,
                    snapshot = snapshot,
                    screenWidth = w,
                    nightAlpha = nightAlpha,
                    signPaint = signPaint
                )
                is RoadLayerItem.Hazard -> {
                    val (hx, hy, hs) = projectVehicleSpline(item.hazard.z, item.hazard.laneX, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
                    drawRoadHazard(item.hazard, hx, hy, hs, nightAlpha, snapshot.scrollZ, snapshot.policeSirenFlash, isWetRoad)
                }
                is RoadLayerItem.GoldCoin -> {
                    val (cx, cy, cs) = projectVehicleSpline(item.coin.z, item.coin.laneX, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
                    drawBaharAzadiCoin(
                        x = cx,
                        groundY = cy,
                        s = cs,
                        elapsedSec = snapshot.elapsedSec,
                        spinOffset = item.coin.spinOffset,
                        valueCoins = item.coin.valueCoins,
                        nightAlpha = nightAlpha,
                        coinPaint = signPaint
                    )
                }
                is RoadLayerItem.Rival -> {
                    val (rx, ry, rs) = projectVehicleSpline(item.z, snapshot.rivalLaneX, horizonY, h, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, w)
                    drawRearPlayerTruck(
                        centerX = rx,
                        groundY = ry,
                        scale = rs * 0.98f,
                        bodyColor = Color(0xFFB91C1C),
                        accentColor = Color(0xFF7F1D1D),
                        cargoCategory = CargoCategory.STEEL,
                        headlightsOn = nightAlpha > 0.35f,
                        brakeActive = false,
                        tiltDeg = snapshot.curveAtPlayer * 3.5f,
                        bumpY = 0f,
                        wheelSpin = snapshot.scrollZ * 10f,
                        wetRoad = isWetRoad
                    )
                    if (rs > 0.22f) {
                        val badgeY = ry - 185f * rs
                        val badgeScale = rs.coerceIn(0.45f, 1.0f)
                        drawRoundRect(
                            color = Color(0xEEB91C1C),
                            topLeft = Offset(rx - 36f * badgeScale, badgeY - 13f * badgeScale),
                            size = Size(72f * badgeScale, 25f * badgeScale),
                            cornerRadius = CornerRadius(12f * badgeScale, 12f * badgeScale)
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(rx - 36f * badgeScale, badgeY - 13f * badgeScale),
                            size = Size(72f * badgeScale, 25f * badgeScale),
                            cornerRadius = CornerRadius(12f * badgeScale, 12f * badgeScale),
                            style = Stroke(width = 2f * badgeScale)
                        )
                        signPaint.textSize = (15f * badgeScale).coerceIn(9f, 18f)
                        drawContext.canvas.nativeCanvas.drawText("رقیب", rx, badgeY + 5f * badgeScale, signPaint)
                    }
                }
                is RoadLayerItem.Player -> when (cameraMode) {
                    CameraMode.THIRD_PERSON -> drawRearPlayerTruck(
                        centerX = w * 0.5f,
                        groundY = h * 0.88f,
                        scale = (w / 295f).coerceIn(1.12f, 1.92f) * (1f - speedRatioNorm * 0.045f),
                        bodyColor = colorOption.primary,
                        accentColor = colorOption.accent,
                        cargoCategory = cargoCategory,
                        headlightsOn = snapshot.headlightsOn,
                        brakeActive = brakePressed || snapshot.handbrakeOn,
                        tiltDeg = snapshot.steerAngle * 5.8f - snapshot.curveAtPlayer * 2.8f,
                        bumpY = snapshot.bumpOffset + idleVibe,
                        wheelSpin = snapshot.scrollZ * 12f,
                        wetRoad = isWetRoad
                    )
                    CameraMode.FREE -> drawRearPlayerTruck(
                        centerX = w * 0.5f + orbitShift * 0.35f,
                        groundY = h * 0.75f,
                        scale = (w / 370f).coerceIn(0.84f, 1.44f),
                        bodyColor = colorOption.primary,
                        accentColor = colorOption.accent,
                        cargoCategory = cargoCategory,
                        headlightsOn = snapshot.headlightsOn,
                        brakeActive = brakePressed || snapshot.handbrakeOn,
                        tiltDeg = snapshot.steerAngle * 4.8f + snapshot.cameraOrbitX * 6f,
                        bumpY = snapshot.bumpOffset * 0.6f + idleVibe * 0.6f,
                        wheelSpin = snapshot.scrollZ * 12f,
                        wetRoad = isWetRoad
                    )
                    CameraMode.CABIN -> Unit
                }
            }
        }

        // 6. Luxury Cockpit Cabin Frame (always foreground over windshield & passing overhead gantries)
        if (cameraMode == CameraMode.CABIN) {
            drawLuxuryCabinInterior(
                speedKmh = snapshot.speedKmh,
                rpmRatio = snapshot.rpmRatio,
                steerAngle = snapshot.steerAngle,
                bumpOffset = snapshot.bumpOffset + idleVibe,
                headlightsOn = snapshot.headlightsOn,
                bodyColor = colorOption.primary,
                scrollZ = snapshot.scrollZ,
                elapsedSec = snapshot.elapsedSec,
                wipersActive = isWetRoad || snapshot.weather == WeatherType.SNOWY,
                nightAlpha = nightAlpha,
                turnSignal = snapshot.turnSignal,
                blinkOn = snapshot.blinkOn
            )
        }

        // 8. Dynamic High-Speed Lines
        if (abs(snapshot.speedKmh) > 74f && graphicsQuality != GraphicsQuality.LOW) {
            val intensity = ((abs(snapshot.speedKmh) - 74f) / 48f).coerceIn(0f, 1f)
            for (s in 0..8) {
                val side = if (s % 2 == 0) -1f else 1f
                val phase = ((snapshot.scrollZ * 12f + s * 0.37f) % 1f)
                val sx = w * 0.5f + side * w * (0.30f + phase * 0.22f)
                val sy = horizonY + phase * h * 0.64f
                drawLine(
                    color = Color.White.copy(alpha = intensity * 0.24f * (1f - phase)),
                    start = Offset(sx, sy),
                    end = Offset(sx + side * 30f, sy + 46f),
                    strokeWidth = 2.6f
                )
            }
        }

        // 9. Atmospheric Rain Streaks, Snowfall or Dust Motes + Biome Color Grading
        if (isWetRoad && graphicsQuality != GraphicsQuality.LOW) {
            val dropCount = if (graphicsQuality == GraphicsQuality.HIGH) 56 else 30
            val rainColor = lerp(Color(0x55E0F2FE), Color(0x4493C5FD), nightAlpha)
            for (r in 0 until dropCount) {
                val rx = ((r * 83 + snapshot.elapsedSec * 90f) % 100f) / 100f * w
                val ry = ((r * 47 + snapshot.elapsedSec * 420f) % 100f) / 100f * h
                drawLine(
                    color = rainColor,
                    start = Offset(rx, ry),
                    end = Offset(rx - 10f, ry + 34f),
                    strokeWidth = if (r % 3 == 0) 2.2f else 1.4f
                )
            }
            drawRect(Color(0x160EA5E9))
        }
        if (snapshot.weather == WeatherType.SNOWY) {
            for (p in engine.dustParticles) {
                drawCircle(Color.White.copy(alpha = 0.88f), radius = p.size * 1.25f, center = Offset(p.x * w, p.y * h))
            }
        } else if (graphicsQuality.drawDust) {
            val dustTint = if (snapshot.weather == WeatherType.DUSTY) Color(0x66E2B370) else Color(0x36FEF08A)
            for (p in engine.dustParticles) {
                drawCircle(dustTint, radius = p.size * (if (snapshot.weather == WeatherType.DUSTY) 1.7f else 1.2f), center = Offset(p.x * w, p.y * h))
            }
            if (snapshot.weather == WeatherType.DUSTY) {
                drawRect(Color(0x28D97706))
            }
        }
        // Subtle cinematic biome & golden-hour color grading wash
        if (graphicsQuality != GraphicsQuality.LOW) {
            val gradeTint = when {
                snapshot.dayTime in 0.68f..0.82f -> Color(0x1AF59E0B)
                snapshot.dayTime in 0.18f..0.28f -> Color(0x18FB923C)
                biome == RoadBiome.SNOW_PASS -> Color(0x14BAE6FD)
                biome == RoadBiome.NORTH_FOREST -> Color(0x120E7C7B)
                else -> Color.Transparent
            }
            if (gradeTint != Color.Transparent) {
                drawRect(gradeTint)
            }
        }

        // 10. Subtle Cinema Edge Vignette for Rich Depth & Contrast
        if (graphicsQuality != GraphicsQuality.LOW) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color.Transparent, Color(0x4A060E18)),
                    center = Offset(w * 0.5f, h * 0.52f),
                    radius = w * 0.88f
                )
            )
        }

        // 11. Impact Vignette Flash
        if (snapshot.hitFlash > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xFFFF1E1E).copy(alpha = snapshot.hitFlash * 0.52f)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.78f
                )
            )
        }
    }
}

private sealed interface RoadLayerItem {
    val z: Float
    val drawOrder: Int

    class Hazard(val hazard: RoadHazard) : RoadLayerItem {
        override val z: Float get() = hazard.z
        override val drawOrder: Int get() = 0
    }

    class GoldCoin(val coin: RoadCoin) : RoadLayerItem {
        override val z: Float get() = coin.z
        override val drawOrder: Int get() = 0
    }

    class Rival(override val z: Float) : RoadLayerItem {
        override val drawOrder: Int get() = 0
    }

    class Player(override val z: Float) : RoadLayerItem {
        override val drawOrder: Int get() = 0
    }

    class Gantry(val prop: RoadProp) : RoadLayerItem {
        override val z: Float get() = prop.z
        override val drawOrder: Int get() = 1
    }
}

/**
 * Draws a spinning 3D-perspective Iranian Bahar Azadi gold coin floating above the road
 * with a thick milled gold rim, radiant halo, inner emblem relief, and sparkle glint.
 */
private fun DrawScope.drawBaharAzadiCoin(
    x: Float,
    groundY: Float,
    s: Float,
    elapsedSec: Float,
    spinOffset: Float,
    valueCoins: Int,
    nightAlpha: Float,
    coinPaint: Paint
) {
    val isGrand = valueCoins >= 50
    val bob = sin(elapsedSec * 4.2f + spinOffset) * 7f * s
    val radius = (if (isGrand) 34f else 28f) * s
    val cy = groundY - radius * 1.48f + bob
    val spinCos = cos(elapsedSec * 4.6f + spinOffset)
    val faceW = (abs(spinCos) * radius * 2f).coerceAtLeast(radius * 0.24f)
    val coinH = radius * 2f
    val thickness = (1f - abs(spinCos)) * radius * 0.36f + 3f * s

    // Floating asphalt contact shadow (grows subtly softer as coin bobs higher)
    val shadowScale = (1f - bob / (radius * 4f + 1f)).coerceIn(0.75f, 1.2f)
    drawOval(
        color = Color(0x66000000),
        topLeft = Offset(x - radius * 0.85f * shadowScale, groundY - 7f * s),
        size = Size(radius * 1.70f * shadowScale, 14f * s)
    )

    // Radiant golden glow halo (brighter at night and on rare 50-coin Bahar Azadi)
    val haloRadius = radius * (if (isGrand) 2.25f else 1.85f)
    val haloAlpha = (if (isGrand) 0.56f else 0.40f) + nightAlpha * 0.24f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                (if (isGrand) Color(0xFFFFF7B0) else Color(0xFFFDE047)).copy(alpha = haloAlpha),
                Color(0xFFF59E0B).copy(alpha = haloAlpha * 0.45f),
                Color.Transparent
            ),
            center = Offset(x, cy),
            radius = haloRadius
        ),
        radius = haloRadius,
        center = Offset(x, cy)
    )

    // Thick 3D milled gold edge (visible during rotation)
    drawOval(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF92400E), Color(0xFFF59E0B), Color(0xFF78350F)),
            startY = cy - radius,
            endY = cy + radius
        ),
        topLeft = Offset(x - faceW * 0.5f - (if (spinCos >= 0f) thickness * 0.5f else -thickness * 0.1f), cy - radius),
        size = Size(faceW + thickness * 0.65f, coinH)
    )

    // Main 24k Bahar Azadi gold face with warm metallic gradient
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFFBEB), Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFB45309)),
            start = Offset(x - faceW * 0.5f, cy - radius),
            end = Offset(x + faceW * 0.5f, cy + radius)
        ),
        topLeft = Offset(x - faceW * 0.5f, cy - radius),
        size = Size(faceW, coinH)
    )

    // Outer milled beaded rim outline
    drawOval(
        color = Color(0xFF92400E),
        topLeft = Offset(x - faceW * 0.5f, cy - radius),
        size = Size(faceW, coinH),
        style = Stroke(width = (2.4f * s).coerceIn(1f, 4.5f))
    )

    // Inner recessed relief circle & emblem shimmer when facing the camera
    if (abs(spinCos) > 0.28f) {
        val innerW = faceW * 0.74f
        val innerH = coinH * 0.74f
        drawOval(
            color = Color(0xFFFEF08A),
            topLeft = Offset(x - innerW * 0.5f, cy - innerH * 0.5f),
            size = Size(innerW, innerH),
            style = Stroke(width = (1.8f * s).coerceIn(0.8f, 3.5f))
        )
        drawOval(
            color = Color(0xFF92400E).copy(alpha = 0.55f),
            topLeft = Offset(x - innerW * 0.44f, cy - innerH * 0.44f),
            size = Size(innerW * 0.88f, innerH * 0.88f),
            style = Stroke(width = (1.2f * s).coerceIn(0.6f, 2.5f))
        )
        // Stylized Bahar Azadi rosette / text emblem centered inside coin face
        if (s > 0.28f && abs(spinCos) > 0.48f) {
            coinPaint.color = android.graphics.Color.rgb(120, 53, 15)
            coinPaint.textSize = (radius * 0.62f).coerceIn(8f, 28f)
            val fm = coinPaint.fontMetrics
            val ty = cy - (fm.ascent + fm.descent) * 0.5f
            val label = if (isGrand) "۵۰" else "بهار"
            drawContext.canvas.nativeCanvas.drawText(label, x, ty, coinPaint)
            coinPaint.color = android.graphics.Color.WHITE
        }
        // Moving metallic specular glint streak
        val glintX = x - faceW * 0.18f + sin(elapsedSec * 5f + spinOffset) * faceW * 0.16f
        drawLine(
            color = Color(0xAAFFFFFF),
            start = Offset(glintX, cy - innerH * 0.36f),
            end = Offset(glintX + faceW * 0.12f, cy + innerH * 0.36f),
            strokeWidth = (2.6f * s).coerceIn(1f, 5f),
            cap = StrokeCap.Round
        )
    }

    // Twinkling corner star sparkle on gold coin
    if (s > 0.24f) {
        val sp = ((sin(elapsedSec * 7.5f + spinOffset) + 1f) * 0.5f)
        if (sp > 0.35f) {
            val sx = x + faceW * 0.35f
            val sy = cy - radius * 0.62f
            val sr = (5.5f + sp * 7f) * s
            drawLine(Color.White.copy(alpha = sp), Offset(sx - sr, sy), Offset(sx + sr, sy), strokeWidth = (1.8f * s).coerceIn(0.8f, 3.2f))
            drawLine(Color.White.copy(alpha = sp), Offset(sx, sy - sr), Offset(sx, sy + sr), strokeWidth = (1.8f * s).coerceIn(0.8f, 3.2f))
        }
    }
}

private fun DrawScope.drawOverheadGantryShadow(
    prop: RoadProp,
    horizonY: Float,
    bottomY: Float,
    vanishX: Float,
    playerOffsetPx: Float,
    bottomRoadHalf: Float,
    snapshot: DrivingSnapshot,
    screenWidth: Float,
    nightAlpha: Float
) {
    val (lx, ly, s) = projectRoadSpline(prop.z, -1.16f, horizonY, bottomY, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, screenWidth)
    val (rx, _, _) = projectRoadSpline(prop.z, 1.16f, horizonY, bottomY, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, screenWidth)
    val shadowH = (18f * s).coerceAtLeast(3f)
    drawRect(
        color = Color.Black.copy(alpha = (0.30f * (1f - nightAlpha * 0.6f)).coerceAtLeast(0.08f)),
        topLeft = Offset(lx, ly - shadowH * 0.5f),
        size = Size((rx - lx).coerceAtLeast(1f), shadowH)
    )
}

private fun DrawScope.drawOverheadGantry(
    prop: RoadProp,
    cameraMode: CameraMode,
    horizonY: Float,
    bottomY: Float,
    vanishX: Float,
    playerOffsetPx: Float,
    bottomRoadHalf: Float,
    snapshot: DrivingSnapshot,
    screenWidth: Float,
    nightAlpha: Float,
    signPaint: Paint
) {
    val (lx, ly, s) = projectRoadSpline(prop.z, -1.25f, horizonY, bottomY, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, screenWidth)
    val (rx, _, _) = projectRoadSpline(prop.z, 1.25f, horizonY, bottomY, vanishX, playerOffsetPx, bottomRoadHalf, snapshot, screenWidth)
    val spanW = (rx - lx).coerceAtLeast(16f)

    // True overhead perspective projection: as z approaches the camera, the gantry beam rises UPWARD
    // above all trucks/cars and sweeps off the top edge of the screen.
    val heightRatio = if (cameraMode == CameraMode.CABIN) 1.48f else 1.42f
    val gantryH = (ly - horizonY).coerceAtLeast(1f) * heightRatio
    val nearLift = if (prop.z < 0.14f) ((0.14f - prop.z) / 0.22f).coerceIn(0f, 1f) * bottomY * 0.28f else 0f
    val barTop = ly - gantryH - nearLift

    val beamH = (14f * s + spanW * 0.012f).coerceIn(4f, 38f)
    val pillarW = (14f * s).coerceIn(3f, 34f)
    val steelDark = lerp(Color(0xFF475569), Color(0xFF1E293B), nightAlpha * 0.65f)
    val steelMid = lerp(Color(0xFF94A3B8), Color(0xFF334155), nightAlpha * 0.6f)
    val steelLit = lerp(Color(0xFFE2E8F0), Color(0xFF64748B), nightAlpha * 0.6f)

    // Support pillars with concrete footings anchored on outer shoulders
    for (px in listOf(lx, rx)) {
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(steelDark, steelLit, steelDark),
                startX = px - pillarW * 0.5f,
                endX = px + pillarW * 0.5f
            ),
            topLeft = Offset(px - pillarW * 0.5f, barTop),
            size = Size(pillarW, (ly - barTop).coerceAtLeast(0f))
        )
        drawRect(
            color = lerp(Color(0xFF64748B), Color(0xFF1E293B), nightAlpha * 0.6f),
            topLeft = Offset(px - pillarW * 0.85f, ly - 10f * s),
            size = Size(pillarW * 1.7f, 12f * s)
        )
    }

    // Horizontal steel truss crossbar with diagonal X-bracing
    drawRect(steelMid, Offset(lx - pillarW * 0.5f, barTop), Size(spanW + pillarW, beamH))
    drawLine(steelLit, Offset(lx - pillarW * 0.5f, barTop), Offset(rx + pillarW * 0.5f, barTop), strokeWidth = (2.4f * s).coerceIn(1f, 5f))
    drawLine(steelDark, Offset(lx - pillarW * 0.5f, barTop + beamH), Offset(rx + pillarW * 0.5f, barTop + beamH), strokeWidth = (2.4f * s).coerceIn(1f, 5f))
    if (s > 0.25f) {
        val bays = 8
        val bayW = spanW / bays
        val trussStroke = (1.6f * s).coerceIn(0.8f, 3.2f)
        for (i in 0 until bays) {
            val x0 = lx + i * bayW
            val x1 = x0 + bayW
            drawLine(steelDark, Offset(x0, barTop), Offset(x1, barTop + beamH), strokeWidth = trussStroke)
            drawLine(steelDark, Offset(x0, barTop + beamH), Offset(x1, barTop), strokeWidth = trussStroke)
        }
    }

    // Iconic green Iranian highway overhead signboard
    val bw = (spanW * 0.62f).coerceAtLeast(52f * s)
    val bh = (bw * 0.165f).coerceIn(14f, 185f)
    val bx = (lx + rx) * 0.5f - bw * 0.5f
    val signTop = barTop - bh * 0.42f

    // Skip drawing signboard & text once completely scrolled above the top edge
    if (signTop + bh < -24f) return

    // Night floodlight glow above signboard so destination stays legible
    if (nightAlpha > 0.25f) {
        drawOval(
            color = Color(0x33FEF08A).copy(alpha = 0.28f * nightAlpha),
            topLeft = Offset(bx - bw * 0.06f, signTop - bh * 0.25f),
            size = Size(bw * 1.12f, bh * 1.5f)
        )
    }

    // Soft shadow behind signboard
    drawRoundRect(
        color = Color(0x44000000),
        topLeft = Offset(bx, signTop + (5f * s).coerceAtLeast(2f)),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(7f * s, 7f * s)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(
                lerp(Color(0xFF0E7C7B), Color(0xFF0B4F4E), nightAlpha * 0.45f),
                lerp(Color(0xFF065F46), Color(0xFF043B2C), nightAlpha * 0.45f)
            )
        ),
        topLeft = Offset(bx, signTop),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(7f * s, 7f * s)
    )
    val borderInset = (3f * s).coerceIn(1.5f, 8f)
    drawRoundRect(
        color = lerp(Color.White, Color(0xFFCBD5E1), nightAlpha * 0.35f),
        topLeft = Offset(bx + borderInset, signTop + borderInset),
        size = Size((bw - borderInset * 2f).coerceAtLeast(2f), (bh - borderInset * 2f).coerceAtLeast(2f)),
        cornerRadius = CornerRadius(5f * s, 5f * s),
        style = Stroke(width = (2.2f * s).coerceIn(1f, 5f))
    )
    if (s > 0.24f && bh > 16f) {
        signPaint.textSize = (bh * 0.36f).coerceIn(9f, 56f)
        val fm = signPaint.fontMetrics
        val textCenterY = signTop + bh * 0.5f - (fm.ascent + fm.descent) * 0.5f
        drawContext.canvas.nativeCanvas.drawText(prop.signText, (lx + rx) * 0.5f, textCenterY, signPaint)
    }
}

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
    val persp = depth.pow(1.80f)
    val bendX = RoadSpline.roadBendOffsetX(snapshot.scrollZ, z, snapshot.biome.curveIntensity) * screenWidth * 0.52f
    val hillY = RoadSpline.hillElevationOffset(snapshot.scrollZ, z, snapshot.biome.hillIntensity) * (bottomY - horizonY) * 0.28f
    val y = horizonY + persp * (bottomY - horizonY) - hillY * (1f - persp * 0.85f)
    val cx = vanishX + playerOffsetPx * persp + bendX
    val halfW = bottomRoadHalf * (0.045f + persp * 0.955f)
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
    val persp = depth.pow(1.80f)
    // Enlarged base & perspective scale for giant roadside landmarks
    return Triple(cx + lateralRatio * halfW, y, 0.24f + persp * 1.38f)
}

/**
 * True perspective projection for on-road vehicles, sheep, rival truck & hazards.
 * Keeps distant cars proportional to lane width near the horizon so they never overlap across lanes.
 */
private fun projectVehicleSpline(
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
    val persp = depth.pow(1.80f)
    return Triple(cx + lateralRatio * halfW, y, 0.055f + persp * 1.56f)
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
    sirenFlash: Boolean,
    wetRoad: Boolean = false
) {
    when (hazard.type) {
        HazardType.POLICE_PATROL -> {
            val cw = 114f * s
            val ch = 66f * s
            drawOval(Color(0x88000000), Offset(x - cw * 0.56f, y - 10f * s), Size(cw * 1.12f, 22f * s))
            // Tires
            drawRoundRect(Color(0xFF0B0F17), Offset(x - cw * 0.46f, y - 24f * s), Size(19f * s, 26f * s), CornerRadius(4f, 4f))
            drawRoundRect(Color(0xFF0B0F17), Offset(x + cw * 0.46f - 19f * s, y - 24f * s), Size(19f * s, 26f * s), CornerRadius(4f, 4f))
            // Glossy white body + Iranian green police stripe
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF94A3B8))),
                topLeft = Offset(x - cw * 0.5f, y - ch),
                size = Size(cw, ch * 0.72f),
                cornerRadius = CornerRadius(12f * s, 12f * s)
            )
            drawRect(Color(0xFF15803D), Offset(x - cw * 0.5f, y - ch * 0.58f), Size(cw, ch * 0.22f))
            // Cabin greenhouse
            drawRoundRect(Color(0xFFF8FAFC), Offset(x - cw * 0.37f, y - ch * 1.48f), Size(cw * 0.74f, ch * 0.58f), CornerRadius(12f * s, 12f * s))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0F172A))),
                topLeft = Offset(x - cw * 0.29f, y - ch * 1.38f),
                size = Size(cw * 0.58f, ch * 0.37f),
                cornerRadius = CornerRadius(6f * s, 6f * s)
            )
            // Tail lights & flashing siren bar with asphalt glow
            drawRoundRect(Color(0xFFEF4444), Offset(x - cw * 0.46f, y - ch * 0.80f), Size(22f * s, 11f * s), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFEF4444), Offset(x + cw * 0.46f - 22f * s, y - ch * 0.80f), Size(22f * s, 11f * s), CornerRadius(3f, 3f))
            val leftCol = if (sirenFlash) Color(0xFFEF4444) else Color(0xFF2563EB)
            val rightCol = if (sirenFlash) Color(0xFF2563EB) else Color(0xFFEF4444)
            drawRoundRect(leftCol, Offset(x - 28f * s, y - ch * 1.62f), Size(25f * s, 11f * s), CornerRadius(4f, 4f))
            drawRoundRect(rightCol, Offset(x + 3f * s, y - ch * 1.62f), Size(25f * s, 11f * s), CornerRadius(4f, 4f))
            drawCircle(leftCol.copy(alpha = 0.45f), radius = 34f * s, center = Offset(x - 16f * s, y - ch * 1.58f))
            drawCircle(rightCol.copy(alpha = 0.45f), radius = 34f * s, center = Offset(x + 16f * s, y - ch * 1.58f))
            // Siren reflection spilled across asphalt
            drawOval(leftCol.copy(alpha = 0.22f), Offset(x - cw * 0.65f, y - 16f * s), Size(cw * 0.68f, 32f * s))
            drawOval(rightCol.copy(alpha = 0.22f), Offset(x - cw * 0.03f, y - 16f * s), Size(cw * 0.68f, 32f * s))
        }
        HazardType.POTHOLE -> {
            // Large crumbling asphalt crater with gravel rim
            drawOval(Color(0xFF475569), Offset(x - 62f * s, y - 19f * s), Size(124f * s, 38f * s))
            drawOval(Color(0xFF0B0F17), Offset(x - 56f * s, y - 16f * s), Size(112f * s, 32f * s))
            drawOval(Color(0xFF64748B), Offset(x - 56f * s, y - 16f * s), Size(112f * s, 32f * s), style = Stroke(width = 4f * s))
            drawOval(Color(0xFF020617), Offset(x - 36f * s, y - 10f * s), Size(72f * s, 20f * s))
            // Scattered debris pebbles
            drawCircle(Color(0xFF94A3B8), 3.8f * s, Offset(x - 66f * s, y + 6f * s))
            drawCircle(Color(0xFF64748B), 3.2f * s, Offset(x + 62f * s, y - 4f * s))
            drawCircle(Color(0xFF94A3B8), 2.8f * s, Offset(x + 48f * s, y + 14f * s))
        }
        HazardType.CRACK -> {
            val main = Path().apply {
                moveTo(x - 76f * s, y + 2f * s)
                lineTo(x - 28f * s, y - 11f * s)
                lineTo(x + 12f * s, y + 8f * s)
                lineTo(x + 68f * s, y - 6f * s)
            }
            drawPath(main, Color(0xFF090D14), style = Stroke(width = 6.5f * s, cap = StrokeCap.Round))
            // Branching fissure
            drawLine(Color(0xFF090D14), Offset(x - 28f * s, y - 11f * s), Offset(x - 42f * s, y - 24f * s), 3.5f * s)
            drawLine(Color(0xFF090D14), Offset(x + 12f * s, y + 8f * s), Offset(x + 26f * s, y + 20f * s), 3.5f * s)
        }
        HazardType.SHEEP_CROSSING -> {
            // MUCH LARGER fluffy Iranian sheep flock!
            for (k in -1..1) {
                val sx = x + k * 54f * s
                val hop = sin(scrollZ * 26f + k * 1.4f) * 5.5f * s
                // Soft contact shadow
                drawOval(Color(0x66000000), Offset(sx - 30f * s, y - 8f * s), Size(60f * s, 16f * s))
                // 4 sturdy hooves/legs
                for (lx in listOf(-18f, -8f, 8f, 18f)) {
                    drawLine(Color(0xFF27272A), Offset(sx + lx * s, y + 2f * s), Offset(sx + lx * s, y - 22f * s + hop), 5.5f * s, cap = StrokeCap.Round)
                }
                // Fluffy multi-puff wool fleece
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE7E5E4), Color(0xFFA8A29E))),
                    topLeft = Offset(sx - 34f * s, y - 60f * s + hop),
                    size = Size(68f * s, 44f * s)
                )
                drawCircle(Color(0xFFFFFFFF), 15f * s, Offset(sx - 16f * s, y - 50f * s + hop))
                drawCircle(Color(0xFFFFFFFF), 17f * s, Offset(sx + 2f * s, y - 54f * s + hop))
                drawCircle(Color(0xFFF5F5F4), 14f * s, Offset(sx + 18f * s, y - 48f * s + hop))
                // Fluffy tail
                val dir = if (hazard.moveDir >= 0) 1f else -1f
                drawCircle(Color(0xFFF5F5F4), 8f * s, Offset(sx - dir * 32f * s, y - 40f * s + hop))
                // Head, drooping ear & cute bright eye
                val headX = sx + dir * 30f * s
                val headY = y - 48f * s + hop
                drawOval(Color(0xFF18181B), Offset(headX - 15f * s, headY - 13f * s), Size(30f * s, 26f * s))
                drawOval(Color(0xFF27272A), Offset(headX - dir * 14f * s, headY - 2f * s), Size(14f * s, 8f * s))
                drawCircle(Color.White, 3.2f * s, Offset(headX + dir * 5f * s, headY - 4f * s))
                drawCircle(Color.Black, 1.8f * s, Offset(headX + dir * 6f * s, headY - 4f * s))
            }
        }
        HazardType.AI_TRACTOR -> {
            val tw = 116f * s
            val th = 118f * s
            drawOval(Color(0x88000000), Offset(x - tw * 0.58f, y - 12f * s), Size(tw * 1.16f, 26f * s))
            // Tall exhaust pipe with smoke puff
            drawRect(Color(0xFF334155), Offset(x + tw * 0.24f, y - th * 1.38f), Size(8f * s, th * 0.56f))
            val ph = (scrollZ * 6f) % 1f
            drawCircle(Color(0x66CBD5E1), (8f + ph * 12f) * s, Offset(x + tw * 0.28f, y - th * 1.42f - ph * 22f * s))
            // Giant deep-treaded rear tires with mudguards
            for (side in listOf(-1f, 1f)) {
                val wx = x + side * tw * 0.46f
                drawCircle(Color(0xFF0F172A), 31f * s, Offset(wx, y - 31f * s))
                drawCircle(Color(0xFF334155), 24f * s, Offset(wx, y - 31f * s), style = Stroke(width = 5.5f * s))
                drawCircle(Color(0xFFFACC15), 12f * s, Offset(wx, y - 31f * s))
                drawCircle(Color(0xFF78350F), 5f * s, Offset(wx, y - 31f * s))
                // Curved green rear fender arc
                drawArc(Color(0xFF15803D), 200f, 140f, false, Offset(wx - 34f * s, y - 66f * s), Size(68f * s, 68f * s), style = Stroke(width = 7f * s))
            }
            // Tractor engine hood & rear axle block
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A), Color(0xFF14532D))),
                topLeft = Offset(x - tw * 0.36f, y - th * 0.85f),
                size = Size(tw * 0.72f, th * 0.62f),
                cornerRadius = CornerRadius(12f * s, 12f * s)
            )
            // Hydraulic 3-point hitch bar
            drawLine(Color(0xFF1E293B), Offset(x - tw * 0.28f, y - 24f * s), Offset(x + tw * 0.28f, y - 24f * s), 7f * s)
            drawLine(Color(0xFF475569), Offset(x - tw * 0.16f, y - 42f * s), Offset(x - tw * 0.22f, y - 20f * s), 4f * s)
            drawLine(Color(0xFF475569), Offset(x + tw * 0.16f, y - 42f * s), Offset(x + tw * 0.22f, y - 20f * s), 4f * s)
            // Orange SMV Slow Moving Vehicle reflective triangle
            val smv = Path().apply {
                moveTo(x, y - th * 0.74f)
                lineTo(x - 16f * s, y - th * 0.48f)
                lineTo(x + 16f * s, y - th * 0.48f)
                close()
            }
            drawPath(smv, Color(0xFFEA580C))
            drawPath(smv, Color(0xFFDC2626), style = Stroke(width = 3.5f * s))
            // Roll cage cab
            drawRect(Color(0xFF1F2937), Offset(x - tw * 0.30f, y - th * 1.20f), Size(tw * 0.60f, th * 0.36f), style = Stroke(width = 6f * s))
            drawRect(Color(0xFF16A34A), Offset(x - tw * 0.34f, y - th * 1.24f), Size(tw * 0.68f, 10f * s))
        }
        HazardType.AI_TRUCK -> drawRearPlayerTruck(
            centerX = x,
            groundY = y,
            scale = s * 0.96f,
            bodyColor = Color(0xFF0284C7),
            accentColor = Color(0xFF0369A1),
            cargoCategory = CargoCategory.CEMENT,
            headlightsOn = nightAlpha > 0.35f,
            brakeActive = false,
            tiltDeg = 0f,
            bumpY = 0f,
            wheelSpin = scrollZ * 9f,
            wetRoad = wetRoad
        )
        HazardType.AI_PAYKAN, HazardType.AI_PRIDE -> {
            val palette = listOf(Color(0xFFE5E7EB), Color(0xFFDC2626), Color(0xFF2563EB), Color(0xFFF59E0B))
            val c = palette[hazard.colorVariant % palette.size]
            val cLit = lerp(c, Color.White, 0.36f)
            val cDark = lerp(c, Color.Black, 0.40f)
            val cw = 122f * s
            val ch = 68f * s
            // Soft wide ambient shadow
            drawOval(
                brush = Brush.radialGradient(listOf(Color(0xAA000000), Color.Transparent), Offset(x, y + 2f * s), cw * 0.68f),
                topLeft = Offset(x - cw * 0.60f, y - 12f * s),
                size = Size(cw * 1.20f, 26f * s)
            )
            // Rear tires & exhaust tip
            drawRoundRect(Color(0xFF090D14), Offset(x - cw * 0.47f, y - 24f * s), Size(20f * s, 26f * s), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFF090D14), Offset(x + cw * 0.47f - 20f * s, y - 24f * s), Size(20f * s, 26f * s), CornerRadius(5f, 5f))
            drawCircle(Color(0xFF475569), 4.5f * s, Offset(x + cw * 0.28f, y - 10f * s))
            drawCircle(Color(0xFF020617), 3f * s, Offset(x + cw * 0.28f, y - 10f * s))
            // Sculpted trapezoidal cabin greenhouse (sloped C-pillars!)
            val greenhouse = Path().apply {
                moveTo(x - cw * 0.44f, y - ch * 0.90f)
                lineTo(x - cw * 0.33f, y - ch * 1.48f)
                quadraticTo(x, y - ch * 1.56f, x + cw * 0.33f, y - ch * 1.48f)
                lineTo(x + cw * 0.44f, y - ch * 0.90f)
                close()
            }
            drawPath(greenhouse, brush = Brush.verticalGradient(listOf(cLit, c, cDark)))
            // Roof whip antenna
            drawLine(Color(0xFF1E293B), Offset(x, y - ch * 1.52f), Offset(x + 4f * s, y - ch * 1.82f), 2f * s)
            // Recessed rear glass with defrost strips & sky sheen
            val rearGlass = Path().apply {
                moveTo(x - cw * 0.34f, y - ch * 0.96f)
                lineTo(x - cw * 0.26f, y - ch * 1.38f)
                lineTo(x + cw * 0.26f, y - ch * 1.38f)
                lineTo(x + cw * 0.34f, y - ch * 0.96f)
                close()
            }
            drawPath(rearGlass, brush = Brush.verticalGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0C4A6E), Color(0xFF0F172A))))
            drawLine(Color(0x55FFFFFF), Offset(x - cw * 0.22f, y - ch * 1.32f), Offset(x - cw * 0.08f, y - ch * 1.00f), 4f * s)
            // Side mirrors
            drawRoundRect(cDark, Offset(x - cw * 0.50f, y - ch * 1.12f), Size(14f * s, 9f * s), CornerRadius(3f, 3f))
            drawRoundRect(cDark, Offset(x + cw * 0.50f - 14f * s, y - ch * 1.12f), Size(14f * s, 9f * s), CornerRadius(3f, 3f))
            // Lower glossy metallic trunk & sculpted bumper
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(lerp(cLit, Color(0xFF1E293B), nightAlpha * 0.45f), lerp(c, Color(0xFF111827), nightAlpha * 0.45f), lerp(cDark, Color(0xFF020617), nightAlpha * 0.45f))),
                topLeft = Offset(x - cw * 0.5f, y - ch * 0.96f),
                size = Size(cw, ch * 0.70f),
                cornerRadius = CornerRadius(12f * s, 12f * s)
            )
            // Glossy clearcoat trunk highlight strip + chrome badge bar
            drawRoundRect(Color(0x55FFFFFF), Offset(x - cw * 0.44f, y - ch * 0.92f), Size(cw * 0.88f, 6f * s), CornerRadius(3f, 3f))
            drawLine(Color(0xFFE2E8F0), Offset(x - cw * 0.20f, y - ch * 0.72f), Offset(x + cw * 0.20f, y - ch * 0.72f), 2.5f * s)
            // Molded dark lower bumper diffuser
            drawRoundRect(Color(0xFF1E293B), Offset(x - cw * 0.49f, y - ch * 0.36f), Size(cw * 0.98f, ch * 0.22f), CornerRadius(6f * s, 6f * s))
            // Multi-chamber glowing LED tail lights + road reflection glow at night
            for (side in listOf(-1f, 1f)) {
                val lx = if (side < 0) x - cw * 0.46f else x + cw * 0.46f - 28f * s
                if (nightAlpha > 0.25f) {
                    drawCircle(Color(0x44FF3B30), radius = 26f * s, center = Offset(lx + 14f * s, y - ch * 0.72f))
                }
                drawRoundRect(Color(0xFF090D14), Offset(lx - 1.5f * s, y - ch * 0.80f), Size(31f * s, 13f * s), CornerRadius(3f, 3f))
                drawRoundRect(Color(0xFFFF3B30), Offset(lx, y - ch * 0.78f), Size(18f * s, 9f * s), CornerRadius(2.5f, 2.5f))
                drawRoundRect(Color(0xFFF59E0B), Offset(lx + 19f * s, y - ch * 0.78f), Size(5f * s, 9f * s), CornerRadius(2f, 2f))
                drawRoundRect(Color(0xFFF1F5F9), Offset(lx + 24f * s, y - ch * 0.78f), Size(4f * s, 9f * s), CornerRadius(1.5f, 1.5f))
            }
            // Iranian white license plate
            drawRect(Color.White, Offset(x - 20f * s, y - ch * 0.64f), Size(40f * s, 11f * s))
            drawRect(Color(0xFF1D4ED8), Offset(x - 20f * s, y - ch * 0.64f), Size(6f * s, 11f * s))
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
    elapsedSec: Float,
    wipersActive: Boolean,
    nightAlpha: Float,
    turnSignal: Int,
    blinkOn: Boolean
) {
    val w = size.width
    val h = size.height
    val dashY = h * 0.73f + bumpOffset * 0.7f

    // Subtle windshield glass reflection glare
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

    // Animated twin heavy-duty truck windshield wipers during rain or snow
    if (wipersActive) {
        val sweep = sin(elapsedSec * 4.4f) * 0.58f
        for (pivotFrac in listOf(0.26f, 0.70f)) {
            val pivot = Offset(w * pivotFrac, dashY + 4f)
            val wiperLen = w * 0.28f
            val angle = -1.35f + sweep
            val tip = Offset(
                pivot.x + cos(angle) * wiperLen,
                pivot.y + sin(angle) * wiperLen
            )
            drawLine(Color(0xFF0B0F17), pivot, tip, strokeWidth = 8f, cap = StrokeCap.Round)
            drawLine(Color(0xFF475569), Offset(pivot.x + cos(angle) * wiperLen * 0.35f, pivot.y + sin(angle) * wiperLen * 0.35f), tip, strokeWidth = 4f, cap = StrokeCap.Round)
        }
    }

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
        brush = Brush.verticalGradient(listOf(Color(0xFF2B3748), Color(0xFF111827), Color(0xFF070B12))),
        topLeft = Offset(0f, dashY),
        size = Size(w, h - dashY),
        cornerRadius = CornerRadius(34f, 34f)
    )
    // Stitched leather rim highlight across dashboard brow
    drawLine(Color(0x44FFFFFF), Offset(w * 0.06f, dashY + 2f), Offset(w * 0.94f, dashY + 2f), strokeWidth = 1.6f)
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C), Color(0xFF7F1D1D))),
        topLeft = Offset(w * 0.08f, dashY + 4f),
        size = Size(w * 0.84f, 16f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawLine(Color(0xFFFACC15), Offset(w * 0.09f, dashY + 20f), Offset(w * 0.91f, dashY + 20f), strokeWidth = 2.5f)

    // Brushed chrome dashboard air vents on left and right
    for (vx in listOf(w * 0.12f, w * 0.80f)) {
        drawRoundRect(Color(0xFF0B0F17), Offset(vx, dashY + 38f), Size(w * 0.08f, 34f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xFF94A3B8), Offset(vx, dashY + 38f), Size(w * 0.08f, 34f), CornerRadius(6f, 6f), style = Stroke(width = 1.8f))
        for (slat in 1..3) {
            val sy = dashY + 38f + slat * 8.5f
            drawLine(Color(0xFF475569), Offset(vx + 4f, sy), Offset(vx + w * 0.08f - 4f, sy), strokeWidth = 2f)
        }
    }

    val gaugeGlow = if (headlightsOn) Color(0xFF22D3EE) else Color(0xFF94A3B8)
    val speedRatio = (abs(speedKmh) / 130f).coerceIn(0f, 1f)
    drawCabinGauge(Offset(w * 0.34f, dashY + 62f), 30f, speedRatio, gaugeGlow, Color(0xFFFACC15))
    drawCabinGauge(Offset(w * 0.66f, dashY + 62f), 30f, rpmRatio, gaugeGlow, Color(0xFFEF4444))
    // Center illuminated digital accent bar
    drawRoundRect(Color(0xFF0B1220), Offset(w * 0.43f, dashY + 60f), Size(w * 0.14f, 16f), CornerRadius(4f, 4f))
    drawRoundRect(gaugeGlow.copy(alpha = 0.72f), Offset(w * 0.44f, dashY + 65f), Size(w * 0.12f * speedRatio.coerceAtLeast(0.08f), 6f), CornerRadius(3f, 3f))

    val leftActive = (turnSignal == -1 || turnSignal == 2) && blinkOn
    val rightActive = (turnSignal == 1 || turnSignal == 2) && blinkOn
    drawCircle(if (leftActive) Color(0xFF22C55E) else Color(0xFF1F2937), radius = 9f, center = Offset(w * 0.45f, dashY + 46f))
    drawCircle(if (rightActive) Color(0xFF22C55E) else Color(0xFF1F2937), radius = 9f, center = Offset(w * 0.55f, dashY + 46f))

    val wc = Offset(w * 0.50f, dashY + h * 0.135f)
    val wr = w * 0.19f
    drawRealisticTruckWheel(center = wc, radius = wr, steerAngle = steerAngle, ambientBacking = false)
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
