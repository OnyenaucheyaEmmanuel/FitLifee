package com.emmanuel.fitlife.repo

import com.emmanuel.fitlife.data.local.dao.ExpenseDao
import com.emmanuel.fitlife.data.mapper.toEntity
import com.emmanuel.fitlife.data.mapper.toModel
import com.emmanuel.fitlife.data.model.Expense
import kotlinx.coroutines.flow.map

class ExpenseRepository(private val dao: ExpenseDao) {
    fun observeAll() = dao.observeAll().map { list -> list.map { it.toModel() } }
    suspend fun upsert(expense: Expense): Long = dao.upsert(expense.toEntity())
    suspend fun delete(expense: Expense) = dao.delete(expense.toEntity())
}
