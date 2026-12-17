package id.jamalarjuna.pengeluaranku.data.notification

import id.jamalarjuna.pengeluaranku.domain.model.ListenerConnectionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidNotificationListenerMonitorTest {

    @Test
    fun refreshStatus_preservesBoundStateWhenPermissionBrieflyRevokedAndRegranted() = runBlocking {
        var permissionGranted = true
        var rebindCount = 0
        val monitor = AndroidNotificationListenerMonitor(
            permissionChecker = { permissionGranted },
            rebindRequester = { rebindCount++ },
        )

        assertEquals(ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED, monitor.observeStatus().first())

        monitor.onServiceConnected()
        assertEquals(ListenerConnectionStatus.CONNECTED, monitor.observeStatus().first())

        // Android keeps the service bound when permission is revoked briefly and refreshStatus runs.
        permissionGranted = false
        monitor.refreshStatus()
        assertEquals(ListenerConnectionStatus.PERMISSION_DENIED, monitor.observeStatus().first())

        // When re-granted while still bound, Android does not fire onListenerConnected again.
        permissionGranted = true
        monitor.refreshStatus()
        assertEquals(ListenerConnectionStatus.CONNECTED, monitor.observeStatus().first())

        // Explicit disconnect clears the connected state and requestRebind triggers rebind.
        monitor.onServiceDisconnected()
        assertEquals(ListenerConnectionStatus.PERMISSION_GRANTED_DISCONNECTED, monitor.observeStatus().first())
        monitor.requestRebind()
        assertEquals(1, rebindCount)

        // requestRebind does not fire when permission is denied.
        permissionGranted = false
        monitor.requestRebind()
        assertEquals(1, rebindCount)
        assertFalse(monitor.observeStatus().first() == ListenerConnectionStatus.CONNECTED)
        assertTrue(monitor.observeStatus().first() == ListenerConnectionStatus.PERMISSION_DENIED)
    }
}
