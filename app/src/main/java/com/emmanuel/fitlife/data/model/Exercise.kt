package com.emmanuel.fitlife.data.model

data class Exercise(
    val id: Long = 0,
    val name: String,
    val instructions: String = "",
    val sets: Int = 0,
    val reps: Int = 0,
    val imageUri: String? = null
)
