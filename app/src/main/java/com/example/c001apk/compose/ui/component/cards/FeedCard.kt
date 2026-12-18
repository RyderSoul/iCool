package com.example.c001apk.compose.ui.component.cards

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.ThumbUpAlt
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.base.LikeType
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.component.NineImageView
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.DateUtils.fromToday
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.ShareType
import com.example.c001apk.compose.util.Utils.richToString
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.getShareText
import com.example.c001apk.compose.util.longClick
import com.example.c001apk.compose.util.makeToast

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedCard(
    modifier: Modifier = Modifier,
    isFeedContent: Boolean,
    isFeedTop: Boolean = false,
    data: HomeFeedResponse.Data,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: ((String, ReportType) -> Unit)? = null,
    onLike: ((String, Int, LikeType) -> Unit)? = null,
    onDelete: ((String, LikeType, String?) -> Unit)? = null,
    onBlockUser: (String) -> Unit,
) {
    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val horizontal = IosSpacing.ScreenHorizontal
    val cardShape = if (isFeedContent) RectangleShape else RoundedCornerShape(IosRadii.Card)

    Column(
        modifier = run {
            val base = modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .clip(cardShape)
                .background(ios.surfaceCard, cardShape)
                .let {
                    if (isFeedContent) it
                    else it.border(0.5.dp, ios.cardBorder, cardShape)
                }
            if (isFeedContent) {
                base.longClick {
                    onCopyText(data.message)
                }
            } else {
                base.combinedClickable(
                    onClick = {
                        onViewFeed(data.id.orEmpty(), false)
                    },
                    onLongClick = {
                        onCopyText(data.message)
                    }
                )
            }
        }
    ) {
        if (!isFeedContent) {
            FeedHeader(
                modifier = Modifier.padding(horizontal = horizontal),
                data = data,
                onViewUser = onViewUser,
                isFeedContent = false,
                onReport = onReport,
                isFeedTop = isFeedTop,
                onDelete = onDelete,
                onBlockUser = onBlockUser,
            )
        }
        FeedMessage(
            modifier = Modifier
                .padding(horizontal = horizontal)
                .fillMaxWidth(),
            data = data,
            onOpenLink = onOpenLink,
            isFeedContent = isFeedContent,
            onViewFeed = onViewFeed,
            onCopyText = onCopyText,
        )
        FeedRows(
            isFeedContent = isFeedContent,
            relationRows = data.relationRows,
            targetRow = data.targetRow,
            onOpenLink = onOpenLink
        )
        FeedBottomInfo(
            modifier = Modifier
                .padding(horizontal = horizontal)
                .padding(bottom = 12.dp),
            isFeedContent = isFeedContent,
            ip = data.ipLocation.orEmpty(),
            dateline = data.dateline ?: 0,
            replyNum = data.replynum.orEmpty(),
            likeNum = data.likenum.orEmpty(),
            onViewFeed = {
                onViewFeed(data.id.orEmpty(), true)
            },
            onLike = {
                if (prefs.isLogin) {
                    onLike?.let {
                        it(data.id.orEmpty(), data.userAction?.like ?: 0, LikeType.FEED)
                    }
                } else {
                    context.makeToast("请先登录")
                }
            },
            like = data.userAction?.like
        )
    }
}

@Composable
fun FeedRows(
    modifier: Modifier = Modifier,
    isFeedContent: Boolean,
    relationRows: List<HomeFeedResponse.RelationRows>?,
    targetRow: HomeFeedResponse.TargetRow?,
    onOpenLink: (String, String?) -> Unit
) {
    val dataList = remember(relationRows, targetRow) {
        buildList {
            targetRow?.let {
                add(
                    HomeFeedResponse.RelationRows(
                        it.id.orEmpty(),
                        it.logo,
                        it.title,
                        it.url,
                        it.targetType.toString()
                    )
                )
            }
            if (!relationRows.isNullOrEmpty()) {
                val existingUrl = targetRow?.url
                relationRows.forEach { row ->
                    if (existingUrl == null || row.url != existingUrl) {
                        add(row)
                    }
                }
            }
        }
    }

    if (dataList.isNotEmpty()) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = IosSpacing.ScreenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            dataList.forEach { row ->
                IconMiniScrollCardItem(
                    isFeedContent = isFeedContent,
                    logoUrl = row.logo.orEmpty(),
                    linkUrl = row.url.orEmpty(),
                    titleText = row.title.orEmpty(),
                    onOpenLink = onOpenLink,
                    onCardSurface = true,
                )
            }
        }
    }
}

