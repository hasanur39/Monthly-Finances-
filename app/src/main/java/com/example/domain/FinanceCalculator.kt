package com.example.domain

import com.example.data.local.entity.LoanWithPayments
import com.example.data.local.entity.MonthWithMisc
import com.example.data.local.entity.OtEntryEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.FixedExpenseKey
import com.example.domain.model.LoanComputed
import com.example.domain.model.LoanMonthCash
import com.example.domain.model.LoanTotals
import com.example.domain.model.MonthComputed
import com.example.domain.model.OtComputed
import com.example.domain.model.OverviewSummary
import com.example.domain.model.SmartInsightsMetrics
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

object FinanceCalculator {

    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun currentMonthId(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        return "%04d-%02d".format(Locale.US, y, m)
    }

    fun currentDateString(calendar: Calendar = Calendar.getInstance()): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(Locale.US, y, m, d)
    }

    fun daysLeftInCurrentMonth(calendar: Calendar = Calendar.getInstance()): Int {
        val todayDay = calendar.get(Calendar.DAY_OF_MONTH)
        val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (maxDays - todayDay + 1).coerceAtLeast(1)
    }

    fun daysAgoDateString(daysAgo: Int, calendar: Calendar = Calendar.getInstance()): String {
        val cal = calendar.clone() as Calendar
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return currentDateString(cal)
    }

    fun daysBetweenIsoDates(fromDate: String, toDate: String): Int? {
        val fromCal = parseIsoDateCalendar(fromDate) ?: return null
        val toCal = parseIsoDateCalendar(toDate) ?: return null
        val diffMs = toCal.timeInMillis - fromCal.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
    }

    private fun parseIsoDateCalendar(iso: String): Calendar? {
        val parts = iso.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return Calendar.getInstance().apply {
            set(y, m - 1, d, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun prevMonthId(monthId: String): String {
        val parts = monthId.split("-")
        if (parts.size != 2) return monthId
        var y = parts[0].toIntOrNull() ?: return monthId
        var m = parts[1].toIntOrNull() ?: return monthId
        m -= 1
        if (m < 1) {
            m = 12
            y -= 1
        }
        return "%04d-%02d".format(Locale.US, y, m)
    }

    fun nextMonthId(monthId: String): String {
        val parts = monthId.split("-")
        if (parts.size != 2) return monthId
        var y = parts[0].toIntOrNull() ?: return monthId
        var m = parts[1].toIntOrNull() ?: return monthId
        m += 1
        if (m > 12) {
            m = 1
            y += 1
        }
        return "%04d-%02d".format(Locale.US, y, m)
    }

    fun parseMinutes(timeStr: String?): Int? {
        if (timeStr.isNullOrBlank()) return null
        val parts = timeStr.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun regularDutyHours(config: UserConfigEntity): Double {
        val start = parseMinutes(config.dutyStartTime) ?: (8 * 60)
        val end = parseMinutes(config.dutyEndTime) ?: (16 * 60)
        var diff = (end - start) / 60.0
        if (diff <= 0.0) diff += 24.0
        return diff
    }

    fun tiffinThresholdOtHours(config: UserConfigEntity): Double {
        val after = if (config.tiffinAfterHours > 0.0) config.tiffinAfterHours else 10.0
        return max(0.0, after - regularDutyHours(config))
    }

    fun nightWindowHours(config: UserConfigEntity): Double {
        val start = parseMinutes(config.dutyStartTime) ?: (8 * 60)
        val end = parseMinutes(config.dutyEndTime) ?: (16 * 60)
        return ((1440 - end + start).coerceAtLeast(0)) / 60.0
    }

    fun computeDayOtFromOutTime(outTime: String, config: UserConfigEntity): Double? {
        val outMin = parseMinutes(outTime) ?: return null
        val dutyEnd = parseMinutes(config.dutyEndTime) ?: (16 * 60)
        val raw = (outMin - dutyEnd) / 60.0
        return max(0.0, (raw * 4.0).roundToLong() / 4.0)
    }

    fun computeNightOtFromUntilTime(
        untilTime: String,
        dayOtHours: Double,
        config: UserConfigEntity
    ): Double? {
        val outMin = parseMinutes(untilTime) ?: return null
        val dutyEnd = parseMinutes(config.dutyEndTime) ?: (16 * 60)
        val dutyStart = parseMinutes(config.dutyStartTime) ?: (8 * 60)
        val endMin = if (outMin >= 720) outMin else 1440 + min(outMin, dutyStart)
        val startMin = dutyEnd + dayOtHours * 60.0
        val raw = (endMin - startMin) / 60.0
        return max(0.0, (raw * 4.0).roundToLong() / 4.0)
    }

    fun computeOtEntry(entry: OtEntryEntity, config: UserConfigEntity): OtComputed {
        val totalHours = if (entry.isAbsent) {
            0.0
        } else {
            entry.dayOtHours + if (entry.hasNightOt) entry.nightOtHours else 0.0
        }
        val threshold = tiffinThresholdOtHours(config)
        val eligible = totalHours > 0.0 && totalHours >= threshold
        val tiffinAmt = if (eligible && entry.hasTiffin) entry.tiffinBill else 0.0
        val nightAmt = if (entry.hasNightOt && !entry.isAbsent) entry.nightBill else 0.0
        val pay = totalHours * config.otRate + tiffinAmt + nightAmt
        return OtComputed(
            entry = entry,
            totalHours = totalHours,
            tiffinEligible = eligible,
            tiffinAmount = tiffinAmt,
            nightAmount = nightAmt,
            totalAmount = pay
        )
    }

    /**
     * Computes all dashboard, monthly, OT, loan, and smart advisor metrics in a single O(M + O + L + P) linear pass.
     */
    fun computeDashboard(
        config: UserConfigEntity,
        monthsWithMisc: List<MonthWithMisc>,
        otEntries: List<OtEntryEntity>,
        loansWithPayments: List<LoanWithPayments>,
        todayDate: String = currentDateString(),
        daysLeftInMonth: Int = daysLeftInCurrentMonth()
    ): FinanceDashboardState {
        val computedOt = otEntries.map { computeOtEntry(it, config) }
        val otByMonth = computedOt.groupBy { it.entry.date.take(7) }

        val loanCashInByMonth = mutableMapOf<String, Double>()
        val loanCashOutByMonth = mutableMapOf<String, Double>()
        val loanMonthsSet = mutableSetOf<String>()

        var oweTotal = 0.0
        var getTotal = 0.0
        var openCount = 0
        var overdueCount = 0
        var dueSoonCount = 0

        val computedLoans = loansWithPayments.map { lwp ->
            val loan = lwp.loan
            val loanMonth = loan.date.take(7)
            if (loanMonth.length == 7) {
                loanMonthsSet.add(loanMonth)
                if (loan.direction == "TOOK") {
                    loanCashInByMonth[loanMonth] = (loanCashInByMonth[loanMonth] ?: 0.0) + loan.amount
                } else {
                    loanCashOutByMonth[loanMonth] = (loanCashOutByMonth[loanMonth] ?: 0.0) + loan.amount
                }
            }

            var paid = 0.0
            lwp.payments.forEach { p ->
                paid += p.amount
                val pMonth = p.date.take(7)
                if (pMonth.length == 7) {
                    loanMonthsSet.add(pMonth)
                    if (loan.direction == "TOOK") {
                        loanCashOutByMonth[pMonth] = (loanCashOutByMonth[pMonth] ?: 0.0) + p.amount
                    } else {
                        loanCashInByMonth[pMonth] = (loanCashInByMonth[pMonth] ?: 0.0) + p.amount
                    }
                }
            }

            val remaining = max(0.0, loan.amount - paid)
            if (remaining > 0.0) openCount++
            if (loan.direction == "TOOK") oweTotal += remaining else getTotal += remaining

            val progress = if (loan.amount > 0.0) min(1f, (paid / loan.amount).toFloat()) else 0f
            val daysUntil = if (remaining > 0.0 && !loan.dueDate.isNullOrBlank()) {
                daysBetweenIsoDates(todayDate, loan.dueDate)
            } else null
            val overdue = remaining > 0.0 && !loan.dueDate.isNullOrBlank() && loan.dueDate < todayDate
            if (overdue) {
                overdueCount++
            } else if (daysUntil != null && daysUntil in 0..7) {
                dueSoonCount++
            }
            val monthsLeft = if (loan.monthlyInstallment > 0.0 && remaining > 0.0) {
                ceil(remaining / loan.monthlyInstallment).toInt()
            } else 0

            LoanComputed(
                data = lwp,
                paidAmount = paid,
                remainingAmount = remaining,
                progressFraction = progress,
                isSettled = remaining == 0.0,
                isOverdue = overdue,
                daysUntilDue = daysUntil,
                monthsLeftEstimate = monthsLeft
            )
        }.sortedWith(
            compareByDescending<LoanComputed> { it.remainingAmount > 0.0 }
                .thenByDescending { it.isOverdue }
                .thenByDescending { it.data.loan.date }
        )

        val loanTotals = LoanTotals(
            youOwe = oweTotal,
            youWillGet = getTotal,
            netPosition = getTotal - oweTotal,
            openCount = openCount,
            overdueCount = overdueCount,
            dueSoonCount = dueSoonCount
        )

        val loanMonthlyCash = loanMonthsSet.sortedDescending().map { mId ->
            LoanMonthCash(
                monthId = mId,
                cashIn = loanCashInByMonth[mId] ?: 0.0,
                cashOut = loanCashOutByMonth[mId] ?: 0.0
            )
        }

        val sortedMonths = monthsWithMisc.sortedBy { it.month.monthId }
        val gross = config.basicSalary +
            config.houseAllowance +
            config.medicalAllowance +
            config.travelAllowance +
            config.foodAllowance

        // Precompute earned amount per month in O(M)
        val earnedByMonth = HashMap<String, Double>(sortedMonths.size)
        val otDetailsByMonth = HashMap<String, Triple<Double, Double, Pair<Double, Boolean>>>(sortedMonths.size)

        sortedMonths.forEach { mwm ->
            val m = mwm.month
            val dailyList = otByMonth[m.monthId].orEmpty()
            val usesDaily = dailyList.isNotEmpty()
            var otHours = m.manualOtHours
            var tifTotal = m.tiffinBonus
            var ngtTotal = 0.0
            if (usesDaily) {
                otHours = 0.0
                dailyList.forEach { ot ->
                    otHours += ot.totalHours
                    tifTotal += ot.tiffinAmount
                    ngtTotal += ot.nightAmount
                }
            }
            val otPay = otHours * config.otRate
            val ded = m.absentDays * config.basicSalary / 30.0
            val earned = gross + otPay + tifTotal + ngtTotal + m.attendanceBonus - ded
            earnedByMonth[m.monthId] = earned
            otDetailsByMonth[m.monthId] = Triple(otHours, otPay, (tifTotal + ngtTotal) to usesDaily)
        }

        // Single chronological pass for carry-over cash in hand & month-over-month deltas O(M)
        val closingByMonth = HashMap<String, Double>(sortedMonths.size)
        val computedMonths = ArrayList<MonthComputed>(sortedMonths.size)
        var lastTrackedExpenses: Double? = null

        sortedMonths.forEach { mwm ->
            val m = mwm.month
            val prevId = prevMonthId(m.monthId)
            val earned = earnedByMonth[m.monthId] ?: 0.0
            val details = otDetailsByMonth[m.monthId]!!
            val otHours = details.first
            val otPay = details.second
            val usesDaily = details.third.second
            val dailyList = otByMonth[m.monthId].orEmpty()
            val tifTotal = (if (usesDaily) dailyList.sumOf { it.tiffinAmount } else 0.0) + m.tiffinBonus
            val ngtTotal = if (usesDaily) dailyList.sumOf { it.nightAmount } else 0.0
            val ded = m.absentDays * config.basicSalary / 30.0

            val prevEarned = earnedByMonth[prevId]
            val hasPrev = config.salaryLagMonths != 1 || prevEarned != null
            val recvAuto = if (config.salaryLagMonths == 1) (prevEarned ?: 0.0) else earned
            val income = m.receivedOverride ?: recvAuto

            val fixedPairs = listOf(
                FixedExpenseKey.RENT to m.rentExpense,
                FixedExpenseKey.WIFE to m.wifeExpense,
                FixedExpenseKey.ELECTRICITY to m.electricityExpense,
                FixedExpenseKey.GAS to m.gasExpense,
                FixedExpenseKey.INTERNET to m.internetExpense,
                FixedExpenseKey.FOOD to m.foodExpense,
                FixedExpenseKey.MEDICAL to m.medicalExpense,
                FixedExpenseKey.SHOPPING to m.shoppingExpense
            )
            val fixedTotal = fixedPairs.sumOf { it.second }
            val sortedMisc = mwm.miscExpenses.sortedBy { it.sortOrder }
            val miscTotal = sortedMisc.sumOf { it.amount }
            val totalExp = fixedTotal + miscTotal

            val topFixed = fixedPairs.maxByOrNull { it.second }
            val topFixedAmt = topFixed?.second ?: 0.0
            val topIsMisc = miscTotal > topFixedAmt
            val topCatKey = if (topIsMisc) null else topFixed?.takeIf { it.second > 0.0 }?.first
            val topCatAmt = if (topIsMisc) miscTotal else topFixedAmt

            val lcIn = loanCashInByMonth[m.monthId] ?: 0.0
            val lcOut = loanCashOutByMonth[m.monthId] ?: 0.0
            val loanNet = if (config.countLoansInBalance) lcIn - lcOut else 0.0
            val net = income - totalExp + loanNet
            val tracked = totalExp > 0.0 && (m.receivedOverride != null || hasPrev)

            val prevClosing = closingByMonth[prevId]
            val carryAuto = if (config.carryOverCash && prevClosing != null) max(0.0, prevClosing) else 0.0
            val opening = m.openingBalanceOverride ?: carryAuto
            val closing = if (tracked) opening + net else opening
            closingByMonth[m.monthId] = closing

            val ratio = if (totalExp > 0.0 && income > 0.0) net / income else null
            val deltaPct = if (tracked && lastTrackedExpenses != null && lastTrackedExpenses!! > 0.0) {
                ((totalExp - lastTrackedExpenses!!) / lastTrackedExpenses!!) * 100.0
            } else null
            if (tracked) {
                lastTrackedExpenses = totalExp
            }

            computedMonths.add(
                MonthComputed(
                    record = m,
                    miscExpenses = sortedMisc,
                    grossSalary = gross,
                    otHours = otHours,
                    otPay = otPay,
                    tiffinTotal = tifTotal,
                    nightTotal = ngtTotal,
                    usesDailyOt = usesDaily,
                    absenceDeduction = ded,
                    earnedThisMonth = earned,
                    recvAuto = recvAuto,
                    hasPreviousMonth = hasPrev,
                    receivedOverride = m.receivedOverride != null,
                    income = income,
                    fixedTotal = fixedTotal,
                    miscTotal = miscTotal,
                    totalExpenses = totalExp,
                    loanCashIn = lcIn,
                    loanCashOut = lcOut,
                    loanNet = loanNet,
                    netSurplus = net,
                    tracked = tracked,
                    carryAuto = carryAuto,
                    openingOverride = m.openingBalanceOverride != null,
                    openingBalance = opening,
                    closingBalance = closing,
                    savingsRatio = ratio,
                    expenseDeltaVsPrevPct = deltaPct,
                    topCategoryKey = topCatKey,
                    topCategoryIsMisc = topIsMisc && topCatAmt > 0.0,
                    topCategoryAmount = topCatAmt
                )
            )
        }

        val trackedMonths = computedMonths.filter { it.tracked }
        val totalIncome = computedMonths.sumOf { it.income }
        val trackedIncome = trackedMonths.sumOf { it.income }
        val trackedExpenses = trackedMonths.sumOf { it.totalExpenses }
        val totalSaved = trackedMonths.sumOf { it.netSurplus }
        val totalOtHours = computedMonths.sumOf { it.otHours }
        val totalOtPayAll = computedMonths.sumOf { it.otPay + it.tiffinTotal + it.nightTotal }

        val lastMonth = computedMonths.lastOrNull()
        val pendingAmount = if (config.salaryLagMonths == 1 && lastMonth != null) lastMonth.earnedThisMonth else 0.0
        val lastTracked = trackedMonths.lastOrNull()

        val catAmounts = listOf(
            FixedExpenseKey.RENT to computedMonths.sumOf { it.record.rentExpense },
            FixedExpenseKey.WIFE to computedMonths.sumOf { it.record.wifeExpense },
            FixedExpenseKey.ELECTRICITY to computedMonths.sumOf { it.record.electricityExpense },
            FixedExpenseKey.GAS to computedMonths.sumOf { it.record.gasExpense },
            FixedExpenseKey.INTERNET to computedMonths.sumOf { it.record.internetExpense },
            FixedExpenseKey.FOOD to computedMonths.sumOf { it.record.foodExpense },
            FixedExpenseKey.MEDICAL to computedMonths.sumOf { it.record.medicalExpense },
            FixedExpenseKey.SHOPPING to computedMonths.sumOf { it.record.shoppingExpense }
        )
        val totalMiscAll = computedMonths.sumOf { it.miscTotal }
        val rawCats = catAmounts.map { (k, amt) -> CategoryBreakdown(k, false, amt, 0.0) } +
            CategoryBreakdown(null, true, totalMiscAll, 0.0)
        val nonZeroCats = rawCats.filter { it.amount > 0.0 }.sortedByDescending { it.amount }
        val catSum = nonZeroCats.sumOf { it.amount }.takeIf { it > 0.0 } ?: 1.0
        val breakdowns = nonZeroCats.map { it.copy(percentage = it.amount / catSum * 100.0) }

        val best = trackedMonths.maxByOrNull { it.netSurplus }
        val worst = trackedMonths.minByOrNull { it.netSurplus }?.takeIf { it != best }
        val otMonths = computedMonths.filter { it.otHours > 0.0 }
        val rentShare = if (trackedIncome > 0.0) {
            trackedMonths.sumOf { it.record.rentExpense } / trackedIncome
        } else 0.0

        val dutyHrs = regularDutyHours(config).coerceAtLeast(1.0)
        val effectiveHourly = if (gross > 0.0) gross / (26.0 * dutyHrs) else 0.0
        val safeDaysLeft = daysLeftInMonth.coerceAtLeast(1)
        val currentMonthId = todayDate.take(7)
        val currentMonthComputed = computedMonths.find { it.record.monthId == currentMonthId } ?: lastMonth
        val availableCashForDaily = when {
            currentMonthComputed != null && currentMonthComputed.closingBalance > 0.0 -> currentMonthComputed.closingBalance
            lastTracked != null && lastTracked.closingBalance > 0.0 -> lastTracked.closingBalance
            else -> 0.0
        }
        val overallSavingsRate = if (trackedIncome > 0.0) (totalSaved / trackedIncome) * 100.0 else null

        return FinanceDashboardState(
            isLoaded = true,
            config = config,
            months = computedMonths,
            otEntries = computedOt,
            loans = computedLoans,
            loanTotals = loanTotals,
            loanMonthlyCash = loanMonthlyCash,
            overview = OverviewSummary(
                totalSavedTracked = totalSaved,
                trackedCount = trackedMonths.size,
                totalMonthsCount = computedMonths.size,
                totalIncome = totalIncome,
                totalExpensesTracked = trackedExpenses,
                totalOtHours = totalOtHours,
                totalOtPayAll = totalOtPayAll,
                pendingPayAmount = pendingAmount,
                pendingSourceMonthId = lastMonth?.record?.monthId,
                pendingPayMonthId = lastMonth?.record?.monthId?.let { nextMonthId(it) },
                cashInHand = lastTracked?.closingBalance,
                cashInHandMonthId = lastTracked?.record?.monthId,
                bestMonth = best,
                worstMonth = worst,
                otMonthCount = otMonths.size,
                avgOtHoursPerOtMonth = if (otMonths.isNotEmpty()) totalOtHours / otMonths.size else 0.0,
                maxOtPaySingleMonth = otMonths.maxOfOrNull { it.otPay } ?: 0.0,
                rentShareOfIncome = rentShare,
                categoryBreakdowns = breakdowns,
                smartMetrics = SmartInsightsMetrics(
                    grossMonthlySalary = gross,
                    effectiveHourlyWage = effectiveHourly,
                    daysLeftInCurrentMonth = safeDaysLeft,
                    dailySafeBudget = availableCashForDaily / safeDaysLeft,
                    overallSavingsRatePct = overallSavingsRate,
                    currentMonthExpenseDeltaPct = lastTracked?.expenseDeltaVsPrevPct
                )
            )
        )
    }

    /**
     * Normalizes both English and Bangla numerals (০-৯) into a clean decimal input string.
     */
    fun normalizeNumberInput(raw: String): String {
        val sb = StringBuilder(raw.length)
        var dotSeen = false
        for (ch in raw) {
            val mapped = when (ch) {
                in '০'..'৯' -> ('0'.code + (ch - '০')).toChar()
                in '0'..'9' -> ch
                '.' -> if (!dotSeen) {
                    dotSeen = true
                    '.'
                } else continue
                else -> continue
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    fun parseSafeDouble(raw: String): Double {
        val normalized = normalizeNumberInput(raw)
        val v = normalized.toDoubleOrNull() ?: 0.0
        return if (v.isFinite() && v >= 0.0) v else 0.0
    }

    fun toBanglaDigits(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatTaka(amount: Double, isBengali: Boolean): String {
        val safe = if (amount.isFinite()) amount else 0.0
        val sign = if (safe < -0.5) "−" else ""
        val rounded = abs(safe).roundToLong()
        val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
        val numStr = nf.format(rounded)
        val result = "${sign}৳$numStr"
        return if (isBengali) toBanglaDigits(result) else result
    }

    fun formatCompactK(amount: Double, isBengali: Boolean): String {
        val safe = if (amount.isFinite()) max(0.0, amount) else 0.0
        val str = if (safe >= 1000.0) {
            val k = safe / 1000.0
            val formatted = String.format(Locale.US, "%.1f", k).removeSuffix(".0")
            if (isBengali) "${formatted}হা" else "${formatted}k"
        } else {
            safe.roundToLong().toString()
        }
        return if (isBengali) toBanglaDigits(str) else str
    }

    fun formatNumber(value: Double, isBengali: Boolean, decimals: Int = 1): String {
        val safe = if (value.isFinite()) value else 0.0
        val formatted = if (decimals == 0 || abs(safe - safe.roundToLong()) < 1e-6) {
            safe.roundToLong().toString()
        } else {
            String.format(Locale.US, "%.${decimals}f", safe)
        }
        return if (isBengali) toBanglaDigits(formatted) else formatted
    }
}
