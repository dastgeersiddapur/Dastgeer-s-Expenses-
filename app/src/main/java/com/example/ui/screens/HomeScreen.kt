package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExpenseCategory
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.data.formatCurrency
import com.example.ui.FinanceUiState
import com.example.ui.components.CategoryColorRowCard
import com.example.ui.components.EmptyMonthStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.MonthlyChartCard
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.CoralExpense
import com.example.ui.theme.CoralExpenseContainer
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldSalary
import com.example.ui.theme.EmeraldSalaryContainer
import com.example.ui.theme.IndigoInvestment
import com.example.ui.theme.IndigoInvestmentContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: FinanceUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToCurrentMonth: () -> Unit,
    onOpenCurrencyPicker: () -> Unit,
    onAddClick: (TransactionType, ExpenseCategory?) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onCategoryBreakdownClick: (ExpenseCategory) -> Unit,
    onSeeAllHistoryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dastgeer's Expenses",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Household, Salary & Investments",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .testTag("currency_picker_button")
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, SubtleOutline, RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenCurrencyPicker)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.currencySymbol,
                            style = MaterialTheme.typography.titleLarge,
                            color = EmeraldSalary
                        )
                    }
                }
            }

            // Month Switcher
            item {
                MonthSelectorBar(
                    selectedMonth = uiState.selectedMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onResetToCurrent = onResetToCurrentMonth
                )
            }

            // Monthly Summary Hero Card
            item {
                MonthlySummaryCard(uiState = uiState)
            }

            // BIG Button to Add an Expense + Quick Salary / Investment Buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { onAddClick(TransactionType.EXPENSE, null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .testTag("big_add_expense_button"),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralExpense,
                            contentColor = ObsidianBackground
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Add Expense",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickTypeActionButton(
                            label = "Add Salary",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            accentColor = EmeraldSalary,
                            containerColor = EmeraldSalaryContainer,
                            testTag = "quick_add_salary_button",
                            onClick = { onAddClick(TransactionType.SALARY, null) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickTypeActionButton(
                            label = "Add Invest",
                            icon = Icons.Rounded.TrendingUp,
                            accentColor = IndigoInvestment,
                            containerColor = IndigoInvestmentContainer,
                            testTag = "quick_add_investment_button",
                            onClick = { onAddClick(TransactionType.INVESTMENT, null) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Monthly Chart Card
            item {
                MonthlyChartCard(
                    expenseBreakdown = uiState.expenseBreakdown,
                    totalExpenses = uiState.totalExpenses,
                    sixMonthTrend = uiState.sixMonthTrend,
                    currencySymbol = uiState.currencySymbol
                )
            }

            // Categories with Colors
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Categories with Colors",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tap to log or filter",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            if (uiState.expenseBreakdown.isNotEmpty()) {
                items(
                    items = uiState.expenseBreakdown,
                    key = { it.category.name }
                ) { item ->
                    CategoryColorRowCard(
                        item = item,
                        currencySymbol = uiState.currencySymbol,
                        onClick = { onCategoryBreakdownClick(item.category) }
                    )
                }
            } else {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SubtleOutline, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExpenseCategory.forType(TransactionType.EXPENSE).forEach { category ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(category.color.copy(alpha = 0.16f))
                                        .border(
                                            1.dp,
                                            category.color.copy(alpha = 0.55f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            onAddClick(TransactionType.EXPENSE, category)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(category.color)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        tint = category.color,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = category.displayName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Entries Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Entries",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    if (uiState.monthTransactions.isNotEmpty()) {
                        TextButton(onClick = onSeeAllHistoryClick) {
                            Text(
                                text = "See All (${uiState.monthTransactions.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSalary
                            )
                        }
                    }
                }
            }

            if (uiState.monthTransactions.isEmpty()) {
                item {
                    EmptyMonthStateCard(
                        title = "No entries yet for ${uiState.selectedMonth.displayLabel()}",
                        subtitle = "Tap the big Add Expense button above to start tracking your household spending, salary, and investments."
                    )
                }
            } else {
                items(
                    items = uiState.monthTransactions.take(5),
                    key = { it.id }
                ) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        currencySymbol = uiState.currencySymbol,
                        onClick = { onEditTransaction(tx) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MonthlySummaryCard(
    uiState: FinanceUiState
) {
    val balanceColor = when {
        uiState.remainingBalance > 0 -> EmeraldSalary
        uiState.remainingBalance < 0 -> CoralExpense
        else -> TextPrimary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SubtleOutline, RoundedCornerShape(26.dp)),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            ElevatedCardSurface,
                            MidnightSurface
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monthly Summary",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )
                Text(
                    text = "Net Balance",
                    style = MaterialTheme.typography.labelLarge,
                    color = balanceColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = formatCurrency(uiState.remainingBalance, uiState.currencySymbol),
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
                color = balanceColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (uiState.totalSalary > 0.0) {
                    val savedPct = ((uiState.remainingBalance + uiState.totalInvestments).coerceAtLeast(0.0) / uiState.totalSalary * 100.0).toInt()
                    "Salary minus expenses & investments • $savedPct% retained/invested"
                } else {
                    "Salary minus household expenses & investments"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 3 Pillar Summary Tiles: Salary | Expenses | Investments
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricTile(
                    title = "Salary",
                    amount = formatCurrency(uiState.totalSalary, uiState.currencySymbol),
                    accentColor = EmeraldSalary,
                    containerColor = EmeraldSalaryContainer,
                    icon = Icons.Rounded.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    title = "Expenses",
                    amount = formatCurrency(uiState.totalExpenses, uiState.currencySymbol),
                    accentColor = CoralExpense,
                    containerColor = CoralExpenseContainer,
                    icon = Icons.Rounded.ArrowUpward,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricTile(
                    title = "Invested",
                    amount = formatCurrency(uiState.totalInvestments, uiState.currencySymbol),
                    accentColor = IndigoInvestment,
                    containerColor = IndigoInvestmentContainer,
                    icon = Icons.Rounded.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
            }

            // Allocation Bar when salary or outflow exists
            val totalOutflowAndRemaining = (uiState.totalExpenses + uiState.totalInvestments + uiState.remainingBalance.coerceAtLeast(0.0))
            if (totalOutflowAndRemaining > 0.0) {
                Spacer(modifier = Modifier.height(16.dp))
                val expFraction = (uiState.totalExpenses / totalOutflowAndRemaining).toFloat().coerceIn(0f, 1f)
                val invFraction = (uiState.totalInvestments / totalOutflowAndRemaining).toFloat().coerceIn(0f, 1f)
                val remFraction = (uiState.remainingBalance.coerceAtLeast(0.0) / totalOutflowAndRemaining).toFloat().coerceIn(0f, 1f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(ElevatedCardSurface),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (expFraction > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(expFraction)
                                .height(10.dp)
                                .background(CoralExpense)
                        )
                    }
                    if (invFraction > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(invFraction)
                                .height(10.dp)
                                .background(IndigoInvestment)
                        )
                    }
                    if (remFraction > 0.01f) {
                        Box(
                            modifier = Modifier
                                .weight(remFraction)
                                .height(10.dp)
                                .background(EmeraldSalary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    title: String,
    amount: String,
    accentColor: Color,
    containerColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor.copy(alpha = 0.55f))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickTypeActionButton(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor.copy(alpha = 0.7f))
            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accentColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
