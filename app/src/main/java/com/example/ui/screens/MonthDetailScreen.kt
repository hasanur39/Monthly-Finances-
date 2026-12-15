package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.MiscExpenseEntity
import com.example.data.local.entity.MonthRecordEntity
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.FixedExpenseKey
import com.example.domain.model.MonthComputed
import com.example.ui.components.AdaptiveTwoColumn
import com.example.ui.components.AppFooter
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.ConfirmActionDialog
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
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun MonthDetailScreen(
    state: FinanceDashboardState,
    selectedMonthId: String,
    strings: AppStrings,
    onSelectMonth: (String) -> Unit,
    onAddNextMonth: () -> Unit,
    onDeleteMonth: (String) -> Unit,
    onOpenOtTab: () -> Unit,
    onOpenMonthlyReport: () -> Unit,
    onOpenExpensesReport: () -> Unit,
    onSaveEarnings: (String, Double, Double, Double, Double, Double?, Double?) -> Unit,
    onSaveFixedExpenses: (String, Double, Double, Double, Double, Double, Double, Double, Double) -> Unit,
    onAddMisc: (String, String, Double) -> Unit,
    onUpdateMisc: (MiscExpenseEntity) -> Unit,
    onDeleteMisc: (Long) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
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
    var showDeleteMonthConfirm by remember(rec.monthId) { mutableStateOf(false) }
    var pendingDeleteMiscId by remember { mutableStateOf<Long?>(null) }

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
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenMonthlyReport,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                        modifier = Modifier
                            .weight(1f)
                            .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                            .testTag("open_month_report_button")
                    ) {
                        Icon(Icons.Rounded.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.viewMonthlyReport} ›",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { showDeleteMonthConfirm = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ext.negative.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ext.glassInputBg,
                            contentColor = ext.negative
                        ),
                        modifier = Modifier
                            .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                            .testTag("delete_month_button")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = strings.deleteMonth, modifier = Modifier.size(18.dp))
                    }
                }
            }

            item(key = "month_income_vs_expense", contentType = "comparison") {
                MonthIncomeExpenseSideBySideCard(
                    income = m.income,
                    expenses = m.totalExpenses,
                    strings = strings,
                    isBn = isBn,
                    onOpenExpensesReport = onOpenExpensesReport
                )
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
                                onSave = { otHrs, att, tif, absDays, recvOv, openOv ->
                                    focusManager.clearFocus()
                                    onSaveEarnings(rec.monthId, otHrs, att, tif, absDays, recvOv, openOv)
                                    onShowMessage(strings.savedMsg)
                                }
                            )
                        },
                        second = {
                            MonthFixedExpensesCard(
                                rec = rec,
                                strings = strings,
                                onSave = { r, w, e, g, i, f, med, sh ->
                                    focusManager.clearFocus()
                                    onSaveFixedExpenses(rec.monthId, r, w, e, g, i, f, med, sh)
                                    onShowMessage(strings.savedMsg)
                                }
                            )
                        }
                    )
                }

                item(key = "month_misc_note_wide", contentType = "two_col_misc_note") {
                    AdaptiveTwoColumn(
                        first = {
                            MiscExpenseSectionCard(
                                monthId = rec.monthId,
                                miscExpenses = m.miscExpenses,
                                strings = strings,
                                isBn = isBn,
                                onAddMisc = { lbl, amt ->
                                    focusManager.clearFocus()
                                    onAddMisc(rec.monthId, lbl, amt)
                                    onShowMessage(strings.savedMsg)
                                },
                                onUpdateMisc = { item ->
                                    focusManager.clearFocus()
                                    onUpdateMisc(item)
                                    onShowMessage(strings.savedMsg)
                                },
                                onDeleteMiscClick = { pendingDeleteMiscId = it },
                                onInvalidMisc = { onShowMessage(strings.enterItemAndAmount) }
                            )
                        },
                        second = {
                            MonthNoteCard(
                                rec = rec,
                                strings = strings,
                                onSaveNote = { note ->
                                    focusManager.clearFocus()
                                    onSaveNote(rec.monthId, note)
                                    onShowMessage(strings.savedMsg)
                                }
                            )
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
                        onSave = { otHrs, att, tif, absDays, recvOv, openOv ->
                            focusManager.clearFocus()
                            onSaveEarnings(rec.monthId, otHrs, att, tif, absDays, recvOv, openOv)
                            onShowMessage(strings.savedMsg)
                        }
                    )
                }

                item(key = "month_fixed", contentType = "fixed_form") {
                    MonthFixedExpensesCard(
                        rec = rec,
                        strings = strings,
                        onSave = { r, w, e, g, i, f, med, sh ->
                            focusManager.clearFocus()
                            onSaveFixedExpenses(rec.monthId, r, w, e, g, i, f, med, sh)
                            onShowMessage(strings.savedMsg)
                        }
                    )
                }

                item(key = "month_misc_card", contentType = "misc_card") {
                    MiscExpenseSectionCard(
                        monthId = rec.monthId,
                        miscExpenses = m.miscExpenses,
                        strings = strings,
                        isBn = isBn,
                        onAddMisc = { lbl, amt ->
                            focusManager.clearFocus()
                            onAddMisc(rec.monthId, lbl, amt)
                            onShowMessage(strings.savedMsg)
                        },
                        onUpdateMisc = { item ->
                            focusManager.clearFocus()
                            onUpdateMisc(item)
                            onShowMessage(strings.savedMsg)
                        },
                        onDeleteMiscClick = { pendingDeleteMiscId = it },
                        onInvalidMisc = { onShowMessage(strings.enterItemAndAmount) }
                    )
                }

                item(key = "month_note", contentType = "note") {
                    MonthNoteCard(
                        rec = rec,
                        strings = strings,
                        onSaveNote = { note ->
                            focusManager.clearFocus()
                            onSaveNote(rec.monthId, note)
                            onShowMessage(strings.savedMsg)
                        }
                    )
                }
            }

            item(key = "month_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }

    if (showDeleteMonthConfirm) {
        ConfirmActionDialog(
            message = strings.deleteMonthConfirm(rec.monthId),
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteMonth(rec.monthId)
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { showDeleteMonthConfirm = false }
        )
    }

    pendingDeleteMiscId?.let { miscId ->
        ConfirmActionDialog(
            message = strings.deleteExpenseConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteMisc(miscId)
                onShowMessage(strings.deletedMsg)
            },
            onDismiss = { pendingDeleteMiscId = null }
        )
    }
}

