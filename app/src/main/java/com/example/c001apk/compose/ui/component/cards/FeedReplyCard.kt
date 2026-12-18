package com.example.c001apk.compose.ui.component.cards

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.ThumbUpAlt
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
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

/**
 * Created by bggRGjQaUbCoE on 2024/6/6
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedReplyCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onViewUser: (String) -> Unit,
    onShowTotalReply: ((String, String, String?) -> Unit)? = null, // rid, uid, frid?
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: ((String, ReportType) -> Unit)? = null,
    isTotalReply: Boolean = false,
    isTopReply: Boolean = false,
    isReply2Reply: Boolean = false,
    onLike: ((String, Int, LikeType) -> Unit)? = null,
    onDelete: ((String, LikeType, String?) -> Unit)? = null,
    onBlockUser: (String, String?) -> Unit,
    onReply: ((String, String, String, String?) -> Unit)? = null, // rid, uid/fuid, uname, frid?
) {
    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val isLogin = prefs.isLogin
    val currentUid = prefs.uid
    var dropdownMenuExpanded by remember { mutableStateOf(false) }

    val isFeedReply = data.fetchType == "feed_reply"
    val isLikeReply = data.likeUserInfo != null
    val cardShape = if (isFeedReply) RectangleShape else RoundedCornerShape(IosRadii.Card)
    val horizontal = if (isFeedReply) IosSpacing.ScreenHorizontal else 14.dp
    val vertical = 12.dp
    val labelPrimaryArgb = ios.labelPrimary.toArgb()
    val labelSecondaryArgb = ios.labelSecondary.toArgb()

    val isLiked = data.userAction?.like == 1
    val likeContainerColor by animateColorAsState(
        targetValue = if (isLiked) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        else ios.surfaceElevated,
        animationSpec = tween(durationMillis = 200),
        label = "replyLikeContainer",
    )
    val likeContentColor by animateColorAsState(
        targetValue = if (isLiked) MaterialTheme.colorScheme.primary else ios.labelSecondary,
        animationSpec = tween(durationMillis = 200),
        label = "replyLikeContent",
    )

    Column(
        modifier = modifier
            .then(
                if (isFeedReply) Modifier
                else Modifier.padding(horizontal = IosSpacing.ScreenHorizontal)
            )
            .fillMaxWidth()
            .clip(cardShape)
            .background(ios.surfaceCard, cardShape)
            .let {
                if (isFeedReply) it
                else it.border(0.5.dp, ios.cardBorder, cardShape)
            }
            .combinedClickable(
                onClick = {
                    if (isLikeReply) {
                        // no action
                    } else if (isFeedReply) {
                        if (isLogin) {
                            onReply?.let {
                                it(
                                    data.id.orEmpty(),
                                    data.uid.orEmpty(),
                                    data.userInfo?.username.orEmpty(),
                                    null
                                )
                            }
                        }
                    } else {
                        onOpenLink(data.url.orEmpty(), null)
                    }
                },
                onLongClick = {
                    onCopyText(data.message)
                }
            )
            .padding(horizontal = horizontal, vertical = vertical)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CoilLoader(
                url = data.likeUserInfo?.userAvatar ?: data.userAvatar,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ios.artworkPlaceholder, CircleShape)
                    .border(0.5.dp, ios.artworkBorder, CircleShape)
                    .clickable {
                        onViewUser(data.likeUserInfo?.uid ?: data.uid.orEmpty())
                    }
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val rawDisplayUsername =
                            data.likeUserInfo?.username ?: data.username.orEmpty()
                        val showStickTopPill =
                            data.isStickTop == 1 || isTopReply || "[置顶]" in rawDisplayUsername
                        val showFeedAuthorPill =
                            data.isFeedAuthor == 1 || "[楼主]" in rawDisplayUsername
                        val displayUsername = remember(rawDisplayUsername) {
                            rawDisplayUsername
                                .replace("[楼主]", "")
                                .replace("[置顶]", "")
                                .trim()
                        }

                        LinkText(
                            text = displayUsername,
                            modifier = Modifier.weight(1f, fill = false),
                            textSize = 14.5f,
                            isBold = true,
                            color = labelPrimaryArgb,
                            maxLines = if (!isFeedReply || data.replyRows != null) 1 else null,
                            onOpenLink = onOpenLink,
                        )

                        if (showStickTopPill) {
                            IosTagPill(
                                text = "置顶",
                                containerColor = ios.accentOrange.copy(alpha = 0.14f),
                                contentColor = ios.accentOrange,
                            )
                        }
                        if (showFeedAuthorPill) {
                            IosTagPill(
                                text = "楼主",
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                contentColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    if (isLikeReply) {
                        Text(
                            text = fromToday(data.likeTime ?: 0),
                            style = MaterialTheme.typography.labelMedium,
                            color = ios.labelSecondary,
                            maxLines = 1,
                        )
                    } else {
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
                                shape = RoundedCornerShape(IosRadii.Card),
                                containerColor = ios.surfaceCard,
                                border = BorderStroke(0.5.dp, ios.cardBorder),
                            ) {
                                DropdownMenuItem(
                                    text = { Text("复制", color = ios.labelPrimary) },
                                    onClick = {
                                        dropdownMenuExpanded = false
                                        onCopyText(data.message)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("屏蔽", color = ios.labelPrimary) },
                                    onClick = {
                                        dropdownMenuExpanded = false
                                        onBlockUser(data.uid.orEmpty(), null)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("查看对话", color = ios.labelPrimary) },
                                    onClick = {
                                        dropdownMenuExpanded = false
                                        onShowTotalReply?.let {
                                            it(
                                                data.id.orEmpty(),
                                                data.uid.orEmpty(),
                                                null,
                                            )
                                        }
                                    }
                                )
                                if (isLogin) {
                                    DropdownMenuItem(
                                        text = { Text("举报", color = ios.labelPrimary) },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            onReport?.let { it(data.id.orEmpty(), ReportType.REPLY) }
                                        }
                                    )
                                }
                                if (currentUid.isNotEmpty() && data.uid == currentUid) {
                                    DropdownMenuItem(
                                        text = { Text("删除", color = ios.accentRed) },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            onDelete?.let {
                                                it(data.id.orEmpty(), LikeType.REPLY, null)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isLikeReply && data.feed == null) {
                    val bodyText = when {
                        isReply2Reply -> data.message?.substring(
                            data.message.indexOfFirst { it == ':' } + 1
                        )
                        !isFeedReply -> {
                            if (data.ruid == "0") data.message.orEmpty()
                            else """回复<a class="feed-link-uname" href="/u/${data.ruid}">${data.rusername}</a>: ${data.message}"""
                        }
                        else -> data.message.orEmpty()
                    }
                    LinkText(
                        text = bodyText,
                        modifier = Modifier.fillMaxWidth(),
                        textSize = 15f,
                        lineSpacingMultiplier = 1.3f,
                        color = labelPrimaryArgb,
                        onOpenLink = onOpenLink,
                    )
                }
            }
        }

        if (isLikeReply || data.feed != null) {
            LinkText(
                text = if (isLikeReply) "赞了你的${data.infoHtml}" else data.message.orEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                textSize = 15f,
                lineSpacingMultiplier = 1.3f,
                color = labelPrimaryArgb,
                onOpenLink = onOpenLink,
            )
        }

        val contentStartPadding = if (!isLikeReply && data.feed == null) 46.dp else 0.dp

        if (!isLikeReply && !data.picArr.isNullOrEmpty()) {
            val imageShape = RoundedCornerShape(IosRadii.Media)
            NineImageView(
                pic = data.pic,
                picArr = data.picArr,
                feedType = data.feedType,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = contentStartPadding, top = 8.dp)
                    .clip(imageShape)
            )
        }

        if (isLikeReply) {
            val quotedShape = RoundedCornerShape(IosRadii.Media)
            val thumbShape = RoundedCornerShape(IosRadii.Thumb)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(quotedShape)
                    .background(ios.surfaceElevated, quotedShape)
                    .border(0.5.dp, ios.cardBorder, quotedShape)
                    .clickable {
                        onOpenLink(data.url.orEmpty(), null)
                    }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!data.pic.isNullOrEmpty()) {
                    CoilLoader(
                        url = data.pic,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(thumbShape)
                            .background(ios.artworkPlaceholder, thumbShape)
                            .border(0.5.dp, ios.artworkBorder, thumbShape)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "@${data.username}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                        color = ios.labelPrimary,
                    )
                    LinkText(
                        text = data.message.orEmpty(),
                        onOpenLink = onOpenLink,
                        textSize = 12f,
                        color = labelSecondaryArgb,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            if (data.feed != null) {
                val quotedShape = RoundedCornerShape(IosRadii.Media)
                val thumbShape = RoundedCornerShape(IosRadii.Thumb)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(quotedShape)
                        .background(ios.surfaceElevated, quotedShape)
                        .border(0.5.dp, ios.cardBorder, quotedShape)
                        .clickable {
                            onOpenLink(data.feed.url.orEmpty(), null)
                        }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!data.feed.pic.isNullOrEmpty()) {
                        CoilLoader(
                            url = data.feed.pic,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(thumbShape)
                                .background(ios.artworkPlaceholder, thumbShape)
                                .border(0.5.dp, ios.artworkBorder, thumbShape)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "@${data.feed.username}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                            color = ios.labelPrimary,
                        )
                        LinkText(
                            text = data.feed.message.orEmpty(),
                            onOpenLink = onOpenLink,
                            textSize = 12f,
                            color = labelSecondaryArgb,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = contentStartPadding, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (isFeedReply || data.feed != null) fromToday(data.dateline ?: 0) else EMPTY_STRING,
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                if (!data.replynum.isNullOrEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ios.surfaceElevated)
                            .clickable(enabled = !isTotalReply) {
                                if (!isTotalReply) {
                                    onShowTotalReply?.let {
                                        it(data.id.orEmpty(), data.uid.orEmpty(), null)
                                    }
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Message,
                            contentDescription = null,
                            tint = ios.labelSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = data.replynum,
                            style = MaterialTheme.typography.labelMedium,
                            color = ios.labelSecondary,
                            maxLines = 1,
                        )
                    }
                }

                if (!data.likenum.isNullOrEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(likeContainerColor)
                            .clickable {
                                if (isLogin) {
                                    onLike?.let {
                                        it(data.id.orEmpty(), data.userAction?.like ?: 0, LikeType.REPLY)
                                    }
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.ThumbUpAlt else Icons.Outlined.ThumbUp,
                            contentDescription = null,
                            tint = likeContentColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = data.likenum.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = likeContentColor,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (!isTotalReply && (!data.replyRows.isNullOrEmpty() || (data.replyRowsMore ?: 0) > 0)) {
                val nestedShape = RoundedCornerShape(IosRadii.Media)
                ReplyRows(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = contentStartPadding, top = 8.dp)
                        .clip(nestedShape)
                        .background(ios.surfaceElevated, nestedShape)
                        .border(0.5.dp, ios.cardBorder, nestedShape)
                        .padding(vertical = 6.dp),
                    data = data.replyRows,
                    replyRowsMore = data.replyRowsMore ?: 0,
                    replyNum = data.replynum ?: EMPTY_STRING,
                    onShowTotalReply = { id ->
                        onShowTotalReply?.let {
                            it(
                                id ?: data.id.orEmpty(),
                                data.uid.orEmpty(),
                                if (!id.isNullOrEmpty()) data.id.orEmpty() else null
                            )
                        }
                    },
                    onOpenLink = onOpenLink,
                    onCopyText = onCopyText,
                    onReport = onReport,
                    onBlockUser = { uid ->
                        onBlockUser(uid, if (data.uid == uid) null else data.id.orEmpty())
                    },
                    onDelete = { id, likeType ->
                        onDelete?.let {
                            it(id, likeType, data.id.orEmpty())
                        }
                    },
                    onReply = { rid, runame ->
                        onReply?.let {
                            it(rid, data.uid.orEmpty(), runame, data.id.orEmpty())
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReplyRows(
    modifier: Modifier = Modifier,
    data: List<HomeFeedResponse.Data>?,
    replyRowsMore: Int,
    replyNum: String,
    onShowTotalReply: (String?) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: ((String, ReportType) -> Unit)? = null,
    onBlockUser: (String) -> Unit,
    onDelete: ((String, LikeType) -> Unit)? = null,
    onReply: (String, String) -> Unit
) {
    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val isLogin = prefs.isLogin
    val currentUid = prefs.uid
    val labelPrimaryArgb = ios.labelPrimary.toArgb()
    var dropdownMenuExpanded by remember { mutableIntStateOf(-1) }

    Column(
        modifier = modifier
    ) {
        data?.forEachIndexed { index, reply ->
            Box {
                LinkText(
                    text = reply.message.orEmpty(),
                    lineSpacingMultiplier = 1.25f,
                    textSize = 14f,
                    color = labelPrimaryArgb,
                    onOpenLink = onOpenLink,
                    isReply = true,
                    onShowTotalReply = {
                        onShowTotalReply(null)
                    },
                    imgList = reply.picArr,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                if (isLogin) {
                                    onReply(
                                        reply.id.orEmpty(),
                                        reply.username.orEmpty()
                                    )
                                }
                            },
                            onLongClick = {
                                dropdownMenuExpanded = index
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
                DropdownMenu(
                    expanded = dropdownMenuExpanded == index,
                    onDismissRequest = { dropdownMenuExpanded = -1 },
                    shape = RoundedCornerShape(IosRadii.Card),
                    containerColor = ios.surfaceCard,
                    border = BorderStroke(0.5.dp, ios.cardBorder),
                ) {
                    DropdownMenuItem(
                        text = { Text("复制", color = ios.labelPrimary) },
                        onClick = {
                            dropdownMenuExpanded = -1
                            onCopyText(reply.message)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("屏蔽", color = ios.labelPrimary) },
                        onClick = {
                            dropdownMenuExpanded = -1
                            onBlockUser(reply.uid.orEmpty())
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("查看对话", color = ios.labelPrimary) },
                        onClick = {
                            dropdownMenuExpanded = -1
                            onShowTotalReply(reply.id.orEmpty())
                        }
                    )
                    if (isLogin) {
                        DropdownMenuItem(
                            text = { Text("举报", color = ios.labelPrimary) },
                            onClick = {
                                dropdownMenuExpanded = -1
                                onReport?.let { it(reply.id.orEmpty(), ReportType.REPLY) }
                            }
                        )
                    }
                    if (currentUid.isNotEmpty() && reply.uid == currentUid) {
                        DropdownMenuItem(
                            text = { Text("删除", color = ios.accentRed) },
                            onClick = {
                                dropdownMenuExpanded = -1
                                onDelete?.let { it(reply.id.orEmpty(), LikeType.REPLY) }
                            }
                        )
                    }
                }
            }
        }
        if (replyRowsMore != 0) {
            val viewMoreLabel = if (replyNum.isNotEmpty()) {
                "查看全部 $replyNum 条回复 ›"
            } else {
                "查看更多回复 ›"
            }
            Text(
                text = viewMoreLabel,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onShowTotalReply(null)
                    }
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
