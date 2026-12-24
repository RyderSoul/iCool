package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.logic.state.FooterState
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.logic.state.State
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/5
 */
@Composable
fun LoadingCard(
    modifier: Modifier = Modifier,
    state: State,
    onClick: (() -> Unit)? = null,
    onVerifyCaptcha: ((String?) -> Unit)? = null,
    onOpenWebFallback: (() -> Unit)? = null,
    isFeed: Boolean = false
) {
    val ios = LocalIosColors.current
    when (state) {
        FooterState.Success, is LoadingState.Success<*> -> {
            Spacer(modifier = modifier.height(0.dp))
        }

        FooterState.Loading -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = if (isFeed) 20.dp else 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.2.dp,
                        strokeCap = StrokeCap.Round,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "加载中…",
                        style = MaterialTheme.typography.labelMedium,
                        color = ios.labelSecondary,
                    )
                }
            }
        }

        FooterState.End -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "— 已经到底啦 —",
                    style = MaterialTheme.typography.labelMedium,
                    color = ios.labelTertiary,
                    textAlign = TextAlign.Center,
                )
            }
        }

        is FooterState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (state.isCaptcha && onVerifyCaptcha != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PrimaryActionPillButton(
                            label = "完成验证",
                            icon = Icons.Rounded.VerifiedUser,
                            onClick = { onVerifyCaptcha(state.captchaType) },
                        )
                        if (onClick != null) {
                            RetryPillButton(
                                label = "重试",
                                onClick = onClick,
                            )
                        }
                    }
                } else if (onClick != null) {
                    RetryPillButton(
                        label = "加载失败，点此重试",
                        onClick = onClick,
                    )
                } else {
                    Text(
                        text = state.errMsg.ifBlank { "加载失败" },
                        style = MaterialTheme.typography.labelMedium,
                        color = ios.labelSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        LoadingState.Loading -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.4.dp,
                        strokeCap = StrokeCap.Round,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "加载中…",
                        style = MaterialTheme.typography.labelMedium,
                        color = ios.labelSecondary,
                    )
                }
            }
        }

        LoadingState.Empty -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inbox,
                        contentDescription = null,
                        tint = ios.labelTertiary,
                        modifier = Modifier.size(36.dp),
                    )
                    Text(
                        text = "暂无内容",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ios.labelSecondary,
                        textAlign = TextAlign.Center,
                    )
                    if (onClick != null) {
                        RetryPillButton(
                            label = "轻点重试",
                            onClick = onClick,
                        )
                    }
                }
            }
        }

        is LoadingState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (state.isCaptcha) Icons.Rounded.VerifiedUser else Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = if (state.isCaptcha) ios.accentOrange else ios.accentRed.copy(alpha = 0.85f),
                        modifier = Modifier.size(32.dp),
                    )
                    Text(
                        text = state.errMsg.ifBlank { "加载失败" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ios.labelSecondary,
                        textAlign = TextAlign.Center,
                    )
                    if (state.isCaptcha && (onVerifyCaptcha != null || onOpenWebFallback != null)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (onVerifyCaptcha != null) {
                                PrimaryActionPillButton(
                                    label = "完成验证",
                                    icon = Icons.Rounded.VerifiedUser,
                                    onClick = { onVerifyCaptcha(state.captchaType) },
                                )
                            }
                            if (onOpenWebFallback != null) {
                                RetryPillButton(
                                    label = "网页查看",
                                    icon = Icons.Rounded.OpenInBrowser,
                                    onClick = onOpenWebFallback,
                                )
                            }
                        }
                        if (onClick != null) {
                            RetryPillButton(
                                label = "已验证，重试加载",
                                onClick = onClick,
                            )
                        }
                    } else if (onClick != null) {
                        RetryPillButton(
                            label = "轻点重试",
                            onClick = onClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryActionPillButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun RetryPillButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.Refresh,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}