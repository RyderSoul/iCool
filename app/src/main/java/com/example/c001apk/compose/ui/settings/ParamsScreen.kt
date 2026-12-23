package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.component.settings.SwitchListItem
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSectionHeader
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.IosSquircleIcon
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.makeToast

/**
 * Created by bggRGjQaUbCoE on 2024/6/1
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParamsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val ios = LocalIosColors.current
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val scrollState = rememberScrollState()
    val prefs = LocalUserPreferences.current
    val cardShape = remember { RoundedCornerShape(IosRadii.Card) }
    var showRegenerateDialog by remember { mutableStateOf(false) }
    var showSZLMIDDialog by remember { mutableStateOf(false) }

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
                            text = "高级与设备参数",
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
                .verticalScroll(scrollState)
                .padding(
                    top = paddingValues.calculateTopPadding() + 14.dp,
                    start = paddingValues.calculateLeftPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    end = paddingValues.calculateRightPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    bottom = paddingValues.calculateBottomPadding() + 24.dp,
                ),
        ) {
            IosSectionHeader(title = "风控与扩展开关")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                BasicListItem(
                    headlineText = "SZLM ID（风控标识）",
                    supportingText = prefs.szlmId.ifBlank { "未设置，未登录查看评论遇验证码时可按需填入" },
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Fingerprint,
                            backgroundColor = ios.accentPurple,
                        )
                    },
                ) {
                    showSZLMIDDialog = true
                }
                IosHairlineDivider(insetStart = 58.dp)
                SwitchListItem(
                    value = prefs.checkUpdate,
                    headlineText = "本地应用更新检测入口",
                    supportingText = "在「应用」频道顶部展示已装应用更新检测",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            backgroundColor = ios.accentGreen,
                        )
                    },
                ) {
                    viewModel.setCheckUpdate(it)
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "客户端版本信息")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                ParamsItem(
                    title = "客户端版本",
                    data = prefs.versionName.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(versionName = it)
                }
                IosHairlineDivider(insetStart = 16.dp)
                ParamsItem(
                    title = "接口版本",
                    data = prefs.apiVersion.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(apiVersion = it)
                }
                IosHairlineDivider(insetStart = 16.dp)
                ParamsItem(
                    title = "构建版本号",
                    data = prefs.versionCode.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(versionCode = it)
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "设备硬件与系统")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                ParamsItem(
                    title = "设备厂商",
                    data = prefs.manufacturer.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(manufacturer = it)
                }
                IosHairlineDivider(insetStart = 16.dp)
                ParamsItem(
                    title = "设备品牌",
                    data = prefs.brand.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(brand = it)
                }
                IosHairlineDivider(insetStart = 16.dp)
                ParamsItem(
                    title = "设备型号",
                    data = prefs.model.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(model = it)
                }
                IosHairlineDivider(insetStart = 16.dp)
                ParamsItem(
                    title = "系统构建号",
                    data = prefs.buildNumber.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(buildNumber = it)
                }
                IosHairlineDivider(insetStart = 16.dp)
                ParamsItem(
                    title = "SDK 级别",
                    data = prefs.sdkInt.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(sdkInt = it)
                }
                IosHairlineDivider(insetStart = 16.dp)
                ParamsItem(
                    title = "Android 版本",
                    data = prefs.androidVersion.ifEmpty { null },
                ) {
                    viewModel.updateDeviceParam(androidVersion = it)
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "生成请求标识（点击复制）")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                BasicListItem(
                    headlineText = "User-Agent",
                    supportingText = prefs.userAgent.ifEmpty { "尚未生成" },
                ) {
                    if (prefs.userAgent.isNotEmpty()) {
                        context.copyText(prefs.userAgent)
                    }
                }
                IosHairlineDivider(insetStart = 16.dp)
                BasicListItem(
                    headlineText = "X-App-Device",
                    supportingText = prefs.xAppDevice.ifEmpty { "尚未生成" },
                ) {
                    if (prefs.xAppDevice.isNotEmpty()) {
                        context.copyText(prefs.xAppDevice)
                    }
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                BasicListItem(
                    headlineText = "重新随机生成设备参数",
                    supportingText = "重置机型、构建号与随机设备指纹，保留已填 SZLM ID",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Refresh,
                            backgroundColor = ios.accentBlue,
                        )
                    },
                ) {
                    showRegenerateDialog = true
                }
            }
        }
    }

    if (showSZLMIDDialog) {
        EditTextDialog(
            data = prefs.szlmId,
            hint = "留空则清除自定义标识",
            title = "SZLM ID",
            onDismiss = { showSZLMIDDialog = false },
            setData = { viewModel.setSZLMId(it) },
        )
    }

    if (showRegenerateDialog) {
        AlertDialog(
            shape = RoundedCornerShape(26.dp),
            containerColor = ios.surfaceCard,
            onDismissRequest = { showRegenerateDialog = false },
            dismissButton = {
                TextButton(onClick = { showRegenerateDialog = false }) {
                    Text(text = "取消", color = ios.labelSecondary)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRegenerateDialog = false
                        viewModel.regenerateParams()
                        context.makeToast("已重新生成设备参数")
                    }
                ) {
                    Text(
                        text = "确认重置",
                        color = ios.accentRed,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            title = {
                Text(text = "重新生成设备参数？", color = ios.labelPrimary)
            },
            text = {
                Text(
                    text = "这会随机替换当前伪装机型与设备指纹，可能触发酷安重新校验登录状态。",
                    color = ios.labelSecondary,
                )
            },
        )
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }
}

@Composable
fun ParamsItem(
    title: String,
    data: String?,
    setData: ((String) -> Unit)? = null
) {
    var showDialog by remember { mutableStateOf(false) }

    BasicListItem(
        headlineText = title,
        supportingText = data ?: "未设置",
        showChevron = setData != null,
    ) {
        setData?.let {
            showDialog = true
        }
    }

    if (showDialog) {
        EditTextDialog(
            data = data.orEmpty(),
            title = title,
            onDismiss = { showDialog = false },
            setData = {
                setData?.invoke(it)
            },
        )
    }
}
