package id.jamalarjuna.pengeluaranku.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.domain.model.MonthlySummary
import id.jamalarjuna.pengeluaranku.domain.model.Transaction
import id.jamalarjuna.pengeluaranku.domain.model.TransactionType
import id.jamalarjuna.pengeluaranku.ui.format.formatRupiah
import id.jamalarjuna.pengeluaranku.ui.format.formatSignedRupiah
import id.jamalarjuna.pengeluaranku.ui.format.transactionTypeLabel

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onRetry: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onPendingClick: () -> Unit = {},
    onPickReceiptClick: () -> Unit = {},
    onDismissOcrError: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (uiState.content is HomeContentState.Ready) {
                ExtendedFloatingActionButton(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(8.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Tambah transaksi" },
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = "Tambah",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            MonthSelectorBar(
                monthLabel = uiState.monthLabel,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onSettingsClick = onSettingsClick,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            when (val content = uiState.content) {
                HomeContentState.Loading -> LoadingState()
                is HomeContentState.Error -> ErrorState(
                    message = content.message,
                    onRetry = onRetry,
                )
                is HomeContentState.Ready -> ReadyContent(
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
private fun MonthSelectorBar(
    monthLabel: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onPreviousMonth,
            modifier = Modifier
                .widthIn(min = 48.dp)
                .heightIn(min = 48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_left),
                contentDescription = "Bulan sebelumnya",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = monthLabel,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        IconButton(
            onClick = onNextMonth,
            modifier = Modifier
                .widthIn(min = 48.dp)
                .heightIn(min = 48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = "Bulan berikutnya",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .widthIn(min = 48.dp)
                .heightIn(min = 48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_settings),
                contentDescription = "Pengaturan",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Memuat transaksi...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onRetry,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(text = "Coba lagi")
        }
    }
}

@Composable
private fun ReadyContent(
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
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        item(key = "summary") {
            SummarySection(
                summary = summary,
                categoryExpenses = categoryExpenses,
                isLargeFont = isLargeFont,
                isScanningReceipt = isScanningReceipt,
                ocrError = ocrError,
                onPickReceiptClick = onPickReceiptClick,
                onDismissOcrError = onDismissOcrError,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        if (pendingCount > 0) {
            item(key = "pending_banner") {
                PendingQueueBannerRow(
                    pendingCount = pendingCount,
                    onClick = onPendingClick,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        if (groups.isEmpty()) {
            item(key = "empty") {
                EmptyState(onAddClick = onAddClick)
            }
        } else {
            groups.forEach { group ->
                item(key = "date-${group.date}") {
                    DateGroupHeader(label = group.label)
                }
                items(
                    items = group.items,
                    key = { it.id },
                ) { transaction ->
                    TransactionRow(
                        transaction = transaction,
                        isLargeFont = isLargeFont,
                        onClick = { onTransactionClick(transaction) },
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummarySection(
    summary: MonthlySummary,
    categoryExpenses: List<CategoryExpenseItem>,
    isLargeFont: Boolean,
    isScanningReceipt: Boolean,
    ocrError: String?,
    onPickReceiptClick: () -> Unit,
    onDismissOcrError: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        Text(
            text = "Total keluar",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (summary.totalExpense > 0L) {
                "-${formatRupiah(summary.totalExpense)}"
            } else {
                formatRupiah(0L)
            },
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFeatureSettings = "tnum",
            ),
            color = if (summary.totalExpense > 0L) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onBackground
            },
        )

        Spacer(modifier = Modifier.height(12.dp))

        LedgerKeyValueRow(
            label = "Total masuk",
            value = if (summary.totalIncome > 0L) {
                "+${formatRupiah(summary.totalIncome)}"
            } else {
                formatRupiah(0L)
            },
            valueColor = if (summary.totalIncome > 0L) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            isLargeFont = isLargeFont,
        )

        if (categoryExpenses.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Keluar per kategori",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(8.dp))
            categoryExpenses.forEach { item ->
                LedgerKeyValueRow(
                    label = item.category,
                    value = "-${formatRupiah(item.amount)}",
                    valueColor = MaterialTheme.colorScheme.onBackground,
                    isLargeFont = isLargeFont,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onPickReceiptClick,
            enabled = !isScanningReceipt,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_receipt),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Pilih foto struk")
        }

        if (isScanningReceipt) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Membaca struk...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (ocrError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = ocrError,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
            TextButton(
                onClick = onDismissOcrError,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(text = "Tutup")
            }
        }
    }
}

@Composable
private fun LedgerKeyValueRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    isLargeFont: Boolean,
    modifier: Modifier = Modifier,
) {
    if (isLargeFont) {
        Column(modifier = modifier.fillMaxWidth()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = valueColor,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = valueColor,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun PendingQueueBannerRow(
    pendingCount: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(
                role = Role.Button,
                onClickLabel = "Buka antrean perlu dicek",
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$pendingCount perlu dicek",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.tertiary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Ketuk untuk simpan, ubah, atau buang",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
        )
    }
}

@Composable
private fun DateGroupHeader(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp)
            .semantics { heading() },
    )
}

@Composable
private fun TransactionRow(
    transaction: Transaction,
    isLargeFont: Boolean,
    onClick: () -> Unit,
) {
    val title = transaction.merchant?.takeIf { it.isNotBlank() } ?: transaction.category
    val subtitle = buildString {
        if (!transaction.merchant.isNullOrBlank()) {
            append(transaction.category)
            append(" · ")
        }
        append(transactionTypeLabel(transaction.type))
    }
    val amountValue = transaction.amount ?: 0L
    val amountText = formatSignedRupiah(amountValue, transaction.type)
    val amountColor = when (transaction.type) {
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
        TransactionType.INCOME -> MaterialTheme.colorScheme.primary
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val rowModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clickable(
            role = Role.Button,
            onClickLabel = "Ubah transaksi",
            onClick = onClick,
        )
        .padding(horizontal = 16.dp, vertical = 12.dp)

    if (isLargeFont) {
        Column(modifier = rowModifier) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Medium,
                ),
                color = amountColor,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Medium,
                ),
                color = amountColor,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun EmptyState(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = "Belum ada transaksi bulan ini. Tambah manual atau pilih foto struk.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onAddClick,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(text = "Tambah transaksi")
        }
    }
}
