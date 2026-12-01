package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.data.formatCurrency
import com.example.ui.FinanceUiState
import com.example.ui.components.CategoryColorRowCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionItemCard
import com.example.ui.theme.EmeraldSalary
import com.example.ui.theme.EmeraldSalaryContainer
import com.example.ui.theme.IndigoInvestment
import com.example.ui.theme.IndigoInvestmentContainer
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.SubtleOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WealthScreen(
    uiState: FinanceUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToCurrentMonth: () -> Unit,
    onAddSalary: () -> Unit,
    onAddInvestment: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Salary & Investments",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Track your monthly income and wealth building",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }

            item {
                MonthSelectorBar(
                    selectedMonth = uiState.selectedMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onResetToCurrent = onResetToCurrentMonth
                )
            }

            // Dual Summary Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, EmeraldSalary.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldSalaryContainer.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = "Salary",
                                tint = EmeraldSalary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Total Salary",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                            Text(
                                text = formatCurrency(uiState.totalSalary, uiState.currencySymbol),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldSalary
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, IndigoInvestment.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = IndigoInvestmentContainer.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = "Investments",
                                tint = IndigoInvestment,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Invested",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                            Text(
                                text = formatCurrency(uiState.totalInvestments, uiState.currencySymbol),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = IndigoInvestment
                            )
                        }
                    }
                }
            }

            // Investment Ratio Card
            item {
                val investPct = if (uiState.totalSalary > 0.0) {
                    ((uiState.totalInvestments / uiState.totalSalary) * 100.0).toInt().coerceIn(0, 100)
                } else 0

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SubtleOutline, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Investment Rate",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "$investPct% of salary",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IndigoInvestment
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((investPct / 100f).coerceIn(0.02f, 1f))
                                    .height(10.dp)
                                    .clip(CircleShape)
                                    .background(IndigoInvestment)
                            )
                        }
                    }
                }
            }

            // Big Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onAddSalary,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("wealth_add_salary_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSalary,
                            contentColor = ObsidianBackground
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Salary",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Button(
                        onClick = onAddInvestment,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("wealth_add_investment_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IndigoInvestment,
                            contentColor = ObsidianBackground
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Invest",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            if (uiState.investmentBreakdown.isNotEmpty()) {
                item {
                    Text(
                        text = "Investment Categories",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }
                items(
                    items = uiState.investmentBreakdown,
                    key = { "inv_${it.category.name}" }
                ) { item ->
                    CategoryColorRowCard(
                        item = item,
                        currencySymbol = uiState.currencySymbol,
                        onClick = { }
                    )
                }
            }

            item {
                Text(
                    text = "Salary Entries (${uiState.salaryTransactions.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }
            if (uiState.salaryTransactions.isEmpty()) {
                item {
                    Text(
                        text = "No salary recorded for ${uiState.selectedMonth.displayLabel()} yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            } else {
                items(
                    items = uiState.salaryTransactions,
                    key = { "sal_${it.id}" }
                ) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        currencySymbol = uiState.currencySymbol,
                        onClick = { onEditTransaction(tx) },
                        onDelete = { onDeleteTransaction(tx.id) }
                    )
                }
            }

            item {
                Text(
                    text = "Investment Entries (${uiState.investmentTransactions.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }
            if (uiState.investmentTransactions.isEmpty()) {
                item {
                    Text(
                        text = "No investments recorded for ${uiState.selectedMonth.displayLabel()} yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            } else {
                items(
                    items = uiState.investmentTransactions,
                    key = { "invest_${it.id}" }
                ) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        currencySymbol = uiState.currencySymbol,
                        onClick = { onEditTransaction(tx) },
                        onDelete = { onDeleteTransaction(tx.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
