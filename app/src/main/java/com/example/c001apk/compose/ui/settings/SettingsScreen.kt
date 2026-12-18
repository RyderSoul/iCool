package com.example.c001apk.compose.ui.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.FilterBAndW
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.automirrored.rounded.LabelOff
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.BuildConfig
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.constant.Constants.ICOOL_ISSUES_URL
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.blacklist.BlackListType
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.component.settings.DropdownListItem
import com.example.c001apk.compose.ui.component.settings.SelectionItem
import com.example.c001apk.compose.ui.component.settings.StateBasicListItem
import com.example.c001apk.compose.ui.component.settings.StateDropdownListItem
import com.example.c001apk.compose.ui.component.settings.SwitchListItem
import com.example.c001apk.compose.ui.theme.GlassEffectMode
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSectionHeader
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.IosSquircleIcon
import com.example.c001apk.compose.ui.theme.LightIosColors
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.CacheDataManager.clearAllCache
import com.example.c001apk.compose.util.CacheDataManager.getTotalCacheSize
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.openInBrowser
import com.materialkolor.PaletteStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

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
    val scrollState = rememberScrollState()
    val layoutDirection = LocalLayoutDirection.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bottomBarHeight = LocalBottomBarHeight.current
    val cardShape = remember { RoundedCornerShape(IosRadii.Card) }

    val supportsMaterialYou = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val isCustomThemeEnabled = !(supportsMaterialYou && prefs.materialYou)
    val isDarkAvailable = prefs.themeMode != ThemeMode.ALWAYS_OFF

    val imageQualityList = remember { listOf("Wi-Fi 自动原图", "总是原图", "优先缩略图") }
    val themeModeLabels = remember { listOf("跟随系统", "总是深色", "总是浅色") }
    val followList = remember { listOf("全部", "好友", "话题", "数码", "应用") }
    val glassModeSelections = remember {
        listOf(
            SelectionItem("轻量模糊（推荐）", GlassEffectMode.LIGHTWEIGHT.value),
            SelectionItem("精致实时模糊", GlassEffectMode.REALTIME.value),
            SelectionItem("纯半透明（省电）", GlassEffectMode.OFF.value),
        )
    }
    val themeTypeLabels = remember {
        listOf(
            "酷安绿",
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
            "自定义",
        )
    }

    var showSZLMIDDialog by remember { mutableStateOf(false) }
    var showFontScaleDialog by remember { mutableStateOf(false) }
    var showContentScaleDialog by remember { mutableStateOf(false) }
    var showCleanCacheDialog by remember { mutableStateOf(false) }
    var showColorPickerDialog by remember { mutableStateOf(false) }
    var showCustomColorDialog by remember { mutableStateOf(false) }
    var cacheSize by remember { mutableStateOf("计算中…") }

    LaunchedEffect(Unit) {
        val computed = withContext(Dispatchers.IO) {
            runCatching { getTotalCacheSize(context.applicationContext) }.getOrDefault("0 B")
        }
        cacheSize = computed
    }

    val currentThemeIndex = ThemeType.entries.indexOf(prefs.themeType).coerceIn(0, 19)
    val currentThemeLabel = themeTypeLabels.getOrElse(currentThemeIndex) { "酷安绿" }
    val currentThemeColor = remember(currentThemeIndex, prefs.seedColor) {
        resolveThemeSwatchColor(currentThemeIndex, prefs.seedColor)
    }
    val deviceSummary = remember(prefs.brand, prefs.model, prefs.versionName) {
        val modelLabel = listOf(prefs.brand, prefs.model)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { "默认伪装设备" }
        "$modelLabel · v${prefs.versionName.ifBlank { Constants.VERSION_NAME }}"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
    ) { paddingValues ->
        val navBottomPadding = if (paddingValues.calculateBottomPadding() == 0.dp) {
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        } else {
            0.dp
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    start = paddingValues.calculateLeftPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    end = paddingValues.calculateRightPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    bottom = 16.dp + paddingValues.calculateBottomPadding() + bottomBarHeight + navBottomPadding,
                ),
        ) {
            Text(
                text = "设置",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = ios.labelPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            IosSectionHeader(title = "外观与显示")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                DropdownListItem(
                    headlineText = "深色模式",
                    value = prefs.themeMode.name,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.DarkMode,
                            backgroundColor = ios.accentIndigo,
                        )
                    },
                    selections = (0..2).map {
                        SelectionItem(
                            themeModeLabels[it],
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
                    isEnable = isDarkAvailable,
                    headlineText = "纯黑背景（OLED）",
                    supportingText = if (isDarkAvailable) {
                        "深色模式下启用纯黑画布，减少屏幕功耗"
                    } else {
                        "当前已强制浅色模式，切换深色后生效"
                    },
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.Contrast,
                            backgroundColor = if (ios.isDark) ios.surfaceSecondaryFill else ios.labelPrimary.copy(alpha = 0.82f),
                        )
                    },
                ) {
                    viewModel.setPureBlack(it)
                }
                if (supportsMaterialYou) {
                    IosHairlineDivider(insetStart = 58.dp)
                    SwitchListItem(
                        value = prefs.materialYou,
                        headlineText = "动态取色（Material You）",
                        supportingText = "自动提取系统壁纸主色作为应用强调色",
                        leadingIcon = {
                            IosSquircleIcon(
                                imageVector = Icons.Rounded.Palette,
                                backgroundColor = ios.accentPurple,
                            )
                        },
                    ) {
                        viewModel.setMaterialYou(it)
                    }
                }
                IosHairlineDivider(insetStart = 58.dp)
                StateBasicListItem(
                    isEnable = isCustomThemeEnabled,
                    headlineText = "主题色彩",
                    supportingText = if (isCustomThemeEnabled) {
                        "包含 19 套预设色与自定义十六进制色"
                    } else {
                        "关闭动态取色后可手动选择主题色"
                    },
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.ColorLens,
                            backgroundColor = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(currentThemeColor)
                                    .border(0.5.dp, ios.artworkBorder, CircleShape)
                            )
                            Text(
                                text = currentThemeLabel,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = if (isCustomThemeEnabled) ios.labelSecondary else ios.labelTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                ) {
                    showColorPickerDialog = true
                }
                IosHairlineDivider(insetStart = 58.dp)
                StateDropdownListItem(
                    isEnable = isCustomThemeEnabled,
                    headlineText = "调色风格",
                    supportingText = "控制主题色板的饱和度与层次",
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
                    headlineText = "液态玻璃效果",
                    supportingText = "旧机型或追求极致流畅时可切换为纯半透明",
                    value = prefs.glassEffectMode,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.BlurOn,
                            backgroundColor = ios.accentTeal,
                        )
                    },
                    selections = glassModeSelections,
                    onValueChanged = { _, value ->
                        viewModel.setGlassEffectMode(value)
                    },
                )
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "字体大小",
                    trailingText = String.format(Locale.US, "%.2fx", prefs.fontScale),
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
                    trailingText = String.format(Locale.US, "%.2fx", prefs.contentScale),
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.AspectRatio,
                            backgroundColor = ios.accentGreen,
                        )
                    },
                ) {
                    showContentScaleDialog = true
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "浏览与媒体")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                DropdownListItem(
                    headlineText = "关注页默认分组",
                    supportingText = "进入「关注」频道时默认展示的分类",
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
                    headlineText = "看图默认画质",
                    supportingText = "控制全屏大图预览时是否默认加载原图",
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
                    isEnable = isDarkAvailable,
                    headlineText = "深色模式压暗图片",
                    supportingText = "夜间浏览时轻度压暗高亮图片，降低视觉刺激",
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
                    value = prefs.showEmoji,
                    headlineText = "解析酷安表情",
                    supportingText = "将动态与评论中的 [表情] 文本渲染为表情图标",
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
                    value = prefs.showSquare,
                    headlineText = "推荐页显示快捷广场",
                    supportingText = "在推荐动态流中显示快捷入口与精选横滑卡片",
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
                    headlineText = "使用外部浏览器打开链接",
                    supportingText = "点击站外网址时调用系统默认浏览器",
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

            IosSectionHeader(title = "数据与本地管理")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                SwitchListItem(
                    value = prefs.recordHistory,
                    headlineText = "记录浏览历史",
                    supportingText = "本地保存看过的动态，可在「消息」页回看",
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
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "用户黑名单",
                    supportingText = "管理已屏蔽的酷安用户",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.PersonOff,
                            backgroundColor = ios.accentRed,
                        )
                    },
                ) {
                    onViewBlackList(BlackListType.USER.name)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "话题黑名单",
                    supportingText = "管理已屏蔽的话题关键词",
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.AutoMirrored.Rounded.LabelOff,
                            backgroundColor = ios.accentOrange,
                        )
                    },
                ) {
                    onViewBlackList(BlackListType.TOPIC.name)
                }
                IosHairlineDivider(insetStart = 58.dp)
                BasicListItem(
                    headlineText = "清理应用缓存",
                    supportingText = "清除本地图片与临时缓存文件",
                    trailingText = cacheSize,
                    showChevron = true,
                    leadingIcon = {
                        IosSquircleIcon(
                            imageVector = Icons.Rounded.CleaningServices,
                            backgroundColor = ios.accentRed,
                        )
                    },
                ) {
                    scope.launch {
                        cacheSize = withContext(Dispatchers.IO) {
                            runCatching { getTotalCacheSize(context.applicationContext) }
                                .getOrDefault("0 B")
                        }
                        showCleanCacheDialog = true
                    }
                }
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "高级与接口参数")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
                BasicListItem(
                    headlineText = "设备伪装参数",
                    supportingText = deviceSummary,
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
            }

            Spacer(modifier = Modifier.height(IosSpacing.SectionGap))

            IosSectionHeader(title = "关于与支持")
            IosGroupedCard(modifier = Modifier.fillMaxWidth(), shape = cardShape) {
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
            showColorPickerDialog -> {
                ThemeColorPickerDialog(
                    selectedIndex = currentThemeIndex,
                    labels = themeTypeLabels,
                    customSeedHex = prefs.seedColor,
                    onDismiss = { showColorPickerDialog = false },
                    onSelectPreset = { index ->
                        showColorPickerDialog = false
                        viewModel.setThemeType(ThemeType.forNumber(index))
                    },
                    onSelectCustom = {
                        showColorPickerDialog = false
                        showCustomColorDialog = true
                    },
                )
            }

            showCustomColorDialog -> {
                EditTextDialog(
                    hint = "6位十六进制色值，例如 0F9D58",
                    maxLength = 6,
                    data = prefs.seedColor,
                    title = "自定义主题色",
                    showColorPreview = true,
                    onDismiss = {
                        showCustomColorDialog = false
                    },
                    setData = { hex ->
                        val cleaned = hex.trim()
                        if (cleaned.length == 6) {
                            viewModel.setCustomThemeColor(cleaned.uppercase(Locale.US))
                        } else {
                            context.makeToast("请输入完整的 6 位十六进制色值")
                        }
                    },
                )
            }

            showSZLMIDDialog -> {
                EditTextDialog(
                    data = prefs.szlmId,
                    hint = "留空则清除自定义标识",
                    title = "SZLM ID",
                    onDismiss = {
                        showSZLMIDDialog = false
                    },
                    setData = {
                        viewModel.setSZLMId(it)
                    },
                )
            }

            showFontScaleDialog -> {
                SliderDialog(
                    data = prefs.fontScale,
                    title = "字体大小",
                    hint = "当前倍率",
                    previewSample = "iCool 动态正文排版预览，调整滑块查看舒适阅读字号。",
                    valueRange = 0.85f..1.30f,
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
                    hint = "当前缩放",
                    previewSample = "控制整体控件与间距密度，建议保持 0.90x ~ 1.10x。",
                    valueRange = 0.85f..1.15f,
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
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                clearAllCache(context.applicationContext)
                            }
                            cacheSize = withContext(Dispatchers.IO) {
                                runCatching { getTotalCacheSize(context.applicationContext) }
                                    .getOrDefault("0 B")
                            }
                            context.makeToast("缓存已清理")
                        }
                    },
                )
            }
        }

        LaunchedEffect(viewModel.toastText) {
            viewModel.toastText?.let {
                viewModel.resetToastText()
                context.makeToast(it)
            }
        }
    }
}

