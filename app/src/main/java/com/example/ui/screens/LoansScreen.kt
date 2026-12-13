package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.LoanEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.LoanComputed
import com.example.domain.model.LoanFilter
import com.example.ui.components.AppFooter
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DatePickerFieldRow
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.HeroChip
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.LocalFinanceColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoansScreen(
    state: FinanceDashboardState,
    strings: AppStrings,
    onSaveLoan: (LoanEntity) -> Unit,
    onDeleteLoan: (Long) -> Unit,
    onAddPayment: (Long, Double, String, String) -> Unit,
    onDeletePayment: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    val totals = state.loanTotals

    var editingId by remember { mutableStateOf<Long?>(null) }
    var direction by remember { mutableStateOf("TOOK") }
    var personName by remember { mutableStateOf("") }
    var amount by remember { mutableDoubleStateOf(0.0) }
    var loanDate by remember { mutableStateOf(FinanceCalculator.currentDateString()) }
    var dueDate by remember { mutableStateOf("") }
    var installment by remember { mutableDoubleStateOf(0.0) }
    var loanNote by remember { mutableStateOf("") }

    var filter by remember { mutableStateOf(LoanFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var guideExpanded by remember { mutableStateOf(false) }

    var paymentDialogLoan by remember { mutableStateOf<LoanComputed?>(null) }
    var pendingDeleteLoanId by remember { mutableStateOf<Long?>(null) }
    var pendingDeletePaymentId by remember { mutableStateOf<Long?>(null) }

    fun resetForm() {
        editingId = null
        personName = ""
        amount = 0.0
        loanDate = FinanceCalculator.currentDateString()
        dueDate = ""
        installment = 0.0
        loanNote = ""
    }

    fun startEdit(item: LoanComputed) {
        val l = item.data.loan
        editingId = l.id
        direction = l.direction
        personName = l.personName
        amount = l.amount
        loanDate = l.date
        dueDate = l.dueDate.orEmpty()
        installment = l.monthlyInstallment
        loanNote = l.note
    }

    val filtered = remember(state.loans, filter, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        state.loans.filter { lc ->
            val l = lc.data.loan
            val matchesFilter = when (filter) {
                LoanFilter.ALL -> true
                LoanFilter.TOOK -> l.direction == "TOOK"
                LoanFilter.GAVE -> l.direction == "GAVE"
                LoanFilter.OPEN -> !lc.isSettled
                LoanFilter.SETTLED -> lc.isSettled
            }
            val matchesSearch = q.isEmpty() ||
                (l.personName + " " + l.note).lowercase(Locale.getDefault()).contains(q)
            matchesFilter && matchesSearch
        }
    }

    val urgentLoans = remember(state.loans) {
        state.loans.filter { !it.isSettled && it.daysUntilDue != null && it.daysUntilDue <= 7 }
            .sortedBy { it.daysUntilDue ?: Int.MAX_VALUE }
    }

    val listState = rememberLazyListState()

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "loans_hero", contentType = "hero") {
                val pill = when {
                    totals.openCount == 0 -> strings.allClear
                    totals.netPosition > 0 -> strings.youWillGetMore
                    totals.netPosition < 0 -> strings.youOweMore
                    else -> strings.even
                }
                EspressoHeroCard(
                    kicker = strings.loanAccount,
                    amountText = FinanceCalculator.formatTaka(totals.netPosition, isBn),
                    isNegative = totals.netPosition < 0,
                    pillText = pill
                ) {
                    HeroChip(strings.youOwe, FinanceCalculator.formatTaka(totals.youOwe, isBn))
                    HeroChip(strings.youWillGet, FinanceCalculator.formatTaka(totals.youWillGet, isBn))
                    HeroChip(
                        strings.openLoans,
                        if (isBn) FinanceCalculator.toBanglaDigits(totals.openCount.toString()) else totals.openCount.toString()
                    )
                }
            }

            if (urgentLoans.isNotEmpty()) {
                item(key = "loans_due_alerts", contentType = "due_alerts") {
                    WarmCard(modifier = Modifier.testTag("loan_due_alerts_card")) {
                        CardSectionHeader(
                            icon = Icons.Rounded.NotificationsActive,
                            title = strings.dueAlertsTitle,
                            iconTint = ext.negative,
                            iconContainerColor = ext.negativeContainer
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            urgentLoans.take(4).forEach { ul ->
                                val dDays = ul.daysUntilDue ?: 0
                                val isOver = dDays < 0
                                val alertShape = RoundedCornerShape(14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .softRoundedShadow(14.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.20f else 0.06f, 2.dp)
                                        .clip(alertShape)
                                        .background(softInnerGlassBrush(ext.isDark))
                                        .border(0.9.dp, softGlassRimBrush(ext.isDark), alertShape)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ul.data.loan.personName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${strings.remaining}: ${FinanceCalculator.formatTaka(ul.remainingAmount, isBn)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.mutedText
                                        )
                                    }
                                    BadgePill(
                                        text = strings.dueInDaysLabel(dDays),
                                        bg = if (isOver) ext.negativeContainer else ChampagnePeach.copy(alpha = 0.72f),
                                        fg = if (isOver) ext.negative else BurgundyDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "loans_form", contentType = "form") {
                WarmCard {
                    CardSectionHeader(
                        icon = if (editingId == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                        title = if (editingId == null) strings.addLoan else strings.editLoan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = direction == "TOOK",
                            onClick = { direction = "TOOK" },
                            label = { Text(strings.iTookLoan) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        FilterChip(
                            selected = direction == "GAVE",
                            onClick = { direction = "GAVE" },
                            label = { Text(strings.iGaveLoan) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = personName,
                        onValueChange = { personName = it },
                        placeholder = { Text(strings.personName) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = ext.border.copy(alpha = 0.85f),
                            focusedContainerColor = ext.glassSurfaceTop,
                            unfocusedContainerColor = ext.glassInputBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loan_person_input")
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Payments,
                        label = strings.amount,
                        value = amount,
                        onValueChange = { amount = it },
                        testTag = "loan_amount_input"
                    )
                    DatePickerFieldRow(
                        icon = Icons.Rounded.CalendarMonth,
                        label = strings.date,
                        dateValue = loanDate,
                        displayText = strings.formatShortDate(loanDate),
                        onDateSelected = { loanDate = it }
                    )
                    DatePickerFieldRow(
                        icon = Icons.Rounded.Event,
                        label = strings.dueDateOptional,
                        dateValue = dueDate,
                        displayText = if (dueDate.isEmpty()) "—" else strings.formatShortDate(dueDate),
                        onDateSelected = { dueDate = it },
                        clearable = true,
                        onClear = { dueDate = "" }
                    )
                    NumericInputRow(
                        icon = Icons.Rounded.Schedule,
                        label = strings.instalmentOptional,
                        value = installment,
                        onValueChange = { installment = it }
                    )
                    OutlinedTextField(
                        value = loanNote,
                        onValueChange = { loanNote = it },
                        placeholder = { Text(strings.noteOptional) },
                        leadingIcon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = ext.border.copy(alpha = 0.85f),
                            focusedContainerColor = ext.glassSurfaceTop,
                            unfocusedContainerColor = ext.glassInputBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SilkGradientButton(
                            text = if (editingId == null) strings.saveLoan else strings.saveChanges,
                            onClick = {
                                val p = personName.trim()
                                if (p.isEmpty() || amount <= 0.0) {
                                    onShowMessage(strings.enterPersonAmount)
                                    return@SilkGradientButton
                                }
                                onSaveLoan(
                                    LoanEntity(
                                        id = editingId ?: 0L,
                                        direction = direction,
                                        personName = p,
                                        amount = amount,
                                        date = loanDate,
                                        dueDate = dueDate.ifEmpty { null },
                                        monthlyInstallment = installment,
                                        note = loanNote.trim()
                                    )
                                )
                                resetForm()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_loan_button")
                        )
                        if (editingId != null) {
                            OutlinedButton(onClick = { resetForm() }, shape = RoundedCornerShape(999.dp)) {
                                Text(strings.cancel)
                            }
                        }
                    }
                }
            }

            item(key = "loans_filter", contentType = "filter") {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Search, title = strings.filterSearch)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val chips = listOf(
                            LoanFilter.ALL to strings.all,
                            LoanFilter.TOOK to strings.iTook,
                            LoanFilter.GAVE to strings.iGave,
                            LoanFilter.OPEN to strings.openStatus,
                            LoanFilter.SETTLED to strings.settled
                        )
                        chips.forEach { (key, label) ->
                            FilterChip(
                                selected = filter == key,
                                onClick = { filter = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchLoanHint) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = ext.border.copy(alpha = 0.85f),
                            focusedContainerColor = ext.glassSurfaceTop,
                            unfocusedContainerColor = ext.glassInputBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    )
                }
            }

            if (filtered.isEmpty()) {
                item(key = "loans_empty", contentType = "empty") {
                    WarmCard {
                        Text(
                            text = if (state.loans.isNotEmpty()) strings.noLoansMatch else strings.noLoansYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText
                        )
                    }
                }
            } else {
                items(
                    items = filtered,
                    key = { "loan_${it.data.loan.id}" },
                    contentType = { "loan_card" }
                ) { item ->
                    LoanItemCard(
                        item = item,
                        strings = strings,
                        onAddPayment = { paymentDialogLoan = item },
                        onEdit = { startEdit(item) },
                        onDelete = { pendingDeleteLoanId = item.data.loan.id },
                        onDeletePayment = { pid -> pendingDeletePaymentId = pid }
                    )
                }
            }

            if (state.loanMonthlyCash.isNotEmpty()) {
                item(key = "loans_monthly_cash", contentType = "cash_table") {
                    WarmCard {
                        CardSectionHeader(icon = Icons.Rounded.CalendarMonth, title = strings.loanCashByMonth)
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(strings.month, style = MaterialTheme.typography.labelMedium, color = ext.mutedText, modifier = Modifier.weight(1.3f))
                            Text(strings.cashIn, style = MaterialTheme.typography.labelMedium, color = ext.mutedText, modifier = Modifier.weight(1f))
                            Text(strings.cashOut, style = MaterialTheme.typography.labelMedium, color = ext.mutedText, modifier = Modifier.weight(1f))
                            Text(strings.net, style = MaterialTheme.typography.labelMedium, color = ext.mutedText, modifier = Modifier.weight(1f))
                        }
                        HorizontalDivider(color = ext.border)
                        state.loanMonthlyCash.forEach { mc ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                                Text(strings.monthLabel(mc.monthId), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.3f))
                                Text(FinanceCalculator.formatTaka(mc.cashIn, isBn), style = MaterialTheme.typography.bodySmall, color = ext.positive, modifier = Modifier.weight(1f))
                                Text(FinanceCalculator.formatTaka(mc.cashOut, isBn), style = MaterialTheme.typography.bodySmall, color = ext.negative, modifier = Modifier.weight(1f))
                                Text(FinanceCalculator.formatTaka(mc.net, isBn), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            }
                            HorizontalDivider(color = ext.border.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            item(key = "loans_guide", contentType = "guide") {
                WarmCard(animateSize = true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { guideExpanded = !guideExpanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.howCounted,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (guideExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = ext.mutedText
                        )
                    }
                    AnimatedVisibility(visible = guideExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val bullets = if (isBn) {
                                listOf(
                                    "বাকি = ঋণের পরিমাণ − এখন পর্যন্ত সব পরিশোধ।",
                                    "আপনার দেনা = যেসব ঋণ নিয়েছেন তার মোট বাকি।",
                                    "আপনি পাবেন = যেসব ঋণ দিয়েছেন তার মোট বাকি।",
                                    "নিট = আপনি পাবেন − আপনার দেনা।",
                                    "ঋণের টাকা যে মাসে লেনদেন হয়েছে সে মাসের হিসাবে যোগ বা বাদ হয়। ওভারভিউ → বেতন সেটআপ থেকে এটি বন্ধ করা যায়।"
                                )
                            } else {
                                listOf(
                                    "Remaining = loan amount − all payments made so far.",
                                    "You owe = total remaining of the loans you took.",
                                    "You will get = total remaining of the loans you gave.",
                                    "Net = You will get − You owe.",
                                    "Loan cash is added to or deducted from the month it happened in. You can toggle this in Overview → Salary setup."
                                )
                            }
                            bullets.forEach { b ->
                                Text("• $b", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                            }
                        }
                    }
                }
            }

            item(key = "loans_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }

    paymentDialogLoan?.let { target ->
        AddLoanPaymentDialog(
            loan = target,
            strings = strings,
            onSave = { amt, date, note ->
                val clamped = if (amt > target.remainingAmount) {
                    onShowMessage(strings.clampedPaymentMsg)
                    target.remainingAmount
                } else amt
                onAddPayment(target.data.loan.id, clamped, date, note)
                paymentDialogLoan = null
            },
            onInvalid = { onShowMessage(strings.enterPaymentAmount) },
            onDismiss = { paymentDialogLoan = null }
        )
    }

    pendingDeleteLoanId?.let { id ->
        ConfirmActionDialog(
            message = strings.deleteLoanConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteLoan(id)
                if (editingId == id) resetForm()
            },
            onDismiss = { pendingDeleteLoanId = null }
        )
    }

    pendingDeletePaymentId?.let { pid ->
        ConfirmActionDialog(
            message = strings.deletePaymentConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = { onDeletePayment(pid) },
            onDismiss = { pendingDeletePaymentId = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LoanItemCard(
    item: LoanComputed,
    strings: AppStrings,
    onAddPayment: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDeletePayment: (Long) -> Unit
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    val loan = item.data.loan
    val pays = remember(item.data.payments) { item.data.payments.sortedByDescending { it.date } }
    var paysExpanded by remember { mutableStateOf(false) }

    WarmCard(animateSize = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = loan.personName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    BadgePill(
                        text = if (loan.direction == "TOOK") "📥 ${strings.borrowed}" else "📤 ${strings.lent}",
                        bg = ext.softSurface,
                        fg = MaterialTheme.colorScheme.primary
                    )
                    if (item.isSettled) {
                        BadgePill("✓ ${strings.settled}", ext.positiveContainer, ext.positive)
                    } else {
                        item.daysUntilDue?.let { dDays ->
                            if (dDays < 0) {
                                BadgePill("⚠️ ${strings.dueInDaysLabel(dDays)}", ext.negativeContainer, ext.negative)
                            } else if (dDays <= 7) {
                                BadgePill("⏰ ${strings.dueInDaysLabel(dDays)}", ChampagnePeach.copy(alpha = 0.72f), BurgundyDeep)
                            }
                        }
                        if (item.monthsLeftEstimate > 0) {
                            BadgePill(strings.estMonthsLeftLabel(item.monthsLeftEstimate), ext.softSurface, ext.mutedText)
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(strings.remaining, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
                Text(
                    text = FinanceCalculator.formatTaka(item.remainingAmount, isBn),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (item.isSettled) MaterialTheme.colorScheme.onSurface else if (loan.direction == "TOOK") ext.negative else ext.positive
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { item.progressFraction },
            color = if (ext.isDark) ext.champagne else BurgundyDeep,
            trackColor = ext.border,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp))
        )
        Spacer(modifier = Modifier.height(8.dp))

        val duePart = loan.dueDate?.let { " · ${strings.due} ${strings.formatShortDate(it)}" } ?: ""
        Text(
            text = "${strings.paid} ${FinanceCalculator.formatTaka(item.paidAmount, isBn)} / ${FinanceCalculator.formatTaka(loan.amount, isBn)} · ${strings.formatShortDate(loan.date)}$duePart",
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText
        )
        if (loan.note.isNotBlank()) {
            Text(loan.note, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
        }

        if (pays.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${strings.payments} (${pays.size})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable { paysExpanded = !paysExpanded }
                    .padding(vertical = 4.dp)
            )
            AnimatedVisibility(visible = paysExpanded) {
                Column {
                    pays.forEach { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.formatShortDate(p.date) + if (p.note.isNotBlank()) " · ${p.note}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Text(FinanceCalculator.formatTaka(p.amount, isBn), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onDeletePayment(p.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete payment", tint = ext.negative, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!item.isSettled) {
                Button(
                    onClick = onAddPayment,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text("+ ${strings.addPayment}")
                }
            }
            OutlinedButton(onClick = onEdit, shape = RoundedCornerShape(12.dp)) {
                Text(strings.edit)
            }
            OutlinedButton(onClick = onDelete, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete loan", tint = ext.negative, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun BadgePill(text: String, bg: Color, fg: Color) {
    val ext = LocalFinanceColors.current
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.6.dp, softGlassRimBrush(ext.isDark))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun AddLoanPaymentDialog(
    loan: LoanComputed,
    strings: AppStrings,
    onSave: (Double, String, String) -> Unit,
    onInvalid: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var payAmt by remember { mutableDoubleStateOf(0.0) }
    var payDate by remember { mutableStateOf(FinanceCalculator.currentDateString()) }
    var payNote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = { Text(strings.addPayment) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${loan.data.loan.personName} · ${strings.remaining} ${FinanceCalculator.formatTaka(loan.remainingAmount, strings.isBengali)}",
                    style = MaterialTheme.typography.bodySmall
                )
                NumericInputRow(
                    icon = Icons.Rounded.Payments,
                    label = strings.amount,
                    value = payAmt,
                    onValueChange = { payAmt = it }
                )
                DatePickerFieldRow(
                    icon = Icons.Rounded.CalendarMonth,
                    label = strings.date,
                    dateValue = payDate,
                    displayText = strings.formatShortDate(payDate),
                    onDateSelected = { payDate = it }
                )
                OutlinedTextField(
                    value = payNote,
                    onValueChange = { payNote = it },
                    placeholder = { Text(strings.noteOptional) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = ext.border.copy(alpha = 0.85f),
                        focusedContainerColor = ext.glassSurfaceTop,
                        unfocusedContainerColor = ext.glassInputBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { payAmt = loan.remainingAmount },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("✓ ${strings.fullRemaining}")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (payAmt <= 0.0) onInvalid() else onSave(payAmt, payDate, payNote.trim())
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.savePayment)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
