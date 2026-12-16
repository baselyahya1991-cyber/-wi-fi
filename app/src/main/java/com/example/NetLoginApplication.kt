package com.example

import android.app.Application
import com.example.data.RoomSavedNetworksRepository
import com.example.data.SavedNetworksRepository
import com.example.database.NetLoginDatabase
import com.example.network.AndroidNetworkMonitor
import com.example.network.AndroidWifiScanner
import com.example.network.NetworkMonitor
import com.example.network.SpeedMonitor
import com.example.network.TrafficStatsSpeedMonitor
import com.example.network.WifiScanner
import com.example.utils.AppPreferences
import com.example.utils.SharedAppPreferences

/**
 * Simple manual dependency container to keep modules decoupled,
 * expandable, and straightforward to test without heavy DI overhead.
 */
class AppContainer(application: Application) {
    val database: NetLoginDatabase by lazy {
        NetLoginDatabase.create(application)
    }

    val savedNetworksRepository: SavedNetworksRepository by lazy {
        RoomSavedNetworksRepository(database.savedNetworkDao())
    }

    val networkMonitor: NetworkMonitor by lazy {
        AndroidNetworkMonitor(application)
    }

    val speedMonitor: SpeedMonitor by lazy {
        TrafficStatsSpeedMonitor()
    }

    val wifiScanner: WifiScanner by lazy {
        AndroidWifiScanner(application)
    }

    val appPreferences: AppPreferences by lazy {
        SharedAppPreferences(application)
    }
}

class NetLoginApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
