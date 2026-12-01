package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ExpenseCategory
import com.example.data.ExpenseRepository
import com.example.data.MonthKey
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryBreakdown(
    val category: ExpenseCategory,
    val amount: Double,
    val percentage: Float
)

data class MonthlyBarData(
    val monthKey: MonthKey,
    val salary: Double,
    val expenses: Double,
    val investments: Double,
    val isSelected: Boolean
)

data class FinanceUiState(
    val selectedMonth: MonthKey = MonthKey.current(),
    val currencySymbol: String = "$",
    val totalSalary: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val totalInvestments: Double = 0.0,
    val remainingBalance: Double = 0.0,
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val investmentBreakdown: List<CategoryBreakdown> = emptyList(),
    val sixMonthTrend: List<MonthlyBarData> = emptyList(),
    val monthTransactions: List<TransactionEntity> = emptyList(),
    val filteredHistoryTransactions: List<TransactionEntity> = emptyList(),
    val salaryTransactions: List<TransactionEntity> = emptyList(),
    val investmentTransactions: List<TransactionEntity> = emptyList(),
    val selectedTypeFilter: TransactionType? = null,
    val selectedCategoryFilter: ExpenseCategory? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = true
) {
    val savingsAndInvestmentRatio: Float
        get() {
            if (totalSalary <= 0.0) return 0f
            val retained = (totalSalary - totalExpenses).coerceAtLeast(0.0)
            return (retained / totalSalary).toFloat().coerceIn(0f, 1f)
        }
}

class FinanceViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(MonthKey.current())
    private val _typeFilter = MutableStateFlow<TransactionType?>(null)
    private val _categoryFilter = MutableStateFlow<ExpenseCategory?>(null)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.allTransactions,
        repository.currencySymbol,
        _selectedMonth,
        _typeFilter,
        _categoryFilter,
        _searchQuery
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allTx = values[0] as List<TransactionEntity>
        val currency = values[1] as String
        val month = values[2] as MonthKey
        val typeFilter = values[3] as TransactionType?
        val categoryFilter = values[4] as ExpenseCategory?
        val query = values[5] as String

        val monthKeyStr = month.storageKey
        val monthTx = allTx.filter { it.yearMonth == monthKeyStr }

        val expenses = monthTx.filter { it.type == TransactionType.EXPENSE }
        val salaries = monthTx.filter { it.type == TransactionType.SALARY }
        val investments = monthTx.filter { it.type == TransactionType.INVESTMENT }

        val totalExpense = expenses.sumOf { it.amount }
        val totalSalary = salaries.sumOf { it.amount }
        val totalInvest = investments.sumOf { it.amount }
        val remaining = totalSalary - totalExpense - totalInvest

        val expenseBreakdown = expenses
            .groupBy { it.category }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                val pct = if (totalExpense > 0.0) (sum / totalExpense).toFloat() else 0f
                CategoryBreakdown(cat, sum, pct)
            }
            .sortedByDescending { it.amount }

        val investmentBreakdown = investments
            .groupBy { it.category }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                val pct = if (totalInvest > 0.0) (sum / totalInvest).toFloat() else 0f
                CategoryBreakdown(cat, sum, pct)
            }
            .sortedByDescending { it.amount }

        val byMonthMap = allTx.groupBy { it.yearMonth }
        val trend = (-5..0).map { offset ->
            val mk = month.plusMonths(offset)
            val list = byMonthMap[mk.storageKey].orEmpty()
            MonthlyBarData(
                monthKey = mk,
                salary = list.filter { it.type == TransactionType.SALARY }.sumOf { it.amount },
                expenses = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
                investments = list.filter { it.type == TransactionType.INVESTMENT }.sumOf { it.amount },
                isSelected = mk == month
            )
        }

        val filtered = monthTx.filter { tx ->
            val matchesType = typeFilter == null || tx.type == typeFilter
            val matchesCategory = categoryFilter == null || tx.category == categoryFilter
            val trimmed = query.trim()
            val matchesQuery = trimmed.isEmpty() ||
                tx.title.contains(trimmed, ignoreCase = true) ||
                tx.category.displayName.contains(trimmed, ignoreCase = true) ||
                tx.note.contains(trimmed, ignoreCase = true)
            matchesType && matchesCategory && matchesQuery
        }

        FinanceUiState(
            selectedMonth = month,
            currencySymbol = currency,
            totalSalary = totalSalary,
            totalExpenses = totalExpense,
            totalInvestments = totalInvest,
            remainingBalance = remaining,
            expenseBreakdown = expenseBreakdown,
            investmentBreakdown = investmentBreakdown,
            sixMonthTrend = trend,
            monthTransactions = monthTx,
            filteredHistoryTransactions = filtered,
            salaryTransactions = salaries,
            investmentTransactions = investments,
            selectedTypeFilter = typeFilter,
            selectedCategoryFilter = categoryFilter,
            searchQuery = query,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceUiState()
    )

    fun previousMonth() {
        _selectedMonth.value = _selectedMonth.value.plusMonths(-1)
    }

    fun nextMonth() {
        _selectedMonth.value = _selectedMonth.value.plusMonths(1)
    }

    fun selectMonth(monthKey: MonthKey) {
        _selectedMonth.value = monthKey
    }

    fun setTypeFilter(type: TransactionType?) {
        _typeFilter.value = type
        if (type != null && _categoryFilter.value?.type != type) {
            _categoryFilter.value = null
        }
    }

    fun setCategoryFilter(category: ExpenseCategory?) {
        _categoryFilter.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun saveTransaction(
        existingId: Long = 0L,
        title: String,
        amount: Double,
        type: TransactionType,
        category: ExpenseCategory,
        dateMillis: Long,
        note: String,
        createdAt: Long = System.currentTimeMillis()
    ) {
        val cleanTitle = title.trim().ifEmpty { category.displayName }
        val monthKey = MonthKey.fromMillis(dateMillis)
        val entity = TransactionEntity(
            id = existingId,
            title = cleanTitle,
            amount = amount,
            type = type,
            category = category,
            yearMonth = monthKey.storageKey,
            dateMillis = dateMillis,
            note = note.trim(),
            createdAt = createdAt
        )
        viewModelScope.launch {
            repository.saveTransaction(entity)
            _selectedMonth.value = monthKey
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            repository.setCurrencySymbol(symbol)
        }
    }

    companion object {
        fun provideFactory(repository: ExpenseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FinanceViewModel(repository) as T
                }
            }
    }
}