private fun resolveThemeSwatchColor(index: Int, customSeedHex: String): Color {
    val preset = Constants.seedColors.getOrNull(index)
    if (preset != null) return Color(preset)
    val parsed = customSeedHex.trim()
        .takeIf { it.length == 6 || it.length == 8 }
        ?.let { hex -> (if (hex.length == 6) "FF$hex" else hex).toLongOrNull(16) }
    return Color(parsed ?: Constants.seedColors[0])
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
private fun ThemeColorPickerDialog(
    selectedIndex: Int,
    labels: List<String>,
    customSeedHex: String,
    onDismiss: () -> Unit,
    onSelectPreset: (Int) -> Unit,
    onSelectCustom: () -> Unit,
) {
    val ios = LocalIosColors.current
    val totalCount = 20 // 0..18 presets + 19 custom, aligned with ThemeType & Constants.seedColors
    val columns = 5
    val rows = (totalCount + columns - 1) / columns

    AlertDialog(
        shape = RoundedCornerShape(26.dp),
        containerColor = ios.surfaceCard,
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "关闭", color = ios.labelSecondary)
            }
        },
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "选择主题色彩",
                textAlign = TextAlign.Center,
                color = ios.labelPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(rows) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        repeat(columns) { col ->
                            val index = row * columns + col
                            if (index < totalCount) {
                                val isSelected = selectedIndex == index
                                val isCustom = index == 19
                                val swatchColor = resolveThemeSwatchColor(index, customSeedHex)
                                val label = labels.getOrElse(index) { "" }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (isCustom) onSelectCustom() else onSelectPreset(index)
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(
                                                width = if (isSelected) 2.dp else 0.5.dp,
                                                color = if (isSelected) ios.labelPrimary else ios.artworkBorder,
                                                shape = CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        val swatchIconTint =
                                            if (swatchColor.luminance() > 0.55f) {
                                                LightIosColors.labelPrimary
                                            } else {
                                                ios.mediaOverlayContent
                                            }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = swatchIconTint,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        } else if (isCustom) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = null,
                                                tint = swatchIconTint,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        ),
                                        color = if (isSelected) ios.labelPrimary else ios.labelSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        },
    )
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
                Text(text = "取消", color = ios.labelSecondary)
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
                    text = "立即清理",
                    color = ios.accentRed,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        text = {
            Text(
                text = "当前缓存体积约为 $cacheSize。清理不会影响登录状态、收藏与浏览历史。",
                color = ios.labelSecondary,
            )
        },
        title = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "清理应用缓存",
                textAlign = TextAlign.Center,
                color = ios.labelPrimary,
            )
        },
    )
}

