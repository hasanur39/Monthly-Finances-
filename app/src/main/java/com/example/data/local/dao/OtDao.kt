package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.OtEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OtDao {
    @Query("SELECT * FROM ot_entries ORDER BY date DESC")
    fun observeAll(): Flow<List<OtEntryEntity>>

    @Query("SELECT * FROM ot_entries ORDER BY date DESC")
    suspend fun getAllOnce(): List<OtEntryEntity>

    @Query("SELECT * FROM ot_entries WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): OtEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: OtEntryEntity): Long

    @Query("DELETE FROM ot_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM ot_entries WHERE date = :date AND id != :keepId")
    suspend fun deleteDuplicateDate(date: String, keepId: Long)

    @Query("DELETE FROM ot_entries")
    suspend fun clearAll()
}
