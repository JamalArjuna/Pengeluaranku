package id.jamalarjuna.pengeluaranku.domain.model

data class NotificationSourceApp(
    val packageName: String,
    val label: String,
    val isEnabled: Boolean,
    val hasDedicatedParser: Boolean = false,
    val isDebugOnly: Boolean = false,
)

enum class ListenerConnectionStatus {
    PERMISSION_DENIED,
    PERMISSION_GRANTED_DISCONNECTED,
    CONNECTED,
}

data class IncomingNotification(
    val packageName: String,
    val notificationKey: String,
    val title: String,
    val body: String,
    val occurredAtMillis: Long,
)

enum class NotificationProcessResult {
    IGNORED_UNSELECTED_SOURCE,
    IGNORED_NOT_TRANSACTION,
    IGNORED_REPOST,
    SAVED_PENDING,
    SAVED_CONFIRMED,
}
