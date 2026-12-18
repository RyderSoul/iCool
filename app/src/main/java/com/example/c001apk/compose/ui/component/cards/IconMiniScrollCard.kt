package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/6
 */
@Composable
fun IconMiniScrollCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit
) {
    val ios = LocalIosColors.current

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = IosSpacing.ScreenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!data.title.isNullOrEmpty()) {
            item(key = "title") {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = ios.labelPrimary,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
        }

        data.entities?.forEachIndexed { index, entity ->
            item(key = "${entity.id ?: entity.url ?: entity.title}_$index") {
                IconMiniScrollCardItem(
                    isFeedContent = true,
                    logoUrl = entity.logo.orEmpty(),
                    linkUrl = entity.url.orEmpty(),
                    titleText = entity.title.orEmpty(),
                    onOpenLink = onOpenLink
                )
            }
        }
    }
}

@Composable
fun IconMiniScrollCardItem(
    modifier: Modifier = Modifier,
    isFeedContent: Boolean,
    logoUrl: String,
    linkUrl: String,
    titleText: String,
    onOpenLink: (String, String?) -> Unit,
    isGridCard: Boolean = false,
    onCardSurface: Boolean = false,
) {
    val ios = LocalIosColors.current
    val itemShape = RoundedCornerShape(IosRadii.Thumb)
    val containerColor = if (isGridCard || onCardSurface) ios.surfaceElevated else ios.surfaceCard
    val logoShape = RoundedCornerShape(IosRadii.Badge)

    Row(
        modifier = modifier
            .clip(itemShape)
            .background(containerColor, itemShape)
            .border(0.5.dp, ios.cardBorder, itemShape)
            .clickable {
                onOpenLink(linkUrl, titleText)
            }
            .padding(
                horizontal = 10.dp,
                vertical = if (isGridCard) 8.dp else 7.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CoilLoader(
            url = logoUrl,
            modifier = Modifier
                .size(20.dp)
                .clip(logoShape)
                .background(ios.artworkPlaceholder, logoShape)
                .border(0.5.dp, ios.artworkBorder, logoShape),
        )

        Text(
            text = titleText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = ios.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = if (isGridCard) Modifier.weight(1f) else Modifier,
        )
    }
}
