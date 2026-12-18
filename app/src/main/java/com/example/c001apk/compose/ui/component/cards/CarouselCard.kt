package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.LocalIosColors
import kotlinx.coroutines.delay

/**
 * Created by bggRGjQaUbCoE on 2024/6/3
 */
@Composable
fun CarouselCard(
    modifier: Modifier = Modifier,
    entities: List<HomeFeedResponse.Entities>?,
    onOpenLink: (String, String) -> Unit
) {
    val ios = LocalIosColors.current
    val cardShape = RoundedCornerShape(IosRadii.Card)

    entities?.takeIf { it.isNotEmpty() }?.let { list ->
        val dataList = remember(list) {
            if (list.size > 1) {
                buildList(list.size + 2) {
                    add(list.last())
                    addAll(list)
                    add(list.first())
                }
            } else {
                list
            }
        }
        val scrimBrush = remember(ios.mediaViewerBackdrop) {
            Brush.verticalGradient(
                colors = listOf(
                    ios.mediaViewerBackdrop.copy(alpha = 0f),
                    ios.mediaViewerBackdrop.copy(alpha = 0.34f),
                )
            )
        }

        val pagerState =
            rememberPagerState(initialPage = if (list.size > 1) 1 else 0) { dataList.size }

        if (list.size > 1) {
            LaunchedEffect(pagerState.currentPage) {
                if (pagerState.currentPage == 0) {
                    delay(500)
                    pagerState.scrollToPage(pagerState.pageCount - 2)
                } else if (pagerState.currentPage == pagerState.pageCount - 1) {
                    delay(500)
                    pagerState.scrollToPage(1)
                }
            }
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(cardShape)
                .background(ios.artworkPlaceholder, cardShape)
                .border(0.5.dp, ios.artworkBorder, cardShape)
        ) {
            HorizontalPager(
                modifier = Modifier.fillMaxWidth(),
                state = pagerState,
                beyondViewportPageCount = if (list.size > 1) 1 else 0,
            ) { index ->
                val item = dataList[index]
                CoilLoader(
                    url = item.pic,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f)
                        .clickable {
                            onOpenLink(
                                item.url.orEmpty(),
                                item.title
                                    ?.replace("_首页轮播", EMPTY_STRING)
                                    .orEmpty()
                            )
                        },
                )
            }

            if (pagerState.pageCount > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(scrimBrush)
                )
                CardIndicator(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 10.dp, end = 12.dp),
                    pagerState = pagerState,
                    isCarousel = true,
                    defColor = ios.mediaOverlayContent.copy(alpha = 0.45f),
                    selectedColor = ios.mediaOverlayContent,
                )
            }
        }
    }
}