@Composable
private fun MonthIncomeExpenseSideBySideCard(
    income: Double,
    expenses: Double,
    strings: AppStrings,
    isBn: Boolean,
    onOpenExpensesReport: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val isExtraNarrow = LocalScreenLayout.current.isExtraNarrow
    val ratio = if (income > 0.0) (expenses / income).toFloat().coerceIn(0f, 1f) else 0f
    val pct = if (income > 0.0) ((expenses / income) * 100.0).roundToInt() else 0

    WarmCard {
        CardSectionHeader(
            icon = Icons.Rounded.PieChart,
            title = strings.incomeAndExpenses,
            trailing = {
                OutlinedButton(
                    onClick = onOpenExpensesReport,
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${strings.reportExpensesTab} ›",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        )
        if (isExtraNarrow) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ComparisonPanelBox(
                    label = strings.income,
                    amount = FinanceCalculator.formatTaka(income, isBn),
                    accentColor = ext.positive,
                    containerColor = ext.positiveContainer,
                    modifier = Modifier.fillMaxWidth()
                )
                ComparisonPanelBox(
                    label = strings.expenses,
                    amount = FinanceCalculator.formatTaka(expenses, isBn),
                    accentColor = ext.negative,
                    containerColor = ext.negativeContainer,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComparisonPanelBox(
                    label = strings.income,
                    amount = FinanceCalculator.formatTaka(income, isBn),
                    accentColor = ext.positive,
                    containerColor = ext.positiveContainer,
                    modifier = Modifier.weight(1f)
                )
                ComparisonPanelBox(
                    label = strings.expenses,
                    amount = FinanceCalculator.formatTaka(expenses, isBn),
                    accentColor = ext.negative,
                    containerColor = ext.negativeContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { ratio },
            color = if (expenses > income && income > 0.0) ext.negative else MaterialTheme.colorScheme.primary,
            trackColor = ext.border,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.spentOfIncomePct(pct),
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText
        )
    }
}

@Composable
private fun ComparisonPanelBox(
    label: String,
    amount: String,
    accentColor: androidx.compose.ui.graphics.Color,
    containerColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val boxShape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .softRoundedShadow(16.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
            .clip(boxShape)
            .background(containerColor)
            .border(0.9.dp, softGlassRimBrush(ext.isDark), boxShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MonthEarningsCard(
    m: MonthComputed,
    rec: MonthRecordEntity,
    cfg: UserConfigEntity,
    strings: AppStrings,
    isBn: Boolean,
    onOpenOtTab: () -> Unit,
    onSave: (Double, Double, Double, Double, Double?, Double?) -> Unit
) {
    val ext = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    var manualOt by remember(rec.monthId, rec.manualOtHours) { mutableDoubleStateOf(rec.manualOtHours) }
    var attBonus by remember(rec.monthId, rec.attendanceBonus) { mutableDoubleStateOf(rec.attendanceBonus) }
    var tiffinBonus by remember(rec.monthId, rec.tiffinBonus) { mutableDoubleStateOf(rec.tiffinBonus) }
    var absentDays by remember(rec.monthId, rec.absentDays) { mutableDoubleStateOf(rec.absentDays) }
    var receivedOv by remember(rec.monthId, rec.receivedOverride) { mutableStateOf(rec.receivedOverride) }
    var openingOv by remember(rec.monthId, rec.openingBalanceOverride) { mutableStateOf(rec.openingBalanceOverride) }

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
                value = manualOt,
                onValueChange = { manualOt = it }
            )
        }
        NumericInputRow(
            icon = Icons.Rounded.EmojiEvents,
            label = strings.attendanceBonus,
            value = attBonus,
            onValueChange = { attBonus = it },
            testTag = "month_attendance_input"
        )
        NumericInputRow(
            icon = Icons.Rounded.Restaurant,
            label = strings.tiffinAllowance,
            value = tiffinBonus,
            onValueChange = { tiffinBonus = it },
            testTag = "month_tiffin_input"
        )
        NumericInputRow(
            icon = Icons.Rounded.Block,
            label = strings.absentDays,
            value = absentDays,
            onValueChange = { absentDays = it }
        )
        if (cfg.salaryLagMonths == 1) {
            NumericInputRow(
                icon = Icons.Rounded.Payments,
                label = strings.payReceivedMonth,
                subtitle = strings.autoFromLastMonthHint,
                value = receivedOv ?: 0.0,
                isNullableValue = receivedOv == null,
                allowEmptyNull = true,
                placeholder = FinanceCalculator.formatNumber(m.recvAuto, isBn, 0),
                onValueChange = {},
                onNullableChange = { receivedOv = it },
                trailingAction = {
                    IconButton(onClick = {
                        focusManager.clearFocus()
                        receivedOv = null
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
                value = openingOv ?: 0.0,
                isNullableValue = openingOv == null,
                allowEmptyNull = true,
                placeholder = FinanceCalculator.formatNumber(m.carryAuto, isBn, 0),
                onValueChange = {},
                onNullableChange = { openingOv = it },
                trailingAction = {
                    IconButton(onClick = {
                        focusManager.clearFocus()
                        openingOv = null
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Auto")
                    }
                }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        SilkGradientButton(
            text = strings.saveEarnings,
            icon = Icons.Rounded.Save,
            onClick = {
                onSave(manualOt, attBonus, tiffinBonus, absentDays, receivedOv, openingOv)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_month_earnings_button")
        )
    }
}

@Composable
private fun MonthFixedExpensesCard(
    rec: MonthRecordEntity,
    strings: AppStrings,
    onSave: (Double, Double, Double, Double, Double, Double, Double, Double) -> Unit
) {
    var rent by remember(rec.monthId, rec.rentExpense) { mutableDoubleStateOf(rec.rentExpense) }
    var wife by remember(rec.monthId, rec.wifeExpense) { mutableDoubleStateOf(rec.wifeExpense) }
    var elec by remember(rec.monthId, rec.electricityExpense) { mutableDoubleStateOf(rec.electricityExpense) }
    var gas by remember(rec.monthId, rec.gasExpense) { mutableDoubleStateOf(rec.gasExpense) }
    var internet by remember(rec.monthId, rec.internetExpense) { mutableDoubleStateOf(rec.internetExpense) }
    var food by remember(rec.monthId, rec.foodExpense) { mutableDoubleStateOf(rec.foodExpense) }
    var medical by remember(rec.monthId, rec.medicalExpense) { mutableDoubleStateOf(rec.medicalExpense) }
    var shopping by remember(rec.monthId, rec.shoppingExpense) { mutableDoubleStateOf(rec.shoppingExpense) }

    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.PushPin, title = strings.fixedExpenses)
        NumericInputRow(
            icon = Icons.Rounded.Home,
            label = strings.fixedExpenseName(FixedExpenseKey.RENT),
            value = rent,
            onValueChange = { rent = it },
            testTag = "fixed_rent"
        )
        NumericInputRow(
            icon = Icons.Rounded.Face,
            label = strings.fixedExpenseName(FixedExpenseKey.WIFE),
            value = wife,
            onValueChange = { wife = it },
            testTag = "fixed_wife"
        )
        NumericInputRow(
            icon = Icons.Rounded.Bolt,
            label = strings.fixedExpenseName(FixedExpenseKey.ELECTRICITY),
            value = elec,
            onValueChange = { elec = it },
            testTag = "fixed_electricity"
        )
        NumericInputRow(
            icon = Icons.Rounded.LocalFireDepartment,
            label = strings.fixedExpenseName(FixedExpenseKey.GAS),
            value = gas,
            onValueChange = { gas = it },
            testTag = "fixed_gas"
        )
        NumericInputRow(
            icon = Icons.Rounded.Wifi,
            label = strings.fixedExpenseName(FixedExpenseKey.INTERNET),
            value = internet,
            onValueChange = { internet = it },
            testTag = "fixed_internet"
        )
        NumericInputRow(
            icon = Icons.Rounded.Restaurant,
            label = strings.fixedExpenseName(FixedExpenseKey.FOOD),
            value = food,
            onValueChange = { food = it },
            testTag = "fixed_food"
        )
        NumericInputRow(
            icon = Icons.Rounded.LocalHospital,
            label = strings.fixedExpenseName(FixedExpenseKey.MEDICAL),
            value = medical,
            onValueChange = { medical = it },
            testTag = "fixed_medical"
        )
        NumericInputRow(
            icon = Icons.Rounded.ShoppingBag,
            label = strings.fixedExpenseName(FixedExpenseKey.SHOPPING),
            value = shopping,
            onValueChange = { shopping = it },
            testTag = "fixed_shopping"
        )
        Spacer(modifier = Modifier.height(8.dp))
        SilkGradientButton(
            text = strings.saveExpenses,
            icon = Icons.Rounded.Save,
            onClick = {
                onSave(rent, wife, elec, gas, internet, food, medical, shopping)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_month_fixed_button")
        )
    }
}

@Composable
private fun MiscExpenseSectionCard(
    monthId: String,
    miscExpenses: List<MiscExpenseEntity>,
    strings: AppStrings,
    isBn: Boolean,
    onAddMisc: (String, Double) -> Unit,
    onUpdateMisc: (MiscExpenseEntity) -> Unit,
    onDeleteMiscClick: (Long) -> Unit,
    onInvalidMisc: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var newLabel by remember(monthId) { mutableStateOf("") }
    var newAmountText by remember(monthId) { mutableStateOf("") }

    WarmCard(animateSize = true) {
        CardSectionHeader(icon = Icons.Rounded.Receipt, title = strings.miscellaneous)
        if (miscExpenses.isEmpty()) {
            Text(
                text = strings.noItemsYet,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        } else {
            miscExpenses.forEachIndexed { idx, misc ->
                MiscExpenseItemRow(
                    item = misc,
                    strings = strings,
                    isBn = isBn,
                    onUpdate = onUpdateMisc,
                    onDeleteClick = { onDeleteMiscClick(misc.id) },
                    onInvalid = onInvalidMisc
                )
                if (idx < miscExpenses.lastIndex) {
                    HorizontalDivider(color = ext.border.copy(alpha = 0.55f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        val addBoxShape = RoundedCornerShape(14.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(addBoxShape)
                .background(softInnerGlassBrush(ext.isDark))
                .border(0.9.dp, softGlassRimBrush(ext.isDark), addBoxShape)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = strings.addExpenseItem,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassTextField(
                    value = newLabel,
                    onValueChange = { newLabel = it },
                    placeholder = strings.item,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 42.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_misc_label_input")
                )
                GlassTextField(
                    value = newAmountText,
                    onValueChange = { newAmountText = FinanceCalculator.normalizeNumberInput(it) },
                    placeholder = strings.amount,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 42.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .widthIn(min = 90.dp, max = 112.dp)
                        .testTag("add_misc_amount_input")
                )
            }
            SilkGradientButton(
                text = strings.saveItem,
                icon = Icons.Rounded.Add,
                onClick = {
                    val amt = FinanceCalculator.parseSafeDouble(newAmountText)
                    if (newLabel.isBlank() || amt <= 0.0) {
                        onInvalidMisc()
                    } else {
                        onAddMisc(newLabel.trim(), amt)
                        newLabel = ""
                        newAmountText = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_misc_button")
            )
        }
    }
}

@Composable
private fun MiscExpenseItemRow(
    item: MiscExpenseEntity,
    strings: AppStrings,
    isBn: Boolean,
    onUpdate: (MiscExpenseEntity) -> Unit,
    onDeleteClick: () -> Unit,
    onInvalid: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var isEditing by remember(item.id) { mutableStateOf(false) }
    var editLabel by remember(item.id, item.label, isEditing) { mutableStateOf(item.label) }
    var editAmtText by remember(item.id, item.amount, isEditing) {
        mutableStateOf(formatEditableNumber(item.amount))
    }

    if (isEditing) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassTextField(
                    value = editLabel,
                    onValueChange = { editLabel = it },
                    placeholder = strings.item,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 46.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                )
                GlassTextField(
                    value = editAmtText,
                    onValueChange = { editAmtText = FinanceCalculator.normalizeNumberInput(it) },
                    placeholder = "0",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End,
                    shape = RoundedCornerShape(12.dp),
                    minHeight = 46.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.widthIn(min = 84.dp, max = 106.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { isEditing = false },
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.cancel, style = MaterialTheme.typography.labelMedium)
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = {
                        val amt = FinanceCalculator.parseSafeDouble(editAmtText)
                        if (editLabel.isBlank() || amt <= 0.0) {
                            onInvalid()
                        } else {
                            onUpdate(item.copy(label = editLabel.trim(), amount = amt))
                            isEditing = false
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.save, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = item.label.ifBlank { strings.item },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = FinanceCalculator.formatTaka(item.amount, isBn),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = { isEditing = true },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = strings.edit,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = "Delete",
                    tint = ext.negative,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MonthNoteCard(
    rec: MonthRecordEntity,
    strings: AppStrings,
    onSaveNote: (String) -> Unit
) {
    var noteText by remember(rec.monthId, rec.note) { mutableStateOf(rec.note) }

    WarmCard {
        CardSectionHeader(icon = Icons.Rounded.Description, title = strings.note)
        GlassTextField(
            value = noteText,
            onValueChange = { noteText = it },
            placeholder = strings.noteOptional,
            singleLine = false,
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        SilkGradientButton(
            text = strings.saveNote,
            icon = Icons.Rounded.Save,
            onClick = { onSaveNote(noteText) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_month_note_button")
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
