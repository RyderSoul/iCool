package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/7
 */
@Composable
fun IconMiniGridCard(
    modifier: Modifier = Modifier,
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit
) {
    val ios = LocalIosColors.current
    val cardShape = RoundedCornerShape(IosRadii.Card)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(ios.surfaceCard, cardShape)
            .border(0.5.dp, ios.cardBorder, cardShape)
            .padding(IosSpacing.CardPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!data.title.isNullOrEmpty()) {
            TitleCard(
                url = data.url.orEmpty(),
                title = data.title,
                onOpenLink = onOpenLink,
            )
        }

        data.entities?.let { list ->
            val rowCount = (list.size + 1) / 2
            (0 until rowCount).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (0..1).forEach { col ->
                        val entity = list.getOrNull(row * 2 + col)
                        if (entity != null) {
                            IconMiniScrollCardItem(
                                modifier = Modifier.weight(1f),
                                isFeedContent = true,
                                isGridCard = true,
                                logoUrl = entity.logo.orEmpty(),
                                linkUrl = entity.url.orEmpty(),
                                titleText = entity.title.orEmpty(),
                                onOpenLink = onOpenLink
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
