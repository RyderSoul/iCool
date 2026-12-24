package com.example.c001apk.compose.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

@Immutable
data class IosColors(
    val isDark: Boolean,
    val isPureBlack: Boolean,
    val bgCanvas: Color,
    val bgGrouped: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceSecondaryFill: Color,
    val labelPrimary: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val separatorHairline: Color,
    val cardBorder: Color,
    val artworkBorder: Color,
    val artworkPlaceholder: Color,
    val imageScrim: Color,
    val swatchBorder: Color,
    val mediaViewerBackdrop: Color,
    val mediaViewerSurface: Color,
    val mediaOverlayScrim: Color,
    val mediaOverlayContent: Color,
    val glassTintBar: Color,
    val glassTintSurface: Color,
    val hazeTintBar: Color,
    val hazeTintSurface: Color,
    val glassBorderOuter: Color,
    val glassHighlightTop: Color,
    val glassHighlightBottom: Color,
    val dockLensFill: Color,
    val dockLensBorder: Color,
    val accentBlue: Color,
    val accentGreen: Color,
    val accentRed: Color,
    val accentOrange: Color,
    val accentPurple: Color,
    val accentTeal: Color,
    val accentPink: Color,
    val accentIndigo: Color,
)

val LightIosColors = IosColors(
    isDark = false,
    isPureBlack = false,
    bgCanvas = Color(0xFFFFFFFF),
    bgGrouped = Color(0xFFF2F2F7),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF2F2F7),
    surfaceSecondaryFill = Color(0xFFEBEBF0),
    labelPrimary = Color(0xFF000000),
    labelSecondary = Color(0xBD3C3C43),
    labelTertiary = Color(0x523C3C43),
    separatorHairline = Color(0x383C3C43),
    cardBorder = Color(0x0F000000),
    artworkBorder = Color(0x14000000),
    artworkPlaceholder = Color(0xFFE5E5EA),
    imageScrim = Color.Transparent,
    swatchBorder = Color(0x1F000000),
    mediaViewerBackdrop = Color(0xFF000000),
    mediaViewerSurface = Color(0xC71A1A1E),
    mediaOverlayScrim = Color(0x99000000),
    mediaOverlayContent = Color(0xFFFFFFFF),
    glassTintBar = Color(0xF2FAFAFC),
    glassTintSurface = Color(0xDBFFFFFF),
    hazeTintBar = Color(0xA8FAFAFC),
    hazeTintSurface = Color(0x8CFFFFFF),
    glassBorderOuter = Color(0x14000000),
    glassHighlightTop = Color(0xCCFFFFFF),
    glassHighlightBottom = Color(0x38FFFFFF),
    dockLensFill = Color(0xEBFFFFFF),
    dockLensBorder = Color(0x1C000000),
    accentBlue = Color(0xFF007AFF),
    accentGreen = Color(0xFF0F9D58),
    accentRed = Color(0xFFFF3B30),
    accentOrange = Color(0xFFFF9500),
    accentPurple = Color(0xFFAF52DE),
    accentTeal = Color(0xFF32ADE6),
    accentPink = Color(0xFFFF2D55),
    accentIndigo = Color(0xFF5856D6),
)

val DarkIosColors = IosColors(
    isDark = true,
    isPureBlack = false,
    bgCanvas = Color(0xFF121214),
    bgGrouped = Color(0xFF0E0E10),
    surfaceCard = Color(0xFF1C1C1E),
    surfaceElevated = Color(0xFF2C2C2E),
    surfaceSecondaryFill = Color(0xFF3A3A3C),
    labelPrimary = Color(0xFFFFFFFF),
    labelSecondary = Color(0x99EBEBF5),
    labelTertiary = Color(0x52EBEBF5),
    separatorHairline = Color(0x80545458),
    cardBorder = Color(0x1CFFFFFF),
    artworkBorder = Color(0x1FFFFFFF),
    artworkPlaceholder = Color(0xFF2C2C2E),
    imageScrim = Color(0x2D000000),
    swatchBorder = Color(0x2EFFFFFF),
    mediaViewerBackdrop = Color(0xFF000000),
    mediaViewerSurface = Color(0xC71A1A1E),
    mediaOverlayScrim = Color(0xA6000000),
    mediaOverlayContent = Color(0xFFFFFFFF),
    glassTintBar = Color(0xEB1C1C1E),
    glassTintSurface = Color(0xEB242426),
    hazeTintBar = Color(0xB31C1C1E),
    hazeTintSurface = Color(0x991C1C1E),
    glassBorderOuter = Color(0x24FFFFFF),
    glassHighlightTop = Color(0x3DFFFFFF),
    glassHighlightBottom = Color(0x12FFFFFF),
    dockLensFill = Color(0x26FFFFFF),
    dockLensBorder = Color(0x38FFFFFF),
    accentBlue = Color(0xFF0A84FF),
    accentGreen = Color(0xFF30D158),
    accentRed = Color(0xFFFF453A),
    accentOrange = Color(0xFFFF9F0A),
    accentPurple = Color(0xFFBF5AF2),
    accentTeal = Color(0xFF64D2FF),
    accentPink = Color(0xFFFF375F),
    accentIndigo = Color(0xFF5E5CE6),
)

