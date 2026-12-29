package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BillingTransactionEntity
import com.example.data.local.ControlMode
import com.example.data.local.GameSettings
import com.example.data.local.GraphicsQuality
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.game.model.CharacterId
import com.example.game.model.CoinPackage
import com.example.game.model.GameCatalog
import com.example.ui.components.DialogueBubbleCard
import com.example.ui.components.NaserPrimaryButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.formatToman
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BenzAmber
import com.example.ui.theme.BenzAmberDark
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmCreamCard

@Composable
fun DailyMissionsScreen(
    profile: PlayerProfileEntity,
    missions: List<MissionProgressEntity>,
    onClaimDailyBonus: () -> Unit,
    onClaimMission: (String) -> Unit,
    onOpenCoinStore: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val todayKey = System.currentTimeMillis() / 86_400_000L
    val bonusAvailable = profile.lastDailyBonusDay != todayKey

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(
            title = "مأموریت‌های روزانه",
            coins = profile.coins,
            onBack = onBack,
            onCoinsClick = onOpenCoinStore
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = LapisNavy,
                    border = BorderStroke(2.dp, SaffronGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = SaffronGold, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("پاداش حضور روزانه", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                Text("زنجیره فعلی: ${profile.dailyStreak.toPersianDigits()} روز متوالی", style = MaterialTheme.typography.labelMedium, color = SaffronGold)
                            }
                        }
                        NaserPrimaryButton(
                            text = if (bonusAvailable) "دریافت پاداش امروز" else "پاداش امروز دریافت شد",
                            enabled = bonusAvailable,
                            containerColor = if (bonusAvailable) BenzAmberDark else Color.Gray,
                            onClick = onClaimDailyBonus,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            items(GameCatalog.dailyMissions, key = { it.id }) { spec ->
                val state = missions.firstOrNull { it.missionId == spec.id }
                val progress = if (state?.dayKey == todayKey) state.progress else 0
                val claimed = if (state?.dayKey == todayKey) state.claimed else false
                val ready = progress >= spec.target && !claimed

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = WarmCreamCard,
                    border = BorderStroke(1.5.dp, if (ready) SuccessGreen else Color(0xFFD5B88E)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(spec.titleFa, style = MaterialTheme.typography.titleSmall, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                Text(spec.descriptionFa, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5C4B38))
                            }
                            Text("+${spec.rewardCoins.toPersianDigits()} سکه", style = MaterialTheme.typography.labelLarge, color = BenzAmberDark, fontWeight = FontWeight.ExtraBold)
                        }
                        LinearProgressIndicator(
                            progress = { (progress.toFloat() / spec.target).coerceIn(0f, 1f) },
                            color = if (claimed || ready) SuccessGreen else PersianTurquoise,
                            trackColor = Color(0xFFE5D5B7),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("${progress.toPersianDigits()} از ${spec.target.toPersianDigits()}", style = MaterialTheme.typography.labelMedium, color = LapisNavy)
                            if (claimed) {
                                Text("دریافت شده ✓", style = MaterialTheme.typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            } else if (ready) {
                                NaserPrimaryButton(text = "دریافت جایزه", containerColor = SuccessGreen, onClick = { onClaimMission(spec.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CoinStoreScreen(
    profile: PlayerProfileEntity,
    transactions: List<BillingTransactionEntity>,
    isProcessing: Boolean,
    simulateError: Boolean,
    onToggleSimulateError: (Boolean) -> Unit,
    onPurchasePack: (CoinPackage) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(
            title = "فروشگاه سکه",
            coins = profile.coins,
            onBack = onBack,
            onCoinsClick = {}
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PersianTurquoise.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, PersianTurquoise),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = PersianTurquoise)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("حالت آزمایشی پرداخت (سازگار با کافه‌بازار)", style = MaterialTheme.typography.titleSmall, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                        }
                        Text(
                            "به دلیل محدودیت انتشار پرداخت درون‌برنامه‌ای ثالث در Google Play، این فروشگاه با سیستم اعتبارسنجی امضای SHA-256 و ثبت کامل تراکنش در پایگاه داده به‌صورت آزمایشی (Sandbox) فعال است.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF334155)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("شبیه‌سازی خطای شبکه برای تست مدیریت خطا", style = MaterialTheme.typography.labelMedium, color = LapisNavy)
                            Switch(checked = simulateError, onCheckedChange = onToggleSimulateError)
                        }
                    }
                }
            }

            if (isProcessing) {
                item {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        CircularProgressIndicator(color = PersianTurquoise, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("در حال اعتبارسنجی تراکنش...", style = MaterialTheme.typography.titleSmall, color = LapisNavy)
                    }
                }
            }

            items(GameCatalog.coinPackages, key = { it.productId }) { pack ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = WarmCreamCard,
                    border = BorderStroke(
                        if (pack.popular || pack.bestValue) 2.2.dp else 1.2.dp,
                        if (pack.bestValue) SaffronGold else if (pack.popular) PersianTurquoise else Color(0xFFD5B88E)
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(pack.titleFa, style = MaterialTheme.typography.titleMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                if (pack.popular) {
                                    Surface(shape = RoundedCornerShape(50), color = PersianTurquoise) {
                                        Text("محبوب", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                                if (pack.bestValue) {
                                    Surface(shape = RoundedCornerShape(50), color = BenzAmberDark) {
                                        Text("به‌صرفه", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = BenzAmber, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (pack.bonusCoins > 0) "${pack.coins.toPersianDigits()} + ${pack.bonusCoins.toPersianDigits()} هدیه" else "${pack.coins.toPersianDigits()} سکه",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PersianTurquoise,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        NaserPrimaryButton(
                            text = formatToman(pack.priceToman),
                            enabled = !isProcessing,
                            containerColor = BenzAmberDark,
                            onClick = { onPurchasePack(pack) }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("دفتر ثبت و اعتبارسنجی تراکنش‌ها", style = MaterialTheme.typography.titleMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
            }

            if (transactions.isEmpty()) {
                item {
                    Text("هنوز تراکنشی ثبت نشده است.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF78716C))
                }
            } else {
                items(transactions, key = { it.transactionId }) { tx ->
                    val ok = tx.status == "COMPLETED"
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (ok) Color(0xFFEBF9F0) else Color(0xFFFEECEC),
                        border = BorderStroke(1.dp, if (ok) SuccessGreen.copy(alpha = 0.5f) else DangerRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (ok) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline, contentDescription = null, tint = if (ok) SuccessGreen else DangerRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${tx.packTitle} (${tx.transactionId})", style = MaterialTheme.typography.labelLarge, color = LapisNavy, fontWeight = FontWeight.Bold)
                                }
                                Text(if (ok) "+${tx.coinsGranted.toPersianDigits()}" else "ناموفق", color = if (ok) SuccessGreen else DangerRed, fontWeight = FontWeight.ExtraBold)
                            }
                            Text(tx.message, style = MaterialTheme.typography.labelSmall, color = Color(0xFF475569))
                            Text("امضای دیجیتال: ${tx.verificationSignature}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    profile: PlayerProfileEntity,
    settings: GameSettings,
    onMusicEnabled: (Boolean) -> Unit,
    onMusicVolume: (Float) -> Unit,
    onSelectTrack: (Int) -> Unit,
    onSfxEnabled: (Boolean) -> Unit,
    onHapticsEnabled: (Boolean) -> Unit,
    onGraphicsQuality: (GraphicsQuality) -> Unit,
    onControlMode: (ControlMode) -> Unit,
    onSteeringSensitivity: (Float) -> Unit,
    onDayNightSpeed: (Float) -> Unit,
    onResetProgress: () -> Unit,
    onOpenCoinStore: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(
            title = "تنظیمات بازی",
            coins = profile.coins,
            onBack = onBack,
            onCoinsClick = onOpenCoinStore
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                DialogueBubbleCard(
                    speaker = CharacterId.NASER,
                    text = "آهنگ شاد جاده رو بذار رو ولوم آخر و کیفیت رو هم با گوشیت تنظیم کن که مثل کره اجرا بشه!"
                )
            }

            item {
                SettingsCard("کیفیت گرافیک و بهینه‌سازی") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        GraphicsQuality.entries.forEach { q ->
                            FilterChip(
                                selected = settings.graphicsQuality == q,
                                onClick = { onGraphicsQuality(q) },
                                label = { Text(q.labelFa, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PersianTurquoise, selectedLabelColor = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Text("در حالت اقتصادی، ذرات گردوغبار و تعداد اشیاء جاده برای گوشی‌های میان‌رده و اقتصادی محدود می‌شود.", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B5B4B))
                }
            }

            item {
                SettingsCard("موسیقی جاده و صدا") {
                    ToggleRow("موسیقی پس‌زمینه ایرانی", settings.musicEnabled, onMusicEnabled)
                    if (settings.musicEnabled) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            FilterChip(
                                selected = settings.selectedTrack == 0,
                                onClick = { onSelectTrack(0) },
                                leadingIcon = { Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("آهنگ ۱: شتاب") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = settings.selectedTrack == 1,
                                onClick = { onSelectTrack(1) },
                                leadingIcon = { Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("آهنگ ۲: شادی") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text("صدای موسیقی: ${(settings.musicVolume * 100).toInt().toPersianDigits()}٪", style = MaterialTheme.typography.labelMedium, color = LapisNavy)
                        Slider(value = settings.musicVolume, onValueChange = onMusicVolume, valueRange = 0f..1f)
                    }
                    ToggleRow("افکت صوتی بوق و برخورد", settings.sfxEnabled, onSfxEnabled)
                    ToggleRow("لرزش در تصادفات", settings.hapticsEnabled, onHapticsEnabled)
                }
            }

            item {
                SettingsCard("کنترل رانندگی و چرخه شب و روز") {
                    Text("نحوه کنترل فرمان", style = MaterialTheme.typography.labelMedium, color = LapisNavy, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        ControlMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.controlMode == mode,
                                onClick = { onControlMode(mode) },
                                label = {
                                    Text(
                                        text = mode.labelFa,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PersianTurquoise,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_control_${mode.name.lowercase()}")
                            )
                        }
                    }
                    Text("حساسیت فرمان: ${(settings.steeringSensitivity * 100).toInt().toPersianDigits()}٪", style = MaterialTheme.typography.labelMedium, color = LapisNavy)
                    Slider(value = settings.steeringSensitivity, onValueChange = onSteeringSensitivity, valueRange = 0.6f..1.6f)
                    Text("سرعت تغییر شب و روز: ${settings.dayNightSpeed.toString().take(3).toPersianDigits()}x", style = MaterialTheme.typography.labelMedium, color = LapisNavy)
                    Slider(value = settings.dayNightSpeed, onValueChange = onDayNightSpeed, valueRange = 0.25f..3.0f)
                }
            }

            item {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    border = BorderStroke(1.5.dp, DangerRed),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = DangerRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("بازنشانی کامل پیشرفت بازی", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی بازی", fontWeight = FontWeight.ExtraBold) },
            text = { Text("تمام سکه‌ها، کامیون‌ها و مراحل داستانی به حالت اولیه باز می‌گردند. آیا مطمئن هستید؟") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetProgress()
                }) {
                    Text("بله، بازنشانی شود", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.2.dp, Color(0xFFD5B88E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = LapisNavy)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
