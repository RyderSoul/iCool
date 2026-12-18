package com.example.c001apk.compose.ui.component.cards

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.DateUtils.fromToday
import com.example.c001apk.compose.util.Utils.getAppVersion
import com.example.c001apk.compose.util.noRippleClickable

/**
 * Created by bggRGjQaUbCoE on 2024/6/12
 */
@Composable
fun AppUpdateCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onViewApp: (String) -> Unit,
    onDownloadApk: (String, String, String, String, String) -> Unit
) {
    val ios = LocalIosColors.current
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    val localVersion = remember(data.packageName, data.localVersionName, data.localVersionCode) {
        if (!data.localVersionName.isNullOrEmpty()) {
            data.localVersionName.orEmpty() to (data.localVersionCode ?: 0L)
        } else {
            getAppVersion(context, data.packageName.orEmpty())
        }
    }

    val bitLabel = when (data.pkgBitType) {
        1 -> "32 位"
        2, 3 -> "64 位"
        else -> null
    }

    val metaText = remember(data.lastupdate, data.apksize) {
        buildList {
            data.lastupdate?.takeIf { it > 0L }?.let { add(fromToday(it)) }
            data.apksize?.takeIf { it.isNotBlank() }?.let { add(it) }
        }.joinToString(" · ")
    }

    val iconShape = RoundedCornerShape(IosRadii.Media)

    IosGroupedCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(IosRadii.Card),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onViewApp(data.packageName.orEmpty()) }
                .padding(IosSpacing.CardPadding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CoilLoader(
                    url = data.logo,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(iconShape)
                        .background(ios.artworkPlaceholder, iconShape)
                        .border(0.5.dp, ios.artworkBorder, iconShape),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = data.title.orEmpty(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = ios.labelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (bitLabel != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            IosTagPill(
                                text = bitLabel,
                                containerColor = ios.surfaceElevated,
                                contentColor = ios.labelSecondary,
                            )
                        }
                    }

                    Text(
                        text = "${localVersion.first} → ${data.apkversionname.orEmpty()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ios.labelSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (metaText.isNotBlank()) {
                        Text(
                            text = metaText,
                            style = MaterialTheme.typography.labelSmall,
                            color = ios.labelTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            CircleShape,
                        )
                        .clickable {
                            onDownloadApk(
                                data.packageName.orEmpty(),
                                data.id.orEmpty(),
                                data.title.orEmpty(),
                                data.apkversionname.orEmpty(),
                                data.apkversioncode.orEmpty(),
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "更新",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
            }

            if (!data.changelog.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                IosHairlineDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = data.changelog.trim(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .noRippleClickable { expanded = !expanded },
                    style = MaterialTheme.typography.bodySmall,
                    color = ios.labelSecondary,
                    maxLines = if (expanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}