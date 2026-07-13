package com.ceilingfinish.app.data.repository

import com.ceilingfinish.app.data.model.Ceiling
import com.ceilingfinish.app.data.model.DesignOption
import com.ceilingfinish.app.data.model.Light
import com.ceilingfinish.app.data.model.LightingLine

/**
 * Interface contract representing the ceiling and design data repository layer.
 * Can be backed by both local room DB (Offline first) and remote AI services.
 */
interface CeilingRepository {
    suspend fun saveCeilingConfiguration(ceiling: Ceiling)
    suspend fun getSavedCeilings(): List<Ceiling>
    suspend fun getCeilingById(id: String): Ceiling?
    suspend fun saveSelectedDesign(ceilingId: String, designOption: DesignOption)
    suspend fun getDesignsForCeiling(ceilingId: String): List<DesignOption>
}

/**
 * Offline-first mock implementation of the Repository Pattern utilizing local in-memory
 * state (simulating Room/SQLite behaviors) and local files.
 */
class OfflineCeilingRepository : CeilingRepository {

    private val ceilingDbMock = mutableMapOf<String, Ceiling>()
    private val designDbMock = mutableMapOf<String, MutableList<DesignOption>>()

    override suspend fun saveCeilingConfiguration(ceiling: Ceiling) {
        ceilingDbMock[ceiling.id] = ceiling
    }

    override suspend fun getSavedCeilings(): List<Ceiling> {
        return ceilingDbMock.values.toList()
    }

    override suspend fun getCeilingById(id: String): Ceiling? {
        return ceilingDbMock[id]
    }

    override suspend fun saveSelectedDesign(ceilingId: String, designOption: DesignOption) {
        if (!designDbMock.containsKey(ceilingId)) {
            designDbMock[ceilingId] = mutableListOf()
        }
        designDbMock[ceilingId]?.add(designOption)
    }

    override suspend fun getDesignsForCeiling(ceilingId: String): List<DesignOption> {
        return designDbMock[ceilingId] ?: emptyList()
    }
}
