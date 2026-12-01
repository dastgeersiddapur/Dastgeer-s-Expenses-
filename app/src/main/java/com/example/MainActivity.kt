package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.ExpenseCategory
import com.example.data.ExpenseRepository
import com.example.data.MonthKey
import com.example.data.PreferencesRepository
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.FinanceViewModel
import com.example.ui.components.AddTransactionSheet
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.WealthScreen
import com.example.ui.theme.DastgeersExpensesTheme
import com.example.ui.theme.EmeraldSalary
import com.example.ui.theme.EmeraldSalaryContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    HISTORY("History", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_history"),
    WEALTH("Salary & Invest", Icons.Rounded.TrendingUp, Icons.Outlined.TrendingUp, "nav_wealth")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val database = AppDatabase.getInstance(applicationContext)
        val preferences = PreferencesRepository(applicationContext)
        val repository = ExpenseRepository(database.transactionDao(), preferences)

        setContent {
            DastgeersExpensesTheme {
                val viewModel: FinanceViewModel = viewModel(
                    factory = FinanceViewModel.provideFactory(repository)
                )
                DastgeersExpensesApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DastgeersExpensesApp(viewModel: FinanceViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var showAddSheet by remember { mutableStateOf(false) }
    var addSheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var addSheetInitialCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showCurrencyDialog by remember { mutableStateOf(false) }

    if (currentTab != AppTab.HOME) {
        BackHandler {
            currentTab = AppTab.HOME
        }
    }

    if (showAddSheet || editingTransaction != null) {
        AddTransactionSheet(
            initialType = editingTransaction?.type ?: addSheetInitialType,
            initialCategory = editingTransaction?.category ?: addSheetInitialCategory,
            selectedMonth = uiState.selectedMonth,
            currencySymbol = uiState.currencySymbol,
            editingTransaction = editingTransaction,
            onDismiss = {
                showAddSheet = false
                editingTransaction = null
                addSheetInitialCategory = null
            },
            onSave = { existingId, title, amount, type, category, dateMillis, note, createdAt ->
                viewModel.saveTransaction(
                    existingId = existingId,
                    title = title,
                    amount = amount,
                    type = type,
                    category = category,
                    dateMillis = dateMillis,
                    note = note,
                    createdAt = createdAt
                )
                showAddSheet = false
                editingTransaction = null
                addSheetInitialCategory = null
            },
            onDelete = { id ->
                viewModel.deleteTransaction(id)
                showAddSheet = false
                editingTransaction = null
                addSheetInitialCategory = null
            }
        )
    }

    if (showCurrencyDialog) {
        CurrencyPickerDialog(
            currentSymbol = uiState.currencySymbol,
            onSelect = { viewModel.setCurrencySymbol(it) },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MidnightSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EmeraldSalary,
                                    selectedTextColor = TextPrimary,
                                    indicatorColor = EmeraldSalaryContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MidnightSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = EmeraldSalary,
                                    selectedTextColor = TextPrimary,
                                    indicatorColor = EmeraldSalaryContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        AppTab.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onResetToCurrentMonth = { viewModel.selectMonth(MonthKey.current()) },
                                onOpenCurrencyPicker = { showCurrencyDialog = true },
                                onAddClick = { type, category ->
                                    addSheetInitialType = type
                                    addSheetInitialCategory = category
                                    editingTransaction = null
                                    showAddSheet = true
                                },
                                onEditTransaction = { tx ->
                                    editingTransaction = tx
                                    showAddSheet = false
                                },
                                onCategoryBreakdownClick = { category ->
                                    viewModel.setTypeFilter(TransactionType.EXPENSE)
                                    viewModel.setCategoryFilter(category)
                                    currentTab = AppTab.HISTORY
                                },
                                onSeeAllHistoryClick = {
                                    viewModel.setTypeFilter(null)
                                    viewModel.setCategoryFilter(null)
                                    currentTab = AppTab.HISTORY
                                }
                            )
                        }

                        AppTab.HISTORY -> {
                            HistoryScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onResetToCurrentMonth = { viewModel.selectMonth(MonthKey.current()) },
                                onTypeFilterChange = viewModel::setTypeFilter,
                                onCategoryFilterChange = viewModel::setCategoryFilter,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onEditTransaction = { tx -> editingTransaction = tx },
                                onDeleteTransaction = viewModel::deleteTransaction
                            )
                        }

                        AppTab.WEALTH -> {
                            WealthScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onResetToCurrentMonth = { viewModel.selectMonth(MonthKey.current()) },
                                onAddSalary = {
                                    addSheetInitialType = TransactionType.SALARY
                                    addSheetInitialCategory = null
                                    editingTransaction = null
                                    showAddSheet = true
                                },
                                onAddInvestment = {
                                    addSheetInitialType = TransactionType.INVESTMENT
                                    addSheetInitialCategory = null
                                    editingTransaction = null
                                    showAddSheet = true
                                },
                                onEditTransaction = { tx -> editingTransaction = tx },
                                onDeleteTransaction = viewModel::deleteTransaction
                            )
                        }
                    }
                }
            }
        }
    }
}
