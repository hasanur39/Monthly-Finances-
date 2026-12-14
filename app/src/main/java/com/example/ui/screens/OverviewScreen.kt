package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.ui.components.GlassTextField
import com.example.ui.components.HeroChip
import com.example.ui.components.MiniStatBox
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.LocalFinanceColors
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun OverviewScreen(
    state: FinanceDashboardState,
    strings: AppStrings,
    updateStatus: UpdateCheckStatus = UpdateCheckStatus.Idle,
    onOpenOt: () -> Unit,
    onOpenLoans: () -> Unit,
    onOpenReports: () -> Unit,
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

            item(key = "ov_reports_card", contentType = "reports_summary") {
                val monthsCountText = if (isBn) FinanceCalculator.toBanglaDigits(state.months.size.toString()) else state.months.size.toString()
                val otCountText = if (isBn) FinanceCalculator.toBanglaDigits(state.otEntries.size.toString()) else state.otEntries.size.toString()
                val openLoansText = if (isBn) FinanceCalculator.toBanglaDigits(state.loanTotals.openCount.toString()) else state.loanTotals.openCount.toString()
                WarmCard(
                    onClick = onOpenReports,
                    modifier = Modifier.testTag("overview_reports_card")
                ) {
                    CardSectionHeader(
                        icon = Icons.Rounded.Assessment,
                        title = strings.reportsChartsTitle,
                        trailing = {
                            Text(
                                text = "${strings.openReports} ›",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    )
                    Text(
                        text = strings.reportsChartsDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatBox(
                            label = strings.reportMonthsTab,
                            value = monthsCountText,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatBox(
                            label = strings.reportOtTab,
                            value = otCountText,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatBox(
                            label = strings.openLoans,
                            value = openLoansText,
                            modifier = Modifier.weight(1f)
                        )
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
                            Spacer(modifier = Modifier.height(8.dp))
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
                                    GlassTextField(
                                        value = pasteText,
                                        onValueChange = { pasteText = it },
                                        placeholder = strings.pasteBackupHint,
                                        singleLine = false,
                                        minLines = 3,
                                        maxLines = 5,
                                        shape = RoundedCornerShape(14.dp),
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
                            Spacer(modifier = Modifier.height(8.dp))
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
                            Spacer(modifier = Modifier.height(8.dp))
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

        Spacer(modifier = Modifier.height(8.dp))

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

        Spacer(modifier = Modifier.height(8.dp))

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
