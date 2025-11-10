package com.emmanuel.fitlife.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "routine_exercise_cross",
    primaryKeys = ["routineId", "exerciseId"]
)
data class RoutineExerciseCrossRef(
    val routineId: Long,
    val exerciseId: Long
)
