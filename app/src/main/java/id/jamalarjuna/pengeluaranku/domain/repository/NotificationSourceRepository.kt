package id.jamalarjuna.pengeluaranku.domain.repository

import id.jamalarjuna.pengeluaranku.domain.model.NotificationSourceApp
import kotlinx.coroutines.flow.Flow

interface NotificationSourceRepository {
    fun observeEnabledPackages(): Flow<Set<String>>

    fun isPackageEnabled(packageName: String): Boolean

    suspend fun setPackageEnabled(packageName: String, enabled: Boolean)

    suspend fun getInstalledApps(): List<NotificationSourceApp>

    companion object {
        const val DEBUG_SHELL_PACKAGE = "com.android.shell"
    }
}
