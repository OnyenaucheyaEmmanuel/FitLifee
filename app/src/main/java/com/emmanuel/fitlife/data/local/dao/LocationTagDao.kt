package com.emmanuel.fitlife.data.local.dao

import androidx.room.*
import com.emmanuel.fitlife.data.local.entity.LocationTagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationTagDao {
    @Query("SELECT * FROM location_tags ORDER BY name ASC")
    fun observeAll(): Flow<List<LocationTagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(tag: LocationTagEntity): Long

    @Delete
    suspend fun delete(tag: LocationTagEntity)
}
