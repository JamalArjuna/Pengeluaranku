package id.jamalarjuna.pengeluaranku.ui.settings

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import id.jamalarjuna.pengeluaranku.ui.components.AppButton
import id.jamalarjuna.pengeluaranku.ui.components.AppButtonVariant
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarEffect
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarStyle
import id.jamalarjuna.pengeluaranku.ui.components.BadgeStatus
import id.jamalarjuna.pengeluaranku.ui.components.SourceAppRow
import id.jamalarjuna.pengeluaranku.ui.components.StatusBadgeType
import id.jamalarjuna.pengeluaranku.ui.components.SubScreenNavigationIcon
import id.jamalarjuna.pengeluaranku.ui.components.SubScreenTopBar
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Radius
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    onOpenPermissionInfo: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    SettingsScreen(
        uiState = uiState,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onToggleSource = viewModel::onToggleSource,
        onRetryLoadApps = viewModel::retryLoadApps,
        onRequestRebind = viewModel::requestRebind,
        onOpenPermissionInfo = onOpenPermissionInfo,
        onBack = onBack,
        modifier = modifier,
    )
}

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
    val colors = AppTheme.colors
    val isLargeFont = LocalDensity.current.fontScale >= 1.5f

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
                .padding(innerPadding)
                .imePadding(),
        ) {
            SubScreenTopBar(
                title = stringResource(R.string.settings_title),
                navigationIcon = SubScreenNavigationIcon.Back,
                onNavigationClick = onBack,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Spacing.space20,
                    end = Spacing.space20,
                    top = Spacing.space12,
                    bottom = Spacing.space24,
                ),
            ) {
                item(key = "listener_status", contentType = "listener_status") {
                    ListenerStatusCard(
                        status = uiState.listenerStatus,
                        isLargeFont = isLargeFont,
                        onRequestRebind = onRequestRebind,
                        onOpenPermissionInfo = onOpenPermissionInfo,
                    )
                    Spacer(modifier = Modifier.height(Spacing.space12))
                }

                item(key = "privacy_summary", contentType = "privacy_summary") {
                    PrivacySummaryCard()
                    Spacer(modifier = Modifier.height(Spacing.space12))
                }

                item(key = "sources_header", contentType = "sources_header") {
                    SourcesHeaderSection(
                        searchQuery = uiState.searchQuery,
                        enabledCount = uiState.enabledCount,
                        toggleError = uiState.toggleError,
                        isLargeFont = isLargeFont,
                        onSearchQueryChanged = onSearchQueryChanged,
                    )
                    Spacer(modifier = Modifier.height(Spacing.space12))
                }

                when (val sources = uiState.sources) {
                    SourcesContentState.Loading -> {
                        item(key = "sources_loading", contentType = "sources_loading") {
                            SourcesLoadingCard()
                        }
                    }

                    is SourcesContentState.Error -> {
                        item(key = "sources_error", contentType = "sources_error") {
                            SourcesErrorCard(
                                message = sources.message,
                                onRetry = onRetryLoadApps,
                            )
                        }
                    }

                    is SourcesContentState.Ready -> {
                        if (sources.apps.isEmpty()) {
                            item(key = "sources_empty", contentType = "sources_empty") {
                                SourcesEmptyCard(
                                    hasQuery = uiState.searchQuery.isNotBlank(),
                                    onClearSearch = { onSearchQueryChanged("") },
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = sources.apps,
                                key = { _, app -> app.packageName },
                                contentType = { _, _ -> "source_app_row" },
                            ) { index, app ->
                                val isFirst = index == 0
                                val isLast = index == sources.apps.lastIndex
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
                                val modeLabel = when {
                                    app.isDebugOnly -> stringResource(R.string.settings_source_mode_debug)
                                    app.hasDedicatedParser -> stringResource(R.string.settings_source_mode_dedicated)
                                    else -> stringResource(R.string.settings_source_mode_generic)
                                }
                                val meta = stringResource(
                                    R.string.settings_source_meta_pattern,
                                    app.packageName,
                                    modeLabel,
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(rowShape)
                                        .sourceGroupBorder(
                                            isFirst = isFirst,
                                            isLast = isLast,
                                            borderColor = colors.borderSubtle,
                                            radius = Radius.radius16,
                                        ),
                                ) {
                                    SourceAppRow(
                                        appName = app.label,
                                        meta = meta,
                                        checked = app.isEnabled,
                                        onCheckedChange = { checked ->
                                            onToggleSource(app.packageName, checked)
                                        },
                                        showDivider = !isLast,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListenerStatusCard(
    status: ListenerConnectionStatus,
    isLargeFont: Boolean,
    onRequestRebind: () -> Unit,
    onOpenPermissionInfo: () -> Unit,
) {
    val colors = AppTheme.colors
    val description = when (status) {
        ListenerConnectionStatus.CONNECTED -> stringResource(R.string.settings_listener_desc_connected)
        ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED -> stringResource(R.string.settings_listener_desc_disconnected)
        ListenerConnectionStatus.PERMISSION_DENIED -> stringResource(R.string.settings_listener_desc_denied)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius24)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius24)
            .padding(Spacing.space16),
        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        if (isLargeFont) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                Text(
                    text = stringResource(R.string.settings_listener_section_title),
                    style = AppTheme.type.label,
                    color = colors.textSecondary,
                    modifier = Modifier.semantics { heading() },
                )
                ListenerStatusBadge(status = status)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_listener_section_title),
                    style = AppTheme.type.label,
                    color = colors.textSecondary,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(end = Spacing.space8)
                        .semantics { heading() },
                )
                ListenerStatusBadge(status = status)
            }
        }

        Text(
            text = description,
            style = AppTheme.type.bodySmall,
            color = colors.textSecondary,
        )

        when (status) {
            ListenerConnectionStatus.CONNECTED -> {
                AppButton(
                    text = stringResource(R.string.settings_action_manage_permission),
                    onClick = onOpenPermissionInfo,
                    variant = AppButtonVariant.Secondary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            ListenerConnectionStatus.PERMISSION_DENIED -> {
                AppButton(
                    text = stringResource(R.string.settings_action_enable_permission),
                    onClick = onOpenPermissionInfo,
                    variant = AppButtonVariant.Primary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.space8),
                ) {
                    AppButton(
                        text = stringResource(R.string.settings_action_rebind),
                        onClick = onRequestRebind,
                        variant = AppButtonVariant.Primary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AppButton(
                        text = stringResource(R.string.settings_action_fix_permission),
                        onClick = onOpenPermissionInfo,
                        variant = AppButtonVariant.Secondary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ListenerStatusBadge(status: ListenerConnectionStatus) {
    when (status) {
        ListenerConnectionStatus.CONNECTED -> {
            BadgeStatus(status = StatusBadgeType.Aktif)
        }
        ListenerConnectionStatus.PERMISSION_DENIED -> {
            BadgeStatus(
                status = StatusBadgeType.Nonaktif,
                useErrorTone = true,
            )
        }
        ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED -> {
            BadgeStatus(
                status = StatusBadgeType.Nonaktif,
                labelOverride = stringResource(R.string.settings_listener_status_disconnected),
                useWarningTone = true,
            )
        }
    }
}

@Composable
private fun PrivacySummaryCard() {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius16)
            .background(colors.brandPrimaryContainer)
            .padding(Spacing.space12),
        verticalArrangement = Arrangement.spacedBy(Spacing.space4),
    ) {
        Text(
            text = stringResource(R.string.settings_privacy_title),
            style = AppTheme.type.label,
            color = colors.brandOnPrimaryContainer,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.settings_privacy_body),
            style = AppTheme.type.bodySmall,
            color = colors.brandOnPrimaryContainer,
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
    val colors = AppTheme.colors
    val countText = stringResource(R.string.settings_sources_selected_count, enabledCount)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        if (isLargeFont) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = stringResource(R.string.settings_sources_title),
                    style = AppTheme.type.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = countText,
                    style = AppTheme.type.label,
                    color = colors.textSecondary,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_sources_title),
                    style = AppTheme.type.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = Spacing.space12)
                        .semantics { heading() },
                )
                Text(
                    text = countText,
                    style = AppTheme.type.label,
                    color = colors.textSecondary,
                )
            }
        }

        SearchAppField(
            query = searchQuery,
            onQueryChanged = onSearchQueryChanged,
        )

        if (toggleError != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapes.radius16)
                    .background(colors.stateExpenseTint)
                    .padding(Spacing.space12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_alert),
                    contentDescription = stringResource(R.string.cd_settings_toggle_error),
                    modifier = Modifier.size(20.dp),
                    tint = colors.stateExpense,
                )
                Text(
                    text = toggleError,
                    style = AppTheme.type.bodySmall,
                    color = colors.stateExpense,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SearchAppField(
    query: String,
    onQueryChanged: (String) -> Unit,
) {
    val colors = AppTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor = if (isFocused) colors.brandForest else colors.borderSubtle
    val borderWidth = if (isFocused) 1.5.dp else 1.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Spacing.space48)
            .clip(AppShapes.radius16)
            .background(colors.bgSurface)
            .border(borderWidth, borderColor, AppShapes.radius16)
            .padding(
                start = Spacing.space12,
                end = if (query.isNotEmpty()) Spacing.space4 else Spacing.space12,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.space8),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_search),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colors.textSecondary,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = Spacing.space12),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.settings_search_placeholder),
                    style = AppTheme.type.bodySmall,
                    color = colors.textSecondary,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChanged,
                singleLine = true,
                textStyle = AppTheme.type.bodySmall.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.brandForest),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                interactionSource = interactionSource,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChanged("") },
                modifier = Modifier.defaultMinSize(minWidth = Spacing.space48, minHeight = Spacing.space48),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.settings_search_clear),
                    modifier = Modifier.size(20.dp),
                    tint = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun SourcesLoadingCard() {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapes.radius16)
                .background(colors.bgSurface)
                .border(1.dp, colors.borderSubtle, AppShapes.radius16)
                .clearAndSetSemantics {},
        ) {
            SkeletonSourceRow(titleWidth = 132.dp, metaWidth = 184.dp, showDivider = true)
            SkeletonSourceRow(titleWidth = 148.dp, metaWidth = 196.dp, showDivider = true)
            SkeletonSourceRow(titleWidth = 116.dp, metaWidth = 168.dp, showDivider = false)
        }
        Text(
            text = stringResource(R.string.settings_sources_loading),
            style = AppTheme.type.label,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SkeletonSourceRow(
    titleWidth: Dp,
    metaWidth: Dp,
    showDivider: Boolean,
) {
    val colors = AppTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = Spacing.space16, vertical = Spacing.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space8),
            ) {
                Box(
                    modifier = Modifier
                        .width(titleWidth)
                        .height(16.dp)
                        .clip(AppShapes.radius8)
                        .background(colors.bgSubtle),
                )
                Box(
                    modifier = Modifier
                        .width(metaWidth)
                        .height(12.dp)
                        .clip(AppShapes.radius8)
                        .background(colors.bgSubtle),
                )
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(AppShapes.radius8)
                    .background(colors.bgSubtle),
            )
        }
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
        }
    }
}

