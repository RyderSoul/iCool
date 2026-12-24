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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.base.LikeType
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.component.NineImageView
import com.example.c001apk.compose.ui.theme.IosDimens
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.IosTextSize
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
    val horizontal = if (isFeedContent) IosSpacing.ScreenHorizontal else IosSpacing.CardPadding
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
            onOpenLink = onOpenLink,
            horizontalPadding = horizontal,
        )
        FeedBottomInfo(
            modifier = Modifier
                .padding(horizontal = horizontal)
                .padding(
                    bottom = if (isFeedContent) {
                        if (data.ipLocation.isNullOrBlank()) 8.dp else 10.dp
                    } else {
                        9.dp
                    }
                ),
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
    onOpenLink: (String, String?) -> Unit,
    horizontalPadding: Dp = if (isFeedContent) IosSpacing.ScreenHorizontal else IosSpacing.CardPadding,
) {
    val ios = LocalIosColors.current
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
        val chipShape = RoundedCornerShape(IosRadii.Thumb)
        val logoShape = RoundedCornerShape(IosRadii.Badge)
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 7.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            dataList.forEach { row ->
                val linkUrl = row.url.orEmpty()
                val titleText = row.title.orEmpty()
                Row(
                    modifier = Modifier
                        .clip(chipShape)
                        .background(ios.surfaceElevated, chipShape)
                        .border(0.5.dp, ios.cardBorder, chipShape)
                        .clickable { onOpenLink(linkUrl, titleText) }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    CoilLoader(
                        url = row.logo.orEmpty(),
                        modifier = Modifier
                            .size(16.dp)
                            .clip(logoShape)
                            .background(ios.artworkPlaceholder, logoShape)
                            .border(0.5.dp, ios.artworkBorder, logoShape),
                    )
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = ios.labelPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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
    if (isFeedContent) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = if (ip.isNotBlank()) 6.dp else 0.dp),
        ) {
            if (ip.isNotBlank()) {
                Text(
                    text = "发布于 $ip",
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        return
    }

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
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = fromToday(dateline),
            style = MaterialTheme.typography.labelMedium,
            color = ios.labelSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onViewFeed)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.5.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Message,
                contentDescription = "评论",
                tint = ios.labelSecondary,
                modifier = Modifier.size(14.dp),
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
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.5.dp),
        ) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.ThumbUpAlt else Icons.Outlined.ThumbUp,
                contentDescription = "点赞",
                tint = likeContentColor,
                modifier = Modifier.size(14.dp),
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
            textSize = if (isFeedContent) 16.5f else IosTextSize.FeedTitle,
            isBold = true,
            lineSpacingMultiplier = if (isFeedContent) 1.32f else IosTextSize.FeedTitleLineMult,
            color = labelPrimaryArgb,
            modifier = modifier.padding(top = if (isFeedContent) 8.dp else 7.dp),
            onOpenLink = onOpenLink
        )
    }
    if (!data.message.isNullOrEmpty()) {
        LinkText(
            text = data.message,
            textSize = if (isFeedContent) IosTextSize.Body else IosTextSize.FeedBody,
            lineSpacingMultiplier = if (isFeedContent) IosTextSize.BodyLineMult else IosTextSize.FeedBodyLineMult,
            color = labelPrimaryArgb,
            modifier = modifier.padding(top = if (data.messageTitle.isNullOrEmpty()) 6.dp else 4.dp),
            onOpenLink = onOpenLink
        )
    }

    if (!data.picArr.isNullOrEmpty()) {
        NineImageView(
            modifier = modifier.padding(top = 8.dp),
            pic = data.pic,
            picArr = data.picArr,
            feedType = data.feedType
        )
    }

    if (!data.forwardSourceType.isNullOrEmpty()) {
        if (data.forwardSourceFeed == null) {
            Box(
                modifier = modifier
                    .padding(top = 7.dp)
                    .fillMaxWidth()
                    .clip(quotedShape)
                    .background(ios.surfaceElevated, quotedShape)
                    .border(0.5.dp, ios.cardBorder, quotedShape)
                    .padding(10.dp)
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
                    .padding(top = 7.dp)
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
                        val barWidth = 2.5.dp.toPx()
                        val insetX = 10.dp.toPx()
                        val insetY = 9.dp.toPx()
                        drawRoundRect(
                            color = primaryColor,
                            topLeft = Offset(insetX, insetY),
                            size = Size(barWidth, (size.height - insetY * 2f).coerceAtLeast(0f)),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                        )
                    }
                    .padding(start = 20.dp, top = 9.dp, end = 10.dp, bottom = 9.dp)
            ) {
                if (!data.forwardSourceFeed.messageTitle.isNullOrEmpty()) {
                    LinkText(
                        text = """<a class="feed-link-uname" href="/u/${data.forwardSourceFeed.uid}">@${data.forwardSourceFeed.username}</a>: ${data.forwardSourceFeed.messageTitle}""",
                        textSize = IosTextSize.Nested,
                        onOpenLink = onOpenLink,
                        lineSpacingMultiplier = 1.25f,
                        color = labelPrimaryArgb,
                    )
                    if (!data.forwardSourceFeed.message.isNullOrEmpty()) {
                        LinkText(
                            text = data.forwardSourceFeed.message,
                            textSize = IosTextSize.Nested,
                            onOpenLink = onOpenLink,
                            lineSpacingMultiplier = 1.25f,
                            color = labelPrimaryArgb,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                } else {
                    LinkText(
                        text = """<a class="feed-link-uname" href="/u/${data.forwardSourceFeed.uid}">@${data.forwardSourceFeed.username}</a>: ${data.forwardSourceFeed.message}""",
                        textSize = IosTextSize.Nested,
                        onOpenLink = onOpenLink,
                        lineSpacingMultiplier = 1.25f,
                        color = labelPrimaryArgb,
                    )
                }
                if (!data.forwardSourceFeed.picArr.isNullOrEmpty()) {
                    NineImageView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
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
                .padding(top = 7.dp)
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
                        .padding(start = 10.dp, top = 8.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = if (ios.isDark) 0.22f else 0.12f
                            )
                        )
                        .padding(horizontal = 6.dp, vertical = 1.5.dp),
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
                lineSpacingMultiplier = 1.26f,
                imgList = reply?.picArr,
                textSize = 13.5f,
                color = labelPrimaryArgb,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 10.dp,
                        end = 10.dp,
                        top = if (replyLikeCount != null) 4.dp else 8.dp,
                        bottom = 8.dp,
                    )
            )
        }
    }

    if (!data.extraUrl.isNullOrEmpty()) {
        Row(
            modifier = modifier
                .padding(top = 7.dp)
                .fillMaxWidth()
                .clip(quotedShape)
                .background(ios.surfaceElevated, quotedShape)
                .border(0.5.dp, ios.cardBorder, quotedShape)
                .clickable {
                    onOpenLink(data.extraUrl, data.extraTitle)
                }
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val thumbShape = RoundedCornerShape(IosRadii.Thumb)
            if (!data.extraPic.isNullOrEmpty()) {
                CoilLoader(
                    url = data.extraPic,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(thumbShape)
                        .background(ios.artworkPlaceholder, thumbShape)
                        .border(0.5.dp, ios.artworkBorder, thumbShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(thumbShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), thumbShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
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
    val avatarSize = when {
        isFeedTop -> IosDimens.AvatarS
        isFeedContent -> IosDimens.AvatarM
        else -> IosDimens.AvatarFeed
    }
    val topPadding = if (isFeedTop || isFeedContent) 0.dp else 10.dp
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
        horizontalArrangement = Arrangement.spacedBy(if (isFeedTop) 8.dp else 9.dp),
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
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    modifier = Modifier.weight(1f, fill = false),
                    text = data.username.orEmpty(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = when {
                            isFeedTop -> 14.sp
                            isFeedContent -> 15.sp
                            else -> 14.5.sp
                        },
                        lineHeight = when {
                            isFeedTop -> 18.sp
                            isFeedContent -> 20.sp
                            else -> 19.sp
                        },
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
                    modifier = Modifier.size(28.dp),
                    onClick = {
                        dropdownMenuExpanded = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = null,
                        tint = ios.labelSecondary,
                        modifier = Modifier.size(18.dp),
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
