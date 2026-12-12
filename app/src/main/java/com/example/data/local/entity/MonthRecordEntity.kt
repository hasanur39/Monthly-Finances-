package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "month_records")
data class MonthRecordEntity(
    @PrimaryKey
    @ColumnInfo(name = "month_id")
    val monthId: String,
    @ColumnInfo(name = "manual_ot_hours") val manualOtHours: Double = 0.0,
    @ColumnInfo(name = "attendance_bonus") val attendanceBonus: Double = 0.0,
    @ColumnInfo(name = "tiffin_bonus") val tiffinBonus: Double = 0.0,
    @ColumnInfo(name = "absent_days") val absentDays: Double = 0.0,
    @ColumnInfo(name = "received_override") val receivedOverride: Double? = null,
    @ColumnInfo(name = "opening_balance_override") val openingBalanceOverride: Double? = null,
    @ColumnInfo(name = "rent_expense") val rentExpense: Double = 0.0,
    @ColumnInfo(name = "wife_expense") val wifeExpense: Double = 0.0,
    @ColumnInfo(name = "electricity_expense") val electricityExpense: Double = 0.0,
    @ColumnInfo(name = "gas_expense") val gasExpense: Double = 0.0,
    @ColumnInfo(name = "internet_expense") val internetExpense: Double = 0.0,
    @ColumnInfo(name = "food_expense") val foodExpense: Double = 0.0,
    @ColumnInfo(name = "medical_expense") val medicalExpense: Double = 0.0,
    @ColumnInfo(name = "shopping_expense") val shoppingExpense: Double = 0.0,
    val note: String = ""
)

@Entity(
    tableName = "misc_expenses",
    foreignKeys = [
        ForeignKey(
            entity = MonthRecordEntity::class,
            parentColumns = ["month_id"],
            childColumns = ["month_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["month_id"], name = "index_misc_expenses_month_id")]
)
data class MiscExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "month_id") val monthId: String,
    val label: String,
    val amount: Double,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0
)

data class MonthWithMisc(
    @Embedded val month: MonthRecordEntity,
    @Relation(
        parentColumn = "month_id",
        entityColumn = "month_id"
    )
    val miscExpenses: List<MiscExpenseEntity>
)
