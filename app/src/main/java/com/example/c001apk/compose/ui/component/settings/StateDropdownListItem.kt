package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Used for selections
 * If label is null, then value will be displayed on the screen
 */
@Composable
fun <T> StateDropdownListItem(
    isEnable: Boolean = true,
    value: T?,
    leadingImageVector: ImageVector? = null,
    headlineText: String,
    supportingText: String? = null,
    selections: List<SelectionItem<T>>,
    leadingIcon: (@Composable () -> Unit)? = null,
    onValueChanged: (index: Int, value: T) -> Unit,
) {
    val ios = LocalIosColors.current
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val selectedLabel = selections.find { it.value == value }?.label ?: EMPTY_STRING

    StateBasicListItem(
        isEnable = isEnable,
        headlineText = headlineText,
        supportingText = supportingText,
        leadingImageVector = leadingImageVector,
        leadingIcon = leadingIcon,
        onClick = { dropdownMenuExpanded = true },
        trailingContent = {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ios.surfaceElevated)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                        ),
                        color = if (isEnable) ios.labelSecondary else ios.labelTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 140.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Rounded.UnfoldMore,
                        contentDescription = null,
                        tint = ios.labelTertiary,
                        modifier = Modifier.size(15.dp),
                    )
                }

                DropdownMenu(
                    expanded = dropdownMenuExpanded && isEnable,
                    onDismissRequest = { dropdownMenuExpanded = false },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = ios.surfaceCard,
                    border = BorderStroke(0.5.dp, ios.cardBorder),
                ) {
                    selections.forEachIndexed { index, selection ->
                        val isSelected = selection.value == value
                        DropdownMenuItem(
                            modifier = Modifier.background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else Color.Transparent
                            ),
                            text = {
                                Text(
                                    text = selection.label,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else ios.labelPrimary,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            },
                            trailingIcon = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            },
                            onClick = {
                                dropdownMenuExpanded = false
                                onValueChanged(index, selection.value)
                            },
                        )
                    }
                }
            }
        },
    )
}
