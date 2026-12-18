package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.openInBrowser

/**
 * Created by bggRGjQaUbCoE on 2024/6/2
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenseScreen(
    onBackClick: () -> Unit
) {
    val ios = LocalIosColors.current
    val layoutDirection = LocalLayoutDirection.current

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
                        BackButton(onBackClick)
                    },
                    title = {
                        Text(
                            text = "开源许可",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateLeftPadding(layoutDirection),
                    end = paddingValues.calculateRightPadding(layoutDirection),
                ),
            contentPadding = PaddingValues(
                start = IosSpacing.ScreenHorizontal,
                end = IosSpacing.ScreenHorizontal,
                top = 16.dp,
                bottom = 16.dp + paddingValues.calculateBottomPadding().coerceAtLeast(0.dp),
            ),
        ) {
            item(key = "license_group") {
                IosGroupedCard(modifier = Modifier.fillMaxWidth()) {
                    licenseList.forEachIndexed { index, item ->
                        LicenseRow(item = item)
                        if (index < licenseList.lastIndex) {
                            IosHairlineDivider(insetStart = 16.dp)
                        }
                    }
                }
            }
        }
    }
}

private val licenseList = listOf(
    LicenseItem(
        "Google",
        "Jetpack Compose",
        "https://github.com/androidx/androidx",
        LicenseType.Apache2
    ),
    LicenseItem(
        "JetBrains",
        "Kotlin",
        "https://github.com/JetBrains/kotlin",
        LicenseType.Apache2
    ),
    LicenseItem(
        "Google",
        "Accompanist",
        "https://github.com/google/accompanist",
        LicenseType.Apache2
    ),
    LicenseItem(
        "Google",
        "Material Design 3",
        "https://m3.material.io/",
        LicenseType.Apache2
    ),
    LicenseItem(
        "Google",
        "Material Icons",
        "https://github.com/google/material-design-icons",
        LicenseType.Apache2
    ),
    LicenseItem(
        "square",
        "okhttp",
        "https://github.com/square/okhttp",
        LicenseType.Apache2
    ),
    LicenseItem(
        "square",
        "retrofit",
        "https://github.com/square/retrofit",
        LicenseType.Apache2
    ),
    LicenseItem(
        "chrisbanes",
        "haze",
        "https://github.com/chrisbanes/haze",
        LicenseType.Apache2
    ),
    LicenseItem(
        "plain-dev",
        "NineGridImageView",
        "https://github.com/plain-dev/NineGridImageView",
        LicenseType.MIT
    ),
    LicenseItem(
        "coil-kt",
        "coil",
        "https://github.com/coil-kt/coil",
        LicenseType.Apache2
    ),
    LicenseItem(
        "wasabeef",
        "transformers",
        "https://github.com/wasabeef/transformers",
        LicenseType.Apache2
    ),
    LicenseItem(
        "jeremyh",
        "jBCrypt",
        "https://github.com/jeremyh/jBCrypt",
        LicenseType.Apache2
    ),
    LicenseItem(
        "jhy",
        "jsoup",
        "https://github.com/jhy/jsoup",
        LicenseType.MIT
    ),
    LicenseItem(
        "zhanghai",
        "AppIconLoader",
        "https://github.com/zhanghai/AppIconLoader",
        LicenseType.MIT
    ),
    LicenseItem(
        "onebone",
        "compose-collapsing-toolbar",
        "https://github.com/onebone/compose-collapsing-toolbar",
        LicenseType.MIT
    ),
    LicenseItem(
        "AlexMofer",
        "SmoothInputLayout",
        "https://github.com/AlexMofer/SmoothInputLayout",
        LicenseType.Apache2
    ),
    LicenseItem(
        "jordond",
        "MaterialKolor",
        "https://github.com/jordond/MaterialKolor",
        LicenseType.MIT
    ),
)

data class LicenseItem(
    val author: String,
    val name: String,
    val url: String,
    val type: LicenseType
)

enum class LicenseType {
    Apache2,
    MIT,
    GPL3
}

private fun getLicense(type: LicenseType): String =
    when (type) {
        LicenseType.Apache2 -> "Apache Software License 2.0"
        LicenseType.MIT -> "MIT License"
        LicenseType.GPL3 -> "GNU general public license Version 3"
    }

@Composable
fun LicenseRow(item: LicenseItem) {
    val context = LocalContext.current
    BasicListItem(
        headlineText = "${item.name} - ${item.author}",
        supportingText = "${item.url}\n${getLicense(item.type)}",
        showChevron = true,
    ) {
        context.openInBrowser(item.url)
    }
}
