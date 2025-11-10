package com.emmanuel.fitlife.data.model

data class ChecklistItem(
    val id: Long = 0,
    val label: String,
    val isDone: Boolean = false
)
