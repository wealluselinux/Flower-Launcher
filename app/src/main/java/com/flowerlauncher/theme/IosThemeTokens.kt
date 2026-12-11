package com.flowerlauncher.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class IosThemeTokens(
    val era: IosEra,
    val iconSize: Dp,
    val iconCornerRadius: Dp,
    val iconLabelSize: TextUnit,
    val gridHorizontalPadding: Dp,
    val gridVerticalSpacing: Dp,
    val dockCornerRadius: Dp,
    val dockHorizontalPadding: Dp,
    val dockBottomPadding: Dp,
    val glassSurfaceColor: Color,
    val glassSecondarySurfaceColor: Color,
    val glassHighlightColor: Color,
    val glassBorderStartColor: Color,
    val glassBorderEndColor: Color,
    val glassBorderWidth: Dp,
    val overlayScrimColor: Color,
    val accentColor: Color,
    val iconSheenAlpha: Float,
    val wallpaperStops: List<Color>,
    val wallpaperOrbPrimary: Color,
    val wallpaperOrbSecondary: Color,
    val isLiquidGlass: Boolean
)

fun tokensForEra(era: IosEra): IosThemeTokens = when (era) {
    IosEra.IOS_10 -> IosThemeTokens(
        era = IosEra.IOS_10,
        iconSize = 56.dp,
        iconCornerRadius = 12.5.dp,
        iconLabelSize = 11.sp,
        gridHorizontalPadding = 16.dp,
        gridVerticalSpacing = 12.dp,
        dockCornerRadius = 18.dp,
        dockHorizontalPadding = 10.dp,
        dockBottomPadding = 10.dp,
        glassSurfaceColor = Color(0x66F0F6FC),
        glassSecondarySurfaceColor = Color(0x52DCE8F5),
        glassHighlightColor = Color(0x66FFFFFF),
        glassBorderStartColor = Color(0x59FFFFFF),
        glassBorderEndColor = Color(0x22FFFFFF),
        glassBorderWidth = 0.8.dp,
        overlayScrimColor = Color(0x88081C2E),
        accentColor = Color(0xFF007AFF),
        iconSheenAlpha = 0.05f,
        wallpaperStops = listOf(
            Color(0xFF003B5C),
            Color(0xFF006D8F),
            Color(0xFF0FA3B1),
            Color(0xFF88D4E6)
        ),
        wallpaperOrbPrimary = Color(0xFF67E8F9),
        wallpaperOrbSecondary = Color(0xFF38BDF8),
        isLiquidGlass = false
    )

    IosEra.IOS_11 -> IosThemeTokens(
        era = IosEra.IOS_11,
        iconSize = 56.dp,
        iconCornerRadius = 13.dp,
        iconLabelSize = 11.sp,
        gridHorizontalPadding = 16.dp,
        gridVerticalSpacing = 13.dp,
        dockCornerRadius = 22.dp,
        dockHorizontalPadding = 12.dp,
        dockBottomPadding = 12.dp,
        glassSurfaceColor = Color(0x5EECEFF4),
        glassSecondarySurfaceColor = Color(0x4ADCE2EB),
        glassHighlightColor = Color(0x59FFFFFF),
        glassBorderStartColor = Color(0x55FFFFFF),
        glassBorderEndColor = Color(0x20FFFFFF),
        glassBorderWidth = 0.9.dp,
        overlayScrimColor = Color(0x8A0E1B2A),
        accentColor = Color(0xFF007AFF),
        iconSheenAlpha = 0.06f,
        wallpaperStops = listOf(
            Color(0xFF0D4F6C),
            Color(0xFF1A8A9D),
            Color(0xFF70C1B3),
            Color(0xFFE9C496)
        ),
        wallpaperOrbPrimary = Color(0xFF5EEAD4),
        wallpaperOrbSecondary = Color(0xFFFDE68A),
        isLiquidGlass = false
    )

    IosEra.IOS_12 -> IosThemeTokens(
        era = IosEra.IOS_12,
        iconSize = 57.dp,
        iconCornerRadius = 13.5.dp,
        iconLabelSize = 11.5.sp,
        gridHorizontalPadding = 16.dp,
        gridVerticalSpacing = 13.dp,
        dockCornerRadius = 24.dp,
        dockHorizontalPadding = 13.dp,
        dockBottomPadding = 12.dp,
        glassSurfaceColor = Color(0x52EEF1F8),
        glassSecondarySurfaceColor = Color(0x40DDE2F0),
        glassHighlightColor = Color(0x4DFFFFFF),
        glassBorderStartColor = Color(0x55FFFFFF),
        glassBorderEndColor = Color(0x22FFFFFF),
        glassBorderWidth = 0.9.dp,
        overlayScrimColor = Color(0x8C150F2B),
        accentColor = Color(0xFF0A84FF),
        iconSheenAlpha = 0.06f,
        wallpaperStops = listOf(
            Color(0xFF1B1464),
            Color(0xFF6F1E51),
            Color(0xFFEA2027),
            Color(0xFFF79F1F)
        ),
        wallpaperOrbPrimary = Color(0xFFEC4899),
        wallpaperOrbSecondary = Color(0xFFFB923C),
        isLiquidGlass = false
    )

    IosEra.IOS_13 -> IosThemeTokens(
        era = IosEra.IOS_13,
        iconSize = 58.dp,
        iconCornerRadius = 13.5.dp,
        iconLabelSize = 11.5.sp,
        gridHorizontalPadding = 17.dp,
        gridVerticalSpacing = 14.dp,
        dockCornerRadius = 26.dp,
        dockHorizontalPadding = 14.dp,
        dockBottomPadding = 14.dp,
        glassSurfaceColor = Color(0x521B2233),
        glassSecondarySurfaceColor = Color(0x42141A29),
        glassHighlightColor = Color(0x30FFFFFF),
        glassBorderStartColor = Color(0x4DFFFFFF),
        glassBorderEndColor = Color(0x1AFFFFFF),
        glassBorderWidth = 1.dp,
        overlayScrimColor = Color(0x94070B14),
        accentColor = Color(0xFF0A84FF),
        iconSheenAlpha = 0.07f,
        wallpaperStops = listOf(
            Color(0xFF090E1A),
            Color(0xFF0F3D4C),
            Color(0xFF1D4E89),
            Color(0xFF7B2869)
        ),
        wallpaperOrbPrimary = Color(0xFF2DD4BF),
        wallpaperOrbSecondary = Color(0xFFF43F5E),
        isLiquidGlass = false
    )

    IosEra.IOS_14 -> IosThemeTokens(
        era = IosEra.IOS_14,
        iconSize = 58.dp,
        iconCornerRadius = 14.dp,
        iconLabelSize = 11.5.sp,
        gridHorizontalPadding = 17.dp,
        gridVerticalSpacing = 14.dp,
        dockCornerRadius = 27.dp,
        dockHorizontalPadding = 14.dp,
        dockBottomPadding = 14.dp,
        glassSurfaceColor = Color(0x4AE6ECF5),
        glassSecondarySurfaceColor = Color(0x38CFD9EB),
        glassHighlightColor = Color(0x42FFFFFF),
        glassBorderStartColor = Color(0x52FFFFFF),
        glassBorderEndColor = Color(0x1FFFFFFF),
        glassBorderWidth = 1.dp,
        overlayScrimColor = Color(0x8C121426),
        accentColor = Color(0xFFFF6B4A),
        iconSheenAlpha = 0.08f,
        wallpaperStops = listOf(
            Color(0xFF162447),
            Color(0xFF1F4068),
            Color(0xFFE43F5A),
            Color(0xFFFFA36C)
        ),
        wallpaperOrbPrimary = Color(0xFFFB7185),
        wallpaperOrbSecondary = Color(0xFF38BDF8),
        isLiquidGlass = false
    )

    IosEra.IOS_15 -> IosThemeTokens(
        era = IosEra.IOS_15,
        iconSize = 58.dp,
        iconCornerRadius = 14.dp,
        iconLabelSize = 11.5.sp,
        gridHorizontalPadding = 18.dp,
        gridVerticalSpacing = 14.dp,
        dockCornerRadius = 28.dp,
        dockHorizontalPadding = 14.dp,
        dockBottomPadding = 14.dp,
        glassSurfaceColor = Color(0x48EDF1FA),
        glassSecondarySurfaceColor = Color(0x38D9E2F5),
        glassHighlightColor = Color(0x45FFFFFF),
        glassBorderStartColor = Color(0x58FFFFFF),
        glassBorderEndColor = Color(0x22FFFFFF),
        glassBorderWidth = 1.dp,
        overlayScrimColor = Color(0x8A0E162B),
        accentColor = Color(0xFF38BDF8),
        iconSheenAlpha = 0.08f,
        wallpaperStops = listOf(
            Color(0xFF1E3A8A),
            Color(0xFF3B82F6),
            Color(0xFF8B5CF6),
            Color(0xFFF472B6)
        ),
        wallpaperOrbPrimary = Color(0xFF93C5FD),
        wallpaperOrbSecondary = Color(0xFFF9A8D4),
        isLiquidGlass = false
    )

    IosEra.IOS_16 -> IosThemeTokens(
        era = IosEra.IOS_16,
        iconSize = 58.dp,
        iconCornerRadius = 14.dp,
        iconLabelSize = 11.5.sp,
        gridHorizontalPadding = 18.dp,
        gridVerticalSpacing = 14.dp,
        dockCornerRadius = 28.dp,
        dockHorizontalPadding = 14.dp,
        dockBottomPadding = 14.dp,
        glassSurfaceColor = Color(0x47E8EDF5),
        glassSecondarySurfaceColor = Color(0x38D6DFEC),
        glassHighlightColor = Color(0x40FFFFFF),
        glassBorderStartColor = Color(0x55FFFFFF),
        glassBorderEndColor = Color(0x1FFFFFFF),
        glassBorderWidth = 1.dp,
        overlayScrimColor = Color(0x8A0D1224),
        accentColor = Color(0xFF0A84FF),
        iconSheenAlpha = 0.08f,
        wallpaperStops = listOf(
            Color(0xFF0F2057),
            Color(0xFF3A1C71),
            Color(0xFFD76D77),
            Color(0xFFFFAF7B)
        ),
        wallpaperOrbPrimary = Color(0xFF60A5FA),
        wallpaperOrbSecondary = Color(0xFFF472B6),
        isLiquidGlass = false
    )

    IosEra.IOS_17 -> IosThemeTokens(
        era = IosEra.IOS_17,
        iconSize = 60.dp,
        iconCornerRadius = 15.dp,
        iconLabelSize = 12.sp,
        gridHorizontalPadding = 16.dp,
        gridVerticalSpacing = 16.dp,
        dockCornerRadius = 31.dp,
        dockHorizontalPadding = 14.dp,
        dockBottomPadding = 16.dp,
        glassSurfaceColor = Color(0x4DF5F2FA),
        glassSecondarySurfaceColor = Color(0x3AE6E1F2),
        glassHighlightColor = Color(0x52FFFFFF),
        glassBorderStartColor = Color(0x66FFFFFF),
        glassBorderEndColor = Color(0x28E0D4FF),
        glassBorderWidth = 1.dp,
        overlayScrimColor = Color(0x8F141026),
        accentColor = Color(0xFF5E5CE6),
        iconSheenAlpha = 0.12f,
        wallpaperStops = listOf(
            Color(0xFF1A103D),
            Color(0xFF4C1D95),
            Color(0xFFBE185D),
            Color(0xFFF59E0B)
        ),
        wallpaperOrbPrimary = Color(0xFFA78BFA),
        wallpaperOrbSecondary = Color(0xFFFB7185),
        isLiquidGlass = false
    )

    IosEra.IOS_18 -> IosThemeTokens(
        era = IosEra.IOS_18,
        iconSize = 60.dp,
        iconCornerRadius = 15.5.dp,
        iconLabelSize = 12.sp,
        gridHorizontalPadding = 17.dp,
        gridVerticalSpacing = 16.dp,
        dockCornerRadius = 32.dp,
        dockHorizontalPadding = 13.dp,
        dockBottomPadding = 16.dp,
        glassSurfaceColor = Color(0x451D263B),
        glassSecondarySurfaceColor = Color(0x35162033),
        glassHighlightColor = Color(0x4DFFFFFF),
        glassBorderStartColor = Color(0x70FFFFFF),
        glassBorderEndColor = Color(0x35818CF8),
        glassBorderWidth = 1.1.dp,
        overlayScrimColor = Color(0x8F090F1E),
        accentColor = Color(0xFF6366F1),
        iconSheenAlpha = 0.15f,
        wallpaperStops = listOf(
            Color(0xFF0A0F2C),
            Color(0xFF1E1B4B),
            Color(0xFF0F766E),
            Color(0xFF4338CA)
        ),
        wallpaperOrbPrimary = Color(0xFF34D399),
        wallpaperOrbSecondary = Color(0xFF818CF8),
        isLiquidGlass = false
    )

    IosEra.IOS_26 -> IosThemeTokens(
        era = IosEra.IOS_26,
        iconSize = 60.dp,
        iconCornerRadius = 16.5.dp,
        iconLabelSize = 12.sp,
        gridHorizontalPadding = 18.dp,
        gridVerticalSpacing = 16.dp,
        dockCornerRadius = 35.dp,
        dockHorizontalPadding = 12.dp,
        dockBottomPadding = 16.dp,
        glassSurfaceColor = Color(0x2EFFFFFF),
        glassSecondarySurfaceColor = Color(0x22D6F4FF),
        glassHighlightColor = Color(0x78FFFFFF),
        glassBorderStartColor = Color(0xB8FFFFFF),
        glassBorderEndColor = Color(0x5580E8FF),
        glassBorderWidth = 1.35.dp,
        overlayScrimColor = Color(0x78071626),
        accentColor = Color(0xFF32D2FF),
        iconSheenAlpha = 0.24f,
        wallpaperStops = listOf(
            Color(0xFF041C2C),
            Color(0xFF0B3B5B),
            Color(0xFF0E7490),
            Color(0xFF312E81)
        ),
        wallpaperOrbPrimary = Color(0xFF38BDF8),
        wallpaperOrbSecondary = Color(0xFF818CF8),
        isLiquidGlass = true
    )
}