@Composable
private fun SourcesErrorCard(
    message: String,
    onRetry: () -> Unit,
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius16)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius16)
            .padding(Spacing.space16),
        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.space12),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(AppShapes.radius12)
                    .background(colors.stateExpenseTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_alert),
                    contentDescription = stringResource(R.string.cd_settings_error_alert),
                    modifier = Modifier.size(20.dp),
                    tint = colors.stateExpense,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.space4),
            ) {
                Text(
                    text = message,
                    style = AppTheme.type.bodyLarge,
                    color = colors.textPrimary,
                )
                Text(
                    text = stringResource(R.string.settings_sources_error_sublabel),
                    style = AppTheme.type.label,
                    color = colors.textSecondary,
                )
            }
        }
        Text(
            text = stringResource(R.string.settings_sources_error_desc),
            style = AppTheme.type.bodySmall,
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

@Composable
private fun SourcesEmptyCard(
    hasQuery: Boolean,
    onClearSearch: () -> Unit,
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius16)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius16)
            .padding(Spacing.space16),
        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
    ) {
        Text(
            text = stringResource(
                if (hasQuery) R.string.settings_sources_empty_search else R.string.settings_sources_empty_no_apps,
            ),
            style = AppTheme.type.bodySmall,
            color = colors.textSecondary,
        )
        if (hasQuery) {
            AppButton(
                text = stringResource(R.string.settings_search_clear),
                onClick = onClearSearch,
                variant = AppButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun Modifier.sourceGroupBorder(
    isFirst: Boolean,
    isLast: Boolean,
    borderColor: Color,
    radius: Dp,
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
                drawLine(borderColor, Offset(half, 0f), Offset(half, h), strokeWidth = strokePx)
                drawLine(borderColor, Offset(w - half, 0f), Offset(w - half, h), strokeWidth = strokePx)
            }
        }
    }
}

