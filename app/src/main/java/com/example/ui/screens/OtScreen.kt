package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.OtEntryEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.FinanceDashboardState
import com.example.domain.model.OtComputed
import com.example.ui.components.AdaptiveTwoColumn
import com.example.ui.components.AppFooter
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.DailyOtHoursChart
import com.example.ui.components.DatePickerFieldRow
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.HeroChip
import com.example.ui.components.MiniStatBox
import com.example.ui.components.NumericInputRow
import com.example.ui.components.SilkGradientButton
import com.example.ui.components.TimePickerFieldRow
import com.example.ui.components.WarmCard
import com.example.ui.components.softGlassRimBrush
import com.example.ui.components.softRoundedShadow
import com.example.ui.components.softInnerGlassBrush
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.BurgundyMid
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.RoseTerracotta
import java.util.Calendar
import java.util.Locale

private val OtBadgeGradient = Brush.verticalGradient(listOf(BurgundyDeep, RoseTerracotta))
private val OtBadgeShape = RoundedCornerShape(14.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OtScreen(
    state: FinanceDashboardState,
    strings: AppStrings,
    onSaveOt: (OtEntryEntity) -> Unit,
    onDeleteOt: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val cfg = state.config
    val isBn = strings.isBengali

    // Form state
    var editingId by remember { mutableStateOf<Long?>(null) }
    var formDate by remember { mutableStateOf(FinanceCalculator.currentDateString()) }
    var isAbsent by remember { mutableStateOf(false) }
    var dayHours by remember { mutableDoubleStateOf(0.0) }
    var leftOfficeAt by remember { mutableStateOf("") }
    var hasNight by remember { mutableStateOf(false) }
    var nightHours by remember { mutableDoubleStateOf(0.0) }
    var workedUntil by remember { mutableStateOf("") }
    var nightBill by remember(cfg.defaultNightBill) { mutableDoubleStateOf(cfg.defaultNightBill) }
    var hasTiffin by remember { mutableStateOf(true) }
    var tiffinBill by remember(cfg.defaultTiffinBill) { mutableDoubleStateOf(cfg.defaultTiffinBill) }
    var formNote by remember { mutableStateOf("") }

    // Filter state
    var filterFrom by remember { mutableStateOf("") }
    var filterTo by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var nightOnly by remember { mutableStateOf(false) }
    var tiffinOnly by remember { mutableStateOf(false) }
    var absentOnly by remember { mutableStateOf(false) }

    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    fun resetForm() {
        editingId = null
        formDate = FinanceCalculator.currentDateString()
        isAbsent = false
        dayHours = 0.0
        leftOfficeAt = ""
        hasNight = false
        nightHours = 0.0
        workedUntil = ""
        nightBill = cfg.defaultNightBill
        hasTiffin = true
        tiffinBill = cfg.defaultTiffinBill
        formNote = ""
    }

    fun startEdit(item: OtComputed) {
        val e = item.entry
        editingId = e.id
        formDate = e.date
        isAbsent = e.isAbsent
        dayHours = e.dayOtHours
        leftOfficeAt = ""
        hasNight = e.hasNightOt
        nightHours = e.nightOtHours
        workedUntil = ""
        nightBill = e.nightBill
        hasTiffin = e.hasTiffin
        tiffinBill = e.tiffinBill
        formNote = e.note
    }

    val filtered = remember(state.otEntries, filterFrom, filterTo, searchQuery, nightOnly, tiffinOnly, absentOnly, isBn) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        state.otEntries.filter { item ->
            val e = item.entry
            (filterFrom.isEmpty() || e.date >= filterFrom) &&
                (filterTo.isEmpty() || e.date <= filterTo) &&
                (!nightOnly || e.hasNightOt) &&
                (!tiffinOnly || (item.tiffinEligible && e.hasTiffin)) &&
                (!absentOnly || e.isAbsent) &&
                (q.isEmpty() || (strings.formatFullDate(e.date) + " " + e.date + " " + e.note).lowercase(Locale.getDefault()).contains(q))
        }.sortedByDescending { it.entry.date }
    }

    val stats = remember(filtered, state.otEntries, cfg.otRate) {
        val absCount = filtered.count { it.entry.isAbsent }
        val workDays = (filtered.size - absCount).coerceAtLeast(1)
        val filtHours = filtered.sumOf { it.totalHours }
        val filtPay = filtHours * cfg.otRate
        val filtTif = filtered.sumOf { it.tiffinAmount }
        val filtNgt = filtered.sumOf { it.nightAmount }
        val filtTotal = filtPay + filtTif + filtNgt
        val allHours = state.otEntries.sumOf { it.totalHours }
        val allTotal = state.otEntries.sumOf { it.totalAmount }
        OtScreenStats(
            absCount = absCount,
            workDays = workDays,
            filtHours = filtHours,
            filtPay = filtPay,
            filtTif = filtTif,
            filtNgt = filtNgt,
            filtTotal = filtTotal,
            allHours = allHours,
            allTotal = allTotal
        )
    }

    val summaryData = remember(filtered, state.otEntries, isBn) {
        val best = filtered.filter { !it.entry.isAbsent && it.totalHours > 0.0 }.maxByOrNull { it.totalHours }
        val weekStart = FinanceCalculator.daysAgoDateString(6)
        val hrs7 = state.otEntries.filter { it.entry.date >= weekStart }.sumOf { it.totalHours }
        val nightDays = filtered.count { it.entry.hasNightOt }
        val tiffinDaysCount = filtered.count { it.tiffinEligible && it.entry.hasTiffin }
        val nightHrsSum = filtered.sumOf { if (it.entry.hasNightOt) it.entry.nightOtHours else 0.0 }
        val chartItems = filtered.reversed().takeLast(14).map { item ->
            Triple(strings.dayNumber(item.entry.date), item.totalHours, item.tiffinEligible)
        }
        val grouped = filtered.groupBy { it.entry.date.take(7) }.toSortedMap(compareByDescending { it })
        OtSummaryData(
            best = best,
            hrs7 = hrs7,
            nightDays = nightDays,
            tiffinDaysCount = tiffinDaysCount,
            nightHrsSum = nightHrsSum,
            chartItems = chartItems,
            grouped = grouped
        )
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
            item(key = "ot_hero", contentType = "hero") {
                val rangeStr = if (filterFrom.isNotEmpty() || filterTo.isNotEmpty()) {
                    "${filterFrom.ifEmpty { "…" }} → ${filterTo.ifEmpty { "…" }}"
                } else strings.allTime
                val countStr = if (isBn) FinanceCalculator.toBanglaDigits(filtered.size.toString()) else filtered.size.toString()
                val absStr = if (isBn) FinanceCalculator.toBanglaDigits(stats.absCount.toString()) else stats.absCount.toString()
                EspressoHeroCard(
                    kicker = "${strings.otAccount} · $rangeStr",
                    amountText = FinanceCalculator.formatTaka(stats.filtTotal, isBn),
                    isNegative = false,
                    pillText = "$countStr · ${strings.hoursUnit(stats.filtHours)}" + if (stats.absCount > 0) " · 🚫 $absStr" else ""
                ) {
                    HeroChip(strings.otPay, FinanceCalculator.formatTaka(stats.filtPay, isBn))
                    HeroChip(strings.tiffinBill, FinanceCalculator.formatTaka(stats.filtTif, isBn))
                    HeroChip(strings.nightBill, FinanceCalculator.formatTaka(stats.filtNgt, isBn))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${strings.totalOt}: ${strings.hoursUnit(stats.allHours)} · ${FinanceCalculator.formatTaka(stats.allTotal, isBn)} (${FinanceCalculator.formatTaka(cfg.otRate, isBn)}/hr)",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }

            item(key = "ot_form", contentType = "form") {
                val totalOtPreview = if (isAbsent) 0.0 else dayHours + if (hasNight) nightHours else 0.0
                val threshold = FinanceCalculator.tiffinThresholdOtHours(cfg)
                val showTiffin = !isAbsent && totalOtPreview > 0.0 && totalOtPreview >= threshold
                val previewTif = if (showTiffin && hasTiffin) tiffinBill else 0.0
                val previewNight = if (!isAbsent && hasNight) nightBill else 0.0
                val previewPay = totalOtPreview * cfg.otRate + previewTif + previewNight
                val duplicateEntry = remember(state.otEntries, formDate, editingId) {
                    state.otEntries.find { it.entry.date == formDate && it.entry.id != editingId }
                }

                WarmCard(animateSize = true) {
                    CardSectionHeader(
                        icon = if (editingId == null) Icons.Rounded.Add else Icons.Rounded.Edit,
                        title = if (editingId == null) strings.addOtEntry else strings.editOtEntry
                    )
                    // 1-Tap Quick Shift Presets
                    Text(
                        text = strings.quickPresets,
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                    ) {
                        listOf(2.0, 3.0, 4.0).forEach { hrs ->
                            FilterChip(
                                selected = !isAbsent && !hasNight && dayHours == hrs,
                                onClick = {
                                    isAbsent = false
                                    hasNight = false
                                    dayHours = hrs
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                label = { Text("+${strings.hoursUnit(hrs)}") }
                            )
                        }
                        FilterChip(
                            selected = !isAbsent && hasNight && nightHours == 4.0,
                            onClick = {
                                isAbsent = false
                                hasNight = true
                                if (dayHours == 0.0) dayHours = 4.0
                                nightHours = 4.0
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.NightsStay, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = { Text(strings.presetNight4h) }
                        )
                        FilterChip(
                            selected = isAbsent,
                            onClick = {
                                isAbsent = true
                                dayHours = 0.0
                                hasNight = false
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            label = { Text(strings.absentThatDay) }
                        )
                    }
                    DatePickerFieldRow(
                        icon = Icons.Rounded.CalendarMonth,
                        label = strings.date,
                        dateValue = formDate,
                        displayText = strings.formatShortDate(formDate),
                        onDateSelected = { formDate = it }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .softRoundedShadow(12.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(softInnerGlassBrush(ext.isDark))
                                .border(0.8.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, tint = ext.negative, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.absentThatDay,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(strings.noOtCounted, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                        Switch(checked = isAbsent, onCheckedChange = { isAbsent = it })
                    }

                    AnimatedVisibility(visible = !isAbsent) {
                        Column {
                            NumericInputRow(
                                icon = Icons.Rounded.Schedule,
                                label = strings.otHours,
                                subtitle = "${cfg.dutyEndTime} →",
                                value = dayHours,
                                onValueChange = { dayHours = it },
                                testTag = "ot_hours_input"
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                listOf(1, 2, 3, 4, 5, 6).forEach { h ->
                                    FilterChip(
                                        selected = dayHours == h.toDouble(),
                                        onClick = { dayHours = h.toDouble() },
                                        label = { Text(strings.hoursUnit(h.toDouble())) }
                                    )
                                }
                            }
                            TimePickerFieldRow(
                                icon = Icons.Rounded.Schedule,
                                label = strings.leftOfficeAt,
                                subtitle = strings.fillsOtHours,
                                timeValue = leftOfficeAt,
                                onTimeSelected = { t ->
                                    leftOfficeAt = t
                                    FinanceCalculator.computeDayOtFromOutTime(t, cfg)?.let { dayHours = it }
                                }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .softRoundedShadow(12.dp, ext.glassShadowSpot, 3.dp, if (ext.isDark) 0.20f else 0.06f, 1.5.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(softInnerGlassBrush(ext.isDark))
                                        .border(0.8.dp, softGlassRimBrush(ext.isDark), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Nightlight, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.nightOtThatDay,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(strings.pastMidnightNote, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                }
                                Switch(checked = hasNight, onCheckedChange = { hasNight = it })
                            }
                            AnimatedVisibility(visible = hasNight) {
                                Column {
                                    NumericInputRow(
                                        icon = Icons.Rounded.Nightlight,
                                        label = strings.nightOtHours,
                                        subtitle = strings.separateFromDayOt,
                                        value = nightHours,
                                        onValueChange = { nightHours = it }
                                    )
                                    TimePickerFieldRow(
                                        icon = Icons.Rounded.WbTwilight,
                                        label = strings.workedUntil,
                                        subtitle = strings.fillsNightHours,
                                        timeValue = workedUntil,
                                        onTimeSelected = { t ->
                                            workedUntil = t
                                            FinanceCalculator.computeNightOtFromUntilTime(t, dayHours, cfg)?.let { nightHours = it }
                                        }
                                    )
                                    NumericInputRow(
                                        icon = Icons.Rounded.Payments,
                                        label = strings.nightBill,
                                        value = nightBill,
                                        onValueChange = { nightBill = it }
                                    )
                                }
                            }
                            AnimatedVisibility(visible = showTiffin) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = strings.tiffinBill,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(checked = hasTiffin, onCheckedChange = { hasTiffin = it })
                                    }
                                    if (hasTiffin) {
                                        NumericInputRow(
                                            icon = Icons.Rounded.Restaurant,
                                            label = strings.tiffinBill,
                                            value = tiffinBill,
                                            onValueChange = { tiffinBill = it }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = formNote,
                        onValueChange = { formNote = it },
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

                    val previewShape = RoundedCornerShape(16.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .softRoundedShadow(16.dp, ext.glassShadowSpot, 5.dp, if (ext.isDark) 0.22f else 0.065f, 2.dp)
                            .clip(previewShape)
                            .background(softInnerGlassBrush(ext.isDark))
                            .border(1.dp, softGlassRimBrush(ext.isDark), previewShape)
                            .padding(12.dp)
                    ) {
                            Text(
                                text = if (isAbsent) {
                                    strings.noOtCounted
                                } else {
                                    "${strings.hoursUnit(totalOtPreview)} × ${FinanceCalculator.formatTaka(cfg.otRate, isBn)} = ${FinanceCalculator.formatTaka(totalOtPreview * cfg.otRate, isBn)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                            Text(
                                text = FinanceCalculator.formatTaka(previewPay, isBn),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (duplicateEntry != null) {
                                Text(
                                    text = if (isBn) {
                                        "⚠️ ${strings.formatFullDate(formDate)} তারিখে আগে থেকেই ${strings.hoursUnit(duplicateEntry.totalHours)} আছে। সেভ করলে সেটি বদলে যাবে।"
                                    } else {
                                        "⚠️ ${strings.formatFullDate(formDate)} already has ${strings.hoursUnit(duplicateEntry.totalHours)}. Saving will replace it."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.negative
                                )
                            }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SilkGradientButton(
                            text = if (editingId == null) strings.addOtEntry else strings.saveChanges,
                            onClick = {
                                if (!isAbsent && totalOtPreview <= 0.0) {
                                    onShowMessage(strings.enterDateAndHours)
                                    return@SilkGradientButton
                                }
                                onSaveOt(
                                    OtEntryEntity(
                                        id = editingId ?: 0L,
                                        date = formDate,
                                        isAbsent = isAbsent,
                                        dayOtHours = if (isAbsent) 0.0 else dayHours,
                                        hasNightOt = !isAbsent && hasNight,
                                        nightOtHours = if (isAbsent || !hasNight) 0.0 else nightHours,
                                        nightBill = if (isAbsent || !hasNight) 0.0 else nightBill,
                                        hasTiffin = hasTiffin,
                                        tiffinBill = tiffinBill,
                                        note = formNote.trim()
                                    )
                                )
                                resetForm()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_ot_button")
                        )
                        if (editingId != null) {
                            OutlinedButton(
                                onClick = { resetForm() },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(strings.cancel)
                            }
                        }
                    }
                }
            }

            item(key = "ot_filter", contentType = "filter") {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Search, title = strings.filterSearch)
                    DatePickerFieldRow(
                        icon = Icons.Rounded.CalendarMonth,
                        label = strings.from,
                        dateValue = filterFrom,
                        displayText = if (filterFrom.isEmpty()) "—" else strings.formatShortDate(filterFrom),
                        onDateSelected = { filterFrom = it },
                        clearable = true,
                        onClear = { filterFrom = "" }
                    )
                    DatePickerFieldRow(
                        icon = Icons.Rounded.CalendarMonth,
                        label = strings.to,
                        dateValue = filterTo,
                        displayText = if (filterTo.isEmpty()) "—" else strings.formatShortDate(filterTo),
                        onDateSelected = { filterTo = it },
                        clearable = true,
                        onClear = { filterTo = "" }
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                val cal = Calendar.getInstance()
                                val y = cal.get(Calendar.YEAR)
                                val m = cal.get(Calendar.MONTH) + 1
                                val lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                                filterFrom = "%04d-%02d-01".format(Locale.US, y, m)
                                filterTo = "%04d-%02d-%02d".format(Locale.US, y, m, lastDay)
                            },
                            label = { Text(strings.thisMonth) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                filterTo = FinanceCalculator.currentDateString()
                                filterFrom = FinanceCalculator.daysAgoDateString(6)
                            },
                            label = { Text(strings.sevenDays) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                filterTo = FinanceCalculator.currentDateString()
                                filterFrom = FinanceCalculator.daysAgoDateString(29)
                            },
                            label = { Text(strings.thirtyDays) }
                        )
                        FilterChip(
                            selected = filterFrom.isEmpty() && filterTo.isEmpty(),
                            onClick = { filterFrom = ""; filterTo = "" },
                            label = { Text(strings.all) }
                        )
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchOtHint) },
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
                            .padding(vertical = 4.dp)
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = nightOnly, onClick = { nightOnly = !nightOnly }, label = { Text(strings.nightOnly) })
                        FilterChip(selected = tiffinOnly, onClick = { tiffinOnly = !tiffinOnly }, label = { Text(strings.tiffinOnly) })
                        FilterChip(selected = absentOnly, onClick = { absentOnly = !absentOnly }, label = { Text(strings.absentOnly) })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "ot_empty", contentType = "empty") {
                    WarmCard {
                        Text(
                            text = if (state.otEntries.isNotEmpty()) strings.noOtMatch else strings.noOtYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText
                        )
                    }
                }
            } else {
                item(key = "ot_summary_charts", contentType = "summary_charts") {
                    val nightDaysStr = if (isBn) FinanceCalculator.toBanglaDigits(summaryData.nightDays.toString()) else summaryData.nightDays.toString()
                    val tiffinDaysStr = if (isBn) FinanceCalculator.toBanglaDigits(summaryData.tiffinDaysCount.toString()) else summaryData.tiffinDaysCount.toString()

                    AdaptiveTwoColumn(
                        first = {
                            WarmCard {
                                CardSectionHeader(icon = Icons.Rounded.Insights, title = strings.smartSummary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MiniStatBox(strings.avgPerDay, strings.hoursUnit(stats.filtHours / stats.workDays), modifier = Modifier.weight(1f))
                                    MiniStatBox(
                                        strings.bestDay,
                                        summaryData.best?.let { "${strings.hoursUnit(it.totalHours)} · ${strings.dayNumber(it.entry.date)}" } ?: "—",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MiniStatBox(strings.nightDaysHours, "$nightDaysStr · ${strings.hoursUnit(summaryData.nightHrsSum)}", modifier = Modifier.weight(1f))
                                    MiniStatBox(strings.tiffinDays, tiffinDaysStr, modifier = Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MiniStatBox(strings.last7Days, strings.hoursUnit(summaryData.hrs7), modifier = Modifier.weight(1f))
                                    MiniStatBox(strings.avgEarnedDay, FinanceCalculator.formatTaka(stats.filtTotal / stats.workDays, isBn), modifier = Modifier.weight(1f))
                                }
                            }
                        },
                        second = {
                            WarmCard {
                                CardSectionHeader(icon = Icons.Rounded.BarChart, title = strings.dailyHours)
                                DailyOtHoursChart(items = summaryData.chartItems, isBengali = isBn)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(BurgundyMid))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.noTiffin, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(ChampagnePeach))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.tiffinDay, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                    }
                                }
                            }
                        }
                    )
                }

                item(key = "ot_by_month", contentType = "by_month") {
                    WarmCard {
                        CardSectionHeader(icon = Icons.Rounded.CalendarMonth, title = strings.byMonth)
                        summaryData.grouped.forEach { (mId, list) ->
                            val sumH = list.sumOf { it.totalHours }
                            val sumAmt = list.sumOf { it.totalAmount }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.monthLabel(mId), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${list.size} · ${strings.hoursUnit(sumH)}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                                }
                                Text(FinanceCalculator.formatTaka(sumAmt, isBn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = ext.border.copy(alpha = 0.5f))
                        }
                    }
                }

                item(key = "ot_entries_header", contentType = "section_header") {
                    WarmCard {
                        val totalEntriesText = if (isBn) FinanceCalculator.toBanglaDigits(filtered.size.toString()) else filtered.size.toString()
                        CardSectionHeader(
                            icon = Icons.Rounded.FormatListBulleted,
                            title = strings.entries,
                            trailing = {
                                SmallTag(totalEntriesText)
                            }
                        )
                    }
                }

                items(
                    items = filtered,
                    key = { "ot_${it.entry.id}" },
                    contentType = { "ot_entry" }
                ) { item ->
                    OtEntryCard(
                        item = item,
                        strings = strings,
                        isBn = isBn,
                        onEdit = { startEdit(item) },
                        onDelete = { pendingDeleteId = item.entry.id }
                    )
                }
            }

            item(key = "ot_footer", contentType = "footer") {
                AppFooter(copyrightText = strings.copyrightNotice)
            }
        }
    }

    pendingDeleteId?.let { id ->
        ConfirmActionDialog(
            message = strings.deleteOtConfirm,
            confirmLabel = strings.yes,
            cancelLabel = strings.cancel,
            onConfirm = {
                onDeleteOt(id)
                if (editingId == id) resetForm()
            },
            onDismiss = { pendingDeleteId = null }
        )
    }
}

private data class OtScreenStats(
    val absCount: Int,
    val workDays: Int,
    val filtHours: Double,
    val filtPay: Double,
    val filtTif: Double,
    val filtNgt: Double,
    val filtTotal: Double,
    val allHours: Double,
    val allTotal: Double
)

private data class OtSummaryData(
    val best: OtComputed?,
    val hrs7: Double,
    val nightDays: Int,
    val tiffinDaysCount: Int,
    val nightHrsSum: Double,
    val chartItems: List<Triple<String, Double, Boolean>>,
    val grouped: Map<String, List<OtComputed>>
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OtEntryCard(
    item: OtComputed,
    strings: AppStrings,
    isBn: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val e = item.entry
    WarmCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 52.dp)
                    .softRoundedShadow(14.dp, BurgundyDeep, 5.dp, if (ext.isDark) 0.26f else 0.11f, 2.dp)
                    .clip(OtBadgeShape)
                    .background(OtBadgeGradient)
                    .border(0.9.dp, ChampagnePeach.copy(alpha = 0.45f), OtBadgeShape),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = strings.dayNumber(e.date),
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.dayOfWeek(e.date),
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagnePeach
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (e.isAbsent) "🚫 ${strings.absentThatDay}" else strings.hoursUnit(item.totalHours),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.monthLabel(e.date.take(7)),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
                if ((e.hasNightOt && !e.isAbsent) || (item.tiffinEligible && e.hasTiffin) || e.note.isNotBlank()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        if (e.hasNightOt && !e.isAbsent) {
                            SmallTag("🌙 ${strings.hoursUnit(e.nightOtHours)}")
                        }
                        if (item.tiffinEligible && e.hasTiffin) {
                            SmallTag("🍱 ${FinanceCalculator.formatTaka(item.tiffinAmount, isBn)}")
                        }
                        if (e.note.isNotBlank()) {
                            SmallTag(e.note)
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = FinanceCalculator.formatTaka(item.totalAmount, isBn),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = strings.edit, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ext.negative, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallTag(text: String) {
    val ext = LocalFinanceColors.current
    Surface(
        color = ext.glassInputBg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.7.dp, softGlassRimBrush(ext.isDark))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
