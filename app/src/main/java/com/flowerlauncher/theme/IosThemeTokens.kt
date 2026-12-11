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
