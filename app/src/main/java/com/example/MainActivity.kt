package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.FormatUtils
import com.example.firebase.configureAppCheck
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CompanionToolsScreen
import com.example.ui.screens.DocumentsScreen
import com.example.ui.screens.ForumScreen
import com.example.ui.screens.GroupSafetyScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.data.PlaceCategory
import com.example.ui.screens.LiveTranslateScreen
import com.example.ui.screens.ParkingLocationScreen
import com.example.ui.screens.PlaceSearchScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.RouteScreen
import com.example.ui.screens.SacredPlacesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpiritualAudioScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ArabanlaUmreTheme
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldTintBg
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateText
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.SecondaryScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val themeModeId by mainViewModel.appThemeModeId.collectAsStateWithLifecycle()
            ArabanlaUmreTheme(themeMode = AppThemeMode.fromId(themeModeId)) {
                ArabanlaUmreApp(mainViewModel = mainViewModel)
            }
        }
    }
}

@Composable
private fun ArabanlaUmreApp(
    mainViewModel: MainViewModel = viewModel()
) {
    val selectedTab by mainViewModel.selectedTab.collectAsStateWithLifecycle()
    val secondaryScreen by mainViewModel.secondaryScreen.collectAsStateWithLifecycle()
    val seedData by mainViewModel.seedData.collectAsStateWithLifecycle()
    val inputs by mainViewModel.calculatorInputs.collectAsStateWithLifecycle()
    val breakdown by mainViewModel.costBreakdown.collectAsStateWithLifecycle()
    val expenses by mainViewModel.expenses.collectAsStateWithLifecycle()
    val favoriteIds by mainViewModel.favoriteGuideIds.collectAsStateWithLifecycle()
    val checkedDocIds by mainViewModel.checkedDocIds.collectAsStateWithLifecycle()
    val tawafCount by mainViewModel.tawafCount.collectAsStateWithLifecycle()
    val sayCount by mainViewModel.sayCount.collectAsStateWithLifecycle()
    val departureDateMs by mainViewModel.departureDateMs.collectAsStateWithLifecycle()
    val jodToTry by mainViewModel.jodToTry.collectAsStateWithLifecycle()
    val offlineStatus by mainViewModel.offlineStatus.collectAsStateWithLifecycle()
    val isSyncingCache by mainViewModel.isSyncingCache.collectAsStateWithLifecycle()
    val toastMessage by mainViewModel.toastMessage.collectAsStateWithLifecycle()
    val appThemeModeId by mainViewModel.appThemeModeId.collectAsStateWithLifecycle()
    val aeropackEnabled by mainViewModel.aeropackEnabled.collectAsStateWithLifecycle()
    val smoothAnimations by mainViewModel.smoothAnimations.collectAsStateWithLifecycle()
    val quranReciterId by mainViewModel.quranReciterId.collectAsStateWithLifecycle()
    val quranFontSize by mainViewModel.quranFontSize.collectAsStateWithLifecycle()
    val quranBookmarkSurah by mainViewModel.quranBookmarkSurah.collectAsStateWithLifecycle()
    val quranCompletedSurahs by mainViewModel.quranCompletedSurahs.collectAsStateWithLifecycle()
    val quranMushafStyle by mainViewModel.quranMushafStyle.collectAsStateWithLifecycle()
    val quranFontFamily by mainViewModel.quranFontFamily.collectAsStateWithLifecycle()
    val quranColoredTajwid by mainViewModel.quranColoredTajwid.collectAsStateWithLifecycle()
    val apkDownloadUrl by mainViewModel.apkDownloadUrl.collectAsStateWithLifecycle()
    val updateCheckUrl by mainViewModel.updateCheckUrl.collectAsStateWithLifecycle()
    val parkingSpot by mainViewModel.parkingSpot.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        if (!toastMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMessage!!)
            mainViewModel.clearToast()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && secondaryScreen is SecondaryScreen.None) {
                    UmreBottomNavBar(
                        selectedTab = selectedTab,
                        onSelectTab = { mainViewModel.selectTab(it) }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && secondaryScreen is SecondaryScreen.None) {
                    NavigationRail(
                        containerColor = MidnightNavy,
                        contentColor = IvoryText,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { mainViewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.fullTitle
                                    )
                                },
                                label = {
                                    Text(
                                        tab.shortLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = GoldBright,
                                    indicatorColor = MetallicGold,
                                    unselectedIconColor = SlateText,
                                    unselectedTextColor = SlateText
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    // Persistent Top Bar (hidden when secondary fullscreen tool shows its own header)
                    if (secondaryScreen is SecondaryScreen.None) {
                        UmreTopBar(
                            title = selectedTab.fullTitle,
                            onOpenAudio = { mainViewModel.openSecondary(SecondaryScreen.SpiritualAudio) },
                            onOpenTranslate = { mainViewModel.openSecondary(SecondaryScreen.LiveTranslate) },
                            onOpenForum = { mainViewModel.openSecondary(SecondaryScreen.Forum) },
                            onOpenSettings = { mainViewModel.openSecondary(SecondaryScreen.Settings) }
                        )
                    }

                    // Global Offline Status Banner
                    AnimatedVisibility(visible = offlineStatus.isEffectiveOffline) {
                        OfflineStatusBanner(
                            lastSyncedText = FormatUtils.formatDateTime(offlineStatus.lastSyncedMillis),
                            onActionClick = { mainViewModel.selectTab(AppTab.DOCUMENTS) }
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (secondaryScreen) {
                            SecondaryScreen.LiveTranslate -> {
                                LiveTranslateScreen(
                                    phrasebook = seedData?.phrasebook.orEmpty(),
                                    offlineStatus = offlineStatus,
                                    onBack = { mainViewModel.closeSecondary() }
                                )
                            }
                            SecondaryScreen.Forum -> {
                                ForumScreen(
                                    isOffline = offlineStatus.isEffectiveOffline,
                                    onBack = { mainViewModel.closeSecondary() }
                                )
                            }
                            SecondaryScreen.SpiritualAudio -> {
                                SpiritualAudioScreen(
                                    isDeviceOnline = offlineStatus.isDeviceOnline,
                                    onBack = { mainViewModel.closeSecondary() },
                                    defaultReciterId = quranReciterId,
                                    onSelectReciter = { mainViewModel.setQuranReciterId(it) },
                                    quranBookmarkSurah = quranBookmarkSurah,
                                    quranCompletedSurahs = quranCompletedSurahs,
                                    onOpenReader = { surahNum ->
                                        mainViewModel.openSecondary(SecondaryScreen.QuranReader(surahNum))
                                    }
                                )
                            }
                            SecondaryScreen.Settings -> {
                                SettingsScreen(
                                    themeModeId = appThemeModeId,
                                    aeropackEnabled = aeropackEnabled,
                                    smoothAnimations = smoothAnimations,
                                    quranReciterId = quranReciterId,
                                    quranFontSize = quranFontSize,
                                    quranCompletedCount = quranCompletedSurahs.size,
                                    offlineStatus = offlineStatus,
                                    isSyncingCache = isSyncingCache,
                                    apkDownloadUrl = apkDownloadUrl,
                                    updateCheckUrl = updateCheckUrl,
                                    onSaveApkDownloadUrl = { mainViewModel.setApkDownloadUrl(it) },
                                    onSaveUpdateCheckUrl = { mainViewModel.setUpdateCheckUrl(it) },
                                    onSelectTheme = { mainViewModel.setAppThemeMode(it) },
                                    onToggleAeropack = { mainViewModel.setAeropackEnabled(it) },
                                    onToggleSmoothAnimations = { mainViewModel.setSmoothAnimations(it) },
                                    onSelectReciter = { mainViewModel.setQuranReciterId(it) },
                                    onQuranFontSizeChange = { mainViewModel.setQuranFontSize(it) },
                                    onResetQuranProgress = { mainViewModel.resetQuranProgress() },
                                    onToggleManualOffline = { mainViewModel.toggleManualOffline(it) },
                                    onRefreshOfflineCache = { mainViewModel.refreshOfflineCache() },
                                    onOpenTourPricing = {
                                        mainViewModel.closeSecondary()
                                        mainViewModel.selectTab(AppTab.CALCULATOR)
                                    },
                                    onBack = { mainViewModel.closeSecondary() }
                                )
                            }
                            is SecondaryScreen.QuranReader -> {
                                val surahNum = (secondaryScreen as SecondaryScreen.QuranReader).surahNumber
                                QuranReaderScreen(
                                    surahNumber = surahNum,
                                    reciterId = quranReciterId,
                                    fontSizeSp = quranFontSize,
                                    isBookmarked = quranBookmarkSurah == surahNum,
                                    isCompleted = quranCompletedSurahs.contains(surahNum.toString()),
                                    mushafStyleId = quranMushafStyle,
                                    fontFamilyId = quranFontFamily,
                                    coloredTajwid = quranColoredTajwid,
                                    onSelectReciter = { mainViewModel.setQuranReciterId(it) },
                                    onSelectMushafStyle = { mainViewModel.setQuranMushafStyle(it) },
                                    onSelectFontFamily = { mainViewModel.setQuranFontFamily(it) },
                                    onToggleColoredTajwid = { mainViewModel.setQuranColoredTajwid(it) },
                                    onFontSizeChange = { mainViewModel.setQuranFontSize(it) },
                                    onBookmarkClick = { mainViewModel.setQuranBookmarkSurah(surahNum) },
                                    onToggleCompleted = { mainViewModel.toggleQuranSurahCompleted(surahNum) },
                                    onBack = { mainViewModel.openSecondary(SecondaryScreen.SpiritualAudio) }
                                )
                            }
                            is SecondaryScreen.PlaceSearch -> {
                                val catId = (secondaryScreen as SecondaryScreen.PlaceSearch).initialCategoryId
                                PlaceSearchScreen(
                                    initialCategory = PlaceCategory.fromId(catId),
                                    guideItems = seedData?.guideItems.orEmpty(),
                                    favoriteIds = favoriteIds,
                                    onToggleFavorite = { mainViewModel.toggleFavoriteGuide(it) },
                                    isDeviceOnline = offlineStatus.isDeviceOnline,
                                    onBack = { mainViewModel.closeSecondary() }
                                )
                            }
                            SecondaryScreen.ParkingSpot -> {
                                ParkingLocationScreen(
                                    savedSpot = parkingSpot,
                                    onSaveSpot = { mainViewModel.saveParkingSpot(it) },
                                    onClearSpot = { mainViewModel.clearParkingSpot() },
                                    onBack = { mainViewModel.closeSecondary() }
                                )
                            }
                            SecondaryScreen.GroupSafety -> {
                                GroupSafetyScreen(
                                    isDeviceOnline = offlineStatus.isDeviceOnline,
                                    onBack = { mainViewModel.closeSecondary() }
                                )
                            }
                            SecondaryScreen.SacredPlaces -> {
                                SacredPlacesScreen(
                                    onBack = { mainViewModel.closeSecondary() }
                                )
                            }
                            is SecondaryScreen.CompanionTools -> {
                                CompanionToolsScreen(
                                    initialTab = (secondaryScreen as SecondaryScreen.CompanionTools).initialTab,
                                    routeStops = seedData?.routeStops.orEmpty(),
                                    inputs = inputs,
                                    jodToTry = jodToTry,
                                    tawafCount = tawafCount,
                                    sayCount = sayCount,
                                    onTawafChange = { mainViewModel.setTawafCount(it) },
                                    onSayChange = { mainViewModel.setSayCount(it) },
                                    onJodRateChange = { mainViewModel.setJodToTry(it) },
                                    onBack = { mainViewModel.closeSecondary() }
                                )
                            }
                            SecondaryScreen.None -> {
                                Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                                    when (tab) {
                                        AppTab.HOME -> HomeScreen(
                                            seedData = seedData,
                                            inputs = inputs,
                                            breakdown = breakdown,
                                            expenses = expenses,
                                            checkedDocIds = checkedDocIds,
                                            offlineStatus = offlineStatus,
                                            departureDateMs = departureDateMs,
                                            onDepartureDateSelected = { mainViewModel.setDepartureDateMs(it) },
                                            onNavigateTab = { mainViewModel.selectTab(it) },
                                            onOpenSecondary = { mainViewModel.openSecondary(it) },
                                            aeropackEnabled = aeropackEnabled
                                        )
                                        AppTab.ROUTE -> RouteScreen(
                                            seedData = seedData,
                                            inputs = inputs,
                                            onOriginCityChange = { cityId ->
                                                mainViewModel.updateCalculatorInputs { it.copy(originCityId = cityId) }
                                            },
                                            smoothAnimations = smoothAnimations
                                        )
                                        AppTab.CALCULATOR -> CalculatorScreen(
                                            seedData = seedData,
                                            inputs = inputs,
                                            breakdown = breakdown,
                                            isDeviceOnline = offlineStatus.isDeviceOnline,
                                            onUpdateInputs = { mainViewModel.updateCalculatorInputs(it) }
                                        )
                                        AppTab.WALLET -> WalletScreen(
                                            inputs = inputs,
                                            breakdown = breakdown,
                                            expenses = expenses,
                                            onAddExpense = { cat, amt, cur, note ->
                                                mainViewModel.addExpense(cat, amt, cur, note)
                                            },
                                            onDeleteExpense = { mainViewModel.deleteExpense(it) }
                                        )
                                        AppTab.GUIDE -> GuideScreen(
                                            seedData = seedData,
                                            favoriteIds = favoriteIds,
                                            onToggleFavorite = { mainViewModel.toggleFavoriteGuide(it) },
                                            isDeviceOnline = offlineStatus.isDeviceOnline,
                                            onOpenCompanionTools = { mainViewModel.openSecondary(SecondaryScreen.CompanionTools(0)) }
                                        )
                                        AppTab.DOCUMENTS -> DocumentsScreen(
                                            seedData = seedData,
                                            checkedDocIds = checkedDocIds,
                                            offlineStatus = offlineStatus,
                                            isSyncingCache = isSyncingCache,
                                            onToggleDoc = { mainViewModel.toggleChecklistItem(it) },
                                            onResetChecklist = { mainViewModel.resetChecklist() },
                                            onRefreshCache = { mainViewModel.refreshOfflineCache() },
                                            onToggleManualOffline = { mainViewModel.toggleManualOffline(it) },
                                            onOpenTranslate = { mainViewModel.openSecondary(SecondaryScreen.LiveTranslate) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UmreTopBar(
    title: String,
    onOpenAudio: () -> Unit,
    onOpenTranslate: () -> Unit,
    onOpenForum: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Surface(
        color = MidnightNavy.copy(alpha = 0.96f),
        shadowElevation = 6.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MetallicGold)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenAudio,
                        modifier = Modifier.testTag("topbar_audio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Headphones,
                            contentDescription = "Kur'an, İlahi ve Android Auto",
                            tint = GoldBright
                        )
                    }
                    IconButton(
                        onClick = onOpenTranslate,
                        modifier = Modifier.testTag("topbar_translate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Canlı Çeviri",
                            tint = GoldBright
                        )
                    }
                    IconButton(
                        onClick = onOpenForum,
                        modifier = Modifier.testTag("topbar_forum_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = "Deneyim Forumu",
                            tint = IvoryText
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("topbar_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Ayarlar",
                            tint = GoldBright
                        )
                    }
                }
            }
            HorizontalDivider(color = MetallicGold.copy(alpha = 0.22f))
        }
    }
}

@Composable
private fun UmreBottomNavBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Surface(
        color = MidnightNavy,
        shadowElevation = 14.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = NavyOutline.copy(alpha = 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = selectedTab == tab
                    val compactLabel = when (tab) {
                        AppTab.HOME -> "Ana"
                        AppTab.ROUTE -> "Güzergah"
                        AppTab.CALCULATOR -> "Hesap"
                        AppTab.WALLET -> "Cüzdan"
                        AppTab.GUIDE -> "Rehber"
                        AppTab.DOCUMENTS -> "Evrak"
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) GoldTintBg else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tabIcon(tab, selected),
                                contentDescription = tab.fullTitle,
                                tint = if (selected) GoldBright else SlateText,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = compactLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) GoldBright else SlateText,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.ROUTE -> if (selected) Icons.Rounded.Map else Icons.Outlined.Map
    AppTab.CALCULATOR -> if (selected) Icons.Rounded.Calculate else Icons.Outlined.Calculate
    AppTab.WALLET -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    AppTab.GUIDE -> if (selected) Icons.Rounded.Hotel else Icons.Outlined.Hotel
    AppTab.DOCUMENTS -> if (selected) Icons.Rounded.Checklist else Icons.Outlined.Checklist
}
