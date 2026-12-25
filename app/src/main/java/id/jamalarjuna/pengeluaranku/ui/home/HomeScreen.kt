package id.jamalarjuna.pengeluaranku.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionSource
import id.jamalarjuna.pengeluaranku.domain.model.TransactionStatus
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.components.AppButton
import id.jamalarjuna.pengeluaranku.ui.components.AppButtonVariant
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarEffect
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarStyle
import id.jamalarjuna.pengeluaranku.ui.components.ForestHeroCard
import id.jamalarjuna.pengeluaranku.ui.components.HomeLoadingSkeleton
import id.jamalarjuna.pengeluaranku.ui.components.HomeMonthTopBar
import id.jamalarjuna.pengeluaranku.ui.components.PendingQueueBanner
import id.jamalarjuna.pengeluaranku.ui.components.RupiahAmountText
import id.jamalarjuna.pengeluaranku.ui.components.RupiahSignMode
import id.jamalarjuna.pengeluaranku.ui.components.TambahFab
import id.jamalarjuna.pengeluaranku.ui.components.TransactionRow
import id.jamalarjuna.pengeluaranku.ui.components.formatDisplayRupiah
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Radius
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onSettingsClick: () -> Unit,
    onPendingClick: () -> Unit,
    onPickReceiptClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    HomeScreen(
        uiState = uiState,
        onPreviousMonth = viewModel::selectPreviousMonth,
        onNextMonth = viewModel::selectNextMonth,
        onAddClick = viewModel::openAddForm,
        onTransactionClick = viewModel::openEditForm,
        onRetry = viewModel::retry,
        modifier = modifier,
        onSettingsClick = onSettingsClick,
        onPendingClick = onPendingClick,
        onPickReceiptClick = onPickReceiptClick,
        onDismissOcrError = viewModel::dismissOcrError,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit = {},
    onPendingClick: () -> Unit = {},
    onPickReceiptClick: () -> Unit = {},
    onDismissOcrError: () -> Unit = {},
) {
    val colors = AppTheme.colors
    val fabCd = stringResource(R.string.cd_add_transaction)

    AppStatusBarEffect(
        style = if (isSystemInDarkTheme()) AppStatusBarStyle.Dark else AppStatusBarStyle.Light,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bgBase,
        contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
        floatingActionButton = {
            if (uiState.content is HomeContentState.Ready) {
                TambahFab(
                    onClick = onAddClick,
                    modifier = Modifier.semantics { contentDescription = fabCd },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            HomeMonthTopBar(
                monthLabel = uiState.monthLabel,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onSettingsClick = onSettingsClick,
            )

            when (val content = uiState.content) {
                HomeContentState.Loading -> HomeLoadingContent()
                is HomeContentState.Error -> HomeErrorContent(
                    message = content.message,
                    monthLabel = uiState.monthLabel,
                    onRetry = onRetry,
                )
                is HomeContentState.Ready -> HomeReadyContent(
                    selectedMonth = uiState.selectedMonth,
                    summary = content.summary,
                    categoryExpenses = content.categoryExpenses,
                    groups = content.groups,
                    pendingCount = uiState.pendingCount,
                    isScanningReceipt = uiState.isScanningReceipt,
                    ocrError = uiState.ocrError,
                    onPendingClick = onPendingClick,
                    onPickReceiptClick = onPickReceiptClick,
                    onDismissOcrError = onDismissOcrError,
                    onAddClick = onAddClick,
                    onTransactionClick = onTransactionClick,
                )
            }
        }
    }
}

@Composable
private fun HomeLoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.space20, vertical = Spacing.space16),
    ) {
        HomeLoadingSkeleton()
    }
}

