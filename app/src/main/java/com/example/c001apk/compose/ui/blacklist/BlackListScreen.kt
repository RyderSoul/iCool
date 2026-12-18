package com.example.c001apk.compose.ui.blacklist

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.isDigitsOnly
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.StringEntity
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.component.cards.SearchHistoryCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSectionHeader
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.makeToast
import com.google.gson.Gson
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Created by bggRGjQaUbCoE on 2024/6/16
 */

enum class BlackListType {
    USER, TOPIC
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BlackListScreen(
    onBackClick: () -> Unit,
    type: String,
    onViewUser: (String) -> Unit,
    onViewTopic: (String) -> Unit,
) {
    val ios = LocalIosColors.current
    val layoutDirection = LocalLayoutDirection.current
    val viewModel =
        hiltViewModel<BlackListViewModel, BlackListViewModel.ViewModelFactory>(key = type) { factory ->
            factory.create(BlackListType.valueOf(type))
        }
    val blackList by viewModel.blackList.collectAsStateWithLifecycle(initialValue = emptyList())

    val context = LocalContext.current
    val focusRequest = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        try {
            focusRequest.requestFocus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    var textInput by remember { mutableStateOf(TextFieldValue(text = EMPTY_STRING)) }
    val textStyle = LocalTextStyle.current
    var showClearDialog by remember { mutableStateOf(false) }
    val rememberScrollState = rememberScrollState()

    val backupSAFLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) backup@{ uri ->
            if (uri == null) return@backup
            try {
                val success = context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(Gson().toJson(blackList.map { it.data }).toByteArray())
                    true
                } ?: false
                context.makeToast(if (success) "导出成功" else "导出失败")
            } catch (e: Exception) {
                context.makeToast("导出失败")
                e.printStackTrace()
            }
        }

    fun onBackup() {
        if (blackList.isEmpty()) {
            context.makeToast("黑名单为空")
        } else {
            try {
                val date =
                    SimpleDateFormat(
                        "yyyy-MM-dd_HH.mm.ss", Locale.getDefault()
                    ).format(Date())
                backupSAFLauncher.launch("${type.lowercase()}_blacklist_$date.json")
            } catch (e: Exception) {
                context.makeToast("导出失败")
                e.printStackTrace()
            }
        }
    }

