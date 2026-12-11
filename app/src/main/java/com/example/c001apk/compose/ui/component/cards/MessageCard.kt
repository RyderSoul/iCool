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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.DateUtils.fromToday

/**
 * Created by bggRGjQaUbCoE on 2024/6/13
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit,
    onViewUser: (String) -> Unit,
    onHandleMessage: ((String, Int) -> Unit)? = null,
    onViewChat: ((String, String, String) -> Unit)? = null,
) {
    val ios = LocalIosColors.current
    val isPinned = data.isTop == 1
    val unread = data.unreadNum ?: 0

    IosGroupedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(IosRadii.Card),
        containerColor = ios.surfaceCard,
        borderColor = if (isPinned) ios.accentBlue.copy(alpha = 0.35f) else ios.cardBorder,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = {
                        onViewChat?.let {
                            it(
                                data.ukey.orEmpty(),
                                data.messageUid.orEmpty(),
                                data.messageUsername.orEmpty()
                            )
                        }
                    },
                    onLongClick = {
                        onHandleMessage?.let { it(data.ukey.orEmpty(), data.isTop ?: 0) }
                    }
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CoilLoader(
                url = data.messageUserAvatar,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(0.5.dp, ios.artworkBorder, CircleShape)
                    .clickable {
                        onViewUser(data.messageUid.orEmpty())
                    }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = data.messageUsername.orEmpty(),
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                        color = ios.labelPrimary,
                    )

                    if (isPinned) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IosTagPill(
                            text = "置顶",
                            containerColor = ios.accentBlue.copy(alpha = 0.14f),
                            contentColor = ios.accentBlue,
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = fromToday(data.dateline ?: 0),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = ios.labelTertiary,
                        maxLines = 1,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LinkText(
                        text = data.message.orEmpty(),
                        onOpenLink = onOpenLink,
                        textSize = 14f,
                        color = ios.labelSecondary.toArgb(),
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )

                    if (unread != 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 20.dp, minHeight = 18.dp)
                                .clip(CircleShape)
                                .background(ios.accentRed)
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unread.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
