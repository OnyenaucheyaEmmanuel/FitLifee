package com.emmanuel.fitlife.data.model

data class Expense(
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val dateMillis: Long
)
