package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseProvider
import com.example.data.repository.FinanceRepository

class MyFinancesApp : Application() {
    val database: AppDatabase by lazy { DatabaseProvider.getDatabase(this) }
    val repository: FinanceRepository by lazy { FinanceRepository(database) }
}
