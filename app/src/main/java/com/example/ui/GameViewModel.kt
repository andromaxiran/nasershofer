package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MusicManager
import com.example.data.local.BillingTransactionEntity
import com.example.data.local.ControlMode
import com.example.data.local.DeliveryHistoryEntity
import com.example.data.local.GameDatabase
import com.example.data.local.GameSettings
import com.example.data.local.GraphicsQuality
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.TruckStateEntity
import com.example.data.repository.GameRepository
import com.example.data.repository.PurchaseResult
import com.example.game.model.CargoContract
import com.example.game.model.CoinPackage
import com.example.game.model.DeliverySummary
import com.example.game.model.GameCatalog
import com.example.game.model.GameRoute
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveTripConfig(
    val cargo: CargoContract,
    val storyStageNumber: Int? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GameDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val repository = GameRepository(db.gameDao(), settingsStore)
    val musicManager = MusicManager(application)

    val profile: StateFlow<PlayerProfileEntity> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileEntity())

    val trucks: StateFlow<List<TruckStateEntity>> = repository.trucksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deliveries: StateFlow<List<DeliveryHistoryEntity>> = repository.deliveriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val missions: StateFlow<List<MissionProgressEntity>> = repository.missionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<BillingTransactionEntity>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<GameSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameSettings())

    private val _currentRoute = MutableStateFlow(GameRoute.MAIN_MENU)
    val currentRoute: StateFlow<GameRoute> = _currentRoute.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeTrip = MutableStateFlow<ActiveTripConfig?>(null)
    val activeTrip: StateFlow<ActiveTripConfig?> = _activeTrip.asStateFlow()

    private val _lastSummary = MutableStateFlow<DeliverySummary?>(null)
    val lastSummary: StateFlow<DeliverySummary?> = _lastSummary.asStateFlow()

    private val _naserQuoteIndex = MutableStateFlow(0)
    val naserQuoteIndex: StateFlow<Int> = _naserQuoteIndex.asStateFlow()

    private val _isProcessingPurchase = MutableStateFlow(false)
    val isProcessingPurchase: StateFlow<Boolean> = _isProcessingPurchase.asStateFlow()

    private val _simulateBillingError = MutableStateFlow(false)
    val simulateBillingError: StateFlow<Boolean> = _simulateBillingError.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        viewModelScope.launch {
            settings.collect { s ->
                musicManager.applySettings(s.musicEnabled, s.musicVolume, s.selectedTrack, s.sfxEnabled)
            }
        }
    }

    fun navigateTo(route: GameRoute) {
        musicManager.playClick()
        _currentRoute.value = route
    }

    fun navigateBack() {
        musicManager.playClick()
        _currentRoute.value = GameRoute.MAIN_MENU
    }

    fun nextNaserQuote() {
        musicManager.playClick()
        _naserQuoteIndex.value = (_naserQuoteIndex.value + 1) % GameCatalog.naserQuotes.size
    }

    fun showToast(message: String) {
        _toastMessage.value = message
        viewModelScope.launch {
            delay(2600)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }

    fun startQuickDrive() {
        val activeCargoId = profile.value.activeCargoId
        val cargo = if (activeCargoId != null) {
            GameCatalog.cargoById(activeCargoId)
        } else {
            GameCatalog.cargoById("c_cement")
        }
        _lastSummary.value = null
        _activeTrip.value = ActiveTripConfig(cargo = cargo, storyStageNumber = null)
        navigateTo(GameRoute.DRIVING)
    }

    fun startStoryStage(stageNumber: Int) {
        val stage = GameCatalog.storyStage(stageNumber)
        if (stageNumber > profile.value.storyStageUnlocked) {
            showToast("ابتدا مراحل قبلی داستان را تمام کنید!")
            return
        }
        if (stage.requiresNewTruck && trucks.value.count { it.owned } < 2) {
            showToast("برای این مرحله ابتدا یک کامیون جدید از گاراژ بخرید!")
            navigateTo(GameRoute.GARAGE)
            return
        }
        if (stage.requiresUpgrade) {
            val selected = trucks.value.firstOrNull { it.truckId == profile.value.selectedTruckId }
            if (selected != null && selected.engineLevel < 2 && selected.brakeLevel < 2) {
                showToast("اکبر مکانیک منتظر ارتقای موتور یا ترمز کامیون است!")
                navigateTo(GameRoute.UPGRADE)
                return
            }
        }
        viewModelScope.launch {
            repository.selectStoryStage(stageNumber)
            repository.acceptCargo(stage.cargoId)
        }
        _lastSummary.value = null
        _activeTrip.value = ActiveTripConfig(
            cargo = GameCatalog.cargoById(stage.cargoId),
            storyStageNumber = stageNumber
        )
        navigateTo(GameRoute.DRIVING)
    }

    fun acceptCargoAndDrive(cargo: CargoContract) {
        viewModelScope.launch {
            repository.acceptCargo(cargo.id)
        }
        _lastSummary.value = null
        _activeTrip.value = ActiveTripConfig(cargo = cargo, storyStageNumber = null)
        musicManager.playClick()
        _currentRoute.value = GameRoute.DRIVING
    }

    fun rejectCargo() {
        viewModelScope.launch {
            repository.rejectCargo()
            showToast("سفارش بار لغو شد.")
        }
    }

    fun finishDelivery(
        damagePercent: Int,
        remainingFuel: Float,
        timeRemainingRatio: Float,
        hornsUsed: Int,
        rivalWon: Boolean,
        policeFines: Int,
        roadCoinsCollected: Int,
        roadCoinBonus: Int
    ) {
        val trip = _activeTrip.value ?: return
        musicManager.playCoin()
        viewModelScope.launch {
            val summary = repository.completeDelivery(
                cargo = trip.cargo,
                truckId = profile.value.selectedTruckId,
                damagePercent = damagePercent,
                remainingFuel = remainingFuel,
                timeRemainingRatio = timeRemainingRatio,
                hornsUsed = hornsUsed,
                storyStageNumber = trip.storyStageNumber,
                rivalWon = rivalWon,
                policeFines = policeFines,
                roadCoinsCollected = roadCoinsCollected,
                roadCoinBonus = roadCoinBonus
            )
            _lastSummary.value = summary
        }
    }

    fun clearSummaryAndReturnMenu() {
        _lastSummary.value = null
        _activeTrip.value = null
        navigateTo(GameRoute.MAIN_MENU)
    }

    fun saveTruckVitals(fuel: Float, damage: Float) {
        viewModelScope.launch {
            repository.recordTruckVitals(profile.value.selectedTruckId, fuel, damage)
        }
    }

    fun selectTruck(truckId: String) {
        viewModelScope.launch {
            repository.selectTruck(truckId)
            musicManager.playClick()
            showToast("کامیون ${GameCatalog.truckById(truckId).nameFa} انتخاب شد!")
        }
    }

    fun buyTruck(truckId: String) {
        viewModelScope.launch {
            val ok = repository.buyTruck(truckId)
            if (ok) {
                musicManager.playCoin()
                showToast("مبارک باشه! ${GameCatalog.truckById(truckId).nameFa} به گاراژ اضافه شد!")
            } else {
                showToast("سکه کافی برای خرید این کامیون ندارید!")
            }
        }
    }

    fun upgradePart(truckId: String, part: String) {
        viewModelScope.launch {
            val ok = repository.upgradeTruckPart(truckId, part)
            if (ok) {
                musicManager.playCoin()
                showToast("ارتقا با موفقیت انجام شد!")
            } else {
                showToast("سکه کافی ندارید یا به حداکثر سطح رسیده‌اید!")
            }
        }
    }

    fun changeColor(truckId: String, colorIndex: Int) {
        viewModelScope.launch {
            val ok = repository.changeTruckColor(truckId, colorIndex)
            if (ok) {
                musicManager.playClick()
                showToast("رنگ کامیون تغییر کرد!")
            } else {
                showToast("برای تغییر رنگ به ۹۰ سکه نیاز دارید.")
            }
        }
    }

    fun changeWheel(truckId: String, wheelIndex: Int) {
        viewModelScope.launch {
            val ok = repository.changeTruckWheel(truckId, wheelIndex)
            if (ok) {
                musicManager.playClick()
                showToast("رینگ و لاستیک جدید نصب شد!")
            } else {
                showToast("سکه کافی برای تعویض چرخ ندارید!")
            }
        }
    }

    fun quickRoadsideRefuel(currentFuel: Float, currentDamage: Float) {
        viewModelScope.launch {
            repository.recordTruckVitals(profile.value.selectedTruckId, currentFuel, currentDamage)
            val cost = repository.refuelTruck(profile.value.selectedTruckId)
            when {
                cost > 0 -> {
                    musicManager.playCoin()
                    showToast("باک کامیون در پمپ بنزین پر شد (-$cost سکه)")
                }
                cost == 0 -> showToast("باک کامیون پر است!")
                else -> showToast("سکه کافی نیست! سوخت اضطراری رایگان پر شد.")
            }
        }
    }

    fun quickRoadsideRepair(currentFuel: Float, currentDamage: Float) {
        viewModelScope.launch {
            repository.recordTruckVitals(profile.value.selectedTruckId, currentFuel, currentDamage)
            val cost = repository.repairTruck(profile.value.selectedTruckId)
            when {
                cost > 0 -> {
                    musicManager.playCoin()
                    showToast("تعمیرگاه کامیون را سالم کرد (-$cost سکه)")
                }
                cost == 0 -> showToast("کامیون سالم است!")
                else -> showToast("سکه کافی برای تعمیر کامل ندارید.")
            }
        }
    }

    fun repairSelectedTruck() {
        viewModelScope.launch {
            val cost = repository.repairTruck(profile.value.selectedTruckId)
            when {
                cost > 0 -> {
                    musicManager.playCoin()
                    showToast("کامیون با هزینه $cost سکه تعمیر کامل شد!")
                }
                cost == 0 -> showToast("کامیون کاملاً سالم است!")
                else -> showToast("سکه کافی برای تعمیر ندارید!")
            }
        }
    }

    fun refuelSelectedTruck() {
        viewModelScope.launch {
            val cost = repository.refuelTruck(profile.value.selectedTruckId)
            when {
                cost > 0 -> {
                    musicManager.playCoin()
                    showToast("باک کامیون با هزینه $cost سکه پر شد!")
                }
                cost == 0 -> showToast("باک کامیون کاملاً پر است!")
                else -> showToast("سکه کافی برای سوخت‌گیری ندارید!")
            }
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            val reward = repository.claimDailyMission(missionId)
            if (reward > 0) {
                musicManager.playCoin()
                showToast("پاداش مأموریت (+$reward سکه) دریافت شد!")
            }
        }
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            val reward = repository.claimDailyBonus()
            if (reward > 0) {
                musicManager.playCoin()
                showToast("پاداش روزانه ناصر شوفر (+$reward سکه) واریز شد!")
            } else {
                showToast("پاداش امروز را قبلاً دریافت کرده‌اید!")
            }
        }
    }

    fun toggleSimulateBillingError(enabled: Boolean) {
        _simulateBillingError.value = enabled
    }

    fun purchaseCoinPack(pack: CoinPackage) {
        if (_isProcessingPurchase.value) return
        _isProcessingPurchase.value = true
        viewModelScope.launch {
            delay(650)
            when (val res = repository.processCoinPurchase(pack, _simulateBillingError.value)) {
                is PurchaseResult.Success -> {
                    musicManager.playCoin()
                    showToast("پرداخت اعتبارسنجی شد! +${res.coinsAdded} سکه")
                }
                is PurchaseResult.Failure -> {
                    musicManager.playCrash()
                    showToast(res.reasonFa)
                }
            }
            _isProcessingPurchase.value = false
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            showToast("پیشرفت بازی از نو تنظیم شد.")
        }
    }

    // Settings updates
    fun setMusicEnabled(v: Boolean) = viewModelScope.launch { repository.updateMusicEnabled(v) }
    fun setMusicVolume(v: Float) = viewModelScope.launch { repository.updateMusicVolume(v) }
    fun setSelectedTrack(v: Int) = viewModelScope.launch {
        musicManager.selectTrackManually(v)
        repository.updateSelectedTrack(v)
    }
    fun setSfxEnabled(v: Boolean) = viewModelScope.launch { repository.updateSfxEnabled(v) }
    fun setHapticsEnabled(v: Boolean) = viewModelScope.launch { repository.updateHapticsEnabled(v) }
    fun setGraphicsQuality(q: GraphicsQuality) = viewModelScope.launch { repository.updateGraphicsQuality(q) }
    fun setSteeringSensitivity(v: Float) = viewModelScope.launch { repository.updateSteeringSensitivity(v) }
    fun setControlMode(mode: ControlMode) = viewModelScope.launch { repository.updateControlMode(mode) }
    fun setDayNightSpeed(v: Float) = viewModelScope.launch { repository.updateDayNightSpeed(v) }

    override fun onCleared() {
        super.onCleared()
        musicManager.release()
    }
}
