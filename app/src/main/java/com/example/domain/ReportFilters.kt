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

enum class ExpenseCategoryFilter {
    ALL, RENT, WIFE, ELECTRICITY, GAS, INTERNET, FOOD, MEDICAL, SHOPPING, MISC;

    fun toFixedKey(): FixedExpenseKey? = when (this) {
        RENT -> FixedExpenseKey.RENT
        WIFE -> FixedExpenseKey.WIFE
        ELECTRICITY -> FixedExpenseKey.ELECTRICITY
        GAS -> FixedExpenseKey.GAS
        INTERNET -> FixedExpenseKey.INTERNET
        FOOD -> FixedExpenseKey.FOOD
        MEDICAL -> FixedExpenseKey.MEDICAL
        SHOPPING -> FixedExpenseKey.SHOPPING
        ALL, MISC -> null
    }
}

data class ExpenseReportRow(
    val monthId: String,
    val fixedKey: FixedExpenseKey?,
    val miscItem: com.example.data.local.entity.MiscExpenseEntity?,
    val label: String,
    val amount: Double
)

data class MonthExpenseGroup(
    val month: MonthComputed,
    val rows: List<ExpenseReportRow>,
    val filteredExpenseTotal: Double
)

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

    fun filterMonthExpenses(
        months: List<MonthComputed>,
        period: MonthPeriodFilter = MonthPeriodFilter.ALL,
        yearFilter: String? = null,
        monthIdFilter: String? = null,
        categoryFilter: ExpenseCategoryFilter = ExpenseCategoryFilter.ALL,
        query: String = "",
        monthLabelResolver: (String) -> String = { it },
        fixedNameResolver: (FixedExpenseKey) -> String = { it.name }
    ): List<MonthExpenseGroup> {
        val baseMonths = filterMonths(
            months = months,
            period = period,
            yearFilter = yearFilter,
            status = MonthStatusFilter.ALL,
            query = "",
            monthLabelResolver = monthLabelResolver
        ).filter { m ->
            monthIdFilter.isNullOrBlank() || m.record.monthId == monthIdFilter
        }.sortedByDescending { it.record.monthId }

        val q = query.trim().lowercase(Locale.getDefault())
        val isFilteredByRow = categoryFilter != ExpenseCategoryFilter.ALL || q.isNotEmpty()

        return baseMonths.mapNotNull { m ->
            val rec = m.record
            val fixedPairs = listOf(
                FixedExpenseKey.RENT to rec.rentExpense,
                FixedExpenseKey.WIFE to rec.wifeExpense,
                FixedExpenseKey.ELECTRICITY to rec.electricityExpense,
                FixedExpenseKey.GAS to rec.gasExpense,
                FixedExpenseKey.INTERNET to rec.internetExpense,
                FixedExpenseKey.FOOD to rec.foodExpense,
                FixedExpenseKey.MEDICAL to rec.medicalExpense,
                FixedExpenseKey.SHOPPING to rec.shoppingExpense
            )
            val allRows = buildList {
                fixedPairs.forEach { (key, amt) ->
                    if (amt > 0.0) {
                        add(
                            ExpenseReportRow(
                                monthId = rec.monthId,
                                fixedKey = key,
                                miscItem = null,
                                label = fixedNameResolver(key),
                                amount = amt
                            )
                        )
                    }
                }
                m.miscExpenses.forEach { misc ->
                    add(
                        ExpenseReportRow(
                            monthId = rec.monthId,
                            fixedKey = null,
                            miscItem = misc,
                            label = misc.label,
                            amount = misc.amount
                        )
                    )
                }
            }

            val monthTextMatches = q.isEmpty() ||
                (rec.monthId + " " + monthLabelResolver(rec.monthId) + " " + rec.note)
                    .lowercase(Locale.getDefault())
                    .contains(q)

            val matchingRows = allRows.filter { row ->
                val matchesCat = when (categoryFilter) {
                    ExpenseCategoryFilter.ALL -> true
                    ExpenseCategoryFilter.MISC -> row.miscItem != null
                    else -> row.fixedKey == categoryFilter.toFixedKey()
                }
                val matchesQuery = q.isEmpty() ||
                    monthTextMatches ||
                    row.label.lowercase(Locale.getDefault()).contains(q)
                matchesCat && matchesQuery
            }

            if (isFilteredByRow && matchingRows.isEmpty()) {
                null
            } else {
                MonthExpenseGroup(
                    month = m,
                    rows = matchingRows,
                    filteredExpenseTotal = matchingRows.sumOf { it.amount }
                )
            }
        }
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
        val (effFrom, effTo) = if (fromDate.isNotEmpty() && toDate.isNotEmpty() && fromDate > toDate) {
            toDate to fromDate
        } else {
            fromDate to toDate
        }
        val q = query.trim().lowercase(Locale.getDefault())
        return entries.filter { item ->
            val e = item.entry
            val matchesMonth = monthIdFilter.isNullOrBlank() || e.date.startsWith(monthIdFilter)
            val matchesFrom = effFrom.isEmpty() || e.date >= effFrom
            val matchesTo = effTo.isEmpty() || e.date <= effTo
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
