package id.jamalarjuna.pengeluaranku.ui.pending

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.components.AppButton
import id.jamalarjuna.pengeluaranku.ui.components.AppButtonVariant
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarEffect
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarStyle
import id.jamalarjuna.pengeluaranku.ui.components.RupiahAmountText
import id.jamalarjuna.pengeluaranku.ui.components.RupiahSignMode
import id.jamalarjuna.pengeluaranku.ui.components.SubScreenNavigationIcon
import id.jamalarjuna.pengeluaranku.ui.components.SubScreenTopBar
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

@Composable
fun PendingQueueRoute(
    viewModel: PendingViewModel,
    onEdit: (Transaction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    PendingQueueScreen(
        uiState = uiState,
        onConfirm = viewModel::confirm,
        onEdit = onEdit,
        onDiscard = viewModel::discard,
        onRetry = viewModel::retry,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun PendingQueueScreen(
    uiState: PendingUiState,
    onConfirm: (Transaction) -> Unit,
    onEdit: (Transaction) -> Unit,
    onDiscard: (Transaction) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val fontScale = LocalDensity.current.fontScale
    val isLargeFont = fontScale >= 1.5f
    val wrapActions = fontScale >= 1.25f

    AppStatusBarEffect(
        style = if (isSystemInDarkTheme()) AppStatusBarStyle.Dark else AppStatusBarStyle.Light,
    )

    BackHandler(onBack = onBack)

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
                title = stringResource(R.string.pending_title),
                navigationIcon = SubScreenNavigationIcon.Back,
                onNavigationClick = onBack,
            )

            if (uiState.actionError != null) {
                PendingActionErrorBanner(
                    message = uiState.actionError,
                    modifier = Modifier.padding(
                        start = Spacing.space20,
                        end = Spacing.space20,
                        top = Spacing.space12,
                    ),
                )
            }

            when (val content = uiState.content) {
                PendingContentState.Loading -> PendingLoadingState()
                is PendingContentState.Error -> PendingErrorState(
                    message = content.message,
                    onRetry = onRetry,
                )
                is PendingContentState.Ready -> {
                    if (content.items.isEmpty()) {
                        PendingEmptyState(onBack = onBack)
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = Spacing.space20,
                                end = Spacing.space20,
                                top = Spacing.space16,
                                bottom = Spacing.space24,
                            ),
                            verticalArrangement = Arrangement.spacedBy(Spacing.space16),
                        ) {
                            items(
                                items = content.items,
                                key = { it.transaction.id },
                                contentType = { "pending_card" },
                            ) { item ->
                                PendingReviewCard(
                                    item = item,
                                    isBusy = item.transaction.id in uiState.busyIds,
                                    isLargeFont = isLargeFont,
                                    wrapActions = wrapActions,
                                    onConfirm = { onConfirm(item.transaction) },
                                    onEdit = { onEdit(item.transaction) },
                                    onDiscard = { onDiscard(item.transaction) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingActionErrorBanner(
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
            contentDescription = stringResource(R.string.cd_pending_action_error),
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

@Composable
private fun PendingLoadingState(
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.space20, vertical = Spacing.space16),
        verticalArrangement = Arrangement.spacedBy(Spacing.space16),
    ) {
        repeat(2) {
            PendingSkeletonCard()
        }
        Text(
            text = stringResource(R.string.pending_loading),
            style = AppTheme.type.label,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PendingSkeletonCard(
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.radius24)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius24)
            .padding(Spacing.space16)
            .clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(18.dp)
                        .clip(AppShapes.radius8)
                        .background(colors.bgSubtle),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(12.dp)
                        .clip(AppShapes.radius8)
                        .background(colors.bgSubtle),
                )
            }
            Spacer(modifier = Modifier.width(Spacing.space12))
            Box(
                modifier = Modifier
                    .width(76.dp)
                    .height(18.dp)
                    .clip(AppShapes.radius8)
                    .background(colors.bgSubtle),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(AppShapes.radius12)
                .background(colors.bgSubtle),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(AppShapes.radius16)
                        .background(colors.bgSubtle),
                )
            }
        }
    }
}

@Composable
private fun PendingErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.space20),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius24)
                .background(colors.bgSurface)
                .border(1.dp, colors.borderSubtle, AppShapes.radius24)
                .padding(horizontal = Spacing.space20, vertical = Spacing.space24),
            verticalArrangement = Arrangement.spacedBy(Spacing.space16),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(AppShapes.radius12)
                        .background(colors.stateExpenseTint),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_alert),
                        contentDescription = stringResource(R.string.cd_error_alert),
                        tint = colors.stateExpense,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                ) {
                    Text(
                        text = message,
                        style = type.titleMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.home_error_sublabel),
                        style = type.label,
                        color = colors.textSecondary,
                    )
                }
            }
            Text(
                text = stringResource(R.string.pending_error_desc),
                style = type.bodySmall,
                color = colors.textSecondary,
            )
            AppButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetry,
                variant = AppButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PendingEmptyState(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.space20),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius24)
                .background(colors.bgSurface)
                .border(1.dp, colors.borderSubtle, AppShapes.radius24)
                .padding(horizontal = Spacing.space20, vertical = Spacing.space24),
            verticalArrangement = Arrangement.spacedBy(Spacing.space16),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(AppShapes.radius12)
                        .background(colors.stateIncomeTint),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = stringResource(R.string.cd_pending_empty_done),
                        tint = colors.stateIncome,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                ) {
                    Text(
                        text = stringResource(R.string.pending_empty_title),
                        style = type.titleMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.pending_empty_sublabel),
                        style = type.label,
                        color = colors.textSecondary,
                    )
                }
            }
            Text(
                text = stringResource(R.string.pending_empty_desc),
                style = type.bodySmall,
                color = colors.textSecondary,
            )
            AppButton(
                text = stringResource(R.string.pending_empty_back_home),
                onClick = onBack,
                variant = AppButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PendingReviewCard(
    item: PendingItemUi,
    isBusy: Boolean,
    isLargeFont: Boolean,
    wrapActions: Boolean,
    onConfirm: () -> Unit,
    onEdit: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    val tx = item.transaction
    val title = tx.merchant?.takeIf { it.isNotBlank() } ?: tx.category
    val metadata = stringResource(
        R.string.pending_meta_pattern,
        item.sourceLabel,
        stringResource(pendingTransactionTypeLabelRes(tx.type)),
        item.occurredAtLabel,
    )
    val amountValue = tx.amount
    val hasValidAmount = amountValue != null && amountValue > 0L
    val amountColor = if (!hasValidAmount) {
        colors.stateExpense
    } else {
        when (tx.type) {
            TransactionType.EXPENSE -> colors.stateExpense
            TransactionType.INCOME -> colors.stateIncome
            TransactionType.TRANSFER -> colors.textSecondary
        }
    }
    val signMode = when (tx.type) {
        TransactionType.EXPENSE -> RupiahSignMode.ExpenseNegative
        TransactionType.INCOME -> RupiahSignMode.IncomePositive
        TransactionType.TRANSFER -> RupiahSignMode.Plain
    }
    val cardSpacing = if (isLargeFont) Spacing.space8 else Spacing.space12
    val innerBoxVerticalPadding = if (isLargeFont) Spacing.space8 else Spacing.space12
    val compactButtonPadding = PaddingValues(horizontal = Spacing.space12, vertical = Spacing.space12)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppShapes.radius24)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius24)
            .padding(Spacing.space16),
        verticalArrangement = Arrangement.spacedBy(cardSpacing),
    ) {
        if (isLargeFont) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = title,
                    style = type.bodyLarge,
                    color = colors.textPrimary,
                )
                Text(
                    text = metadata,
                    style = type.label,
                    color = colors.textSecondary,
                )
                if (hasValidAmount) {
                    RupiahAmountText(
                        amount = amountValue,
                        signMode = signMode,
                        style = type.bodyLarge,
                        color = amountColor,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Text(
                        text = stringResource(R.string.pending_amount_empty),
                        style = type.bodyLarge,
                        color = amountColor,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                ) {
                    Text(
                        text = title,
                        style = type.bodyLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = metadata,
                        style = type.label,
                        color = colors.textSecondary,
                    )
                }
                if (hasValidAmount) {
                    RupiahAmountText(
                        amount = amountValue,
                        signMode = signMode,
                        style = type.bodyLarge,
                        color = amountColor,
                        textAlign = TextAlign.End,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.pending_amount_empty),
                        style = type.bodyLarge,
                        color = amountColor,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }

        if (item.isPossibleDuplicate) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapes.radius12)
                    .background(colors.stateWarningTint)
                    .border(1.dp, colors.stateWarningBorder, AppShapes.radius12)
                    .padding(horizontal = Spacing.space12, vertical = innerBoxVerticalPadding),
            ) {
                Text(
                    text = stringResource(R.string.pending_possible_duplicate),
                    style = type.label,
                    color = colors.stateWarningDark,
                )
            }
        }

        if (tx.type == TransactionType.TRANSFER) {
            Text(
                text = stringResource(R.string.pending_transfer_note),
                style = type.label,
                color = colors.textSecondary,
            )
        }

        val rawText = tx.rawText
        if (!rawText.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapes.radius12)
                    .background(colors.bgSubtle)
                    .padding(horizontal = Spacing.space12, vertical = innerBoxVerticalPadding),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = stringResource(
                        if (item.isPossibleDuplicate) {
                            R.string.pending_raw_text_label_short
                        } else {
                            R.string.pending_raw_text_label
                        },
                    ),
                    style = type.label,
                    color = colors.textSecondary,
                )
                Text(
                    text = rawText,
                    style = if (isLargeFont) type.label else type.bodySmall,
                    color = colors.textPrimary,
                )
            }
        }

        if (wrapActions) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                if (item.canQuickConfirm) {
                    AppButton(
                        text = stringResource(R.string.pending_action_confirm),
                        onClick = onConfirm,
                        variant = AppButtonVariant.Primary,
                        enabled = !isBusy,
                        contentPadding = compactButtonPadding,
                    )
                }
                AppButton(
                    text = stringResource(R.string.pending_action_edit),
                    onClick = onEdit,
                    variant = AppButtonVariant.Secondary,
                    enabled = !isBusy,
                    contentPadding = compactButtonPadding,
                )
                AppButton(
                    text = stringResource(R.string.pending_action_discard),
                    onClick = onDiscard,
                    variant = AppButtonVariant.Destructive,
                    enabled = !isBusy,
                    contentPadding = compactButtonPadding,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (item.canQuickConfirm) {
                    AppButton(
                        text = stringResource(R.string.pending_action_confirm),
                        onClick = onConfirm,
                        variant = AppButtonVariant.Primary,
                        enabled = !isBusy,
                        contentPadding = compactButtonPadding,
                        modifier = Modifier.weight(1f),
                    )
                }
                AppButton(
                    text = stringResource(R.string.pending_action_edit),
                    onClick = onEdit,
                    variant = AppButtonVariant.Secondary,
                    enabled = !isBusy,
                    contentPadding = compactButtonPadding,
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    text = stringResource(R.string.pending_action_discard),
                    onClick = onDiscard,
                    variant = AppButtonVariant.Destructive,
                    enabled = !isBusy,
                    contentPadding = compactButtonPadding,
                    modifier = if (item.canQuickConfirm) Modifier else Modifier.weight(1f),
                )
            }
        }
    }
}