private val PreviewSourceApps = listOf(
    NotificationSourceApp(packageName = "com.bca", label = "BCA mobile", isEnabled = true),
    NotificationSourceApp(packageName = "id.bmri.livin", label = "Livin' by Mandiri", isEnabled = true),
    NotificationSourceApp(packageName = "com.gojek.gopay", label = "GoPay", isEnabled = true),
    NotificationSourceApp(packageName = "com.shopee.id", label = "ShopeePay", isEnabled = false),
)

private class SettingsPreviewProvider : PreviewParameterProvider<SettingsUiState> {
    override val values = sequenceOf(
        SettingsUiState(
            listenerStatus = ListenerConnectionStatus.CONNECTED,
            enabledCount = 3,
            sources = SourcesContentState.Ready(PreviewSourceApps),
        ),
        SettingsUiState(
            listenerStatus = ListenerConnectionStatus.PERMISSION_DENIED,
            enabledCount = 0,
            sources = SourcesContentState.Ready(
                PreviewSourceApps.take(2).map { it.copy(isEnabled = false) },
            ),
        ),
        SettingsUiState(
            listenerStatus = ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED,
            enabledCount = 2,
            sources = SourcesContentState.Ready(PreviewSourceApps.take(2)),
        ),
        SettingsUiState(
            listenerStatus = ListenerConnectionStatus.CONNECTED,
            enabledCount = 0,
            sources = SourcesContentState.Loading,
        ),
        SettingsUiState(
            listenerStatus = ListenerConnectionStatus.CONNECTED,
            enabledCount = 0,
            sources = SourcesContentState.Error("Gagal memuat daftar aplikasi terpasang."),
        ),
    )
}

@Preview(name = "Settings Light", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(name = "Settings Dark", showBackground = true, widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Settings 1.3x", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Composable
private fun SettingsScreenPreview(
    @PreviewParameter(SettingsPreviewProvider::class) state: SettingsUiState,
) {
    PengeluarankuTheme {
        SettingsScreen(
            uiState = state,
            onSearchQueryChanged = {},
            onToggleSource = { _, _ -> },
            onRetryLoadApps = {},
            onRequestRebind = {},
            onOpenPermissionInfo = {},
            onBack = {},
        )
    }
}
