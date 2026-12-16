package com.example

import com.example.data.backup.BackupManager
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.FinanceCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceUnitTest {

    @Test
    fun `backup manager validates legacy json and rejects malformed payloads`() {
        val legacyJson = """
            {
              "p": {"name": "Rahim", "id": "42", "section": "QC", "company": "ABC"},
              "s": {"basic": 10000, "house": 5000, "med": 750, "travel": 450, "food": 1250, "rate": 85, "lag": 1},
              "months": [{"id": "2026-10", "ot": 10, "att": 500, "abs": 0, "fixed": {"rent": 4000, "wife": 1500, "elec": 500, "gas": 400, "net": 500, "food": 3000, "med": 0, "shop": 0}, "misc": [["Tea", 120]], "note": "Good"}],
              "ot": [{"date": "2026-10-05", "hrs": 3, "night": false, "tif": true, "tifAmt": 100, "note": "Busy"}],
              "loans": [{"dir": "took", "person": "Jamal", "amt": 2000, "date": "2026-10-02", "pays": [{"date": "2026-10-15", "amt": 500}]}],
              "lang": "bn"
            }
        """.trimIndent()

        val parsed = BackupManager.parseAndValidateBackup(legacyJson)
        assertTrue(parsed.isSuccess)
        val payload = parsed.getOrThrow()
        assertEquals("Rahim", payload.config.name)
        assertTrue(payload.config.onboardingCompleted)
        assertEquals("bn", payload.config.languageCode)
        assertEquals(1500.0, payload.months[0].month.wifeExpense, 0.001)
        assertEquals(1, payload.otEntries.size)
        assertEquals(1, payload.loans.size)
        assertEquals(1, payload.loans[0].payments.size)

        val invalidResult = BackupManager.parseAndValidateBackup("{bad json")
        assertTrue(invalidResult.isFailure)
    }

    @Test
    fun `backup manager rejects oversized or invalid month format payloads`() {
        val badMonthJson = """
            {
              "s": {"basic": 10000},
              "months": [{"id": "not-a-month", "fixed": {}}]
            }
        """.trimIndent()
        val res = BackupManager.parseAndValidateBackup(badMonthJson)
        assertTrue(res.isFailure)
    }

    @Test
    fun `csv exporter neutralizes formula injection prefixes`() {
        val safe1 = BackupManager.csvSafeField("=CMD|'/C calc'!A0")
        val safe2 = BackupManager.csvSafeField("+SUM(1,2)")
        val safe3 = BackupManager.csvSafeField("-1+1")
        val safe4 = BackupManager.csvSafeField("@SUM(A1)")
        assertFalse(safe1.startsWith("="))
        assertTrue(safe1.startsWith("'="))
        assertEquals("\"'+SUM(1,2)\"", safe2)
        assertTrue(safe3.startsWith("'-"))
        assertTrue(safe4.startsWith("'@"))
    }

    @Test
    fun `linear finance calculator computes direct monthly salary and bangla digits`() {
        assertEquals("1250.5", FinanceCalculator.normalizeNumberInput("১২৫০.৫"))
        val config = UserConfigEntity(
            basicSalary = 12000.0,
            houseAllowance = 6000.0,
            medicalAllowance = 750.0,
            travelAllowance = 450.0,
            foodAllowance = 1250.0,
            otRate = 100.0,
            salaryLagMonths = 1,
            carryOverCash = true
        )
        val m1 = MonthWithMisc(
            month = MonthRecordEntity(monthId = "2026-10", rentExpense = 5000.0, receivedOverride = 20000.0),
            miscExpenses = emptyList()
        )
        val m2 = MonthWithMisc(
            month = MonthRecordEntity(monthId = "2026-11", rentExpense = 5000.0),
            miscExpenses = emptyList()
        )
        val ot = listOf(
            OtEntryEntity(date = "2026-10-12", dayOtHours = 4.0, hasTiffin = true, tiffinBill = 100.0)
        )
        val state = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = listOf(m1, m2),
            otEntries = ot,
            loansWithPayments = listOf(
                LoanWithPayments(
                    LoanEntity(id = 1, direction = "TOOK", personName = "A", amount = 1000.0, date = "2026-11-01"),
                    emptyList()
                )
            ),
            todayDate = "2026-11-15"
        )
        assertEquals(2, state.months.size)
        val oct = state.months[0]
        val nov = state.months[1]
        assertEquals(20950.0, oct.earnedThisMonth, 0.01) // 20450 gross + 400 OT + 100 tiffin
        assertEquals(20000.0, oct.income, 0.01) // receivedOverride honored if present
        assertEquals(15000.0, oct.closingBalance, 0.01) // 20000 - 5000
        assertEquals(20450.0, nov.income, 0.01) // direct monthly salary
        assertEquals(0.0, nov.openingBalance, 0.01) // no carry-over confusion
        assertEquals(15450.0, nov.netSurplus, 0.01) // 20450 - 5000 (loans kept separate)
        assertEquals(15450.0, nov.closingBalance, 0.01)
    }

    @Test
    fun `ot time calculator handles evening and past-midnight night shifts accurately`() {
        val config = UserConfigEntity(dutyStartTime = "08:00", dutyEndTime = "16:00", tiffinAfterHours = 10.0)
        assertEquals(8.0, FinanceCalculator.regularDutyHours(config), 0.001)
        assertEquals(2.0, FinanceCalculator.tiffinThresholdOtHours(config), 0.001)
        assertEquals(3.5, FinanceCalculator.computeDayOtFromOutTime("19:30", config) ?: 0.0, 0.001)
        assertEquals(10.0, FinanceCalculator.computeNightOtFromUntilTime("06:00", 4.0, config) ?: 0.0, 0.001)
    }

    @Test
    fun `native v2 backup export and import round-trip preserves all entities`() {
        val snapshot = com.example.data.repository.DatabaseSnapshot(
            config = UserConfigEntity(name = "Amina", basicSalary = 15000.0, otRate = 110.0, languageCode = "bn", onboardingCompleted = true),
            months = listOf(
                MonthWithMisc(
                    MonthRecordEntity(
                        monthId = "2026-12",
                        attendanceBonus = 500.0,
                        tiffinBonus = 350.0,
                        rentExpense = 4200.0,
                        wifeExpense = 1800.0,
                        note = "Year end"
                    ),
                    listOf(com.example.data.local.entity.MiscExpenseEntity(monthId = "2026-12", label = "Bus", amount = 300.0, sortOrder = 0))
                )
            ),
            otEntries = listOf(OtEntryEntity(date = "2026-12-03", dayOtHours = 3.0, hasTiffin = true, tiffinBill = 100.0)),
            loans = listOf(
                LoanWithPayments(
                    LoanEntity(id = 1, direction = "GAVE", personName = "Babul", amount = 2500.0, date = "2026-12-01"),
                    listOf(com.example.data.local.entity.LoanPaymentEntity(loanId = 1, amount = 500.0, date = "2026-12-05"))
                )
            )
        )
        val json = BackupManager.exportToJson(snapshot)
        val parsed = BackupManager.parseAndValidateBackup(json).getOrThrow()
        assertEquals("Amina", parsed.config.name)
        assertTrue(parsed.config.onboardingCompleted)
        assertEquals("bn", parsed.config.languageCode)
        assertEquals(500.0, parsed.months[0].month.attendanceBonus, 0.001)
        assertEquals(350.0, parsed.months[0].month.tiffinBonus, 0.001)
        assertEquals(1800.0, parsed.months[0].month.wifeExpense, 0.001)
        assertEquals(300.0, parsed.months[0].miscExpenses[0].amount, 0.001)
        assertEquals(1, parsed.otEntries.size)
        assertEquals("GAVE", parsed.loans[0].loan.direction)
        assertEquals(500.0, parsed.loans[0].payments[0].amount, 0.001)

        val dash = FinanceCalculator.computeDashboard(
            config = snapshot.config.copy(salaryLagMonths = 0),
            monthsWithMisc = snapshot.months,
            otEntries = snapshot.otEntries,
            loansWithPayments = emptyList(),
            todayDate = "2026-12-10"
        )
        assertEquals(500.0, dash.months[0].record.attendanceBonus, 0.001)
        assertEquals(450.0, dash.months[0].tiffinTotal, 0.001) // 350 month tiffinBonus + 100 OT tiffinBill
        assertEquals(15000.0 + 330.0 + 500.0 + 450.0, dash.months[0].earnedThisMonth, 0.001)
    }

    @Test
    fun `smart metrics compute daily safe budget hourly value due alerts and category deltas`() {
        val config = UserConfigEntity(
            basicSalary = 13000.0,
            houseAllowance = 6500.0,
            medicalAllowance = 750.0,
            travelAllowance = 550.0,
            foodAllowance = 0.0,
            otRate = 120.0,
            dutyStartTime = "08:00",
            dutyEndTime = "16:00",
            salaryLagMonths = 0,
            carryOverCash = false
        )
        // gross = 20800 -> 26 * 8 = 208 hrs -> effectiveHourlyWage = 100.0
        val m1 = MonthWithMisc(
            month = MonthRecordEntity(monthId = "2026-10", rentExpense = 6000.0, foodExpense = 4000.0),
            miscExpenses = emptyList()
        )
        val m2 = MonthWithMisc(
            month = MonthRecordEntity(monthId = "2026-11", rentExpense = 6000.0, foodExpense = 2000.0),
            miscExpenses = emptyList()
        )
        val loans = listOf(
            LoanWithPayments(
                LoanEntity(id = 1, direction = "TOOK", personName = "Karim", amount = 1000.0, date = "2026-11-01", dueDate = "2026-11-10"),
                emptyList()
            ),
            LoanWithPayments(
                LoanEntity(id = 2, direction = "GAVE", personName = "Sadia", amount = 2000.0, date = "2026-11-05", dueDate = "2026-11-18", monthlyInstallment = 500.0),
                emptyList()
            )
        )
        val state = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = listOf(m1, m2),
            otEntries = emptyList(),
            loansWithPayments = loans,
            todayDate = "2026-11-15",
            daysLeftInMonth = 16
        )

        val smart = state.overview.smartMetrics
        assertEquals(20800.0, smart.grossMonthlySalary, 0.01)
        assertEquals(100.0, smart.effectiveHourlyWage, 0.01)
        assertEquals(16, smart.daysLeftInCurrentMonth)
        // Nov net: 20800 - 8000 (exp) = 12800 -> / 16 = 800.0 (loans separate)
        assertEquals(800.0, smart.dailySafeBudget, 0.01)

        val nov = state.months[1]
        assertEquals(com.example.domain.model.FixedExpenseKey.RENT, nov.topCategoryKey)
        assertEquals(6000.0, nov.topCategoryAmount, 0.01)
        // Oct expenses = 10000, Nov expenses = 8000 -> delta = -20%
        assertEquals(-20.0, nov.expenseDeltaVsPrevPct ?: 0.0, 0.01)

        // Loans alerts: id=1 overdue by 5d (-5), id=2 due in 3d (+3) -> overdueCount=1, dueSoonCount=1
        assertEquals(1, state.loanTotals.overdueCount)
        assertEquals(1, state.loanTotals.dueSoonCount)
        assertEquals(-5, state.loans.find { it.data.loan.id == 1L }?.daysUntilDue)
        assertEquals(3, state.loans.find { it.data.loan.id == 2L }?.daysUntilDue)
        assertEquals(4, state.loans.find { it.data.loan.id == 2L }?.monthsLeftEstimate)
    }

    @Test
    fun `github update checker normalizes repo inputs compares versions and parses apk release asset`() {
        val checker = com.example.data.update.AppUpdateChecker
        assertEquals("hasanur39/Monthly-Finances-", checker.normalizeGitHubRepo(checker.DEFAULT_GITHUB_REPO))
        assertEquals("hasanur/my-finances", checker.normalizeGitHubRepo("hasanur/my-finances"))
        assertEquals("hasanur/my-finances", checker.normalizeGitHubRepo("https://github.com/hasanur/my-finances.git"))
        assertEquals("hasanur/my-finances", checker.normalizeGitHubRepo("https://github.com/hasanur/my-finances/releases"))
        assertEquals(null, checker.normalizeGitHubRepo("not a repo"))
        assertEquals(null, checker.normalizeGitHubRepo("onlyowner"))

        assertTrue(checker.isRemoteVersionNewer("1.0", "v1.0.1"))
        assertTrue(checker.isRemoteVersionNewer("1.0.2", "v1.0.10"))
        assertTrue(checker.isRemoteVersionNewer("1.9.9", "v2.0"))
        assertFalse(checker.isRemoteVersionNewer("1.0", "v1.0.0"))
        assertFalse(checker.isRemoteVersionNewer("1.0.5", "v1.0.4"))

        val releaseJson = """
            {
              "tag_name": "v1.0.12",
              "name": "My Finances v1.0.12",
              "body": "Improved UI & bug fixes",
              "html_url": "https://github.com/hasanur/my-finances/releases/tag/v1.0.12",
              "published_at": "2026-12-12T10:00:00Z",
              "assets": [
                {
                  "name": "checksums.txt",
                  "browser_download_url": "https://github.com/hasanur/my-finances/releases/download/v1.0.12/checksums.txt"
                },
                {
                  "name": "My-Finances-v1.0.12.apk",
                  "browser_download_url": "https://github.com/hasanur/my-finances/releases/download/v1.0.12/My-Finances-v1.0.12.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = checker.parseLatestReleaseJson(releaseJson, "hasanur/my-finances")
        assertTrue(parsed != null)
        assertEquals("v1.0.12", parsed!!.tagName)
        assertEquals("1.0.12", parsed.versionName)
        assertEquals("https://github.com/hasanur/my-finances/releases/download/v1.0.12/My-Finances-v1.0.12.apk", parsed.downloadUrl)
    }

    @Test
    fun `report filters filter months ot entries loans and recompute category breakdowns`() {
        val config = UserConfigEntity(
            basicSalary = 12000.0,
            houseAllowance = 6000.0,
            medicalAllowance = 0.0,
            travelAllowance = 0.0,
            foodAllowance = 0.0,
            otRate = 100.0,
            dutyStartTime = "08:00",
            dutyEndTime = "16:00",
            tiffinAfterHours = 10.0,
            salaryLagMonths = 0,
            carryOverCash = false
        )
        val months = listOf(
            MonthWithMisc(MonthRecordEntity(monthId = "2025-11", rentExpense = 5000.0, foodExpense = 2000.0), emptyList()),
            MonthWithMisc(MonthRecordEntity(monthId = "2026-01", rentExpense = 5000.0, foodExpense = 20000.0), emptyList()), // deficit
            MonthWithMisc(MonthRecordEntity(monthId = "2026-02", rentExpense = 4000.0, note = "Bonus month"), emptyList()),
            MonthWithMisc(MonthRecordEntity(monthId = "2026-03"), emptyList()) // untracked
        )
        val ot = listOf(
            OtEntryEntity(id = 1, date = "2026-01-10", dayOtHours = 3.0, hasTiffin = true, tiffinBill = 100.0, note = "Rush"),
            OtEntryEntity(id = 2, date = "2026-02-05", dayOtHours = 4.0, hasNightOt = true, nightOtHours = 4.0, nightBill = 200.0),
            OtEntryEntity(id = 3, date = "2026-02-12", isAbsent = true)
        )
        val loans = listOf(
            LoanWithPayments(LoanEntity(id = 1, direction = "TOOK", personName = "Hasan", amount = 2000.0, date = "2026-01-01", dueDate = "2026-01-20"), emptyList()),
            LoanWithPayments(LoanEntity(id = 2, direction = "GAVE", personName = "Nadia", amount = 1000.0, date = "2026-02-01"), listOf(com.example.data.local.entity.LoanPaymentEntity(loanId = 2, amount = 1000.0, date = "2026-02-10")))
        )
        val state = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = months,
            otEntries = ot,
            loansWithPayments = loans,
            todayDate = "2026-02-15"
        )

        val rf = com.example.domain.ReportFilters
        assertEquals(3, rf.filterMonths(state.months, period = com.example.domain.MonthPeriodFilter.LAST_3).size)
        assertEquals(3, rf.filterMonths(state.months, yearFilter = "2026").size)
        assertEquals(1, rf.filterMonths(state.months, status = com.example.domain.MonthStatusFilter.DEFICIT).size)
        assertEquals(2, rf.filterMonths(state.months, status = com.example.domain.MonthStatusFilter.SURPLUS).size)
        assertEquals(1, rf.filterMonths(state.months, query = "bonus").size)

        val febOnly = rf.filterMonths(state.months, yearFilter = "2026", query = "2026-02")
        val cats = rf.computeCategoryBreakdown(febOnly)
        assertEquals(1, cats.size)
        assertEquals(4000.0, cats[0].amount, 0.01)

        assertEquals(2, rf.filterOtEntries(state.otEntries, monthIdFilter = "2026-02").size)
        assertEquals(1, rf.filterOtEntries(state.otEntries, typeFilter = com.example.domain.OtTypeFilter.NIGHT_ONLY).size)
        assertEquals(1, rf.filterOtEntries(state.otEntries, typeFilter = com.example.domain.OtTypeFilter.ABSENT_ONLY).size)
        assertEquals(1, rf.filterOtEntries(state.otEntries, query = "rush").size)

        assertEquals(1, rf.filterLoans(state.loans, filter = com.example.domain.LoanReportFilter.OVERDUE).size)
        assertEquals(1, rf.filterLoans(state.loans, filter = com.example.domain.LoanReportFilter.SETTLED).size)
        assertEquals(1, rf.filterLoans(state.loans, query = "hasan").size)
    }

    @Test
    fun `user config starts with zero defaults and expense filter groups by month and category`() {
        val fresh = UserConfigEntity()
        assertEquals(0.0, fresh.basicSalary, 0.001)
        assertEquals(0.0, fresh.otRate, 0.001)
        assertEquals(0.0, fresh.defaultTiffinBill, 0.001)
        assertEquals(0.0, fresh.tiffinAfterHours, 0.001)
        assertEquals(0.0, fresh.defaultNightBill, 0.001)
        assertEquals("", fresh.dutyStartTime)
        assertEquals("", fresh.dutyEndTime)

        val months = listOf(
            MonthWithMisc(
                MonthRecordEntity(monthId = "2026-01", rentExpense = 5000.0, foodExpense = 2500.0),
                listOf(com.example.data.local.entity.MiscExpenseEntity(id = 1, monthId = "2026-01", label = "Bus", amount = 400.0))
            ),
            MonthWithMisc(
                MonthRecordEntity(monthId = "2026-02", rentExpense = 5000.0),
                listOf(com.example.data.local.entity.MiscExpenseEntity(id = 2, monthId = "2026-02", label = "Tea", amount = 150.0))
            )
        )
        val state = FinanceCalculator.computeDashboard(
            config = fresh.copy(basicSalary = 15000.0, salaryLagMonths = 0),
            monthsWithMisc = months,
            otEntries = emptyList(),
            loansWithPayments = emptyList(),
            todayDate = "2026-02-15"
        )
        val rf = com.example.domain.ReportFilters
        val allGroups = rf.filterMonthExpenses(state.months)
        assertEquals(2, allGroups.size)
        assertEquals("2026-02", allGroups[0].month.record.monthId)
        assertEquals(2, allGroups[0].rows.size)
        assertEquals(3, allGroups[1].rows.size)

        val miscOnly = rf.filterMonthExpenses(
            state.months,
            categoryFilter = com.example.domain.ExpenseCategoryFilter.MISC,
            query = "tea"
        )
        assertEquals(1, miscOnly.size)
        assertEquals(150.0, miscOnly[0].filteredExpenseTotal, 0.01)
    }

    @Test
    fun `family members expense label is translated in english and bengali`() {
        val enStrings = com.example.ui.strings.AppStrings(isBengali = false)
        val bnStrings = com.example.ui.strings.AppStrings(isBengali = true)
        assertEquals(
            "Family members expenses",
            enStrings.fixedExpenseName(com.example.domain.model.FixedExpenseKey.WIFE)
        )
        assertEquals(
            "পরিবারের সদস্যদের খরচ",
            bnStrings.fixedExpenseName(com.example.domain.model.FixedExpenseKey.WIFE)
        )
    }

    @Test
    fun `daysBetweenIsoDates stays exact across DST transitions`() {
        val prevTz = java.util.TimeZone.getDefault()
        try {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/New_York"))
            // 2026-03-08 is US spring-forward (23-hour day); 2026-11-01 is fall-back (25-hour day)
            assertEquals(2, FinanceCalculator.daysBetweenIsoDates("2026-03-07", "2026-03-09"))
            assertEquals(2, FinanceCalculator.daysBetweenIsoDates("2026-10-31", "2026-11-02"))
        } finally {
            java.util.TimeZone.setDefault(prevTz)
        }
    }

    @Test
    fun `computeDayOtFromOutTime wraps past midnight for evening and night shifts`() {
        val eveningShift = UserConfigEntity(dutyStartTime = "14:00", dutyEndTime = "22:00")
        assertEquals(3.5, FinanceCalculator.computeDayOtFromOutTime("01:30", eveningShift) ?: 0.0, 0.001)

        val nightShift = UserConfigEntity(dutyStartTime = "22:00", dutyEndTime = "06:00")
        assertEquals(2.0, FinanceCalculator.computeDayOtFromOutTime("08:00", nightShift) ?: 0.0, 0.001)
    }

    @Test
    fun `backup manager rejects impossible calendar dates and months`() {
        val badMonth = """
            {
              "s": {"basic": 10000},
              "months": [{"id": "2026-13", "fixed": {}}]
            }
        """.trimIndent()
        assertTrue(BackupManager.parseAndValidateBackup(badMonth).isFailure)

        val badOtDate = """
            {
              "s": {"basic": 10000},
              "ot": [{"date": "2026-02-30", "hrs": 2}]
            }
        """.trimIndent()
        assertTrue(BackupManager.parseAndValidateBackup(badOtDate).isFailure)

        val badDutyTime = """
            {
              "s": {"basic": 10000},
              "dutyStart": "25:99"
            }
        """.trimIndent()
        assertTrue(BackupManager.parseAndValidateBackup(badDutyTime).isFailure)
    }

    @Test
    fun `ot report filters handle reversed from and to dates`() {
        val config = UserConfigEntity(basicSalary = 12000.0, otRate = 100.0)
        val ot = listOf(
            OtEntryEntity(id = 1, date = "2026-04-05", dayOtHours = 2.0),
            OtEntryEntity(id = 2, date = "2026-04-12", dayOtHours = 3.0),
            OtEntryEntity(id = 3, date = "2026-04-20", dayOtHours = 4.0)
        )
        val state = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = emptyList(),
            otEntries = ot,
            loansWithPayments = emptyList(),
            todayDate = "2026-04-25"
        )
        val filtered = com.example.domain.ReportFilters.filterOtEntries(
            entries = state.otEntries,
            fromDate = "2026-04-15",
            toDate = "2026-04-01"
        )
        assertEquals(2, filtered.size)
        assertEquals(listOf("2026-04-12", "2026-04-05"), filtered.map { it.entry.date })
    }
}
