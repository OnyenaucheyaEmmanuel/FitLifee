package com.emmanuel.fitlife.repo

import com.emmanuel.fitlife.data.local.dao.ChecklistDao
import com.emmanuel.fitlife.data.mapper.toEntity
import com.emmanuel.fitlife.data.mapper.toModel
import com.emmanuel.fitlife.data.model.ChecklistItem
import kotlinx.coroutines.flow.map

class ChecklistRepository(private val dao: ChecklistDao) {
    fun observeAll() = dao.observeAll().map { list -> list.map { it.toModel() } }
    suspend fun upsert(item: ChecklistItem): Long = dao.upsert(item.toEntity())
    suspend fun delete(item: ChecklistItem) = dao.delete(item.toEntity())
}
