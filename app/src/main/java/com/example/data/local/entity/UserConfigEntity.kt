package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_config")
data class UserConfigEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    @ColumnInfo(name = "employee_id") val employeeId: String = "",
    val section: String = "",
    val company: String = "",
    @ColumnInfo(name = "basic_salary") val basicSalary: Double = 0.0,
    @ColumnInfo(name = "house_allowance") val houseAllowance: Double = 0.0,
    @ColumnInfo(name = "medical_allowance") val medicalAllowance: Double = 0.0,
    @ColumnInfo(name = "travel_allowance") val travelAllowance: Double = 0.0,
    @ColumnInfo(name = "food_allowance") val foodAllowance: Double = 0.0,
    @ColumnInfo(name = "ot_rate") val otRate: Double = 0.0,
    @ColumnInfo(name = "default_tiffin_bill") val defaultTiffinBill: Double = 100.0,
    @ColumnInfo(name = "tiffin_after_hours") val tiffinAfterHours: Double = 10.0,
    @ColumnInfo(name = "default_night_bill") val defaultNightBill: Double = 100.0,
    @ColumnInfo(name = "duty_start_time") val dutyStartTime: String = "08:00",
    @ColumnInfo(name = "duty_end_time") val dutyEndTime: String = "16:00",
    @ColumnInfo(name = "salary_lag_months") val salaryLagMonths: Int = 1,
    @ColumnInfo(name = "count_loans_in_balance") val countLoansInBalance: Boolean = true,
    @ColumnInfo(name = "carry_over_cash") val carryOverCash: Boolean = true,
    @ColumnInfo(name = "language_code") val languageCode: String = "en",
    @ColumnInfo(name = "onboarding_completed") val onboardingCompleted: Boolean = false
)
