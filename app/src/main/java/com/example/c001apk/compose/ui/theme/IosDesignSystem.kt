package com.example.c001apk.compose.ui.theme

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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
    val glassTintBar: Color,
    val glassTintSurface: Color,
    val glassBorderOuter: Color,
    val glassHighlightTop: Color,
    val glassHighlightBottom: Color,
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
    glassTintBar = Color(0xF2FAFAFC),
    glassTintSurface = Color(0xDBFFFFFF),
    glassBorderOuter = Color(0x14000000),
    glassHighlightTop = Color(0xCCFFFFFF),
    glassHighlightBottom = Color(0x38FFFFFF),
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
    glassTintBar = Color(0xEB1C1C1E),
    glassTintSurface = Color(0xEB242426),
    glassBorderOuter = Color(0x24FFFFFF),
    glassHighlightTop = Color(0x3DFFFFFF),
    glassHighlightBottom = Color(0x12FFFFFF),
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
    labelPrimary = Color(0xFFF5FFFFFF),
    labelSecondary = Color(0x94EBEBF5),
    labelTertiary = Color(0x4AEBEBF5),
    separatorHairline = Color(0x2EFFFFFF),
    cardBorder = Color(0x26FFFFFF),
    artworkBorder = Color(0x1FFFFFFF),
    artworkPlaceholder = Color(0xFF16161A),
    glassTintBar = Color(0xF00C0C0E),
    glassTintSurface = Color(0xEE141416),
    glassBorderOuter = Color(0x24FFFFFF),
    glassHighlightTop = Color(0x2EFFFFFF),
    glassHighlightBottom = Color(0x0EFFFFFF),
    accentBlue = Color(0xFF0A84FF),
    accentGreen = Color(0xFF30D158),
    accentRed = Color(0xFFFF453A),
    accentOrange = Color(0xFFFF9F0A),
    accentPurple = Color(0xFFBF5AF2),
    accentTeal = Color(0xFF64D2FF),
    accentPink = Color(0xFFFF375F),
    accentIndigo = Color(0xFF5E5CE6),
)

val LocalIosColors = staticCompositionLocalOf { LightIosColors }

val LocalBottomBarHeight = compositionLocalOf { 0.dp }

val LocalHazeState = compositionLocalOf<HazeState?> { null }

object IosRadii {
    val Badge = 6.dp
    val Thumb = 8.dp
    val Media = 12.dp
    val SearchField = 14.dp
    val Card = 18.dp
    val GroupedCard = 24.dp
    val Sheet = 32.dp
}

object IosSpacing {
    val ScreenHorizontal = 16.dp
    val CardPadding = 14.dp
    val CardGap = 12.dp
    val SectionGap = 24.dp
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
    val specularRimBrush = Brush.linearGradient(
        colors = listOf(
            if (ios.isDark) Color(0x4DFFFFFF) else Color(0xF2FFFFFF),
            if (ios.isDark) Color(0x0DFFFFFF) else Color(0x26FFFFFF),
            if (ios.isDark) Color(0x24FFFFFF) else Color(0x88FFFFFF),
        )
    )
    val surfaceSheenBrush = Brush.linearGradient(
        colors = if (ios.isDark) {
            listOf(Color(0x16FFFFFF), Color(0x03FFFFFF), Color(0x0AFFFFFF))
        } else {
            listOf(Color(0x30FFFFFF), Color(0x06FFFFFF), Color(0x16FFFFFF))
        }
    )
    val hazeStyle = HazeStyle(
        backgroundColor = ios.bgGrouped,
        tint = HazeTint(
            when {
                ios.isPureBlack -> Color(0xA60A0A0C)
                ios.isDark -> Color(0x8C1C1C1E)
                else -> Color(0x7DFFFFFF)
            }
        ),
        blurRadius = blurRadius,
        noiseFactor = 0.05f,
        fallbackTint = HazeTint(containerColor),
    )
    val effectiveShadow = if (ios.isPureBlack) 0.dp else shadowElevation

    CompositionLocalProvider(LocalContentColor provides ios.labelPrimary) {
        Box(
            modifier = modifier
                .then(
                    if (effectiveShadow > 0.dp) {
                        Modifier.shadow(
                            elevation = effectiveShadow,
                            shape = shape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = if (ios.isDark) 0.36f else 0.11f),
                            spotColor = Color.Black.copy(alpha = if (ios.isDark) 0.44f else 0.16f),
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(shape)
                .then(
                    if (hazeState != null) {
                        Modifier.hazeChild(
                            state = hazeState,
                            style = hazeStyle,
                        )
                    } else {
                        Modifier.background(containerColor, shape)
                    }
                )
                .background(surfaceSheenBrush, shape)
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
    trailing: (@Composable () -> Unit)? = null,
) {
    val ios = LocalIosColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ios.labelPrimary,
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
            .padding(horizontal = 8.dp, vertical = 3.dp),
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
