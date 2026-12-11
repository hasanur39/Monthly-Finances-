package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.FinanceCalculator
import com.example.ui.strings.AppStrings
import com.example.ui.theme.ChartPalette
import com.example.ui.theme.CoffeeBrown
import com.example.ui.theme.EspressoDark
import com.example.ui.theme.EspressoDeep
import com.example.ui.theme.GoldTint
import com.example.ui.theme.HeroText
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.NegativeSoft
import com.example.ui.theme.WarmGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToLong

@Composable
fun EspressoHeroCard(
    kicker: String,
    amountText: String,
    isNegative: Boolean,
    pillText: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
    bottomChips: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(EspressoDeep, CoffeeBrown, Color(0xFFA1714A))
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WarmGold.copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.12f),
                        radius = size.width * 0.48f
                    ),
                    center = Offset(size.width * 0.9f, size.height * 0.12f),
                    radius = size.width * 0.48f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.95f),
                        radius = size.width * 0.42f
                    ),
                    center = Offset(size.width * 0.1f, size.height * 0.95f),
                    radius = size.width * 0.42f
                )
            }
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = kicker.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = HeroText.copy(alpha = 0.78f),
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = amountText,
                        style = MaterialTheme.typography.displayLarge,
                        color = if (isNegative) NegativeSoft else HeroText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val pillBg = if (isNegative) {
                        Color(0x33FF7864)
                    } else {
                        WarmGold.copy(alpha = 0.25f)
                    }
                    val pillBorder = if (isNegative) {
                        Color(0x80FF8C78)
                    } else {
                        WarmGold.copy(alpha = 0.45f)
                    }
                    val pillColor = if (isNegative) Color(0xFFFFC2B8) else GoldTint
                    Surface(
                        color = pillBg,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, pillBorder)
                    ) {
                        Text(
                            text = pillText,
                            style = MaterialTheme.typography.labelSmall,
                            color = pillColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (trailingContent != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                    trailingContent()
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = bottomChips
            )
        }
    }
}

