package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.util.composeClick

/**
 * Created by bggRGjQaUbCoE on 2024/6/2
 */
@Composable
fun BackButton(
    onBackClick: () -> Unit
) {
    IconButton(onClick = composeClick {
        onBackClick()
    }) {
        Icon(
            imageVector = Icons.Rounded.ArrowBackIosNew,
            contentDescription = "返回",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
    }
}