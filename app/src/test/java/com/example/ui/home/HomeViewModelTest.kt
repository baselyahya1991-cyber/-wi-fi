package com.example.ui.home

import com.example.data.AppError
import com.example.data.DetectionSource
import com.example.data.PortalDetectionResult
import com.example.data.WifiConnectionState
import com.example.network.NetworkMonitor
import com.example.network.ScannedWifiNetwork
import com.example.network.SpeedMeasurement
import com.example.network.SpeedMonitor
import com.example.network.WifiScanOutcome
import com.example.network.WifiScanner
import com.example.utils.AppPreferences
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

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
    fun `clicking open login when wifi disconnected emits WifiDisconnected error`() = runTest {
        val monitor = FakeNetworkMonitor(WifiConnectionState.Disconnected)
        val vm = HomeViewModel(monitor)
        advanceUntilIdle()

        vm.onOpenLoginPageClicked()
        advanceUntilIdle()

        assertEquals(AppError.WifiDisconnected, vm.uiState.value.activeError)
        assertEquals(PortalDetectionResult.WifiDisconnected, vm.uiState.value.detectionResult)
    }

    @Test
    fun `wifi connected without captive portal shows AlreadyOnline on detect`() = runTest {
        val monitor = FakeNetworkMonitor(
            initialWifi = WifiConnectionState.Connected(ssid = "OfficeWifi", isValidated = true),
            detectionResult = PortalDetectionResult.AlreadyOnline,
        )
        val vm = HomeViewModel(monitor)
        advanceUntilIdle()

        vm.onDetectNetworkPageClicked()
        advanceUntilIdle()

        assertEquals(PortalDetectionResult.AlreadyOnline, vm.uiState.value.detectionResult)
    }

    @Test
    fun `captive portal detected emits OpenPortalUrl event and persists last portal url`() = runTest {
        val portalUrl = "http://10.0.0.1/login"
        val prefs = FakeAppPreferences()
        val monitor = FakeNetworkMonitor(
            initialWifi = WifiConnectionState.Connected(
                ssid = "NewVision",
                hasCaptivePortalCapability = true,
            ),
            detectionResult = PortalDetectionResult.PortalFound(
                url = portalUrl,
                source = DetectionSource.HTTP_REDIRECT_PROBE,
            ),
        )
        val vm = HomeViewModel(networkMonitor = monitor, appPreferences = prefs)
        val events = mutableListOf<HomeEvent>()
        val job = launch { vm.events.collect { events.add(it) } }
        advanceUntilIdle()

        vm.onOpenLoginPageClicked()
        advanceUntilIdle()

        assertEquals(1, events.size)
        assertEquals(HomeEvent.OpenPortalUrl(portalUrl), events.first())
        assertEquals(portalUrl, prefs.getLastPortalUrl())
        assertEquals(portalUrl, vm.uiState.value.lastSavedPortalUrl)
        job.cancel()
    }

    @Test
    fun `clicking open login after authentication still reopens preserved portal url`() = runTest {
        val portalUrl = "http://10.0.0.1/login"
        val prefs = FakeAppPreferences(initialLastPortalUrl = portalUrl)
        val monitor = FakeNetworkMonitor(
            initialWifi = WifiConnectionState.Connected(ssid = "NewVision", isValidated = true),
            detectionResult = PortalDetectionResult.AlreadyOnline,
        )
        val vm = HomeViewModel(networkMonitor = monitor, appPreferences = prefs)
        val events = mutableListOf<HomeEvent>()
        val job = launch { vm.events.collect { events.add(it) } }
        advanceUntilIdle()

        vm.onOpenLoginPageClicked()
        advanceUntilIdle()

        assertEquals(1, events.size)
        assertEquals(HomeEvent.OpenPortalUrl(portalUrl), events.first())
        assertEquals(portalUrl, prefs.getLastPortalUrl())
        job.cancel()
    }

    @Test
    fun `refresh networks updates scan outcome without disturbing wifi state or portal url`() = runTest {
        val portalUrl = "http://192.168.1.1/login"
        val prefs = FakeAppPreferences(initialLastPortalUrl = portalUrl)
        val monitor = FakeNetworkMonitor(
            initialWifi = WifiConnectionState.Connected(ssid = "NewVision", isValidated = true),
        )
        val scanner = FakeWifiScanner(
            outcome = WifiScanOutcome.Success(
                networks = listOf(
                    ScannedWifiNetwork("NewVision", "aa:bb:cc", -52, 4, isConnected = true, isSecured = false),
                    ScannedWifiNetwork("SkyNet", "dd:ee:ff", -68, 3, isConnected = false, isSecured = true),
                ),
            ),
        )
        val vm = HomeViewModel(
            networkMonitor = monitor,
            wifiScanner = scanner,
            appPreferences = prefs,
        )
        advanceUntilIdle()

        vm.onRefreshNetworksClicked()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.showAvailableNetworks)
        assertTrue(vm.uiState.value.wifiScanOutcome is WifiScanOutcome.Success)
        assertEquals(2, (vm.uiState.value.wifiScanOutcome as WifiScanOutcome.Success).networks.size)
        assertEquals("NewVision", (vm.uiState.value.wifiState as WifiConnectionState.Connected).ssid)
        assertEquals(portalUrl, vm.uiState.value.lastSavedPortalUrl)
    }

    @Test
    fun `welcome dialog preference persists only when dontShowAgain is checked`() = runTest {
        val prefs = FakeAppPreferences(initialWelcomeDismissed = false)
        val monitor = FakeNetworkMonitor(WifiConnectionState.Disconnected)
        val vm = HomeViewModel(networkMonitor = monitor, appPreferences = prefs)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.showWelcomeDialog)

        vm.onConfirmWelcomeDialog(dontShowAgain = false)
        assertFalse(vm.uiState.value.showWelcomeDialog)
        assertFalse(prefs.isWelcomeDialogDismissed())

        vm.onShowWelcomeDialogRequested()
        assertTrue(vm.uiState.value.showWelcomeDialog)

        vm.onConfirmWelcomeDialog(dontShowAgain = true)
        assertFalse(vm.uiState.value.showWelcomeDialog)
        assertTrue(prefs.isWelcomeDialogDismissed())
    }

    @Test
    fun `speed monitor updates throughput state accurately`() = runTest {
        val monitor = FakeNetworkMonitor(WifiConnectionState.Connected(ssid = "NewVision"))
        val speedMonitor = FakeSpeedMonitor()
        val vm = HomeViewModel(networkMonitor = monitor, speedMonitor = speedMonitor)
        advanceUntilIdle()

        speedMonitor.flow.value = SpeedMeasurement.Active(
            downloadBitsPerSec = 4_500_000L,
            uploadBitsPerSec = 950_000L,
        )
        advanceUntilIdle()

        val active = vm.uiState.value.speedMeasurement as SpeedMeasurement.Active
        assertEquals(4_500_000L, active.downloadBitsPerSec)
        assertEquals(950_000L, active.uploadBitsPerSec)
    }

    @Test
    fun `network changes while app is open update uiState reactively`() = runTest {
        val monitor = FakeNetworkMonitor(WifiConnectionState.Disconnected)
        val vm = HomeViewModel(monitor)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.wifiState is WifiConnectionState.Disconnected)

        monitor.wifiFlow.value = WifiConnectionState.Connected(ssid = "SkyNet")
        advanceUntilIdle()
        val connected = vm.uiState.value.wifiState as WifiConnectionState.Connected
        assertEquals("SkyNet", connected.ssid)

        monitor.wifiFlow.value = WifiConnectionState.Disconnected
        advanceUntilIdle()
        assertTrue(vm.uiState.value.wifiState is WifiConnectionState.Disconnected)
        assertEquals(PortalDetectionResult.WifiDisconnected, vm.uiState.value.detectionResult)
    }

    private class FakeNetworkMonitor(
        initialWifi: WifiConnectionState,
        private val detectionResult: PortalDetectionResult = PortalDetectionResult.AlreadyOnline,
    ) : NetworkMonitor {
        val wifiFlow = MutableStateFlow(initialWifi)

        override fun observeWifiState(): Flow<WifiConnectionState> = wifiFlow

        override suspend fun detectCaptivePortal(): PortalDetectionResult = detectionResult

        override fun bindProcessToWifi(bind: Boolean): Boolean = true
    }

    private class FakeSpeedMonitor : SpeedMonitor {
        val flow = MutableStateFlow<SpeedMeasurement>(SpeedMeasurement.Active(0L, 0L))
        override fun observeThroughput(intervalMs: Long): Flow<SpeedMeasurement> = flow
    }

    private class FakeWifiScanner(
        private val outcome: WifiScanOutcome,
    ) : WifiScanner {
        override fun hasScanPermission(): Boolean = true
        override suspend fun refreshNetworks(connectedSsid: String?): WifiScanOutcome = outcome
    }

    private class FakeAppPreferences(
        initialLastPortalUrl: String? = null,
        initialWelcomeDismissed: Boolean = false,
    ) : AppPreferences {
        private var lastPortalUrl = initialLastPortalUrl
        private var welcomeDismissed = initialWelcomeDismissed

        override fun getLastPortalUrl(): String? = lastPortalUrl
        override fun saveLastPortalUrl(url: String) {
            lastPortalUrl = url
        }

        override fun isWelcomeDialogDismissed(): Boolean = welcomeDismissed
        override fun setWelcomeDialogDismissed(dismissed: Boolean) {
            welcomeDismissed = dismissed
        }
    }
}