@Composable
fun RowScope.HeroChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.weight(1f),
        color = Color.White.copy(alpha = 0.11f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = HeroText.copy(alpha = 0.74f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = HeroText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WarmCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalFinanceColors.current
    val shape = RoundedCornerShape(24.dp)
    val baseMod = modifier
        .fillMaxWidth()
        .clip(shape)
        .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
    Surface(
        modifier = baseMod,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun CardSectionHeader(
    icon: ImageVector,
    title: String,
    trailing: (@Composable () -> Unit)? = null
) {
    val ext = LocalFinanceColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ext.softSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun MiniStatBox(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    Surface(
        modifier = modifier,
        color = ext.softSurface,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = valueColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Buffered numeric input field supporting English & Bangla digits without cursor jitter.
 */
@Composable
fun NumericInputRow(
    icon: ImageVector,
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    subtitle: String? = null,
    placeholder: String = "0",
    allowEmptyNull: Boolean = false,
    isNullableValue: Boolean = false,
    onNullableChange: ((Double?) -> Unit)? = null,
    testTag: String = "",
    trailingAction: (@Composable () -> Unit)? = null
) {
    val ext = LocalFinanceColors.current
    var isFocused by remember { mutableStateOf(false) }
    var textBuffer by remember {
        mutableStateOf(
            if (isNullableValue && value == 0.0) "" else formatEditableNumber(value)
        )
    }

    LaunchedEffect(value, isFocused) {
        if (!isFocused) {
            textBuffer = if (allowEmptyNull && isNullableValue) {
                ""
            } else if (value == 0.0) {
                ""
            } else {
                formatEditableNumber(value)
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ext.softSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedTextField(
            value = textBuffer,
            onValueChange = { raw ->
                val cleaned = FinanceCalculator.normalizeNumberInput(raw)
                textBuffer = cleaned
                if (allowEmptyNull && onNullableChange != null) {
                    if (cleaned.isEmpty()) {
                        onNullableChange(null)
                    } else {
                        onNullableChange(FinanceCalculator.parseSafeDouble(cleaned))
                    }
                } else {
                    onValueChange(FinanceCalculator.parseSafeDouble(cleaned))
                }
            },
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedText,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                textAlign = TextAlign.End,
                fontWeight = FontWeight.SemiBold
            ),
            shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = ext.border,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .width(114.dp)
                .onFocusChanged { isFocused = it.isFocused }
                .let { m -> if (testTag.isNotEmpty()) m.testTag(testTag) else m }
        )
        if (trailingAction != null) {
            Spacer(modifier = Modifier.width(4.dp))
            trailingAction()
        }
    }
}

private fun formatEditableNumber(value: Double): String {
    if (!value.isFinite() || value == 0.0) return ""
    return if (abs(value - value.roundToLong()) < 1e-6) {
        value.roundToLong().toString()
    } else {
        value.toString()
    }
}

@Composable
fun SavingsRingGauge(
    ratio: Double?,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val pct = ratio?.let { (it * 100.0).coerceIn(0.0, 100.0) } ?: 0.0
    val animatedSweep by animateFloatAsState(
        targetValue = (pct / 100.0 * 360.0).toFloat(),
        animationSpec = spring(),
        label = "ring_sweep"
    )
    val labelText = if (ratio == null) {
        "—"
    } else {
        val rounded = (ratio * 100).roundToLong().toString() + "%"
        if (isBengali) FinanceCalculator.toBanglaDigits(rounded) else rounded
    }

    Box(
        modifier = modifier.size(86.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            drawArc(
                color = Color.White.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = WarmGold,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = labelText,
            style = MaterialTheme.typography.titleMedium,
            color = HeroText,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun IncomeExpenseBarChart(
    labels: List<String>,
    incomes: List<Double>,
    expenses: List<Double>,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val maxVal = remember(incomes, expenses) {
        maxOf(1.0, incomes.maxOrNull() ?: 1.0, expenses.maxOrNull() ?: 1.0)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        labels.forEachIndexed { idx, label ->
            val inc = incomes.getOrElse(idx) { 0.0 }
            val exp = expenses.getOrElse(idx) { 0.0 }
            val incFrac = (inc / maxVal).toFloat().coerceIn(0f, 1f)
            val expFrac = (exp / maxVal).toFloat().coerceIn(0f, 1f)

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = FinanceCalculator.formatCompactK(inc, isBengali),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            color = ext.mutedText,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((112f * incFrac).coerceAtLeast(if (inc > 0) 4f else 0f).dp)
                                .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                .background(Brush.verticalGradient(listOf(WarmGold, CoffeeBrown)))
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (exp > 0) {
                            Text(
                                text = FinanceCalculator.formatCompactK(exp, isBengali),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                color = ext.mutedText,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((112f * expFrac).coerceAtLeast(if (exp > 0) 4f else 0f).dp)
                                .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFFE7A08F), ext.negative)))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SpendingDonutChart(
    slices: List<Pair<String, Double>>,
    totalSpentText: String,
    spentLabel: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val total = slices.sumOf { it.second }.takeIf { it > 0.0 } ?: 1.0

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(128.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 20.dp.toPx()
                if (slices.isEmpty()) {
                    drawArc(
                        color = ext.border,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke)
                    )
                } else {
                    var startAngle = -90f
                    slices.forEachIndexed { idx, (_, value) ->
                        val sweep = ((value / total) * 360.0).toFloat()
                        drawArc(
                            color = ChartPalette[idx % ChartPalette.size],
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = stroke)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = totalSpentText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = spentLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            slices.forEachIndexed { idx, (name, amt) ->
                val pct = ((amt / total) * 100.0).roundToLong()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(ChartPalette[idx % ChartPalette.size])
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun DailyOtHoursChart(
    items: List<Triple<String, Double, Boolean>>, // dayLabel, hours, isTiffin
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalFinanceColors.current
    val maxHours = maxOf(10.0, items.maxOfOrNull { it.second } ?: 10.0)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        items.forEach { (dayLbl, hrs, isTif) ->
            val frac = (hrs / maxHours).toFloat().coerceIn(0f, 1f)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = FinanceCalculator.formatNumber(hrs, isBengali, 1),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.5.sp,
                    color = ext.mutedText,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height((84f * frac).coerceAtLeast(if (hrs > 0) 4f else 2f).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                        .background(
                            if (isTif) {
                                Brush.verticalGradient(listOf(Color(0xFFE7A08F), ext.negative))
                            } else {
                                Brush.verticalGradient(listOf(WarmGold, CoffeeBrown))
                            }
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dayLbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerFieldRow(
    icon: ImageVector,
    label: String,
    dateValue: String,
    displayText: String,
    onDateSelected: (String) -> Unit,
    clearable: Boolean = false,
    onClear: (() -> Unit)? = null
) {
    val ext = LocalFinanceColors.current
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ext.softSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(13.dp))
                .clickable { showDialog = true },
            shape = RoundedCornerShape(13.dp),
            border = BorderStroke(1.dp, ext.border),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (dateValue.isEmpty()) ext.mutedText else MaterialTheme.colorScheme.onSurface
                )
                if (clearable && dateValue.isNotEmpty() && onClear != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onClear() },
                        tint = ext.mutedText
                    )
                }
            }
        }
    }

    if (showDialog) {
        val initialMillis = remember(dateValue) { parseIsoDateMillis(dateValue) }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onDateSelected(formatMillisToIsoDate(millis))
                    }
                    showDialog = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerFieldRow(
    icon: ImageVector,
    label: String,
    subtitle: String? = null,
    timeValue: String,
    onTimeSelected: (String) -> Unit
) {
    val ext = LocalFinanceColors.current
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ext.softSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedText
                )
            }
        }
        Surface(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(13.dp))
                .clickable { showDialog = true },
            shape = RoundedCornerShape(13.dp),
            border = BorderStroke(1.dp, ext.border),
            color = MaterialTheme.colorScheme.surface
        ) {
            Text(
                text = timeValue.ifEmpty { "—" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }

    if (showDialog) {
        val mins = FinanceCalculator.parseMinutes(timeValue) ?: (8 * 60)
        val state = rememberTimePickerState(
            initialHour = mins / 60,
            initialMinute = mins % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    val formatted = "%02d:%02d".format(Locale.US, state.hour, state.minute)
                    onTimeSelected(formatted)
                    showDialog = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            },
            text = { TimePicker(state = state) }
        )
    }
}

@Composable
fun ConfirmActionDialog(
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = EspressoDark)
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(cancelLabel)
            }
        }
    )
}

private fun parseIsoDateMillis(iso: String): Long? {
    if (iso.isBlank()) return System.currentTimeMillis()
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.parse(iso)?.time
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
}

private fun formatMillisToIsoDate(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return sdf.format(Date(millis))
}
