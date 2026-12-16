package com.example.data

import com.example.database.SavedNetworkDao
import com.example.database.SavedNetworkEntity
import com.example.portal.PortalUrlValidator
import com.example.portal.PortalValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed class SaveNetworkOutcome {
    data class Success(val id: Long) : SaveNetworkOutcome()
    data class Failure(val error: AppError) : SaveNetworkOutcome()
}

interface SavedNetworksRepository {
    fun observeNetworks(query: String = ""): Flow<List<SavedNetwork>>
    suspend fun ensurePresetsSeeded()
    suspend fun addNetwork(name: String, portalUrl: String): SaveNetworkOutcome
    suspend fun updateNetwork(id: Long, name: String, portalUrl: String): SaveNetworkOutcome
    suspend fun deleteNetwork(id: Long)
}

class RoomSavedNetworksRepository(
    private val dao: SavedNetworkDao,
) : SavedNetworksRepository {

    private val seedMutex = Mutex()
    private var hasSeededInSession = false

    override fun observeNetworks(query: String): Flow<List<SavedNetwork>> {
        val trimmed = query.trim()
        val source = if (trimmed.isEmpty()) dao.observeAll() else dao.search(trimmed)
        return source.map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun ensurePresetsSeeded() {
        seedMutex.withLock {
            if (hasSeededInSession) return
            val existing = dao.getAllSnapshot()
            val now = System.currentTimeMillis()
            ProviderCatalog.initialPresets.forEach { preset ->
                val alreadyExistsByKey = existing.any { it.presetKey == preset.presetKey }
                val alreadyExistsByName = existing.any {
                    it.name.trim().equals(preset.displayName.trim(), ignoreCase = true)
                }
                if (!alreadyExistsByKey && !alreadyExistsByName) {
                    dao.insert(
                        SavedNetworkEntity(
                            name = preset.displayName,
                            portalUrl = preset.defaultPortalUrl,
                            isPreset = true,
                            presetKey = preset.presetKey,
                            createdAt = now,
                            updatedAt = now,
                        ),
                    )
                }
            }
            hasSeededInSession = true
        }
    }

    override suspend fun addNetwork(name: String, portalUrl: String): SaveNetworkOutcome {
        val cleanName = name.trim()
        val cleanUrl = portalUrl.trim()

        if (cleanName.isEmpty()) {
            return SaveNetworkOutcome.Failure(AppError.EmptyNetworkName)
        }

        if (cleanUrl.isNotEmpty() &&
            PortalUrlValidator.validate(cleanUrl) !is PortalValidationResult.Valid
        ) {
            return SaveNetworkOutcome.Failure(AppError.InvalidPortalAddress)
        }

        val existing = dao.getAllSnapshot()
        if (isDuplicate(existing = existing, candidateName = cleanName, candidateUrl = cleanUrl, excludeId = null)) {
            return SaveNetworkOutcome.Failure(AppError.DuplicateNetwork)
        }

        val now = System.currentTimeMillis()
        val insertedId = dao.insert(
            SavedNetworkEntity(
                name = cleanName,
                portalUrl = cleanUrl,
                isPreset = false,
                presetKey = null,
                createdAt = now,
                updatedAt = now,
            ),
        )
        return if (insertedId == -1L) {
            SaveNetworkOutcome.Failure(AppError.DuplicateNetwork)
        } else {
            SaveNetworkOutcome.Success(insertedId)
        }
    }

    override suspend fun updateNetwork(
        id: Long,
        name: String,
        portalUrl: String,
    ): SaveNetworkOutcome {
        val existingEntity = dao.getById(id)
            ?: return SaveNetworkOutcome.Failure(AppError.NoSavedNetworks)

        val cleanName = name.trim()
        val cleanUrl = portalUrl.trim()

        if (cleanName.isEmpty()) {
            return SaveNetworkOutcome.Failure(AppError.EmptyNetworkName)
        }

        if (cleanUrl.isNotEmpty() &&
            PortalUrlValidator.validate(cleanUrl) !is PortalValidationResult.Valid
        ) {
            return SaveNetworkOutcome.Failure(AppError.InvalidPortalAddress)
        }

        val all = dao.getAllSnapshot()
        if (isDuplicate(existing = all, candidateName = cleanName, candidateUrl = cleanUrl, excludeId = id)) {
            return SaveNetworkOutcome.Failure(AppError.DuplicateNetwork)
        }

        dao.update(
            existingEntity.copy(
                name = cleanName,
                portalUrl = cleanUrl,
                updatedAt = System.currentTimeMillis(),
            ),
        )
        return SaveNetworkOutcome.Success(id)
    }

    override suspend fun deleteNetwork(id: Long) {
        dao.deleteById(id)
    }

    private fun isDuplicate(
        existing: List<SavedNetworkEntity>,
        candidateName: String,
        candidateUrl: String,
        excludeId: Long?,
    ): Boolean {
        return existing.any { item ->
            if (excludeId != null && item.id == excludeId) return@any false
            val sameName = item.name.trim().equals(candidateName, ignoreCase = true)
            val sameUrl = candidateUrl.isNotEmpty() &&
                item.portalUrl.trim().equals(candidateUrl, ignoreCase = true)
            sameName || sameUrl
        }
    }
}
