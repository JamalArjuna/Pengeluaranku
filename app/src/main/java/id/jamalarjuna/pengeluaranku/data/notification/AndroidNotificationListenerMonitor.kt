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
class AndroidNotificationListenerMonitor internal constructor(
    private val permissionChecker: () -> Boolean,
    private val rebindRequester: () -> Unit,
) : NotificationListenerMonitor {

    @Inject
    constructor(@ApplicationContext context: Context) : this(
        permissionChecker = {
            NotificationManagerCompat.getEnabledListenerPackages(context)
                .contains(context.packageName)
        },
        rebindRequester = {
            runCatching {
                NotificationListenerService.requestRebind(
                    ComponentName(context, CatatinNotificationListenerService::class.java),
                )
            }
        },
    )

    private val isPermissionGranted = MutableStateFlow(permissionChecker())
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
        isPermissionGranted.value = permissionChecker()
    }

    override fun requestRebind() {
        val granted = permissionChecker()
        isPermissionGranted.value = granted
        if (!granted) return
        rebindRequester()
    }

    internal fun onServiceConnected() {
        isPermissionGranted.value = permissionChecker()
        isServiceConnected.value = true
    }

    internal fun onServiceDisconnected() {
        isPermissionGranted.value = permissionChecker()
        isServiceConnected.value = false
    }
}
