package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/15
 */
@Composable
fun TextCard(
    modifier: Modifier = Modifier,
    text: String
) {
    val ios = LocalIosColors.current
    val shape = RoundedCornerShape(IosRadii.Card)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ios.surfaceCard, shape)
            .border(0.5.dp, ios.cardBorder, shape)
            .padding(horizontal = 16.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = ios.labelSecondary,
        )
    }
}
