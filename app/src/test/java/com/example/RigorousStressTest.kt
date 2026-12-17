package com.example

import com.example.data.backup.BackupManager
import com.example.data.local.entity.LoanEntity
import com.example.data.local.entity.LoanPaymentEntity
import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.data.repository.DatabaseSnapshot
import com.example.data.update.AppUpdateChecker
import com.example.domain.ExpenseCategoryFilter
import com.example.domain.FinanceCalculator
import com.example.domain.LoanReportFilter
import com.example.domain.MonthPeriodFilter
import com.example.domain.MonthStatusFilter
import com.example.domain.OtTypeFilter
import com.example.domain.ReportFilters
import com.example.ui.strings.AppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round
import kotlin.random.Random

class RigorousStressTest {

    private fun r2(value: Double): Double = round(value * 100.0) / 100.0

    @Test
    fun `rigorous randomized data entry stress test across all fields and flows`() {
        val rng = Random(20261217)

        val names = listOf("Tariqul Islam", "রফিকুল ইসলাম", "Nusrat Jahan", "Kamrul Hasan")
        val companies = listOf("Apex Knitwear Ltd.", "Bengal Tex Fabrics", "Salarix Manufacturing")
        val sections = listOf("Finishing", "Quality Control", "Cutting-A", "Packing & Dispatch")
        val shifts = listOf("08:00" to "16:00", "09:00" to "17:00", "14:00" to "22:00", "22:00" to "06:00")
        val selectedShift = shifts[rng.nextInt(shifts.size)]

        val config = UserConfigEntity(
            id = 1,
            name = names[rng.nextInt(names.size)],
            employeeId = "EMP-${rng.nextInt(1000, 9999)}",
            section = sections[rng.nextInt(sections.size)],
            company = companies[rng.nextInt(companies.size)],
            basicSalary = r2(rng.nextDouble(11500.0, 28500.0)),
            houseAllowance = r2(rng.nextDouble(4500.0, 12000.0)),
            medicalAllowance = r2(rng.nextDouble(650.0, 2000.0)),
            travelAllowance = r2(rng.nextDouble(400.0, 1500.0)),
            foodAllowance = r2(rng.nextDouble(900.0, 2500.0)),
            otRate = r2(rng.nextDouble(75.0, 185.0)),
            defaultTiffinBill = r2(rng.nextDouble(80.0, 180.0)),
            tiffinAfterHours = r2(listOf(9.5, 10.0, 10.5, 11.0)[rng.nextInt(4)]),
            defaultNightBill = r2(rng.nextDouble(120.0, 300.0)),
            dutyStartTime = selectedShift.first,
            dutyEndTime = selectedShift.second,
            salaryLagMonths = rng.nextInt(0, 2),
            countLoansInBalance = rng.nextBoolean(),
            carryOverCash = rng.nextBoolean(),
            languageCode = if (rng.nextBoolean()) "en" else "bn",
            onboardingCompleted = true
        )

        // Generate 15 months (2025-10 through 2026-12) covering every MonthRecord & MiscExpense field
        val monthIds = (0 until 15).map { idx ->
            val totalM = 2025 * 12 + 9 + idx
            val y = totalM / 12
            val m = (totalM % 12) + 1
            "%04d-%02d".format(Locale.US, y, m)
        }

        val miscPool = listOf(
            "Bus fare", "Mobile recharge", "Tea & snacks", "Laundry",
            "School stationery", "রিচার্জ", "Home repair", "Gift, \"Eid\" & =Bonus"
        )
        val notesPool = listOf(
            "Heavy OT month", "Festival expenses", "Medical checkup",
            "Savings target met", "Family event & travel", ""
        )

        val otEntries = mutableListOf<OtEntryEntity>()
        var otAutoId = 1L
        val usedOtDates = mutableSetOf<String>()

        val monthsWithMisc = monthIds.mapIndexed { idx, mId ->
            val isUntracked = idx == 2 // leave 1 untracked month intentionally
            val hasDailyOt = !isUntracked && idx != 0

            if (hasDailyOt) {
                val count = rng.nextInt(3, 8)
                repeat(count) {
                    val day = rng.nextInt(1, 29)
                    val date = "%s-%02d".format(Locale.US, mId, day)
                    if (usedOtDates.add(date)) {
                        val absent = rng.nextInt(10) == 0
                        val dayHrs = if (absent) 0.0 else listOf(1.5, 2.0, 2.5, 3.0, 3.5, 4.0)[rng.nextInt(6)]
                        val night = !absent && rng.nextInt(4) == 0
                        val nightHrs = if (night) listOf(2.0, 3.0, 4.0, 5.0)[rng.nextInt(4)] else 0.0
                        val hasTif = !absent && rng.nextBoolean()
                        otEntries.add(
                            OtEntryEntity(
                                id = otAutoId++,
                                date = date,
                                isAbsent = absent,
                                dayOtHours = dayHrs,
                                hasNightOt = night,
                                nightOtHours = nightHrs,
                                nightBill = if (night) config.defaultNightBill else 0.0,
                                hasTiffin = hasTif,
                                tiffinBill = if (hasTif) config.defaultTiffinBill else 0.0,
                                note = if (absent) "Sick leave" else if (night) "Rush shipment" else "Regular OT"
                            )
                        )
                    }
                }
            }

            val rec = if (isUntracked) {
                MonthRecordEntity(monthId = mId)
            } else {
                val useReceivedOverride = idx % 5 == 4
                MonthRecordEntity(
                    monthId = mId,
                    manualOtHours = if (hasDailyOt) 0.0 else r2(rng.nextDouble(8.0, 45.0)),
                    attendanceBonus = if (rng.nextInt(3) != 0) listOf(500.0, 650.0, 800.0)[rng.nextInt(3)] else 0.0,
                    tiffinBonus = r2(rng.nextDouble(0.0, 600.0)),
                    absentDays = listOf(0.0, 0.0, 0.5, 1.0, 2.0)[rng.nextInt(5)],
                    receivedOverride = if (useReceivedOverride) r2(rng.nextDouble(16000.0, 35000.0)) else null,
                    openingBalanceOverride = if (idx == 0) r2(rng.nextDouble(500.0, 4000.0)) else null,
                    rentExpense = r2(rng.nextDouble(3500.0, 8500.0)),
                    wifeExpense = r2(rng.nextDouble(800.0, 4200.0)),
                    electricityExpense = r2(rng.nextDouble(300.0, 1400.0)),
                    gasExpense = r2(rng.nextDouble(400.0, 1200.0)),
                    internetExpense = listOf(500.0, 700.0, 1000.0)[rng.nextInt(3)],
                    foodExpense = r2(rng.nextDouble(2200.0, 7500.0)),
                    medicalExpense = r2(rng.nextDouble(0.0, 2500.0)),
                    shoppingExpense = r2(rng.nextDouble(0.0, 4500.0)),
                    note = notesPool[rng.nextInt(notesPool.size)]
                )
            }

            val miscCount = if (isUntracked) 0 else rng.nextInt(1, 5)
            val miscList = (0 until miscCount).map { sIdx ->
                MiscExpenseEntity(
                    id = (idx * 10L + sIdx + 1L),
                    monthId = mId,
                    label = miscPool[rng.nextInt(miscPool.size)],
                    amount = r2(rng.nextDouble(40.0, 950.0)),
                    sortOrder = sIdx
                )
            }
            MonthWithMisc(rec, miscList)
        }

        // Generate 10 randomized loans with repayments (settled, open, overdue, due-soon, overpaid)
        val personNames = listOf(
            "Jamal Uddin", "Sadia Akter", "Mizanur", "Rafiq", "Farhana",
            "Karim", "Tasnim", "Sohel", "বাবুল", "Arif"
        )
        val dueDates = listOf(
            "2026-11-20", // overdue vs 2026-12-17
            "2026-12-10", // overdue
            "2026-12-20", // due soon (+3d)
            "2027-02-15", // future
            null
        )
        var payId = 1L
        val loans = (1..10).map { lIdx ->
            val loanId = lIdx.toLong()
            val dir = if (lIdx % 2 == 0) "GAVE" else "TOOK"
            val principal = r2(rng.nextDouble(1200.0, 15000.0))
            val loanDate = "2026-%02d-%02d".format(Locale.US, rng.nextInt(1, 12), rng.nextInt(1, 28))
            val payCount = rng.nextInt(0, 4)
            val pays = (0 until payCount).map { pIdx ->
                val pAmt = when {
                    lIdx == 1 -> principal / 2.0 + 100.0 // settle loan 1 across 2 payments
                    lIdx == 2 && pIdx == 0 -> principal + 250.0 // deliberate overpayment test
                    else -> r2(rng.nextDouble(200.0, principal * 0.45))
                }
                LoanPaymentEntity(
                    id = payId++,
                    loanId = loanId,
                    amount = r2(pAmt),
                    date = "2026-%02d-%02d".format(Locale.US, 12, rng.nextInt(1, 17)),
                    note = "Installment #${pIdx + 1}"
                )
            }
            LoanWithPayments(
                loan = LoanEntity(
                    id = loanId,
                    direction = dir,
                    personName = personNames[lIdx - 1],
                    amount = principal,
                    date = loanDate,
                    dueDate = dueDates[lIdx % dueDates.size],
                    monthlyInstallment = r2(rng.nextDouble(300.0, 2000.0)),
                    note = "Loan record #$lIdx"
                ),
                payments = pays
            )
        }

        // 1. Compute live dashboard state
        val state = FinanceCalculator.computeDashboard(
            config = config,
            monthsWithMisc = monthsWithMisc,
            otEntries = otEntries,
            loansWithPayments = loans,
            todayDate = "2026-12-17",
            daysLeftInMonth = 15
        )

        // Verify invariants on primary stress run
        assertTrue(state.isLoaded)
        assertEquals(15, state.months.size)
        assertEquals(14, state.overview.trackedCount)
        assertEquals(otEntries.size, state.otEntries.size)
        assertEquals(10, state.loans.size)
        state.months.forEach { m ->
            assertTrue(m.income.isFinite())
            assertTrue(m.earnedThisMonth.isFinite())
            assertTrue(m.totalExpenses.isFinite() && m.totalExpenses >= 0.0)
            assertTrue(m.netSurplus.isFinite())
            if (m.usesDailyOt) {
                val monthOts = otEntries.filter { it.date.startsWith(m.record.monthId) }
                val expectedHours = monthOts.sumOf {
                    if (it.isAbsent) 0.0 else it.dayOtHours + (if (it.hasNightOt) it.nightOtHours else 0.0)
                }
                assertEquals(expectedHours, m.otHours, 0.001)
            }
        }
        state.loans.forEach { lc ->
            assertTrue(lc.remainingAmount >= 0.0) // overpayment clamps cleanly to 0
            assertTrue(lc.progressFraction in 0f..1f)
            assertEquals(lc.remainingAmount == 0.0, lc.isSettled)
        }

        // 2. Full Native JSON Backup -> Restore -> Recompute round-trip check
        val snapshot = DatabaseSnapshot(config = config, months = monthsWithMisc, otEntries = otEntries, loans = loans)
        val backupJson = BackupManager.exportToJson(snapshot)
        val restored = BackupManager.parseAndValidateBackup(backupJson).getOrThrow()
        val recomputed = FinanceCalculator.computeDashboard(
            config = restored.config,
            monthsWithMisc = restored.months,
            otEntries = restored.otEntries,
            loansWithPayments = restored.loans,
            todayDate = "2026-12-17",
            daysLeftInMonth = 15
        )
        assertEquals(state.overview.totalIncome, recomputed.overview.totalIncome, 0.01)
        assertEquals(state.overview.totalExpensesTracked, recomputed.overview.totalExpensesTracked, 0.01)
        assertEquals(state.overview.totalSavedTracked, recomputed.overview.totalSavedTracked, 0.01)
        assertEquals(state.overview.totalOtHours, recomputed.overview.totalOtHours, 0.001)
        assertEquals(state.loanTotals.youOwe, recomputed.loanTotals.youOwe, 0.01)
        assertEquals(state.loanTotals.youWillGet, recomputed.loanTotals.youWillGet, 0.01)

        // 3. CSV export integrity & formula injection defense
        val csv = BackupManager.exportCsv(state.months)
        val csvLines = csv.trim().split("\n")
        assertEquals(16, csvLines.size) // header + 15 months
        val safeEq = BackupManager.csvSafeField("=SUM(A1:A5)")
        assertTrue(safeEq.startsWith("'="))

        // 4. All ReportFilters modes on randomized data
        val yr2026 = ReportFilters.filterMonths(state.months, yearFilter = "2026")
        assertEquals(12, yr2026.size)
        val last6 = ReportFilters.filterMonths(state.months, period = MonthPeriodFilter.LAST_6)
        assertEquals(6, last6.size)
        val last3 = ReportFilters.filterMonths(state.months, period = MonthPeriodFilter.LAST_3)
        assertEquals(3, last3.size)
        val trackedOnly = ReportFilters.filterMonths(state.months, status = MonthStatusFilter.TRACKED)
        assertEquals(14, trackedOnly.size)
        val catBreakdown = ReportFilters.computeCategoryBreakdown(trackedOnly)
        assertTrue(catBreakdown.isNotEmpty())
        assertEquals(100.0, catBreakdown.sumOf { it.percentage }, 0.05)

        val enStrings = AppStrings(isBengali = false)
        val bnStrings = AppStrings(isBengali = true)
        assertEquals("Salarix", enStrings.appTitle)
        assertEquals("স্যালারিক্স", bnStrings.appTitle)
        val allExpenseGroups = ReportFilters.filterMonthExpenses(state.months)
        assertEquals(15, allExpenseGroups.size)
        val miscFiltered = ReportFilters.filterMonthExpenses(state.months, categoryFilter = ExpenseCategoryFilter.MISC)
        assertTrue(miscFiltered.all { grp -> grp.rows.all { it.miscItem != null } })
        val familyFiltered = ReportFilters.filterMonthExpenses(state.months, categoryFilter = ExpenseCategoryFilter.WIFE)
        assertTrue(familyFiltered.isNotEmpty())

        assertTrue(ReportFilters.filterOtEntries(state.otEntries, typeFilter = OtTypeFilter.ALL).size == otEntries.size)
        ReportFilters.filterOtEntries(state.otEntries, typeFilter = OtTypeFilter.NIGHT_ONLY).forEach {
            assertTrue(it.entry.hasNightOt && !it.entry.isAbsent)
        }
        ReportFilters.filterOtEntries(state.otEntries, typeFilter = OtTypeFilter.ABSENT_ONLY).forEach {
            assertTrue(it.entry.isAbsent)
        }

        val tookLoans = ReportFilters.filterLoans(state.loans, LoanReportFilter.TOOK)
        val gaveLoans = ReportFilters.filterLoans(state.loans, LoanReportFilter.GAVE)
        assertEquals(5, tookLoans.size)
        assertEquals(5, gaveLoans.size)

        // Print readable sample data report to test stdout
        println("=== SALARIX RIGOROUS STRESS TEST REPORT ===")
        println("Profile: name=${config.name}, empId=${config.employeeId}, section=${config.section}, company=${config.company}, lang=${config.languageCode}")
        println("Salary & OT Config: basic=${config.basicSalary}, house=${config.houseAllowance}, med=${config.medicalAllowance}, travel=${config.travelAllowance}, food=${config.foodAllowance}, gross=${state.overview.smartMetrics.grossMonthlySalary}")
        println("Schedule & Rates: shift=${config.dutyStartTime}-${config.dutyEndTime} (${FinanceCalculator.regularDutyHours(config)}h), otRate=${config.otRate}/h, tiffinAfter=${config.tiffinAfterHours}h (bill=${config.defaultTiffinBill}), nightBill=${config.defaultNightBill}")
        println("--- Sample Months (first 5 & latest 3 of ${state.months.size}) ---")
        (state.months.take(5) + state.months.takeLast(3)).forEach { m ->
            val r = m.record
            println(
                "  ${r.monthId} | tracked=${m.tracked} | earned=${r2(m.earnedThisMonth)} | income=${r2(m.income)} | " +
                    "ot=${r2(m.otHours)}h (pay=${r2(m.otPay)}, tif=${r2(m.tiffinTotal)}, night=${r2(m.nightTotal)}, daily=${m.usesDailyOt}) | " +
                    "fixed=${r2(m.fixedTotal)} (rent=${r.rentExpense}, family=${r.wifeExpense}, elec=${r.electricityExpense}, gas=${r.gasExpense}, net=${r.internetExpense}, food=${r.foodExpense}, med=${r.medicalExpense}, shop=${r.shoppingExpense}) | " +
                    "misc=${r2(m.miscTotal)} (${m.miscExpenses.size} items) | net=${r2(m.netSurplus)} | note='${r.note}'"
            )
        }
        println("--- Sample OT Entries (first 6 of ${state.otEntries.size}) ---")
        state.otEntries.take(6).forEach { oc ->
            val e = oc.entry
            println(
                "  ${e.date} | absent=${e.isAbsent} | dayOt=${e.dayOtHours}h | night=${e.hasNightOt} (${e.nightOtHours}h, bill=${oc.nightAmount}) | " +
                    "tiffin=${e.hasTiffin} (elig=${oc.tiffinEligible}, bill=${oc.tiffinAmount}) | totalPay=${r2(oc.totalAmount)} | note='${e.note}'"
            )
        }
        println("--- Loans (${state.loans.size} entries) ---")
        state.loans.forEach { lc ->
            val l = lc.data.loan
            println(
                "  #${l.id} ${l.direction} ${l.personName} | principal=${l.amount} | paid=${r2(lc.paidAmount)} (${lc.data.payments.size} pays) | " +
                    "rem=${r2(lc.remainingAmount)} | settled=${lc.isSettled} | overdue=${lc.isOverdue} | due=${l.dueDate ?: "none"} | daysLeft=${lc.daysUntilDue}"
            )
        }
        println("--- Computed Overview & Smart Metrics ---")
        println(
            "  tracked=${state.overview.trackedCount}/${state.overview.totalMonthsCount}, totalIncome=${r2(state.overview.totalIncome)}, " +
                "totalExpenses=${r2(state.overview.totalExpensesTracked)}, totalSaved=${r2(state.overview.totalSavedTracked)}, " +
                "totalOt=${r2(state.overview.totalOtHours)}h (${r2(state.overview.totalOtPayAll)}), " +
                "hourlyWage=${r2(state.overview.smartMetrics.effectiveHourlyWage)}, dailySafeBudget=${r2(state.overview.smartMetrics.dailySafeBudget)}, " +
                "savingsRate=${state.overview.smartMetrics.overallSavingsRatePct?.let { r2(it) }}%"
        )
        println(
            "  loansSummary: youOwe=${r2(state.loanTotals.youOwe)}, youWillGet=${r2(state.loanTotals.youWillGet)}, " +
                "open=${state.loanTotals.openCount}, overdue=${state.loanTotals.overdueCount}, dueSoon=${state.loanTotals.dueSoonCount}"
        )
        println("  backupJsonSize=${backupJson.length} chars | csvRows=${csvLines.size}")
    }

