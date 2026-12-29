package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.audio.RahmanExchange
import com.example.game.model.CargoContract
import com.example.game.model.CharacterId
import com.example.game.model.GameCatalog
import com.example.game.ui.CharacterAvatar
import com.example.ui.theme.BenzAmber
import com.example.ui.theme.BenzAmberDark
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessGreen

@Composable
fun RahmanNaserDialoguePanel(
    exchange: RahmanExchange,
    naserSpeaking: Boolean,
    onReplay: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val rahmanBorder by animateColorAsState(
        targetValue = if (!naserSpeaking) BenzAmber else Color(0xFFD6C7B2),
        label = "rahman_border"
    )
    val naserBorder by animateColorAsState(
        targetValue = if (naserSpeaking) PersianTurquoise else Color(0xFFD6C7B2),
        label = "naser_border"
    )
    val rahmanBg by animateColorAsState(
        targetValue = if (!naserSpeaking) Color(0xFFFFF3DC) else Color(0xFFF7F2EA),
        label = "rahman_bg"
    )
    val naserBg by animateColorAsState(
        targetValue = if (naserSpeaking) Color(0xFFE0F7F6) else Color(0xFFF7F2EA),
        label = "naser_bg"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Rahman (Cargo Boss) Speech Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = rahmanBg,
            border = BorderStroke(if (!naserSpeaking) 2.5.dp else 1.2.dp, rahmanBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(10.dp)
            ) {
                CharacterAvatar(
                    characterId = CharacterId.CARGO_BOSS,
                    size = 62.dp,
                    borderColor = rahmanBorder
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "رحمان • صاحب باربری",
                            style = MaterialTheme.typography.labelLarge,
                            color = BenzAmberDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (!naserSpeaking) {
                            SpeakingPill("در حال صحبت", BenzAmberDark)
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = exchange.rahmanLine.textFa,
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
                            SpeakingPill("در حال پاسخ", PersianTurquoise)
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
                        modifier = Modifier.testTag("btn_replay_rahman_voice")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = "پخش دوباره گفتگو",
                            tint = PersianTurquoise
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeakingPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun RahmanCargoOfferOverlay(
    cargo: CargoContract,
    exchange: RahmanExchange,
    naserSpeaking: Boolean,
    onReplay: () -> Unit,
    onConfirmStart: () -> Unit,
    onDismiss: () -> Unit
) {
    val fromCity = GameCatalog.cityById(cargo.fromCityId).nameFa
    val toCity = GameCatalog.cityById(cargo.toCityId).nameFa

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
                    text = "پیشنهاد بار از طرف رحمان",
                    style = MaterialTheme.typography.titleLarge,
                    color = LapisNavy,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${cargo.titleFa} • $fromCity ← $toCity (${cargo.payoutCoins.toPersianDigits()} سکه)",
                    style = MaterialTheme.typography.labelLarge,
                    color = PersianTurquoise,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                RahmanNaserDialoguePanel(
                    exchange = exchange,
                    naserSpeaking = naserSpeaking,
                    onReplay = onReplay
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_cancel_rahman_offer")
                    ) {
                        Text("انصراف", color = LapisNavy, fontWeight = FontWeight.Bold)
                    }
                    NaserPrimaryButton(
                        text = "قبول بار و حرکت!",
                        icon = Icons.Filled.LocalShipping,
                        containerColor = SuccessGreen,
                        onClick = onConfirmStart,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_confirm_rahman_offer")
                    )
                }
            }
        }
    }
}
