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
import com.example.c001apk.compose.ui.theme.IosDimens
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/12
 *
 * Compact 40 dp comment header: "评论 142" + concentric 28 dp segmented control.
 * [containerColor] lets the sticky overlay share the nav bar's glass tint.
 */
@Composable
fun FeedReplySortCard(
    modifier: Modifier = Modifier,
    replyCount: String,
    selected: Int = 0,
    showTopGap: Boolean = false,
    containerColor: Color = LocalIosColors.current.surfaceCard,
    updateSortReply: (Int) -> Unit,
) {
    val ios = LocalIosColors.current
    val segmentShape = RoundedCornerShape(IosRadii.Segment)

    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        if (showTopGap) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IosSpacing.SectionBand)
                    .background(ios.bgGrouped)
            )
            IosHairlineDivider()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerColor)
                .padding(horizontal = IosSpacing.ScreenHorizontal, vertical = IosSpacing.S),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(IosSpacing.M),
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(IosSpacing.Xs),
            ) {
                Text(
                    text = "评论",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = ios.labelPrimary,
                    maxLines = 1,
                )

                if (replyCount.isNotEmpty()) {
                    Text(
                        text = replyCount,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                        color = ios.labelSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .height(28.dp)
                    .clip(segmentShape)
                    .background(ios.surfaceElevated, segmentShape)
                    .padding(IosSpacing.Xxs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(IosSpacing.Xxs),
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
    val pillShape = RoundedCornerShape(IosRadii.SegmentThumb)
    // surfaceCard is ~invisible on the Pure Black segment track; lift the thumb one step.
    val selectedBg = if (ios.isPureBlack) ios.surfaceSecondaryFill else ios.surfaceCard
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) selectedBg else Color.Transparent,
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
                if (isSelected) it.border(IosDimens.Hairline, ios.cardBorder, pillShape)
                else it
            }
            .clickable(onClick = updateSortReply)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.5.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
