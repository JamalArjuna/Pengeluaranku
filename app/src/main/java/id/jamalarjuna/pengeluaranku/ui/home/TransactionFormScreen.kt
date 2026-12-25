package id.jamalarjuna.pengeluaranku.ui.home

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.domain.model.TransactionCategories
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.components.AppButton
import id.jamalarjuna.pengeluaranku.ui.components.AppButtonVariant
import id.jamalarjuna.pengeluaranku.ui.components.AppChip
import id.jamalarjuna.pengeluaranku.ui.components.AppInputField
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarEffect
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarStyle
import id.jamalarjuna.pengeluaranku.ui.components.InputFieldState
import id.jamalarjuna.pengeluaranku.ui.components.SubScreenNavigationIcon
import id.jamalarjuna.pengeluaranku.ui.components.SubScreenTopBar
import id.jamalarjuna.pengeluaranku.ui.components.formatDisplayRupiah
import id.jamalarjuna.pengeluaranku.ui.format.parsePositiveRupiahInput
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun TransactionFormRoute(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val form = uiState.form ?: return
    TransactionFormScreen(
        form = form,
        onAmountChanged = viewModel::onAmountInputChanged,
        onTypeSelected = viewModel::onTypeSelected,
        onCategorySelected = viewModel::onCategorySelected,
        onMerchantChanged = viewModel::onMerchantChanged,
        onDateSelected = viewModel::onDateSelected,
        onSaveClick = viewModel::saveTransaction,
        onDeleteClick = viewModel::requestDeleteConfirmation,
        onConfirmDelete = viewModel::confirmDeleteTransaction,
        onDismissDelete = viewModel::dismissDeleteConfirmation,
        onDismiss = viewModel::dismissForm,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormScreen(
    form: TransactionFormState,
    onAmountChanged: (String) -> Unit,
    onTypeSelected: (TransactionType) -> Unit,
    onCategorySelected: (String) -> Unit,
    onMerchantChanged: (String) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    val focusManager = LocalFocusManager.current
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    AppStatusBarEffect(
        style = if (isSystemInDarkTheme()) AppStatusBarStyle.Dark else AppStatusBarStyle.Light,
    )

    BackHandler(enabled = !form.isSaving, onBack = onDismiss)

    val isOcrConfirmation = !form.isEditMode && form.source == TransactionSource.OCR

    val topBarTitle = when {
        form.isEditMode -> stringResource(R.string.form_title_edit)
        form.source == TransactionSource.OCR -> stringResource(R.string.form_title_ocr)
        else -> stringResource(R.string.form_title_add)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bgBase,
        contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            SubScreenTopBar(
                title = topBarTitle,
                navigationIcon = SubScreenNavigationIcon.Close,
                onNavigationClick = onDismiss,
                navigationEnabled = !form.isSaving,
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .imePadding(),
            ) {
                val contentSpacing = if (isOcrConfirmation) Spacing.space12 else Spacing.space16
                val contentTopPadding = if (isOcrConfirmation && form.infoNotice == null) {
                    Spacing.space12
                } else {
                    Spacing.space16
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(
                            start = Spacing.space20,
                            end = Spacing.space20,
                            top = contentTopPadding,
                            bottom = Spacing.space24,
                        ),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    val parsedPreview = parsePositiveRupiahInput(form.amountInput)
                    val isOcrNominalMissing = isOcrConfirmation && parsedPreview == null

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(contentSpacing),
                    ) {
                        if (isOcrConfirmation) {
                            val bannerTitle = form.infoNotice
                                ?: stringResource(R.string.ocr_banner_auto_title)
                            val bannerSubtitle = if (form.infoNotice != null) {
                                stringResource(R.string.ocr_banner_missing_amount_subtitle)
                            } else {
                                stringResource(R.string.ocr_banner_auto_subtitle)
                            }
                            OcrNoticeBanner(
                                title = bannerTitle,
                                subtitle = bannerSubtitle,
                                isLargeFont = isLargeFont,
                            )
                        } else if (form.infoNotice != null) {
                            Text(
                                text = form.infoNotice,
                                style = type.bodySmall,
                                color = colors.stateWarningDark,
                            )
                        }

                        val amountState = when {
                            form.isSaving -> InputFieldState.Disabled
                            form.amountError != null || isOcrNominalMissing -> InputFieldState.Error
                            else -> InputFieldState.Default
                        }
                        val amountPlaceholder = if (isOcrNominalMissing) {
                            stringResource(R.string.ocr_amount_placeholder)
                        } else {
                            stringResource(R.string.form_amount_placeholder)
                        }
                        val amountHelper = when {
                            form.amountError != null -> form.amountError
                            isOcrNominalMissing -> stringResource(R.string.ocr_amount_missing_helper)
                            parsedPreview != null && isOcrConfirmation && form.infoNotice == null ->
                                stringResource(
                                    R.string.ocr_amount_helper_formatted,
                                    formatDisplayRupiah(parsedPreview),
                                )
                            parsedPreview != null -> stringResource(
                                R.string.form_amount_helper_formatted,
                                formatDisplayRupiah(parsedPreview),
                            )
                            else -> stringResource(R.string.form_amount_helper_empty)
                        }
                        AppInputField(
                            label = stringResource(R.string.form_amount_label),
                            value = form.amountInput,
                            onValueChange = onAmountChanged,
                            placeholder = amountPlaceholder,
                            helperText = amountHelper,
                            state = amountState,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            ),
                            leadingContent = {
                                Text(
                                    text = stringResource(R.string.form_currency_prefix),
                                    style = type.bodyLarge,
                                    color = when {
                                        form.isSaving -> colors.textDisabled
                                        isOcrNominalMissing -> colors.textSecondary
                                        else -> colors.textPrimary
                                    },
                                )
                            },
                        )

                        if (!isOcrConfirmation) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                            ) {
                                Text(
                                    text = stringResource(R.string.form_type_label),
                                    style = type.label,
                                    color = if (form.isSaving) colors.textDisabled else colors.textSecondary,
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                                    verticalArrangement = Arrangement.spacedBy(0.dp),
                                ) {
                                    TransactionType.entries.forEach { txType ->
                                        AppChip(
                                            label = stringResource(transactionTypeLabelRes(txType)),
                                            selected = form.type == txType,
                                            enabled = !form.isSaving,
                                            onClick = { onTypeSelected(txType) },
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                        ) {
                            Text(
                                text = stringResource(
                                    if (isOcrConfirmation) {
                                        R.string.ocr_category_label
                                    } else {
                                        R.string.form_category_label
                                    },
                                ),
                                style = type.label,
                                color = when {
                                    form.isSaving -> colors.textDisabled
                                    isOcrConfirmation -> colors.stateWarningDark
                                    else -> colors.textSecondary
                                },
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                                verticalArrangement = Arrangement.spacedBy(0.dp),
                            ) {
                                TransactionCategories.ALL.forEach { category ->
                                    AppChip(
                                        label = category,
                                        selected = form.category == category,
                                        enabled = !form.isSaving,
                                        onClick = { onCategorySelected(category) },
                                    )
                                }
                            }
                        }

                        val merchantHelper = when {
                            isOcrConfirmation && form.infoNotice == null && form.merchant.isNotBlank() ->
                                stringResource(R.string.ocr_merchant_helper_auto)
                            isOcrConfirmation ->
                                stringResource(R.string.ocr_merchant_helper_optional)
                            else -> stringResource(R.string.form_merchant_helper)
                        }
                        AppInputField(
                            label = stringResource(R.string.form_merchant_label),
                            value = form.merchant,
                            onValueChange = onMerchantChanged,
                            placeholder = stringResource(R.string.form_merchant_placeholder),
                            helperText = merchantHelper,
                            state = if (form.isSaving) InputFieldState.Disabled else InputFieldState.Default,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() },
                            ),
                        )

                        val dateLabel = if (isOcrConfirmation && form.infoNotice != null && form.date != null) {
                            stringResource(R.string.ocr_date_label_detected)
                        } else {
                            stringResource(R.string.form_date_label)
                        }
                        FormDateField(
                            label = dateLabel,
                            date = form.date,
                            dateError = form.dateError,
                            enabled = !form.isSaving,
                            isLargeFont = isLargeFont,
                            onClick = { showDatePicker = true },
                        )

                        if (form.submitError != null) {
                            FormSubmitErrorBanner(message = form.submitError)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Spacing.space24),
                        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
                    ) {
                        val saveLabel = when {
                            form.isSaving -> stringResource(R.string.form_action_saving)
                            form.isEditMode -> stringResource(R.string.form_action_save_edit)
                            else -> stringResource(R.string.form_action_save)
                        }
                        val saveEnabled = !form.isSaving && !isOcrNominalMissing
                        AppButton(
                            text = saveLabel,
                            onClick = onSaveClick,
                            variant = AppButtonVariant.Primary,
                            enabled = saveEnabled,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (form.isEditMode) {
                            AppButton(
                                text = stringResource(R.string.form_action_delete),
                                onClick = onDeleteClick,
                                variant = AppButtonVariant.Destructive,
                                enabled = !form.isSaving,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = (form.date ?: LocalDate.now())
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = AppShapes.radius24,
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onDateSelected(picked)
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.heightIn(min = Spacing.space48),
                ) {
                    Text(stringResource(R.string.action_pick))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.heightIn(min = Spacing.space48),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                DatePicker(state = pickerState)
            }
        }
    }

    if (form.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            shape = AppShapes.radius24,
            containerColor = colors.bgSurface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = {
                Text(
                    text = stringResource(R.string.form_delete_dialog_title),
                    style = type.titleMedium,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.form_delete_dialog_message),
                    style = type.bodySmall,
                )
            },
            confirmButton = {
                AppButton(
                    text = stringResource(R.string.action_delete),
                    onClick = onConfirmDelete,
                    variant = AppButtonVariant.Destructive,
                )
            },
            dismissButton = {
                AppButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismissDelete,
                    variant = AppButtonVariant.Ghost,
                )
            },
        )
    }
}

@Composable
private fun FormDateField(
    label: String,
    date: LocalDate?,
    dateError: String?,
    enabled: Boolean,
    isLargeFont: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    val formattedDate = date?.let(::formatFullLocalDate)
    val hasError = dateError != null

    val labelColor = when {
        !enabled -> colors.textDisabled
        hasError -> colors.stateExpense
        else -> colors.textSecondary
    }
    val containerColor = when {
        !enabled -> colors.bgSubtle
        hasError -> colors.stateExpenseTint
        else -> colors.bgSurface
    }
    val borderColor = when {
        !enabled -> null
        hasError -> colors.stateExpense
        else -> colors.borderSubtle
    }
    val borderWidth = if (hasError) 1.5.dp else 1.dp

    val dateDescription = if (formattedDate != null) {
        stringResource(R.string.cd_form_date_selected, formattedDate)
    } else {
        stringResource(R.string.cd_form_date_unset)
    }
    val primaryText = formattedDate ?: stringResource(R.string.form_date_unset)
    val primaryColor = when {
        !enabled -> colors.textDisabled
        formattedDate != null -> colors.textPrimary
        else -> colors.textSecondary
    }
    val actionColor = if (enabled) colors.brandForest else colors.textDisabled

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.space8),
    ) {
        Text(
            text = label,
            style = type.label,
            color = labelColor,
        )

        Box(
            modifier = Modifier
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
                .semantics { contentDescription = dateDescription }
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = Spacing.space16, vertical = Spacing.space12),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (isLargeFont) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                ) {
                    Text(
                        text = primaryText,
                        style = type.bodyLarge,
                        color = primaryColor,
                    )
                    Text(
                        text = stringResource(
                            if (formattedDate != null) {
                                R.string.form_date_action_change_large
                            } else {
                                R.string.form_date_action_pick_large
                            },
                        ),
                        style = type.label,
                        color = actionColor,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = primaryText,
                        style = type.bodyLarge,
                        color = primaryColor,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(Spacing.space12))
                    Text(
                        text = stringResource(
                            if (formattedDate != null) {
                                R.string.form_date_action_change
                            } else {
                                R.string.form_date_action_pick
                            },
                        ),
                        style = type.bodySmall,
                        color = actionColor,
                    )
                }
            }
        }

        if (dateError != null) {
            Text(
                text = dateError,
                style = type.label,
                color = colors.stateExpense,
            )
        }
    }
}

