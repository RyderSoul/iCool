package com.example.c001apk.compose.ui.component.cards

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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.FeedEntity
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.DateUtils.fromToday
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.ShareType
import com.example.c001apk.compose.util.Utils.richToString
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.getShareText

/**
 * Created by bggRGjQaUbCoE on 2024/6/17
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryCard(
    modifier: Modifier = Modifier,
    data: FeedEntity,
    onViewUser: (String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onDelete: (String) -> Unit,
    onBlockUser: (String) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onCopyText: (String?) -> Unit,
) {
    val ios = LocalIosColors.current
    val cardShape = RoundedCornerShape(IosRadii.Card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IosSpacing.ScreenHorizontal)
            .clip(cardShape)
            .background(ios.surfaceCard, cardShape)
            .border(0.5.dp, ios.cardBorder, cardShape)
            .combinedClickable(
                onClick = {
                    onViewFeed(data.id, false)
                },
                onLongClick = {
                    onCopyText(data.message)
                }
            )
            .padding(IosSpacing.CardPadding)
    ) {
        HistoryHeader(
            data = data,
            onViewUser = onViewUser,
            onReport = onReport,
            onDelete = onDelete,
            onBlockUser = onBlockUser
        )

        LinkText(
            text = data.message,
            textSize = 15.5f,
            lineSpacingMultiplier = 1.35f,
            color = ios.labelPrimary.toArgb(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            onOpenLink = onOpenLink
        )
    }
}

@Composable
fun HistoryHeader(
    modifier: Modifier = Modifier,
    data: FeedEntity,
    onViewUser: (String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onDelete: (String) -> Unit,
    onBlockUser: (String) -> Unit,
) {
    val ios = LocalIosColors.current
    val isLogin = LocalUserPreferences.current.isLogin
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val deviceText = remember(data.device) { data.device.richToString() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CoilLoader(
            url = data.avatar,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ios.artworkPlaceholder, CircleShape)
                .border(0.5.dp, ios.artworkBorder, CircleShape)
                .clickable {
                    onViewUser(data.uid)
                },
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = data.uname,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = ios.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = fromToday(data.pubDate.toLongOrNull() ?: 0),
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                if (deviceText.isNotBlank()) {
                    val chipShape = RoundedCornerShape(IosRadii.Badge)
                    Row(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(ios.surfaceElevated, chipShape)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Smartphone,
                            contentDescription = null,
                            tint = ios.labelSecondary,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = deviceText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = ios.labelSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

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
                border = BorderStroke(0.5.dp, ios.cardBorder),
            ) {
                DropdownMenuItem(
                    text = { Text("复制链接", color = ios.labelPrimary) },
                    onClick = {
                        dropdownMenuExpanded = false
                        context.copyText(getShareText(ShareType.FEED, data.id))
                    }
                )
                DropdownMenuItem(
                    text = { Text("屏蔽用户", color = ios.labelPrimary) },
                    onClick = {
                        dropdownMenuExpanded = false
                        onBlockUser(data.uid)
                    }
                )
                if (isLogin) {
                    DropdownMenuItem(
                        text = { Text("举报", color = ios.accentRed) },
                        onClick = {
                            dropdownMenuExpanded = false
                            onReport(data.id, ReportType.FEED)
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text("删除记录", color = ios.accentRed) },
                    onClick = {
                        dropdownMenuExpanded = false
                        onDelete(data.id)
                    }
                )
            }
        }
    }
}
