package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSeedData
import com.example.data.AppTab
import com.example.data.CalculatorInputs
import com.example.data.ConnectivityObserver
import com.example.data.CostBreakdown
import com.example.data.CostCalculatorEngine
import com.example.data.CurrencyCode
import com.example.data.ExpenseCategory
import com.example.data.LocalStorageManager
import com.example.data.OfflineCacheStatus
import com.example.data.ParkingSpotRecord
import com.example.data.WalletExpense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface SecondaryScreen {
    data object None : SecondaryScreen
    data object LiveTranslate : SecondaryScreen
    data object Forum : SecondaryScreen
    data object SpiritualAudio : SecondaryScreen
    data object Settings : SecondaryScreen
    data class QuranReader(val surahNumber: Int) : SecondaryScreen
    data class PlaceSearch(val initialCategoryId: String = "all") : SecondaryScreen
    data object ParkingSpot : SecondaryScreen
    data object GroupSafety : SecondaryScreen
    data object SacredPlaces : SecondaryScreen
    data class CompanionTools(val initialTab: Int = 0) : SecondaryScreen
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalStorageManager(application)
    private val connectivity = ConnectivityObserver(application)

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _secondaryScreen = MutableStateFlow<SecondaryScreen>(SecondaryScreen.None)
    val secondaryScreen: StateFlow<SecondaryScreen> = _secondaryScreen.asStateFlow()

    private val _seedData = MutableStateFlow<AppSeedData?>(null)
    val seedData: StateFlow<AppSeedData?> = _seedData.asStateFlow()

    private val _cacheSizeKb = MutableStateFlow(0)
    private val _isSyncingCache = MutableStateFlow(false)
    val isSyncingCache: StateFlow<Boolean> = _isSyncingCache.asStateFlow()

    val favoriteGuideIds: StateFlow<Set<String>> = storage.favoriteGuideIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val checkedDocIds: StateFlow<Set<String>> = storage.checkedDocIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val calculatorInputs: StateFlow<CalculatorInputs> = storage.calculatorInputsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CalculatorInputs())

    val expenses: StateFlow<List<WalletExpense>> = storage.expensesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tawafCount: StateFlow<Int> = storage.tawafCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val sayCount: StateFlow<Int> = storage.sayCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val departureDateMs: StateFlow<Long> = storage.departureDateMsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val jodToTry: StateFlow<Double> = storage.jodToTryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 72.80)

    val appThemeModeId: StateFlow<String> = storage.appThemeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "obsidian_gold")

    val aeropackEnabled: StateFlow<Boolean> = storage.aeropackEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val smoothAnimations: StateFlow<Boolean> = storage.smoothAnimationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val quranReciterId: StateFlow<String> = storage.quranReciterIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "alafasy")

    val quranFontSize: StateFlow<Int> = storage.quranFontSizeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 26)

    val quranBookmarkSurah: StateFlow<Int> = storage.quranBookmarkSurahFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val quranCompletedSurahs: StateFlow<Set<String>> = storage.quranCompletedSurahsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val quranMushafStyle: StateFlow<String> = storage.quranMushafStyleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "diyanet")

    val quranFontFamily: StateFlow<String> = storage.quranFontFamilyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "amiri")

    val quranColoredTajwid: StateFlow<Boolean> = storage.quranColoredTajwidFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val apkDownloadUrl: StateFlow<String> = storage.apkDownloadUrlFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocalStorageManager.DEFAULT_APK_DOWNLOAD_URL)

    val updateCheckUrl: StateFlow<String> = storage.updateCheckUrlFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val parkingSpot: StateFlow<ParkingSpotRecord?> = storage.parkingSpotFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun saveParkingSpot(record: ParkingSpotRecord) = viewModelScope.launch { storage.saveParkingSpot(record) }
    fun clearParkingSpot() = viewModelScope.launch { storage.clearParkingSpot() }

    fun setAppThemeMode(modeId: String) = viewModelScope.launch { storage.setAppThemeMode(modeId) }
    fun setAeropackEnabled(enabled: Boolean) = viewModelScope.launch { storage.setAeropackEnabled(enabled) }
    fun setSmoothAnimations(enabled: Boolean) = viewModelScope.launch { storage.setSmoothAnimations(enabled) }
    fun setQuranReciterId(reciterId: String) = viewModelScope.launch { storage.setQuranReciterId(reciterId) }
    fun setQuranFontSize(sizeSp: Int) = viewModelScope.launch { storage.setQuranFontSize(sizeSp) }
    fun setQuranBookmarkSurah(surahNumber: Int) = viewModelScope.launch { storage.setQuranBookmarkSurah(surahNumber) }
    fun toggleQuranSurahCompleted(surahNumber: Int) = viewModelScope.launch { storage.toggleQuranSurahCompleted(surahNumber) }
    fun resetQuranProgress() = viewModelScope.launch { storage.resetQuranProgress() }
    fun setQuranMushafStyle(style: String) = viewModelScope.launch { storage.setQuranMushafStyle(style) }
    fun setQuranFontFamily(family: String) = viewModelScope.launch { storage.setQuranFontFamily(family) }
    fun setQuranColoredTajwid(enabled: Boolean) = viewModelScope.launch { storage.setQuranColoredTajwid(enabled) }
    fun setApkDownloadUrl(url: String) = viewModelScope.launch {
        storage.setApkDownloadUrl(url)
        _toastMessage.value = "APK indirme / paylaşım linki kaydedildi."
    }
    fun setUpdateCheckUrl(url: String) = viewModelScope.launch {
        storage.setUpdateCheckUrl(url)
        _toastMessage.value = "Güncelleme kontrol linki kaydedildi."
    }

    val costBreakdown: StateFlow<CostBreakdown?> = combine(
        calculatorInputs,
        _seedData
    ) { inputs, seed ->
        seed?.let { CostCalculatorEngine.calculate(inputs, it.tariffs, it.originCities) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val isDeviceOnline: StateFlow<Boolean> = connectivity.observeOnlineStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val offlineStatus: StateFlow<OfflineCacheStatus> = combine(
        isDeviceOnline,
        storage.manualOfflineFlow,
        storage.lastCacheSyncMsFlow,
        _seedData,
        _cacheSizeKb
    ) { online, manualOffline, lastSync, seed, sizeKb ->
        OfflineCacheStatus(
            isDeviceOnline = online,
            manualOfflinePreview = manualOffline,
            lastSyncedMillis = lastSync,
            cachedStopsCount = seed?.routeStops?.size ?: 0,
            cachedDocsCount = seed?.checklistItems?.size ?: 0,
            cachedContactsCount = seed?.emergencyContacts?.size ?: 0,
            cachedGuidesCount = seed?.guideItems?.size ?: 0,
            cachedPhrasesCount = seed?.phrasebook?.size ?: 0,
            cacheSizeKb = sizeKb
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OfflineCacheStatus())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            val (data, sizeKb) = storage.loadSeedDataPreferringCache()
            _seedData.value = data
            _cacheSizeKb.value = sizeKb
        }
    }

    fun selectTab(tab: AppTab) {
        _secondaryScreen.value = SecondaryScreen.None
        _selectedTab.value = tab
    }

    fun openSecondary(screen: SecondaryScreen) {
        _secondaryScreen.value = screen
    }

    fun closeSecondary() {
        _secondaryScreen.value = SecondaryScreen.None
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun updateCalculatorInputs(transform: (CalculatorInputs) -> CalculatorInputs) {
        val updated = transform(calculatorInputs.value)
        viewModelScope.launch {
            storage.saveCalculatorInputs(updated)
        }
    }

    fun toggleFavoriteGuide(id: String) {
        viewModelScope.launch {
            storage.toggleFavorite(id)
        }
    }

    fun toggleChecklistItem(id: String) {
        viewModelScope.launch {
            storage.toggleChecklistItem(id)
        }
    }

    fun resetChecklist() {
        viewModelScope.launch {
            storage.resetChecklist()
            _toastMessage.value = "Kontrol listesi sıfırlandı."
        }
    }

    fun toggleManualOffline(enabled: Boolean) {
        viewModelScope.launch {
            storage.setManualOffline(enabled)
            _toastMessage.value = if (enabled) {
                "Çevrimdışı önizleme modu açıldı."
            } else {
                "Normal ağ moduna dönüldü."
            }
        }
    }

    fun refreshOfflineCache() {
        viewModelScope.launch {
            _isSyncingCache.value = true
            try {
                val (data, sizeKb) = storage.cacheSeedJsonOffline()
                _seedData.value = data
                _cacheSizeKb.value = sizeKb
                _toastMessage.value = "Çevrimdışı paket güncellendi ($sizeKb KB)."
            } catch (_: Exception) {
                _toastMessage.value = "Önbellek güncellenemedi."
            } finally {
                _isSyncingCache.value = false
            }
        }
    }

    fun addExpense(
        category: ExpenseCategory,
        amount: Double,
        currency: CurrencyCode,
        note: String
    ) {
        if (amount <= 0.0) return
        val newExpense = WalletExpense(
            id = UUID.randomUUID().toString(),
            category = category,
            amount = amount,
            currency = currency,
            note = note.trim(),
            dateMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            val next = listOf(newExpense) + expenses.value
            storage.saveExpenses(next)
            _toastMessage.value = "Harcama cüzdana eklendi."
        }
    }

    fun deleteExpense(id: String) {
        viewModelScope.launch {
            val next = expenses.value.filterNot { it.id == id }
            storage.saveExpenses(next)
        }
    }

    fun setTawafCount(count: Int) {
        viewModelScope.launch { storage.setTawafCount(count) }
    }

    fun setSayCount(count: Int) {
        viewModelScope.launch { storage.setSayCount(count) }
    }

    fun setDepartureDateMs(millis: Long) {
        viewModelScope.launch {
            storage.setDepartureDateMs(millis)
            _toastMessage.value = "Yolculuk tarihi kaydedildi."
        }
    }

    fun setJodToTry(rate: Double) {
        viewModelScope.launch { storage.setJodToTry(rate) }
    }
}