val PureBlackIosColors = IosColors(
    isDark = true,
    isPureBlack = true,
    bgCanvas = Color(0xFF000000),
    bgGrouped = Color(0xFF000000),
    surfaceCard = Color(0xFF0C0C0E),
    surfaceElevated = Color(0xFF16161A),
    surfaceSecondaryFill = Color(0xFF1E1E22),
    labelPrimary = Color(0xF5FFFFFF),
    labelSecondary = Color(0x94EBEBF5),
    labelTertiary = Color(0x4AEBEBF5),
    separatorHairline = Color(0x2EFFFFFF),
    cardBorder = Color(0x26FFFFFF),
    artworkBorder = Color(0x1FFFFFFF),
    artworkPlaceholder = Color(0xFF16161A),
    imageScrim = Color(0x33000000),
    swatchBorder = Color(0x33FFFFFF),
    mediaViewerBackdrop = Color(0xFF000000),
    mediaViewerSurface = Color(0xCC121216),
    mediaOverlayScrim = Color(0xB3000000),
    mediaOverlayContent = Color(0xF5FFFFFF),
    glassTintBar = Color(0xF00C0C0E),
    glassTintSurface = Color(0xEE141416),
    hazeTintBar = Color(0xBF0A0A0C),
    hazeTintSurface = Color(0xB30A0A0C),
    glassBorderOuter = Color(0x24FFFFFF),
    glassHighlightTop = Color(0x2EFFFFFF),
    glassHighlightBottom = Color(0x0EFFFFFF),
    dockLensFill = Color(0x24FFFFFF),
    dockLensBorder = Color(0x38FFFFFF),
    accentBlue = Color(0xFF0A84FF),
    accentGreen = Color(0xFF30D158),
    accentRed = Color(0xFFFF453A),
    accentOrange = Color(0xFFFF9F0A),
    accentPurple = Color(0xFFBF5AF2),
    accentTeal = Color(0xFF64D2FF),
    accentPink = Color(0xFFFF375F),
    accentIndigo = Color(0xFF5E5CE6),
)

enum class GlassEffectMode(val value: Int) {
    LIGHTWEIGHT(0),
    REALTIME(1),
    OFF(2);

    val isBlurEnabled: Boolean
        get() = this != OFF

    companion object {
        fun fromValue(value: Int): GlassEffectMode =
            entries.firstOrNull { it.value == value } ?: LIGHTWEIGHT
    }
}

/**
 * `true` when the platform offers GPU `RenderEffect` blur (Android 12 / API 31+). Below that Haze
 * can only paint its fallback tint, so glass surfaces skip the Haze node entirely and draw the
 * crisp translucent container colour directly (pixel-identical, but without Haze's per-frame
 * position tracking / invalidation cost).
 */
val IosNativeBlurSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/**
 * The user wants blur AND the device can render it natively. Use this (instead of
 * [GlassEffectMode.isBlurEnabled]) to decide whether to attach `Modifier.haze` / provide
 * [LocalHazeState] on hot screens.
 */
val GlassEffectMode.usesNativeBlur: Boolean
    get() = isBlurEnabled && IosNativeBlurSupported

val LocalIosColors = staticCompositionLocalOf { LightIosColors }

val LocalBottomBarHeight = compositionLocalOf { 0.dp }

val LocalHazeState = compositionLocalOf<HazeState?> { null }

val LocalGlassEffectMode = compositionLocalOf { GlassEffectMode.LIGHTWEIGHT }

