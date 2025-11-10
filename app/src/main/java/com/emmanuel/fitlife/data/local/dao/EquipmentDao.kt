package com.emmanuel.fitlife.data.local.dao

import androidx.room.*
import com.emmanuel.fitlife.data.local.entity.EquipmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment ORDER BY name ASC")
    fun observeAll(): Flow<List<EquipmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: EquipmentEntity): Long

    @Delete
    suspend fun delete(item: EquipmentEntity)
}
