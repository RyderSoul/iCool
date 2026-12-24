package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import com.example.c001apk.compose.ui.theme.LocalIosColors

@Composable
fun SwitchListItem(
    value: Boolean,
    leadingImageVector: ImageVector? = null,
    headlineText: String,
    supportingText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    isEnable: Boolean = true,
    onValueChanged: (value: Boolean) -> Unit,
) {
    val ios = LocalIosColors.current
    StateBasicListItem(
        modifier = Modifier.toggleable(
            value = value,
            enabled = isEnable,
            role = Role.Switch,
            onValueChange = onValueChanged,
        ),
        isEnable = isEnable,
        leadingImageVector = leadingImageVector,
        leadingIcon = leadingIcon,
        headlineText = headlineText,
        supportingText = supportingText,
        trailingContent = {
            Switch(
                checked = value,
                enabled = isEnable,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ios.mediaOverlayContent,
                    checkedTrackColor = ios.accentGreen,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = ios.mediaOverlayContent,
                    uncheckedTrackColor = ios.surfaceSecondaryFill,
                    uncheckedBorderColor = Color.Transparent,
                    disabledCheckedThumbColor = ios.mediaOverlayContent.copy(alpha = 0.8f),
                    disabledCheckedTrackColor = ios.accentGreen.copy(alpha = 0.45f),
                    disabledCheckedBorderColor = Color.Transparent,
                    disabledUncheckedThumbColor = ios.mediaOverlayContent.copy(alpha = 0.8f),
                    disabledUncheckedTrackColor = ios.surfaceSecondaryFill.copy(alpha = 0.5f),
                    disabledUncheckedBorderColor = Color.Transparent,
                ),
            )
        },
        onClick = null,
    )
}
