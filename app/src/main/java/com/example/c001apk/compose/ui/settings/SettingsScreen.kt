package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.FilterBAndW
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.res.ResourcesCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.R
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.constant.Constants.URL_SOURCE_CODE
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.blacklist.BlackListType
import com.example.c001apk.compose.ui.component.HtmlText
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.component.settings.DropdownListItem
import com.example.c001apk.compose.ui.component.settings.SelectionItem
import com.example.c001apk.compose.ui.component.settings.StateDropdownListItem
import com.example.c001apk.compose.ui.component.settings.SwitchListItem
import com.example.c001apk.compose.ui.theme.IosGlassIconButton
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosSectionHeader
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.IosSquircleIcon
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.CacheDataManager.clearAllCache
import com.example.c001apk.compose.util.CacheDataManager.getTotalCacheSize
import com.example.c001apk.compose.util.TokenDeviceUtils.encode
import com.example.c001apk.compose.util.Utils.randomMacAddress
import com.example.c001apk.compose.util.openInBrowser
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.materialkolor.PaletteStyle
import java.util.Formatter

/**
 * Created by bggRGjQaUbCoE on 2024/5/30
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onParamsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onViewBlackList: (String) -> Unit,
) {
    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val rememberScrollState = rememberScrollState()
    val layoutDirection = LocalLayoutDirection.current
    val context = LocalContext.current

    val imageQualityList = remember { listOf("网络自适应", "原图", "普清") }
    val themeList = remember { listOf("跟随系统", "总是开启", "总是关闭") }
    val followList = remember { listOf("全部", "好友", "话题", "数码", "应用") }
    val themeTypeLabels = remember {
        listOf(
            "酷安绿（默认）",
            "绯红",
            "粉红",
            "紫罗兰",
            "靛蓝",
            "湛蓝",
            "浅蓝",
            "青色",
            "水鸭青",
            "翠绿",
            "薄荷绿",
            "青柠",
            "明黄",
            "琥珀",
            "活力橙",
            "深橙",
            "暖棕",
            "蓝灰",
            "樱花粉",
            "自定义颜色",
        )
    }

    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSZLMIDDialog by remember { mutableStateOf(false) }
    var showFontScaleDialog by remember { mutableStateOf(false) }
    var showContentScaleDialog by remember { mutableStateOf(false) }
    var showImageQualityDialog by remember { mutableStateOf(false) }
    var showCleanCacheDialog by remember { mutableStateOf(false) }
    var showThemeTypeDialog by remember { mutableStateOf(false) }
    var cacheSize by remember { mutableStateOf(getTotalCacheSize(context)) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState)
                .padding(
                    start = paddingValues.calculateLeftPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    end = paddingValues.calculateRightPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    top = paddingValues.calculateTopPadding() + 12.dp,
                    bottom = 16.dp + paddingValues.calculateBottomPadding() + LocalBottomBarHeight.current,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "设置",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = ios.labelPrimary,
                )

                Box(Modifier.wrapContentSize(Alignment.TopEnd)) {
                    IosGlassIconButton(onClick = { dropdownMenuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "更多",
                            tint = ios.labelPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownMenuExpanded,
                        onDismissRequest = { dropdownMenuExpanded = false },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = ios.surfaceCard,
                    ) {
                        listOf("反馈", "关于").forEachIndexed { index, menu ->
                            DropdownMenuItem(
                                text = { Text(text = menu, color = ios.labelPrimary) },
                                onClick = {
                                    dropdownMenuExpanded = false
                                    when (index) {
                                        0 -> context.openInBrowser("$URL_SOURCE_CODE/issues")
                                        1 -> showAboutDialog = true
                                    }
                                },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            IosSectionHeader(title = "外观与主题")
            IosGroupedCard(modifier = Modifier.fillMaxWidth()) {
                SwitchListItem(
                    value = prefs.materialYou,
                    headlineText = "动态取色（Material You）",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Palette,
                            backgroundColor = ios.accentPurple,
                        )
                    },
                ) {
                    viewModel.setMaterialYou(it)
                }
                IosHairlineDivider(insetStart = 58.dp)
                StateDropdownListItem(
                    isEnable = !prefs.materialYou,
                    headlineText = "主题色彩",
                    value = prefs.themeType.name,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.ColorLens,
                            backgroundColor = MaterialTheme.colorScheme.primary,
                        )
                    },
                    selections = ThemeType.entries
                        .filter { it != ThemeType.UNRECOGNIZED }
                        .mapIndexed { index, themeType ->
                            SelectionItem(
                                label = themeTypeLabels.getOrElse(index) { themeType.name },
                                value = themeType.name,
                            )
                        },
                    onValueChanged = { index, _ ->
                        if (index == 19) {
                            showThemeTypeDialog = true
                        }
                        viewModel.setThemeType(ThemeType.forNumber(index))
                    },
                )
                IosHairlineDivider(insetStart = 58.dp)
                StateDropdownListItem(
                    isEnable = !prefs.materialYou,
                    headlineText = "调色风格",
                    value = prefs.paletteStyle,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            backgroundColor = ios.accentPink,
                        )
                    },
                    selections = PaletteStyle.entries.mapIndexed { index, style ->
                        SelectionItem(paletteStyleDisplayName(style), index)
                    },
                    onValueChanged = { index, _ ->
                        viewModel.setPaletteStyle(index)
                    },
                )
                IosHairlineDivider(insetStart = 58.dp)
                DropdownListItem(
                    headlineText = "深色主题",
                    value = prefs.themeMode.name,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.DarkMode,
                            backgroundColor = ios.accentIndigo,
                        )
                    },
                    selections = (0..2).map {
                        SelectionItem(
                            themeList[it],
                            ThemeMode.entries[it].name,
                        )
                    },
                    onValueChanged = { index, _ ->
                        viewModel.setDarkTheme(ThemeMode.forNumber(index))
                    },
                )
                IosHairlineDivider(insetStart = 58.dp)
                SwitchListItem(
                    value = prefs.pureBlack,
                    headlineText = "纯黑模式（OLED）",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Contrast,
                            backgroundColor = Color(0xFF2C2C2E),
                        )
                    },
                ) {
                    viewModel.setPureBlack(it)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "字体大小",
                    trailingText = "${Formatter().format("%.2f", prefs.fontScale)}x",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.FormatSize,
                            backgroundColor = ios.accentBlue,
                        )
                    },
                ) {
                    showFontScaleDialog = true
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "界面缩放",
                    trailingText = "${Formatter().format("%.2f", prefs.contentScale)}x",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.AspectRatio,
                            backgroundColor = ios.accentTeal,
                        )
                    },
                ) {
                    showContentScaleDialog = true
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "浏览与媒体")
            IosGroupedCard(modifier = Modifier.fillMaxWidth()) {
                DropdownListItem(
                    headlineText = "关注默认分组",
                    value = prefs.followType.name,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Bookmarks,
                            backgroundColor = ios.accentOrange,
                        )
                    },
                    selections = followList.mapIndexed { index, label ->
                        SelectionItem(label, FollowType.entries[index].name)
                    },
                    onValueChanged = { index, _ ->
                        viewModel.setFollowType(FollowType.forNumber(index))
                    },
                )
                IosHairlineDivider(insetStart = 58.dp)
                DropdownListItem(
                    headlineText = "图片加载质量",
                    value = prefs.imageQuality,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.HighQuality,
                            backgroundColor = ios.accentGreen,
                        )
                    },
                    selections = imageQualityList.mapIndexed { index, label ->
                        SelectionItem(label, index)
                    },
                    onValueChanged = { index, _ ->
                        viewModel.setImageQuality(index)
                    },
                )
                IosHairlineDivider(insetStart = 58.dp)
                SwitchListItem(
                    value = prefs.imageFilter,
                    headlineText = "暗黑图片压暗",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.FilterBAndW,
                            backgroundColor = ios.accentIndigo,
                        )
                    },
                ) {
                    viewModel.setImageFilter(it)
                }
                IosHairlineDivider(insetStart = 58.dp)
                SwitchListItem(
                    value = prefs.showSquare,
                    headlineText = "头条显示广场",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.GridView,
                            backgroundColor = ios.accentTeal,
                        )
                    },
                ) {
                    viewModel.setShowSquare(it)
                }
                IosHairlineDivider(insetStart = 58.dp)
                SwitchListItem(
                    value = prefs.openInBrowser,
                    headlineText = "外部浏览器打开",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.OpenInBrowser,
                            backgroundColor = ios.accentBlue,
                        )
                    },
                ) {
                    viewModel.setOpenInBrowser(it)
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "功能与数据")
            IosGroupedCard(modifier = Modifier.fillMaxWidth()) {
                SwitchListItem(
                    value = prefs.recordHistory,
                    headlineText = "浏览历史",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.History,
                            backgroundColor = ios.accentOrange,
                        )
                    },
                ) {
                    viewModel.setRecordHistory(it)
                }
                IosHairlineDivider(insetStart = 58.dp)
                SwitchListItem(
                    value = prefs.showEmoji,
                    headlineText = "表情自动联想",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.EmojiEmotions,
                            backgroundColor = ios.accentPink,
                        )
                    },
                ) {
                    viewModel.setShowEmoji(it)
                }
                IosHairlineDivider(insetStart = 58.dp)
                SwitchListItem(
                    value = prefs.checkUpdate,
                    headlineText = "启动检测更新",
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            backgroundColor = ios.accentGreen,
                        )
                    },
                ) {
                    viewModel.setCheckUpdate(it)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "用户黑名单",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Block,
                            backgroundColor = ios.accentRed,
                        )
                    },
                ) {
                    onViewBlackList(BlackListType.USER.name)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "话题黑名单",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Block,
                            backgroundColor = ios.accentRed,
                        )
                    },
                ) {
                    onViewBlackList(BlackListType.TOPIC.name)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "清理缓存",
                    trailingText = cacheSize,
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.CleaningServices,
                            backgroundColor = ios.accentRed,
                        )
                    },
                ) {
                    cacheSize = getTotalCacheSize(context)
                    showCleanCacheDialog = true
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "设备与调试")
            IosGroupedCard(modifier = Modifier.fillMaxWidth()) {
                BasicListItem(
                    headlineText = "设备参数",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Smartphone,
                            backgroundColor = ios.accentBlue,
                        )
                    },
                ) {
                    onParamsClick()
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "SZLM ID",
                    supportingText = prefs.szlmId.ifEmpty { null },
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
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "关于与支持")
            IosGroupedCard(modifier = Modifier.fillMaxWidth()) {
                BasicListItem(
                    headlineText = "问题反馈",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Feedback,
                            backgroundColor = ios.accentOrange,
                        )
                    },
                ) {
                    context.openInBrowser("$URL_SOURCE_CODE/issues")
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "关于应用",
                    trailingText = "${BuildConfig.VERSION_NAME}(${BuildConfig.VERSION_CODE})",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Info,
                            backgroundColor = ios.accentBlue,
                        )
                    },
                ) {
                    onAboutClick()
                }
            }
        }

        when {
            showAboutDialog -> {
                AboutDialog {
                    showAboutDialog = false
                }
            }

            showImageQualityDialog -> {
                ListItemDialog(
                    title = "图片加载质量",
                    list = imageQualityList,
                    selected = prefs.imageQuality,
                    onDismiss = {
                        showImageQualityDialog = false
                    },
                    setData = {
                        showImageQualityDialog = false
                        viewModel.setImageQuality(it)
                    },
                )
            }

            showThemeTypeDialog -> {
                EditTextDialog(
                    hint = "6650A4",
                    maxLength = 6,
                    data = prefs.seedColor,
                    title = "自定义主题色",
                    onDismiss = {
                        showThemeTypeDialog = false
                    },
                    setData = {
                        viewModel.setSeedColor(it)
                    },
                )
            }

            showSZLMIDDialog -> {
                EditTextDialog(
                    data = prefs.szlmId,
                    title = "SZLM ID",
                    onDismiss = {
                        showSZLMIDDialog = false
                    },
                    setData = {
                        viewModel.setSZLMId(it)
                        viewModel.setXAppDevice(
                            encode("$it; ; ; ${randomMacAddress()}; ${prefs.manufacturer}; ${prefs.brand}; ${prefs.model}; ${prefs.buildNumber}; null")
                        )
                    },
                )
            }

            showFontScaleDialog -> {
                SliderDialog(
                    data = prefs.fontScale,
                    title = "字体大小",
                    hint = "字体缩放",
                    onDismiss = {
                        showFontScaleDialog = false
                    },
                    setData = {
                        viewModel.setFontScale(it)
                    },
                )
            }

            showContentScaleDialog -> {
                SliderDialog(
                    data = prefs.contentScale,
                    title = "界面缩放",
                    hint = "界面缩放",
                    onDismiss = {
                        showContentScaleDialog = false
                    },
                    setData = {
                        viewModel.setContentScale(it)
                    },
                )
            }

            showCleanCacheDialog -> {
                CleanCacheDialog(
                    cacheSize = cacheSize,
                    onDismiss = {
                        showCleanCacheDialog = false
                    },
                    onClean = {
                        clearAllCache(context)
                        cacheSize = "0 B"
                    },
                )
            }
        }
    }
}

private fun paletteStyleDisplayName(style: PaletteStyle): String = when (style.name) {
    "TonalSpot" -> "色调柔和"
    "Neutral" -> "中性极简"
    "Vibrant" -> "鲜艳明快"
    "Expressive" -> "富有表现"
    "Rainbow" -> "彩虹缤纷"
    "FruitSalad" -> "果味混搭"
    "Monochrome" -> "单色纯粹"
    "Fidelity" -> "忠实还原"
    "Content" -> "内容自适应"
    else -> style.name
}

@Composable
fun CleanCacheDialog(
    cacheSize: String,
    onDismiss: () -> Unit,
    onClean: () -> Unit
) {
    val ios = LocalIosColors.current
    AlertDialog(
        shape = RoundedCornerShape(26.dp),
        containerColor = ios.surfaceCard,
        onDismissRequest = { onDismiss() },
        dismissButton = {
            TextButton(
                onClick = { onDismiss() },
            ) {
                Text(text = stringResource(id = android.R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onClean()
                },
            ) {
                Text(
                    text = stringResource(id = android.R.string.ok),
                    color = ios.accentRed,
                )
            }
        },
        text = {
            Text(
                text = "当前缓存大小：$cacheSize",
                color = ios.labelSecondary,
            )
        },
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "清理缓存",
                textAlign = TextAlign.Center,
                color = ios.labelPrimary,
            )
        },
    )
}

@Composable
fun ListItemDialog(
    title: String,
    list: List<String>,
    selected: Int,
    onDismiss: () -> Unit,
    setData: (Int) -> Unit
) {
    val ios = LocalIosColors.current
    AlertDialog(
        shape = RoundedCornerShape(26.dp),
        containerColor = ios.surfaceCard,
        onDismissRequest = { onDismiss() },
        confirmButton = {},
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                textAlign = TextAlign.Center,
                color = ios.labelPrimary,
            )
        },
        text = {
            LazyColumn {
                itemsIndexed(list) { index, itemTitle ->
                    ListItemDialogItem(itemTitle, selected == index) {
                        setData(index)
                    }
                }
            }
        },
    )
}

@Composable
fun ListItemDialogItem(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.clickable { onClick() }
    ) {
        RadioButton(selected = selected, onClick = { onClick() })
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterVertically),
            text = title,
        )
    }
}

@Composable
fun EditTextDialog(
    data: String,
    title: String,
    onDismiss: () -> Unit,
    setData: (String) -> Unit,
    hint: String? = null,
    maxLength: Int? = null,
) {
    val ios = LocalIosColors.current
    var text by remember {
        mutableStateOf(
            TextFieldValue(
                text = data,
                selection = TextRange(data.length),
            )
        )
    }
    val focusRequest = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        try {
            focusRequest.requestFocus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    AlertDialog(
        shape = RoundedCornerShape(26.dp),
        containerColor = ios.surfaceCard,
        onDismissRequest = { onDismiss() },
        dismissButton = {
            TextButton(
                onClick = { onDismiss() },
            ) {
                Text(text = stringResource(id = android.R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    setData(text.text)
                },
            ) {
                Text(text = stringResource(id = android.R.string.ok))
            }
        },
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                textAlign = TextAlign.Center,
                color = ios.labelPrimary,
            )
        },
        text = {
            OutlinedTextField(
                modifier = Modifier.focusRequester(focusRequest),
                value = text,
                shape = RoundedCornerShape(14.dp),
                onValueChange = {
                    if (maxLength != null) {
                        if (it.text.matches(Regex("^[0-9a-fA-F]{0,6}$"))) {
                            text = it
                        }
                    } else {
                        text = it
                    }
                },
                placeholder = {
                    hint?.let {
                        Text(text = it)
                    }
                },
            )
        },
    )
}

@Composable
fun SliderDialog(
    data: Float,
    title: String,
    hint: String,
    onDismiss: () -> Unit,
    setData: (Float) -> Unit
) {
    val ios = LocalIosColors.current
    var progress by remember { mutableFloatStateOf(data) }
    AlertDialog(
        shape = RoundedCornerShape(26.dp),
        containerColor = ios.surfaceCard,
        onDismissRequest = { onDismiss() },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    setData(1.0f)
                },
            ) {
                Text(text = "重置")
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    setData(progress)
                },
            ) {
                Text(text = stringResource(id = android.R.string.ok))
            }
        },
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                textAlign = TextAlign.Center,
                color = ios.labelPrimary,
            )
        },
        text = {
            Column(Modifier.fillMaxWidth()) {
                Slider(
                    value = progress,
                    onValueChange = { progress = it },
                    valueRange = 0.8f..1.3f,
                )
                Text(
                    text = "$hint：${Formatter().format("%.2f", progress)}x",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 15.sp * progress,
                    textAlign = TextAlign.Center,
                    color = ios.labelSecondary,
                )
            }
        },
    )
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    val ios = LocalIosColors.current
    val context = LocalContext.current
    Dialog(onDismissRequest = { onDismiss() }) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.elevatedCardColors()
                .copy(containerColor = ios.surfaceCard),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                val drawable = ResourcesCompat.getDrawable(
                    context.resources,
                    R.mipmap.ic_launcher,
                    context.theme,
                )
                Image(
                    painter = rememberDrawablePainter(drawable),
                    contentDescription = "icon",
                    modifier = Modifier.size(44.dp),
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 18.sp,
                        color = ios.labelPrimary,
                    )
                    Text(
                        text = "${BuildConfig.VERSION_NAME}(${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 13.sp,
                        color = ios.labelSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    HtmlText(
                        html = stringResource(
                            id = R.string.about_source_code,
                            "<b><a href=\"${URL_SOURCE_CODE}\">GitHub</a></b>"
                        )
                    )
                }
            }
        }
    }
}
