package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "loans",
    indices = [Index(value = ["direction", "date"], name = "index_loans_direction_date")]
)
data class LoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val direction: String, // "TOOK" or "GAVE"
    @ColumnInfo(name = "person_name") val personName: String,
    val amount: Double,
    val date: String,
    @ColumnInfo(name = "due_date") val dueDate: String? = null,
    @ColumnInfo(name = "monthly_installment") val monthlyInstallment: Double = 0.0,
    val note: String = ""
)

@Entity(
    tableName = "loan_payments",
    foreignKeys = [
        ForeignKey(
            entity = LoanEntity::class,
            parentColumns = ["id"],
            childColumns = ["loan_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["loan_id", "date"], name = "index_loan_payments_loan_id_date")]
)
data class LoanPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "loan_id") val loanId: Long,
    val amount: Double,
    val date: String,
    val note: String = ""
)

data class LoanWithPayments(
    @Embedded val loan: LoanEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "loan_id"
    )
    val payments: List<LoanPaymentEntity>
)
