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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.DateUtils
import com.example.c001apk.compose.util.ReportType
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotificationCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onViewUser: (String) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onReport: ((String, ReportType) -> Unit)? = null,
    onDeleteNotice: ((String) -> Unit)? = null,
) {
    val ios = LocalIosColors.current
    val cardShape = RoundedCornerShape(IosRadii.Card)
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val isFollow = data.type == "contacts_follow"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IosSpacing.ScreenHorizontal)
            .clip(cardShape)
            .background(ios.surfaceCard, cardShape)
            .border(0.5.dp, ios.cardBorder, cardShape)
            .combinedClickable(
                onClick = {
                    if (isFollow) {
                        onOpenLink(data.url.orEmpty(), null)
                    } else {
                        val doc: Document = Jsoup.parse(data.note.orEmpty())
                        val links: Elements = doc.select("a[href]")
                        onOpenLink(
                            links
                                .getOrNull(0)
                                ?.attr("href")
                                .orEmpty(),
                            null
                        )
                    }
                },
                onLongClick = {
                    onDeleteNotice?.let { it(data.id.orEmpty()) }
                }
            )
            .padding(IosSpacing.CardPadding),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CoilLoader(
            url = data.fromUserAvatar,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(ios.artworkPlaceholder, CircleShape)
                .border(0.5.dp, ios.artworkBorder, CircleShape)
                .clickable {
                    onViewUser(data.fromuid.orEmpty())
                }
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = data.fromusername.orEmpty(),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = ios.labelPrimary,
                )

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
                        if (onDeleteNotice != null) {
                            DropdownMenuItem(
                                text = { Text("删除通知", color = ios.accentRed) },
                                onClick = {
                                    dropdownMenuExpanded = false
                                    onDeleteNotice(data.id.orEmpty())
                                }
                            )
                        }
                        if (onReport != null) {
                            DropdownMenuItem(
                                text = { Text("举报用户", color = ios.labelPrimary) },
                                onClick = {
                                    dropdownMenuExpanded = false
                                    onReport(data.fromuid.orEmpty(), ReportType.USER)
                                }
                            )
                        }
                    }
                }
            }

            LinkText(
                text = data.note.orEmpty(),
                modifier = Modifier.fillMaxWidth(),
                lineSpacingMultiplier = 1.25f,
                color = ios.labelPrimary.toArgb(),
                onOpenLink = if (isFollow) null else onOpenLink,
            )

            Text(
                text = DateUtils.fromToday(data.dateline ?: 0),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelMedium,
                color = ios.labelSecondary,
            )
        }
    }
}
