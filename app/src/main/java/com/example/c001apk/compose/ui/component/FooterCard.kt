package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import com.example.c001apk.compose.logic.state.FooterState
import com.example.c001apk.compose.ui.component.cards.LoadingCard

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */
fun LazyListScope.FooterCard(
    modifier: Modifier = Modifier,
    footerState: FooterState,
    loadMore: () -> Unit,
    onVerifyCaptcha: ((String?) -> Unit)? = null,
    onOpenWebFallback: (() -> Unit)? = null,
    isFeed: Boolean = false,
) {
    item(key = "footer", contentType = "footer") {
        LoadingCard(
            modifier = modifier,
            state = footerState,
            onClick = if (footerState is FooterState.Error) loadMore else null,
            onVerifyCaptcha = onVerifyCaptcha,
            onOpenWebFallback = onOpenWebFallback,
            isFeed = isFeed,
        )
    }
}