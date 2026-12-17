package id.jamalarjuna.pengeluaranku.data.notification

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import dagger.hilt.android.AndroidEntryPoint
import id.jamalarjuna.pengeluaranku.domain.model.IncomingNotification
import id.jamalarjuna.pengeluaranku.domain.repository.NotificationSourceRepository
import id.jamalarjuna.pengeluaranku.domain.usecase.ProcessNotificationUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CatatinNotificationListenerService : NotificationListenerService() {

    @Inject
    lateinit var sourceRepository: NotificationSourceRepository

    @Inject
    lateinit var processNotificationUseCase: ProcessNotificationUseCase

    @Inject
    lateinit var listenerMonitor: AndroidNotificationListenerMonitor

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        listenerMonitor.onServiceConnected()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        listenerMonitor.onServiceDisconnected()
        listenerMonitor.requestRebind()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val statusBarNotification = sbn ?: return
        val packageName = statusBarNotification.packageName ?: return
        if (packageName == applicationContext.packageName) return

        if (!sourceRepository.isPackageEnabled(packageName)) return

        val notification = statusBarNotification.notification ?: return
        if (statusBarNotification.isOngoing ||
            (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0
        ) {
            return
        }
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val body = bigText.takeIf { it.isNotBlank() } ?: text
        if (title.isBlank() && body.isBlank()) return

        val key = statusBarNotification.key?.takeIf { it.isNotBlank() }
            ?: "$packageName|${statusBarNotification.id}|${statusBarNotification.tag.orEmpty()}"
        val occurredAt = statusBarNotification.postTime.takeIf { it > 0L }
            ?: System.currentTimeMillis()

        val incoming = IncomingNotification(
            packageName = packageName,
            notificationKey = key,
            title = title,
            body = body,
            occurredAtMillis = occurredAt,
        )

        serviceScope.launch {
            runCatching {
                processNotificationUseCase(incoming)
            }
        }
    }

    override fun onDestroy() {
        listenerMonitor.onServiceDisconnected()
        serviceScope.cancel()
        super.onDestroy()
    }
}
