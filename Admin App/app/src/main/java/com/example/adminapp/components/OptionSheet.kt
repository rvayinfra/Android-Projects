package com.example.adminapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.FieldText
import com.example.adminapp.ui.theme.SectionHeading
import com.example.adminapp.ui.theme.SelectedOptionText
import kotlinx.coroutines.launch

/** Bottom sheet with one choice. Choosing an option, X, Back or tapping outside closes it. */
@Composable
fun OptionSheet(
    title: String,
    options: List<String>,
    selected: String?,
    onSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    optionLabel: (String) -> String = { it }
) {
    BrandSheet(title = title, onDismiss = onDismiss) { close ->
        Column(modifier = Modifier.selectableGroup()) {
            options.forEach { option ->
                val isSelected = option == selected
                OptionRow(
                    label = optionLabel(option),
                    selected = isSelected,
                    modifier = Modifier.selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = {
                            onSelected(option)
                            close()
                        }
                    )
                ) {
                    RadioMark(isSelected)
                }
            }
        }
    }
}

/** Bottom sheet with tick boxes. It stays open while ticking. */
@Composable
fun MultiOptionSheet(
    title: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
    optionLabel: (String) -> String = { it }
) {
    BrandSheet(title = title, onDismiss = onDismiss) {
        options.forEach { option ->
            val isSelected = option in selected
            OptionRow(
                label = optionLabel(option),
                selected = isSelected,
                modifier = Modifier.toggleable(
                    value = isSelected,
                    role = Role.Checkbox,
                    onValueChange = { onToggle(option) }
                )
            ) {
                TickBox(checked = isSelected)
            }
        }
    }
}

/** White sheet with a title and X. The content gets a function that closes it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrandSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.(close: () -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val close: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color.White,
        tonalElevation = 0.dp,
        scrimColor = Color.Black.copy(alpha = 0.5f),
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = 13.dp, bottom = maxOf(61.dp, navBarBottom + 12.dp))
        ) {
            Row(
                modifier = Modifier.padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, style = SectionHeading, modifier = Modifier.weight(1f))
                IconButton(onClick = close, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            content(close)
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    mark: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 20.dp, end = 19.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (selected) SelectedOptionText else FieldText,
            modifier = Modifier.weight(1f)
        )
        mark()
    }
}

/** Empty: 24 black ring. Selected: 26 amber disc with a white 10 centre. */
@Composable
private fun RadioMark(selected: Boolean) {
    Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
        if (selected) {
            Box(Modifier.size(26.dp).background(BrandAmber, CircleShape))
            Box(Modifier.size(10.dp).background(Color.White, CircleShape))
        } else {
            Box(Modifier.size(24.dp).border(1.dp, Color.Black, CircleShape))
        }
    }
}
