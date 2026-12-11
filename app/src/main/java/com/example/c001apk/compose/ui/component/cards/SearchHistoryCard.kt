package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/16
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchHistoryCard(
    modifier: Modifier = Modifier,
    data: String,
    onSearch: () -> Unit,
    onDelete: () -> Unit,
) {
    val ios = LocalIosColors.current
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(ios.surfaceCard, CircleShape)
            .border(0.5.dp, ios.cardBorder, CircleShape)
            .combinedClickable(
                onClick = onSearch,
                onLongClick = onDelete,
            )
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = ios.labelTertiary,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = data,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
            color = ios.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
