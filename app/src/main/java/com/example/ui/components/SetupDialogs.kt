package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.FinanceCalculator
import com.example.domain.model.LoanTotals
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors

@Composable
fun SalarySetupDialog(
    config: UserConfigEntity,
    strings: AppStrings,
    onSave: (UserConfigEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var draft by remember(config) { mutableStateOf(config) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Work, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.salarySetup)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                NumericInputRow(
                    icon = Icons.Rounded.Work,
                    label = strings.basicSalary,
                    value = draft.basicSalary,
                    onValueChange = { draft = draft.copy(basicSalary = it) },
                    testTag = "dialog_basic_salary_input"
                )
                NumericInputRow(
                    icon = Icons.Rounded.Home,
                    label = strings.houseAllowance,
                    value = draft.houseAllowance,
                    onValueChange = { draft = draft.copy(houseAllowance = it) }
                )
                NumericInputRow(
                    icon = Icons.Rounded.LocalHospital,
                    label = strings.medAllowance,
                    value = draft.medicalAllowance,
                    onValueChange = { draft = draft.copy(medicalAllowance = it) }
                )
                NumericInputRow(
                    icon = Icons.Rounded.DirectionsBus,
                    label = strings.travelAllowance,
                    value = draft.travelAllowance,
                    onValueChange = { draft = draft.copy(travelAllowance = it) }
                )
                NumericInputRow(
                    icon = Icons.Rounded.Fastfood,
                    label = strings.foodAllowance,
                    value = draft.foodAllowance,
                    onValueChange = { draft = draft.copy(foodAllowance = it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(strings.salaryIsPaid, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(strings.salaryLagDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    FilterChip(
                        selected = draft.salaryLagMonths == 1,
                        onClick = { draft = draft.copy(salaryLagMonths = 1) },
                        label = { Text(strings.nextMonth) }
                    )
                    FilterChip(
                        selected = draft.salaryLagMonths == 0,
                        onClick = { draft = draft.copy(salaryLagMonths = 0) },
                        label = { Text(strings.sameMonth) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.carryOverLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(strings.carryOverDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = draft.carryOverCash,
                        onCheckedChange = { draft = draft.copy(carryOverCash = it) }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun OtSetupDialog(
    config: UserConfigEntity,
    strings: AppStrings,
    onSave: (UserConfigEntity) -> Unit,
    onOpenOtPage: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    var draft by remember(config) { mutableStateOf(config) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.otSetup)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                NumericInputRow(
                    icon = Icons.Rounded.Schedule,
                    label = strings.otRatePerHour,
                    value = draft.otRate,
                    onValueChange = { draft = draft.copy(otRate = it) },
                    testTag = "dialog_ot_rate_input"
                )
                NumericInputRow(
                    icon = Icons.Rounded.Restaurant,
                    label = strings.defaultTiffinBill,
                    value = draft.defaultTiffinBill,
                    onValueChange = { draft = draft.copy(defaultTiffinBill = it) }
                )
                NumericInputRow(
                    icon = Icons.Rounded.Schedule,
                    label = strings.tiffinAfterLabel,
                    value = draft.tiffinAfterHours,
                    onValueChange = { draft = draft.copy(tiffinAfterHours = if (it > 0) it else 10.0) }
                )
                NumericInputRow(
                    icon = Icons.Rounded.Nightlight,
                    label = strings.defaultNightBill,
                    value = draft.defaultNightBill,
                    onValueChange = { draft = draft.copy(defaultNightBill = it) }
                )
                TimePickerFieldRow(
                    icon = Icons.Rounded.Schedule,
                    label = strings.dutyStartTime,
                    timeValue = draft.dutyStartTime,
                    onTimeSelected = { draft = draft.copy(dutyStartTime = it) }
                )
                TimePickerFieldRow(
                    icon = Icons.Rounded.Schedule,
                    label = strings.dutyEndTime,
                    subtitle = strings.otStartsAfter,
                    timeValue = draft.dutyEndTime,
                    onTimeSelected = { draft = draft.copy(dutyEndTime = it) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        onSave(draft)
                        onOpenOtPage()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.openOtPage)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun LoanSetupDialog(
    config: UserConfigEntity,
    loanTotals: LoanTotals,
    strings: AppStrings,
    onSave: (UserConfigEntity) -> Unit,
    onOpenLoansPage: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val isBn = strings.isBengali
    var draft by remember(config) { mutableStateOf(config) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = ext.glassDialogBg,
        tonalElevation = 0.dp,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Handshake, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.loanSetup)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatBox(
                        label = strings.youOwe,
                        value = FinanceCalculator.formatTaka(loanTotals.youOwe, isBn),
                        valueColor = ext.negative,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatBox(
                        label = strings.youWillGet,
                        value = FinanceCalculator.formatTaka(loanTotals.youWillGet, isBn),
                        valueColor = ext.positive,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.countLoansLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(strings.countLoansDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = draft.countLoansInBalance,
                        onCheckedChange = { draft = draft.copy(countLoansInBalance = it) }
                    )
                }
                OutlinedButton(
                    onClick = {
                        onSave(draft)
                        onOpenLoansPage()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.openLoansPage)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
