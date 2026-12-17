package com.example.c001apk.compose.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Icon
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
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors

@Composable
fun FollowedCirclesStrip(
    items: List<HomeFeedResponse.Data>,
    onOpenLink: (String, String?) -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val ios = LocalIosColors.current
    val chipShape = RoundedCornerShape(IosRadii.Thumb)
    val logoShape = RoundedCornerShape(IosRadii.Badge)

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = IosSpacing.ScreenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        item(key = "followed_prefix_label") {
            Box(
                modifier = Modifier
                    .clip(chipShape)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(
                            alpha = if (ios.isDark) 0.20f else 0.11f
                        ),
                        chipShape,
                    )
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "常去",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }
        }

        items(
            items = items,
            key = { it.url ?: it.entityId ?: it.title.orEmpty() },
        ) { item ->
            Row(
                modifier = Modifier
                    .clip(chipShape)
                    .background(ios.surfaceCard, chipShape)
                    .border(0.5.dp, ios.cardBorder, chipShape)
                    .clickable {
                        onOpenLink(item.url.orEmpty(), item.title)
                    }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CoilLoader(
                    url = item.logo,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(logoShape)
                        .background(ios.artworkPlaceholder, logoShape)
                        .border(0.5.dp, ios.artworkBorder, logoShape),
                )
                Text(
                    text = item.title.orEmpty(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = ios.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        item(key = "followed_more_chip") {
            Row(
                modifier = Modifier
                    .clip(chipShape)
                    .background(ios.surfaceCard, chipShape)
                    .border(0.5.dp, ios.cardBorder, chipShape)
                    .clickable(onClick = onMoreClick)
                    .padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "全部",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = ios.labelSecondary,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ios.labelSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun FollowedCirclesGridCard(
    title: String,
    items: List<HomeFeedResponse.Data>,
    isLogin: Boolean,
    emptyHint: String,
    onOpenLink: (String, String?) -> Unit,
    onMoreClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
    maxVisible: Int = 6,
) {
    val ios = LocalIosColors.current
    val displayItems = items.take(maxVisible)

    if (!isLogin) {
        IosGroupedCard(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(IosRadii.Card),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onLoginClick)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = ios.labelPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = emptyHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = ios.labelSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "去登录",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
        return
    }

    if (displayItems.isEmpty()) return

    val thumbShape = RoundedCornerShape(IosRadii.Badge)
    IosGroupedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(IosRadii.Card),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = ios.labelPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onMoreClick)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "更多",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = ios.labelSecondary,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ios.labelSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            val rowCount = (displayItems.size + 1) / 2
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(rowCount) { rowIndex ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (col in 0..1) {
                            val item = displayItems.getOrNull(rowIndex * 2 + col)
                            if (item != null) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(IosRadii.Thumb))
                                        .clickable {
                                            onOpenLink(item.url.orEmpty(), item.title)
                                        }
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CoilLoader(
                                        url = item.logo,
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(thumbShape)
                                            .background(ios.artworkPlaceholder, thumbShape)
                                            .border(0.5.dp, ios.artworkBorder, thumbShape),
                                    )
                                    Text(
                                        text = item.title.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Normal,
                                        ),
                                        color = ios.labelPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
