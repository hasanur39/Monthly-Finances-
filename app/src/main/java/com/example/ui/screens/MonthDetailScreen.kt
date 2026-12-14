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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.FixedExpenseKey
import com.example.domain.model.MonthComputed
import com.example.ui.components.AdaptiveTwoColumn
import com.example.ui.components.AppFooter
import com.example.ui.components.softRoundedShadow
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.LocalScreenLayout
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SavingsRingGauge
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.WarmCard
import com.example.ui.components.formatEditableNumber
import com.example.ui.components.softGlassRimBrush
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import kotlin.math.abs

@Composable
fun MonthDetailScreen(
    state: FinanceDashboardState,
    selectedMonthId: String,
    strings: AppStrings,
    onSelectMonth: (String) -> Unit,
    onAddNextMonth: () -> Unit,
    onOpenOtTab: () -> Unit,
    onOpenMonthlyReport: () -> Unit,
    onUpdateMonth: (MonthRecordEntity, (MonthRecordEntity) -> MonthRecordEntity) -> Unit,
    onUpdateFixed: (MonthRecordEntity, FixedExpenseKey, Double) -> Unit,
    onAddMisc: (String) -> Unit,
    onUpdateMisc: (MiscExpenseEntity) -> Unit,
    onDeleteMisc: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = strings.isBengali
    val cfg = state.config
    val m = state.months.find { it.record.monthId == selectedMonthId }
        ?: state.months.lastOrNull()
        ?: return

    val rec = m.record
    val isWide = LocalScreenLayout.current.isWide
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
            item(key = "month_chips", contentType = "chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(state.months, key = { it.record.monthId }) { item ->
                        val isSelected = item.record.monthId == rec.monthId
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectMonth(item.record.monthId) },
                            label = { Text(strings.monthLabel(item.record.monthId)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                    item {
                        OutlinedButton(
                            onClick = onAddNextMonth,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.testTag("add_next_month_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = strings.addMonth)
                        }
                    }
                }
            }

            item(key = "month_hero", contentType = "hero") {
                val pillText = when {
                    m.tracked && m.netSurplus >= 0 -> strings.healthySurplus
                    m.tracked -> strings.deficit
                    m.totalExpenses > 0 && !m.hasPreviousMonth && !m.receivedOverride -> strings.addLastMonthPay
                    else -> strings.noExpensesYet
                }
                EspressoHeroCard(
                    kicker = "${strings.monthLabel(rec.monthId)} · ${strings.monthlySurplus}",
                    amountText = FinanceCalculator.formatTaka(m.netSurplus, isBn),
                    isNegative = m.netSurplus < 0,
                    pillText = pillText,
                    trailingContent = {
                        SavingsRingGauge(ratio = m.savingsRatio, isBengali = isBn)
                    }
                ) {
                    HeroChip(strings.income, FinanceCalculator.formatTaka(m.income, isBn))
                    HeroChip(strings.expenses, FinanceCalculator.formatTaka(m.totalExpenses, isBn))
                    HeroChip(
                        strings.otTotal,
                        FinanceCalculator.formatTaka(m.otPay + m.tiffinTotal + m.nightTotal, isBn)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenMonthlyReport,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                        .testTag("open_month_report_button")
                ) {
                    Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.viewMonthlyReport} ›", fontWeight = FontWeight.SemiBold)
                }
            }

            item(key = "month_explanation", contentType = "explanation") {
                MonthExplanationCard(
                    m = m,
                    cfgLag = cfg.salaryLagMonths,
                    cfgCarry = cfg.carryOverCash,
                    strings = strings
                )
            }

            if (isWide) {
                item(key = "month_earnings_fixed_wide", contentType = "two_col_forms") {
                    AdaptiveTwoColumn(
                        first = {
                            MonthEarningsCard(
                                m = m,
                                rec = rec,
                                cfg = cfg,
                                strings = strings,
                                isBn = isBn,
                                onOpenOtTab = onOpenOtTab,
                                onUpdateMonth = onUpdateMonth,
                                onClearFocus = { focusManager.clearFocus() }
                            )
                        },
                        second = {
                            MonthFixedExpensesCard(
                                rec = rec,
                                strings = strings,
                                onUpdateFixed = onUpdateFixed
                            )
                        }
                    )
                }

                item(key = "month_misc_note_wide", contentType = "two_col_misc_note") {
                    AdaptiveTwoColumn(
                        first = {
                            WarmCard {
                                CardSectionHeader(icon = Icons.Rounded.Receipt, title = strings.miscellaneous)
                                if (m.miscExpenses.isEmpty()) {
                                    Text(strings.noItemsYet, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                } else {
                                    m.miscExpenses.forEach { misc ->
                                        MiscExpenseRow(
                                            item = misc,
                                            strings = strings,
                                            onUpdate = onUpdateMisc,
                                            onDelete = { onDeleteMisc(misc.id) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                SilkGradientButton(
                                    text = strings.addItem,
                                    icon = Icons.Rounded.Add,
                                    onClick = { onAddMisc(rec.monthId) },
                                    modifier = Modifier.testTag("add_misc_button")
                                )
                            }
                        },
                        second = {
                            MonthNoteCard(rec = rec, strings = strings, onUpdateMonth = onUpdateMonth)
                        }
                    )
                }
            } else {
                item(key = "month_earnings", contentType = "earnings_form") {
                    MonthEarningsCard(
                        m = m,
                        rec = rec,
                        cfg = cfg,
                        strings = strings,
                        isBn = isBn,
                        onOpenOtTab = onOpenOtTab,
                        onUpdateMonth = onUpdateMonth,
                        onClearFocus = { focusManager.clearFocus() }
                    )
                }

                item(key = "month_fixed", contentType = "fixed_form") {
                    MonthFixedExpensesCard(
                        rec = rec,
                        strings = strings,
                        onUpdateFixed = onUpdateFixed
                    )
                }

                item(key = "month_misc_header", contentType = "misc_header") {
                    WarmCard {
                        CardSectionHeader(icon = Icons.Rounded.Receipt, title = strings.miscellaneous)
                        if (m.miscExpenses.isEmpty()) {
                            Text(strings.noItemsYet, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                            Spacer(modifier = Modifier.height(10.dp))
                            SilkGradientButton(
                                text = strings.addItem,
                                icon = Icons.Rounded.Add,
                                onClick = { onAddMisc(rec.monthId) },
                                modifier = Modifier.testTag("add_misc_button")
                            )
                        }
                    }
                }

                if (m.miscExpenses.isNotEmpty()) {
                    items(
                        items = m.miscExpenses,
                        key = { "misc_${it.id}" },
                        contentType = { "misc_row" }
                    ) { misc ->
                        WarmCard {
                            MiscExpenseRow(
                                item = misc,
                                strings = strings,
                                onUpdate = onUpdateMisc,
                                onDelete = { onDeleteMisc(misc.id) }
                            )
                        }
                    }

                    item(key = "month_misc_add", contentType = "misc_add_btn") {
                        SilkGradientButton(
                            text = strings.addItem,
                            icon = Icons.Rounded.Add,
                            onClick = { onAddMisc(rec.monthId) },
                            modifier = Modifier.testTag("add_misc_button")
                        )
                    }
                }

                item(key = "month_note", contentType = "note") {
                    MonthNoteCard(rec = rec, strings = strings, onUpdateMonth = onUpdateMonth)
                }
            }

            item(key = "month_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }
}

@Composable
private fun MonthEarningsCard(
    m: MonthComputed,
    rec: MonthRecordEntity,
    cfg: com.example.data.local.entity.UserConfigEntity,
    strings: AppStrings,
    isBn: Boolean,
    onOpenOtTab: () -> Unit,
    onUpdateMonth: (MonthRecordEntity, (MonthRecordEntity) -> MonthRecordEntity) -> Unit,
    onClearFocus: () -> Unit
) {
    val ext = LocalFinanceColors.current
    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.Schedule, title = strings.earningsAndOt)
        if (m.usesDailyOt) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.overtime} · ${strings.hoursUnit(m.otHours)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = strings.fromDailyOtLog,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
                OutlinedButton(onClick = onOpenOtTab) {
                    Text("${strings.open} ›")
                }
            }
        } else {
            NumericInputRow(
                icon = Icons.Rounded.Schedule,
                label = strings.overtimeHours,
                subtitle = "@ ${FinanceCalculator.formatTaka(cfg.otRate, isBn)}/hr",
                value = rec.manualOtHours,
                onValueChange = { v -> onUpdateMonth(rec) { it.copy(manualOtHours = v) } }
            )
        }
        NumericInputRow(
            icon = Icons.Rounded.EmojiEvents,
            label = strings.attendanceBonus,
            value = rec.attendanceBonus,
            onValueChange = { v -> onUpdateMonth(rec) { it.copy(attendanceBonus = v) } },
            testTag = "month_attendance_input"
        )
        NumericInputRow(
            icon = Icons.Rounded.Restaurant,
            label = strings.tiffinAllowance,
            value = rec.tiffinBonus,
            onValueChange = { v -> onUpdateMonth(rec) { it.copy(tiffinBonus = v) } },
            testTag = "month_tiffin_input"
        )
        NumericInputRow(
            icon = Icons.Rounded.Block,
            label = strings.absentDays,
            value = rec.absentDays,
            onValueChange = { v -> onUpdateMonth(rec) { it.copy(absentDays = v) } }
        )
        if (cfg.salaryLagMonths == 1) {
            NumericInputRow(
                icon = Icons.Rounded.Payments,
                label = strings.payReceivedMonth,
                subtitle = strings.autoFromLastMonthHint,
                value = rec.receivedOverride ?: 0.0,
                isNullableValue = rec.receivedOverride == null,
                allowEmptyNull = true,
                placeholder = FinanceCalculator.formatNumber(m.recvAuto, isBn, 0),
                onValueChange = {},
                onNullableChange = { ov -> onUpdateMonth(rec) { it.copy(receivedOverride = ov) } },
                trailingAction = {
                    IconButton(onClick = {
                        onClearFocus()
                        onUpdateMonth(rec) { it.copy(receivedOverride = null) }
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Auto")
                    }
                }
            )
        }
        if (cfg.carryOverCash) {
            NumericInputRow(
                icon = Icons.Rounded.AccountBalanceWallet,
                label = strings.cashInHandLastMonth,
                subtitle = strings.autoFromLastMonthHint,
                value = rec.openingBalanceOverride ?: 0.0,
                isNullableValue = rec.openingBalanceOverride == null,
                allowEmptyNull = true,
                placeholder = FinanceCalculator.formatNumber(m.carryAuto, isBn, 0),
                onValueChange = {},
                onNullableChange = { ov -> onUpdateMonth(rec) { it.copy(openingBalanceOverride = ov) } },
                trailingAction = {
                    IconButton(onClick = {
                        onClearFocus()
                        onUpdateMonth(rec) { it.copy(openingBalanceOverride = null) }
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Auto")
                    }
                }
            )
        }
    }
}

@Composable
private fun MonthFixedExpensesCard(
    rec: MonthRecordEntity,
    strings: AppStrings,
    onUpdateFixed: (MonthRecordEntity, FixedExpenseKey, Double) -> Unit
) {
    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.PushPin, title = strings.fixedExpenses)
        NumericInputRow(
            icon = Icons.Rounded.Home,
            label = strings.fixedExpenseName(FixedExpenseKey.RENT),
            value = rec.rentExpense,
            onValueChange = { v -> onUpdateFixed(rec, FixedExpenseKey.RENT, v) },
            testTag = "fixed_rent"
        )
        NumericInputRow(
            icon = Icons.Rounded.Face,
            label = strings.fixedExpenseName(FixedExpenseKey.WIFE),
            value = rec.wifeExpense,
            onValueChange = { v -> onUpdateFixed(rec, FixedExpenseKey.WIFE, v) },
            testTag = "fixed_wife"
        )
        NumericInputRow(
            icon = Icons.Rounded.Bolt,
            label = strings.fixedExpenseName(FixedExpenseKey.ELECTRICITY),
            value = rec.electricityExpense,
            onValueChange = { v -> onUpdateFixed(rec, FixedExpenseKey.ELECTRICITY, v) },
            testTag = "fixed_electricity"
        )
        NumericInputRow(
            icon = Icons.Rounded.LocalFireDepartment,
            label = strings.fixedExpenseName(FixedExpenseKey.GAS),
            value = rec.gasExpense,
            onValueChange = { v -> onUpdateFixed(rec, FixedExpenseKey.GAS, v) },
            testTag = "fixed_gas"
        )
        NumericInputRow(
            icon = Icons.Rounded.Wifi,
            label = strings.fixedExpenseName(FixedExpenseKey.INTERNET),
            value = rec.internetExpense,
            onValueChange = { v -> onUpdateFixed(rec, FixedExpenseKey.INTERNET, v) },
            testTag = "fixed_internet"
        )
        NumericInputRow(
            icon = Icons.Rounded.Restaurant,
            label = strings.fixedExpenseName(FixedExpenseKey.FOOD),
            value = rec.foodExpense,
            onValueChange = { v -> onUpdateFixed(rec, FixedExpenseKey.FOOD, v) },
            testTag = "fixed_food"
        )
        NumericInputRow(
            icon = Icons.Rounded.LocalHospital,
            label = strings.fixedExpenseName(FixedExpenseKey.MEDICAL),
            value = rec.medicalExpense,
            onValueChange = { v -> onUpdateFixed(rec, FixedExpenseKey.MEDICAL, v) },
            testTag = "fixed_medical"
        )
        NumericInputRow(
            icon = Icons.Rounded.ShoppingBag,
            label = strings.fixedExpenseName(FixedExpenseKey.SHOPPING),
            value = rec.shoppingExpense,
            onValueChange = { v -> onUpdateFixed(rec, FixedExpenseKey.SHOPPING, v) },
            testTag = "fixed_shopping"
        )
    }
}

@Composable
private fun MonthNoteCard(
    rec: MonthRecordEntity,
    strings: AppStrings,
    onUpdateMonth: (MonthRecordEntity, (MonthRecordEntity) -> MonthRecordEntity) -> Unit
) {
    val ext = LocalFinanceColors.current
    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.Description, title = strings.note)
        var noteText by remember(rec.monthId) { mutableStateOf(rec.note) }
        var isNoteFocused by remember { mutableStateOf(false) }
        LaunchedEffect(rec.note, isNoteFocused) {
            if (!isNoteFocused && noteText != rec.note) {
                noteText = rec.note
            }
        }
        GlassTextField(
            value = noteText,
            onValueChange = {
                noteText = it
                onUpdateMonth(rec) { cur -> cur.copy(note = it) }
            },
            placeholder = strings.noteOptional,
            singleLine = false,
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            onFocusChanged = { isNoteFocused = it },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthExplanationCard(
    m: MonthComputed,
    cfgLag: Int,
    cfgCarry: Boolean,
    strings: AppStrings
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    val mId = m.record.monthId
    val prevId = FinanceCalculator.prevMonthId(mId)
    val nextId = FinanceCalculator.nextMonthId(mId)
    var expanded by remember(mId) { mutableStateOf(false) }

    WarmCard(animateSize = true) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (expanded) {
                        strings.howCalculatedToggle
                    } else {
                        "${strings.earnedLabel}: ${FinanceCalculator.formatTaka(m.earnedThisMonth, isBn)} · ${strings.howCalculatedToggle}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = ext.mutedText
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val earnedStr = FinanceCalculator.formatTaka(m.earnedThisMonth, isBn)
                    val grossStr = FinanceCalculator.formatTaka(m.grossSalary, isBn)
                    val otStr = FinanceCalculator.formatTaka(m.otPay, isBn)
                    val billsSum = m.tiffinTotal + m.nightTotal
                    val attPart = if (m.record.attendanceBonus > 0) " + ${strings.attendanceBonus} ${FinanceCalculator.formatTaka(m.record.attendanceBonus, isBn)}" else ""
                    val billsPart = if (billsSum > 0) " + ${strings.otAccount} ${FinanceCalculator.formatTaka(billsSum, isBn)}" else ""
                    val dedPart = if (m.absenceDeduction > 0) " − ${FinanceCalculator.formatTaka(m.absenceDeduction, isBn)}" else ""
                    val lagPart = if (cfgLag == 1) {
                        if (isBn) " (${strings.monthLabel(nextId)} এ পাবেন)" else " (paid in ${strings.monthLabel(nextId)})"
                    } else ""

                    Text(
                        text = if (isBn) {
                            "এই মাসের কাজে আয় হয়েছে $earnedStr (বেতন $grossStr + ওটি $otStr$attPart$billsPart$dedPart)$lagPart"
                        } else {
                            "This month's work earns $earnedStr (Gross $grossStr + OT $otStr$attPart$billsPart$dedPart)$lagPart."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )

            if (cfgLag == 1) {
                val srcDesc = when {
                    m.receivedOverride -> if (isBn) "(আপনার দেওয়া)" else "(entered by you)"
                    m.hasPreviousMonth -> if (isBn) "${strings.monthLabel(prevId)} এর কাজ থেকে" else "from ${strings.monthLabel(prevId)} work"
                    else -> if (isBn) "(আগের মাসের তথ্য নেই)" else "(no last-month data)"
                }
                Text(
                    text = if (isBn) {
                        "এই মাসে পেয়েছেন: ${FinanceCalculator.formatTaka(m.income, true)} $srcDesc"
                    } else {
                        "Received this month: ${FinanceCalculator.formatTaka(m.income, false)} $srcDesc"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }

            if (m.loanCashIn > 0 || m.loanCashOut > 0) {
                val netDiff = m.loanCashIn - m.loanCashOut
                Text(
                    text = "${strings.loans}: +${FinanceCalculator.formatTaka(m.loanCashIn, isBn)} / −${FinanceCalculator.formatTaka(m.loanCashOut, isBn)} = ${FinanceCalculator.formatTaka(netDiff, isBn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }

            if (cfgCarry || m.openingBalance > 0) {
                Text(
                    text = "${strings.cashInHandLastMonth}: ${FinanceCalculator.formatTaka(m.openingBalance, isBn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }

            if (m.tracked) {
                Text(
                    text = if (isBn) {
                        "মাস শেষে অবশিষ্ট: ${FinanceCalculator.formatTaka(m.closingBalance, true)}"
                    } else {
                        "Left at month end: ${FinanceCalculator.formatTaka(m.closingBalance, false)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.positive
                )
            }

            // Smart Month Snapshot Pills (Top Spending Category + Delta vs Last Month)
            if (m.topCategoryAmount > 0.0 || m.expenseDeltaVsPrevPct != null) {
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (m.topCategoryAmount > 0.0) {
                        val topName = when {
                            m.topCategoryIsMisc -> strings.miscellaneous
                            m.topCategoryKey != null -> strings.fixedExpenseName(m.topCategoryKey)
                            else -> ""
                        }
                        if (topName.isNotEmpty()) {
                            val pillShape = RoundedCornerShape(999.dp)
                            Row(
                                modifier = Modifier
                                    .softRoundedShadow(999.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.18f else 0.055f, 1.5.dp)
                                    .clip(pillShape)
                                    .background(ext.glassInputBg)
                                    .border(0.8.dp, softGlassRimBrush(ext.isDark), pillShape)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PieChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${strings.topSpendCategory}: $topName · ${FinanceCalculator.formatTaka(m.topCategoryAmount, isBn)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    m.expenseDeltaVsPrevPct?.let { delta ->
                        val absPct = FinanceCalculator.formatNumber(abs(delta), isBn, 0) + "%"
                        val isLower = delta <= 0.0
                        val sign = if (isLower) "▼" else "▲"
                        val pillShape = RoundedCornerShape(999.dp)
                        Row(
                            modifier = Modifier
                                .softRoundedShadow(999.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.18f else 0.055f, 1.5.dp)
                                .clip(pillShape)
                                .background(if (isLower) ext.positiveContainer else ext.negativeContainer)
                                .border(0.8.dp, softGlassRimBrush(ext.isDark), pillShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isLower) Icons.AutoMirrored.Rounded.TrendingDown else Icons.AutoMirrored.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = if (isLower) ext.positive else ext.negative,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$sign $absPct ${strings.vsLastMonth}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isLower) ext.positive else ext.negative
                            )
                        }
                    }
                }
            }
        }
    }
}
}
}

@Composable
private fun MiscExpenseRow(
    item: MiscExpenseEntity,
    strings: AppStrings,
    onUpdate: (MiscExpenseEntity) -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var isLabelFocused by remember { mutableStateOf(false) }
    var isAmtFocused by remember { mutableStateOf(false) }
    var label by remember(item.id) { mutableStateOf(item.label) }
    var amtText by remember(item.id) { mutableStateOf(formatEditableNumber(item.amount)) }

    LaunchedEffect(item.id, item.label, isLabelFocused) {
        if (!isLabelFocused && label != item.label) {
            label = item.label
        }
    }
    LaunchedEffect(item.id, item.amount, isAmtFocused) {
        if (!isAmtFocused) {
            val formatted = formatEditableNumber(item.amount)
            if (amtText != formatted) amtText = formatted
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlassTextField(
            value = label,
            onValueChange = {
                label = it
                onUpdate(item.copy(label = it))
            },
            placeholder = strings.item,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            minHeight = 46.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            onFocusChanged = { isLabelFocused = it },
            modifier = Modifier.weight(1f)
        )
        GlassTextField(
            value = amtText,
            onValueChange = { raw ->
                val cleaned = FinanceCalculator.normalizeNumberInput(raw)
                amtText = cleaned
                onUpdate(item.copy(amount = FinanceCalculator.parseSafeDouble(cleaned)))
            },
            placeholder = "0",
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            shape = RoundedCornerShape(12.dp),
            minHeight = 46.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            onFocusChanged = { isAmtFocused = it },
            modifier = Modifier.widthIn(min = 84.dp, max = 104.dp)
        )
        IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.Close, contentDescription = "Remove item", tint = ext.negative)
        }
    }
}