@Composable
private fun HomeErrorContent(
    message: String,
    monthLabel: String,
    onRetry: () -> Unit,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.space20, vertical = Spacing.space16),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius24)
                .background(colors.bgSurface)
                .border(1.dp, colors.borderSubtle, AppShapes.radius24)
                .padding(Spacing.space20),
            verticalArrangement = Arrangement.spacedBy(Spacing.space16),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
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
                        modifier = Modifier.size(24.dp),
                        tint = colors.stateExpense,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                ) {
                    Text(
                        text = message,
                        style = type.bodyLarge,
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
                text = stringResource(R.string.home_error_desc, monthLabel),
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
private fun HomeReadyContent(
    selectedMonth: YearMonth,
    summary: MonthlySummary,
    categoryExpenses: List<CategoryExpenseItem>,
    groups: List<DayTransactionGroup>,
    pendingCount: Int,
    isScanningReceipt: Boolean,
    ocrError: String?,
    onPendingClick: () -> Unit,
    onPickReceiptClick: () -> Unit,
    onDismissOcrError: () -> Unit,
    onAddClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
) {
    val colors = AppTheme.colors
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f
    val sectionGap = if (isLargeFont) Spacing.space8 else Spacing.space16
    val today = remember { LocalDate.now() }
    val shortPeriod = remember(selectedMonth) { formatShortYearMonth(selectedMonth) }
    val totalTransactionCount = remember(groups) { groups.sumOf { it.items.size } }
    val dayExpenseTotals = remember(groups) { groups.map { computeDayExpenseTotal(it.items) } }
    val isEmptyMonth = groups.isEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.space20,
            end = Spacing.space20,
            top = sectionGap,
            bottom = 96.dp,
        ),
    ) {
        if (isEmptyMonth) {
            item(key = "empty_hero", contentType = "empty_hero") {
                EmptyForestHeroCard(
                    periodLabel = stringResource(R.string.home_hero_period_label, shortPeriod),
                    totalExpense = summary.totalExpense,
                    totalIncome = summary.totalIncome,
                )
                Spacer(modifier = Modifier.height(Spacing.space16))
            }

            if (pendingCount > 0) {
                item(key = "pending_banner", contentType = "pending_banner") {
                    PendingQueueBanner(
                        title = stringResource(R.string.home_pending_banner_title, pendingCount),
                        subtitle = stringResource(R.string.home_pending_banner_subtitle),
                        onClick = onPendingClick,
                    )
                    Spacer(modifier = Modifier.height(Spacing.space16))
                }
            }

            item(key = "empty_card", contentType = "empty_card") {
                EmptyStateCard(
                    isScanningReceipt = isScanningReceipt,
                    ocrError = ocrError,
                    onPickReceiptClick = onPickReceiptClick,
                    onAddClick = onAddClick,
                    onDismissOcrError = onDismissOcrError,
                )
            }
        } else {
            item(key = "hero", contentType = "hero") {
                ForestHeroCard(
                    periodLabel = stringResource(R.string.home_hero_period_label, shortPeriod),
                    transactionCountLabel = stringResource(R.string.home_hero_tx_count, totalTransactionCount),
                    totalExpense = summary.totalExpense,
                    comparisonNote = stringResource(R.string.home_hero_note),
                    totalIncome = summary.totalIncome,
                    netBalance = summary.totalIncome - summary.totalExpense,
                )
                Spacer(modifier = Modifier.height(sectionGap))
            }

            if (categoryExpenses.isNotEmpty()) {
                item(key = "category_summary", contentType = "category_summary") {
                    CategorySummaryCard(categoryExpenses = categoryExpenses)
                    Spacer(modifier = Modifier.height(sectionGap))
                }
            }

            item(key = "ocr_shortcut", contentType = "ocr_shortcut") {
                OcrShortcutBlock(
                    isScanningReceipt = isScanningReceipt,
                    ocrError = ocrError,
                    onPickReceiptClick = onPickReceiptClick,
                    onDismissOcrError = onDismissOcrError,
                )
                Spacer(modifier = Modifier.height(sectionGap))
            }

            if (pendingCount > 0) {
                item(key = "pending_banner", contentType = "pending_banner") {
                    PendingQueueBanner(
                        title = stringResource(R.string.home_pending_banner_title, pendingCount),
                        subtitle = stringResource(R.string.home_pending_banner_subtitle),
                        onClick = onPendingClick,
                    )
                    Spacer(modifier = Modifier.height(sectionGap))
                }
            }

            groups.forEachIndexed { groupIndex, group ->
                val dayExpenseTotal = dayExpenseTotals[groupIndex]
                item(key = "date-${group.date}", contentType = "date_header") {
                    if (groupIndex > 0) {
                        Spacer(modifier = Modifier.height(Spacing.space16))
                    }
                    DateGroupHeaderRow(
                        group = group,
                        today = today,
                        dayExpenseTotal = dayExpenseTotal,
                    )
                    Spacer(modifier = Modifier.height(Spacing.space8))
                }

                itemsIndexed(
                    items = group.items,
                    key = { _, tx -> tx.id },
                    contentType = { _, _ -> "transaction_row" },
                ) { index, transaction ->
                    val isFirst = index == 0
                    val isLast = index == group.items.lastIndex
                    val categoryToken = categoryVisualToken(transaction.category, colors)
                    val rowShape = when {
                        isFirst && isLast -> AppShapes.radius16
                        isFirst -> RoundedCornerShape(
                            topStart = Radius.radius16,
                            topEnd = Radius.radius16,
                        )
                        isLast -> RoundedCornerShape(
                            bottomStart = Radius.radius16,
                            bottomEnd = Radius.radius16,
                        )
                        else -> RoundedCornerShape(0.dp)
                    }
                    val borderColor = colors.borderSubtle

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .cardGroupBorder(
                                isFirst = isFirst,
                                isLast = isLast,
                                borderColor = borderColor,
                                radius = Radius.radius16,
                            ),
                    ) {
                        TransactionRow(
                            type = mapRowType(transaction.type),
                            merchant = formatTransactionMerchant(transaction),
                            meta = formatTransactionMeta(transaction),
                            amount = transaction.amount ?: 0L,
                            avatarLabel = if (transaction.type == TransactionType.EXPENSE) {
                                categoryToken.code
                            } else {
                                null
                            },
                            categoryContainerColor = categoryToken.tint,
                            categoryContentColor = categoryToken.accent,
                            sourceBadge = mapSourceBadge(transaction.source),
                            showDivider = !isLast,
                            onClick = { onTransactionClick(transaction) },
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.cardGroupBorder(
    isFirst: Boolean,
    isLast: Boolean,
    borderColor: Color,
    radius: androidx.compose.ui.unit.Dp,
): Modifier = drawWithCache {
    val strokePx = 1.dp.toPx()
    val half = strokePx / 2f
    val r = radius.toPx()
    val w = size.width
    val h = size.height
    val stroke = Stroke(strokePx)
    val cachedPath = when {
        isFirst && isLast -> null
        isFirst -> Path().apply {
            moveTo(half, h)
            lineTo(half, r)
            arcTo(Rect(half, half, half + 2 * r, half + 2 * r), 180f, 90f, false)
            lineTo(w - r - half, half)
            arcTo(Rect(w - half - 2 * r, half, w - half, half + 2 * r), 270f, 90f, false)
            lineTo(w - half, h)
        }
        isLast -> Path().apply {
            moveTo(half, 0f)
            lineTo(half, h - r - half)
            arcTo(Rect(half, h - half - 2 * r, half + 2 * r, h - half), 180f, -90f, false)
            lineTo(w - r - half, h - half)
            arcTo(Rect(w - half - 2 * r, h - half - 2 * r, w - half, h - half), 90f, -90f, false)
            lineTo(w - half, 0f)
        }
        else -> null
    }
    onDrawWithContent {
        drawContent()
        when {
            isFirst && isLast -> drawRoundRect(
                color = borderColor,
                topLeft = Offset(half, half),
                size = Size(w - strokePx, h - strokePx),
                cornerRadius = CornerRadius(r, r),
                style = stroke,
            )
            cachedPath != null -> drawPath(cachedPath, borderColor, style = stroke)
            else -> {
                drawLine(borderColor, Offset(half, 0f), Offset(half, h), strokePx)
                drawLine(borderColor, Offset(w - half, 0f), Offset(w - half, h), strokePx)
            }
        }
    }
}

@Composable
private fun EmptyForestHeroCard(
    periodLabel: String,
    totalExpense: Long,
    totalIncome: Long,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius24)
            .background(colors.brandHero)
            .padding(Spacing.space20),
        verticalArrangement = Arrangement.spacedBy(Spacing.space8),
    ) {
        Text(
            text = periodLabel,
            style = type.label,
            color = colors.textOnForestMuted,
        )
        RupiahAmountText(
            amount = totalExpense,
            signMode = RupiahSignMode.ExpenseNegative,
            style = type.displayAmount,
            color = colors.textOnHero,
            maxLines = 2,
        )
        Text(
            text = stringResource(
                R.string.home_hero_empty_income,
                formatDisplayRupiah(totalIncome, RupiahSignMode.Plain),
            ),
            style = type.label,
            color = colors.textOnForestMuted,
        )
    }
}

@Composable
private fun EmptyStateCard(
    isScanningReceipt: Boolean,
    ocrError: String?,
    onPickReceiptClick: () -> Unit,
    onAddClick: () -> Unit,
    onDismissOcrError: () -> Unit,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius24)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius24)
            .padding(Spacing.space20),
        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        Text(
            text = stringResource(R.string.home_empty_heading),
            style = type.titleMedium,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.home_empty_desc),
            style = type.bodySmall,
            color = colors.textSecondary,
        )
        AppButton(
            text = stringResource(R.string.home_pick_receipt_ocr),
            onClick = onPickReceiptClick,
            variant = AppButtonVariant.Primary,
            enabled = !isScanningReceipt,
            modifier = Modifier.fillMaxWidth(),
        )
        AppButton(
            text = stringResource(R.string.home_empty_add_manual),
            onClick = onAddClick,
            variant = AppButtonVariant.Secondary,
            modifier = Modifier.fillMaxWidth(),
        )
        OcrFeedbackBlock(
            isScanningReceipt = isScanningReceipt,
            ocrError = ocrError,
            onDismissOcrError = onDismissOcrError,
        )
    }
}

