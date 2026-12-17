package id.jamalarjuna.pengeluaranku.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onSearchQueryChanged: (String) -> Unit,
    onToggleSource: (String, Boolean) -> Unit,
    onRetryLoadApps: () -> Unit,
    onRequestRebind: () -> Unit,
    onOpenPermissionInfo: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            SettingsTopBar(
                title = "Pengaturan",
                onBack = onBack,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item(key = "listener_status") {
                    ListenerStatusSection(
                        status = uiState.listenerStatus,
                        onRequestRebind = onRequestRebind,
                        onOpenPermissionInfo = onOpenPermissionInfo,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                item(key = "privacy_summary") {
                    PrivacySummarySection()
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                item(key = "sources_header") {
                    SourcesHeaderSection(
                        searchQuery = uiState.searchQuery,
                        enabledCount = uiState.enabledCount,
                        toggleError = uiState.toggleError,
                        isLargeFont = isLargeFont,
                        onSearchQueryChanged = onSearchQueryChanged,
                    )
                }

                when (val sources = uiState.sources) {
                    SourcesContentState.Loading -> {
                        item(key = "sources_loading") {
                            SourcesLoadingState()
                        }
                    }

                    is SourcesContentState.Error -> {
                        item(key = "sources_error") {
                            SourcesErrorState(
                                message = sources.message,
                                onRetry = onRetryLoadApps,
                            )
                        }
                    }

                    is SourcesContentState.Ready -> {
                        if (sources.apps.isEmpty()) {
                            item(key = "sources_empty") {
                                SourcesEmptyState(
                                    hasQuery = uiState.searchQuery.isNotBlank(),
                                    onClearSearch = { onSearchQueryChanged("") },
                                )
                            }
                        } else {
                            items(
                                items = sources.apps,
                                key = { it.packageName },
                            ) { app ->
                                SourceAppRow(
                                    app = app,
                                    onToggle = { checked -> onToggleSource(app.packageName, checked) },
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
        }
    }
}

@Composable
private fun SettingsTopBar(
    title: String,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .widthIn(min = 48.dp)
                .heightIn(min = 48.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "Kembali",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp)
                .semantics { heading() },
        )
    }
}

@Composable
private fun ListenerStatusSection(
    status: ListenerConnectionStatus,
    onRequestRebind: () -> Unit,
    onOpenPermissionInfo: () -> Unit,
) {
    val (statusLabel, statusColor, description) = when (status) {
        ListenerConnectionStatus.CONNECTED -> Triple(
            "Aktif",
            MaterialTheme.colorScheme.primary,
            "Pendengar notifikasi terhubung dan membaca aplikasi yang dicentang.",
        )

        ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED -> Triple(
            "Izin aktif, belum terhubung",
            MaterialTheme.colorScheme.tertiary,
            "Sistem menghentikan pendengar sementara. Ketuk Hubungkan ulang atau cek pengaturan baterai.",
        )

        ListenerConnectionStatus.PERMISSION_DENIED -> Triple(
            "Belum aktif",
            MaterialTheme.colorScheme.error,
            "Izin Akses Notifikasi belum diberikan.",
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = "Akses notifikasi",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = statusLabel,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = statusColor,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))

        when (status) {
            ListenerConnectionStatus.PERMISSION_DENIED -> {
                Button(
                    onClick = onOpenPermissionInfo,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(text = "Aktifkan akses notifikasi")
                }
            }

            ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED -> {
                Button(
                    onClick = onRequestRebind,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(text = "Hubungkan ulang")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenPermissionInfo,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(text = "Perbaiki izin")
                }
            }

            ListenerConnectionStatus.CONNECTED -> {
                OutlinedButton(
                    onClick = onOpenPermissionInfo,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(text = "Atur izin notifikasi")
                }
            }
        }
    }
}

@Composable
private fun PrivacySummarySection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = "Privasi",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Catatin membaca notifikasi dari aplikasi yang kamu pilih untuk mencatat transaksi. Datanya disimpan di HP ini dan tidak dikirim ke mana pun.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun SourcesHeaderSection(
    searchQuery: String,
    enabledCount: Int,
    toggleError: String?,
    isLargeFont: Boolean,
    onSearchQueryChanged: (String) -> Unit,
) {
    val countText = "$enabledCount dipilih"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
    ) {
        if (isLargeFont) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Aplikasi sumber",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = countText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Aplikasi sumber",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = countText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Hanya notifikasi dari aplikasi yang dicentang yang dibaca isinya. Aplikasi tanpa parser khusus masuk ke Perlu dicek.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            label = { Text("Cari aplikasi") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { onSearchQueryChanged("") },
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = "Hapus pencarian",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                null
            },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        if (toggleError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = toggleError,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun SourcesLoadingState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
            text = "Memuat daftar aplikasi...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SourcesErrorState(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.height(12.dp))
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
private fun SourcesEmptyState(
    hasQuery: Boolean,
    onClearSearch: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = if (hasQuery) {
                "Tidak ada aplikasi yang cocok dengan pencarian."
            } else {
                "Tidak ada aplikasi terpasang yang terdeteksi."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (hasQuery) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onClearSearch,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(text = "Hapus pencarian")
            }
        }
    }
}

@Composable
private fun SourceAppRow(
    app: NotificationSourceApp,
    onToggle: (Boolean) -> Unit,
) {
    val modeLabel = when {
        app.isDebugOnly -> "khusus build debug"
        app.hasDedicatedParser -> "parser khusus"
        else -> "parser umum"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = app.isEnabled,
                role = Role.Checkbox,
                onValueChange = onToggle,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${app.packageName} · $modeLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Checkbox(
            checked = app.isEnabled,
            onCheckedChange = null,
        )
    }
}
