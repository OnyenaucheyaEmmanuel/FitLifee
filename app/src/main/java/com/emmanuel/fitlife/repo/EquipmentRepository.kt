package com.emmanuel.fitlife.repo

import com.emmanuel.fitlife.data.local.dao.EquipmentDao
import com.emmanuel.fitlife.data.mapper.toEntity
import com.emmanuel.fitlife.data.mapper.toModel
import com.emmanuel.fitlife.data.model.Equipment
import kotlinx.coroutines.flow.map

class EquipmentRepository(private val dao: EquipmentDao) {
    fun observeAll() = dao.observeAll().map { list -> list.map { it.toModel() } }
    suspend fun upsert(equipment: Equipment): Long = dao.upsert(equipment.toEntity())
    suspend fun delete(equipment: Equipment) = dao.delete(equipment.toEntity())
}
