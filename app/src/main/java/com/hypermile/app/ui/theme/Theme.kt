package com.hypermile.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.hypermile.app.data.preferences.AppColorPalette
import com.hypermile.app.data.preferences.AppThemeMode
import com.hypermile.app.data.preferences.AppUiStyle

/**
 * 2026 HyperMile Design Tokens (Style A · Airy Frosted Glass Data Language).
 * Powered by 6 curated Folder Papers palettes (default: 性能赤焰 FLAME_EMBER).
 */
@Immutable
data class HyperMilePaletteTokens(
    // Canvas & airy surfaces
    val background: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    // Primary theme accent
    val accent: Color,
    val accentOn: Color,
    val accentSoft: Color,
    val accentText: Color,
    // Secondary & EV domain semantics (harmonized per palette)
    val homeAccent: Color,
    val homeSoft: Color,
    val publicAccent: Color,
    val publicSoft: Color,
    val parkingAccent: Color,
    val parkingSoft: Color,
    val okAccent: Color,
    val okSoft: Color,
    val warnAccent: Color,
    val warnSoft: Color,
    val dangerAccent: Color,
    val dangerSoft: Color,
    // Floating glass dock
    val glassSurface: Color,
    val glassBorder: Color,
    // 4-dot swatch preview for Settings
    val previewSwatches: List<Color>
)