@Composable
private fun OcrNoticeBanner(
    title: String,
    subtitle: String,
    isLargeFont: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.radius16)
            .background(colors.stateWarningTint)
            .border(1.dp, colors.stateWarningBorder, AppShapes.radius16)
            .padding(horizontal = Spacing.space16, vertical = Spacing.space12),
        horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alert),
            contentDescription = stringResource(R.string.cd_ocr_notice_alert),
            tint = colors.stateWarningDark,
            modifier = Modifier.size(24.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spacing.space4),
        ) {
            Text(
                text = title,
                style = if (isLargeFont) type.bodySmall else type.bodyLarge,
                color = colors.stateWarningDark,
            )
            Text(
                text = subtitle,
                style = type.label,
                color = colors.stateWarningDark,
            )
        }
    }
}

@Composable
private fun FormSubmitErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.radius16)
            .background(colors.stateExpenseTint)
            .border(1.dp, colors.stateExpense, AppShapes.radius16)
            .padding(horizontal = Spacing.space16, vertical = Spacing.space12),
        horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alert),
            contentDescription = stringResource(R.string.cd_form_submit_error),
            tint = colors.stateExpense,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = message,
            style = AppTheme.type.bodySmall,
            color = colors.stateExpense,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun transactionTypeLabelRes(type: TransactionType): Int = when (type) {
    TransactionType.EXPENSE -> R.string.form_type_expense
    TransactionType.INCOME -> R.string.form_type_income
    TransactionType.TRANSFER -> R.string.form_type_transfer
}

