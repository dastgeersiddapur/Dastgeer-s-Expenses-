package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.formatCurrency
import com.example.ui.CategoryBreakdown
import com.example.ui.MonthlyBarData
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.EmeraldSalary
import com.example.ui.theme.IndigoInvestment
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun MonthlyChartCard(
    expenseBreakdown: List<CategoryBreakdown>,
    totalExpenses: Double,
    sixMonthTrend: List<MonthlyBarData>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    var selectedChartTab by remember { mutableIntStateOf(0) } // 0 = Categories, 1 = 6M Trend

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, SubtleOutline, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monthly Chart",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Clean Chart Mode Toggle
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ChartTabPill(
                        label = "Categories",
                        selected = selectedChartTab == 0,
                        testTag = "chart_tab_categories",
                        onClick = { selectedChartTab = 0 }
                    )
                    ChartTabPill(
                        label = "6M Trend",
                        selected = selectedChartTab == 1,
                        testTag = "chart_tab_trend",
                        onClick = { selectedChartTab = 1 }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedContent(
                targetState = selectedChartTab,
                label = "MonthlyChartSwitch"
            ) { tab ->
                if (tab == 0) {
                    CategoryDonutSection(
                        breakdown = expenseBreakdown,
                        totalExpenses = totalExpenses,
                        currencySymbol = currencySymbol
                    )
                } else {
                    SixMonthTrendSection(
                        trend = sixMonthTrend,
                        currencySymbol = currencySymbol
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartTabPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.surfaceContainerHigh
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) TextPrimary else TextSecondary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryDonutSection(
    breakdown: List<CategoryBreakdown>,
    totalExpenses: Double,
    currencySymbol: String
) {
    if (breakdown.isEmpty() || totalExpenses <= 0.0) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(modifier = Modifier.size(92.dp)) {
                    drawArc(
                        color = SubtleOutline,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Add expenses to see your category chart",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        }
        return
    }

    var playAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(breakdown) {
        playAnimation = true
    }
    val sweepProgress by animateFloatAsState(
        targetValue = if (playAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "DonutSweep"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val strokeWidth = 26.dp.toPx()
                val gapDegrees = if (breakdown.size > 1) 5f else 0f
                var startAngle = -90f

                // Track ring
                drawArc(
                    color = SubtleOutline.copy(alpha = 0.45f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth)
                )

                breakdown.forEach { item ->
                    val rawSweep = item.percentage * 360f
                    val adjustedSweep = (rawSweep - gapDegrees).coerceAtLeast(3f) * sweepProgress
                    drawArc(
                        color = item.category.color,
                        startAngle = startAngle,
                        sweepAngle = adjustedSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += rawSweep
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Spent",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = formatCurrency(totalExpenses, currencySymbol),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            breakdown.forEach { item ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(item.category.color)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${item.category.displayName} ${(item.percentage * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun SixMonthTrendSection(
    trend: List<MonthlyBarData>,
    currencySymbol: String
) {
    val maxVal = remember(trend) {
        trend.maxOfOrNull { maxOf(it.salary, it.expenses, it.investments) }?.coerceAtLeast(1.0) ?: 1.0
    }
    val hasAnyData = remember(trend) {
        trend.any { it.salary > 0.0 || it.expenses > 0.0 || it.investments > 0.0 }
    }

    var playBars by remember { mutableStateOf(false) }
    LaunchedEffect(trend) { playBars = true }
    val heightFactor by animateFloatAsState(
        targetValue = if (playBars) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "BarHeight"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TrendLegendItem("Salary", EmeraldSalary)
            TrendLegendItem("Expenses", CoralExpense)
            TrendLegendItem("Invested", IndigoInvestment)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!hasAnyData) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Your 6-month comparison will appear here",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
            return
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
        ) {
            val chartHeight = size.height
            val groupCount = trend.size.coerceAtLeast(1)
            val groupWidth = size.width / groupCount
            val barWidth = (groupWidth * 0.19f).coerceIn(6.dp.toPx(), 16.dp.toPx())
            val barGap = 4.dp.toPx()

            // Subtle baseline & mid-grid line
            drawLine(
                color = SubtleOutline,
                start = Offset(0f, chartHeight),
                end = Offset(size.width, chartHeight),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = SubtleOutline.copy(alpha = 0.45f),
                start = Offset(0f, chartHeight * 0.5f),
                end = Offset(size.width, chartHeight * 0.5f),
                strokeWidth = 1.dp.toPx()
            )

            trend.forEachIndexed { index, data ->
                val groupCenterX = groupWidth * index + groupWidth / 2f
                val totalGroupBarsWidth = barWidth * 3 + barGap * 2
                val startX = groupCenterX - totalGroupBarsWidth / 2f

                if (data.isSelected) {
                    drawRoundRect(
                        color = SubtleOutline.copy(alpha = 0.25f),
                        topLeft = Offset(groupWidth * index + 4.dp.toPx(), 0f),
                        size = Size(groupWidth - 8.dp.toPx(), chartHeight),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                }

                val values = listOf(
                    data.salary to EmeraldSalary,
                    data.expenses to CoralExpense,
                    data.investments to IndigoInvestment
                )

                values.forEachIndexed { barIndex, (value, color) ->
                    val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                    val barHeight = (chartHeight - 10.dp.toPx()) * ratio * heightFactor
                    val left = startX + barIndex * (barWidth + barGap)
                    val top = chartHeight - barHeight
                    if (barHeight > 1f) {
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            trend.forEach { data ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = data.monthKey.shortLabel(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = if (data.isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (data.isSelected) TextPrimary else TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val selectedData = trend.lastOrNull { it.isSelected }
        if (selectedData != null) {
            Text(
                text = "Selected month peak: ${formatCurrency(maxOf(selectedData.salary, selectedData.expenses, selectedData.investments), currencySymbol)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun TrendLegendItem(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
    }
}
