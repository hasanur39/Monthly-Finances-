package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.UserConfigEntity
import com.example.ui.components.CardSectionHeader
import com.example.ui.components.EspressoHeroCard
import com.example.ui.components.NumericInputRow
import com.example.ui.components.WarmCard
import com.example.ui.strings.AppStrings
import com.example.ui.theme.LocalFinanceColors

@Composable
fun OnboardingScreen(
    initialConfig: UserConfigEntity,
    strings: AppStrings,
    onComplete: (UserConfigEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }
    val ext = LocalFinanceColors.current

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
                    kicker = strings.welcome,
                    amountText = strings.welcomeHero,
                    isNegative = false,
                    pillText = strings.localDataPill,
                    isHeadlineText = true,
                    bottomChips = {}
                )
            }

            item {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Person, title = strings.aboutYou)
                    ProfileTextField(
                        value = draft.name,
                        onValueChange = { draft = draft.copy(name = it) },
                        placeholder = strings.yourName,
                        icon = Icons.Rounded.Person,
                        borderColor = ext.border
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileTextField(
                        value = draft.company,
                        onValueChange = { draft = draft.copy(company = it) },
                        placeholder = strings.companyOptional,
                        icon = Icons.Rounded.Business,
                        borderColor = ext.border
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileTextField(
                        value = draft.section,
                        onValueChange = { draft = draft.copy(section = it) },
                        placeholder = strings.sectionOptional,
                        icon = Icons.Rounded.WorkOutline,
                        borderColor = ext.border
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileTextField(
                        value = draft.employeeId,
                        onValueChange = { draft = draft.copy(employeeId = it) },
                        placeholder = strings.idOptional,
                        icon = Icons.Rounded.Badge,
                        borderColor = ext.border
                    )
                }
            }

            item {
                WarmCard {
                    CardSectionHeader(icon = Icons.Rounded.Work, title = strings.monthlySalaryLater)
                    NumericInputRow(
                        icon = Icons.Rounded.Work,
                        label = strings.basicSalary,
                        value = draft.basicSalary,
                        onValueChange = { draft = draft.copy(basicSalary = it) },
                        testTag = "onboarding_basic_input"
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
                    NumericInputRow(
                        icon = Icons.Rounded.Schedule,
                        label = strings.otRatePerHour,
                        value = draft.otRate,
                        onValueChange = { draft = draft.copy(otRate = it) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.salaryIsPaid, style = MaterialTheme.typography.bodyMedium)
                            Text(strings.salaryLagDesc, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                }
            }

            item {
                Button(
                    onClick = { onComplete(draft) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("get_started_button"),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(strings.getStarted, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    borderColor: androidx.compose.ui.graphics.Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = borderColor
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
