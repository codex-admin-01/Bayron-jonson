package com.example.data

import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    fun getBudgetForMonth(month: String): Flow<BudgetEntity?> = budgetDao.getBudgetForMonth(month)

    suspend fun setBudget(budget: BudgetEntity) = budgetDao.setBudget(budget)

    fun searchTransactions(query: String): Flow<List<TransactionEntity>> {
        val searchQuery = "%$query%"
        return transactionDao.searchTransactions(searchQuery)
    }

    fun getTransactionsBetween(start: Long, end: Long): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsBetween(start, end)
    }

    suspend fun insert(transaction: TransactionEntity) = transactionDao.insertTransaction(transaction)

    suspend fun update(transaction: TransactionEntity) = transactionDao.updateTransaction(transaction)

    suspend fun delete(transaction: TransactionEntity) = transactionDao.deleteTransaction(transaction)

    suspend fun clearAll() {
        transactionDao.clearAllTransactions()
        budgetDao.clearBudgets()
    }
}
