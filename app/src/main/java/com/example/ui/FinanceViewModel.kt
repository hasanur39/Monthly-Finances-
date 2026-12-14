package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupManager
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.data.repository.FinanceRepository
import com.example.data.update.AppUpdateChecker
import com.example.data.update.UpdateCheckStatus
import com.example.domain.FinanceCalculator
import com.example.domain.model.EditLoanRequest
import com.example.domain.model.EditOtRequest
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.FixedExpenseKey
import com.example.domain.model.MainTab
import com.example.domain.model.ReportSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class UiEvent {
    data class ShowMessage(val message: String) : UiEvent()
}

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {

    val dashboardState: StateFlow<FinanceDashboardState> = combine(
        repository.configFlow,
        repository.monthsFlow,
        repository.otEntriesFlow,
        repository.loansFlow
    ) { config, months, otEntries, loans ->
        FinanceCalculator.computeDashboard(
            config = config ?: UserConfigEntity(),
            monthsWithMisc = months,
            otEntries = otEntries,
            loansWithPayments = loans
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FinanceDashboardState(isLoaded = false)
        )

    private val _activeTab = MutableStateFlow(MainTab.OVERVIEW)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _activeReportSection = MutableStateFlow(ReportSection.MONTHS)
    val activeReportSection: StateFlow<ReportSection> = _activeReportSection.asStateFlow()

    private val _selectedMonthId = MutableStateFlow(FinanceCalculator.currentMonthId())
    val selectedMonthId: StateFlow<String> = _selectedMonthId.asStateFlow()

    private val _editingOtRequest = MutableStateFlow<EditOtRequest?>(null)
    val editingOtRequest: StateFlow<EditOtRequest?> = _editingOtRequest.asStateFlow()

    private val _editingLoanRequest = MutableStateFlow<EditLoanRequest?>(null)
    val editingLoanRequest: StateFlow<EditLoanRequest?> = _editingLoanRequest.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val _updateStatus = MutableStateFlow<UpdateCheckStatus>(UpdateCheckStatus.Idle)
    val updateStatus: StateFlow<UpdateCheckStatus> = _updateStatus.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded(FinanceCalculator.currentMonthId())
        }
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun selectReportSection(section: ReportSection) {
        _activeReportSection.value = section
    }

    fun openReports(section: ReportSection = ReportSection.MONTHS) {
        _activeReportSection.value = section
        _activeTab.value = MainTab.REPORTS
    }

    fun openMonth(monthId: String) {
        _selectedMonthId.value = monthId
        _activeTab.value = MainTab.MONTH
    }

    fun startEditOt(entry: OtEntryEntity) {
        _editingOtRequest.value = EditOtRequest(entry = entry)
        _activeTab.value = MainTab.OT
    }

    fun clearEditingOt() {
        _editingOtRequest.value = null
    }

    fun startEditLoan(loan: LoanEntity) {
        _editingLoanRequest.value = EditLoanRequest(loan = loan)
        _activeTab.value = MainTab.LOANS
    }

    fun clearEditingLoan() {
        _editingLoanRequest.value = null
    }

    fun navigateBackToOverview() {
        _activeTab.value = MainTab.OVERVIEW
    }

    fun toggleLanguage() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateConfig { current ->
                val nextLang = if (current.languageCode == "bn") "en" else "bn"
                current.copy(languageCode = nextLang)
            }
        }
    }

    fun completeOnboarding(config: UserConfigEntity) {
        updateConfig(config.copy(onboardingCompleted = true))
    }

    fun updateConfig(config: UserConfigEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveConfig(config)
        }
    }

    fun updateConfigField(update: (UserConfigEntity) -> UserConfigEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateConfig(update)
        }
    }

    fun addOrOpenMonth(monthId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureMonthExists(monthId)
            withContext(Dispatchers.Main) {
                _selectedMonthId.value = monthId
                _activeTab.value = MainTab.MONTH
            }
        }
    }

    fun addNextMonth() {
        val months = dashboardState.value.months
        val lastId = months.lastOrNull()?.record?.monthId ?: FinanceCalculator.currentMonthId()
        val nextId = FinanceCalculator.nextMonthId(lastId)
        addOrOpenMonth(nextId)
    }

    fun updateMonthField(
        month: MonthRecordEntity,
        update: (MonthRecordEntity) -> MonthRecordEntity
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMonth(month.monthId, update)
        }
    }

    fun saveMonthEarnings(
        monthId: String,
        manualOtHours: Double,
        attendanceBonus: Double,
        tiffinBonus: Double,
        absentDays: Double,
        receivedOverride: Double?,
        openingBalanceOverride: Double?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMonth(monthId) { latest ->
                latest.copy(
                    manualOtHours = manualOtHours,
                    attendanceBonus = attendanceBonus,
                    tiffinBonus = tiffinBonus,
                    absentDays = absentDays,
                    receivedOverride = receivedOverride,
                    openingBalanceOverride = openingBalanceOverride
                )
            }
        }
    }

    fun saveMonthFixedExpenses(
        monthId: String,
        rent: Double,
        wife: Double,
        electricity: Double,
        gas: Double,
        internet: Double,
        food: Double,
        medical: Double,
        shopping: Double
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMonth(monthId) { latest ->
                latest.copy(
                    rentExpense = rent,
                    wifeExpense = wife,
                    electricityExpense = electricity,
                    gasExpense = gas,
                    internetExpense = internet,
                    foodExpense = food,
                    medicalExpense = medical,
                    shoppingExpense = shopping
                )
            }
        }
    }

    fun saveMonthNote(monthId: String, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMonth(monthId) { latest ->
                latest.copy(note = note.trim())
            }
        }
    }

    fun deleteMonth(monthId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextSelected = repository.deleteMonth(monthId, FinanceCalculator.currentMonthId())
            withContext(Dispatchers.Main) {
                if (_selectedMonthId.value == monthId) {
                    _selectedMonthId.value = nextSelected
                }
            }
        }
    }

    fun updateFixedExpense(monthId: String, key: FixedExpenseKey, value: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMonth(monthId) { latest ->
                when (key) {
                    FixedExpenseKey.RENT -> latest.copy(rentExpense = value)
                    FixedExpenseKey.WIFE -> latest.copy(wifeExpense = value)
                    FixedExpenseKey.ELECTRICITY -> latest.copy(electricityExpense = value)
                    FixedExpenseKey.GAS -> latest.copy(gasExpense = value)
                    FixedExpenseKey.INTERNET -> latest.copy(internetExpense = value)
                    FixedExpenseKey.FOOD -> latest.copy(foodExpense = value)
                    FixedExpenseKey.MEDICAL -> latest.copy(medicalExpense = value)
                    FixedExpenseKey.SHOPPING -> latest.copy(shoppingExpense = value)
                }
            }
        }
    }

    fun addMiscExpense(monthId: String, label: String = "", amount: Double = 0.0) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addMiscExpense(monthId, label.trim(), amount)
        }
    }

    fun updateMiscExpense(item: MiscExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMiscExpense(item)
        }
    }

    fun deleteMiscExpense(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMiscExpense(id)
        }
    }

    fun saveOtEntry(entry: OtEntryEntity) {
        _editingOtRequest.value = null
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertOtEntry(entry)
        }
    }

    fun deleteOtEntry(id: Long) {
        if (_editingOtRequest.value?.entry?.id == id) {
            _editingOtRequest.value = null
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteOtEntry(id)
        }
    }

    fun saveLoan(loan: LoanEntity) {
        _editingLoanRequest.value = null
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveLoan(loan)
        }
    }

    fun deleteLoan(id: Long) {
        if (_editingLoanRequest.value?.loan?.id == id) {
            _editingLoanRequest.value = null
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteLoan(id)
        }
    }

    fun addLoanPayment(loanId: Long, amount: Double, date: String, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addLoanPayment(
                LoanPaymentEntity(
                    loanId = loanId,
                    amount = amount,
                    date = date,
                    note = note
                )
            )
        }
    }

    fun deleteLoanPayment(paymentId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteLoanPayment(paymentId)
        }
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val snapshot = repository.getSnapshot()
        BackupManager.exportToJson(snapshot)
    }

    fun exportCsvContent(): String {
        return BackupManager.exportCsv(dashboardState.value.months)
    }

    fun restoreFromBackup(rawJson: String, invalidMessage: String, successMessage: String) {
        viewModelScope.launch(Dispatchers.Default) {
            val result = BackupManager.parseAndValidateBackup(rawJson)
            result.fold(
                onSuccess = { payload ->
                    withContext(Dispatchers.IO) {
                        repository.replaceAllData(
                            config = payload.config.copy(onboardingCompleted = true),
                            months = payload.months,
                            otEntries = payload.otEntries,
                            loans = payload.loans
                        )
                    }
                    _selectedMonthId.value = payload.months.last().month.monthId
                    _activeTab.value = MainTab.OVERVIEW
                    _events.emit(UiEvent.ShowMessage(successMessage))
                },
                onFailure = {
                    _events.emit(UiEvent.ShowMessage(invalidMessage))
                }
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentId = FinanceCalculator.currentMonthId()
            repository.resetAllData(currentId)
            withContext(Dispatchers.Main) {
                _editingOtRequest.value = null
                _editingLoanRequest.value = null
                _selectedMonthId.value = currentId
                _activeTab.value = MainTab.OVERVIEW
            }
        }
    }

    fun emitMessage(msg: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage(msg))
        }
    }

    fun checkForUpdates(repoInput: String, silent: Boolean = false) {
        if (silent && repoInput.isBlank()) return
        viewModelScope.launch {
            if (!silent) {
                _updateStatus.value = UpdateCheckStatus.Checking
            }
            val result = AppUpdateChecker.checkLatestRelease(repoInput)
            if (silent) {
                if (result is UpdateCheckStatus.UpdateAvailable) {
                    _updateStatus.value = result
                }
            } else {
                _updateStatus.value = result
            }
        }
    }

    class Factory(private val repository: FinanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
                return FinanceViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
