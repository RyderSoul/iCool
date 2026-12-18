package com.example.c001apk.compose.ui.component.cards

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/12
 */
@Composable
fun FeedReplySortCard(
    modifier: Modifier = Modifier,
    replyCount: String,
    selected: Int = 0,
    showTopGap: Boolean = false,
    updateSortReply: (Int) -> Unit,
) {
    val ios = LocalIosColors.current
    val segmentShape = RoundedCornerShape(10.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ios.surfaceCard),
    ) {
        if (showTopGap) {
            IosHairlineDivider()
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(ios.bgGrouped)
            )
            IosHairlineDivider()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = IosSpacing.ScreenHorizontal, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "评论",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ios.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (replyCount.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ios.surfaceElevated)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = replyCount,
                            style = MaterialTheme.typography.labelMedium,
                            color = ios.labelSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .clip(segmentShape)
                    .background(ios.surfaceElevated, segmentShape)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val tabs = listOf("默认", "最新", "热门", "楼主")
                tabs.forEachIndexed { index, title ->
                    FeedReplySortCardItem(
                        title = title,
                        isSelected = selected == index,
                        updateSortReply = { updateSortReply(index) }
                    )
                }
            }
        }

        IosHairlineDivider()
    }
}

@Composable
fun FeedReplySortCardItem(
    modifier: Modifier = Modifier,
    title: String,
    isSelected: Boolean,
    updateSortReply: () -> Unit,
) {
    val ios = LocalIosColors.current
    val pillShape = RoundedCornerShape(7.dp)
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) ios.surfaceCard else Color.Transparent,
        animationSpec = tween(durationMillis = 160),
        label = "sortPillBg",
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) ios.labelPrimary else ios.labelSecondary,
        animationSpec = tween(durationMillis = 160),
        label = "sortPillText",
    )

    Box(
        modifier = modifier
            .clip(pillShape)
            .background(bgColor, pillShape)
            .let {
                if (isSelected) it.border(0.5.dp, ios.cardBorder, pillShape)
                else it
            }
            .clickable(onClick = updateSortReply)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