object IosRadii {
    val Badge = 6.dp
    val Thumb = 8.dp
    val Media = 12.dp
    val SearchField = 14.dp
    val Card = 18.dp
    val GroupedCard = 24.dp
    val Sheet = 32.dp

    /** Segmented-control container; [SegmentThumb] = Segment − 2 dp inset (concentric). */
    val Segment = 9.dp
    val SegmentThumb = 7.dp

    /** Filled text field (reply sheet, search-like inputs). */
    val Field = 12.dp
}

/** 4-pt spacing grid + semantic spacings, tuned for compact width (≈384 dp). */
object IosSpacing {
    val Xxs = 2.dp
    val Xs = 4.dp
    val S = 6.dp
    val M = 8.dp
    val L = 12.dp
    val Xl = 16.dp
    val Xxl = 20.dp

    /** Text rows / full-bleed lists. */
    val ScreenHorizontal = 16.dp

    /** Outer margin of floating card lists on compact width. */
    val CardListHorizontal = 12.dp
    val CardPadding = 12.dp
    val CardGap = 10.dp
    val SectionGap = 16.dp

    /** Grouped-background band separating post content from the comment section. */
    val SectionBand = 8.dp
}

/** Shared component dimensions. */
object IosDimens {
    /** Compact iOS-style navigation bar (`TopAppBar(expandedHeight = …)`). */
    val NavBarHeight = 50.dp

    /** Floating glass toolbar capsules (detail bottom bar). */
    val ToolbarHeight = 48.dp
    val ToolbarVerticalPadding = 8.dp

    /** Main split floating dock capsule / orb height. */
    val DockHeight = 52.dp

    val AvatarS = 32.dp
    val AvatarFeed = 36.dp
    val AvatarM = 40.dp

    /** Divider inset for grouped rows with a 28 dp squircle icon: 14 + 28 + 12. */
    val GroupedRowIconInset = 54.dp

    /** Visually compact controls extend their hit area to at least this via padding. */
    val MinTouch = 40.dp
    val Hairline = 0.5.dp
}

@Composable
fun IosHairlineDivider(
    modifier: Modifier = Modifier,
    insetStart: Dp = 0.dp,
    insetEnd: Dp = 0.dp,
) {
    Box(
        modifier = modifier
            .padding(start = insetStart, end = insetEnd)
            .fillMaxWidth()
            .height(0.5.dp)
            .background(LocalIosColors.current.separatorHairline)
    )
}

@Composable
fun IosGroupedCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(IosRadii.GroupedCard),
    containerColor: Color = LocalIosColors.current.surfaceCard,
    borderColor: Color = LocalIosColors.current.cardBorder,
    content: @Composable ColumnScope.() -> Unit,
) {
    val labelPrimary = LocalIosColors.current.labelPrimary
    CompositionLocalProvider(LocalContentColor provides labelPrimary) {
        Column(
            modifier = modifier
                .clip(shape)
                .background(containerColor, shape)
                .border(width = 0.5.dp, color = borderColor, shape = shape),
            content = content,
        )
    }
}

@OptIn(ExperimentalHazeApi::class)
fun Modifier.iosHazeChild(
    state: HazeState,
    style: HazeStyle,
    glassMode: GlassEffectMode,
): Modifier = this.hazeChild(
    state = state,
    style = style,
) {
    blurEnabled = glassMode.usesNativeBlur
    inputScale = when (glassMode) {
        GlassEffectMode.LIGHTWEIGHT -> HazeInputScale.Auto
        GlassEffectMode.REALTIME -> HazeInputScale.Fixed(0.62f)
        GlassEffectMode.OFF -> HazeInputScale.None
    }
}

// Glass rim / sheen brushes and shadow colours are theme-polarity constants: allocate them once
// instead of per IosGlassSurface instance (no remember slots, no Brush allocation on recomposition).
private val GlassRimBrushDark = Brush.linearGradient(
    colors = listOf(Color(0x4DFFFFFF), Color(0x0DFFFFFF), Color(0x24FFFFFF))
)
private val GlassRimBrushLight = Brush.linearGradient(
    colors = listOf(Color(0xF2FFFFFF), Color(0x26FFFFFF), Color(0x88FFFFFF))
)
private val GlassSheenBrushDark = Brush.linearGradient(
    colors = listOf(Color(0x16FFFFFF), Color(0x03FFFFFF), Color(0x0AFFFFFF))
)
private val GlassSheenBrushLight = Brush.linearGradient(
    colors = listOf(Color(0x30FFFFFF), Color(0x06FFFFFF), Color(0x16FFFFFF))
)
private val GlassAmbientShadowDark = Color.Black.copy(alpha = 0.36f)
private val GlassAmbientShadowLight = Color.Black.copy(alpha = 0.11f)
private val GlassSpotShadowDark = Color.Black.copy(alpha = 0.44f)
private val GlassSpotShadowLight = Color.Black.copy(alpha = 0.16f)

