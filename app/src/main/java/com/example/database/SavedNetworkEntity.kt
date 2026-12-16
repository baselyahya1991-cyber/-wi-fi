package com.example.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.SavedNetwork

@Entity(
    tableName = "saved_networks",
    indices = [
        Index(value = ["name"]),
        Index(value = ["preset_key"], unique = true),
    ],
)
data class SavedNetworkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    @ColumnInfo(name = "portal_url")
    val portalUrl: String,
    @ColumnInfo(name = "is_preset")
    val isPreset: Boolean = false,
    @ColumnInfo(name = "preset_key")
    val presetKey: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
) {
    fun toDomain(): SavedNetwork = SavedNetwork(
        id = id,
        name = name,
        portalUrl = portalUrl,
        isPreset = isPreset,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}
