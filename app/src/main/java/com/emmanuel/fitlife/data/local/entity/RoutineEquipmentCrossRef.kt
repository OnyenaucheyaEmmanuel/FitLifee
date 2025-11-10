package com.emmanuel.fitlife.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "routine_equipment_cross",
    primaryKeys = ["routineId", "equipmentId"]
)
data class RoutineEquipmentCrossRef(
    val routineId: Long,
    val equipmentId: Long
)
