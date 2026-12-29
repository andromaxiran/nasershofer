package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.MechanicExchange
import com.example.game.model.CharacterId
import com.example.game.ui.CharacterAvatar
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessGreen

@Composable
fun MechanicNaserDialoguePanel(
    exchange: MechanicExchange,
    naserSpeaking: Boolean,
    onReplay: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val mechanicAccent = Color(0xFF1D4ED8)
    val mechanicBorder by animateColorAsState(
        targetValue = if (!naserSpeaking) mechanicAccent else Color(0xFFD6C7B2),
        label = "mechanic_border"
    )
    val naserBorder by animateColorAsState(
        targetValue = if (naserSpeaking) PersianTurquoise else Color(0xFFD6C7B2),
        label = "mechanic_naser_border"
    )
    val mechanicBg by animateColorAsState(
        targetValue = if (!naserSpeaking) Color(0xFFEFF6FF) else Color(0xFFF7F2EA),
        label = "mechanic_bg"
    )
    val naserBg by animateColorAsState(
        targetValue = if (naserSpeaking) Color(0xFFE0F7F6) else Color(0xFFF7F2EA),
        label = "mechanic_naser_bg"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Akbar (Mechanic) Speech Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = mechanicBg,
            border = BorderStroke(if (!naserSpeaking) 2.5.dp else 1.2.dp, mechanicBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(10.dp)
            ) {
                CharacterAvatar(
                    characterId = CharacterId.MECHANIC,
                    size = 62.dp,
                    borderColor = mechanicBorder
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "اکبر • مکانیک گاراژ",
                            style = MaterialTheme.typography.labelLarge,
                            color = mechanicAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (!naserSpeaking) {
                            Surface(shape = RoundedCornerShape(50), color = mechanicAccent) {
                                Text(
                                    text = "در حال صحبت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = exchange.mechanicLine.textFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LapisNavy,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Naser Shofer Reply Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = naserBg,
            border = BorderStroke(if (naserSpeaking) 2.5.dp else 1.2.dp, naserBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(10.dp)
            ) {
                CharacterAvatar(
                    characterId = CharacterId.NASER,
                    size = 56.dp,
                    borderColor = naserBorder
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ناصر شوفر",
                            style = MaterialTheme.typography.labelLarge,
                            color = PersianTurquoise,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (naserSpeaking) {
                            Surface(shape = RoundedCornerShape(50), color = PersianTurquoise) {
                                Text(
                                    text = "در حال پاسخ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = exchange.naserLine.textFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LapisNavy,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (onReplay != null) {
                    IconButton(
                        onClick = onReplay,
                        modifier = Modifier.testTag("btn_replay_mechanic_voice")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = "پخش دوباره گفتگو با مکانیک",
                            tint = PersianTurquoise
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MechanicRepairOverlay(
    exchange: MechanicExchange,
    naserSpeaking: Boolean,
    onReplay: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC20D1B2A))
            .padding(20.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFFFFFCF5),
            border = BorderStroke(2.5.dp, SaffronGold),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "تعمیرگاه اکبر مکانیک",
                    style = MaterialTheme.typography.titleLarge,
                    color = LapisNavy,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                MechanicNaserDialoguePanel(
                    exchange = exchange,
                    naserSpeaking = naserSpeaking,
                    onReplay = onReplay
                )

                NaserPrimaryButton(
                    text = "باشه، دمت گرم اکبر!",
                    icon = Icons.Filled.Build,
                    containerColor = SuccessGreen,
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_close_mechanic_overlay")
                )
            }
        }
    }
}