private data class FormPreviewCase(
    val name: String,
    val form: TransactionFormState,
)

private class ManualFormPreviewProvider : PreviewParameterProvider<FormPreviewCase> {
    override val values = sequenceOf(
        FormPreviewCase(
            name = "Tambah Manual",
            form = TransactionFormState(
                amountInput = "45000",
                type = TransactionType.EXPENSE,
                category = "Makan",
                merchant = "Warteg Bahari",
                date = LocalDate.of(2026, 12, 19),
            ),
        ),
        FormPreviewCase(
            name = "Ubah Transaksi",
            form = TransactionFormState(
                editingId = 42L,
                amountInput = "68500",
                type = TransactionType.EXPENSE,
                category = "Belanja",
                merchant = "Indomaret Kemang",
                date = LocalDate.of(2026, 12, 19),
            ),
        ),
        FormPreviewCase(
            name = "Validasi dan Error Simpan",
            form = TransactionFormState(
                amountInput = "",
                amountError = "Isi nominal lebih dari 0.",
                type = TransactionType.EXPENSE,
                category = "Makan",
                merchant = "Warteg Bahari",
                date = LocalDate.of(2026, 12, 19),
                submitError = "Gagal menyimpan transaksi. Coba lagi.",
            ),
        ),
        FormPreviewCase(
            name = "Menyimpan (Disabled)",
            form = TransactionFormState(
                amountInput = "45000",
                type = TransactionType.EXPENSE,
                category = "Makan",
                merchant = "Warteg Bahari",
                date = LocalDate.of(2026, 12, 19),
                isSaving = true,
            ),
        ),
        FormPreviewCase(
            name = "Dialog Hapus",
            form = TransactionFormState(
                editingId = 42L,
                amountInput = "68500",
                type = TransactionType.EXPENSE,
                category = "Belanja",
                merchant = "Indomaret Kemang",
                date = LocalDate.of(2026, 12, 19),
                showDeleteConfirmation = true,
            ),
        ),
    )
}

