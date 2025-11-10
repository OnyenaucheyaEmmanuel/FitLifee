package com.emmanuel.fitlife.repo

import com.emmanuel.fitlife.data.local.dao.RoutineDao
import com.emmanuel.fitlife.data.local.entity.RoutineEquipmentCrossRef
import com.emmanuel.fitlife.data.local.entity.RoutineExerciseCrossRef
import com.emmanuel.fitlife.data.mapper.toEntity
import com.emmanuel.fitlife.data.mapper.toModel
import com.emmanuel.fitlife.data.model.Equipment
import com.emmanuel.fitlife.data.model.Exercise
import com.emmanuel.fitlife.data.model.Routine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoutineRepository(private val dao: RoutineDao) {
    fun observeAll(): Flow<List<Routine>> =
        dao.observeAll().map { list -> list.map { it.toModel() } }

    suspend fun upsert(routine: Routine): Long = dao.upsert(routine.toEntity())
    suspend fun update(routine: Routine) = dao.update(routine.toEntity())
    suspend fun delete(routine: Routine) = dao.delete(routine.toEntity())

    suspend fun getById(id: Long): Routine? = dao.getById(id)?.toModel()

    suspend fun addExercise(routineId: Long, exercise: Exercise) {
        dao.addExerciseCross(RoutineExerciseCrossRef(routineId, exercise.id))
    }

    suspend fun addEquipment(routineId: Long, equipment: Equipment) {
        dao.addEquipmentCross(RoutineEquipmentCrossRef(routineId, equipment.id))
    }
}
