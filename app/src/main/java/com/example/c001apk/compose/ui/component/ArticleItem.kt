package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.FeedArticleContentBean
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.cards.FeedArticleCard
import com.example.c001apk.compose.ui.component.cards.FeedBottomInfo
import com.example.c001apk.compose.ui.component.cards.FeedHeader
import com.example.c001apk.compose.ui.component.cards.FeedRows
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/17
 */
fun LazyListScope.ArticleItem(
    response: HomeFeedResponse.Data,
    articleList: List<FeedArticleContentBean>,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onLike: () -> Unit,
    onViewUser: (String) -> Unit,
) {
    val horizontal = IosSpacing.ScreenHorizontal
    val feedKeyPrefix = response.id.orEmpty()

    item(key = "header", contentType = "article_header") {
        val ios = LocalIosColors.current
        FeedHeader(
            modifier = Modifier
                .fillMaxWidth()
                .background(ios.surfaceCard)
                .padding(horizontal = horizontal, vertical = 12.dp),
            data = response,
            onViewUser = onViewUser,
            isFeedContent = true,
            isFeedTop = false,
        )
    }

    if (!response.title.isNullOrEmpty()) {
        item(key = "title", contentType = "article_title") {
            val ios = LocalIosColors.current
            Text(
                text = response.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.surfaceCard)
                    .padding(horizontal = horizontal)
                    .padding(top = 4.dp, bottom = 2.dp),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 27.sp,
                ),
                color = ios.labelPrimary,
            )
        }
    }

    if (!response.messageCover.isNullOrEmpty()) {
        item(key = "cover", contentType = "article_cover") {
            val ios = LocalIosColors.current
            val coverShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.surfaceCard)
                    .padding(horizontal = horizontal)
                    .padding(top = 12.dp)
            ) {
                NineImageView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(coverShape)
                        .border(0.5.dp, ios.artworkBorder, coverShape),
                    pic = null,
                    picArr = listOf(response.messageCover),
                    feedType = null,
                    isSingle = true
                )
            }
        }
    }

    itemsIndexed(
        items = articleList,
        key = { index, item ->
            "article_${feedKeyPrefix}_${item.type.orEmpty()}_$index"
        },
        contentType = { _, item ->
            "article_${item.type.orEmpty()}"
        },
    ) { _, item ->
        FeedArticleCard(
            item = item,
            onOpenLink = onOpenLink,
            onCopyText = onCopyText,
        )
    }

    item(key = "bottom", contentType = "article_bottom") {
        val ios = LocalIosColors.current
        FeedBottomInfo(
            modifier = Modifier
                .fillMaxWidth()
                .background(ios.surfaceCard)
                .padding(horizontal = horizontal)
                .padding(
                    bottom = if (response.targetRow == null && response.relationRows.isNullOrEmpty()) 14.dp else 0.dp
                ),
            isFeedContent = true,
            ip = response.ipLocation.orEmpty(),
            dateline = response.dateline ?: 0,
            replyNum = response.replynum.orEmpty(),
            likeNum = response.likenum.orEmpty(),
            onViewFeed = {},
            onLike = onLike,
            like = response.userAction?.like,
        )
    }

    if (response.targetRow != null || !response.relationRows.isNullOrEmpty()) {
        item(key = "rows", contentType = "article_rows") {
            val ios = LocalIosColors.current
            FeedRows(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.surfaceCard)
                    .padding(bottom = 14.dp),
                isFeedContent = true,
                relationRows = response.relationRows,
                targetRow = response.targetRow,
                onOpenLink = onOpenLink
            )
        }
    }
}