fun resolvePaletteTokens(palette: AppColorPalette, darkTheme: Boolean): HyperMilePaletteTokens {
    return when (palette) {
        // 1 · 性能赤焰 (01/20 Flame · #5A0104 - #FC0203 - #FD9503 - #FDE9D6) — DEFAULT
        AppColorPalette.FLAME_EMBER -> {
            val swatches = listOf(
                Color(0xFF5A0104), Color(0xFFFC0203), Color(0xFFFD9503), Color(0xFFFDE9D6)
            )
            if (!darkTheme) {
                HyperMilePaletteTokens(
                    background = Color(0xFFFAF7F4),
                    surface = Color(0xFFFFFFFF),
                    surfaceSoft = Color(0xFFF4ECE5),
                    hairline = Color(0x145A0104),
                    textPrimary = Color(0xFF1A0B0B),
                    textSecondary = Color(0xFF786262),
                    accent = Color(0xFFDC161A),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x1ADC161A),
                    accentText = Color(0xFFC41014),
                    homeAccent = Color(0xFF5A0104),
                    homeSoft = Color(0x145A0104),
                    publicAccent = Color(0xFFDC161A),
                    publicSoft = Color(0x18DC161A),
                    parkingAccent = Color(0xFFE08206),
                    parkingSoft = Color(0x1AE08206),
                    okAccent = Color(0xFF7A1418),
                    okSoft = Color(0x167A1418),
                    warnAccent = Color(0xFFE08206),
                    warnSoft = Color(0x1CE08206),
                    dangerAccent = Color(0xFFDC161A),
                    dangerSoft = Color(0x1ADC161A),
                    glassSurface = Color(0xEBFFFDFB),
                    glassBorder = Color(0x165A0104),
                    previewSwatches = swatches
                )
            } else {
                HyperMilePaletteTokens(
                    background = Color(0xFF0E090A),
                    surface = Color(0xFF191112),
                    surfaceSoft = Color(0xFF261A1C),
                    hairline = Color(0x14FDE9D6),
                    textPrimary = Color(0xFFFDE9D6),
                    textSecondary = Color(0xFFA68D8B),
                    accent = Color(0xFFF2272B),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x2CF2272B),
                    accentText = Color(0xFFFF6B6E),
                    homeAccent = Color(0xFFFD9503),
                    homeSoft = Color(0x26FD9503),
                    publicAccent = Color(0xFFF2272B),
                    publicSoft = Color(0x2AF2272B),
                    parkingAccent = Color(0xFFF5C48D),
                    parkingSoft = Color(0x24F5C48D),
                    okAccent = Color(0xFFF5C48D),
                    okSoft = Color(0x24F5C48D),
                    warnAccent = Color(0xFFFD9503),
                    warnSoft = Color(0x28FD9503),
                    dangerAccent = Color(0xFFFF5C60),
                    dangerSoft = Color(0x2CF2272B),
                    glassSurface = Color(0xDE191112),
                    glassBorder = Color(0x1AFDE9D6),
                    previewSwatches = swatches
                )
            }
        }

        // 2 · 曜夜地平线 (14/20 Sands · #0A0D14 - #308FD8 - #EC7A2A - #EAC697)
        AppColorPalette.SANDS_HORIZON -> {
            val swatches = listOf(
                Color(0xFF0A0D14), Color(0xFF308FD8), Color(0xFFEC7A2A), Color(0xFFEAC697)
            )
            if (!darkTheme) {
                HyperMilePaletteTokens(
                    background = Color(0xFFF7F6F3),
                    surface = Color(0xFFFFFFFF),
                    surfaceSoft = Color(0xFFEFECE6),
                    hairline = Color(0x140A0D14),
                    textPrimary = Color(0xFF0A0D14),
                    textSecondary = Color(0xFF616A7A),
                    accent = Color(0xFFEC7A2A),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x1EEC7A2A),
                    accentText = Color(0xFFD46214),
                    homeAccent = Color(0xFF308FD8),
                    homeSoft = Color(0x18308FD8),
                    publicAccent = Color(0xFFEC7A2A),
                    publicSoft = Color(0x1CEC7A2A),
                    parkingAccent = Color(0xFFC79B5E),
                    parkingSoft = Color(0x1EC79B5E),
                    okAccent = Color(0xFF2082C8),
                    okSoft = Color(0x182082C8),
                    warnAccent = Color(0xFFEC7A2A),
                    warnSoft = Color(0x1EEC7A2A),
                    dangerAccent = Color(0xFFD94032),
                    dangerSoft = Color(0x1AD94032),
                    glassSurface = Color(0xE8FFFFFF),
                    glassBorder = Color(0x160A0D14),
                    previewSwatches = swatches
                )
            } else {
                HyperMilePaletteTokens(
                    background = Color(0xFF0A0D14),
                    surface = Color(0xFF121722),
                    surfaceSoft = Color(0xFF1B2232),
                    hairline = Color(0x16EAC697),
                    textPrimary = Color(0xFFF5F2EC),
                    textSecondary = Color(0xFF8D99AE),
                    accent = Color(0xFFEC7A2A),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x2CEC7A2A),
                    accentText = Color(0xFFF59A58),
                    homeAccent = Color(0xFF4AA6EC),
                    homeSoft = Color(0x264AA6EC),
                    publicAccent = Color(0xFFEC7A2A),
                    publicSoft = Color(0x2AEC7A2A),
                    parkingAccent = Color(0xFFEAC697),
                    parkingSoft = Color(0x24EAC697),
                    okAccent = Color(0xFF4AA6EC),
                    okSoft = Color(0x264AA6EC),
                    warnAccent = Color(0xFFF59A58),
                    warnSoft = Color(0x2AEC7A2A),
                    dangerAccent = Color(0xFFFF6B63),
                    dangerSoft = Color(0x2CE04B42),
                    glassSurface = Color(0xDE121722),
                    glassBorder = Color(0x1EEAC697),
                    previewSwatches = swatches
                )
            }
        }

        // 3 · 极光薄荷 (17/20 Grid · #10221C - #4F635C - #2DD4A3 - #E6FFF7)
        AppColorPalette.GRID_MINT -> {
            val swatches = listOf(
                Color(0xFF10221C), Color(0xFF4F635C), Color(0xFF2DD4A3), Color(0xFFE6FFF7)
            )
            if (!darkTheme) {
                HyperMilePaletteTokens(
                    background = Color(0xFFF4F8F6),
                    surface = Color(0xFFFFFFFF),
                    surfaceSoft = Color(0xFFE7F1ED),
                    hairline = Color(0x1410221C),
                    textPrimary = Color(0xFF10221C),
                    textSecondary = Color(0xFF4F635C),
                    accent = Color(0xFF15A87D),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x222DD4A3),
                    accentText = Color(0xFF0E8A65),
                    homeAccent = Color(0xFF15A87D),
                    homeSoft = Color(0x1E2DD4A3),
                    publicAccent = Color(0xFF10221C),
                    publicSoft = Color(0x1410221C),
                    parkingAccent = Color(0xFF4F635C),
                    parkingSoft = Color(0x1A4F635C),
                    okAccent = Color(0xFF15A87D),
                    okSoft = Color(0x202DD4A3),
                    warnAccent = Color(0xFFD18A1E),
                    warnSoft = Color(0x1CD18A1E),
                    dangerAccent = Color(0xFFD64545),
                    dangerSoft = Color(0x1AD64545),
                    glassSurface = Color(0xE8FFFFFF),
                    glassBorder = Color(0x1610221C),
                    previewSwatches = swatches
                )
            } else {
                HyperMilePaletteTokens(
                    background = Color(0xFF0A1511),
                    surface = Color(0xFF10221C),
                    surfaceSoft = Color(0xFF193129),
                    hairline = Color(0x14E6FFF7),
                    textPrimary = Color(0xFFE6FFF7),
                    textSecondary = Color(0xFF84A398),
                    accent = Color(0xFF2DD4A3),
                    accentOn = Color(0xFF081A14),
                    accentSoft = Color(0x2C2DD4A3),
                    accentText = Color(0xFF4CE4B7),
                    homeAccent = Color(0xFF2DD4A3),
                    homeSoft = Color(0x282DD4A3),
                    publicAccent = Color(0xFF84B5A5),
                    publicSoft = Color(0x2484B5A5),
                    parkingAccent = Color(0xFFB8E8D8),
                    parkingSoft = Color(0x22B8E8D8),
                    okAccent = Color(0xFF2DD4A3),
                    okSoft = Color(0x282DD4A3),
                    warnAccent = Color(0xFFF5C469),
                    warnSoft = Color(0x26F5C469),
                    dangerAccent = Color(0xFFFF7A7A),
                    dangerSoft = Color(0x2AE04B4B),
                    glassSurface = Color(0xDE10221C),
                    glassBorder = Color(0x2C2DD4A3),
                    previewSwatches = swatches
                )
            }
        }

        // 4 · 石板雪膏 (12/20 Marble · #374265 - #718698 - #9AB1BE - #F7F0E6)
        AppColorPalette.MARBLE_SLATE -> {
            val swatches = listOf(
                Color(0xFF374265), Color(0xFF718698), Color(0xFF9AB1BE), Color(0xFFF7F0E6)
            )
            if (!darkTheme) {
                HyperMilePaletteTokens(
                    background = Color(0xFFF7F4EE),
                    surface = Color(0xFFFFFFFF),
                    surfaceSoft = Color(0xFFECE9E2),
                    hairline = Color(0x16374265),
                    textPrimary = Color(0xFF1F263B),
                    textSecondary = Color(0xFF6A7A8C),
                    accent = Color(0xFF374265),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x1C374265),
                    accentText = Color(0xFF374265),
                    homeAccent = Color(0xFF374265),
                    homeSoft = Color(0x18374265),
                    publicAccent = Color(0xFF718698),
                    publicSoft = Color(0x1C718698),
                    parkingAccent = Color(0xFF9AB1BE),
                    parkingSoft = Color(0x229AB1BE),
                    okAccent = Color(0xFF374265),
                    okSoft = Color(0x18374265),
                    warnAccent = Color(0xFFC48224),
                    warnSoft = Color(0x1CC48224),
                    dangerAccent = Color(0xFFC44545),
                    dangerSoft = Color(0x1AC44545),
                    glassSurface = Color(0xEBFFFEFC),
                    glassBorder = Color(0x18374265),
                    previewSwatches = swatches
                )
            } else {
                HyperMilePaletteTokens(
                    background = Color(0xFF0E121D),
                    surface = Color(0xFF171D2E),
                    surfaceSoft = Color(0xFF222B42),
                    hairline = Color(0x16F7F0E6),
                    textPrimary = Color(0xFFF7F0E6),
                    textSecondary = Color(0xFF9AB1BE),
                    accent = Color(0xFF8FA7C7),
                    accentOn = Color(0xFF0E121D),
                    accentSoft = Color(0x2C9AB1BE),
                    accentText = Color(0xFFBDD2E6),
                    homeAccent = Color(0xFF9AB1BE),
                    homeSoft = Color(0x269AB1BE),
                    publicAccent = Color(0xFF718698),
                    publicSoft = Color(0x28718698),
                    parkingAccent = Color(0xFFE2D4C0),
                    parkingSoft = Color(0x24E2D4C0),
                    okAccent = Color(0xFF9AB1BE),
                    okSoft = Color(0x269AB1BE),
                    warnAccent = Color(0xFFE8C078),
                    warnSoft = Color(0x26E8C078),
                    dangerAccent = Color(0xFFEB7D7D),
                    dangerSoft = Color(0x2AC44545),
                    glassSurface = Color(0xDE171D2E),
                    glassBorder = Color(0x1CF7F0E6),
                    previewSwatches = swatches
                )
            }
        }

        // 5 · 冰川电蓝 (13/20 Contours · #04448C - #5286B5 - #00B4D8 - #CAF0F8)
        AppColorPalette.CONTOURS_LAGOON -> {
            val swatches = listOf(
                Color(0xFF04448C), Color(0xFF5286B5), Color(0xFF00B4D8), Color(0xFFCAF0F8)
            )
            if (!darkTheme) {
                HyperMilePaletteTokens(
                    background = Color(0xFFF4F8FB),
                    surface = Color(0xFFFFFFFF),
                    surfaceSoft = Color(0xFFE6F1F7),
                    hairline = Color(0x1404448C),
                    textPrimary = Color(0xFF072445),
                    textSecondary = Color(0xFF57738F),
                    accent = Color(0xFF0462B8),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x2000B4D8),
                    accentText = Color(0xFF0455A1),
                    homeAccent = Color(0xFF009EC0),
                    homeSoft = Color(0x1C00B4D8),
                    publicAccent = Color(0xFF04448C),
                    publicSoft = Color(0x1604448C),
                    parkingAccent = Color(0xFF5286B5),
                    parkingSoft = Color(0x1C5286B5),
                    okAccent = Color(0xFF009EC0),
                    okSoft = Color(0x1C00B4D8),
                    warnAccent = Color(0xFFD48824),
                    warnSoft = Color(0x1CD48824),
                    dangerAccent = Color(0xFFD64545),
                    dangerSoft = Color(0x1AD64545),
                    glassSurface = Color(0xEBFFFFFF),
                    glassBorder = Color(0x1604448C),
                    previewSwatches = swatches
                )
            } else {
                HyperMilePaletteTokens(
                    background = Color(0xFF06111F),
                    surface = Color(0xFF0C1E33),
                    surfaceSoft = Color(0xFF142E4A),
                    hairline = Color(0x16CAF0F8),
                    textPrimary = Color(0xFFEAF8FC),
                    textSecondary = Color(0xFF82A8C9),
                    accent = Color(0xFF00B4D8),
                    accentOn = Color(0xFF031524),
                    accentSoft = Color(0x2C00B4D8),
                    accentText = Color(0xFF4CD6F2),
                    homeAccent = Color(0xFF00B4D8),
                    homeSoft = Color(0x2800B4D8),
                    publicAccent = Color(0xFF6BA2D4),
                    publicSoft = Color(0x266BA2D4),
                    parkingAccent = Color(0xFFCAF0F8),
                    parkingSoft = Color(0x22CAF0F8),
                    okAccent = Color(0xFF38D4EC),
                    okSoft = Color(0x2800B4D8),
                    warnAccent = Color(0xFFF5C469),
                    warnSoft = Color(0x26F5C469),
                    dangerAccent = Color(0xFFFF7A7A),
                    dangerSoft = Color(0x2AD64545),
                    glassSurface = Color(0xDE0C1E33),
                    glassBorder = Color(0x2C00B4D8),
                    previewSwatches = swatches
                )
            }
        }

        // 6 · 暮光星紫 (04/20 Light leak · #0F1C4D - #6D4CE8 - #926267 - #FFD29D)
        AppColorPalette.DUSK_LEAK -> {
            val swatches = listOf(
                Color(0xFF0F1C4D), Color(0xFF6D4CE8), Color(0xFF926267), Color(0xFFFFD29D)
            )
            if (!darkTheme) {
                HyperMilePaletteTokens(
                    background = Color(0xFFF7F6FA),
                    surface = Color(0xFFFFFFFF),
                    surfaceSoft = Color(0xFFECEAF4),
                    hairline = Color(0x140F1C4D),
                    textPrimary = Color(0xFF0F1C4D),
                    textSecondary = Color(0xFF696E8A),
                    accent = Color(0xFF6D4CE8),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x1C6D4CE8),
                    accentText = Color(0xFF5C3BD6),
                    homeAccent = Color(0xFF0F1C4D),
                    homeSoft = Color(0x140F1C4D),
                    publicAccent = Color(0xFF6D4CE8),
                    publicSoft = Color(0x1A6D4CE8),
                    parkingAccent = Color(0xFF926267),
                    parkingSoft = Color(0x1C926267),
                    okAccent = Color(0xFF5C3BD6),
                    okSoft = Color(0x1A6D4CE8),
                    warnAccent = Color(0xFFD48824),
                    warnSoft = Color(0x1CD48824),
                    dangerAccent = Color(0xFFD44252),
                    dangerSoft = Color(0x1AD44252),
                    glassSurface = Color(0xEBFFFFFF),
                    glassBorder = Color(0x160F1C4D),
                    previewSwatches = swatches
                )
            } else {
                HyperMilePaletteTokens(
                    background = Color(0xFF0A0D1D),
                    surface = Color(0xFF121730),
                    surfaceSoft = Color(0xFF1C2345),
                    hairline = Color(0x16FFD29D),
                    textPrimary = Color(0xFFF5F3FA),
                    textSecondary = Color(0xFF939AC2),
                    accent = Color(0xFF8265F5),
                    accentOn = Color(0xFFFFFFFF),
                    accentSoft = Color(0x308265F5),
                    accentText = Color(0xFFA894FF),
                    homeAccent = Color(0xFF8265F5),
                    homeSoft = Color(0x2A8265F5),
                    publicAccent = Color(0xFFC98A91),
                    publicSoft = Color(0x28C98A91),
                    parkingAccent = Color(0xFFFFD29D),
                    parkingSoft = Color(0x24FFD29D),
                    okAccent = Color(0xFFA894FF),
                    okSoft = Color(0x2A8265F5),
                    warnAccent = Color(0xFFFFD29D),
                    warnSoft = Color(0x26FFD29D),
                    dangerAccent = Color(0xFFFF7588),
                    dangerSoft = Color(0x2AD44252),
                    glassSurface = Color(0xDE121730),
                    glassBorder = Color(0x308265F5),
                    previewSwatches = swatches
                )
            }
        }
    }
}

