package com.example.c001apk.compose.ui.theme

import android.app.Activity
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.Q
import android.os.Build.VERSION_CODES.S
import androidx.annotation.FloatRange
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.constant.Constants.seedColors
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme

val IosShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

enum class ColorSchemeMode {
    LIGHT,
    DARK,
    BLACK
}

@Composable
fun C001apkComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeType: ThemeType = ThemeType.Default,
    seedColor: String? = null,
    materialYou: Boolean = true,
    pureBlack: Boolean = false,
    paletteStyle: Int = 0,
    fontScale: Float = 1.00f,
    contentScale: Float = 1.00f,
    content: @Composable () -> Unit
) {

    val colorSchemeMode =
        when (darkTheme) {
            true -> when (pureBlack) {
                true -> ColorSchemeMode.BLACK
                false -> ColorSchemeMode.DARK
            }

            false -> ColorSchemeMode.LIGHT
        }

    val iosColors = when (colorSchemeMode) {
        ColorSchemeMode.LIGHT -> LightIosColors
        ColorSchemeMode.DARK -> DarkIosColors
        ColorSchemeMode.BLACK -> PureBlackIosColors
    }

    val baseColorScheme = if (SDK_INT >= S && materialYou) {
        val context = LocalContext.current
        when (colorSchemeMode) {
            ColorSchemeMode.LIGHT -> dynamicLightColorScheme(context)
            ColorSchemeMode.DARK -> dynamicDarkColorScheme(context)
            ColorSchemeMode.BLACK -> dynamicDarkColorScheme(context).toAmoled()
        }
    } else {
        val customSeed = seedColor?.trim()
            ?.takeIf { it.length == 6 || it.length == 8 }
            ?.let { hex -> (if (hex.length == 6) "FF$hex" else hex).toLongOrNull(16) }
        val color = Color(
            seedColors.getOrNull(ThemeType.entries.indexOf(themeType))
                ?: customSeed
                ?: seedColors[0]
        )
        val style = PaletteStyle.entries.getOrElse(paletteStyle) { PaletteStyle.TonalSpot }
        when (colorSchemeMode) {
            ColorSchemeMode.LIGHT ->
                rememberDynamicColorScheme(color, false, style = style)

            ColorSchemeMode.DARK ->
                rememberDynamicColorScheme(color, true, style = style)

            ColorSchemeMode.BLACK ->
                rememberDynamicColorScheme(
                    color,
                    true,
                    style = style
                ).toAmoled()
        }
    }

    val tunedColorScheme = if (!materialYou && themeType == ThemeType.Default) {
        when (colorSchemeMode) {
            ColorSchemeMode.LIGHT -> baseColorScheme.copy(
                primary = Color(0xFF0F9D58),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD7F5E3),
                onPrimaryContainer = Color(0xFF064E2B),
            )

            ColorSchemeMode.DARK -> baseColorScheme.copy(
                primary = Color(0xFF30D158),
                onPrimary = Color(0xFF00210E),
                primaryContainer = Color(0xFF0B4624),
                onPrimaryContainer = Color(0xFFD7F5E3),
            )

            ColorSchemeMode.BLACK -> baseColorScheme.copy(
                primary = Color(0xFF28B84C),
                onPrimary = Color(0xFF001C0B),
                primaryContainer = Color(0xFF09361C),
                onPrimaryContainer = Color(0xFFC2EED2),
            )
        }
    } else {
        baseColorScheme
    }

    val colorScheme = tunedColorScheme.applyIosSurfaces(iosColors)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            if (SDK_INT < 35) {
                @Suppress("DEPRECATION")
                window.statusBarColor = Color.Transparent.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.Transparent.toArgb()
            }
            if (SDK_INT in Q..34) {
                @Suppress("DEPRECATION")
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars =
                !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = IosShapes,
        content = {
            CompositionLocalProvider(
                LocalIosColors provides iosColors,
                LocalDensity provides Density(
                    LocalDensity.current.density * contentScale,
                    LocalDensity.current.fontScale * fontScale,
                )
            ) {
                content()
            }
        }
    )

}

internal fun ColorScheme.applyIosSurfaces(ios: IosColors): ColorScheme = copy(
    background = ios.bgGrouped,
    onBackground = ios.labelPrimary,
    surface = ios.bgGrouped,
    onSurface = ios.labelPrimary,
    surfaceVariant = ios.surfaceElevated,
    onSurfaceVariant = ios.labelSecondary,
    surfaceContainerLowest = ios.bgCanvas,
    surfaceContainerLow = ios.bgGrouped,
    surfaceContainer = ios.surfaceCard,
    surfaceContainerHigh = ios.surfaceCard,
    surfaceContainerHighest = ios.surfaceElevated,
    outline = ios.labelSecondary,
    outlineVariant = ios.separatorHairline,
    error = ios.accentRed,
    surfaceTint = Color.Transparent,
)

fun Color.darken(fraction: Float = 0.5f): Color =
    Color(toArgb().blend(Color.Black.toArgb(), fraction))

fun Int.blend(
    color: Int,
    @FloatRange(from = 0.0, to = 1.0) fraction: Float = 0.5f,
): Int = ColorUtils.blendARGB(this, color, fraction)

fun ColorScheme.toAmoled(): ColorScheme {
    return copy(
        primaryContainer = primaryContainer.darken(0.3f),
        secondaryContainer = secondaryContainer.darken(0.3f),
        tertiaryContainer = tertiaryContainer.darken(0.3f),
        inverseSurface = inverseSurface.darken(0.4f),
    ).applyIosSurfaces(PureBlackIosColors)
}