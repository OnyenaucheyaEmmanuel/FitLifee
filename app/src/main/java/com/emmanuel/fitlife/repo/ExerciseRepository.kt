package com.emmanuel.fitlife.repo

import com.emmanuel.fitlife.data.local.dao.ExerciseDao
import com.emmanuel.fitlife.data.mapper.toEntity
import com.emmanuel.fitlife.data.mapper.toModel
import com.emmanuel.fitlife.data.model.Exercise
import kotlinx.coroutines.flow.map

class ExerciseRepository(private val dao: ExerciseDao) {
    fun observeAll() = dao.observeAll().map { list -> list.map { it.toModel() } }
    suspend fun upsert(exercise: Exercise): Long = dao.upsert(exercise.toEntity())
    suspend fun delete(exercise: Exercise) = dao.delete(exercise.toEntity())
}
