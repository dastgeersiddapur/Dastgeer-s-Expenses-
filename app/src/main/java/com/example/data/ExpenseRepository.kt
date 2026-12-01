package com.example.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val dao: TransactionDao,
    private val preferences: PreferencesRepository
) {
    val allTransactions: Flow<List<TransactionEntity>> = dao.observeAll()
    val currencySymbol: Flow<String> = preferences.currencySymbol

    fun observeMonthTransactions(monthKey: MonthKey): Flow<List<TransactionEntity>> =
        dao.observeByMonth(monthKey.storageKey)

    suspend fun saveTransaction(transaction: TransactionEntity) {
        if (transaction.id == 0L) {
            dao.insert(transaction)
        } else {
            dao.update(transaction)
        }
    }

    suspend fun deleteTransaction(id: Long) {
        dao.deleteById(id)
    }

    suspend fun setCurrencySymbol(symbol: String) {
        preferences.setCurrencySymbol(symbol)
    }
}
