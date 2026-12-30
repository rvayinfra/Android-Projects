package com.example.adminapp.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.FieldErrorText
import com.example.adminapp.ui.theme.FieldLabel
import com.example.adminapp.ui.theme.FieldText
import com.example.adminapp.ui.theme.HelpText
import com.example.adminapp.ui.theme.PlaceholderGrey

private val FieldShape = RoundedCornerShape(28.dp)

/** Label, outlined pill and an optional short error below it. */
@Composable
fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    showLabel: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    FormField(label = label.takeIf { showLabel }, error = error, modifier = modifier) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = FieldText,
            cursorBrush = SolidColor(Color.Black),
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .border(1.dp, Color.Black, FieldShape)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) Hint(placeholder)
                    innerTextField()
                }
            }
        )
    }
}

/** Address box of up to 4 visible lines. The pin opens the map. */
@Composable
fun FormLocationField(
    value: String,
    onValueChange: (String) -> Unit,
    onOpenMap: () -> Unit,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    FormField(label = "Location", error = null) {
        BasicTextField(
            value = value,
            onValueChange = { onValueChange(it.replace('\n', ' ')) },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 4,
            textStyle = FieldText,
            cursorBrush = SolidColor(Color.Black),
            keyboardOptions = keyboardOptions,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .border(1.dp, Color.Black, FieldShape),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.Top)
                            .padding(start = 24.dp, top = 12.dp, bottom = 12.dp)
                    ) {
                        if (value.isEmpty()) Hint("Enter the address or pin it on the map")
                        innerTextField()
                    }
                    IconButton(
                        onClick = onOpenMap,
                        modifier = Modifier
                            .padding(end = 7.dp)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Place,
                            contentDescription = "Pin your location on the map",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        )
        Text(
            text = "Pin your location on the map.",
            style = HelpText,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/** Looks like [FormTextField], but opens a list of [options]. */
@Composable
fun FormDropdownField(
    label: String,
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    placeholder: String
) {
    var expanded by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    FormField(label = label, error = null) {
        BoxWithConstraints {
            val fieldWidth = maxWidth
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(FieldShape)
                    .border(1.dp, Color.Black, FieldShape)
                    .clickable(role = Role.DropdownList) {
                        focusManager.clearFocus()
                        expanded = true
                    }
                    .padding(start = 24.dp, end = 19.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Hint(placeholder)
                    } else {
                        Text(
                            text = value,
                            style = FieldText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .width(fieldWidth)
                    .heightIn(max = 320.dp)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(text = option, style = FieldText) },
                        onClick = {
                            expanded = false
                            onSelected(option)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FormField(
    label: String?,
    error: String?,
    modifier: Modifier = Modifier,
    field: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            Text(text = label, style = FieldLabel)
            Spacer(Modifier.height(4.dp))
        }
        field()
        if (error != null) {
            Text(
                text = error,
                style = FieldErrorText,
                modifier = Modifier.padding(start = 24.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text = text,
        style = FieldText,
        color = PlaceholderGrey,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/** Shows a mobile number as "90000 00000". Landlines starting with 0 are left as typed. */
object PhoneNumberTransformation : VisualTransformation {
    private const val GROUP = 5

    override fun filter(text: AnnotatedString): TransformedText {
        if (text.length <= GROUP || text.startsWith("0")) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val spaced = AnnotatedString(text.text.substring(0, GROUP) + " " + text.text.substring(GROUP))
        return TransformedText(
            spaced,
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int) =
                    if (offset <= GROUP) offset else offset + 1

                override fun transformedToOriginal(offset: Int) =
                    if (offset <= GROUP) offset else offset - 1
            }
        )
    }
}

/** Text box of 2 or more lines. */
@Composable
fun FormTextArea(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    FormField(label = label, error = null) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 4,
            textStyle = FieldText,
            cursorBrush = SolidColor(Color.Black),
            keyboardOptions = keyboardOptions,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 84.dp)
                        .border(1.dp, Color.Black, FieldShape)
                        .padding(horizontal = 24.dp, vertical = 15.dp)
                ) {
                    if (value.isEmpty()) Hint(placeholder)
                    innerTextField()
                }
            }
        )
    }
}

/** Looks like [FormDropdownField]; [onClick] opens the choices. */
@Composable
fun FormPickerField(label: String, value: String, onClick: () -> Unit) {
    FormField(label = label, error = null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(FieldShape)
                .border(1.dp, Color.Black, FieldShape)
                .clickable(role = Role.DropdownList, onClick = onClick)
                .padding(start = 24.dp, end = 19.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                style = FieldText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/** Shows "180" as "₹180". */
object RupeeTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (text.isEmpty()) return TransformedText(text, OffsetMapping.Identity)
        return TransformedText(
            AnnotatedString("₹") + text,
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int) = offset + 1
                override fun transformedToOriginal(offset: Int) = (offset - 1).coerceAtLeast(0)
            }
        )
    }
}
