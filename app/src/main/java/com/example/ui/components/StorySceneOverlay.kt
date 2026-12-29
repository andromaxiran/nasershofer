package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.model.CharacterId
import com.example.game.model.StoryStage
import com.example.ui.theme.BenzAmber
import com.example.ui.theme.BenzAmberDark
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.WarmCreamCard
import kotlin.math.sin

/**
 * Maps each Iranian story chapter to a rich 2D cartoon illustration.
 * Uses the optimized transparent WebP cutout of Naser's Khavar Benz (92 KB)
 * for signature road/truck chapters.
 */
fun storyIllustrationRes(stageNumber: Int): Int = when (stageNumber) {
    1 -> R.drawable.img_story_khavar_naser
    2 -> R.drawable.img_cargo_boss
    3 -> R.drawable.img_mechanic
    4 -> R.drawable.img_iran_highway
    5 -> R.drawable.img_story_khavar_naser
    6 -> R.drawable.img_garage_hero
    7 -> R.drawable.img_story_khavar_naser
    else -> R.drawable.img_story_khavar_naser
}

/**
 * Returns true when the drawable is a transparent cutout illustration that should be
 * composited with ContentScale.Fit over a stylized sunset/comic backdrop.
 */
fun isCutoutIllustration(resId: Int): Boolean = resId == R.drawable.img_story_khavar_naser

/**
 * Reusable animated 2D comic illustration banner with warm Iranian desert sunset glow,
 * subtle Ken Burns zoom / engine-idle bounce, and floating golden dust motes.
 */
@Composable
fun StoryIllustrationCard(
    imageRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    captionTitle: String? = null,
    captionSubtitle: String? = null
) {
    val transition = rememberInfiniteTransition(label = "story_card_motion")
    val bounce by transition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Reverse),
        label = "story_bounce"
    )
    val zoom by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Reverse),
        label = "story_zoom"
    )
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "story_shimmer"
    )

    val cutout = isCutoutIllustration(imageRes)
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0E1D2F),
        border = BorderStroke(2.dp, Brush.horizontalGradient(listOf(BenzAmber, SaffronGold, PersianTurquoise))),
        shadowElevation = 8.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0F2942),
                            Color(0xFFB45309),
                            Color(0xFFF59E0B),
                            Color(0xFF451A03)
                        )
                    )
                )
        ) {
            // Radial sunset halo + comic halftone energy rays behind cutout truck
            if (cutout) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.50f
                    val cy = size.height * 0.56f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xAAFDE68A), Color(0x44FB923C), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = size.width * 0.52f
                        ),
                        radius = size.width * 0.52f,
                        center = Offset(cx, cy)
                    )
                    // Subtle warm asphalt horizon band
                    drawRect(
                        color = Color(0x66111827),
                        topLeft = Offset(0f, size.height * 0.80f),
                        size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.20f)
                    )
                    // Golden dust motes
                    for (i in 0 until 10) {
                        val px = ((i * 53 + shimmer * 12f) % 100f) / 100f * size.width
                        val py = ((i * 37 + sin(shimmer + i) * 6f + 100f) % 100f) / 100f * size.height * 0.78f
                        drawCircle(
                            color = Color(0x88FEF3C7),
                            radius = 2f + (i % 3) * 1.4f,
                            center = Offset(px, py)
                        )
                    }
                }
            }

            AsyncImage(
                model = imageRes,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = if (cutout) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (cutout) 6.dp else 0.dp, vertical = if (cutout) 4.dp else 0.dp)
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationY = if (cutout) bounce else 0f
                    }
            )

            // Bottom gradient scrim when captions are shown
            if (captionTitle != null || captionSubtitle != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(84.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD0A1624))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    if (captionTitle != null) {
                        Text(
                            text = captionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = SaffronGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (captionSubtitle != null) {
                        Text(
                            text = captionSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }

            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xDD0D1B2A),
                    border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Filled.AutoStories,
                            contentDescription = null,
                            tint = SaffronGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-screen comic-style 2D illustrated story cutscene overlay shown when starting
 * a story stage or previewing a chapter. Tap "بزن بریم!" or press back to continue.
 */
@Composable
fun StorySceneOverlay(
    stage: StoryStage,
    buttonText: String = "بزن بریم!",
    onContinue: () -> Unit,
    onDismiss: () -> Unit = onContinue
) {
    BackHandler(onBack = onDismiss)
    val imageRes = storyIllustrationRes(stage.stageNumber)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD807111C))
            .clickable { onDismiss() }
            .padding(18.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = WarmCreamCard,
            border = BorderStroke(3.dp, Brush.horizontalGradient(listOf(BenzAmberDark, SaffronGold, PersianTurquoise))),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                // Header pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LapisNavy
                ) {
                    Text(
                        text = "قصه مصور • مرحله ${stage.stageNumber.toPersianDigits()}: ${stage.titleFa}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SaffronGold,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // 2D Comic Illustration Frame
                StoryIllustrationCard(
                    imageRes = imageRes,
                    contentDescription = stage.titleFa,
                    badgeText = "داستان مصور",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp)
                )

                // Speech bubble for the story character
                DialogueBubbleCard(
                    speaker = stage.speakerId,
                    text = stage.introDialogueFa
                )

                NaserPrimaryButton(
                    text = buttonText,
                    icon = Icons.Filled.PlayArrow,
                    containerColor = PersianTurquoise,
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_story_continue")
                )
            }
        }
    }
}