@Composable
fun IosGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    containerColor: Color = LocalIosColors.current.glassTintBar,
    shadowElevation: Dp = 14.dp,
    blurRadius: Dp = 26.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val ios = LocalIosColors.current
    val hazeState = LocalHazeState.current
    val glassMode = LocalGlassEffectMode.current
    // API < 31: Haze cannot blur and would only paint `fallbackTint` (= containerColor). Skip the
    // Haze child node altogether and paint the same translucent colour ourselves.
    val useHaze = hazeState != null && glassMode.usesNativeBlur

    val specularRimBrush = if (ios.isDark) GlassRimBrushDark else GlassRimBrushLight
    val surfaceSheenBrush = if (ios.isDark) GlassSheenBrushDark else GlassSheenBrushLight
    val effectiveBlurRadius = when (glassMode) {
        GlassEffectMode.LIGHTWEIGHT -> (blurRadius * 0.58f).coerceIn(10.dp, 15.dp)
        GlassEffectMode.REALTIME -> blurRadius.coerceAtMost(22.dp)
        GlassEffectMode.OFF -> 0.dp
    }
    val hazeStyle = remember(ios.bgGrouped, ios.hazeTintSurface, containerColor, effectiveBlurRadius, glassMode) {
        HazeStyle(
            backgroundColor = ios.bgGrouped,
            tint = HazeTint(ios.hazeTintSurface),
            blurRadius = effectiveBlurRadius,
            noiseFactor = if (glassMode == GlassEffectMode.REALTIME) 0.025f else 0f,
            fallbackTint = HazeTint(containerColor),
        )
    }
    val effectiveShadow = if (ios.isPureBlack) 0.dp else shadowElevation

    CompositionLocalProvider(LocalContentColor provides ios.labelPrimary) {
        Box(
            modifier = modifier
                .then(
                    if (effectiveShadow > 0.dp) {
                        // One RenderNode: shadow + outline clip share the same graphics layer
                        // (previously shadow(clip = false) + clip(shape) = two layers).
                        Modifier.shadow(
                            elevation = effectiveShadow,
                            shape = shape,
                            clip = true,
                            ambientColor = if (ios.isDark) GlassAmbientShadowDark else GlassAmbientShadowLight,
                            spotColor = if (ios.isDark) GlassSpotShadowDark else GlassSpotShadowLight,
                        )
                    } else {
                        Modifier.clip(shape)
                    }
                )
                .then(
                    if (useHaze && hazeState != null) {
                        Modifier.iosHazeChild(
                            state = hazeState,
                            style = hazeStyle,
                            glassMode = glassMode,
                        )
                    } else {
                        Modifier
                    }
                )
                // Already clipped to `shape` above: plain rect fills are exact and skip per-shape
                // outline work; container + sheen share a single draw node.
                .drawBehind {
                    if (!useHaze) drawRect(containerColor)
                    drawRect(surfaceSheenBrush)
                }
                .border(width = 1.dp, brush = specularRimBrush, shape = shape),
            content = content,
        )
    }
}

@Composable
fun IosGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    content: @Composable () -> Unit,
) {
    val ios = LocalIosColors.current
    IosGlassSurface(
        modifier = modifier.size(size),
        shape = CircleShape,
        containerColor = ios.glassTintSurface,
        shadowElevation = 8.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
fun IosSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val ios = LocalIosColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (compact) Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 4.dp)
                else Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = if (compact) {
                MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            } else {
                MaterialTheme.typography.titleMedium
            },
            color = if (compact) ios.labelSecondary else ios.labelPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun IosSquircleIcon(
    imageVector: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    iconSize: Dp = 17.dp,
    tint: Color = Color.White,
    contentDescription: String? = null,
) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(backgroundColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun IosTagPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 6.dp, vertical = 1.5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
        )
    }
}
