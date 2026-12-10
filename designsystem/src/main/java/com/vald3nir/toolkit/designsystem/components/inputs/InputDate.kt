package com.vald3nir.toolkit.designsystem.components.inputs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.vald3nir.toolkit.designsystem.annotations.ThemePreviews
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.dialogs.toolkitDatePickerDialog
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

@Composable
fun ToolkitInputDate(
    modifier: Modifier = Modifier,
    inputValue: String = "",
    errorValue: String? = null,
    placeholder: String = "",
    label: String = "",
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    onValueChange: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val datePickerDialog = toolkitDatePickerDialog(context = context, onSelect = onValueChange)
    OutlinedTextField(
        value = inputValue,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        readOnly = true,
        trailingIcon = {
            ToolkitIcon(
                imageVector = ToolkitIconCatalog.Calendar,
                tint = iconTint,
                onClick = { datePickerDialog.show() }
            )
        },
        supportingText = {
            errorValue?.let {
                ToolkitText(text = it, style = ToolkitTextStyle.LabelLarge, textColor = Color.Red)
            }
        }
    )
}

@ThemePreviews
@Composable
private fun Preview() {
    ToolkitPreviewContainer(modifier = Modifier.size(300.dp, 150.dp)) {
        var value by remember { mutableStateOf("20/03/1991") }
        ToolkitInputDate(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ToolkitSpacingMd),
            inputValue = value,
            label = "Selecione uma data",
            placeholder = "dia/mês/ano",
            onValueChange = { value = it }
        )
    }
}