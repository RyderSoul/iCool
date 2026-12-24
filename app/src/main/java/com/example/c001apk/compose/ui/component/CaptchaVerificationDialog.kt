package com.example.c001apk.compose.ui.component

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.LocalIosColors

@Composable
fun CaptchaVerificationDialog(
    captchaBitmap: Bitmap?,
    captchaType: String?,
    isLoadingImage: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    isLoggedIn: Boolean,
    onRefreshImage: () -> Unit,
    onSubmitCode: (String) -> Unit,
    onOpenWebFallback: (() -> Unit)? = null,
    onLoginClick: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val ios = LocalIosColors.current
    var code by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val isV2Challenge = captchaType.equals("err_request_captcha_v2", ignoreCase = true)

    LaunchedEffect(captchaBitmap) {
        if (captchaBitmap != null) {
            code = ""
            runCatching { focusRequester.requestFocus() }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!isSubmitting) onDismiss()
        },
        shape = RoundedCornerShape(26.dp),
        containerColor = ios.surfaceCard,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "完成酷安人机验证",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = ios.labelPrimary,
                    )
                    if (isV2Challenge) {
                        IosTagPill(
                            text = "V2",
                            containerColor = ios.accentOrange.copy(alpha = if (ios.isDark) 0.22f else 0.14f),
                            contentColor = ios.accentOrange,
                        )
                    }
                }
                Text(
                    text = if (isV2Challenge) {
                        "酷安官方对当前会话触发了验证。输入下方图形码提交，或通过官方网页完成验证后返回重试。"
                    } else {
                        "请输入酷安官方图形验证码，通过后自动重新加载评论。"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelSecondary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .clip(RoundedCornerShape(IosRadii.SearchField))
                        .background(ios.surfaceElevated)
                        .border(0.5.dp, ios.cardBorder, RoundedCornerShape(IosRadii.SearchField))
                        .clickable(enabled = !isLoadingImage && !isSubmitting, onClick = onRefreshImage),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        isLoadingImage -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.4.dp,
                                strokeCap = StrokeCap.Round,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        captchaBitmap != null -> {
                            Image(
                                bitmap = captchaBitmap.asImageBitmap(),
                                contentDescription = "酷安图形验证码（点击刷新）",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(76.dp)
                                    .padding(horizontal = 8.dp),
                            )
                        }

                        else -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = ios.labelSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "点击加载官方验证码",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ios.labelSecondary,
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    singleLine = true,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = {
                        Text(text = "输入上方验证码字符（点击图片可刷新）", color = ios.labelTertiary)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ios.surfaceElevated,
                        unfocusedContainerColor = ios.surfaceElevated,
                        unfocusedBorderColor = ios.cardBorder,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (code.isNotBlank() && !isSubmitting) {
                                onSubmitCode(code.trim())
                            }
                        }
                    ),
                )

                if (!errorMessage.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ios.accentRed.copy(alpha = if (ios.isDark) 0.16f else 0.10f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                            ),
                            color = ios.accentRed,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!isLoggedIn && onLoginClick != null) {
                        TextButton(
                            onClick = {
                                onDismiss()
                                onLoginClick()
                            }
                        ) {
                            Text(
                                text = "去登录账号",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else if (onOpenWebFallback != null) {
                        TextButton(
                            onClick = {
                                onDismiss()
                                onOpenWebFallback()
                            }
                        ) {
                            Text(
                                text = "打开酷安官方网页",
                                style = MaterialTheme.typography.labelMedium,
                                color = ios.accentBlue,
                            )
                        }
                    } else {
                        Box(modifier = Modifier.size(1.dp))
                    }

                    TextButton(
                        enabled = !isLoadingImage && !isSubmitting,
                        onClick = onRefreshImage,
                    ) {
                        Text(
                            text = "换一张",
                            style = MaterialTheme.typography.labelMedium,
                            color = ios.labelSecondary,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = code.isNotBlank() && !isSubmitting,
                onClick = { onSubmitCode(code.trim()) },
            ) {
                Text(
                    text = if (isSubmitting) "验证中…" else "提交验证",
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = onDismiss,
            ) {
                Text(text = "取消", color = ios.labelSecondary)
            }
        },
    )
}
