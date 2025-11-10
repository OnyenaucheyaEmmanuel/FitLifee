package com.emmanuel.fitlife.data.model

data class Routine(
    val id: Long = 0,
    val title: String,
    val notes: String = "",
    val isCompleted: Boolean = false
)
