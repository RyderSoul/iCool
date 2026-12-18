package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.constant.Constants.PREFIX_HTTP
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.ImageView
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ImageShowUtil
import com.example.c001apk.compose.util.longClick

/**
 * Created by bggRGjQaUbCoE on 2024/6/19
 */
@Composable
fun ChatRightCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onGetImageUrl: (String) -> Unit,
    onLongClick: (String, String, String) -> Unit,
    onViewUser: (String) -> Unit,
    onClearFocus: () -> Unit,
) {
    val ios = LocalIosColors.current
    val picUrl = data.messagePic.orEmpty()

    LaunchedEffect(data.id, picUrl) {
        if (picUrl.isNotEmpty() && !picUrl.startsWith(PREFIX_HTTP)) {
            onGetImageUrl(data.id.orEmpty())
        }
    }

    val bubbleShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 5.dp,
        bottomStart = 18.dp,
        bottomEnd = 18.dp,
    )
    val mediaShape = RoundedCornerShape(IosRadii.Media)
    val bubbleBg = MaterialTheme.colorScheme.primaryContainer
    val bubbleTextColor = MaterialTheme.colorScheme.onPrimaryContainer.toArgb()

    BoxWithConstraints {
        val maxBubbleWidth = (maxWidth - 132.dp).coerceAtLeast(120.dp)

        Row(
            modifier = modifier
                .fillMaxWidth()
                .longClick {
                    onLongClick(
                        data.id.orEmpty(),
                        data.message.orEmpty(),
                        picUrl,
                    )
                }
                .padding(horizontal = IosSpacing.ScreenHorizontal, vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            if (picUrl.isNotEmpty()) {
                val imageLp = remember(picUrl) {
                    ImageShowUtil.getImageLp(
                        if (picUrl.startsWith(PREFIX_HTTP)) picUrl.substringBefore('?')
                        else picUrl
                    )
                }
                val imageWidth = maxBubbleWidth * 0.55f
                val safeW = imageLp.first.coerceAtLeast(1)
                val safeH = imageLp.second.coerceAtLeast(1)
                val imageHeight = (imageWidth * safeH / safeW).coerceIn(72.dp, 260.dp)
                ImageView(
                    url = picUrl,
                    isChat = true,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .clip(mediaShape)
                        .background(ios.artworkPlaceholder, mediaShape)
                        .border(0.5.dp, ios.artworkBorder, mediaShape)
                        .width(imageWidth)
                        .height(imageHeight),
                    onClearFocus = onClearFocus,
                )
            }

            if (!data.message.isNullOrEmpty()) {
                LinkText(
                    text = data.message,
                    color = bubbleTextColor,
                    modifier = Modifier
                        .widthIn(max = maxBubbleWidth)
                        .padding(end = 10.dp)
                        .clip(bubbleShape)
                        .background(bubbleBg, bubbleShape)
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                )
            }

            CoilLoader(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ios.artworkPlaceholder, CircleShape)
                    .border(0.5.dp, ios.artworkBorder, CircleShape)
                    .clickable { onViewUser(data.fromuid.orEmpty()) },
                url = data.fromUserAvatar,
            )
        }
    }
}