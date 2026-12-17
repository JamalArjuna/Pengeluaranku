package id.jamalarjuna.pengeluaranku.domain.repository

import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import kotlinx.coroutines.flow.Flow

interface NotificationListenerMonitor {
    fun observeStatus(): Flow<ListenerConnectionStatus>

    fun refreshStatus()

    fun requestRebind()
}
