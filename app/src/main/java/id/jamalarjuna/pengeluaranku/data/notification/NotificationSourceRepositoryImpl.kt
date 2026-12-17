package id.jamalarjuna.pengeluaranku.data.notification

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class NotificationSourceRepositoryImpl internal constructor(
    private val prefs: SharedPreferences,
    private val installedAppsProvider: suspend () -> List<Pair<String, String>>,
    private val dedicatedPackages: Set<String>,
    private val isDebugBuild: Boolean,
) : NotificationSourceRepository {

    @Inject
    constructor(
        @ApplicationContext context: Context,
        @Named("isDebugBuild") isDebugBuild: Boolean,
    ) : this(
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
        installedAppsProvider = { queryLauncherApps(context) },
        dedicatedPackages = emptySet(),
        isDebugBuild = isDebugBuild,
    )

    private val enabledPackages = MutableStateFlow(loadInitialEnabledPackages())

    override fun observeEnabledPackages(): Flow<Set<String>> = enabledPackages.asStateFlow()

    override fun isPackageEnabled(packageName: String): Boolean {
        if (packageName == NotificationSourceRepository.DEBUG_SHELL_PACKAGE && !isDebugBuild) {
            return false
        }
        return packageName in enabledPackages.value
    }

    override suspend fun setPackageEnabled(packageName: String, enabled: Boolean) {
        if (packageName == NotificationSourceRepository.DEBUG_SHELL_PACKAGE && !isDebugBuild) {
            return
        }
        val updated = enabledPackages.value.toMutableSet().apply {
            if (enabled) add(packageName) else remove(packageName)
        }.toSet()
        enabledPackages.value = updated
        // Always pass a fresh HashSet copy so SharedPreferences never aliases in-memory state.
        prefs.edit().putStringSet(KEY_ENABLED_PACKAGES, HashSet(updated)).apply()
    }

    override suspend fun getInstalledApps(): List<NotificationSourceApp> {
        val currentEnabled = enabledPackages.value
        val launcherApps = installedAppsProvider()
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }

        val result = mutableListOf<NotificationSourceApp>()
        val seenPackages = mutableSetOf<String>()

        if (isDebugBuild) {
            seenPackages += NotificationSourceRepository.DEBUG_SHELL_PACKAGE
            result += NotificationSourceApp(
                packageName = NotificationSourceRepository.DEBUG_SHELL_PACKAGE,
                label = "Shell (uji debug)",
                isEnabled = NotificationSourceRepository.DEBUG_SHELL_PACKAGE in currentEnabled,
                hasDedicatedParser = false,
                isDebugOnly = true,
            )
        }

        for ((pkg, label) in launcherApps) {
            if (!seenPackages.add(pkg)) continue
            result += NotificationSourceApp(
                packageName = pkg,
                label = label,
                isEnabled = pkg in currentEnabled,
                hasDedicatedParser = pkg in dedicatedPackages,
                isDebugOnly = false,
            )
        }

        // Keep any previously enabled package visible so the user can uncheck it.
        for (pkg in currentEnabled.sorted()) {
            if (pkg == NotificationSourceRepository.DEBUG_SHELL_PACKAGE && !isDebugBuild) continue
            if (!seenPackages.add(pkg)) continue
            result += NotificationSourceApp(
                packageName = pkg,
                label = pkg,
                isEnabled = true,
                hasDedicatedParser = pkg in dedicatedPackages,
                isDebugOnly = false,
            )
        }

        return result
    }

    private fun loadInitialEnabledPackages(): Set<String> {
        val stored = prefs.getStringSet(KEY_ENABLED_PACKAGES, emptySet())?.toSet().orEmpty()
        return if (isDebugBuild) {
            stored
        } else {
            stored - NotificationSourceRepository.DEBUG_SHELL_PACKAGE
        }
    }

    private companion object {
        const val PREFS_NAME = "catatin_notification_sources"
        const val KEY_ENABLED_PACKAGES = "enabled_packages"

        suspend fun queryLauncherApps(context: Context): List<Pair<String, String>> =
            withContext(Dispatchers.IO) {
                val pm = context.packageManager
                val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                val resolved = pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(0L),
                )
                resolved.mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    val label = info.loadLabel(pm).toString().trim().ifEmpty { null } ?: pkg
                    pkg to label
                }
            }
    }
}