private class OcrFormPreviewProvider : PreviewParameterProvider<FormPreviewCase> {
    override val values = sequenceOf(
        FormPreviewCase(
            name = "OCR Konfirmasi Struk",
            form = TransactionFormState(
                source = TransactionSource.OCR,
                amountInput = "68500",
                type = TransactionType.EXPENSE,
                category = "Belanja",
                merchant = "Indomaret Kemang",
                date = LocalDate.of(2026, 12, 19),
            ),
        ),
        FormPreviewCase(
            name = "OCR Nominal Kosong",
            form = TransactionFormState(
                source = TransactionSource.OCR,
                amountInput = "",
                type = TransactionType.EXPENSE,
                category = "Lainnya",
                merchant = "Warung Kopi Tuku",
                date = LocalDate.of(2026, 12, 19),
                infoNotice = "Total tidak terbaca. Isi nominalnya di bawah.",
            ),
        ),
        FormPreviewCase(
            name = "OCR Teks Struk Panjang",
            form = TransactionFormState(
                source = TransactionSource.OCR,
                amountInput = "142500",
                type = TransactionType.EXPENSE,
                category = "Belanja",
                merchant = "PT SUMBER ALFARIA TRIJAYA TBK KEMANG RAYA JAKARTA SELATAN 12730",
                date = LocalDate.of(2026, 12, 19),
            ),
        ),
    )
}

@Preview(name = "Form Manual Light", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(
    name = "Form Manual Dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(name = "Form Manual 1.3x", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Composable
private fun TransactionFormScreenPreview(
    @PreviewParameter(ManualFormPreviewProvider::class) sample: FormPreviewCase,
) {
    AppTheme {
        TransactionFormScreen(
            form = sample.form,
            onAmountChanged = {},
            onTypeSelected = {},
            onCategorySelected = {},
            onMerchantChanged = {},
            onDateSelected = {},
            onSaveClick = {},
            onDeleteClick = {},
            onConfirmDelete = {},
            onDismissDelete = {},
            onDismiss = {},
        )
    }
}

@Preview(name = "OCR Confirmation Light", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(
    name = "OCR Confirmation Dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(name = "OCR Confirmation 1.3x", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Composable
private fun OcrConfirmationScreenPreview(
    @PreviewParameter(OcrFormPreviewProvider::class) sample: FormPreviewCase,
) {
    AppTheme {
        TransactionFormScreen(
            form = sample.form,
            onAmountChanged = {},
            onTypeSelected = {},
            onCategorySelected = {},
            onMerchantChanged = {},
            onDateSelected = {},
            onSaveClick = {},
            onDeleteClick = {},
            onConfirmDelete = {},
            onDismissDelete = {},
            onDismiss = {},
        )
    }
}
