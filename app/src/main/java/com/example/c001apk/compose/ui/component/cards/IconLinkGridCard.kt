package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/5
 */
@Composable
fun IconLinkGridCard(
    modifier: Modifier = Modifier,
    entities: List<HomeFeedResponse.Entities>?,
    onOpenLink: (String, String?) -> Unit
) {
    val ios = LocalIosColors.current
    val cardShape = RoundedCornerShape(IosRadii.Card)

    entities?.takeIf { it.isNotEmpty() }?.let { list ->
        val pageCount = (list.size + 4) / 5
        val pagerState = rememberPagerState { pageCount }

        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(ios.surfaceCard, cardShape)
                .border(0.5.dp, ios.cardBorder, cardShape)
                .padding(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HorizontalPager(
                modifier = Modifier.fillMaxWidth(),
                state = pagerState
            ) { index ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                ) {
                    (0..4).forEach { slot ->
                        val item = list.getOrNull(index * 5 + slot)
                        if (item != null) {
                            IconLinkGridCardItem(
                                modifier = Modifier.weight(1f),
                                pic = item.pic.orEmpty(),
                                url = item.url.orEmpty(),
                                title = item.title.orEmpty(),
                                onOpenLink = onOpenLink
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if (pagerState.pageCount > 1) {
                CardIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp),
                    dimension = 5.dp,
                    defWidth = 1.0f,
                    selectedWidth = 2.8f,
                    defColor = ios.labelTertiary,
                    selectedColor = MaterialTheme.colorScheme.primary,
                    pagerState = pagerState,
                )
            }
        }
    }
}

@Composable
fun IconLinkGridCardItem(
    modifier: Modifier = Modifier,
    pic: String,
    url: String,
    title: String,
    onOpenLink: (String, String?) -> Unit
) {
    val ios = LocalIosColors.current
    val squircleShape = RoundedCornerShape(IosRadii.Media)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                onOpenLink(url, title)
            }
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(squircleShape)
                .background(ios.surfaceElevated, squircleShape)
                .border(0.5.dp, ios.cardBorder, squircleShape),
            contentAlignment = Alignment.Center,
        ) {
            CoilLoader(
                url = pic,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(IosRadii.Thumb))
            )
        }

        Text(
            text = title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = ios.labelPrimary,
        )
    }
}
