package com.example.ui.manual

import com.example.data.AppError
import com.example.data.SaveNetworkOutcome
import com.example.data.SavedNetwork
import com.example.data.SavedNetworksRepository
import com.example.data.WifiConnectionState
import com.example.network.NetworkMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ManualPortalViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `invalid url displays InvalidPortalAddress error without modifying input`() = runTest {
        val vm = ManualPortalViewModel(FakeRepo(), FakeConnectedMonitor())
        advanceUntilIdle()

        vm.onUrlChanged("192.168.1.1")
        vm.onOpenPortalClicked()
        advanceUntilIdle()

        assertEquals("192.168.1.1", vm.uiState.value.urlInput)
        assertEquals(AppError.InvalidPortalAddress, vm.uiState.value.error)
    }

    @Test
    fun `valid url emits OpenPortalUrl event when wifi connected`() = runTest {
        val vm = ManualPortalViewModel(FakeRepo(), FakeConnectedMonitor())
        val events = mutableListOf<ManualPortalEvent>()
        val job = launch { vm.events.collect { events.add(it) } }
        advanceUntilIdle()

        vm.onUrlChanged("http://10.0.0.1")
        vm.onNetworkNameChanged("TestNet")
        vm.onOpenPortalClicked()
        advanceUntilIdle()

        assertEquals(1, events.size)
        assertEquals(ManualPortalEvent.OpenPortalUrl("http://10.0.0.1", "TestNet"), events.first())
        job.cancel()
    }

    @Test
    fun `saving valid manual url with network name succeeds`() = runTest {
        val vm = ManualPortalViewModel(FakeRepo(), FakeConnectedMonitor())
        advanceUntilIdle()

        vm.onUrlChanged("https://portal.example.com/login")
        vm.onNetworkNameChanged("My Hotspot")
        vm.onSaveNetworkClicked()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.savedSuccessfully)
    }

    private class FakeConnectedMonitor : NetworkMonitor {
        override fun observeWifiState(): Flow<WifiConnectionState> =
            MutableStateFlow(WifiConnectionState.Connected(ssid = "Test"))

        override suspend fun detectCaptivePortal() = com.example.data.PortalDetectionResult.Idle
        override fun bindProcessToWifi(bind: Boolean): Boolean = true
    }

    private class FakeRepo : SavedNetworksRepository {
        override fun observeNetworks(query: String): Flow<List<SavedNetwork>> =
            MutableStateFlow(emptyList())

        override suspend fun ensurePresetsSeeded() {}
        override suspend fun addNetwork(name: String, portalUrl: String) =
            SaveNetworkOutcome.Success(1L)

        override suspend fun updateNetwork(id: Long, name: String, portalUrl: String) =
            SaveNetworkOutcome.Success(id)

        override suspend fun deleteNetwork(id: Long) {}
    }
}
