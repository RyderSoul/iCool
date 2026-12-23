package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.ICOOL_ISSUES_URL
import com.example.c001apk.compose.constant.Constants.ICOOL_REPO_URL
import com.example.c001apk.compose.constant.Constants.UPSTREAM_REPO_URL
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.IosSquircleIcon
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.AppVersionComparator
import com.example.c001apk.compose.util.openInBrowser

/**
 * Created by bggRGjQaUbCoE on 2024/6/2
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBackClick: () -> Unit,
    onLicenseClick: () -> Unit,
    latestAppVersion: String? = null,
    isCheckingAppUpdate: Boolean = false,
    onCheckAppUpdate: () -> Unit = {},
) {
    val ios = LocalIosColors.current
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val rememberScrollState = rememberScrollState()
    val currentVersionDisplay = AppVersionComparator.normalizeDisplayVersion(BuildConfig.VERSION_NAME)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.glassTintBar)
            ) {
                TopAppBar(
                    navigationIcon = {
                        BackButton { onBackClick() }
                    },
                    title = {
                        Text(
                            text = "关于",
                            style = MaterialTheme.typography.titleLarge,
                            color = ios.labelPrimary,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
                IosHairlineDivider()
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState)
                .padding(
                    top = paddingValues.calculateTopPadding() + 20.dp,
                    start = paddingValues.calculateLeftPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    end = paddingValues.calculateRightPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    bottom = paddingValues.calculateBottomPadding() + 24.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val iconShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .shadow(
                        elevation = if (ios.isPureBlack) 0.dp else if (ios.isDark) 12.dp else 10.dp,
                        shape = iconShape,
                        ambientColor = ios.accentGreen.copy(alpha = 0.28f),
                        spotColor = ios.accentGreen.copy(alpha = 0.34f),
                    )
                    .clip(iconShape)
                    .border(0.5.dp, ios.artworkBorder, iconShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_about_icon),
                    contentDescription = stringResource(id = R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = ios.labelPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "版本 $currentVersionDisplay (${BuildConfig.VERSION_CODE} · ${BuildConfig.GIT_COMMIT_HASH})",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = ios.labelSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "极简轻量化第三方酷安客户端",
                style = MaterialTheme.typography.labelMedium,
                color = ios.labelTertiary,
            )

            Spacer(modifier = Modifier.height(24.dp))

            IosGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(IosRadii.Card),
            ) {
                BasicListItem(
                    headlineText = "检查更新",
                    supportingText = if (isCheckingAppUpdate) {
                        "正在查询最新版本…"
                    } else if (latestAppVersion != null) {
                        "发现新版本 $latestAppVersion"
                    } else {
                        "当前已是最新 $currentVersionDisplay"
                    },
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.SystemUpdateAlt,
                            backgroundColor = ios.accentGreen,
                        )
                    },
                    trailingContent = {
                        if (latestAppVersion != null) {
                            IosTagPill(
                                text = latestAppVersion,
                                containerColor = ios.accentGreen.copy(alpha = if (ios.isDark) 0.24f else 0.14f),
                                contentColor = ios.accentGreen,
                            )
                        }
                    },
                ) {
                    onCheckAppUpdate()
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "应用包名",
                    trailingText = BuildConfig.APPLICATION_ID,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Fingerprint,
                            backgroundColor = ios.accentIndigo,
                        )
                    },
                )
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "问题反馈",
                    supportingText = "前往 GitHub Issues 提交问题与建议",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Feedback,
                            backgroundColor = ios.accentOrange,
                        )
                    },
                ) {
                    context.openInBrowser(ICOOL_ISSUES_URL)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "源代码仓库",
                    supportingText = ICOOL_REPO_URL,
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Code,
                            backgroundColor = ios.accentPurple,
                        )
                    },
                ) {
                    context.openInBrowser(ICOOL_REPO_URL)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "上游项目致谢",
                    supportingText = UPSTREAM_REPO_URL,
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.AllInclusive,
                            backgroundColor = ios.accentTeal,
                        )
                    },
                ) {
                    context.openInBrowser(UPSTREAM_REPO_URL)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "开源许可",
                    trailingText = "AGPL-3.0",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Description,
                            backgroundColor = ios.accentRed,
                        )
                    },
                ) {
                    onLicenseClick()
                }
            }
        }
    }
}
