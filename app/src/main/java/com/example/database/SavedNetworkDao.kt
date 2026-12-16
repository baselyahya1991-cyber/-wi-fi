package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedNetworkDao {

    @Query("SELECT * FROM saved_networks ORDER BY is_preset DESC, updated_at DESC, id ASC")
    fun observeAll(): Flow<List<SavedNetworkEntity>>

    @Query(
        "SELECT * FROM saved_networks WHERE name LIKE '%' || :query || '%' OR portal_url LIKE '%' || :query || '%' ORDER BY is_preset DESC, updated_at DESC, id ASC",
    )
    fun search(query: String): Flow<List<SavedNetworkEntity>>

    @Query("SELECT * FROM saved_networks")
    suspend fun getAllSnapshot(): List<SavedNetworkEntity>

    @Query("SELECT * FROM saved_networks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SavedNetworkEntity?

    @Query("SELECT * FROM saved_networks WHERE preset_key = :presetKey LIMIT 1")
    suspend fun getByPresetKey(presetKey: String): SavedNetworkEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: SavedNetworkEntity): Long

    @Update
    suspend fun update(entity: SavedNetworkEntity)

    @Query("DELETE FROM saved_networks WHERE id = :id")
    suspend fun deleteById(id: Long)
}
