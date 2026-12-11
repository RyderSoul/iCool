package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.logic.model.FeedArticleContentBean
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.component.NineImageView
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.longClick

/**
 * Created by bggRGjQaUbCoE on 2024/6/8
 */
@Composable
fun FeedArticleCard(
    item: FeedArticleContentBean,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String) -> Unit,
) {
    val ios = LocalIosColors.current
    val horizontal = IosSpacing.ScreenHorizontal

    when (item.type) {
        "text" -> {
            LinkText(
                text = item.message.orEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.surfaceCard)
                    .longClick {
                        onCopyText(item.message.orEmpty())
                    }
                    .padding(horizontal = horizontal)
                    .padding(top = 12.dp),
                lineSpacingMultiplier = 1.45f,
                textSize = 16f,
                color = ios.labelPrimary.toArgb(),
                onOpenLink = onOpenLink
            )
        }

        "image" -> {
            val imageShape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.surfaceCard)
                    .padding(horizontal = horizontal)
                    .padding(top = 12.dp)
            ) {
                NineImageView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(imageShape)
                        .border(0.5.dp, ios.artworkBorder, imageShape),
                    pic = null,
                    picArr = listOf(item.url.orEmpty()),
                    feedType = null,
                    isSingle = true
                )
                if (!item.description.isNullOrEmpty()) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.labelMedium,
                        color = ios.labelSecondary,
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .align(Alignment.CenterHorizontally),
                    )
                }
            }
        }

        "shareUrl" -> {
            val linkShape = RoundedCornerShape(IosRadii.Media)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.surfaceCard)
                    .padding(horizontal = horizontal)
                    .padding(top = 12.dp)
                    .clip(linkShape)
                    .background(ios.surfaceElevated, linkShape)
                    .border(0.5.dp, ios.cardBorder, linkShape)
                    .clickable {
                        onOpenLink(item.url.orEmpty(), item.title)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = item.title.orEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                    color = ios.labelPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
