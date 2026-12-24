package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.ImageView
import com.example.c001apk.compose.ui.ffflist.FFFListType
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.DateUtils.fromToday
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.noRippleClickable

/**
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
@Composable
fun UserInfoCard(
    data: HomeFeedResponse.Data,
    onFollow: (String, Int) -> Unit,
    onPMUser: (String, String) -> Unit,
    onViewFFFList: (String, String) -> Unit,
) {
    val ios = LocalIosColors.current
    val context = LocalContext.current
    val cardShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    val isFollowing = data.isFollow == 1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(ios.surfaceCard, cardShape)
            .border(0.5.dp, ios.cardBorder, cardShape)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                ImageView(
                    modifier = Modifier.fillMaxSize(),
                    url = data.cover.orEmpty(),
                    isCover = true,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                1.0f to ios.surfaceCard,
                            )
                        )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 138.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                ImageView(
                    modifier = Modifier.size(84.dp),
                    url = data.userAvatar.orEmpty(),
                    isRound = true,
                    borderWidth = 4f,
                    borderColor = ios.surfaceCard.toArgb()
                )

                Spacer(modifier = Modifier.weight(1f))

                val isSelfProfile = CookieUtil.isLogin && !data.uid.isNullOrBlank() && data.uid == CookieUtil.uid
                if (!isSelfProfile) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ios.surfaceElevated)
                                .border(0.5.dp, ios.cardBorder, CircleShape)
                                .clickable(role = Role.Button) {
                                    if (CookieUtil.isLogin) {
                                        onPMUser(data.uid.orEmpty(), data.username.orEmpty())
                                    } else {
                                        context.makeToast("请先登录")
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Mail,
                                contentDescription = "私信",
                                tint = ios.labelPrimary,
                                modifier = Modifier.size(19.dp),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isFollowing) ios.surfaceElevated
                                    else MaterialTheme.colorScheme.primary
                                )
                                .then(
                                    if (isFollowing) Modifier.border(0.5.dp, ios.cardBorder, CircleShape)
                                    else Modifier
                                )
                                .clickable(role = Role.Button) {
                                    if (CookieUtil.isLogin) {
                                        onFollow(data.uid.orEmpty(), data.isFollow ?: 0)
                                    } else {
                                        context.makeToast("请先登录")
                                    }
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isFollowing) "取消关注" else "关注",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isFollowing) ios.labelPrimary else MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = data.username.orEmpty(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = ios.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .noRippleClickable {
                        context.copyText(data.username.orEmpty())
                    }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "UID ${data.uid}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                    modifier = Modifier.noRippleClickable {
                        context.copyText(data.uid.orEmpty())
                    }
                )

                IosTagPill(
                    text = "Lv.${data.level ?: "0"}",
                    containerColor = ios.accentBlue.copy(alpha = 0.14f),
                    contentColor = ios.accentBlue,
                )

                Text(
                    text = "${fromToday(data.logintime ?: 0)}活跃",
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!data.bio.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = data.bio,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                    ),
                    color = ios.labelSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .noRippleClickable {
                            context.copyText(data.bio)
                        }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val statShape = RoundedCornerShape(IosRadii.Card)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(statShape)
                    .background(ios.surfaceElevated, statShape)
                    .border(0.5.dp, ios.cardBorder, statShape),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserStatColumn(
                    value = "${data.feed?.id ?: 0}",
                    label = "动态",
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 9.dp),
                )
                UserStatDivider(ios.separatorHairline)
                UserStatColumn(
                    value = data.beLikeNum ?: "0",
                    label = "获赞",
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 9.dp),
                )
                UserStatDivider(ios.separatorHairline)
                UserStatColumn(
                    value = data.follow ?: "0",
                    label = "关注",
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onViewFFFList(data.uid.orEmpty(), FFFListType.USER_FOLLOW.name)
                        }
                        .padding(vertical = 9.dp),
                )
                UserStatDivider(ios.separatorHairline)
                UserStatColumn(
                    value = data.fans ?: "0",
                    label = "粉丝",
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onViewFFFList(data.uid.orEmpty(), FFFListType.FAN.name)
                        }
                        .padding(vertical = 9.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun UserStatDivider(color: Color) {
    Box(
        modifier = Modifier
            .padding(vertical = 9.dp)
            .width(0.5.dp)
            .fillMaxHeight()
            .background(color)
    )
}

@Composable
private fun UserStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val ios = LocalIosColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = ios.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ios.labelSecondary,
            maxLines = 1,
        )
    }
}
