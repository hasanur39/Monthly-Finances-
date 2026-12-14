package com.example.domain

import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.FixedExpenseKey
import com.example.domain.model.LoanComputed
import com.example.domain.model.MonthComputed
import com.example.domain.model.OtComputed
import java.util.Locale

enum class MonthPeriodFilter {
    ALL, LAST_3, LAST_6
}

enum class MonthStatusFilter {
    ALL, TRACKED, SURPLUS, DEFICIT
}

enum class OtTypeFilter {
    ALL, NIGHT_ONLY, TIFFIN_ONLY, ABSENT_ONLY
}

enum class LoanReportFilter {
    ALL, TOOK, GAVE, OPEN, SETTLED, OVERDUE
}

object ReportFilters {

    fun filterMonths(
        months: List<MonthComputed>,
        period: MonthPeriodFilter = MonthPeriodFilter.ALL,
        yearFilter: String? = null,
        status: MonthStatusFilter = MonthStatusFilter.ALL,
        query: String = "",
        monthLabelResolver: (String) -> String = { it }
    ): List<MonthComputed> {
        val sorted = months.sortedBy { it.record.monthId }
        val periodSliced = when (period) {
            MonthPeriodFilter.ALL -> sorted
            MonthPeriodFilter.LAST_3 -> sorted.takeLast(3)
            MonthPeriodFilter.LAST_6 -> sorted.takeLast(6)
        }
        val q = query.trim().lowercase(Locale.getDefault())
        return periodSliced.filter { m ->
            val matchesYear = yearFilter.isNullOrBlank() || m.record.monthId.startsWith("$yearFilter-")
            val matchesStatus = when (status) {
                MonthStatusFilter.ALL -> true
                MonthStatusFilter.TRACKED -> m.tracked
                MonthStatusFilter.SURPLUS -> m.tracked && m.netSurplus >= 0.0
                MonthStatusFilter.DEFICIT -> m.tracked && m.netSurplus < 0.0
            }
            val matchesQuery = q.isEmpty() ||
                (m.record.monthId + " " + monthLabelResolver(m.record.monthId) + " " + m.record.note)
                    .lowercase(Locale.getDefault())
                    .contains(q)
            matchesYear && matchesStatus && matchesQuery
        }
    }

    fun computeCategoryBreakdown(months: List<MonthComputed>): List<CategoryBreakdown> {
        val catAmounts = listOf(
            FixedExpenseKey.RENT to months.sumOf { it.record.rentExpense },
            FixedExpenseKey.WIFE to months.sumOf { it.record.wifeExpense },
            FixedExpenseKey.ELECTRICITY to months.sumOf { it.record.electricityExpense },
            FixedExpenseKey.GAS to months.sumOf { it.record.gasExpense },
            FixedExpenseKey.INTERNET to months.sumOf { it.record.internetExpense },
            FixedExpenseKey.FOOD to months.sumOf { it.record.foodExpense },
            FixedExpenseKey.MEDICAL to months.sumOf { it.record.medicalExpense },
            FixedExpenseKey.SHOPPING to months.sumOf { it.record.shoppingExpense }
        )
        val totalMisc = months.sumOf { it.miscTotal }
        val rawCats = catAmounts.map { (k, amt) -> CategoryBreakdown(k, false, amt, 0.0) } +
            CategoryBreakdown(null, true, totalMisc, 0.0)
        val nonZero = rawCats.filter { it.amount > 0.0 }.sortedByDescending { it.amount }
        val sum = nonZero.sumOf { it.amount }.takeIf { it > 0.0 } ?: 1.0
        return nonZero.map { it.copy(percentage = it.amount / sum * 100.0) }
    }

    fun filterOtEntries(
        entries: List<OtComputed>,
        monthIdFilter: String? = null,
        fromDate: String = "",
        toDate: String = "",
        typeFilter: OtTypeFilter = OtTypeFilter.ALL,
        query: String = "",
        dateLabelResolver: (String) -> String = { it }
    ): List<OtComputed> {
        val q = query.trim().lowercase(Locale.getDefault())
        return entries.filter { item ->
            val e = item.entry
            val matchesMonth = monthIdFilter.isNullOrBlank() || e.date.startsWith(monthIdFilter)
            val matchesFrom = fromDate.isEmpty() || e.date >= fromDate
            val matchesTo = toDate.isEmpty() || e.date <= toDate
            val matchesType = when (typeFilter) {
                OtTypeFilter.ALL -> true
                OtTypeFilter.NIGHT_ONLY -> e.hasNightOt && !e.isAbsent
                OtTypeFilter.TIFFIN_ONLY -> item.tiffinEligible && e.hasTiffin
                OtTypeFilter.ABSENT_ONLY -> e.isAbsent
            }
            val matchesQuery = q.isEmpty() ||
                (dateLabelResolver(e.date) + " " + e.date + " " + e.note)
                    .lowercase(Locale.getDefault())
                    .contains(q)
            matchesMonth && matchesFrom && matchesTo && matchesType && matchesQuery
        }.sortedByDescending { it.entry.date }
    }

    fun filterLoans(
        loans: List<LoanComputed>,
        filter: LoanReportFilter = LoanReportFilter.ALL,
        query: String = ""
    ): List<LoanComputed> {
        val q = query.trim().lowercase(Locale.getDefault())
        return loans.filter { lc ->
            val l = lc.data.loan
            val matchesFilter = when (filter) {
                LoanReportFilter.ALL -> true
                LoanReportFilter.TOOK -> l.direction == "TOOK"
                LoanReportFilter.GAVE -> l.direction == "GAVE"
                LoanReportFilter.OPEN -> !lc.isSettled
                LoanReportFilter.SETTLED -> lc.isSettled
                LoanReportFilter.OVERDUE -> !lc.isSettled && lc.isOverdue
            }
            val matchesSearch = q.isEmpty() ||
                (l.personName + " " + l.note + " " + l.date)
                    .lowercase(Locale.getDefault())
                    .contains(q)
            matchesFilter && matchesSearch
        }
    }
}
