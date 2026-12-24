/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.app.UiModeManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import com.metrolist.android.extensions.findActivity
import com.metrolist.android.utils.isAndroidTv
import com.metrolist.shared.settings.NocturneSeed
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.ThemePaletteStyle
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.FocusOutlineProvider
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider
import com.metrolist.shared.ui.theme.LocalNocturne
import com.metrolist.shared.ui.theme.LocalPlayerDarkThemeColorScheme
import com.metrolist.shared.ui.theme.MetrolistShapes
import com.metrolist.shared.ui.theme.ThemeColorExtractor
import com.metrolist.shared.ui.theme.animateColorScheme
import com.metrolist.shared.ui.theme.orIfIllegible
import com.metrolist.shared.ui.theme.pureBlack
import com.metrolist.shared.ui.theme.rememberDynamicColorScheme
import com.metrolist.shared.ui.theme.shouldUseSystemDynamicColors
import com.metrolist.shared.ui.theme.themeColorScheme
import timber.log.Timber

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    darkTheme: Boolean = Settings.shared.getCurrentThemeIsDark(),
    pureBlack: Boolean = false,
    themeColor: Color = Color(NocturneSeed),
    themeColorFromArtwork: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    SystemBarIconContrast(darkTheme)
    val isTv = remember(context) { context.isAndroidTv() }

    val nocturne =
        darkTheme && !pureBlack && !dynamicColor && !themeColorFromArtwork &&
            !Settings.shared.materialYouEnabled && themeColor == Color(NocturneSeed) &&
            Settings.shared.themePaletteStyle == ThemePaletteStyle.DYNAMIC
    val scheme = rememberAppColorScheme(darkTheme, themeColor, themeColorFromArtwork, dynamicColor)
    val baseColorScheme = remember(scheme, nocturne) { if (nocturne) scheme.nocturne() else scheme }
    val playerDarkColorScheme =
        if (darkTheme) baseColorScheme else rememberAppColorScheme(true, themeColor, themeColorFromArtwork, dynamicColor)

    val colorScheme =
        remember(baseColorScheme, pureBlack, darkTheme) {
            if (darkTheme && pureBlack) {
                baseColorScheme.pureBlack()
            } else {
                baseColorScheme
            }
        }

    val motionScheme = remember { MotionScheme.expressive() }
    val animatedColorScheme = animateColorScheme(colorScheme, motionScheme)
    val background = colorScheme.surface.toArgb()
    DisposableEffect(context, background) {
        context.findActivity()?.window?.setBackgroundDrawable(background.toDrawable())
        onDispose { }
    }

    CompositionLocalProvider(LocalPlayerDarkThemeColorScheme provides playerDarkColorScheme) {
        MaterialExpressiveTheme(
            colorScheme = animatedColorScheme,
            typography = getAppTypography(),
            shapes = MetrolistShapes,
            motionScheme = motionScheme,
        ) {
            CompositionLocalProvider(LocalIsTv provides isTv, LocalNocturne provides (nocturne && !isTv)) {
                MetrolistHapticsProvider {
                    FocusOutlineProvider(enabled = isTv, content = content)
                }
            }
        }
    }
}

private fun ColorScheme.nocturne() =
    copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceDim = Color.Black,
        surfaceBright = Color(0xFF382D49),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF100D16),
        surfaceContainer = Color(0xFF15121C),
        surfaceContainerHigh = Color(0xFF211A30),
        surfaceContainerHighest = Color(0xFF2C223D),
        surfaceVariant = Color(0xFF251E32),
        surfaceTint = Color(0xFFC084FC),
        primary = Color(0xFFC084FC),
        onPrimary = Color(0xFF21083F),
        primaryContainer = Color(0xFF3B215D),
        onPrimaryContainer = Color(0xFFF3E8FF),
        secondaryContainer = Color(0xFF342051),
        onSecondaryContainer = Color(0xFFE2C9FF),
        onSurface = Color(0xFFF5F3FF),
        onSurfaceVariant = Color(0xFFC9BED9),
        onBackground = Color(0xFFF5F3FF),
        outline = Color(0xFF9285A8),
        outlineVariant = Color(0xFF40334F),
    )

@Composable
private fun rememberAppColorScheme(
    darkTheme: Boolean,
    themeColor: Color,
    themeColorFromArtwork: Boolean,
    dynamicColor: Boolean,
): ColorScheme {
    val context = LocalContext.current
    val contrast = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) rememberSystemContrast(context) else 0f
    if (!dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return rememberDynamicColorScheme(themeColor, darkTheme, themeColorFromArtwork, contrast)
    }
    val paletteStyle = Settings.shared.themePaletteStyle
    val configuration = LocalConfiguration.current
    val wallpaperSeed = colorResource(android.R.color.system_accent1_500)
    return remember(context, configuration, darkTheme, contrast, paletteStyle, wallpaperSeed) {
        val generated = { themeColorScheme(wallpaperSeed, darkTheme, paletteStyle, contrast.toDouble()) }
        if (shouldUseSystemDynamicColors(paletteStyle, wallpaperSeed)) {
            systemDynamicColorScheme(context, darkTheme).orIfIllegible(darkTheme) {
                Timber.w("System dynamic colors are illegible on %s; generating from the wallpaper seed", Build.MANUFACTURER)
                generated()
            }
        } else {
            generated()
        }
    }
}

/** Kept out of [MetrolistTheme], because opening the player or an artist changes these values and would recompose the whole app. */
@Composable
private fun SystemBarIconContrast(darkTheme: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current
    val lightStatusBars = SystemBarAppearance.playerLightStatusBars ?: (!darkTheme && SystemBarAppearance.imageOwners == 0)
    SideEffect {
        context.findActivity()?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = lightStatusBars
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
private fun rememberSystemContrast(context: Context): Float {
    val modeManager = remember(context) { context.getSystemService(UiModeManager::class.java) }
    var contrast by remember(modeManager) { mutableFloatStateOf(modeManager.contrast) }
    DisposableEffect(modeManager) {
        val listener = UiModeManager.ContrastChangeListener { contrast = it }
        modeManager.addContrastChangeListener(context.mainExecutor, listener)
        contrast = modeManager.contrast
        onDispose { modeManager.removeContrastChangeListener(listener) }
    }
    return contrast
}

fun Bitmap.extractThemeColor(): Color = ThemeColorExtractor().extractSeedColor(this)

internal object SystemBarAppearance {
    var imageOwners by mutableIntStateOf(0)
    var playerLightStatusBars by mutableStateOf<Boolean?>(null)
}
