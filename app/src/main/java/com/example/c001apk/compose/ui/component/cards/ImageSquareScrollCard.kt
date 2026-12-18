package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/6
 */
@Composable
fun ImageSquareScrollCard(
    modifier: Modifier = Modifier,
    entities: List<HomeFeedResponse.Entities>?,
    onOpenLink: (String, String?) -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val itemWidth = (maxWidth - 64.dp) / 5f

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = IosSpacing.ScreenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            entities?.forEach {
                item(it.title) {
                    ImageSquareScrollCardItem(
                        pic = it.pic.orEmpty(),
                        url = it.url.orEmpty(),
                        title = it.title.orEmpty(),
                        onOpenLink = onOpenLink,
                        itemWidth = itemWidth,
                    )
                }
            }
        }
    }
}

@Composable
fun ImageSquareScrollCardItem(
    modifier: Modifier = Modifier,
    pic: String,
    url: String,
    title: String,
    onOpenLink: (String, String?) -> Unit,
    itemWidth: Dp,
) {
    val ios = LocalIosColors.current
    val itemShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .size(itemWidth)
            .clip(itemShape)
            .background(ios.artworkPlaceholder, itemShape)
            .border(0.5.dp, ios.artworkBorder, itemShape)
            .clickable {
                onOpenLink(url, title)
            }
    ) {
        CoilLoader(
            url = pic,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ios.mediaViewerBackdrop.copy(alpha = 0.05f),
                            ios.mediaViewerBackdrop.copy(alpha = 0.65f),
                        )
                    )
                )
        )

        Text(
            text = title,
            color = ios.mediaOverlayContent,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 8.dp, vertical = 7.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
