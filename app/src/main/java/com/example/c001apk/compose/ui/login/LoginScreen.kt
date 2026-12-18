package com.example.c001apk.compose.ui.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.createRandomNumber
import com.example.c001apk.compose.util.makeToast

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onBackClick: () -> Unit,
    onWebLogin: () -> Unit,
) {

    val viewModel = hiltViewModel<LoginViewModel>()

    val ios = LocalIosColors.current
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val prefs = LocalUserPreferences.current
    var account by remember { mutableStateOf(EMPTY_STRING) }
    var password by remember { mutableStateOf(EMPTY_STRING) }
    var captcha by remember { mutableStateOf(EMPTY_STRING) }
    var passwordHidden by remember { mutableStateOf(true) }

    val fieldShape = RoundedCornerShape(IosRadii.SearchField)
    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = ios.surfaceElevated,
        unfocusedContainerColor = ios.surfaceElevated,
        focusedTextColor = ios.labelPrimary,
        unfocusedTextColor = ios.labelPrimary,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = ios.labelSecondary,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        focusedTrailingIconColor = ios.labelSecondary,
        unfocusedTrailingIconColor = ios.labelSecondary,
    )

    fun onLogin() {
        if (viewModel.isSubmitting) return
        if (viewModel.requestHash.isBlank()) {
            context.makeToast("登录参数初始化中，请稍后重试")
            return
        }
        val trimmedAccount = account.trim()
        if (trimmedAccount.isNotEmpty() && password.isNotEmpty()) {
            context.makeToast("正在登录…")
            val snapshot = mapOf(
                "submit" to "1",
                "randomNumber" to createRandomNumber(),
                "requestHash" to viewModel.requestHash,
                "login" to trimmedAccount,
                "password" to password,
                "captcha" to captcha.trim(),
                "code" to EMPTY_STRING,
            )
            viewModel.onLogin(snapshot)
        } else {
            context.makeToast("用户名或密码为空")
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
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                    navigationIcon = {
                        BackButton { onBackClick() }
                    },
                    title = {
                        Text(
                            text = "登录",
                            style = MaterialTheme.typography.titleLarge,
                            color = ios.labelPrimary,
                        )
                    },
                    actions = {
                        TextButton(
                            onClick = onWebLogin,
                            modifier = Modifier.padding(end = 8.dp),
                        ) {
                            Text(
                                text = "网页登录",
                                color = MaterialTheme.colorScheme.primary,
                            )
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
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateLeftPadding(layoutDirection),
                    end = paddingValues.calculateRightPadding(layoutDirection),
                    bottom = paddingValues.calculateBottomPadding(),
                )
                .padding(horizontal = IosSpacing.ScreenHorizontal, vertical = 20.dp),
        ) {
            Text(
                text = "欢迎回到 iCool",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = ios.labelPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "登录酷安账号以发表动态、查看评论并同步收藏",
                style = MaterialTheme.typography.bodySmall,
                color = ios.labelSecondary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(modifier = Modifier.height(18.dp))

            IosGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(IosRadii.Card),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TextField(
                        value = account,
                        onValueChange = { account = it },
                        singleLine = true,
                        label = { Text("账号") },
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                        ),
                        trailingIcon = {
                            AnimatedVisibility(
                                visible = account.isNotEmpty(),
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                IconButton(onClick = { account = EMPTY_STRING }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cancel,
                                        contentDescription = null,
                                    )
                                }
                            }
                        },
                    )
                    TextField(
                        value = password,
                        onValueChange = { password = it },
                        singleLine = true,
                        label = { Text("密码") },
                        shape = fieldShape,
                        colors = fieldColors,
                        visualTransformation =
                        if (passwordHidden) PasswordVisualTransformation() else VisualTransformation.None,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onLogin() }
                        ),
                        trailingIcon = {
                            IconButton(onClick = { passwordHidden = !passwordHidden }) {
                                val visibilityIcon =
                                    if (passwordHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                                Icon(
                                    imageVector = visibilityIcon,
                                    contentDescription = if (passwordHidden) "显示密码" else "隐藏密码",
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AnimatedVisibility(
                        visible = viewModel.captchaImg != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(viewModel.captchaImg)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "验证码",
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(fieldShape)
                                    .clickable { viewModel.onGetCaptcha() },
                            )
                            TextField(
                                value = captcha,
                                onValueChange = { captcha = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                label = { Text("验证码") },
                                shape = fieldShape,
                                colors = fieldColors,
                                trailingIcon = {
                                    AnimatedVisibility(
                                        visible = captcha.isNotEmpty(),
                                        enter = fadeIn(),
                                        exit = fadeOut(),
                                    ) {
                                        IconButton(onClick = { captcha = EMPTY_STRING }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Cancel,
                                                contentDescription = null,
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    }

                    Button(
                        enabled = viewModel.requestHash.isNotEmpty() && !viewModel.isSubmitting,
                        onClick = { onLogin() },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .height(48.dp),
                    ) {
                        Text(
                            text = if (viewModel.isSubmitting) "登录中…" else "登录",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(prefs.isLogin) {
        if (prefs.isLogin) {
            onBackClick()
        }
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            context.makeToast(it)
            viewModel.reset()
        }
    }

}