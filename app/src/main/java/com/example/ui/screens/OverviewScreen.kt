package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.HeroChip
import com.example.ui.components.IncomeExpenseBarChart
import com.example.ui.components.MiniStatBox
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SpendingDonutChart
import com.example.ui.components.TimePickerFieldRow
import com.example.ui.components.WarmCard
import com.example.ui.strings.AppStrings
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MintTeal
import com.example.ui.theme.PeachWarm
import com.example.ui.theme.VioletPrimary
import java.util.Calendar
import java.util.Locale

@Composable
fun OverviewScreen(
    state: FinanceDashboardState,
    strings: AppStrings,
    onOpenOt: () -> Unit,
    onOpenLoans: () -> Unit,
    onOpenMonth: (String) -> Unit,
    onAddMonth: (String) -> Unit,
    onUpdateConfig: (UserConfigEntity) -> Unit,
    onBackupClick: () -> Unit,
    onRestoreFileClick: () -> Unit,
    onRestoreText: (String) -> Unit,
    onExportCsvClick: () -> Unit,
    onResetData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val ov = state.overview
    val cfg = state.config
    val isBn = strings.isBengali

    var salaryExpanded by remember { mutableStateOf(false) }
    var pasteExpanded by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("") }
    var showAddMonthDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                EspressoHeroCard(
                    kicker = strings.totalSavedTracked,
                    amountText = FinanceCalculator.formatTaka(ov.totalSavedTracked, isBn),
                    isNegative = ov.totalSavedTracked < 0,
                    pillText = strings.monthsTrackedPill(ov.trackedCount, ov.totalMonthsCount)
                ) {
                    HeroChip(
                        label = strings.income,
                        value = FinanceCalculator.formatTaka(ov.totalIncome, isBn)
                    )
                    HeroChip(
                        label = strings.expenses,
                        value = FinanceCalculator.formatTaka(ov.totalExpensesTracked, isBn)
                    )
                    HeroChip(
                        label = strings.otTotal,
                        value = "${FinanceCalculator.formatTaka(ov.totalOtPayAll, isBn)} · ${strings.hoursUnit(ov.totalOtHours)}"
                    )
                }
            }

            if (ov.pendingPayAmount > 0.0 && ov.pendingSourceMonthId != null && ov.pendingPayMonthId != null) {
                item {
                    WarmCard {
                        CardSectionHeader(
                            icon = Icons.Rounded.HourglassBottom,
                            title = strings.waitingToBePaid,
                            iconTint = CoralAccent,
                            iconContainerColor = PeachWarm.copy(alpha = 0.24f)
                        )
                        Text(
                            text = FinanceCalculator.formatTaka(ov.pendingPayAmount, isBn),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.workPayIn(ov.pendingSourceMonthId, ov.pendingPayMonthId),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                }
            }

            if (ov.cashInHand != null && ov.cashInHandMonthId != null) {
                item {
                    val nextCarried = if (cfg.carryOverCash && ov.cashInHand > 0.0) {
                        FinanceCalculator.nextMonthId(ov.cashInHandMonthId)
                    } else null
                    WarmCard {
                        CardSectionHeader(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = strings.cashInHand,
                            iconTint = MintTeal,
                            iconContainerColor = MintTeal.copy(alpha = 0.16f)
                        )
                        Text(
                            text = FinanceCalculator.formatTaka(ov.cashInHand, isBn),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.leftAtMonthEndNote(ov.cashInHandMonthId, nextCarried),
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    }
                }
            }

            item {
                WarmCard(
                    onClick = onOpenOt,
                    modifier = Modifier.testTag("overview_ot_card")
                ) {
                    CardSectionHeader(
                        icon = Icons.Rounded.Schedule,
                        title = strings.otAccount,
                        trailing = {
                            Text(
                                text = "${strings.open} ›",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatBox(
                            label = strings.totalOt,
                            value = FinanceCalculator.formatTaka(ov.totalOtPayAll, isBn),
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatBox(
                            label = strings.hours,
                            value = strings.hoursUnit(ov.totalOtHours),
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatBox(
                            label = strings.daysLogged,
                            value = if (isBn) FinanceCalculator.toBanglaDigits(state.otEntries.size.toString()) else state.otEntries.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                val lt = state.loanTotals
                WarmCard(
                    onClick = onOpenLoans,
                    modifier = Modifier.testTag("overview_loans_card")
                ) {
                    CardSectionHeader(
                        icon = Icons.Rounded.Handshake,
                        title = strings.loans,
                        iconTint = CoralAccent,
                        iconContainerColor = CoralAccent.copy(alpha = 0.14f),
                        trailing = {
                            Text(
                                text = "${strings.open} ›",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatBox(
                            label = strings.youOwe,
                            value = FinanceCalculator.formatTaka(lt.youOwe, isBn),
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatBox(
                            label = strings.youWillGet,
                            value = FinanceCalculator.formatTaka(lt.youWillGet, isBn),
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatBox(
                            label = strings.net,
                            value = FinanceCalculator.formatTaka(lt.netPosition, isBn),
                            valueColor = if (lt.netPosition < 0) ext.negative else ext.positive,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (state.months.isNotEmpty()) {
                item {
                    WarmCard {
                        CardSectionHeader(icon = Icons.Rounded.BarChart, title = strings.incomeVsExpenses)
                        val chartMonths = state.months.takeLast(6)
                        IncomeExpenseBarChart(
                            labels = chartMonths.map { strings.shortMonthLabel(it.record.monthId) },
                            incomes = chartMonths.map { it.income },
                            expenses = chartMonths.map { it.totalExpenses },
                            isBengali = isBn
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            LegendDot(color = VioletPrimary, label = strings.income)
                            LegendDot(color = CoralAccent, label = strings.expenses)
                        }
                    }
                }
            }

            item {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.PieChart, title = strings.whereMoneyGoes)
                    val slices = ov.categoryBreakdowns.map { cb ->
                        val title = if (cb.isMisc) strings.miscellaneous else strings.fixedExpenseName(cb.key!!)
                        title to cb.amount
                    }
                    val totalSpent = ov.categoryBreakdowns.sumOf { it.amount }
                    SpendingDonutChart(
                        slices = slices,
                        totalSpentText = FinanceCalculator.formatTaka(totalSpent, isBn),
                        spentLabel = strings.spent
                    )
                }
            }

            item {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Lightbulb, title = strings.insights)
                    ov.bestMonth?.let { best ->
                        InsightBanner(
                            icon = Icons.Rounded.EmojiEvents,
                            iconTint = ext.positive,
                            text = if (isBn) {
                                "সেরা মাস: ${strings.monthLabel(best.record.monthId)} (${FinanceCalculator.formatTaka(best.netSurplus, true)} সঞ্চয়)"
                            } else {
                                "Best month: ${strings.monthLabel(best.record.monthId)} saved ${FinanceCalculator.formatTaka(best.netSurplus, false)}."
                            }
                        )
                    }
                    ov.worstMonth?.let { worst ->
                        InsightBanner(
                            icon = Icons.Rounded.Warning,
                            iconTint = ext.negative,
                            text = if (isBn) {
                                "সবচেয়ে কঠিন মাস: ${strings.monthLabel(worst.record.monthId)} (${FinanceCalculator.formatTaka(worst.netSurplus, true)})"
                            } else {
                                "Toughest month: ${strings.monthLabel(worst.record.monthId)} (${FinanceCalculator.formatTaka(worst.netSurplus, false)})."
                            }
                        )
                    }
                    if (ov.otMonthCount > 0) {
                        InsightBanner(
                            icon = Icons.Rounded.Schedule,
                            iconTint = MaterialTheme.colorScheme.primary,
                            text = if (isBn) {
                                "যেসব মাসে ওটি করেছেন, সেখানে গড়ে ${strings.hoursUnit(ov.avgOtHoursPerOtMonth)}। এক মাসে সর্বোচ্চ ${FinanceCalculator.formatTaka(ov.maxOtPaySingleMonth, true)} পর্যন্ত।"
                            } else {
                                "OT averages ${FinanceCalculator.formatNumber(ov.avgOtHoursPerOtMonth, false, 0)} hrs in months you worked it, adding up to ${FinanceCalculator.formatTaka(ov.maxOtPaySingleMonth, false)} in one month."
                            }
                        )
                    }
                    if (ov.rentShareOfIncome > 0.0) {
                        val pct = (ov.rentShareOfIncome * 100).toInt()
                        InsightBanner(
                            icon = Icons.Rounded.Home,
                            iconTint = MaterialTheme.colorScheme.primary,
                            text = if (isBn) {
                                "হিসাবকৃত মাসগুলোতে আয়ের ${FinanceCalculator.toBanglaDigits(pct.toString())}% গেছে বাড়ি ভাড়ায়।"
                            } else {
                                "House rent took $pct% of income in tracked months."
                            }
                        )
                    }
                    InsightBanner(
                        icon = Icons.Rounded.Info,
                        iconTint = ext.mutedText,
                        text = strings.noExpensesNote
                    )
                }
            }

            item {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.TableChart, title = strings.monthlyTable)
                    Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Row(
                            modifier = Modifier
                                .width(520.dp)
                                .padding(vertical = 6.dp)
                        ) {
                            TableCell(strings.month, weight = 1.2f, alignStart = true, isHeader = true)
                            TableCell(strings.navOt, weight = 0.7f, isHeader = true)
                            TableCell(strings.income, weight = 1f, isHeader = true)
                            TableCell(strings.expenses, weight = 1f, isHeader = true)
                            TableCell(strings.net, weight = 1f, isHeader = true)
                            TableCell(strings.inHand, weight = 1f, isHeader = true)
                        }
                        HorizontalDivider(color = ext.border)
                        state.months.forEach { m ->
                            Row(
                                modifier = Modifier
                                    .width(520.dp)
                                    .clickable { onOpenMonth(m.record.monthId) }
                                    .padding(vertical = 9.dp)
                            ) {
                                TableCell(strings.monthLabel(m.record.monthId), weight = 1.2f, alignStart = true, bold = true)
                                TableCell(strings.hoursUnit(m.otHours), weight = 0.7f)
                                TableCell(FinanceCalculator.formatTaka(m.income, isBn), weight = 1f)
                                TableCell(
                                    if (m.tracked) FinanceCalculator.formatTaka(m.totalExpenses, isBn) else "—",
                                    weight = 1f
                                )
                                TableCell(
                                    if (m.tracked) FinanceCalculator.formatTaka(m.netSurplus, isBn) else "—",
                                    weight = 1f,
                                    color = if (!m.tracked) ext.mutedText else if (m.netSurplus >= 0) ext.positive else ext.negative
                                )
                                TableCell(
                                    if (m.tracked) FinanceCalculator.formatTaka(m.closingBalance, isBn) else "—",
                                    weight = 1f
                                )
                            }
                            HorizontalDivider(color = ext.border.copy(alpha = 0.6f))
                        }
                    }
                }
            }

            item {
                WarmCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { salaryExpanded = !salaryExpanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ext.softSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.salarySetup, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = if (salaryExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null
                        )
                    }
                    AnimatedVisibility(visible = salaryExpanded) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            NumericInputRow(Icons.Rounded.Work, strings.basicSalary, cfg.basicSalary, { onUpdateConfig(cfg.copy(basicSalary = it)) })
                            NumericInputRow(Icons.Rounded.Home, strings.houseAllowance, cfg.houseAllowance, { onUpdateConfig(cfg.copy(houseAllowance = it)) })
                            NumericInputRow(Icons.Rounded.LocalHospital, strings.medAllowance, cfg.medicalAllowance, { onUpdateConfig(cfg.copy(medicalAllowance = it)) })
                            NumericInputRow(Icons.Rounded.DirectionsBus, strings.travelAllowance, cfg.travelAllowance, { onUpdateConfig(cfg.copy(travelAllowance = it)) })
                            NumericInputRow(Icons.Rounded.Fastfood, strings.foodAllowance, cfg.foodAllowance, { onUpdateConfig(cfg.copy(foodAllowance = it)) })
                            NumericInputRow(Icons.Rounded.Schedule, strings.otRatePerHour, cfg.otRate, { onUpdateConfig(cfg.copy(otRate = it)) })
                            NumericInputRow(Icons.Rounded.Restaurant, strings.defaultTiffinBill, cfg.defaultTiffinBill, { onUpdateConfig(cfg.copy(defaultTiffinBill = it)) })
                            NumericInputRow(Icons.Rounded.Schedule, strings.tiffinAfterLabel, cfg.tiffinAfterHours, { onUpdateConfig(cfg.copy(tiffinAfterHours = if (it > 0) it else 10.0)) })
                            NumericInputRow(Icons.Rounded.Nightlight, strings.defaultNightBill, cfg.defaultNightBill, { onUpdateConfig(cfg.copy(defaultNightBill = it)) })
                            TimePickerFieldRow(
                                icon = Icons.Rounded.Schedule,
                                label = strings.dutyStartTime,
                                timeValue = cfg.dutyStartTime,
                                onTimeSelected = { onUpdateConfig(cfg.copy(dutyStartTime = it)) }
                            )
                            TimePickerFieldRow(
                                icon = Icons.Rounded.Schedule,
                                label = strings.dutyEndTime,
                                subtitle = strings.otStartsAfter,
                                timeValue = cfg.dutyEndTime,
                                onTimeSelected = { onUpdateConfig(cfg.copy(dutyEndTime = it)) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(strings.salaryIsPaid, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(strings.salaryLagDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                FilterChip(selected = cfg.salaryLagMonths == 1, onClick = { onUpdateConfig(cfg.copy(salaryLagMonths = 1)) }, label = { Text(strings.nextMonth) })
                                FilterChip(selected = cfg.salaryLagMonths == 0, onClick = { onUpdateConfig(cfg.copy(salaryLagMonths = 0)) }, label = { Text(strings.sameMonth) })
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            ToggleSettingRow(
                                label = strings.countLoansLabel,
                                description = strings.countLoansDesc,
                                checked = cfg.countLoansInBalance,
                                onCheckedChange = { onUpdateConfig(cfg.copy(countLoansInBalance = it)) }
                            )
                            ToggleSettingRow(
                                label = strings.carryOverLabel,
                                description = strings.carryOverDesc,
                                checked = cfg.carryOverCash,
                                onCheckedChange = { onUpdateConfig(cfg.copy(carryOverCash = it)) }
                            )
                        }
                    }
                }
            }

            item {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.CalendarMonth, title = strings.addMonth)
                    Button(
                        onClick = { showAddMonthDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.addMonth)
                    }
                }
            }

            item {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Lock, title = strings.yourData)
                    Text(
                        text = strings.yourDataDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackupClick,
                            modifier = Modifier.weight(1f).testTag("backup_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.backupJson)
                        }
                        OutlinedButton(
                            onClick = onRestoreFileClick,
                            modifier = Modifier.weight(1f).testTag("restore_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.restoreFile)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.restoreTextTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { pasteExpanded = !pasteExpanded }
                            .padding(vertical = 4.dp)
                    )
                    AnimatedVisibility(visible = pasteExpanded) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            OutlinedTextField(
                                value = pasteText,
                                onValueChange = { pasteText = it },
                                placeholder = { Text(strings.pasteBackupHint) },
                                minLines = 3,
                                maxLines = 5,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    onRestoreText(pasteText)
                                    pasteText = ""
                                    pasteExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(strings.restore)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportCsvClick,
                            modifier = Modifier.weight(1f).testTag("export_csv_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.exportCsv)
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.weight(1f).testTag("reset_data_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.resetData, color = ext.negative)
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        ConfirmActionDialog(
            message = strings.resetConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = onResetData,
            onDismiss = { showResetConfirm = false }
        )
    }

    if (showAddMonthDialog) {
        PickMonthDialog(
            strings = strings,
            onConfirm = { mId ->
                onAddMonth(mId)
                showAddMonthDialog = false
            },
            onDismiss = { showAddMonthDialog = false }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val ext = LocalFinanceColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
    }
}

@Composable
private fun InsightBanner(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    text: String
) {
    val ext = LocalFinanceColors.current
    Surface(
        color = ext.softSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.TableCell(
    text: String,
    weight: Float,
    alignStart: Boolean = false,
    isHeader: Boolean = false,
    bold: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val ext = LocalFinanceColors.current
    Text(
        text = text,
        style = if (isHeader) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
        fontWeight = if (isHeader || bold) FontWeight.SemiBold else FontWeight.Normal,
        color = if (isHeader) ext.mutedText else color,
        textAlign = if (alignStart) TextAlign.Start else TextAlign.End,
        modifier = Modifier
            .weight(weight)
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun ToggleSettingRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val ext = LocalFinanceColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(description, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PickMonthDialog(
    strings: AppStrings,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cal = Calendar.getInstance()
    var year by remember { mutableIntStateOf(cal.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(cal.get(Calendar.MONTH) + 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addMonth) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { year -= 1 }) { Text("−") }
                    Text(
                        text = if (strings.isBengali) FinanceCalculator.toBanglaDigits(year.toString()) else year.toString(),
                        style = MaterialTheme.typography.titleLarge
                    )
                    OutlinedButton(onClick = { year += 1 }) { Text("+") }
                }
                val chunked = (1..12).chunked(4)
                chunked.forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowMonths.forEach { m ->
                            val mId = "%04d-%02d".format(Locale.US, year, m)
                            FilterChip(
                                selected = month == m,
                                onClick = { month = m },
                                label = { Text(strings.shortMonthLabel(mId)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mId = "%04d-%02d".format(Locale.US, year, month)
                    onConfirm(mId)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.addMonth)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