@Composable
private fun CategorySummaryCard(
    categoryExpenses: List<CategoryExpenseItem>,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius16)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius16)
            .padding(if (isLargeFont) Spacing.space12 else Spacing.space16),
        verticalArrangement = Arrangement.spacedBy(if (isLargeFont) Spacing.space8 else Spacing.space12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.home_category_title),
                style = if (isLargeFont) type.bodySmall else type.bodyLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            Text(
                text = stringResource(R.string.home_category_active_count, categoryExpenses.size),
                style = type.label,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Spacing.space8),
            horizontalArrangement = Arrangement.spacedBy(Spacing.space4),
        ) {
            categoryExpenses.forEach { item ->
                val token = categoryVisualToken(item.category, colors)
                Box(
                    modifier = Modifier
                        .weight(item.amount.toFloat().coerceAtLeast(1f))
                        .height(Spacing.space8)
                        .clip(AppShapes.radiusPill)
                        .background(token.accent),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.space4)) {
            categoryExpenses.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = item.category,
                        style = type.bodySmall,
                        color = colors.textSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    RupiahAmountText(
                        amount = item.amount,
                        signMode = RupiahSignMode.ExpenseNegative,
                        style = type.bodySmall,
                        color = colors.textPrimary,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
private fun OcrShortcutBlock(
    isScanningReceipt: Boolean,
    ocrError: String?,
    onPickReceiptClick: () -> Unit,
    onDismissOcrError: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        AppButton(
            text = stringResource(R.string.home_pick_receipt_ocr),
            onClick = onPickReceiptClick,
            variant = AppButtonVariant.Secondary,
            enabled = !isScanningReceipt,
            modifier = Modifier.fillMaxWidth(),
        )
        OcrFeedbackBlock(
            isScanningReceipt = isScanningReceipt,
            ocrError = ocrError,
            onDismissOcrError = onDismissOcrError,
        )
    }
}

@Composable
private fun OcrFeedbackBlock(
    isScanningReceipt: Boolean,
    ocrError: String?,
    onDismissOcrError: () -> Unit,
) {
    val colors = AppTheme.colors
    val type = AppTheme.type
    if (isScanningReceipt) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius16)
                .background(colors.bgSurface)
                .border(1.dp, colors.brandForest, AppShapes.radius16)
                .padding(horizontal = Spacing.space16, vertical = Spacing.space12),
            verticalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(AppShapes.radius12)
                        .background(colors.brandPrimaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_scan),
                        contentDescription = stringResource(R.string.cd_ocr_scanning),
                        modifier = Modifier.size(24.dp),
                        tint = colors.brandOnPrimaryContainer,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                ) {
                    Text(
                        text = stringResource(R.string.home_scanning_receipt),
                        style = type.bodySmall,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.home_scanning_receipt_subtitle),
                        style = type.label,
                        color = colors.textSecondary,
                    )
                }
            }

            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Spacing.space4)
                    .clip(AppShapes.radiusPill),
                color = colors.brandForest,
                trackColor = colors.bgSubtle,
            )
        }
    }

    if (ocrError != null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius16)
                .background(colors.stateExpenseTint)
                .border(1.dp, colors.stateExpense, AppShapes.radius16)
                .padding(
                    start = Spacing.space16,
                    end = Spacing.space16,
                    top = Spacing.space12,
                    bottom = Spacing.space4,
                ),
            verticalArrangement = Arrangement.spacedBy(Spacing.space4),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_alert),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = colors.stateExpense,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.space4),
                ) {
                    Text(
                        text = stringResource(R.string.home_ocr_error_title),
                        style = type.bodySmall,
                        color = colors.stateExpense,
                    )
                    Text(
                        text = ocrError,
                        style = type.label,
                        color = colors.stateExpense,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = Spacing.space48, minHeight = Spacing.space48)
                        .clip(AppShapes.radius12)
                        .clickable(role = Role.Button, onClick = onDismissOcrError)
                        .padding(Spacing.space12),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = type.bodySmall,
                        color = colors.stateExpense,
                    )
                }
            }
        }
    }
}

