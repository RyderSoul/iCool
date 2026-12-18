package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
@Composable
fun AppInfoCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data?,
    onDownloadApk: () -> Unit,
) {
    val ios = LocalIosColors.current
    val iconShape = RoundedCornerShape(IosRadii.Card)

    val versionLine = data?.apkversionname
        ?.takeIf { it.isNotBlank() }
        ?.let { verName ->
            val code = data.apkversioncode?.takeIf { it.isNotBlank() }
            if (code != null) "版本 $verName ($code)" else "版本 $verName"
        }

    val metaParts = buildList {
        data?.apksize?.takeIf { it.isNotBlank() }?.let { add(it) }
        data?.lastupdate?.takeIf { it > 0L }?.let { add("${fromToday(it)}更新") }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = IosSpacing.ScreenHorizontal, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CoilLoader(
            url = data?.logo,
            modifier = Modifier
                .size(76.dp)
                .clip(iconShape)
                .background(ios.artworkPlaceholder, iconShape)
                .border(0.5.dp, ios.artworkBorder, iconShape),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (!data?.title.isNullOrBlank()) {
                Text(
                    text = data?.title.orEmpty(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ios.labelPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (versionLine != null) {
                Text(
                    text = versionLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = ios.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (metaParts.isNotEmpty()) {
                Text(
                    text = metaParts.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (data?.entityType == "apk") {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable(onClick = onDownloadApk)
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "获取",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}