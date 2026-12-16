package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.LoanEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.EditLoanRequest
import com.example.domain.model.FinanceDashboardState
import com.example.ui.components.AppFooter
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.DatePickerFieldRow
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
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

@Composable
fun LoansScreen(
    state: FinanceDashboardState,
    editingRequest: EditLoanRequest?,
    strings: AppStrings,
    onSaveLoan: (LoanEntity) -> Unit,
    onClearEditing: () -> Unit,
    onOpenLoansReport: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    val totals = state.loanTotals
    val focusManager = LocalFocusManager.current

    var editingId by remember { mutableStateOf<Long?>(null) }
    var direction by remember { mutableStateOf("TOOK") }
    var personName by remember { mutableStateOf("") }
    var amount by remember { mutableDoubleStateOf(0.0) }
    var loanDate by remember { mutableStateOf(FinanceCalculator.currentDateString()) }
    var dueDate by remember { mutableStateOf("") }
    var installment by remember { mutableDoubleStateOf(0.0) }
    var loanNote by remember { mutableStateOf("") }

    LaunchedEffect(editingRequest) {
        val editingLoan = editingRequest?.loan
        if (editingLoan != null) {
            editingId = editingLoan.id
            direction = editingLoan.direction
            personName = editingLoan.personName
            amount = editingLoan.amount
            loanDate = editingLoan.date
            dueDate = editingLoan.dueDate.orEmpty()
            installment = editingLoan.monthlyInstallment
            loanNote = editingLoan.note
        }
    }

    fun resetForm() {
        focusManager.clearFocus()
        editingId = null
        personName = ""
        amount = 0.0
        loanDate = FinanceCalculator.currentDateString()
        dueDate = ""
        installment = 0.0
        loanNote = ""
        onClearEditing()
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
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                Spacer(modifier = Modifier.height(8.dp))
                val countStr = if (isBn) FinanceCalculator.toBanglaDigits(state.loans.size.toString()) else state.loans.size.toString()
                OutlinedButton(
                    onClick = onOpenLoansReport,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                        .testTag("open_loans_report_button")
                ) {
                    Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.viewLoansReport} ($countStr) ›", fontWeight = FontWeight.SemiBold)
                }
            }

            if (urgentLoans.isNotEmpty()) {
                item(key = "loans_due_alerts", contentType = "due_alerts") {
                    WarmCard(
                        onClick = onOpenLoansReport,
                        modifier = Modifier.testTag("loan_due_alerts_card")
                    ) {
                        CardSectionHeader(
                            icon = Icons.Rounded.NotificationsActive,
                            title = strings.dueAlertsTitle,
                            iconTint = ext.negative,
                            iconContainerColor = ext.negativeContainer,
                            trailing = {
                                Text(
                                    text = "${strings.open} ›",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            urgentLoans.take(3).forEach { ul ->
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
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                    LoanAlertPill(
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
                    Text(
                        text = strings.loanEntryGuide,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = direction == "TOOK",
                            onClick = {
                                focusManager.clearFocus()
                                direction = "TOOK"
                            },
                            label = { Text(strings.iTookLoan) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        FilterChip(
                            selected = direction == "GAVE",
                            onClick = {
                                focusManager.clearFocus()
                                direction = "GAVE"
                            },
                            label = { Text(strings.iGaveLoan) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    GlassTextField(
                        value = personName,
                        onValueChange = { personName = it },
                        placeholder = strings.personName,
                        leadingIcon = Icons.Rounded.Person,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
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
                    GlassTextField(
                        value = loanNote,
                        onValueChange = { loanNote = it },
                        placeholder = strings.noteOptional,
                        leadingIcon = Icons.Rounded.Description,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SilkGradientButton(
                            text = if (editingId == null) strings.saveLoan else strings.saveChanges,
                            onClick = {
                                focusManager.clearFocus()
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
                                onShowMessage(strings.loanSavedMsg)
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

            item(key = "loans_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }
}

@Composable
private fun LoanAlertPill(text: String, bg: Color, fg: Color) {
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