@Composable
fun FeedBottomInfo(
    modifier: Modifier = Modifier,
    isFeedContent: Boolean,
    ip: String,
    dateline: Long,
    replyNum: String,
    likeNum: String,
    onViewFeed: () -> Unit,
    onLike: () -> Unit,
    like: Int?,
) {
    val ios = LocalIosColors.current
    val isLiked = like == 1
    val likeContainerColor by animateColorAsState(
        targetValue = if (isLiked) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "feedLikeContainer",
    )
    val likeContentColor by animateColorAsState(
        targetValue = if (isLiked) MaterialTheme.colorScheme.primary else ios.labelSecondary,
        animationSpec = tween(durationMillis = 200),
        label = "feedLikeContent",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = if (isFeedContent) {
                if (ip.isNotEmpty()) "发布于 $ip" else EMPTY_STRING
            } else {
                fromToday(dateline)
            },
            style = MaterialTheme.typography.labelMedium,
            color = ios.labelSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onViewFeed)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Message,
                contentDescription = "评论",
                tint = ios.labelSecondary,
                modifier = Modifier.size(15.dp),
            )
            if (replyNum.isNotEmpty()) {
                Text(
                    text = replyNum,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = ios.labelSecondary,
                    maxLines = 1,
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(likeContainerColor)
                .clickable(onClick = onLike)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.ThumbUpAlt else Icons.Outlined.ThumbUp,
                contentDescription = "点赞",
                tint = likeContentColor,
                modifier = Modifier.size(15.dp),
            )
            if (likeNum.isNotEmpty()) {
                Text(
                    text = likeNum,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = likeContentColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedMessage(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit,
    isFeedContent: Boolean,
    onViewFeed: (String, Boolean) -> Unit,
    onCopyText: (String?) -> Unit,
) {
    val ios = LocalIosColors.current
    val quotedShape = RoundedCornerShape(IosRadii.Media)
    val labelPrimaryArgb = ios.labelPrimary.toArgb()

    if (!data.messageTitle.isNullOrEmpty()) {
        LinkText(
            text = data.messageTitle,
            textSize = 16.5f,
            isBold = true,
            lineSpacingMultiplier = 1.32f,
            color = labelPrimaryArgb,
            modifier = modifier.padding(top = 10.dp),
            onOpenLink = onOpenLink
        )
    }
    if (!data.message.isNullOrEmpty()) {
        LinkText(
            text = data.message,
            textSize = if (isFeedContent) 15.5f else 15f,
            lineSpacingMultiplier = 1.38f,
            color = labelPrimaryArgb,
            modifier = modifier.padding(top = 8.dp),
            onOpenLink = onOpenLink
        )
    }

    if (!data.picArr.isNullOrEmpty()) {
        NineImageView(
            modifier = modifier.padding(top = 10.dp),
            pic = data.pic,
            picArr = data.picArr,
            feedType = data.feedType
        )
    }

    if (!data.forwardSourceType.isNullOrEmpty()) {
        if (data.forwardSourceFeed == null) {
            Box(
                modifier = modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .clip(quotedShape)
                    .background(ios.surfaceElevated, quotedShape)
                    .border(0.5.dp, ios.cardBorder, quotedShape)
                    .padding(12.dp)
            ) {
                Text(
                    text = "动态已被删除",
                    style = MaterialTheme.typography.titleSmall,
                    color = ios.labelSecondary,
                )
            }
        } else {
            val primaryColor = MaterialTheme.colorScheme.primary
            Column(
                modifier = modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .clip(quotedShape)
                    .background(ios.surfaceElevated, quotedShape)
                    .border(0.5.dp, ios.cardBorder, quotedShape)
                    .combinedClickable(
                        onClick = {
                            onOpenLink(data.forwardSourceFeed.url.orEmpty(), null)
                        },
                        onLongClick = {
                            onCopyText(data.forwardSourceFeed.message)
                        }
                    )
                    .drawBehind {
                        val barWidth = 3.dp.toPx()
                        val paddingPx = 12.dp.toPx()
                        drawRoundRect(
                            color = primaryColor,
                            topLeft = Offset(paddingPx, paddingPx),
                            size = Size(barWidth, (size.height - paddingPx * 2f).coerceAtLeast(0f)),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                        )
                    }
                    .padding(start = 25.dp, top = 12.dp, end = 12.dp, bottom = 12.dp)
            ) {
                if (!data.forwardSourceFeed.messageTitle.isNullOrEmpty()) {
                    LinkText(
                        text = """<a class="feed-link-uname" href="/u/${data.forwardSourceFeed.uid}">@${data.forwardSourceFeed.username}</a>: ${data.forwardSourceFeed.messageTitle}""",
                        onOpenLink = onOpenLink,
                        lineSpacingMultiplier = 1.25f,
                        color = labelPrimaryArgb,
                    )
                    if (!data.forwardSourceFeed.message.isNullOrEmpty()) {
                        LinkText(
                            text = data.forwardSourceFeed.message,
                            onOpenLink = onOpenLink,
                            lineSpacingMultiplier = 1.25f,
                            color = labelPrimaryArgb,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                } else {
                    LinkText(
                        text = """<a class="feed-link-uname" href="/u/${data.forwardSourceFeed.uid}">@${data.forwardSourceFeed.username}</a>: ${data.forwardSourceFeed.message}""",
                        onOpenLink = onOpenLink,
                        lineSpacingMultiplier = 1.25f,
                        color = labelPrimaryArgb,
                    )
                }
                if (!data.forwardSourceFeed.picArr.isNullOrEmpty()) {
                    NineImageView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        pic = data.forwardSourceFeed.pic,
                        picArr = data.forwardSourceFeed.picArr,
                        feedType = data.forwardSourceFeed.feedType
                    )
                }
            }
        }
    }

    if (!data.replyRows.isNullOrEmpty()) {
        val reply = data.replyRows?.getOrNull(0)
        val replyLikeCount = reply?.likenum?.trim()?.takeIf { it.isNotEmpty() && it != "0" }
        val replyPic = if (!reply?.pic.isNullOrEmpty()) {
            """ <a class="feed-forward-pic" href="${reply?.pic}">查看图片(${reply?.picArr?.size ?: 0})</a>"""
        } else {
            EMPTY_STRING
        }
        Column(
            modifier = modifier
                .padding(top = 10.dp)
                .fillMaxWidth()
                .clip(quotedShape)
                .background(ios.surfaceElevated, quotedShape)
                .border(0.5.dp, ios.cardBorder, quotedShape)
                .combinedClickable(
                    onClick = {
                        onViewFeed(data.id.orEmpty(), true)
                    },
                    onLongClick = {
                        onCopyText(reply?.message)
                    }
                )
        ) {
            if (replyLikeCount != null) {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp, top = 10.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = if (ios.isDark) 0.22f else 0.12f
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "热评 · ${replyLikeCount}赞",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
            }
            LinkText(
                text = """<a class="feed-link-uname" href="/u/${reply?.uid}">${reply?.username}</a>: ${reply?.message}$replyPic""",
                onOpenLink = onOpenLink,
                lineSpacingMultiplier = 1.28f,
                imgList = reply?.picArr,
                textSize = 14f,
                color = labelPrimaryArgb,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 12.dp,
                        end = 12.dp,
                        top = if (replyLikeCount != null) 6.dp else 12.dp,
                        bottom = 12.dp,
                    )
            )
        }
    }

    if (!data.extraUrl.isNullOrEmpty()) {
        Row(
            modifier = modifier
                .padding(top = 10.dp)
                .fillMaxWidth()
                .clip(quotedShape)
                .background(ios.surfaceElevated, quotedShape)
                .border(0.5.dp, ios.cardBorder, quotedShape)
                .clickable {
                    onOpenLink(data.extraUrl, data.extraTitle)
                }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val thumbShape = RoundedCornerShape(IosRadii.Thumb)
            if (!data.extraPic.isNullOrEmpty()) {
                CoilLoader(
                    url = data.extraPic,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(thumbShape)
                        .background(ios.artworkPlaceholder, thumbShape)
                        .border(0.5.dp, ios.artworkBorder, thumbShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(thumbShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), thumbShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (!data.extraTitle.isNullOrEmpty()) {
                    Text(
                        text = data.extraTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall,
                        color = ios.labelPrimary,
                    )
                }
                Text(
                    text = data.extraUrl,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                )
            }
        }
    }
}

@Composable
fun FeedHeader(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onViewUser: (String) -> Unit,
    isFeedContent: Boolean,
    isFeedTop: Boolean,
    onReport: ((String, ReportType) -> Unit)? = null,
    onDelete: ((String, LikeType, String?) -> Unit)? = null,
    onBlockUser: ((String) -> Unit)? = null,
) {
    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val avatarSize = if (isFeedTop) 32.dp else 40.dp
    val topPadding = if (isFeedTop || isFeedContent) 0.dp else 14.dp
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val subtitleText = remember(isFeedContent, data.dateline, data.infoHtml) {
        if (isFeedContent) {
            fromToday(data.dateline ?: 0)
        } else {
            data.infoHtml.orEmpty().richToString()
        }
    }
    val deviceText = remember(data.deviceTitle) {
        data.deviceTitle?.richToString().orEmpty()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(top = topPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CoilLoader(
            url = data.userAvatar,
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(ios.artworkPlaceholder, CircleShape)
                .border(0.5.dp, ios.artworkBorder, CircleShape)
                .clickable {
                    onViewUser(data.uid.orEmpty())
                },
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    modifier = Modifier.weight(1f, fill = false),
                    text = data.username.orEmpty(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = if (isFeedTop) 14.sp else 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = ios.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!isFeedContent && data.isStickTop == 1) {
                    IosTagPill(
                        text = "置顶",
                        containerColor = ios.accentOrange.copy(alpha = 0.14f),
                        contentColor = ios.accentOrange,
                    )
                }
            }

            if (isFeedContent || subtitleText.isNotEmpty() || deviceText.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isFeedContent || subtitleText.isNotEmpty()) {
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.labelMedium,
                            color = ios.labelSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }

                    if (deviceText.isNotBlank()) {
                        if (isFeedContent || subtitleText.isNotEmpty()) {
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.labelMedium,
                                color = ios.labelTertiary,
                            )
                        }
                        Row(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Smartphone,
                                contentDescription = null,
                                tint = ios.labelSecondary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = deviceText,
                                style = MaterialTheme.typography.labelMedium,
                                color = ios.labelSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        if (!isFeedContent) {
            Box {
                IconButton(
                    modifier = Modifier.size(32.dp),
                    onClick = {
                        dropdownMenuExpanded = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = null,
                        tint = ios.labelSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                DropdownMenu(
                    expanded = dropdownMenuExpanded,
                    onDismissRequest = {
                        dropdownMenuExpanded = false
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = ios.surfaceCard,
                ) {
                    DropdownMenuItem(
                        text = { Text("复制") },
                        onClick = {
                            dropdownMenuExpanded = false
                            context.copyText(
                                getShareText(ShareType.FEED, data.id.orEmpty())
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("屏蔽") },
                        onClick = {
                            dropdownMenuExpanded = false
                            onBlockUser?.let { it(data.uid.orEmpty()) }
                        }
                    )
                    if (prefs.isLogin) {
                        DropdownMenuItem(
                            text = { Text("举报") },
                            onClick = {
                                dropdownMenuExpanded = false
                                onReport?.let { it(data.id.orEmpty(), ReportType.FEED) }
                            }
                        )
                    }
                    if (prefs.isLogin && !data.uid.isNullOrEmpty() && data.uid == prefs.uid) {
                        DropdownMenuItem(
                            text = { Text("删除") },
                            onClick = {
                                dropdownMenuExpanded = false
                                onDelete?.let { it(data.id.orEmpty(), LikeType.FEED, null) }
                            }
                        )
                    }
                }
            }
        }
    }
}
