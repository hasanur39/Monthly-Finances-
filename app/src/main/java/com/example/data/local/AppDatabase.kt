package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.ConfigDao
import com.example.data.local.dao.LoanDao
import com.example.data.local.dao.MonthDao
import com.example.data.local.dao.OtDao
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity

@Database(
    entities = [
        UserConfigEntity::class,
        MonthRecordEntity::class,
        MiscExpenseEntity::class,
        OtEntryEntity::class,
        LoanEntity::class,
        LoanPaymentEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun configDao(): ConfigDao
    abstract fun monthDao(): MonthDao
    abstract fun otDao(): OtDao
    abstract fun loanDao(): LoanDao

    companion object {
        const val DATABASE_NAME = "my_finances_encrypted.db"

        /**
         * Explicit non-destructive migration from v1 to v2:
         * - Adds wife_expense to month_records (fixing missing category from legacy schema)
         * - Adds tiffin_after_hours, count_loans_in_balance, carry_over_cash, language_code to user_config
         * - Adds performance indices on ot_entries, loans, loan_payments, and misc_expenses
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE month_records ADD COLUMN wife_expense REAL NOT NULL DEFAULT 0.0"
                )
                db.execSQL(
                    "ALTER TABLE user_config ADD COLUMN tiffin_after_hours REAL NOT NULL DEFAULT 10.0"
                )
                db.execSQL(
                    "ALTER TABLE user_config ADD COLUMN count_loans_in_balance INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "ALTER TABLE user_config ADD COLUMN carry_over_cash INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "ALTER TABLE user_config ADD COLUMN language_code TEXT NOT NULL DEFAULT 'en'"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_ot_entries_date ON ot_entries (date)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_loans_direction_date ON loans (direction, date)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_loan_payments_loan_id_date ON loan_payments (loan_id, date)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_misc_expenses_month_id ON misc_expenses (month_id)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE month_records ADD COLUMN tiffin_bonus REAL NOT NULL DEFAULT 0.0"
                )
            }
        }
    }
}
