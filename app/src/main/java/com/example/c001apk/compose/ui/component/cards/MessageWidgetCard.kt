package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.ffflist.FFFListType
import com.example.c001apk.compose.ui.history.HistoryType
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSquircleIcon
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.CookieUtil

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */
private data class WidgetShortcut(
    val title: String,
    val imageVector: ImageVector,
    val accentColor: Color,
    val onClick: () -> Unit,
)

@Composable
fun MessageWidgetCard(
    modifier: Modifier = Modifier,
    isLogin: Boolean = CookieUtil.isLogin,
    onLogin: () -> Unit = {},
    onViewFFFList: (String?, String) -> Unit,
    onViewHistory: (String) -> Unit,
) {
    val ios = LocalIosColors.current

    val topRow = listOf(
        WidgetShortcut(
            title = "本地收藏",
            imageVector = Icons.Outlined.Archive,
            accentColor = ios.accentOrange,
            onClick = { onViewHistory(HistoryType.FAV.name) },
        ),
        WidgetShortcut(
            title = "浏览历史",
            imageVector = Icons.Outlined.History,
            accentColor = ios.accentBlue,
            onClick = { onViewHistory(HistoryType.HISTORY.name) },
        ),
        WidgetShortcut(
            title = "我的常去",
            imageVector = Icons.Outlined.MyLocation,
            accentColor = ios.accentTeal,
            onClick = {
                if (isLogin) {
                    onViewFFFList(CookieUtil.uid, FFFListType.RECENT.name)
                } else {
                    onLogin()
                }
            },
        ),
    )

    val bottomRow = listOf(
        WidgetShortcut(
            title = "云端收藏",
            imageVector = Icons.Outlined.StarOutline,
            accentColor = ios.accentPurple,
            onClick = {
                if (isLogin) {
                    onViewFFFList(null, FFFListType.COLLECTION.name)
                } else {
                    onLogin()
                }
            },
        ),
        WidgetShortcut(
            title = "我的赞",
            imageVector = Icons.Outlined.FavoriteBorder,
            accentColor = ios.accentRed,
            onClick = {
                if (isLogin) {
                    onViewFFFList(CookieUtil.uid, FFFListType.LIKE.name)
                } else {
                    onLogin()
                }
            },
        ),
        WidgetShortcut(
            title = "我的回复",
            imageVector = Icons.Outlined.ChatBubbleOutline,
            accentColor = ios.accentGreen,
            onClick = {
                if (isLogin) {
                    onViewFFFList(CookieUtil.uid, FFFListType.REPLY.name)
                } else {
                    onLogin()
                }
            },
        ),
    )

    IosGroupedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(IosRadii.Card),
    ) {
        WidgetShortcutRow(items = topRow)
        IosHairlineDivider(insetStart = 14.dp, insetEnd = 14.dp)
        WidgetShortcutRow(items = bottomRow)
    }
}

@Composable
private fun WidgetShortcutRow(
    items: List<WidgetShortcut>,
) {
    val ios = LocalIosColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = item.onClick)
                    .padding(vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                IosSquircleIcon(
                    imageVector = item.imageVector,
                    backgroundColor = item.accentColor,
                    size = 30.dp,
                    iconSize = 17.5.dp,
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
