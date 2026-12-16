package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.MonthWithMisc
import kotlinx.coroutines.flow.Flow

@Dao
interface MonthDao {
    @Transaction
    @Query("SELECT * FROM month_records ORDER BY month_id ASC")
    fun observeMonthsWithMisc(): Flow<List<MonthWithMisc>>

    @Transaction
    @Query("SELECT * FROM month_records ORDER BY month_id ASC")
    suspend fun getMonthsWithMiscOnce(): List<MonthWithMisc>

    @Query("SELECT * FROM month_records WHERE month_id = :monthId")
    suspend fun getMonthOnce(monthId: String): MonthRecordEntity?

    @Upsert
    suspend fun upsertMonth(month: MonthRecordEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMonthIfAbsent(month: MonthRecordEntity): Long

    @Query("DELETE FROM month_records WHERE month_id = :monthId")
    suspend fun deleteMonthById(monthId: String)

    @Query("DELETE FROM month_records")
    suspend fun clearAllMonths()

    @Query("SELECT COALESCE(MAX(sort_order), -1) FROM misc_expenses WHERE month_id = :monthId")
    suspend fun getMaxMiscSortOrder(monthId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMisc(item: MiscExpenseEntity): Long

    @Update
    suspend fun updateMisc(item: MiscExpenseEntity)

    @Query("DELETE FROM misc_expenses WHERE id = :id")
    suspend fun deleteMiscById(id: Long)

    @Query("DELETE FROM misc_expenses")
    suspend fun clearAllMisc()
}