@Composable
fun EditTextDialog(
    data: String,
    title: String,
    onDismiss: () -> Unit,
    setData: (String) -> Unit,
    hint: String? = null,
    maxLength: Int? = null,
    showColorPreview: Boolean = false,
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
        runCatching { focusRequest.requestFocus() }
    }
    val previewColor = remember(text.text, showColorPreview) {
        if (!showColorPreview) null
        else text.text.trim().takeIf { it.length == 6 }?.let { hex ->
            "FF$hex".toLongOrNull(16)?.let { Color(it) }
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
                Text(text = "取消", color = ios.labelSecondary)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    setData(text.text)
                },
            ) {
                Text(text = "确定", fontWeight = FontWeight.SemiBold)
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
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequest),
                    value = text,
                    singleLine = maxLength != null,
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = if (showColorPreview) {
                        {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(previewColor ?: ios.surfaceSecondaryFill)
                                    .border(0.5.dp, ios.artworkBorder, CircleShape)
                            )
                        }
                    } else null,
                    onValueChange = {
                        if (maxLength != null) {
                            val cleaned = it.text.removePrefix("#")
                            if (cleaned.matches(Regex("^[0-9a-fA-F]{0,$maxLength}$"))) {
                                text = it.copy(text = cleaned)
                            }
                        } else {
                            text = it
                        }
                    },
                    placeholder = {
                        hint?.let {
                            Text(text = it, color = ios.labelTertiary)
                        }
                    },
                )
            }
        },
    )
}

