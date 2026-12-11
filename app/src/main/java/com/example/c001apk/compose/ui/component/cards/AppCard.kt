package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.example.c001apk.compose.util.DateUtils.fromToday

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */

enum class AppCardType {
    APP, PRODUCT, TOPIC, USER, CONTACTS, RECENT
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit,
    appCardType: AppCardType,
    isHomeFeed: Boolean = false,
    onViewUser: (String) -> Unit,
    onFollowUser: ((String, Int) -> Unit)? = null,
    onHandleRecent: ((String, String, String, Int) -> Unit)? = null,
) {
    val ios = LocalIosColors.current
    val cardShape = RoundedCornerShape(IosRadii.Card)
    val isPinned = !isHomeFeed && data.isTop == 1
    val containerColor = if (isPinned) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    } else {
        ios.surfaceCard
    }
    val borderColor = if (isPinned) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.26f)
    } else {
        ios.cardBorder
    }

    val logoUrl = when (appCardType) {
        AppCardType.APP, AppCardType.PRODUCT, AppCardType.TOPIC, AppCardType.RECENT -> data.logo
        AppCardType.USER -> data.userAvatar
        AppCardType.CONTACTS -> data.userInfo?.userAvatar ?: data.fUserInfo?.userAvatar
    }
    val titleText = when (appCardType) {
        AppCardType.APP, AppCardType.PRODUCT, AppCardType.TOPIC -> data.title.orEmpty()
        AppCardType.USER -> data.username.orEmpty()
        AppCardType.CONTACTS -> data.userInfo?.username ?: data.fUserInfo?.username.orEmpty()
        AppCardType.RECENT -> "${data.targetTypeTitle}: ${data.title}"
    }
    val firstStat = when (appCardType) {
        AppCardType.APP -> "${data.commentnum}讨论"
        AppCardType.PRODUCT, AppCardType.TOPIC -> "${data.hotNumTxt}热度"
        AppCardType.USER -> "${data.follow}关注"
        AppCardType.CONTACTS -> "${data.userInfo?.follow ?: data.fUserInfo?.follow}关注"
        AppCardType.RECENT -> "${data.followNum}关注"
    }
    val secondStat = when (appCardType) {
        AppCardType.APP -> "${data.downCount}下载"
        AppCardType.PRODUCT -> "${data.feedCommentNumTxt}讨论"
        AppCardType.TOPIC -> "${data.commentnumTxt}讨论"
        AppCardType.USER -> "${data.fans}粉丝"
        AppCardType.CONTACTS -> "${data.userInfo?.fans ?: data.fUserInfo?.fans}粉丝"
        AppCardType.RECENT -> when (data.targetType) {
            "user" -> "${data.fansNum}粉丝"
            else -> "${data.commentNum}讨论"
        }
    }
    val logoShape = if (appCardType == AppCardType.USER || appCardType == AppCardType.CONTACTS) {
        CircleShape
    } else {
        RoundedCornerShape(IosRadii.Media)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IosSpacing.ScreenHorizontal)
            .clip(cardShape)
            .background(containerColor, cardShape)
            .border(0.5.dp, borderColor, cardShape)
            .combinedClickable(
                onClick = {
                    if (appCardType == AppCardType.CONTACTS) {
                        onViewUser(data.userInfo?.uid ?: data.fUserInfo?.uid.orEmpty())
                    } else {
                        onOpenLink(data.url.orEmpty(), data.title)
                    }
                },
                onLongClick = if (appCardType == AppCardType.RECENT) {
                    {
                        onHandleRecent?.let {
                            it(
                                data.id.orEmpty(),
                                data.targetId.orEmpty(),
                                data.targetType.orEmpty(),
                                data.isTop ?: 0
                            )
                        }
                    }
                } else null
            )
            .padding(IosSpacing.CardPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CoilLoader(
            url = logoUrl,
            modifier = Modifier
                .size(48.dp)
                .clip(logoShape)
                .background(ios.artworkPlaceholder, logoShape)
                .border(0.5.dp, ios.artworkBorder, logoShape),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = titleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = ios.labelPrimary,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = firstStat,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                )
                Text(
                    text = secondStat,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                )
                if (appCardType == AppCardType.USER || appCardType == AppCardType.CONTACTS) {
                    val loginTime = if (appCardType == AppCardType.USER) {
                        data.logintime ?: 0
                    } else {
                        data.userInfo?.logintime ?: data.fUserInfo?.logintime ?: 0
                    }
                    Text(
                        text = "${fromToday(loginTime)}活跃",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                        color = ios.labelSecondary,
                    )
                }
            }
        }

        if (appCardType == AppCardType.USER) {
            val isFollowed = data.isFollow == 1
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (isFollowed) ios.surfaceElevated else MaterialTheme.colorScheme.primary
                    )
                    .clickable {
                        onFollowUser?.let {
                            it(data.uid.orEmpty(), data.isFollow ?: 0)
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isFollowed) "取消关注" else "关注",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = if (isFollowed) ios.labelSecondary else MaterialTheme.colorScheme.onPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}
