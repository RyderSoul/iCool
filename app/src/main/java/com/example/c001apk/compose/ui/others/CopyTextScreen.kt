package com.example.c001apk.compose.ui.others

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.Utils.richToString
import com.example.c001apk.compose.util.decode
import com.example.c001apk.compose.util.getAllLinkAndText

/**
 * Created by bggRGjQaUbCoE on 2024/6/7
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CopyTextScreen(text: String) {
    val ios = LocalIosColors.current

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
                    title = {
                        Text(
                            text = "复制文本",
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
        }
    ) { paddingValues ->
        SelectionContainer {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = IosSpacing.ScreenHorizontal, vertical = 16.dp),
            ) {
                IosGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Text(
                        text = text
                            .decode
                            .getAllLinkAndText
                            .replace("\n", "<br/>")
                            .richToString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            lineHeight = 32.sp,
                        ),
                        color = ios.labelPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 20.dp),
                    )
                }
            }
        }
    }

}