private fun pendingTransactionTypeLabelRes(type: TransactionType): Int = when (type) {
    TransactionType.EXPENSE -> R.string.form_type_expense
    TransactionType.INCOME -> R.string.form_type_income
    TransactionType.TRANSFER -> R.string.form_type_transfer
}

private data class PendingPreviewCase(
    val name: String,
    val state: PendingUiState,
)

private class PendingQueuePreviewProvider : PreviewParameterProvider<PendingPreviewCase> {
    override val values = sequenceOf(
        PendingPreviewCase(
            name = "Antrean Berisi",
            state = PendingUiState(
                content = PendingContentState.Ready(
                    items = listOf(
                        PendingItemUi(
                            transaction = Transaction(
                                id = 1L,
                                amount = 42_500L,
                                type = TransactionType.EXPENSE,
                                status = TransactionStatus.PENDING,
                                source = TransactionSource.NOTIFICATION,
                                merchant = "Kopi Kenangan Kemang",
                                category = "Makan",
                                occurredAt = 1_797_646_440_000L,
                                rawText = "\"Pembayaran QRIS Rp42.500 di KOPI KENANGAN KEMANG berhasil menggunakan GoPay.\"",
                            ),
                            sourceLabel = "GoPay",
                            occurredAtLabel = "19 Des 2026, 09:14",
                            isPossibleDuplicate = false,
                        ),
                        PendingItemUi(
                            transaction = Transaction(
                                id = 2L,
                                amount = 68_500L,
                                type = TransactionType.EXPENSE,
                                status = TransactionStatus.PENDING,
                                source = TransactionSource.NOTIFICATION,
                                merchant = "Indomaret Kemang",
                                category = "Belanja",
                                occurredAt = 1_797_644_400_000L,
                                rawText = "\"Transaksi QRIS Rp68.500 ke INDOMARET KEMANG berhasil.\"",
                                duplicateOfId = 99L,
                            ),
                            sourceLabel = "BCA mobile",
                            occurredAtLabel = "19 Des 2026, 08:40",
                            isPossibleDuplicate = true,
                        ),
                    ),
                ),
            ),
        ),
        PendingPreviewCase(
            name = "Antrean Kosong",
            state = PendingUiState(
                content = PendingContentState.Ready(emptyList()),
            ),
        ),
        PendingPreviewCase(
            name = "Memuat Antrean",
            state = PendingUiState(
                content = PendingContentState.Loading,
            ),
        ),
        PendingPreviewCase(
            name = "Gagal Memuat",
            state = PendingUiState(
                content = PendingContentState.Error("Gagal memuat antrean perlu dicek."),
            ),
        ),
        PendingPreviewCase(
            name = "Error Aksi dan Nominal Kosong",
            state = PendingUiState(
                actionError = "Gagal menyimpan transaksi. Coba lagi.",
                content = PendingContentState.Ready(
                    items = listOf(
                        PendingItemUi(
                            transaction = Transaction(
                                id = 3L,
                                amount = null,
                                type = TransactionType.TRANSFER,
                                status = TransactionStatus.PENDING,
                                source = TransactionSource.NOTIFICATION,
                                merchant = "Top up GoPay",
                                category = "Lainnya",
                                occurredAt = 1_797_648_000_000L,
                                rawText = "Transfer berhasil ke GoPay.",
                            ),
                            sourceLabel = "Livin' by Mandiri",
                            occurredAtLabel = "19 Des 2026, 10:00",
                            isPossibleDuplicate = false,
                        ),
                    ),
                ),
            ),
        ),
    )
}

@Preview(name = "Perlu Dicek Light", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(
    name = "Perlu Dicek Dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(name = "Perlu Dicek 1.3x", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Composable
private fun PendingQueueScreenPreview(
    @PreviewParameter(PendingQueuePreviewProvider::class) sample: PendingPreviewCase,
) {
    AppTheme {
        PendingQueueScreen(
            uiState = sample.state,
            onConfirm = {},
            onEdit = {},
            onDiscard = {},
            onRetry = {},
            onBack = {},
        )
    }
}
