package id.jamalarjuna.pengeluaranku.data.notification

import android.content.ComponentName
import android.content.Context
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationListenerMonitor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidNotificationListenerMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) : NotificationListenerMonitor {

    private val isPermissionGranted = MutableStateFlow(checkPermissionGranted())
    private val isServiceConnected = MutableStateFlow(false)

    override fun observeStatus(): Flow<ListenerConnectionStatus> =
        combine(isPermissionGranted, isServiceConnected) { granted, connected ->
            when {
                !granted -> ListenerConnectionStatus.PERMISSION_DENIED
                connected -> ListenerConnectionStatus.CONNECTED
                else -> ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED
            }
        }

    override fun refreshStatus() {
        val granted = checkPermissionGranted()
        isPermissionGranted.value = granted
        if (!granted) {
            isServiceConnected.value = false
        }
    }

    override fun requestRebind() {
        val granted = checkPermissionGranted()
        isPermissionGranted.value = granted
        if (!granted) {
            isServiceConnected.value = false
            return
        }
        runCatching {
            NotificationListenerService.requestRebind(
                ComponentName(context, CatatinNotificationListenerService::class.java),
            )
        }
    }

    internal fun onServiceConnected() {
        isPermissionGranted.value = checkPermissionGranted()
        isServiceConnected.value = true
    }

    internal fun onServiceDisconnected() {
        isPermissionGranted.value = checkPermissionGranted()
        isServiceConnected.value = false
    }

    private fun checkPermissionGranted(): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
}
