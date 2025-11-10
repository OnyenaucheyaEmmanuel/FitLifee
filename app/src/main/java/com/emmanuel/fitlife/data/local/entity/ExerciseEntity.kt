package com.emmanuel.fitlife.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val instructions: String = "",
    val sets: Int = 0,
    val reps: Int = 0,
    val imageUri: String? = null
)
