package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.update.UpdateCheckStatus
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.ui.components.AdaptiveTwoColumn
import com.example.ui.components.AppFooter
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.HeroChip
import com.example.ui.components.IncomeExpenseBarChart
import com.example.ui.components.MiniStatBox
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.softRoundedShadow
import com.example.ui.components.SpendingDonutChart
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.RoseTerracotta
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

@Composable
fun OverviewScreen(
    state: FinanceDashboardState,
    strings: AppStrings,
    updateStatus: UpdateCheckStatus = UpdateCheckStatus.Idle,
    onOpenOt: () -> Unit,
    onOpenLoans: () -> Unit,
    onOpenMonth: (String) -> Unit,
    onAddMonth: (String) -> Unit,
    onBackupClick: () -> Unit,
    onRestoreFileClick: () -> Unit,
    onRestoreText: (String) -> Unit,
    onExportCsvClick: () -> Unit,
    onCheckUpdatesClick: () -> Unit = {},
    onResetData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val ov = state.overview
    val smart = ov.smartMetrics
    val cfg = state.config
    val isBn = strings.isBengali

    var pasteExpanded by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("") }
    var showAddMonthDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPasteRestoreConfirm by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val chartMonths = remember(state.months) { state.months.takeLast(6) }
    val chartLabels = remember(chartMonths, isBn) {
        chartMonths.map { strings.shortMonthLabel(it.record.monthId) }
    }
    val chartIncomes = remember(chartMonths) { chartMonths.map { it.income } }
    val chartExpenses = remember(chartMonths) { chartMonths.map { it.totalExpenses } }
    val donutSlices = remember(ov.categoryBreakdowns, isBn) {
        ov.categoryBreakdowns.map { cb ->
            val title = if (cb.isMisc) strings.miscellaneous else strings.fixedExpenseName(cb.key!!)
            title to cb.amount
        }
    }
    val totalSpentText = remember(ov.categoryBreakdowns, isBn) {
        FinanceCalculator.formatTaka(ov.categoryBreakdowns.sumOf { it.amount }, isBn)
    }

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
            item(key = "ov_hero", contentType = "hero") {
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

            // Pending Pay & Cash in Hand (responsive 2-col on wide displays)
            val showPending = ov.pendingPayAmount > 0.0 && ov.pendingSourceMonthId != null && ov.pendingPayMonthId != null
            val showCash = ov.cashInHand != null && ov.cashInHandMonthId != null
            if (showPending && showCash) {
                item(key = "ov_pending_cash", contentType = "two_col_stat") {
                    AdaptiveTwoColumn(
                        first = { PendingPayCard(ov, isBn, strings, ext) },
                        second = { CashInHandCard(ov, cfg.carryOverCash, isBn, strings, ext) }
                    )
                }
            } else if (showPending) {
                item(key = "ov_pending", contentType = "stat") { PendingPayCard(ov, isBn, strings, ext) }
            } else if (showCash) {
                item(key = "ov_cash", contentType = "stat") { CashInHandCard(ov, cfg.carryOverCash, isBn, strings, ext) }
            }

            // Smart Daily Budget & Financial Health Advisor Card
            item(key = "ov_smart_advisor", contentType = "advisor") {
                SmartAdvisorCard(
                    smart = smart,
                    otRate = cfg.otRate,
                    isBn = isBn,
                    strings = strings,
                    ext = ext
                )
            }

            // OT Account & Loans (responsive 2-col on wide displays)
            item(key = "ov_ot_loans", contentType = "ot_loans") {
                AdaptiveTwoColumn(
                    first = {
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
                    },
                    second = {
                        val lt = state.loanTotals
                        WarmCard(
                            onClick = onOpenLoans,
                            modifier = Modifier.testTag("overview_loans_card")
                        ) {
                            CardSectionHeader(
                                icon = Icons.Rounded.Handshake,
                                title = strings.loans,
                                iconTint = BurgundyDeep,
                                iconContainerColor = ChampagnePeach.copy(alpha = 0.72f),
                                trailing = {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (lt.overdueCount > 0 || lt.dueSoonCount > 0) {
                                            Icon(
                                                imageVector = Icons.Rounded.Warning,
                                                contentDescription = strings.dueAlertsTitle,
                                                tint = ext.negative,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "${strings.open} ›",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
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
                )
            }

            // Charts (responsive 2-col on wide displays)
            if (chartMonths.isNotEmpty()) {
                item(key = "ov_charts", contentType = "charts") {
                    AdaptiveTwoColumn(
                        first = {
                            WarmCard {
                                CardSectionHeader(icon = Icons.Rounded.BarChart, title = strings.incomeVsExpenses)
                                IncomeExpenseBarChart(
                                    labels = chartLabels,
                                    incomes = chartIncomes,
                                    expenses = chartExpenses,
                                    isBengali = isBn
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    LegendDot(color = BurgundyDeep, label = strings.income)
                                    LegendDot(color = RoseTerracotta, label = strings.expenses)
                                }
                            }
                        },
                        second = {
                            WarmCard {
                                CardSectionHeader(icon = Icons.Rounded.PieChart, title = strings.whereMoneyGoes)
                                SpendingDonutChart(
                                    slices = donutSlices,
                                    totalSpentText = totalSpentText,
                                    spentLabel = strings.spent,
                                    isBengali = isBn
                                )
                            }
                        }
                    )
                }
            } else {
                item(key = "ov_donut_only", contentType = "charts") {
                    WarmCard {
                        CardSectionHeader(icon = Icons.Rounded.PieChart, title = strings.whereMoneyGoes)
                        SpendingDonutChart(
                            slices = donutSlices,
                            totalSpentText = totalSpentText,
                            spentLabel = strings.spent,
                            isBengali = isBn
                        )
                    }
                }
            }

            item(key = "ov_insights", contentType = "insights") {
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
                    smart.currentMonthExpenseDeltaPct?.let { delta ->
                        val absStr = FinanceCalculator.formatNumber(abs(delta), isBn, 0) + "%"
                        InsightBanner(
                            icon = if (delta <= 0) Icons.AutoMirrored.Rounded.TrendingDown else Icons.AutoMirrored.Rounded.TrendingUp,
                            iconTint = if (delta <= 0) ext.positive else ext.negative,
                            text = if (isBn) {
                                if (delta <= 0) "সর্বশেষ হিসাবকৃত মাসে খরচ আগের চেয়ে $absStr কমেছে।" else "সর্বশেষ হিসাবকৃত মাসে খরচ আগের চেয়ে $absStr বেড়েছে।"
                            } else {
                                if (delta <= 0) "Latest tracked month spending dropped $absStr vs prior month." else "Latest tracked month spending rose $absStr vs prior month."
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

            item(key = "ov_monthly_table", contentType = "monthly_table") {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.TableChart, title = strings.monthlyTable)
                    Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Row(
                            modifier = Modifier
                                .width(540.dp)
                                .padding(vertical = 6.dp)
                        ) {
                            TableCell(strings.month, weight = 1.25f, alignStart = true, isHeader = true)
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
                                    .width(540.dp)
                                    .clickable { onOpenMonth(m.record.monthId) }
                                    .padding(vertical = 9.dp)
                            ) {
                                TableCell(strings.monthLabel(m.record.monthId), weight = 1.25f, alignStart = true, bold = true)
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

            item(key = "ov_add_backup", contentType = "add_backup") {
                AdaptiveTwoColumn(
                    first = {
                        WarmCard {
                            CardSectionHeader(icon = Icons.Rounded.CalendarMonth, title = strings.addMonth)
                            SilkGradientButton(
                                text = strings.addMonth,
                                icon = Icons.Rounded.Add,
                                onClick = { showAddMonthDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    second = {
                        WarmCard(animateSize = true) {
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
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                        .testTag("backup_button")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.backupJson, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onRestoreFileClick,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                        .testTag("restore_button")
                                ) {
                                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.restoreFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = ext.border.copy(alpha = 0.85f),
                                            focusedContainerColor = ext.glassSurfaceTop,
                                            unfocusedContainerColor = ext.glassInputBg
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { showPasteRestoreConfirm = true },
                                        enabled = pasteText.isNotBlank(),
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
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                        .testTag("export_csv_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.exportCsv, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { showResetConfirm = true },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ext.glassInputBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                        .testTag("reset_data_button")
                                ) {
                                    Text(strings.resetData, color = ext.negative, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            val available = updateStatus as? UpdateCheckStatus.UpdateAvailable
                            OutlinedButton(
                                onClick = onCheckUpdatesClick,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, softGlassRimBrush(ext.isDark)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (available != null) ext.positiveContainer else ext.glassInputBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .softRoundedShadow(14.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                    .testTag("overview_update_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdateAlt,
                                    contentDescription = null,
                                    tint = if (available != null) ext.positive else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (available != null) {
                                        "${strings.updateAvailableTitle} · ${available.release.tagName}"
                                    } else {
                                        strings.checkForUpdates
                                    },
                                    color = if (available != null) ext.positive else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                )
            }

            item(key = "ov_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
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

    if (showPasteRestoreConfirm) {
        ConfirmActionDialog(
            message = strings.restoreConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onRestoreText(pasteText)
                pasteText = ""
                pasteExpanded = false
            },
            onDismiss = { showPasteRestoreConfirm = false }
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
private fun PendingPayCard(
    ov: com.example.domain.model.OverviewSummary,
    isBn: Boolean,
    strings: AppStrings,
    ext: com.example.ui.theme.FinanceExtendedColors
) {
    WarmCard {
        CardSectionHeader(
            icon = Icons.Rounded.HourglassBottom,
            title = strings.waitingToBePaid,
            iconTint = BurgundyDeep,
            iconContainerColor = ChampagnePeach.copy(alpha = 0.72f)
        )
        Text(
            text = FinanceCalculator.formatTaka(ov.pendingPayAmount, isBn),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = strings.workPayIn(ov.pendingSourceMonthId!!, ov.pendingPayMonthId!!),
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText
        )
    }
}

@Composable
private fun CashInHandCard(
    ov: com.example.domain.model.OverviewSummary,
    carryOverCash: Boolean,
    isBn: Boolean,
    strings: AppStrings,
    ext: com.example.ui.theme.FinanceExtendedColors
) {
    val cash = ov.cashInHand ?: return
    val mId = ov.cashInHandMonthId ?: return
    val nextCarried = if (carryOverCash && cash > 0.0) FinanceCalculator.nextMonthId(mId) else null
    WarmCard {
        CardSectionHeader(
            icon = Icons.Rounded.AccountBalanceWallet,
            title = strings.cashInHand,
            iconTint = ext.positive,
            iconContainerColor = ext.positiveContainer
        )
        Text(
            text = FinanceCalculator.formatTaka(cash, isBn),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = strings.leftAtMonthEndNote(mId, nextCarried),
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText
        )
    }
}

@Composable
private fun SmartAdvisorCard(
    smart: com.example.domain.model.SmartInsightsMetrics,
    otRate: Double,
    isBn: Boolean,
    strings: AppStrings,
    ext: com.example.ui.theme.FinanceExtendedColors
) {
    val gradeText = strings.healthGrade(smart.overallSavingsRatePct)
    val isHealthy = (smart.overallSavingsRatePct ?: 0.0) >= 15.0
    WarmCard(modifier = Modifier.testTag("smart_advisor_card")) {
        CardSectionHeader(
            icon = Icons.Rounded.AutoGraph,
            title = strings.smartAdvisor,
            iconTint = if (ext.isDark) BurgundyDeep else Color(0xFFFFF8F3),
            trailing = {
                val pillShape = RoundedCornerShape(999.dp)
                Box(
                    modifier = Modifier
                        .softRoundedShadow(999.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.18f else 0.055f, 1.5.dp)
                        .clip(pillShape)
                        .background(if (isHealthy) ext.positiveContainer else ext.glassInputBg)
                        .border(0.8.dp, softGlassRimBrush(ext.isDark), pillShape)
                ) {
                    Text(
                        text = gradeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isHealthy) ext.positive else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        )

        // Daily Safe Budget + Days Remaining
        val dailyShape = RoundedCornerShape(16.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .softRoundedShadow(16.dp, ext.glassShadowSpot, 5.dp, if (ext.isDark) 0.22f else 0.065f, 2.dp)
                .clip(dailyShape)
                .background(softInnerGlassBrush(ext.isDark))
                .border(1.dp, softGlassRimBrush(ext.isDark), dailyShape)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .softRoundedShadow(12.dp, BurgundyDeep, 4.dp, if (ext.isDark) 0.24f else 0.09f, 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ChampagnePeach.copy(alpha = 0.72f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Savings,
                    contentDescription = null,
                    tint = BurgundyDeep,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.dailySafeBudget,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.mutedText
                )
                Text(
                    text = FinanceCalculator.formatTaka(smart.dailySafeBudget, isBn),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            val daysShape = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .softRoundedShadow(999.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.18f else 0.055f, 1.5.dp)
                    .clip(daysShape)
                    .background(ext.glassInputBg)
                    .border(0.8.dp, softGlassRimBrush(ext.isDark), daysShape)
            ) {
                Text(
                    text = strings.daysLeftLabel(smart.daysLeftInCurrentMonth),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Overall Savings Rate Bar
        val ratePct = smart.overallSavingsRatePct
        val rateText = if (ratePct == null) {
            "—"
        } else {
            val formatted = ratePct.roundToLong().toString() + "%"
            if (isBn) FinanceCalculator.toBanglaDigits(formatted) else formatted
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.savingsRateLabel,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText
            )
            Text(
                text = rateText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if ((ratePct ?: 0.0) < 0) ext.negative else ext.positive
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { ((ratePct ?: 0.0) / 100.0).toFloat().coerceIn(0f, 1f) },
            color = if ((ratePct ?: 0.0) < 0) ext.negative else if (ext.isDark) ChampagnePeach else BurgundyDeep,
            trackColor = ext.border,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp))
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Hourly Wage vs OT Hourly Rate comparison
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniStatBox(
                label = "${strings.hourlyValueLabel} · ${strings.regularHourly}",
                value = "${FinanceCalculator.formatTaka(smart.effectiveHourlyWage, isBn)}/hr",
                modifier = Modifier.weight(1f)
            )
            MiniStatBox(
                label = strings.otHourly,
                value = "${FinanceCalculator.formatTaka(otRate, isBn)}/hr",
                valueColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }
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
    val bannerShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .softRoundedShadow(16.dp, ext.glassShadowSpot, 4.dp, if (ext.isDark) 0.20f else 0.06f, 2.dp)
            .clip(bannerShape)
            .background(softInnerGlassBrush(ext.isDark))
            .border(0.9.dp, softGlassRimBrush(ext.isDark), bannerShape)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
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
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .weight(weight)
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun PickMonthDialog(
    strings: AppStrings,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val cal = Calendar.getInstance()
    var year by remember { mutableIntStateOf(cal.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(cal.get(Calendar.MONTH) + 1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = { Text(strings.addMonth) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                val chunked = (1..12).chunked(3)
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
                                label = {
                                    Text(
                                        text = strings.shortMonthLabel(mId),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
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
