package com.example.data

import com.example.database.SavedNetworkDao
import com.example.database.SavedNetworkEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SavedNetworksRepositoryTest {

    private lateinit var dao: InMemorySavedNetworkDao
    private lateinit var repository: RoomSavedNetworksRepository

    @Before
    fun setup() {
        dao = InMemorySavedNetworkDao()
        repository = RoomSavedNetworksRepository(dao)
    }

    @Test
    fun `initial presets are seeded with blank portal urls`() = runTest {
        repository.ensurePresetsSeeded()
        val list = repository.observeNetworks().first()

        assertEquals(3, list.size)
        assertTrue(list.any { it.name == "NewVision (نيوفيجن)" && it.portalUrl.isEmpty() })
        assertTrue(list.any { it.name == "Bin Saleh (بن صالح)" && it.portalUrl.isEmpty() })
        assertTrue(list.any { it.name == "Sky Net (سكاي نت)" && it.portalUrl.isEmpty() })
    }

    @Test
    fun `add edit search and delete saved network works and prevents duplicates`() = runTest {
        repository.ensurePresetsSeeded()

        val addResult = repository.addNetwork("Cafe Net", "http://192.168.88.1")
        assertTrue(addResult is SaveNetworkOutcome.Success)
        val createdId = (addResult as SaveNetworkOutcome.Success).id

        // Duplicate name rejected
        val dupNameResult = repository.addNetwork("cafe net", "http://10.0.0.1")
        assertEquals(SaveNetworkOutcome.Failure(AppError.DuplicateNetwork), dupNameResult)

        // Duplicate portal URL rejected
        val dupUrlResult = repository.addNetwork("Another Net", "http://192.168.88.1")
        assertEquals(SaveNetworkOutcome.Failure(AppError.DuplicateNetwork), dupUrlResult)

        // Update works
        val updateResult = repository.updateNetwork(createdId, "Cafe Net Pro", "http://192.168.88.2")
        assertTrue(updateResult is SaveNetworkOutcome.Success)

        // Search works
        val searched = repository.observeNetworks("Pro").first()
        assertEquals(1, searched.size)
        assertEquals("http://192.168.88.2", searched.first().portalUrl)

        // Delete works
        repository.deleteNetwork(createdId)
        val afterDelete = repository.observeNetworks("Pro").first()
        assertTrue(afterDelete.isEmpty())
    }

    @Test
    fun `invalid url when adding network is rejected`() = runTest {
        val result = repository.addNetwork("Bad Net", "not-a-url")
        assertEquals(SaveNetworkOutcome.Failure(AppError.InvalidPortalAddress), result)
    }

    private class InMemorySavedNetworkDao : SavedNetworkDao {
        private var nextId = 1L
        private val rows = MutableStateFlow<List<SavedNetworkEntity>>(emptyList())

        override fun observeAll(): Flow<List<SavedNetworkEntity>> = rows

        override fun search(query: String): Flow<List<SavedNetworkEntity>> =
            rows.map { list ->
                list.filter {
                    it.name.contains(query, ignoreCase = true) ||
                        it.portalUrl.contains(query, ignoreCase = true)
                }
            }

        override suspend fun getAllSnapshot(): List<SavedNetworkEntity> = rows.value

        override suspend fun getById(id: Long): SavedNetworkEntity? =
            rows.value.firstOrNull { it.id == id }

        override suspend fun getByPresetKey(presetKey: String): SavedNetworkEntity? =
            rows.value.firstOrNull { it.presetKey == presetKey }

        override suspend fun insert(entity: SavedNetworkEntity): Long {
            if (entity.presetKey != null && rows.value.any { it.presetKey == entity.presetKey }) {
                return -1L
            }
            val assigned = entity.copy(id = nextId++)
            rows.value = rows.value + assigned
            return assigned.id
        }

        override suspend fun update(entity: SavedNetworkEntity) {
            rows.value = rows.value.map { if (it.id == entity.id) entity else it }
        }

        override suspend fun deleteById(id: Long) {
            rows.value = rows.value.filterNot { it.id == id }
        }
    }
}