@Composable
private fun DateGroupHeaderRow(
    group: DayTransactionGroup,
    today: LocalDate,
    dayExpenseTotal: Long,
) {
    val colors = AppTheme.colors
    val todayPattern = stringResource(R.string.home_today_prefix, "%1\$s")
    val headerLabel = formatDateGroupTitle(
        group = group,
        today = today,
        todayPrefixPattern = { shortDate -> todayPattern.replace("%1\$s", shortDate) },
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = headerLabel,
            style = AppTheme.type.label,
            color = colors.textSecondary,
            modifier = Modifier.weight(1f),
        )
        if (dayExpenseTotal > 0L) {
            RupiahAmountText(
                amount = dayExpenseTotal,
                signMode = RupiahSignMode.ExpenseNegative,
                style = AppTheme.type.label,
                color = colors.textSecondary,
            )
        }
    }
}

private class HomeStatePreviewProvider : PreviewParameterProvider<HomeUiState> {
    private val sampleMonth = YearMonth.of(2026, 12)
    private val sampleDate = LocalDate.of(2026, 12, 19)

    override val values: Sequence<HomeUiState> = sequenceOf(
        HomeUiState(
            selectedMonth = sampleMonth,
            monthLabel = "Desember 2026",
            pendingCount = 2,
            content = HomeContentState.Ready(
                summary = MonthlySummary(
                    totalExpense = 2_845_000L,
                    totalIncome = 8_500_000L,
                    expenseByCategory = mapOf(
                        "Makan" to 1_080_000L,
                        "Tagihan" to 744_000L,
                        "Transportasi" to 450_000L,
                        "Belanja" to 571_000L,
                    ),
                ),
                categoryExpenses = listOf(
                    CategoryExpenseItem("Makan", 1_080_000L),
                    CategoryExpenseItem("Tagihan", 744_000L),
                    CategoryExpenseItem("Transportasi", 450_000L),
                    CategoryExpenseItem("Belanja", 571_000L),
                ),
                groups = listOf(
                    DayTransactionGroup(
                        date = sampleDate,
                        label = "19 Des 2026",
                        items = listOf(
                            Transaction(
                                id = 1L,
                                amount = 28_000L,
                                type = TransactionType.EXPENSE,
                                status = TransactionStatus.CONFIRMED,
                                source = TransactionSource.NOTIFICATION,
                                merchant = "Kopi Kenangan",
                                category = "Makan",
                                occurredAt = 1_797_646_440_000L,
                            ),
                            Transaction(
                                id = 2L,
                                amount = 68_500L,
                                type = TransactionType.EXPENSE,
                                status = TransactionStatus.CONFIRMED,
                                source = TransactionSource.OCR,
                                merchant = "Indomaret Kemang",
                                category = "Belanja",
                                occurredAt = 1_797_664_520_000L,
                            ),
                        ),
                    ),
                ),
            ),
        ),
        HomeUiState(
            selectedMonth = sampleMonth,
            monthLabel = "Desember 2026",
            content = HomeContentState.Ready(
                summary = MonthlySummary(0L, 0L, emptyMap()),
                categoryExpenses = emptyList(),
                groups = emptyList(),
            ),
        ),
        HomeUiState(
            selectedMonth = sampleMonth,
            monthLabel = "Desember 2026",
            content = HomeContentState.Loading,
        ),
        HomeUiState(
            selectedMonth = sampleMonth,
            monthLabel = "Desember 2026",
            content = HomeContentState.Error("Gagal memuat transaksi bulan ini."),
        ),
        HomeUiState(
            selectedMonth = sampleMonth,
            monthLabel = "Desember 2026",
            isScanningReceipt = true,
            content = HomeContentState.Ready(
                summary = MonthlySummary(
                    totalExpense = 2_845_000L,
                    totalIncome = 8_500_000L,
                    expenseByCategory = mapOf("Makan" to 1_080_000L, "Belanja" to 571_000L),
                ),
                categoryExpenses = listOf(
                    CategoryExpenseItem("Makan", 1_080_000L),
                    CategoryExpenseItem("Belanja", 571_000L),
                ),
                groups = listOf(
                    DayTransactionGroup(
                        date = sampleDate,
                        label = "19 Des 2026",
                        items = listOf(
                            Transaction(
                                id = 1L,
                                amount = 28_000L,
                                type = TransactionType.EXPENSE,
                                status = TransactionStatus.CONFIRMED,
                                source = TransactionSource.NOTIFICATION,
                                merchant = "Kopi Kenangan",
                                category = "Makan",
                                occurredAt = 1_797_646_440_000L,
                            ),
                        ),
                    ),
                ),
            ),
        ),
        HomeUiState(
            selectedMonth = sampleMonth,
            monthLabel = "Desember 2026",
            ocrError = "Foto struk gagal dibaca. Coba pilih foto lain atau tambah manual.",
            content = HomeContentState.Ready(
                summary = MonthlySummary(
                    totalExpense = 2_845_000L,
                    totalIncome = 8_500_000L,
                    expenseByCategory = mapOf("Makan" to 1_080_000L),
                ),
                categoryExpenses = listOf(CategoryExpenseItem("Makan", 1_080_000L)),
                groups = listOf(
                    DayTransactionGroup(
                        date = sampleDate,
                        label = "19 Des 2026",
                        items = listOf(
                            Transaction(
                                id = 1L,
                                amount = 28_000L,
                                type = TransactionType.EXPENSE,
                                status = TransactionStatus.CONFIRMED,
                                source = TransactionSource.NOTIFICATION,
                                merchant = "Kopi Kenangan",
                                category = "Makan",
                                occurredAt = 1_797_646_440_000L,
                            ),
                        ),
                    ),
                ),
            ),
        ),
    )
}

@Preview(name = "Home Light", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(
    name = "Home Dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Home Font 1.3x",
    showBackground = true,
    widthDp = 360,
    heightDp = 800,
    fontScale = 1.3f,
)
@Composable
private fun HomeScreenPreview(
    @PreviewParameter(HomeStatePreviewProvider::class) uiState: HomeUiState,
) {
    AppTheme {
        HomeScreen(
            uiState = uiState,
            onPreviousMonth = {},
            onNextMonth = {},
            onAddClick = {},
            onTransactionClick = {},
            onRetry = {},
        )
    }
}
