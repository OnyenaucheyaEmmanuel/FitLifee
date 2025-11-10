package com.emmanuel.fitlife.data.local.dao

import androidx.room.*
import com.emmanuel.fitlife.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY id DESC")
    fun observeAll(): Flow<List<RoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(routine: RoutineEntity): Long

    @Update
    suspend fun update(routine: RoutineEntity)

    @Delete
    suspend fun delete(routine: RoutineEntity)

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getById(id: Long): RoutineEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addExerciseCross(ref: RoutineExerciseCrossRef)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addEquipmentCross(ref: RoutineEquipmentCrossRef)

    @Query("DELETE FROM routine_exercise_cross WHERE routineId = :routineId AND exerciseId = :exerciseId")
    suspend fun removeExercise(routineId: Long, exerciseId: Long)

    @Query("DELETE FROM routine_equipment_cross WHERE routineId = :routineId AND equipmentId = :equipmentId")
    suspend fun removeEquipment(routineId: Long, equipmentId: Long)
}
