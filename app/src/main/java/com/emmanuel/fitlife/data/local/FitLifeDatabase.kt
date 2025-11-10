package com.emmanuel.fitlife.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.emmanuel.fitlife.data.local.dao.*
import com.emmanuel.fitlife.data.local.entity.*

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseCrossRef::class,
        EquipmentEntity::class,
        RoutineEquipmentCrossRef::class,
        ChecklistItemEntity::class,
        UserEntity::class,
        LocationTagEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FitLifeDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun equipmentDao(): EquipmentDao
    abstract fun checklistDao(): ChecklistDao
    abstract fun userDao(): UserDao
    abstract fun locationTagDao(): LocationTagDao
    abstract fun expenseDao(): ExpenseDao
}
