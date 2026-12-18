package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/19
 */
@Composable
fun ChatTimeCard(
    modifier: Modifier = Modifier,
    title: String
) {
    val ios = LocalIosColors.current
    Text(
        text = title,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 16.dp),
        color = ios.labelTertiary,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
    )
}