package com.example.c001apk.compose.ui.component.cards

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Created by bggRGjQaUbCoE on 2024/6/5
 */
@Composable
fun CardIndicator(
    modifier: Modifier = Modifier,
    dimension: Dp = 5.dp,
    defWidth: Float = 1.0f,
    selectedWidth: Float = 3.2f,
    defColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    pagerState: PagerState,
    isCarousel: Boolean = false
) {
    val currentPage by remember { derivedStateOf { pagerState.currentPage } }
    val pageCount = maxOf(
        0,
        if (isCarousel) pagerState.pageCount - 2 else pagerState.pageCount
    )

    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(pageCount) { i ->
            val isSelected by remember {
                derivedStateOf {
                    val normalizedPage = if (isCarousel && pageCount > 0) {
                        when (currentPage) {
                            0 -> pageCount - 1
                            pageCount + 1 -> 0
                            else -> currentPage - 1
                        }
                    } else {
                        currentPage
                    }
                    normalizedPage == i
                }
            }
            val color by animateColorAsState(
                targetValue = if (isSelected) selectedColor else defColor,
                animationSpec = tween(durationMillis = 200),
                label = "indicatorColor"
            )
            val width by animateDpAsState(
                targetValue = if (isSelected) dimension * selectedWidth else dimension * defWidth,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "indicatorWidth"
            )

            Box(
                modifier = Modifier
                    .size(height = dimension, width = width)
                    .clip(CircleShape)
                    .background(color = color)
            )
        }
    }
}
