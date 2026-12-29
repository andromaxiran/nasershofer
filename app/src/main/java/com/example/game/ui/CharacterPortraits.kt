package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.model.CharacterId

@Composable
fun CharacterAvatar(
    characterId: CharacterId,
    size: Dp = 64.dp,
    borderColor: Color = Color(0xFFF59E0B),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFFFF4E0))
            .border(3.dp, borderColor, CircleShape)
    ) {
        when (characterId) {
            CharacterId.NASER -> {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_naser_shofer) else null
                AsyncImage(
                    model = R.drawable.img_naser_shofer,
                    contentDescription = characterId.displayName,
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            CharacterId.CARGO_BOSS -> {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_cargo_boss) else null
                AsyncImage(
                    model = R.drawable.img_cargo_boss,
                    contentDescription = characterId.displayName,
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            CharacterId.MECHANIC -> {
                val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_mechanic) else null
                AsyncImage(
                    model = R.drawable.img_mechanic,
                    contentDescription = characterId.displayName,
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                CartoonCharacterCanvas(characterId = characterId, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

/**
 * Stylized 2D cartoon Iranian portraits for Mechanic, Customer, Driver, Shepherd, and Shopkeeper.
 */
@Composable
private fun CartoonCharacterCanvas(
    characterId: CharacterId,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Warm cream background
        drawRect(Color(0xFFFFF4E0))

        val shirtColor = when (characterId) {
            CharacterId.MECHANIC -> Color(0xFF1D4ED8)
            CharacterId.SHEPHERD -> Color(0xFF92400E)
            CharacterId.SHOPKEEPER -> Color(0xFF15803D)
            CharacterId.TRUCK_DRIVER -> Color(0xFF0E7C7B)
            CharacterId.CUSTOMER -> Color(0xFF7C3AED)
            else -> Color(0xFF0E7C7B)
        }
        val capColor = when (characterId) {
            CharacterId.MECHANIC -> Color(0xFF1E3A8A)
            CharacterId.SHEPHERD -> Color(0xFF57534E)
            CharacterId.TRUCK_DRIVER -> Color(0xFF111827)
            else -> Color(0xFF3F3F46)
        }

        // Shoulders / torso
        drawRoundRect(
            color = shirtColor,
            topLeft = Offset(w * 0.16f, h * 0.66f),
            size = Size(w * 0.68f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.25f, w * 0.25f)
        )
        // Collar
        drawPath(
            Path().apply {
                moveTo(w * 0.36f, h * 0.66f)
                lineTo(w * 0.50f, h * 0.80f)
                lineTo(w * 0.64f, h * 0.66f)
                close()
            },
            color = Color(0xFFFFFBEB)
        )

        // Head
        drawCircle(
            color = Color(0xFFE6AC7A),
            radius = w * 0.24f,
            center = Offset(w * 0.50f, h * 0.45f)
        )
        drawCircle(
            color = Color(0xFF422006),
            radius = w * 0.24f,
            center = Offset(w * 0.50f, h * 0.45f),
            style = Stroke(width = 3f)
        )

        // Hair / Cap / Headwear
        when (characterId) {
            CharacterId.MECHANIC, CharacterId.TRUCK_DRIVER -> {
                drawArc(
                    color = capColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.24f, h * 0.17f),
                    size = Size(w * 0.52f, h * 0.34f)
                )
                drawRoundRect(
                    color = capColor,
                    topLeft = Offset(w * 0.22f, h * 0.31f),
                    size = Size(w * 0.58f, h * 0.08f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
            CharacterId.SHEPHERD -> {
                drawRoundRect(
                    color = capColor,
                    topLeft = Offset(w * 0.25f, h * 0.18f),
                    size = Size(w * 0.50f, h * 0.20f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
            }
            else -> {
                drawArc(
                    color = Color(0xFF27272A),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.26f, h * 0.19f),
                    size = Size(w * 0.48f, h * 0.28f)
                )
            }
        }

        // Eyes
        drawCircle(Color(0xFF1F2937), radius = w * 0.032f, center = Offset(w * 0.41f, h * 0.44f))
        drawCircle(Color(0xFF1F2937), radius = w * 0.032f, center = Offset(w * 0.59f, h * 0.44f))
        // Eyebrows
        drawLine(Color(0xFF27272A), Offset(w * 0.35f, h * 0.38f), Offset(w * 0.46f, h * 0.39f), strokeWidth = 4f)
        drawLine(Color(0xFF27272A), Offset(w * 0.54f, h * 0.39f), Offset(w * 0.65f, h * 0.38f), strokeWidth = 4f)

        // Friendly Iranian Mustache
        if (characterId != CharacterId.CUSTOMER) {
            val stache = Path().apply {
                moveTo(w * 0.36f, h * 0.54f)
                quadraticTo(w * 0.44f, h * 0.49f, w * 0.50f, h * 0.53f)
                quadraticTo(w * 0.56f, h * 0.49f, w * 0.64f, h * 0.54f)
                quadraticTo(w * 0.56f, h * 0.58f, w * 0.50f, h * 0.55f)
                quadraticTo(w * 0.44f, h * 0.58f, w * 0.36f, h * 0.54f)
                close()
            }
            drawPath(stache, color = if (characterId == CharacterId.SHEPHERD) Color(0xFF71717A) else Color(0xFF18181B))
        }

        // Smile
        drawArc(
            color = Color(0xFF7C2D12),
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.42f, h * 0.52f),
            size = Size(w * 0.16f, h * 0.08f),
            style = Stroke(width = 3.5f)
        )

        // Signature prop badge (wrench for mechanic, crook for shepherd)
        if (characterId == CharacterId.MECHANIC) {
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(w * 0.72f, h * 0.85f),
                end = Offset(w * 0.84f, h * 0.64f),
                strokeWidth = 7f
            )
            drawCircle(color = Color(0xFFCBD5E1), radius = w * 0.06f, center = Offset(w * 0.85f, h * 0.62f))
        }
    }
}
