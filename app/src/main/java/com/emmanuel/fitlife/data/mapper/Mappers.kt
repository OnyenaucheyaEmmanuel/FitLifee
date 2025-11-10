package com.emmanuel.fitlife.data.mapper

import com.emmanuel.fitlife.data.local.entity.*
import com.emmanuel.fitlife.data.model.*

fun ExerciseEntity.toModel() = Exercise(id, name, instructions, sets, reps, imageUri)
fun Exercise.toEntity() = ExerciseEntity(id, name, instructions, sets, reps, imageUri)

fun RoutineEntity.toModel() = Routine(id, title, notes, isCompleted)
fun Routine.toEntity() = RoutineEntity(id, title, notes, isCompleted)

fun EquipmentEntity.toModel() = Equipment(id, name, category)
fun Equipment.toEntity() = EquipmentEntity(id, name, category)

fun ChecklistItemEntity.toModel() = ChecklistItem(id, label, isDone)
fun ChecklistItem.toEntity() = ChecklistItemEntity(id, label, isDone)

fun UserEntity.toModel() = User(id, email)

fun LocationTagEntity.toModel() = LocationTag(id, name, latitude, longitude, note)
fun LocationTag.toEntity() = LocationTagEntity(id, name, latitude, longitude, note)

fun ExpenseEntity.toModel() = Expense(id, title, amount, dateMillis)
fun Expense.toEntity() = ExpenseEntity(id, title, amount, dateMillis)
