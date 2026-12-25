package id.jamalarjuna.pengeluaranku.ui.settings

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.jamalarjuna.pengeluaranku.R
import id.jamalarjuna.pengeluaranku.ui.components.AppButton
import id.jamalarjuna.pengeluaranku.ui.components.AppButtonVariant
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarEffect
import id.jamalarjuna.pengeluaranku.ui.components.AppStatusBarStyle
import id.jamalarjuna.pengeluaranku.ui.components.SubScreenNavigationIcon
import id.jamalarjuna.pengeluaranku.ui.components.SubScreenTopBar
import id.jamalarjuna.pengeluaranku.ui.theme.AppShapes
import id.jamalarjuna.pengeluaranku.ui.theme.AppTheme
import id.jamalarjuna.pengeluaranku.ui.theme.PengeluarankuTheme
import id.jamalarjuna.pengeluaranku.ui.theme.Spacing

@Composable
fun NotificationPermissionInfoScreen(
    onOpenNotificationSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors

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
                title = stringResource(R.string.perm_info_title),
                navigationIcon = SubScreenNavigationIcon.Back,
                onNavigationClick = onBack,
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(
                            start = Spacing.space20,
                            end = Spacing.space20,
                            top = Spacing.space16,
                            bottom = Spacing.space24,
                        ),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Spacing.space12),
                    ) {
                        Text(
                            text = stringResource(R.string.perm_info_intro),
                            style = AppTheme.type.bodySmall,
                            color = colors.textPrimary,
                        )

                        PermissionInfoCard(
                            title = stringResource(R.string.perm_info_read_title),
                            body = stringResource(R.string.perm_info_read_body),
                        )

                        PermissionInfoCard(
                            title = stringResource(R.string.perm_info_storage_privacy_title),
                            body = stringResource(R.string.perm_info_storage_privacy_body),
                        )

                        PermissionWarningCard(
                            title = stringResource(R.string.perm_info_restricted_title),
                            body = stringResource(R.string.perm_info_restricted_body),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Spacing.space16),
                        verticalArrangement = Arrangement.spacedBy(Spacing.space8),
                    ) {
                        AppButton(
                            text = stringResource(R.string.perm_info_action_open_notification_settings),
                            onClick = onOpenNotificationSettings,
                            variant = AppButtonVariant.Primary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AppButton(
                            text = stringResource(R.string.perm_info_action_open_app_info),
                            onClick = onOpenAppInfo,
                            variant = AppButtonVariant.Secondary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionInfoCard(
    title: String,
    body: String,
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius16)
            .background(colors.bgSurface)
            .border(1.dp, colors.borderSubtle, AppShapes.radius16)
            .padding(Spacing.space16),
        verticalArrangement = Arrangement.spacedBy(Spacing.space4),
    ) {
        Text(
            text = title,
            style = AppTheme.type.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = body,
            style = AppTheme.type.bodySmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun PermissionWarningCard(
    title: String,
    body: String,
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AppShapes.radius16)
            .background(colors.stateWarningTint)
            .border(1.dp, colors.stateWarningBorder, AppShapes.radius16)
            .padding(Spacing.space12),
        verticalArrangement = Arrangement.spacedBy(Spacing.space4),
    ) {
        Text(
            text = title,
            style = AppTheme.type.label,
            color = colors.stateWarningDark,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = body,
            style = AppTheme.type.bodySmall,
            color = colors.stateWarningDark,
        )
    }
}

@Preview(name = "Permission Info Light", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(name = "Permission Info Dark", showBackground = true, widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Permission Info 1.3x", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Composable
private fun NotificationPermissionInfoScreenPreview() {
    PengeluarankuTheme {
        NotificationPermissionInfoScreen(
            onOpenNotificationSettings = {},
            onOpenAppInfo = {},
            onBack = {},
        )
    }
}