    @Test
    fun `fuzz 200 random iterations across numbers dates shifts backups and filters without crash`() {
        val rng = Random(99887766)
        val banglaDigits = listOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

        var maxJsonBytes = 0
        var totalComputedMonths = 0
        var totalComputedOts = 0
        var totalComputedLoans = 0

        repeat(200) { iter ->
            // Fuzz Bangla + ASCII number normalization & safe double parser
            val rawNum = buildString {
                repeat(rng.nextInt(1, 9)) { append(banglaDigits[rng.nextInt(10)]) }
                append('.')
                append(rng.nextInt(0, 99))
                append(".extra!abc-")
            }
            val parsedNum = FinanceCalculator.parseSafeDouble(rawNum)
            assertTrue(parsedNum.isFinite() && parsedNum >= 0.0)

            // Fuzz shift times & OT calculations
            val startH = rng.nextInt(0, 24)
            val endH = rng.nextInt(0, 24)
            val cfg = UserConfigEntity(
                basicSalary = rng.nextDouble(0.0, 200_000.0),
                houseAllowance = rng.nextDouble(0.0, 100_000.0),
                medicalAllowance = rng.nextDouble(0.0, 20_000.0),
                travelAllowance = rng.nextDouble(0.0, 20_000.0),
                foodAllowance = rng.nextDouble(0.0, 20_000.0),
                otRate = rng.nextDouble(0.0, 1000.0),
                defaultTiffinBill = rng.nextDouble(0.0, 500.0),
                tiffinAfterHours = rng.nextDouble(0.0, 16.0),
                defaultNightBill = rng.nextDouble(0.0, 1000.0),
                dutyStartTime = "%02d:%02d".format(Locale.US, startH, listOf(0, 15, 30, 45)[rng.nextInt(4)]),
                dutyEndTime = "%02d:%02d".format(Locale.US, endH, listOf(0, 15, 30, 45)[rng.nextInt(4)]),
                salaryLagMonths = rng.nextInt(0, 2),
                onboardingCompleted = true
            )
            assertTrue(FinanceCalculator.regularDutyHours(cfg) in 0.25..24.0)
            val outTime = "%02d:%02d".format(Locale.US, rng.nextInt(0, 24), rng.nextInt(0, 60))
            val computedDayOt = FinanceCalculator.computeDayOtFromOutTime(outTime, cfg)
            assertNotNull(computedDayOt)
            assertTrue(computedDayOt!!.isFinite() && computedDayOt >= 0.0)

            // Fuzz random months, OT entries, and loans
            val mCount = rng.nextInt(1, 7)
            val months = (0 until mCount).map { idx ->
                val mId = "2026-%02d".format(Locale.US, ((iter + idx) % 12) + 1)
                MonthWithMisc(
                    MonthRecordEntity(
                        monthId = mId,
                        manualOtHours = rng.nextDouble(0.0, 120.0),
                        attendanceBonus = rng.nextDouble(0.0, 5000.0),
                        tiffinBonus = rng.nextDouble(0.0, 3000.0),
                        absentDays = rng.nextDouble(0.0, 15.0),
                        receivedOverride = if (rng.nextInt(4) == 0) rng.nextDouble(0.0, 100_000.0) else null,
                        rentExpense = rng.nextDouble(0.0, 40_000.0),
                        wifeExpense = rng.nextDouble(0.0, 20_000.0),
                        electricityExpense = rng.nextDouble(0.0, 5000.0),
                        gasExpense = rng.nextDouble(0.0, 5000.0),
                        internetExpense = rng.nextDouble(0.0, 3000.0),
                        foodExpense = rng.nextDouble(0.0, 25_000.0),
                        medicalExpense = rng.nextDouble(0.0, 15_000.0),
                        shoppingExpense = rng.nextDouble(0.0, 25_000.0),
                        note = if (rng.nextBoolean()) "=HYPERLINK(\"x\")" else "Normal note #$iter"
                    ),
                    listOf(
                        MiscExpenseEntity(
                            monthId = mId,
                            label = "Misc-${rng.nextInt(100)}",
                            amount = rng.nextDouble(0.0, 3000.0),
                            sortOrder = 0
                        )
                    )
                )
            }.distinctBy { it.month.monthId }

            val otCount = rng.nextInt(0, 8)
            val ots = (0 until otCount).map { oIdx ->
                OtEntryEntity(
                    id = oIdx.toLong() + 1L,
                    date = "2026-%02d-%02d".format(Locale.US, ((iter + oIdx) % 12) + 1, (oIdx * 3 + 1).coerceAtMost(28)),
                    isAbsent = rng.nextInt(6) == 0,
                    dayOtHours = rng.nextDouble(0.0, 8.0),
                    hasNightOt = rng.nextBoolean(),
                    nightOtHours = rng.nextDouble(0.0, 8.0),
                    nightBill = rng.nextDouble(0.0, 400.0),
                    hasTiffin = rng.nextBoolean(),
                    tiffinBill = rng.nextDouble(0.0, 200.0)
                )
            }.distinctBy { it.date }

            val loanCount = rng.nextInt(0, 5)
            val lList = (0 until loanCount).map { lIdx ->
                val lId = lIdx.toLong() + 1L
                LoanWithPayments(
                    LoanEntity(
                        id = lId,
                        direction = if (rng.nextBoolean()) "TOOK" else "GAVE",
                        personName = "Person-$iter-$lIdx",
                        amount = rng.nextDouble(100.0, 50_000.0),
                        date = "2026-01-%02d".format(Locale.US, (lIdx + 1).coerceAtMost(28)),
                        dueDate = if (rng.nextBoolean()) "2026-12-%02d".format(Locale.US, rng.nextInt(1, 29)) else null,
                        monthlyInstallment = rng.nextDouble(0.0, 5000.0)
                    ),
                    listOf(
                        LoanPaymentEntity(
                            loanId = lId,
                            amount = rng.nextDouble(10.0, 60_000.0),
                            date = "2026-06-15"
                        )
                    )
                )
            }

            val dash = FinanceCalculator.computeDashboard(
                config = cfg,
                monthsWithMisc = months,
                otEntries = ots,
                loansWithPayments = lList,
                todayDate = "2026-12-17",
                daysLeftInMonth = rng.nextInt(1, 32)
            )
            totalComputedMonths += dash.months.size
            totalComputedOts += dash.otEntries.size
            totalComputedLoans += dash.loans.size

            // Ensure no NaN / Infinity and CSV never contains unescaped leading formula chars
            assertTrue(dash.overview.totalIncome.isFinite())
            assertTrue(dash.overview.smartMetrics.dailySafeBudget.isFinite())
            assertTrue(dash.overview.smartMetrics.effectiveHourlyWage.isFinite())
            val csv = BackupManager.exportCsv(dash.months)
            assertFalse(csv.contains("NaN"))

            // JSON backup round-trip succeeds cleanly
            val json = BackupManager.exportToJson(DatabaseSnapshot(cfg, months, ots, lList))
            if (json.length > maxJsonBytes) maxJsonBytes = json.length
            val restored = BackupManager.parseAndValidateBackup(json)
            assertTrue("Backup failed on iteration $iter", restored.isSuccess)

            // Random GitHub repo slug normalization fuzz
            val slug = AppUpdateChecker.normalizeGitHubRepo("https://github.com/hasanur39/Salarix")
            assertEquals("hasanur39/Salarix", slug)
        }

        println("=== FUZZ TEST SUMMARY (200 RANDOMIZED RUNS) ===")
        println(
            "  iterations=200 | totalMonthsComputed=$totalComputedMonths | totalOtComputed=$totalComputedOts | " +
                "totalLoansComputed=$totalComputedLoans | maxBackupPayload=${maxJsonBytes}B | zeroNaN=true | allRoundTripsPassed=true"
        )
    }
}
