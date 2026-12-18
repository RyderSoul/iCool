package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSquircleIcon
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */

val backgroundList = listOf("#2196f3", "#00bcd4", "#4caf50", "#f44336", "#ff9800")
val iconList = listOf(
    Icons.Default.AlternateEmail,
    Icons.AutoMirrored.Outlined.Message,
    Icons.Outlined.ThumbUp,
    Icons.Outlined.PersonAdd,
    Icons.Outlined.Mail
)
val titleList = listOf("@我的动态", "@我的评论", "我收到的赞", "好友关注", "私信")

@Composable
fun MessageListCard(
    modifier: Modifier = Modifier,
    background: String,
    imageVector: ImageVector,
    title: String,
    count: Int?,
    onViewNotice: () -> Unit,
    inGroup: Boolean = true,
) {
    val ios = LocalIosColors.current
    val isLogin = LocalUserPreferences.current.isLogin
    val iconBg = when (background.lowercase()) {
        "#2196f3" -> ios.accentBlue
        "#00bcd4" -> ios.accentTeal
        "#4caf50" -> ios.accentGreen
        "#f44336" -> ios.accentRed
        "#ff9800" -> ios.accentOrange
        else -> Color(android.graphics.Color.parseColor(background))
    }

    val standaloneShape = RoundedCornerShape(IosRadii.Card)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .then(
                if (inGroup) Modifier
                else Modifier
                    .clip(standaloneShape)
                    .background(ios.surfaceCard, standaloneShape)
                    .border(0.5.dp, ios.cardBorder, standaloneShape)
            )
            .clickable {
                if (isLogin) {
                    onViewNotice()
                }
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosSquircleIcon(
            imageVector = imageVector,
            backgroundColor = iconBg,
            size = 28.dp,
            iconSize = 17.dp,
        )

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = ios.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        if ((count ?: 0) > 0) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .defaultMinSize(minWidth = 22.dp, minHeight = 20.dp)
                    .clip(CircleShape)
                    .background(ios.accentRed)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = ios.mediaOverlayContent,
                    maxLines = 1,
                )
            }
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = ios.labelTertiary,
            modifier = Modifier.size(20.dp),
        )
    }
}
