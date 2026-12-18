package com.example.c001apk.compose.ui.appupdate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.app.AppViewModel
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.cards.AppUpdateCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.Utils.getBase64
import com.example.c001apk.compose.util.downloadApk
import com.example.c001apk.compose.util.makeToast
import org.json.JSONObject

/**
 * Created by bggRGjQaUbCoE on 2024/6/12
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdateScreen(
    onBackClick: () -> Unit,
    data: List<UpdateCheckItem>?,
    onViewApp: (String) -> Unit,
) {

    val ios = LocalIosColors.current
    val bottomBarHeight = LocalBottomBarHeight.current
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val viewModel =
        hiltViewModel<AppViewModel, AppViewModel.ViewModelFactory> { factory ->
            factory.create(EMPTY_STRING)
        }
    val count = (viewModel.updateState as? LoadingState.Success)?.response?.size ?: 0

    fun checkUpdate() {
        data?.let { data ->
            val updateCheckJsonObject = JSONObject()
            data.forEach {
                updateCheckJsonObject.put(it.key, it.value)
            }
            viewModel.fetchAppsUpdate(updateCheckJsonObject.toString().getBase64(false))
        }
    }

    LaunchedEffect(Unit) {
        if (viewModel.updateState is LoadingState.Loading) {
            checkUpdate()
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
                    navigationIcon = {
                        BackButton { onBackClick() }
                    },
                    title = {
                        Text(
                            text = "应用更新${if (count == 0) EMPTY_STRING else " ($count)"}",
                            style = MaterialTheme.typography.titleLarge,
                            color = ios.labelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
                IosHairlineDivider()
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateLeftPadding(layoutDirection),
                ),
            contentPadding = PaddingValues(
                start = IosSpacing.ScreenHorizontal,
                end = IosSpacing.ScreenHorizontal,
                top = 12.dp,
                bottom = 12.dp + paddingValues.calculateBottomPadding() + bottomBarHeight,
            ),
            verticalArrangement = Arrangement.spacedBy(IosSpacing.CardGap),
        ) {

            when (viewModel.updateState) {
                LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                    item(key = "updateState") {
                        Box(modifier = Modifier.fillParentMaxSize()) {
                            LoadingCard(
                                modifier = Modifier
                                    .align(Alignment.Center),
                                state = viewModel.updateState,
                                onClick = if (viewModel.updateState is LoadingState.Loading) null
                                else ::checkUpdate
                            )
                        }
                    }
                }

                is LoadingState.Success -> {
                    (viewModel.updateState as? LoadingState.Success)?.response?.let {
                        itemsIndexed(it,
                            key = { _, item -> item.packageName + item.id }) { _, item ->
                            AppUpdateCard(
                                data = item,
                                onViewApp = onViewApp,
                                onDownloadApk = { packageName, id, title, versionName, versionCode ->
                                    viewModel.packageName = packageName
                                    viewModel.id = id
                                    viewModel.title = title
                                    viewModel.versionName = versionName
                                    viewModel.versionCode = versionCode
                                    viewModel.onGetDownloadLink()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(viewModel.downloadApk) {
        if (viewModel.downloadApk) {
            val url = viewModel.downloadUrl
            val fileName = "${viewModel.title}-${viewModel.versionName}-${viewModel.versionCode}.apk"
            viewModel.reset()
            context.downloadApk(url, fileName)
        }
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }

}