package id.jamalarjuna.pengeluaranku.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

enum class InputFieldState {
    Default,
    Focused,
    Uncertain,
    Error,
    Disabled,
}

@Composable
fun AppInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    helperText: String? = null,
    state: InputFieldState = InputFieldState.Default,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    var isFocused by remember { mutableStateOf(false) }

    val effectiveState = when {
        state == InputFieldState.Disabled -> InputFieldState.Disabled
        state == InputFieldState.Error -> InputFieldState.Error
        state == InputFieldState.Uncertain -> InputFieldState.Uncertain
        state == InputFieldState.Focused || isFocused -> InputFieldState.Focused
        else -> InputFieldState.Default
    }

    val enabled = effectiveState != InputFieldState.Disabled

    val labelColor = when (effectiveState) {
        InputFieldState.Default -> colors.textSecondary
        InputFieldState.Focused -> colors.brandForest
        InputFieldState.Uncertain -> colors.stateWarningDark
        InputFieldState.Error -> colors.stateExpense
        InputFieldState.Disabled -> colors.textDisabled
    }

    val containerColor = when (effectiveState) {
        InputFieldState.Default, InputFieldState.Focused -> colors.bgSurface
        InputFieldState.Uncertain -> colors.stateWarningTint
        InputFieldState.Error -> colors.stateExpenseTint
        InputFieldState.Disabled -> colors.bgSubtle
    }

    val borderColor = when (effectiveState) {
        InputFieldState.Default -> colors.borderSubtle
        InputFieldState.Focused -> colors.brandForest
        InputFieldState.Uncertain -> colors.stateWarning
        InputFieldState.Error -> colors.stateExpense
        InputFieldState.Disabled -> null
    }

    val borderWidth = if (effectiveState == InputFieldState.Default) 1.dp else 1.5.dp

    val valueColor = if (enabled) colors.textPrimary else colors.textDisabled
    val placeholderColor = if (enabled) colors.textSecondary else colors.textDisabled
    val helperColor = when (effectiveState) {
        InputFieldState.Default, InputFieldState.Focused -> colors.textSecondary
        InputFieldState.Uncertain -> colors.stateWarningDark
        InputFieldState.Error -> colors.stateExpense
        InputFieldState.Disabled -> colors.textDisabled
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.space8),
    ) {
        Text(
            text = label,
            style = AppTheme.type.label,
            color = labelColor,
        )

        val boxModifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Spacing.space48)
            .clip(AppShapes.radius16)
            .background(containerColor)
            .let { base ->
                if (borderColor != null) {
                    base.border(borderWidth, borderColor, AppShapes.radius16)
                } else {
                    base
                }
            }
            .padding(horizontal = Spacing.space16, vertical = Spacing.space12)

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            textStyle = AppTheme.type.bodyLarge.copy(color = valueColor),
            cursorBrush = SolidColor(colors.brandForest),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { innerTextField ->
                Row(
                    modifier = boxModifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                ) {
                    if (leadingContent != null) leadingContent()
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                style = AppTheme.type.bodyLarge,
                                color = placeholderColor,
                            )
                        }
                        innerTextField()
                    }
                    if (trailingContent != null) trailingContent()
                }
            },
        )

        if (!helperText.isNullOrBlank()) {
            Text(
                text = helperText,
                style = AppTheme.type.label,
                color = helperColor,
            )
        }
    }
}

private data class InputPreviewSample(
    val merchant: String,
    val amount: String,
    val categoryGuess: String,
    val sourceText: String,
)

private class InputPreviewProvider : PreviewParameterProvider<InputPreviewSample> {
    override val values = sequenceOf(
        InputPreviewSample(
            merchant = "Indomaret Kemang",
            amount = "Rp 68.500",
            categoryGuess = "Belanja (dugaan OCR)",
            sourceText = "Otomatis dari Notifikasi",
        ),
    )
}

@Preview(name = "InputField Light", showBackground = true, widthDp = 360)
@Preview(name = "InputField Dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "InputField 1.3x", showBackground = true, widthDp = 360, fontScale = 1.3f)
@Composable
private fun AppInputFieldPreview(
    @PreviewParameter(InputPreviewProvider::class) sample: InputPreviewSample,
) {
    AppTheme {
        Column(
            modifier = Modifier
                .background(AppTheme.colors.bgBase)
                .padding(Spacing.space16),
            verticalArrangement = Arrangement.spacedBy(Spacing.space16),
        ) {
            AppInputField(
                label = "Merchant / Toko",
                value = sample.merchant,
                onValueChange = {},
                helperText = "Terisi otomatis dari struk",
                state = InputFieldState.Default,
            )
            AppInputField(
                label = "Nominal (Rp)",
                value = sample.amount,
                onValueChange = {},
                helperText = "Tanpa desimal, rupiah utuh",
                state = InputFieldState.Focused,
            )
            AppInputField(
                label = "Kategori · Perlu dicek",
                value = sample.categoryGuess,
                onValueChange = {},
                helperText = "OCR kurang yakin, pastikan kategori sudah tepat",
                state = InputFieldState.Uncertain,
            )
            AppInputField(
                label = "Nominal (Rp)",
                value = "",
                placeholder = "Isi nominal transaksi",
                onValueChange = {},
                helperText = "Total tidak terbaca dari struk, isi nominal di sini",
                state = InputFieldState.Error,
            )
            AppInputField(
                label = "Sumber pencatatan",
                value = sample.sourceText,
                onValueChange = {},
                helperText = "Tidak dapat diubah",
                state = InputFieldState.Disabled,
            )
        }
    }
}
