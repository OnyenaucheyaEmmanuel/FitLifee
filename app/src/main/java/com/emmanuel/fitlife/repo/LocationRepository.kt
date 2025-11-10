package com.emmanuel.fitlife.repo

import com.emmanuel.fitlife.data.local.dao.LocationTagDao
import com.emmanuel.fitlife.data.mapper.toEntity
import com.emmanuel.fitlife.data.mapper.toModel
import com.emmanuel.fitlife.data.model.LocationTag
import kotlinx.coroutines.flow.map

class LocationRepository(private val dao: LocationTagDao) {
    fun observeAll() = dao.observeAll().map { list -> list.map { it.toModel() } }
    suspend fun upsert(tag: LocationTag): Long = dao.upsert(tag.toEntity())
    suspend fun delete(tag: LocationTag) = dao.delete(tag.toEntity())
}
