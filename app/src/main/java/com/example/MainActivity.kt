package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.model.GameCatalog
import com.example.game.model.GameRoute
import com.example.ui.ActiveTripConfig
import com.example.ui.GameViewModel
import com.example.ui.components.FloatingGameToast
import com.example.ui.screens.CargoMarketScreen
import com.example.ui.screens.CoinStoreScreen
import com.example.ui.screens.DailyMissionsScreen
import com.example.ui.screens.DrivingScreen
import com.example.ui.screens.GarageUpgradeScreen
import com.example.ui.screens.IranMapScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoryScreen
import com.example.ui.theme.NaserShoferTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NaserShoferTheme {
                NaserShoferApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.musicManager.onForeground()
    }

    override fun onPause() {
        super.onPause()
        viewModel.musicManager.pause(fromBackground = true)
    }
}

@Composable
private fun NaserShoferApp(viewModel: GameViewModel) {
    val route by viewModel.currentRoute.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val trucks by viewModel.trucks.collectAsStateWithLifecycle()
    val deliveries by viewModel.deliveries.collectAsStateWithLifecycle()
    val missions by viewModel.missions.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val toast by viewModel.toastMessage.collectAsStateWithLifecycle()
    val activeTrip by viewModel.activeTrip.collectAsStateWithLifecycle()
    val summary by viewModel.lastSummary.collectAsStateWithLifecycle()
    val quoteIndex by viewModel.naserQuoteIndex.collectAsStateWithLifecycle()
    val isProcessingPurchase by viewModel.isProcessingPurchase.collectAsStateWithLifecycle()
    val simulateError by viewModel.simulateBillingError.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = route,
            animationSpec = tween(durationMillis = 220),
            label = "screen_crossfade"
        ) { targetRoute ->
            when (targetRoute) {
                GameRoute.MAIN_MENU -> MainMenuScreen(
                    profile = profile,
                    trucks = trucks,
                    naserQuoteIndex = quoteIndex,
                    onNextQuote = viewModel::nextNaserQuote,
                    onStartGame = viewModel::startQuickDrive,
                    onNavigate = viewModel::navigateTo
                )

                GameRoute.DRIVING -> {
                    val trip = activeTrip ?: ActiveTripConfig(GameCatalog.cargoById("c_cement"))
                    val truckState = trucks.firstOrNull { it.truckId == profile.selectedTruckId }
                    DrivingScreen(
                        trip = trip,
                        profile = profile,
                        truckState = truckState,
                        settings = settings,
                        summary = summary,
                        onHornSound = { viewModel.musicManager.playHorn() },
                        onCrashSound = { viewModel.musicManager.playCrash() },
                        onCoinSound = { viewModel.musicManager.playCoin() },
                        onVoiceEvent = { event -> viewModel.musicManager.playVoice(event) },
                        onPlayRahmanExchange = { onPhase -> viewModel.musicManager.playRahmanExchange(onPhase) },
                        onPlayMechanicExchange = { onPhase -> viewModel.musicManager.playMechanicExchange(onPhase) },
                        onFinishDelivery = viewModel::finishDelivery,
                        onQuickRefuel = viewModel::quickRoadsideRefuel,
                        onQuickRepair = viewModel::quickRoadsideRepair,
                        onSaveVitals = viewModel::saveTruckVitals,
                        onControlModeChange = viewModel::setControlMode,
                        onExitToMenu = viewModel::clearSummaryAndReturnMenu
                    )
                }

                GameRoute.CARGO_MARKET -> CargoMarketScreen(
                    profile = profile,
                    deliveries = deliveries,
                    onPlayRahmanExchange = { onPhase -> viewModel.musicManager.playRahmanExchange(onPhase) },
                    onAcceptAndDrive = viewModel::acceptCargoAndDrive,
                    onRejectCargo = viewModel::rejectCargo,
                    onOpenCoinStore = { viewModel.navigateTo(GameRoute.COIN_STORE) },
                    onBack = viewModel::navigateBack
                )

                GameRoute.GARAGE -> GarageUpgradeScreen(
                    initialTab = 0,
                    profile = profile,
                    trucks = trucks,
                    onSelectTruck = viewModel::selectTruck,
                    onBuyTruck = viewModel::buyTruck,
                    onUpgradePart = viewModel::upgradePart,
                    onChangeColor = viewModel::changeColor,
                    onChangeWheel = viewModel::changeWheel,
                    onRepairTruck = viewModel::repairSelectedTruck,
                    onRefuelTruck = viewModel::refuelSelectedTruck,
                    onPlayMechanicExchange = { onPhase -> viewModel.musicManager.playMechanicExchange(onPhase) },
                    onOpenCoinStore = { viewModel.navigateTo(GameRoute.COIN_STORE) },
                    onBack = viewModel::navigateBack
                )

                GameRoute.UPGRADE -> GarageUpgradeScreen(
                    initialTab = 1,
                    profile = profile,
                    trucks = trucks,
                    onSelectTruck = viewModel::selectTruck,
                    onBuyTruck = viewModel::buyTruck,
                    onUpgradePart = viewModel::upgradePart,
                    onChangeColor = viewModel::changeColor,
                    onChangeWheel = viewModel::changeWheel,
                    onRepairTruck = viewModel::repairSelectedTruck,
                    onRefuelTruck = viewModel::refuelSelectedTruck,
                    onPlayMechanicExchange = { onPhase -> viewModel.musicManager.playMechanicExchange(onPhase) },
                    onOpenCoinStore = { viewModel.navigateTo(GameRoute.COIN_STORE) },
                    onBack = viewModel::navigateBack
                )

                GameRoute.STORY -> StoryScreen(
                    profile = profile,
                    onPlayStage = viewModel::startStoryStage,
                    onOpenCoinStore = { viewModel.navigateTo(GameRoute.COIN_STORE) },
                    onBack = viewModel::navigateBack
                )

                GameRoute.IRAN_MAP -> IranMapScreen(
                    profile = profile,
                    onSelectCityDrive = { cityId ->
                        val matchingCargo = GameCatalog.cargos.firstOrNull { it.toCityId == cityId }
                            ?: GameCatalog.cargos.first()
                        viewModel.acceptCargoAndDrive(matchingCargo)
                    },
                    onOpenCoinStore = { viewModel.navigateTo(GameRoute.COIN_STORE) },
                    onBack = viewModel::navigateBack
                )

                GameRoute.DAILY_MISSIONS -> DailyMissionsScreen(
                    profile = profile,
                    missions = missions,
                    onClaimDailyBonus = viewModel::claimDailyBonus,
                    onClaimMission = viewModel::claimMission,
                    onOpenCoinStore = { viewModel.navigateTo(GameRoute.COIN_STORE) },
                    onBack = viewModel::navigateBack
                )

                GameRoute.COIN_STORE -> CoinStoreScreen(
                    profile = profile,
                    transactions = transactions,
                    isProcessing = isProcessingPurchase,
                    simulateError = simulateError,
                    onToggleSimulateError = viewModel::toggleSimulateBillingError,
                    onPurchasePack = viewModel::purchaseCoinPack,
                    onBack = viewModel::navigateBack
                )

                GameRoute.SETTINGS -> SettingsScreen(
                    profile = profile,
                    settings = settings,
                    onMusicEnabled = viewModel::setMusicEnabled,
                    onMusicVolume = viewModel::setMusicVolume,
                    onSelectTrack = viewModel::setSelectedTrack,
                    onSfxEnabled = viewModel::setSfxEnabled,
                    onHapticsEnabled = viewModel::setHapticsEnabled,
                    onGraphicsQuality = viewModel::setGraphicsQuality,
                    onSteeringSensitivity = viewModel::setSteeringSensitivity,
                    onControlMode = viewModel::setControlMode,
                    onDayNightSpeed = viewModel::setDayNightSpeed,
                    onResetProgress = viewModel::resetProgress,
                    onOpenCoinStore = { viewModel.navigateTo(GameRoute.COIN_STORE) },
                    onBack = viewModel::navigateBack
                )
            }
        }

        FloatingGameToast(
            message = toast,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 16.dp, end = 16.dp)
        )
    }
}