    val restoreSAFLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) restore@{ uri ->
            if (uri == null) return@restore
            try {
                val string = context.contentResolver
                    .openInputStream(uri)?.reader()?.use { it.readText() }
                    ?: throw IOException("备份文件已损坏")
                val dataList: List<String> = viewModel.parseImportJson(string).getOrThrow()
                val currentSet = blackList.mapTo(HashSet()) { it.data }
                val newList = dataList.filter { it !in currentSet }
                if (newList.isNotEmpty()) {
                    viewModel.insertList(newList.map { StringEntity(it) })
                }
                context.makeToast("导入成功")
            } catch (e: Exception) {
                context.makeToast(e.message ?: "导入失败")
                e.printStackTrace()
            }
        }

    fun onRestore() {
        try {
            restoreSAFLauncher.launch("application/json")
        } catch (e: Exception) {
            context.makeToast("导入失败")
            e.printStackTrace()
        }
    }

    val fieldBg = if (ios.isDark) ios.surfaceElevated else ios.surfaceCard
    val fieldShape = RoundedCornerShape(IosRadii.SearchField)
    val sectionTitle = when (type) {
        BlackListType.USER.name -> "用户黑名单"
        BlackListType.TOPIC.name -> "话题黑名单"
        else -> type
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.systemBars
                                .only(WindowInsetsSides.Start + WindowInsetsSides.Top + WindowInsetsSides.End)
                        )
                        .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BackButton { onBackClick() }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 42.dp)
                            .clip(fieldShape)
                            .background(fieldBg, fieldShape)
                            .border(0.5.dp, ios.cardBorder, fieldShape)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = ios.labelSecondary,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            BasicTextField(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequest),
                                singleLine = true,
                                value = textInput,
                                onValueChange = {
                                    when (type) {
                                        BlackListType.USER.name -> {
                                            if (it.text.isDigitsOnly())
                                                textInput = it
                                        }

                                        else -> {
                                            textInput = it
                                        }
                                    }
                                },
                                textStyle = textStyle.copy(
                                    fontSize = 15.sp,
                                    color = ios.labelPrimary,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = when (type) {
                                        BlackListType.USER.name -> KeyboardType.Number
                                        BlackListType.TOPIC.name -> KeyboardType.Text
                                        else -> KeyboardType.Text
                                    },
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (textInput.text.trim().isNotEmpty()) {
                                            viewModel.save(textInput.text.trim())
                                            textInput = TextFieldValue(EMPTY_STRING)
                                        }
                                    },
                                ),
                                decorationBox = { innerTextField ->
                                    if (textInput.text.isEmpty()) {
                                        Text(
                                            text = when (type) {
                                                BlackListType.USER.name -> "输入用户 UID 后按回车添加…"
                                                BlackListType.TOPIC.name -> "输入话题名称后按回车添加…"
                                                else -> EMPTY_STRING
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                            color = ios.labelTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    innerTextField()
                                },
                            )
                        }
                        AnimatedVisibility(
                            visible = textInput.text.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 6.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(ios.surfaceSecondaryFill)
                                    .clickable { textInput = TextFieldValue(EMPTY_STRING) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "清除",
                                    tint = ios.labelSecondary,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = textInput.text.trim().isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        TextButton(
                            onClick = {
                                val trimmed = textInput.text.trim()
                                if (trimmed.isNotEmpty()) {
                                    viewModel.save(trimmed)
                                    textInput = TextFieldValue(EMPTY_STRING)
                                }
                            },
                        ) {
                            Text(
                                text = "添加",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    IconButton(onClick = { onBackup() }) {
                        Icon(
                            imageVector = Icons.Rounded.Upload,
                            contentDescription = "导出",
                            tint = ios.labelPrimary,
                        )
                    }
                    IconButton(onClick = { onRestore() }) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "导入",
                            tint = ios.labelPrimary,
                        )
                    }
                }
                IosHairlineDivider()
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState)
                .padding(
                    top = paddingValues.calculateTopPadding() + 12.dp,
                    start = paddingValues.calculateLeftPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    end = paddingValues.calculateRightPadding(layoutDirection) + IosSpacing.ScreenHorizontal,
                    bottom = paddingValues.calculateBottomPadding() + 20.dp,
                ),
        ) {
            AnimatedVisibility(
                visible = blackList.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column {
                    IosSectionHeader(
                        title = sectionTitle,
                        trailing = {
                            TextButton(
                                onClick = { showClearDialog = true },
                            ) {
                                Text(
                                    text = "清空",
                                    color = ios.accentRed,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                blackList.forEach {
                    SearchHistoryCard(
                        data = it.data,
                        onSearch = {
                            when (type) {
                                BlackListType.USER.name -> onViewUser(it.data)
                                BlackListType.TOPIC.name -> onViewTopic(it.data)
                                else -> {}
                            }
                        },
                        onDelete = { viewModel.delete(it.data) },
                    )
                }
            }
        }

        if (blackList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                LoadingCard(state = LoadingState.Empty)
            }
        }
    }

    when {
        showClearDialog -> {
            AlertDialog(
                shape = RoundedCornerShape(26.dp),
                containerColor = ios.surfaceCard,
                onDismissRequest = { showClearDialog = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showClearDialog = false
                            viewModel.clearAll()
                        },
                    ) {
                        Text(
                            text = "确定",
                            color = ios.accentRed,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showClearDialog = false },
                    ) {
                        Text(
                            text = "取消",
                            color = ios.labelSecondary,
                        )
                    }
                },
                title = {
                    Text(
                        text = "确定清除全部黑名单？",
                        modifier = Modifier.fillMaxWidth(),
                        color = ios.labelPrimary,
                    )
                },
            )
        }
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.reset()
            context.makeToast(it)
        }
    }
}
