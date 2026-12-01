package com.example

import com.example.data.ExpenseCategory
import com.example.data.MonthKey
import com.example.data.TransactionType
import com.example.data.formatCurrency
import com.example.ui.FinanceUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun monthKeyTransitionsAcrossYearBoundary() {
        val dec = MonthKey(2026, 12)
        val jan = dec.plusMonths(1)
        assertEquals(MonthKey(2027, 1), jan)
        assertEquals("2027-01", jan.storageKey)
        assertEquals(dec, jan.plusMonths(-1))
    }

    @Test
    fun formatCurrencyHandlesPositiveNegativeAndMultiCharSymbols() {
        assertEquals("$1,250", formatCurrency(1250.0, "$"))
        assertEquals("-$420", formatCurrency(-420.0, "$"))
        assertEquals("AED 500", formatCurrency(500.0, "AED"))
    }

    @Test
    fun categoriesExistForAllTransactionTypes() {
        assertTrue(ExpenseCategory.forType(TransactionType.EXPENSE).isNotEmpty())
        assertTrue(ExpenseCategory.forType(TransactionType.SALARY).isNotEmpty())
        assertTrue(ExpenseCategory.forType(TransactionType.INVESTMENT).isNotEmpty())
    }

    @Test
    fun financeUiStateCalculatesSavingsRatioSafely() {
        val state = FinanceUiState(
            totalSalary = 5000.0,
            totalExpenses = 2000.0,
            totalInvestments = 1500.0,
            remainingBalance = 1500.0
        )
        assertEquals(0.6f, state.savingsAndInvestmentRatio, 0.001f)
    }
}
