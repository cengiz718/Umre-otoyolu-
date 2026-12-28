package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val swatchPrimary: Color,
    val swatchBg: Color
) {
    OBSIDIAN_GOLD(
        id = "obsidian_gold",
        title = "Altın Obsidian",
        subtitle = "Klasik lüks gece teması",
        swatchPrimary = Color(0xFFD4AF37),
        swatchBg = Color(0xFF0D0E12)
    ),
    EMERALD_HARAM(
        id = "emerald_haram",
        title = "Zümrüt Harem",
        subtitle = "Mescid-i Nebevi yeşili & altın",
        swatchPrimary = Color(0xFF2FA877),
        swatchBg = Color(0xFF071510)
    ),
    SAPPHIRE_NIGHT(
        id = "sapphire_night",
        title = "Safir Gece",
        subtitle = "Asil lacivert & platin altın",
        swatchPrimary = Color(0xFF66A6FF),
        swatchBg = Color(0xFF080E1E)
    ),
    DESERT_IVORY(
        id = "desert_ivory",
        title = "Çöl Güneşi",
        subtitle = "Gündüz sürüşü için açık tema",
        swatchPrimary = Color(0xFFB58A1E),
        swatchBg = Color(0xFFF6F1E6)
    );

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: OBSIDIAN_GOLD
    }
}

private val ObsidianGoldScheme = darkColorScheme(
    primary = MetallicGold,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldTintBg,
    onPrimaryContainer = GoldBright,
    secondary = GoldSoft,
    onSecondary = ObsidianBlack,
    secondaryContainer = NavyElevated,
    onSecondaryContainer = IvoryText,
    tertiary = EmeraldSuccess,
    onTertiary = ObsidianBlack,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = IvoryText,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = MidnightNavy,
    onSurface = IvoryText,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = SlateText,
    surfaceContainerLowest = DeepVoid,
    surfaceContainerLow = ObsidianBlack,
    surfaceContainer = MidnightNavy,
    surfaceContainerHigh = NavyElevated,
    surfaceContainerHighest = NavyHighlight,
    outline = NavyOutline,
    outlineVariant = NavyOutline.copy(alpha = 0.55f),
    error = SoftCrimson,
    onError = IvoryText,
    errorContainer = CrimsonContainer,
    onErrorContainer = IvoryText
)

private val EmeraldHaramScheme = darkColorScheme(
    primary = Color(0xFF42C58E),
    onPrimary = Color(0xFF05140E),
    primaryContainer = Color(0xFF103125),
    onPrimaryContainer = Color(0xFFBDF5DB),
    secondary = MetallicGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = Color(0xFF12261F),
    onSecondaryContainer = IvoryText,
    tertiary = GoldBright,
    onTertiary = ObsidianBlack,
    tertiaryContainer = Color(0xFF282214),
    onTertiaryContainer = IvoryText,
    background = Color(0xFF07130F),
    onBackground = IvoryText,
    surface = Color(0xFF0D201A),
    onSurface = IvoryText,
    surfaceVariant = Color(0xFF132D24),
    onSurfaceVariant = Color(0xFF9AC2B3),
    surfaceContainerLowest = Color(0xFF040B08),
    surfaceContainerLow = Color(0xFF07130F),
    surfaceContainer = Color(0xFF0D201A),
    surfaceContainerHigh = Color(0xFF132D24),
    surfaceContainerHighest = Color(0xFF193C30),
    outline = Color(0xFF214B3C),
    outlineVariant = Color(0xFF1A3A2F),
    error = SoftCrimson,
    onError = IvoryText,
    errorContainer = CrimsonContainer,
    onErrorContainer = IvoryText
)

private val SapphireNightScheme = darkColorScheme(
    primary = Color(0xFF6DA9FF),
    onPrimary = Color(0xFF061224),
    primaryContainer = Color(0xFF14284A),
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = GoldBright,
    onSecondary = ObsidianBlack,
    secondaryContainer = Color(0xFF15223D),
    onSecondaryContainer = IvoryText,
    tertiary = EmeraldSuccess,
    onTertiary = ObsidianBlack,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = IvoryText,
    background = Color(0xFF070C18),
    onBackground = IvoryText,
    surface = Color(0xFF0E172B),
    onSurface = IvoryText,
    surfaceVariant = Color(0xFF162440),
    onSurfaceVariant = Color(0xFFA2B5D9),
    surfaceContainerLowest = Color(0xFF04070F),
    surfaceContainerLow = Color(0xFF070C18),
    surfaceContainer = Color(0xFF0E172B),
    surfaceContainerHigh = Color(0xFF162440),
    surfaceContainerHighest = Color(0xFF1D3054),
    outline = Color(0xFF2A416E),
    outlineVariant = Color(0xFF1F3255),
    error = SoftCrimson,
    onError = IvoryText,
    errorContainer = CrimsonContainer,
    onErrorContainer = IvoryText
)

private val DesertIvoryLightScheme = lightColorScheme(
    primary = Color(0xFF9F7416),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF3E2B6),
    onPrimaryContainer = Color(0xFF3E2C04),
    secondary = Color(0xFF2D6E55),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD4ECDF),
    onSecondaryContainer = Color(0xFF0C3022),
    tertiary = Color(0xFF3F5C8E),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF6F1E6),
    onBackground = Color(0xFF1E1B16),
    surface = Color(0xFFFFFBF2),
    onSurface = Color(0xFF1E1B16),
    surfaceVariant = Color(0xFFEDE4D2),
    onSurfaceVariant = Color(0xFF5A5243),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF9F4EA),
    surfaceContainer = Color(0xFFF1E9D9),
    surfaceContainerHigh = Color(0xFFE9DFCB),
    surfaceContainerHighest = Color(0xFFE0D4BC),
    outline = Color(0xFFCBBBA0),
    outlineVariant = Color(0xFFDCD0BA),
    error = Color(0xFFB33939),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFAD8D8),
    onErrorContainer = Color(0xFF470D0D)
)

val ArabanlaUmreShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ArabanlaUmreTheme(
    themeMode: AppThemeMode = AppThemeMode.OBSIDIAN_GOLD,
    content: @Composable () -> Unit
) {
    val scheme = when (themeMode) {
        AppThemeMode.OBSIDIAN_GOLD -> ObsidianGoldScheme
        AppThemeMode.EMERALD_HARAM -> EmeraldHaramScheme
        AppThemeMode.SAPPHIRE_NIGHT -> SapphireNightScheme
        AppThemeMode.DESERT_IVORY -> DesertIvoryLightScheme
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        shapes = ArabanlaUmreShapes,
        content = content
    )
}
