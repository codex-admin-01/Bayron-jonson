package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ui.AppLanguage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.util.Calendar

data class TransactionStats(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalBalance: Double = 0.0,
    val categorySpending: Map<String, Double> = emptyMap(),
    val walletBalances: Map<String, Double> = mapOf("Cash" to 0.0, "bKash" to 0.0, "Nagad" to 0.0, "Bank" to 0.0)
)

data class FilterState(
    val query: String = "",
    val category: String = "All",
    val wallet: String = "All",
    val start: Long? = null,
    val end: Long? = null
)

class TransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = TransactionRepository(db.transactionDao(), db.budgetDao())
    private val settingsManager = SettingsManager(application)

    // Filter Flow states
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val selectedWallet = MutableStateFlow("All")
    val selectedStartDate = MutableStateFlow<Long?>(null)
    val selectedEndDate = MutableStateFlow<Long?>(null)

    // Preference Flow states
    val language = MutableStateFlow(settingsManager.getLanguage())
    val currency = MutableStateFlow(settingsManager.getCurrency())
    val isDarkMode = MutableStateFlow(settingsManager.isDarkModeEnabled())
    val budgetLimit = MutableStateFlow(settingsManager.getBudgetLimit())
    val pinCode = MutableStateFlow(settingsManager.getPin())
    val isAppUnlocked = MutableStateFlow(settingsManager.getPin().isEmpty())
    val isBiometricsEnabled = MutableStateFlow(settingsManager.isBiometricsEnabled())

    // All transaction flow
    val allTransactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Unified filter state helper
    private val filterState = combine(
        searchQuery,
        selectedCategory,
        selectedWallet,
        selectedStartDate,
        selectedEndDate
    ) { query, category, wallet, start, end ->
        FilterState(query, category, wallet, start, end)
    }

    // Filtered transaction flow
    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        allTransactions,
        filterState
    ) { transactions, filter ->
        transactions.filter { tx ->
            val matchesQuery = filter.query.isEmpty() || 
                    tx.note.contains(filter.query, ignoreCase = true) || 
                    tx.category.contains(filter.query, ignoreCase = true)
            val matchesCategory = filter.category == "All" || tx.category.equals(filter.category, ignoreCase = true)
            val matchesWallet = filter.wallet == "All" || tx.wallet.equals(filter.wallet, ignoreCase = true)
            val matchesDate = (filter.start == null || tx.date >= filter.start) && (filter.end == null || tx.date <= filter.end)
            
            matchesQuery && matchesCategory && matchesWallet && matchesDate
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Aggregated statistics for the filtered transactions
    val stats: StateFlow<TransactionStats> = filteredTransactions.map { transactions ->
        var income = 0.0
        var expense = 0.0
        val wallets = mutableMapOf("Cash" to 0.0, "bKash" to 0.0, "Nagad" to 0.0, "Bank" to 0.0)
        val categories = mutableMapOf<String, Double>()

        // Calculate wallet balances from ALL transactions to ensure lifetime balance precision
        val allTx = allTransactions.value
        val lifeWallets = mutableMapOf("Cash" to 0.0, "bKash" to 0.0, "Nagad" to 0.0, "Bank" to 0.0)
        for (tx in allTx) {
            val amount = tx.amount
            val currentVal = lifeWallets[tx.wallet] ?: 0.0
            if (tx.type == "INCOME") {
                lifeWallets[tx.wallet] = currentVal + amount
            } else {
                lifeWallets[tx.wallet] = currentVal - amount
            }
        }

        // Calculate specific stats for currently searched/filtered range
        for (tx in transactions) {
            val amount = tx.amount
            if (tx.type == "INCOME") {
                income += amount
            } else {
                expense += amount
                val currentCat = categories[tx.category] ?: 0.0
                categories[tx.category] = currentCat + amount
            }
        }

        TransactionStats(
            totalIncome = income,
            totalExpense = expense,
            totalBalance = income - expense,
            categorySpending = categories,
            walletBalances = lifeWallets
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransactionStats())

    // Month index key helper for checking current month spending
    private fun getCurrentMonthKey(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        return String.format("%04d-%02d", year, month)
    }

    // Spend tracker for active month budget warn checks
    val currentMonthSpending: StateFlow<Double> = allTransactions.map { transactions ->
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH) // 0-indexed
        
        var spend = 0.0
        for (tx in transactions) {
            if (tx.type == "EXPENSE") {
                val txCal = Calendar.getInstance().apply { timeInMillis = tx.date }
                if (txCal.get(Calendar.YEAR) == currentYear && txCal.get(Calendar.MONTH) == currentMonth) {
                    spend += tx.amount
                }
            }
        }
        spend
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // CRUD Transactions
    fun addTransaction(type: String, amount: Double, category: String, date: Long, wallet: String, note: String) {
        viewModelScope.launch {
            val tx = TransactionEntity(type = type, amount = amount, category = category, date = date, wallet = wallet, note = note)
            repository.insert(tx)
        }
    }

    fun updateTransaction(id: Int, type: String, amount: Double, category: String, date: Long, wallet: String, note: String) {
        viewModelScope.launch {
            val tx = TransactionEntity(id = id, type = type, amount = amount, category = category, date = date, wallet = wallet, note = note)
            repository.update(tx)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAll()
            settingsManager.setPin("")
            settingsManager.setBudgetLimit(0.0)
            settingsManager.setCurrency("৳")
            settingsManager.setLanguage(AppLanguage.ENGLISH)
            settingsManager.setBiometricsEnabled(false)
            
            pinCode.value = ""
            isAppUnlocked.value = true
            budgetLimit.value = 0.0
            currency.value = "৳"
            language.value = AppLanguage.ENGLISH
            isBiometricsEnabled.value = false
        }
    }

    // Preference Updates
    fun setBiometrics(enabled: Boolean) {
        settingsManager.setBiometricsEnabled(enabled)
        isBiometricsEnabled.value = enabled
    }

    fun setLang(lang: AppLanguage) {

        settingsManager.setLanguage(lang)
        language.value = lang
    }

    fun setCurr(symbol: String) {
        settingsManager.setCurrency(symbol)
        currency.value = symbol
    }

    fun setDark(enabled: Boolean) {
        settingsManager.setDarkModeEnabled(enabled)
        isDarkMode.value = enabled
    }

    fun setLimit(limit: Double) {
        settingsManager.setBudgetLimit(limit)
        budgetLimit.value = limit
    }

    fun setAppPin(pin: String) {
        settingsManager.setPin(pin)
        pinCode.value = pin
        isAppUnlocked.value = pin.isEmpty()
    }

    fun unlockApp(pin: String): Boolean {
        return if (pin == pinCode.value) {
            isAppUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun lockApp() {
        if (pinCode.value.isNotEmpty()) {
            isAppUnlocked.value = false
        }
    }

    // Export Utilities
    fun backupData(): String {
        val list = allTransactions.value
        val sb = StringBuilder()
        sb.append("[")
        list.forEachIndexed { i, tx ->
            sb.append("{")
            sb.append("\"type\":\"${tx.type}\",")
            sb.append("\"amount\":${tx.amount},")
            sb.append("\"category\":\"${tx.category}\",")
            sb.append("\"date\":${tx.date},")
            sb.append("\"wallet\":\"${tx.wallet}\",")
            val sanitizedNote = tx.note.replace("\"", "\\\"").replace("\n", " ")
            sb.append("\"note\":\"$sanitizedNote\"")
            sb.append("}")
            if (i < list.size - 1) sb.append(",")
        }
        sb.append("]")
        return sb.toString()
    }

    fun restoreData(jsonStr: String): Boolean {
        return try {
            val list = mutableListOf<TransactionEntity>()
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    TransactionEntity(
                        type = obj.getString("type"),
                        amount = obj.getDouble("amount"),
                        category = obj.getString("category"),
                        date = obj.getLong("date"),
                        wallet = obj.getString("wallet"),
                        note = obj.getString("note")
                    )
                )
            }
            viewModelScope.launch {
                repository.clearAll()
                for (tx in list) {
                    repository.insert(tx)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
