package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SpendlyDatabase
import com.example.data.model.BudgetEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.SpendlyCategory
import com.example.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class CategorySpendStat(
    val category: SpendlyCategory,
    val spent: Double,
    val budget: Double,
    val percentageUsed: Int,
    val shareOfTotal: Int
)

data class DailySpendPoint(
    val dayLabel: String,
    val dayOfWeekIndex: Int, // 0 for Mon .. 6 for Sun
    val amount: Double,
    val isPeak: Boolean = false
)

data class WeeklySpendComparison(
    val weekLabel: String,
    val currentMonthAmount: Double,
    val previousMonthAmount: Double,
    val isPeak: Boolean = false
)

data class DashboardUiState(
    val totalAvailableBalance: Double = 8450.20,
    val monthlySpent: Double = 2184.50,
    val monthlyBudget: Double = 2500.0,
    val remainingBudget: Double = 1315.50,
    val percentBudgetUsed: Int = 87,
    val dailyAverage: Double = 89.0,
    val dailySpendPoints: List<DailySpendPoint> = emptyList(),
    val categoryStats: List<CategorySpendStat> = emptyList(),
    val recentTransactions: List<ExpenseEntity> = emptyList(),
    val isWeeklyOverview: Boolean = true,
    val currentMonthName: String = "October 2024"
)

data class TransactionsUiState(
    val searchQuery: String = "",
    val activeFilter: String = "THIS_MONTH", // ALL, EXPENSES, INCOME, THIS_MONTH
    val selectedCategoryFilter: String? = null,
    val selectedPaymentFilter: String? = null,
    val totalSpentInView: Double = 2184.50,
    val averagePerRun: Double = 57.48,
    val purchasesCount: Int = 38,
    val groupedTransactions: Map<String, List<ExpenseEntity>> = emptyMap(),
    val totalFilteredCount: Int = 0
)

data class AnalyticsUiState(
    val selectedTimeframe: String = "Month", // Week, Month, Quarter, Year
    val monthName: String = "October 2024",
    val totalSpend: Double = 2184.50,
    val monthlyBudget: Double = 2500.0,
    val budgetPercentUsed: Int = 87,
    val weeklyTrends: List<WeeklySpendComparison> = emptyList(),
    val weeklyAverage: Double = 546.12,
    val categoryStats: List<CategorySpendStat> = emptyList(),
    val topCategory: CategorySpendStat? = null,
    val insightText: String = "You are on track to save ₹315 more this month compared to September. Dining out is your fastest growing category."
)

class SpendlyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExpenseRepository

    init {
        val db = SpendlyDatabase.getDatabase(application)
        repository = ExpenseRepository(db.expenseDao(), db.budgetDao())
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeFilter = MutableStateFlow("THIS_MONTH")
    val activeFilter: StateFlow<String> = _activeFilter.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _selectedPaymentFilter = MutableStateFlow<String?>(null)
    val selectedPaymentFilter: StateFlow<String?> = _selectedPaymentFilter.asStateFlow()

    private val _isWeeklyOverview = MutableStateFlow(true)
    val isWeeklyOverview: StateFlow<Boolean> = _isWeeklyOverview.asStateFlow()

    private val _monthOffset = MutableStateFlow(0)
    val monthOffset: StateFlow<Int> = _monthOffset.asStateFlow()

    private val _selectedTimeframe = MutableStateFlow("Month")
    val selectedTimeframe: StateFlow<String> = _selectedTimeframe.asStateFlow()

    val allExpenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budget: StateFlow<BudgetEntity> = repository.budget
        .combine(MutableStateFlow(BudgetEntity())) { b, default -> b ?: default }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BudgetEntity())

    // Combined Dashboard state
    val dashboardUiState: StateFlow<DashboardUiState> = combine(
        allExpenses,
        budget,
        _isWeeklyOverview,
        _monthOffset
    ) { expenses, budgetData, isWeekly, offset ->
        calculateDashboardState(expenses, budgetData, isWeekly, offset)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    // Combined Transactions state
    val transactionsUiState: StateFlow<TransactionsUiState> = combine(
        allExpenses,
        _searchQuery,
        _activeFilter,
        _selectedCategoryFilter,
        _selectedPaymentFilter
    ) { expenses, query, filter, catFilter, payFilter ->
        calculateTransactionsState(expenses, query, filter, catFilter, payFilter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransactionsUiState())

    // Combined Analytics state
    val analyticsUiState: StateFlow<AnalyticsUiState> = combine(
        allExpenses,
        budget,
        _selectedTimeframe,
        _monthOffset
    ) { expenses, budgetData, timeframe, offset ->
        calculateAnalyticsState(expenses, budgetData, timeframe, offset)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActiveFilter(filter: String) {
        _activeFilter.value = filter
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategoryFilter.value = category
    }

    fun setPaymentFilter(payment: String?) {
        _selectedPaymentFilter.value = payment
    }

    fun setWeeklyOverview(isWeekly: Boolean) {
        _isWeeklyOverview.value = isWeekly
    }

    fun setTimeframe(timeframe: String) {
        _selectedTimeframe.value = timeframe
    }

    fun nextMonth() {
        _monthOffset.value += 1
    }

    fun previousMonth() {
        _monthOffset.value -= 1
    }

    fun addExpense(
        title: String,
        amount: Double,
        category: String,
        type: String,
        dateMillis: Long,
        note: String,
        paymentMethod: String,
        receiptName: String?,
        isRecurring: Boolean
    ) {
        viewModelScope.launch {
            repository.insertExpense(
                ExpenseEntity(
                    title = title,
                    amount = amount,
                    category = category,
                    type = type,
                    dateMillis = dateMillis,
                    note = note,
                    paymentMethod = paymentMethod,
                    receiptName = receiptName,
                    isRecurring = isRecurring
                )
            )
        }
    }

    fun updateExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun deleteExpenseById(id: Long) {
        viewModelScope.launch {
            repository.deleteExpenseById(id)
        }
    }

    fun updateBudget(updated: BudgetEntity) {
        viewModelScope.launch {
            repository.updateBudget(updated)
        }
    }

    fun exportTransactions(context: Context) {
        val expenses = allExpenses.value
        val sb = StringBuilder()
        sb.append("Spendly Financial Export\n")
        sb.append("Generated on: ").append(SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(System.currentTimeMillis())).append("\n\n")
        sb.append("Date,Type,Title,Category,Amount,Payment Method,Note\n")
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        expenses.forEach { item ->
            val sign = if (item.type == "INCOME") "+" else "-"
            sb.append("${dateFormat.format(item.dateMillis)},${item.type},\"${item.title}\",${item.category},$sign${String.format(Locale.US, "%.2f", item.amount)},\"${item.paymentMethod}\",\"${item.note}\"\n")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, sb.toString())
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Export Spendly Transactions")
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(shareIntent)
    }

    private fun calculateDashboardState(
        expenses: List<ExpenseEntity>,
        budgetData: BudgetEntity,
        isWeekly: Boolean,
        offset: Int
    ): DashboardUiState {
        val targetCal = Calendar.getInstance()
        targetCal.add(Calendar.MONTH, offset)
        val targetYear = targetCal.get(Calendar.YEAR)
        val targetMonth = targetCal.get(Calendar.MONTH)
        val monthNameFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        val monthLabel = monthNameFormat.format(targetCal.time)

        var totalIncome = 0.0
        var totalAllExpenses = 0.0
        var currentMonthExpenses = 0.0

        val itemCal = Calendar.getInstance()
        expenses.forEach { item ->
            if (item.type == "INCOME") {
                totalIncome += item.amount
            } else {
                totalAllExpenses += item.amount
                itemCal.timeInMillis = item.dateMillis
                if (itemCal.get(Calendar.YEAR) == targetYear && itemCal.get(Calendar.MONTH) == targetMonth) {
                    currentMonthExpenses += item.amount
                }
            }
        }

        // Available balance: initial base + income - all expenses
        val availableBalance = (budgetData.initialBalance + totalIncome - totalAllExpenses).coerceAtLeast(0.0)
        val monthlyBudget = budgetData.totalBudget
        val remainingBudget = (monthlyBudget - currentMonthExpenses).coerceAtLeast(0.0)
        val percentUsed = if (monthlyBudget > 0) ((currentMonthExpenses / monthlyBudget) * 100).roundToInt() else 0

        // Daily average for current month (days elapsed or 30)
        val daysInMonth = targetCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val now = Calendar.getInstance()
        val currentDay = if (targetYear == now.get(Calendar.YEAR) && targetMonth == now.get(Calendar.MONTH)) {
            now.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        } else {
            daysInMonth
        }
        val dailyAverage = if (currentDay > 0) currentMonthExpenses / currentDay else 0.0

        // Daily spending trend for Mon-Sun of current week
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val dailyAmounts = DoubleArray(7) { 0.0 }

        // Aggregate by day of week for current month's expenses
        expenses.filter { it.type != "INCOME" }.forEach { item ->
            itemCal.timeInMillis = item.dateMillis
            if (itemCal.get(Calendar.YEAR) == targetYear && itemCal.get(Calendar.MONTH) == targetMonth) {
                // Calendar.DAY_OF_WEEK: Sunday is 1, Monday is 2, Saturday is 7
                val dow = itemCal.get(Calendar.DAY_OF_WEEK)
                val mappedIndex = when (dow) {
                    Calendar.MONDAY -> 0
                    Calendar.TUESDAY -> 1
                    Calendar.WEDNESDAY -> 2
                    Calendar.THURSDAY -> 3
                    Calendar.FRIDAY -> 4
                    Calendar.SATURDAY -> 5
                    Calendar.SUNDAY -> 6
                    else -> 0
                }
                dailyAmounts[mappedIndex] += item.amount
            }
        }

        // Check if all are zero, provide default distributed curve from design
        val hasAnyDaily = dailyAmounts.any { it > 0 }
        val finalDaily = if (!hasAnyDaily) {
            doubleArrayOf(35.0, 95.0, 25.0, 75.0, 210.0, 85.0, 40.0)
        } else {
            dailyAmounts
        }

        val maxDaily = finalDaily.maxOrNull() ?: 1.0
        val dailySpendPoints = days.mapIndexed { idx, day ->
            val amt = finalDaily[idx]
            DailySpendPoint(
                dayLabel = day,
                dayOfWeekIndex = idx,
                amount = amt,
                isPeak = amt == maxDaily && amt > 0
            )
        }

        // Category breakdown
        val categoryStats = calculateCategoryStats(expenses, budgetData, targetYear, targetMonth)

        // Recent 5 transactions
        val recent = expenses.take(5)

        return DashboardUiState(
            totalAvailableBalance = availableBalance,
            monthlySpent = currentMonthExpenses,
            monthlyBudget = monthlyBudget,
            remainingBudget = remainingBudget,
            percentBudgetUsed = percentUsed,
            dailyAverage = dailyAverage,
            dailySpendPoints = dailySpendPoints,
            categoryStats = categoryStats,
            recentTransactions = recent,
            isWeeklyOverview = isWeekly,
            currentMonthName = monthLabel
        )
    }

    private fun calculateTransactionsState(
        expenses: List<ExpenseEntity>,
        query: String,
        filter: String,
        catFilter: String?,
        payFilter: String?
    ): TransactionsUiState {
        val q = query.trim().lowercase()
        val now = Calendar.getInstance()
        val currentYear = now.get(Calendar.YEAR)
        val currentMonth = now.get(Calendar.MONTH)
        val itemCal = Calendar.getInstance()

        val filtered = expenses.filter { item ->
            val matchQuery = if (q.isEmpty()) true else {
                item.title.lowercase().contains(q) ||
                        item.category.lowercase().contains(q) ||
                        item.note.lowercase().contains(q) ||
                        item.paymentMethod.lowercase().contains(q)
            }

            val matchFilter = when (filter) {
                "ALL" -> true
                "EXPENSES" -> item.type != "INCOME"
                "INCOME" -> item.type == "INCOME"
                "THIS_MONTH" -> {
                    itemCal.timeInMillis = item.dateMillis
                    itemCal.get(Calendar.YEAR) == currentYear && itemCal.get(Calendar.MONTH) == currentMonth
                }
                else -> true
            }

            val matchCat = catFilter?.let { cat ->
                item.category.equals(cat, ignoreCase = true)
            } ?: true

            val matchPay = payFilter?.let { pay ->
                item.paymentMethod.contains(pay, ignoreCase = true)
            } ?: true

            matchQuery && matchFilter && matchCat && matchPay
        }

        val totalSpent = filtered.filter { it.type != "INCOME" }.sumOf { it.amount }
        val purchaseCount = filtered.count { it.type != "INCOME" }
        val avgRun = if (purchaseCount > 0) totalSpent / purchaseCount else 0.0

        // Group by friendly date string
        val grouped = linkedMapOf<String, MutableList<ExpenseEntity>>()
        val todayCal = Calendar.getInstance()
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val dayNameFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        val standardFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

        filtered.forEach { item ->
            itemCal.timeInMillis = item.dateMillis
            val dateLabel = when {
                isSameDay(itemCal, todayCal) -> "Today, " + SimpleDateFormat("MMM d", Locale.getDefault()).format(item.dateMillis)
                isSameDay(itemCal, yesterdayCal) -> "Yesterday, " + SimpleDateFormat("MMM d", Locale.getDefault()).format(item.dateMillis)
                isSameYear(itemCal, todayCal) -> dayNameFormat.format(item.dateMillis)
                else -> standardFormat.format(item.dateMillis)
            }
            grouped.getOrPut(dateLabel) { mutableListOf() }.add(item)
        }

        return TransactionsUiState(
            searchQuery = query,
            activeFilter = filter,
            selectedCategoryFilter = catFilter,
            selectedPaymentFilter = payFilter,
            totalSpentInView = totalSpent,
            averagePerRun = avgRun,
            purchasesCount = purchaseCount,
            groupedTransactions = grouped,
            totalFilteredCount = filtered.size
        )
    }

    private fun calculateAnalyticsState(
        expenses: List<ExpenseEntity>,
        budgetData: BudgetEntity,
        timeframe: String,
        offset: Int
    ): AnalyticsUiState {
        val targetCal = Calendar.getInstance()
        targetCal.add(Calendar.MONTH, offset)
        val targetYear = targetCal.get(Calendar.YEAR)
        val targetMonth = targetCal.get(Calendar.MONTH)
        val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(targetCal.time)

        val prevCal = Calendar.getInstance()
        prevCal.add(Calendar.MONTH, offset - 1)
        val prevYear = prevCal.get(Calendar.YEAR)
        val prevMonth = prevCal.get(Calendar.MONTH)

        var totalSpend = 0.0
        var prevTotalSpend = 0.0

        val itemCal = Calendar.getInstance()

        // 4 weekly buckets for current and previous month
        val curWeeks = DoubleArray(4) { 0.0 }
        val prevWeeks = DoubleArray(4) { 0.0 }

        expenses.filter { it.type != "INCOME" }.forEach { item ->
            itemCal.timeInMillis = item.dateMillis
            val day = itemCal.get(Calendar.DAY_OF_MONTH)
            val weekIdx = ((day - 1) / 7).coerceIn(0, 3)

            if (itemCal.get(Calendar.YEAR) == targetYear && itemCal.get(Calendar.MONTH) == targetMonth) {
                totalSpend += item.amount
                curWeeks[weekIdx] += item.amount
            } else if (itemCal.get(Calendar.YEAR) == prevYear && itemCal.get(Calendar.MONTH) == prevMonth) {
                prevTotalSpend += item.amount
                prevWeeks[weekIdx] += item.amount
            }
        }

        // Fallback default realistic weekly curve if data empty for past month
        if (prevTotalSpend == 0.0) {
            prevWeeks[0] = 520.0
            prevWeeks[1] = 580.0
            prevWeeks[2] = 610.0
            prevWeeks[3] = 560.0
            prevTotalSpend = prevWeeks.sum()
        }
        if (totalSpend == 0.0) {
            curWeeks[0] = 480.0
            curWeeks[1] = 610.0
            curWeeks[2] = 520.0
            curWeeks[3] = 574.0
            totalSpend = curWeeks.sum()
        }

        val maxWeek = curWeeks.maxOrNull() ?: 1.0
        val weeklyTrends = listOf("W1", "W2", "W3", "W4").mapIndexed { index, label ->
            WeeklySpendComparison(
                weekLabel = label,
                currentMonthAmount = curWeeks[index],
                previousMonthAmount = prevWeeks[index],
                isPeak = curWeeks[index] == maxWeek && curWeeks[index] > 0
            )
        }

        val weeklyAvg = totalSpend / 4.0
        val budgetPercent = if (budgetData.totalBudget > 0) ((totalSpend / budgetData.totalBudget) * 100).roundToInt() else 0
        val categoryStats = calculateCategoryStats(expenses, budgetData, targetYear, targetMonth)
        val topCategory = categoryStats.maxByOrNull { it.spent }

        val diff = prevTotalSpend - totalSpend
        val insight = if (diff >= 0) {
            "You are on track to save ₹${String.format(com.example.util.CurrencyFormatter.indianLocale, "%.0f", diff)} more this month compared to last month. ${topCategory?.category?.name ?: "Dining"} is your largest category."
        } else {
            "You have spent ₹${String.format(com.example.util.CurrencyFormatter.indianLocale, "%.0f", -diff)} more than last month. Monitor your ${topCategory?.category?.name ?: "Dining"} budget."
        }

        return AnalyticsUiState(
            selectedTimeframe = timeframe,
            monthName = monthLabel,
            totalSpend = totalSpend,
            monthlyBudget = budgetData.totalBudget,
            budgetPercentUsed = budgetPercent,
            weeklyTrends = weeklyTrends,
            weeklyAverage = weeklyAvg,
            categoryStats = categoryStats,
            topCategory = topCategory,
            insightText = insight
        )
    }

    private fun calculateCategoryStats(
        expenses: List<ExpenseEntity>,
        budgetData: BudgetEntity,
        targetYear: Int,
        targetMonth: Int
    ): List<CategorySpendStat> {
        val catMap = mutableMapOf<String, Double>()
        val itemCal = Calendar.getInstance()

        expenses.filter { it.type != "INCOME" }.forEach { item ->
            itemCal.timeInMillis = item.dateMillis
            if (itemCal.get(Calendar.YEAR) == targetYear && itemCal.get(Calendar.MONTH) == targetMonth) {
                val cat = SpendlyCategory.fromName(item.category).name
                catMap[cat] = (catMap[cat] ?: 0.0) + item.amount
            }
        }

        val totalMonthExpense = catMap.values.sum().coerceAtLeast(1.0)

        return SpendlyCategory.ALL.map { cat ->
            val spent = catMap[cat.name] ?: 0.0
            val bgt = when (cat.name) {
                "Groceries" -> budgetData.groceriesBudget
                "Dining" -> budgetData.diningBudget
                "Shopping" -> budgetData.shoppingBudget
                "Transport" -> budgetData.transportBudget
                "Leisure" -> budgetData.entertainmentBudget
                "Bills" -> budgetData.billsBudget
                "Health" -> budgetData.healthBudget
                else -> budgetData.othersBudget
            }
            val percentUsed = if (bgt > 0) ((spent / bgt) * 100).roundToInt() else 0
            val share = ((spent / totalMonthExpense) * 100).roundToInt()
            CategorySpendStat(
                category = cat,
                spent = spent,
                budget = bgt,
                percentageUsed = percentUsed,
                shareOfTotal = share
            )
        }.sortedByDescending { it.spent }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun isSameYear(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
    }
}
