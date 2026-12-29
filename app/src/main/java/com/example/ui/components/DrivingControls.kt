package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BenzAmber
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import kotlin.math.abs

/**
 * Tactile Left/Right steering buttons with press-and-hold responsiveness.
 */
@Composable
fun SteeringButtonsControl(
    onSteerChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var leftHeld by remember { mutableStateOf(false) }
    var rightHeld by remember { mutableStateOf(false) }

    fun pushState(left: Boolean, right: Boolean) {
        leftHeld = left
        rightHeld = right
        val steer = when {
            left && !right -> -1f
            right && !left -> 1f
            else -> 0f
        }
        onSteerChange(steer)
    }

    // Always lay out Left button on the physical LEFT and Right button on the physical RIGHT even in Persian RTL
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
        ) {
            SteerArrowButton(
                isLeft = true,
                pressed = leftHeld,
                onPressedChange = { pushState(it, rightHeld) },
                testTag = "btn_steer_left"
            )
            SteerArrowButton(
                isLeft = false,
                pressed = rightHeld,
                onPressedChange = { pushState(leftHeld, it) },
                testTag = "btn_steer_right"
            )
        }
    }
}

@Composable
private fun SteerArrowButton(
    isLeft: Boolean,
    pressed: Boolean,
    onPressedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(2.dp, if (pressed) SaffronGold else Color(0xAAFFFFFF)),
        shadowElevation = if (pressed) 1.dp else 8.dp,
        modifier = Modifier
            .size(width = 68.dp, height = 74.dp)
            .semantics { contentDescription = if (isLeft) "فرمان به چپ" else "فرمان به راست" }
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    waitForUpOrCancellation()
                    onPressedChange(false)
                }
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.background(
                Brush.verticalGradient(
                    if (pressed) {
                        listOf(SaffronGold, BenzAmber)
                    } else {
                        listOf(Color(0xCC1E293B), Color(0xDD0B1928))
                    }
                )
            )
        ) {
            Icon(
                imageVector = if (isLeft) Icons.Filled.KeyboardArrowLeft else Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (pressed) Color(0xFF0F172A) else Color.White,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

/**
 * Real device motion-sensor tilt steering using fused rotation vector / gravity / accelerometer
 * with display-rotation remapping via LocalView.current.display?.rotation (safe API 24-37+).
 */
@Composable
fun GyroscopeSteeringEffect(
    enabled: Boolean,
    onSteerChange: (Float) -> Unit,
    onAvailabilityChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    DisposableEffect(enabled, context, view) {
        if (!enabled) {
            onSteerChange(0f)
            onDispose { }
        } else {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
                ?: sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
                ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

            if (sensorManager == null || sensor == null) {
                onAvailabilityChanged(false)
                onSteerChange(0f)
                onDispose { }
            } else {
                onAvailabilityChanged(true)
                val rotationMatrix = FloatArray(9)
                val remappedMatrix = FloatArray(9)
                val orientation = FloatArray(3)
                var smoothed = 0f

                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        val rotation = view.display?.rotation ?: Surface.ROTATION_0
                        val rawTilt = when (event.sensor.type) {
                            Sensor.TYPE_ROTATION_VECTOR -> {
                                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                                val (axisX, axisY) = when (rotation) {
                                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                                }
                                SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                                SensorManager.getOrientation(remappedMatrix, orientation)
                                // Roll in radians mapped comfortably (~0.52 rad ≈ 30° full lock)
                                (orientation[2] / 0.52f).coerceIn(-1f, 1f)
                            }
                            else -> {
                                // Gravity / Accelerometer axes in m/s² mapped by current screen rotation
                                val gx = event.values[0]
                                val gy = event.values[1]
                                val lateral = when (rotation) {
                                    Surface.ROTATION_90 -> gy
                                    Surface.ROTATION_180 -> gx
                                    Surface.ROTATION_270 -> -gy
                                    else -> -gx
                                }
                                (lateral / 5.2f).coerceIn(-1f, 1f)
                            }
                        }

                        // Small dead-zone keeps truck steady when holding phone upright
                        val deadZoned = if (abs(rawTilt) < 0.06f) 0f else rawTilt
                        smoothed = smoothed * 0.72f + deadZoned * 0.28f
                        onSteerChange(smoothed.coerceIn(-1f, 1f))
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }

                sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
                onDispose {
                    sensorManager.unregisterListener(listener)
                    onSteerChange(0f)
                }
            }
        }
    }
}

/**
 * Compact live tilt-gauge indicator shown in the bottom corner during Gyroscope steering mode.
 */
@Composable
fun GyroscopeTiltBadge(
    steerAngle: Float,
    sensorAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xCC09131F),
        border = BorderStroke(1.5.dp, if (sensorAvailable) PersianTurquoise else DangerRed),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ScreenRotation,
                    contentDescription = "کنترل با ژیروسکوپ",
                    tint = if (sensorAvailable) SaffronGold else DangerRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (sensorAvailable) "ژیروسکوپ فعال" else "سنسور یافت نشد",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
            if (sensorAvailable) {
                Spacer(modifier = Modifier.height(6.dp))
                Canvas(
                    modifier = Modifier
                        .width(104.dp)
                        .height(10.dp)
                ) {
                    val midX = size.width * 0.5f
                    drawRoundRect(
                        color = Color(0x44FFFFFF),
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = CornerRadius(size.height * 0.5f, size.height * 0.5f)
                    )
                    // Center tick
                    drawLine(
                        color = Color.White.copy(alpha = 0.7f),
                        start = Offset(midX, 0f),
                        end = Offset(midX, size.height),
                        strokeWidth = 2f
                    )
                    // Live tilt bubble
                    val clamped = steerAngle.coerceIn(-1f, 1f)
                    val dotX = midX + clamped * (size.width * 0.44f)
                    drawCircle(
                        color = if (abs(clamped) > 0.75f) SaffronGold else PersianTurquoise,
                        radius = size.height * 0.48f,
                        center = Offset(dotX, size.height * 0.5f)
                    )
                }
            }
        }
    }
}
