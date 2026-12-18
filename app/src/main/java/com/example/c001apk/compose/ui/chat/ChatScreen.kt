package com.example.c001apk.compose.ui.chat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.res.ResourcesCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.OSSUploadPrepareModel
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.ChatEditText
import com.example.c001apk.compose.ui.component.cards.CardIndicator
import com.example.c001apk.compose.ui.component.cards.ChatLeftCard
import com.example.c001apk.compose.ui.component.cards.ChatRightCard
import com.example.c001apk.compose.ui.component.cards.ChatTimeCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.EmojiUtils
import com.example.c001apk.compose.util.EmojiUtils.coolBList
import com.example.c001apk.compose.util.EmojiUtils.emojiList
import com.example.c001apk.compose.util.OSSUtil
import com.example.c001apk.compose.util.OSSUtil.toHex
import com.example.c001apk.compose.util.OssUploadUtil.ossUpload
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.makeToast
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Created by bggRGjQaUbCoE on 2024/6/19
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onBackClick: () -> Unit,
    ukey: String,
    uid: String,
    username: String,
    onViewUser: (String) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {

    val viewModel =
        hiltViewModel<ChatViewModel, ChatViewModel.ViewModelFactory>(key = ukey) { factory ->
            factory.create(ukey = ukey)
        }

    val ios = LocalIosColors.current
    val currentUid = LocalUserPreferences.current.uid
    val context = LocalContext.current
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var clearText by remember { mutableStateOf(false) }
    var clearFocus by remember { mutableStateOf(false) }
    val windowInsets = WindowInsets.navigationBars

    LaunchedEffect(key1 = viewModel.scroll) {
        if (viewModel.scroll) {
            clearText = true
            delay(150)
            lazyListState.scrollToItem(0)
            viewModel.reset()
        }
    }

    fun onClearFocus() {
        clearFocus = true
    }

    val pickVisualMedia =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let { uri1 ->
                scope.launch {
                    try {
                        val prepared = OSSUtil.prepareImagesForUpload(
                            context.contentResolver,
                            listOf(uri1),
                        ).firstOrNull()
                        if (prepared == null) {
                            context.makeToast("无法读取图片信息")
                            return@launch
                        }
                        val md5 = prepared.md5.toHex()
                        val type = prepared.mimeType

                        viewModel.uriList = listOf(prepared.uri)
                        viewModel.md5List = listOf(prepared.md5)
                        viewModel.typeList = listOf(type)
                        val ext = if (type.startsWith("image/")) type.substring(6) else "jpg"
                        val list = listOf(
                            OSSUploadPrepareModel(
                                name = "${UUID.randomUUID().toString().replace("-", "")}.$ext",
                                resolution = "${prepared.width}x${prepared.height}",
                                md5 = md5,
                            )
                        )
                        viewModel.onPostOSSUploadPrepare(uid, list)
                    } catch (e: Exception) {
                        context.makeToast(e.message ?: "读取图片失败")
                        e.printStackTrace()
                    }
                }
            }
        }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.glassTintBar),
            ) {
                TopAppBar(
                    windowInsets = WindowInsets.systemBars
                        .only(WindowInsetsSides.Start + WindowInsetsSides.Top),
                    navigationIcon = {
                        BackButton {
                            clearFocus = true
                            onBackClick()
                        }
                    },
                    title = {
                        Text(
                            text = username,
                            style = MaterialTheme.typography.titleLarge,
                            color = ios.labelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { dropdownMenuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreHoriz,
                                    contentDescription = "更多",
                                    tint = ios.labelPrimary,
                                )
                            }
                            DropdownMenu(
                                expanded = dropdownMenuExpanded,
                                onDismissRequest = { dropdownMenuExpanded = false },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = ios.surfaceCard,
                                border = BorderStroke(0.5.dp, ios.cardBorder),
                            ) {
                                listOf("查看主页", "屏蔽", "举报").forEachIndexed { index, menu ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = menu,
                                                color = if (index == 2) ios.accentRed else ios.labelPrimary,
                                            )
                                        },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            when (index) {
                                                0 -> {
                                                    onClearFocus()
                                                    onViewUser(uid)
                                                }

                                                1 -> viewModel.onBlockUser(uid)
                                                2 -> {
                                                    onClearFocus()
                                                    onReport(uid, ReportType.USER)
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
                IosHairlineDivider()
            }
        },
        contentWindowInsets = ScaffoldDefaults
            .contentWindowInsets
            .exclude(WindowInsets.navigationBars)
            .exclude(WindowInsets.ime),
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                )
                .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Start))
        ) {

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                reverseLayout = true,
                state = lazyListState,
            ) {
                when (viewModel.loadingState) {
                    LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                        item(key = "loadingState") {
                            Box(modifier = Modifier.fillParentMaxSize()) {
                                LoadingCard(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(horizontal = 10.dp),
                                    state = viewModel.loadingState,
                                    onClick = if (viewModel.loadingState is LoadingState.Loading) null
                                    else viewModel::loadMore
                                )
                            }
                        }
                    }

                    is LoadingState.Success -> {
                        val chatList = (viewModel.loadingState as LoadingState.Success).response
                        itemsIndexed(
                            items = chatList,
                            key = { idx, item -> "${item.entityId}_${item.dateline}_$idx" },
                        ) { index, item ->
                            when (item.entityType) {
                                "message" -> when (item.fromuid) {
                                    currentUid ->
                                        ChatRightCard(
                                            data = item,
                                            onGetImageUrl = viewModel::onGetImageUrl,
                                            onLongClick = { id, msg, url ->
                                                onClearFocus()
                                                viewModel.deleteId = id
                                                viewModel.message = msg
                                                viewModel.pic = url
                                                showDialog = true
                                            },
                                            onViewUser = { targetUid ->
                                                onClearFocus()
                                                onViewUser(targetUid)
                                            },
                                            onClearFocus = ::onClearFocus
                                        )

                                    else ->
                                        ChatLeftCard(
                                            data = item,
                                            onGetImageUrl = viewModel::onGetImageUrl,
                                            onLongClick = { id, msg, url ->
                                                onClearFocus()
                                                viewModel.deleteId = id
                                                viewModel.message = msg
                                                viewModel.pic = url
                                                showDialog = true
                                            },
                                            onViewUser = { targetUid ->
                                                onClearFocus()
                                                onViewUser(targetUid)
                                            },
                                            onClearFocus = ::onClearFocus
                                        )
                                }

                                "messageExtra" -> ChatTimeCard(title = item.title.orEmpty())
                            }

                            if (index == chatList.lastIndex && !viewModel.isEnd) {
                                LaunchedEffect(chatList.size, viewModel.isEnd) {
                                    if (!viewModel.isEnd) {
                                        viewModel.loadMore()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ChatBottom(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.glassTintBar)
                    .imePadding()
                    .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Start + WindowInsetsSides.Bottom)),
                onPickImage = {
                    onClearFocus()
                    val options = ActivityOptionsCompat.makeCustomAnimation(
                        context,
                        R.anim.anim_bottom_sheet_slide_up,
                        R.anim.anim_bottom_sheet_slide_down
                    )
                    pickVisualMedia.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        options
                    )
                },
                onSendMessage = {
                    viewModel.onSendMessage(uid, it, EMPTY_STRING)
                },
                clearFocus = clearFocus,
                clearText = clearText,
                resetClear = {
                    clearText = false
                },
                resetFocus = {
                    clearFocus = false
                },
                onClearFocus = ::onClearFocus,
                viewModel = viewModel,
            )
        }

    }

    when {
        viewModel.showUploadDialog -> {
            LoadingDialog()
        }

        showDialog -> {
            Dialog(onDismissRequest = { showDialog = false }) {
                IosGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(IosRadii.GroupedCard),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "删除",
                            color = ios.accentRed,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showDialog = false
                                    viewModel.onDeleteMsg()
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            style = MaterialTheme.typography.titleSmall
                        )
                        if (viewModel.pic.isEmpty()) {
                            IosHairlineDivider(insetStart = 24.dp, insetEnd = 24.dp)
                            Text(
                                text = "复制",
                                color = ios.labelPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showDialog = false
                                        context.copyText(viewModel.message)
                                    }
                                    .padding(horizontal = 24.dp, vertical = 14.dp),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }

    val pendingUpload = viewModel.uploadImage
    LaunchedEffect(pendingUpload) {
        val responseData = pendingUpload ?: return@LaunchedEffect
        viewModel.resetUploadImage()
        withContext(Dispatchers.IO) {
            ossUpload(
                context = context,
                responseData = responseData,
                uriList = viewModel.uriList,
                typeList = viewModel.typeList,
                md5List = viewModel.md5List,
                iOnSuccess = {
                    scope.launch(Dispatchers.Main) {
                        viewModel.onSendMessage(
                            uid,
                            EMPTY_STRING,
                            "/${responseData.fileInfo.getOrNull(0)?.uploadFileName}"
                        )
                    }
                },
                iOnFailure = {
                    scope.launch(Dispatchers.Main) {
                        viewModel.showUploadDialog = false
                        context.makeToast("图片上传失败")
                    }
                },
                closeDialog = {
                    scope.launch(Dispatchers.Main) {
                        viewModel.showUploadDialog = false
                    }
                }
            )
        }
    }

}

@Composable
fun ChatBottom(
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel,
    onPickImage: () -> Unit,
    onSendMessage: (String) -> Unit,
    clearText: Boolean,
    resetClear: () -> Unit,
    clearFocus: Boolean,
    resetFocus: () -> Unit,
    onClearFocus: () -> Unit,
) {
    val ios = LocalIosColors.current
    val recentList by
    viewModel.recentEmojiData.collectAsStateWithLifecycle(initialValue = emptyList())
    var shouldShowSendBtn by remember { mutableStateOf(false) }
    var showEmojiPanel by remember { mutableStateOf(false) }
    var clickedEmoji by remember { mutableStateOf<String?>(null) }
    var textInput by remember { mutableStateOf(EMPTY_STRING) }
    var pagerState: PagerState
    val context = LocalContext.current

    Column(modifier = modifier) {
        IosHairlineDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable {
                        onClearFocus()
                        showEmojiPanel = !showEmojiPanel
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector = Icons.Outlined.EmojiEmotions,
                    contentDescription = "表情",
                    colorFilter = ColorFilter.tint(ios.labelSecondary),
                )
            }
            ChatEditText(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(ios.surfaceCard, CircleShape)
                    .border(0.5.dp, ios.cardBorder, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                showSendBtn = { shouldShowSendBtn = it },
                updateInputText = {
                    textInput = it
                },
                clearText = clearText,
                resetClear = resetClear,
                clearFocus = clearFocus,
                resetFocus = resetFocus,
                clickedEmoji = clickedEmoji,
                resetEmoji = {
                    clickedEmoji = null
                },
                onCloseEmojiPanel = {
                    showEmojiPanel = false
                },
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (shouldShowSendBtn) MaterialTheme.colorScheme.primary else ios.surfaceCard,
                        CircleShape,
                    )
                    .then(
                        if (shouldShowSendBtn) {
                            Modifier
                        } else {
                            Modifier.border(0.5.dp, ios.cardBorder, CircleShape)
                        }
                    )
                    .clickable {
                        if (!shouldShowSendBtn)
                            onPickImage()
                        else
                            onSendMessage(textInput)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    imageVector =
                    if (!shouldShowSendBtn)
                        Icons.Outlined.AddPhotoAlternate
                    else
                        Icons.AutoMirrored.Rounded.Send,
                    contentDescription = if (!shouldShowSendBtn) "选择图片" else "发送",
                    colorFilter = ColorFilter.tint(
                        if (shouldShowSendBtn) MaterialTheme.colorScheme.onPrimary else ios.labelSecondary
                    ),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (showEmojiPanel) {
            pagerState = rememberPagerState(
                initialPage = if (recentList.isEmpty()) 1 else 0,
                pageCount = { 3 }
            )
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) { index ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    val pagerState1 = rememberPagerState {
                        when (index) {
                            0 -> 1
                            1 -> 4
                            2 -> 2
                            else -> 0
                        }
                    }
                    HorizontalPager(
                        state = pagerState1,
                        modifier = Modifier.fillMaxWidth()
                    ) { index0 ->
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(7),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(28) {
                                val emojiName = when (index) {
                                    0 -> recentList.getOrNull(it)?.data
                                    1 -> emojiList.getOrNull(index0)?.getOrNull(it)?.first
                                    2 -> coolBList.getOrNull(index0)?.getOrNull(it)?.first
                                    else -> null
                                }
                                val emojiRes = when (index) {
                                    0 -> emojiName?.let { name ->
                                        EmojiUtils.emojiMap[name]
                                    }

                                    1 -> emojiList.getOrNull(index0)?.getOrNull(it)?.second
                                    2 -> coolBList.getOrNull(index0)?.getOrNull(it)?.second
                                    else -> null
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable {
                                            emojiName?.let { name ->
                                                clickedEmoji = name
                                                if (pagerState.currentPage != 0) {
                                                    viewModel.updateRecentEmoji(
                                                        name,
                                                        recentList.size,
                                                        recentList.lastOrNull()?.data
                                                    )
                                                }
                                            }
                                            if (it == 27) clickedEmoji = "[c001apk]"
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (emojiRes != null) {
                                        Image(
                                            painter = rememberDrawablePainter(
                                                drawable = ResourcesCompat.getDrawable(
                                                    context.resources,
                                                    emojiRes,
                                                    context.theme
                                                )
                                            ),
                                            contentDescription = null,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    } else if (it == 27) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                            contentDescription = "退格",
                                            tint = ios.labelSecondary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }

                            }
                        }
                    }
                    CardIndicator(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 10.dp),
                        pagerState = pagerState1,
                        defColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    )
                }
            }
            IosHairlineDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(CircleShape)
                    .background(ios.surfaceElevated, CircleShape)
                    .border(0.5.dp, ios.cardBorder, CircleShape)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextIndicator(
                    index = 0,
                    title = "最近",
                    pagerState = pagerState,
                )
                TextIndicator(
                    index = 1,
                    title = "默认",
                    pagerState = pagerState,
                )
                TextIndicator(
                    index = 2,
                    title = "酷币",
                    pagerState = pagerState,
                )
            }
        }
    }
}

@Composable
fun RowScope.TextIndicator(
    modifier: Modifier = Modifier,
    index: Int,
    title: String,
    pagerState: PagerState,
) {
    val ios = LocalIosColors.current
    val scope = rememberCoroutineScope()
    val selected = pagerState.currentPage == index
    val pillBg by animateColorAsState(
        targetValue = if (selected) ios.surfaceCard else Color.Transparent,
        animationSpec = tween(180),
        label = "chatEmojiSegBg",
    )
    Text(
        text = title,
        modifier = modifier
            .weight(1f)
            .clip(CircleShape)
            .background(pillBg, CircleShape)
            .then(
                if (selected) Modifier.border(0.5.dp, ios.cardBorder, CircleShape)
                else Modifier
            )
            .clickable {
                scope.launch {
                    pagerState.animateScrollToPage(index)
                }
            }
            .padding(vertical = 7.dp),
        color = if (selected) ios.labelPrimary else ios.labelSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        ),
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun LoadingDialog() {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false)
    ) {
        IosGroupedCard(
            modifier = Modifier.size(100.dp),
            shape = RoundedCornerShape(20.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}