private val HyperMileTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 33.sp,
        lineHeight = 39.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.8).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = TextStyle(
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.5.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 13.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.35.sp
    )
)

/**
 * Craft Mode Tokens:
 * - Light: Ramp Ledger (#FFFFFF canvas, #F4F2F0 warm stone, #0C0A08 ink, #E4F222 acid lime CTA)
 * - Dark: Linear Cockpit (#010102 anchor, #0F1011/#141516 ladder, #23252A hairline, #5E6AD2 lavender CTA)
 */
fun resolveCraftPaletteTokens(darkTheme: Boolean): HyperMilePaletteTokens {
    val swatches = listOf(
        Color(0xFFFFFFFF), Color(0xFFF4F2F0), Color(0xFFE4F222), Color(0xFF010102), Color(0xFF5E6AD2)
    )
    return if (!darkTheme) {
        HyperMilePaletteTokens(
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFF4F2F0),
            surfaceSoft = Color(0xFFF4F2F0),
            hairline = Color(0xFFE5E7EB),
            textPrimary = Color(0xFF0C0A08),
            textSecondary = Color(0xFF6D6C6B),
            accent = Color(0xFFE4F222),
            accentOn = Color(0xFF0C0A08),
            accentSoft = Color(0x38E4F222),
            accentText = Color(0xFF0C0A08),
            homeAccent = Color(0xFF1A1919),
            homeSoft = Color(0x141A1919),
            publicAccent = Color(0xFF8C8A87),
            publicSoft = Color(0x1A8C8A87),
            parkingAccent = Color(0xFFC5D214),
            parkingSoft = Color(0x33E4F222),
            okAccent = Color(0xFF0C0A08),
            okSoft = Color(0xFFE4F222),
            warnAccent = Color(0xFF9A6300),
            warnSoft = Color(0x26D97706),
            dangerAccent = Color(0xFFC8281C),
            dangerSoft = Color(0x1CC8281C),
            glassSurface = Color(0xFFFFFFFF),
            glassBorder = Color(0xFFE5E7EB),
            previewSwatches = swatches
        )
    } else {
        HyperMilePaletteTokens(
            background = Color(0xFF010102),
            surface = Color(0xFF0F1011),
            surfaceSoft = Color(0xFF141516),
            hairline = Color(0xFF23252A),
            textPrimary = Color(0xFFF7F8F8),
            textSecondary = Color(0xFF8A8F98),
            accent = Color(0xFF5E6AD2),
            accentOn = Color(0xFFFFFFFF),
            accentSoft = Color(0x265E6AD2),
            accentText = Color(0xFF828FFF),
            homeAccent = Color(0xFF5E6AD2),
            homeSoft = Color(0x265E6AD2),
            publicAccent = Color(0xFF8A8F98),
            publicSoft = Color(0x228A8F98),
            parkingAccent = Color(0xFF4B4E57),
            parkingSoft = Color(0x264B4E57),
            okAccent = Color(0xFF828FFF),
            okSoft = Color(0x245E6AD2),
            warnAccent = Color(0xFFE5A93C),
            warnSoft = Color(0x24E5A93C),
            dangerAccent = Color(0xFFF0625D),
            dangerSoft = Color(0x26F0625D),
            glassSurface = Color(0xFF0F1011),
            glassBorder = Color(0xFF23252A),
            previewSwatches = swatches
        )
    }
}

