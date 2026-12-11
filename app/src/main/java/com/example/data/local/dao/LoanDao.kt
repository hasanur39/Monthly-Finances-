package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.LoanWithPayments
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {
    @Transaction
    @Query("SELECT * FROM loans ORDER BY date DESC, id DESC")
    fun observeLoansWithPayments(): Flow<List<LoanWithPayments>>

    @Transaction
    @Query("SELECT * FROM loans ORDER BY date DESC, id DESC")
    suspend fun getLoansWithPaymentsOnce(): List<LoanWithPayments>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoan(loan: LoanEntity): Long

    @Query("DELETE FROM loans WHERE id = :id")
    suspend fun deleteLoanById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: LoanPaymentEntity): Long

    @Query("DELETE FROM loan_payments WHERE id = :id")
    suspend fun deletePaymentById(id: Long)

    @Query("DELETE FROM loan_payments")
    suspend fun clearAllPayments()

    @Query("DELETE FROM loans")
    suspend fun clearAllLoans()
}
