package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ot_entries",
    indices = [Index(value = ["date"], unique = true, name = "index_ot_entries_date")]
)
data class OtEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    @ColumnInfo(name = "is_absent") val isAbsent: Boolean = false,
    @ColumnInfo(name = "day_ot_hours") val dayOtHours: Double = 0.0,
    @ColumnInfo(name = "has_night_ot") val hasNightOt: Boolean = false,
    @ColumnInfo(name = "night_ot_hours") val nightOtHours: Double = 0.0,
    @ColumnInfo(name = "night_bill") val nightBill: Double = 0.0,
    @ColumnInfo(name = "has_tiffin") val hasTiffin: Boolean = true,
    @ColumnInfo(name = "tiffin_bill") val tiffinBill: Double = 0.0,
    val note: String = ""
)