val LocalAppDarkTheme = compositionLocalOf { false }
val LocalAppPalette = compositionLocalOf { resolvePaletteTokens(AppColorPalette.FLAME_EMBER, false) }
val LocalAppUiStyle = compositionLocalOf { AppUiStyle.CRAFT }

@Composable
fun HyperMileTheme(
    palette: AppColorPalette = AppColorPalette.FLAME_EMBER,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    uiStyle: AppUiStyle = AppUiStyle.CRAFT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val tokens = when (uiStyle) {
        AppUiStyle.CRAFT -> resolveCraftPaletteTokens(darkTheme)
        AppUiStyle.CLASSIC -> resolvePaletteTokens(palette, darkTheme)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.accentOn,
            primaryContainer = tokens.accentSoft,
            onPrimaryContainer = tokens.accentText,
            secondary = tokens.homeAccent,
            onSecondary = tokens.background,
            secondaryContainer = tokens.homeSoft,
            onSecondaryContainer = tokens.textPrimary,
            tertiary = tokens.parkingAccent,
            onTertiary = tokens.background,
            tertiaryContainer = tokens.parkingSoft,
            onTertiaryContainer = tokens.textPrimary,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceSoft,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.hairline,
            outlineVariant = tokens.hairline,
            error = tokens.dangerAccent,
            errorContainer = tokens.dangerSoft
        )
    } else {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.accentOn,
            primaryContainer = tokens.accentSoft,
            onPrimaryContainer = tokens.accentText,
            secondary = tokens.homeAccent,
            onSecondary = Color.White,
            secondaryContainer = tokens.homeSoft,
            onSecondaryContainer = tokens.textPrimary,
            tertiary = tokens.parkingAccent,
            onTertiary = Color.White,
            tertiaryContainer = tokens.parkingSoft,
            onTertiaryContainer = tokens.textPrimary,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceSoft,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.hairline,
            outlineVariant = tokens.hairline,
            error = tokens.dangerAccent,
            errorContainer = tokens.dangerSoft
        )
    }

    CompositionLocalProvider(
        LocalAppDarkTheme provides darkTheme,
        LocalAppPalette provides tokens,
        LocalAppUiStyle provides uiStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HyperMileTypography,
            content = content
        )
    }
}
