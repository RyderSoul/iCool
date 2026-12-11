package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/6
 */
@Composable
fun IconScrollCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit,
) {
    val ios = LocalIosColors.current
    val cardShape = RoundedCornerShape(IosRadii.Card)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val itemWidth = (maxWidth - 36.dp) / 9f * 2

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(ios.surfaceCard, cardShape)
                .border(0.5.dp, ios.cardBorder, cardShape)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!data.title.isNullOrEmpty()) {
                TitleCard(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    url = data.url.orEmpty(),
                    title = data.title,
                    onOpenLink = onOpenLink,
                )
            }

            data.entities?.let { list ->
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    list.forEach { item ->
                        item(key = item.uid) {
                            IconScrollCardItem(
                                url = item.url.orEmpty(),
                                avatar = item.userAvatar.orEmpty(),
                                username = item.username.orEmpty(),
                                onOpenLink = onOpenLink,
                                itemWidth = itemWidth,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IconScrollCardItem(
    modifier: Modifier = Modifier,
    url: String,
    avatar: String,
    username: String,
    onOpenLink: (String, String?) -> Unit,
    itemWidth: Dp,
) {
    val ios = LocalIosColors.current
    val itemShape = RoundedCornerShape(IosRadii.Media)

    Column(
        modifier = modifier
            .width(itemWidth)
            .clip(itemShape)
            .clickable {
                onOpenLink(url, null)
            }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CoilLoader(
            url = avatar,
            modifier = Modifier
                .size(itemWidth / 3f * 2)
                .clip(CircleShape)
                .background(ios.artworkPlaceholder, CircleShape)
                .border(0.5.dp, ios.artworkBorder, CircleShape)
        )

        Text(
            text = username,
            style = MaterialTheme.typography.labelMedium,
            color = ios.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