@Composable
fun SliderDialog(
    data: Float,
    title: String,
    hint: String,
    previewSample: String = "",
    valueRange: ClosedFloatingPointRange<Float> = 0.85f..1.30f,
    onDismiss: () -> Unit,
    setData: (Float) -> Unit
) {
    val ios = LocalIosColors.current
    var progress by remember {
        mutableFloatStateOf(data.coerceIn(valueRange.start, valueRange.endInclusive))
    }
    AlertDialog(
        shape = RoundedCornerShape(26.dp),
        containerColor = ios.surfaceCard,
        onDismissRequest = { onDismiss() },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消", color = ios.labelSecondary)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val snapped = (progress * 20f).roundToInt() / 20f
                    onDismiss()
                    setData(snapped)
                },
            ) {
                Text(text = "确定", fontWeight = FontWeight.SemiBold)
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
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "$hint：${String.format(Locale.US, "%.2fx", progress)}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = ios.labelPrimary,
                    )
                    TextButton(
                        onClick = { progress = 1.0f },
                        enabled = progress != 1.0f,
                    ) {
                        Text(text = "恢复默认 (1.00x)", fontSize = 12.sp)
                    }
                }
                Slider(
                    value = progress,
                    onValueChange = { progress = (it * 20f).roundToInt() / 20f },
                    valueRange = valueRange,
                )
                if (previewSample.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ios.surfaceElevated)
                            .border(0.5.dp, ios.cardBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = previewSample,
                            fontSize = 14.sp * progress,
                            lineHeight = 20.sp * progress,
                            color = ios.labelPrimary,
                        )
                    }
                }
            }
        },
    )
}
