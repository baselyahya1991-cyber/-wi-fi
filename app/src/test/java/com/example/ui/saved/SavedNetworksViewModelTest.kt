package com.example.ui.saved

import com.example.data.AppError
import com.example.data.PortalDetectionResult
import com.example.data.SaveNetworkOutcome
import com.example.data.SavedNetwork
import com.example.data.SavedNetworksRepository
import com.example.data.WifiConnectionState
import com.example.network.NetworkMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedNetworksViewModelTest {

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
    fun `selecting preset without portal url shows PortalAddressMissing error`() = runTest {
        val repo = InMemoryRepo(
            listOf(SavedNetwork(id = 1L, name = "NewVision (نيوفيجن)", portalUrl = "", isPreset = true)),
        )
        val vm = SavedNetworksViewModel(repo, FakeWifiMonitor(connected = true))
        advanceUntilIdle()

        vm.onSelectNetworkToOpen(vm.uiState.value.networks.first())
        advanceUntilIdle()

        assertEquals(
            AppError.PortalAddressMissing("NewVision (نيوفيجن)"),
            vm.uiState.value.activeError,
        )
    }

    @Test
    fun `selecting network with valid url when wifi connected emits OpenPortal event`() = runTest {
        val repo = InMemoryRepo(
            listOf(SavedNetwork(id = 2L, name = "Sky Net (سكاي نت)", portalUrl = "http://10.0.0.1/login")),
        )
        val vm = SavedNetworksViewModel(repo, FakeWifiMonitor(connected = true))
        val events = mutableListOf<SavedNetworksEvent>()
        val job = launch { vm.events.collect { events.add(it) } }
        advanceUntilIdle()

        vm.onSelectNetworkToOpen(vm.uiState.value.networks.first())
        advanceUntilIdle()

        assertEquals(
            listOf(SavedNetworksEvent.OpenPortal("http://10.0.0.1/login", "Sky Net (سكاي نت)")),
            events,
        )
        job.cancel()
    }

    @Test
    fun `deleting network requires confirmation and removes it`() = runTest {
        val target = SavedNetwork(id = 3L, name = "Bin Saleh (بن صالح)", portalUrl = "")
        val repo = InMemoryRepo(listOf(target))
        val vm = SavedNetworksViewModel(repo, FakeWifiMonitor(connected = true))
        advanceUntilIdle()

        vm.onRequestDelete(target)
        assertEquals(target, vm.uiState.value.networkPendingDelete)

        vm.onConfirmDelete()
        advanceUntilIdle()

        assertNull(vm.uiState.value.networkPendingDelete)
        assertEquals(0, vm.uiState.value.networks.size)
    }

    private class FakeWifiMonitor(connected: Boolean) : NetworkMonitor {
        private val flow = MutableStateFlow<WifiConnectionState>(
            if (connected) WifiConnectionState.Connected("Test") else WifiConnectionState.Disconnected,
        )
        override fun observeWifiState(): Flow<WifiConnectionState> = flow
        override suspend fun detectCaptivePortal() = PortalDetectionResult.Idle
        override fun bindProcessToWifi(bind: Boolean) = true
    }

    private class InMemoryRepo(initial: List<SavedNetwork>) : SavedNetworksRepository {
        private val items = MutableStateFlow(initial)
        override fun observeNetworks(query: String): Flow<List<SavedNetwork>> =
            items.map { list ->
                if (query.isBlank()) list else list.filter { it.name.contains(query, ignoreCase = true) }
            }

        override suspend fun ensurePresetsSeeded() {}
        override suspend fun addNetwork(name: String, portalUrl: String) =
            SaveNetworkOutcome.Success(10L)

        override suspend fun updateNetwork(id: Long, name: String, portalUrl: String) =
            SaveNetworkOutcome.Success(id)

        override suspend fun deleteNetwork(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }
    }
}
