package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SpendlyDatabase
import com.example.data.model.ExpenseEntity
import com.example.ui.components.NavigationTab
import com.example.ui.components.NotificationCenterDialog
import com.example.ui.components.SetBudgetDialog
import com.example.ui.components.SpendlyBottomBar
import com.example.ui.screens.AddExpenseScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.SpendlyTheme
import com.example.ui.viewmodel.SpendlyViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: SpendlyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Ensure database initial seed data is populated on first run
        val db = SpendlyDatabase.getDatabase(applicationContext)
        lifecycleScope.launch(Dispatchers.IO) {
            SpendlyDatabase.populateInitialData(db)
        }

        setContent {
            SpendlyTheme {
                SpendlyApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SpendlyApp(viewModel: SpendlyViewModel) {
    val context = LocalContext.current

    var currentTab by remember { mutableStateOf(NavigationTab.HOME) }
    var previousTab by remember { mutableStateOf(NavigationTab.HOME) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }

    val dashboardState by viewModel.dashboardUiState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsUiState.collectAsStateWithLifecycle()
    val analyticsState by viewModel.analyticsUiState.collectAsStateWithLifecycle()
    val budget by viewModel.budget.collectAsStateWithLifecycle()

    // Handle Hardware & Gesture Back button
    BackHandler(enabled = currentTab != NavigationTab.HOME || editingExpense != null) {
        if (editingExpense != null) {
            editingExpense = null
            currentTab = previousTab
        } else if (currentTab != NavigationTab.HOME) {
            currentTab = NavigationTab.HOME
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Display floating bottom bar on main screens; omit on full-screen Add/Edit
            if (currentTab != NavigationTab.ADD && editingExpense == null) {
                SpendlyBottomBar(
                    currentTab = currentTab,
                    onTabSelected = { tab ->
                        if (tab == NavigationTab.ADD) {
                            editingExpense = null
                            previousTab = currentTab
                        }
                        currentTab = tab
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when {
                currentTab == NavigationTab.ADD || editingExpense != null -> {
                    AddExpenseScreen(
                        editingExpense = editingExpense,
                        onSaveSuccess = {
                            val msg = if (editingExpense != null) "Expense updated!" else "Expense saved!"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            editingExpense = null
                            currentTab = previousTab
                        },
                        onCancel = {
                            editingExpense = null
                            currentTab = previousTab
                        },
                        onDelete = { expense ->
                            viewModel.deleteExpense(expense)
                            Toast.makeText(context, "Transaction deleted", Toast.LENGTH_SHORT).show()
                            editingExpense = null
                            currentTab = previousTab
                        },
                        onSaveExpense = { title, amount, category, type, dateMillis, note, paymentMethod, receiptName, isRecurring ->
                            val existing = editingExpense
                            if (existing != null) {
                                viewModel.updateExpense(
                                    existing.copy(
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
                            } else {
                                viewModel.addExpense(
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
                            }
                        }
                    )
                }

                currentTab == NavigationTab.HOME -> {
                    DashboardScreen(
                        uiState = dashboardState,
                        budget = budget,
                        onAddExpenseClick = {
                            editingExpense = null
                            previousTab = NavigationTab.HOME
                            currentTab = NavigationTab.ADD
                        },
                        onSetBudgetClick = { showBudgetDialog = true },
                        onSeeAllTransactionsClick = { currentTab = NavigationTab.EXPENSES },
                        onTransactionClick = { expense ->
                            editingExpense = expense
                            previousTab = NavigationTab.HOME
                        },
                        onToggleWeeklyOverview = { viewModel.setWeeklyOverview(it) },
                        onExportClick = { viewModel.exportTransactions(context) },
                        onNotificationClick = { showNotificationDialog = true },
                        onProfileClick = { showBudgetDialog = true }
                    )
                }

                currentTab == NavigationTab.EXPENSES -> {
                    TransactionsScreen(
                        uiState = transactionsState,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onFilterChange = { viewModel.setActiveFilter(it) },
                        onCategoryFilterChange = { viewModel.setCategoryFilter(it) },
                        onPaymentFilterChange = { viewModel.setPaymentFilter(it) },
                        onItemClick = { expense ->
                            editingExpense = expense
                            previousTab = NavigationTab.EXPENSES
                        },
                        onExportClick = { viewModel.exportTransactions(context) },
                        onNotificationClick = { showNotificationDialog = true },
                        onProfileClick = { showBudgetDialog = true }
                    )
                }

                currentTab == NavigationTab.ANALYTICS -> {
                    AnalyticsScreen(
                        uiState = analyticsState,
                        onTimeframeChange = { viewModel.setTimeframe(it) },
                        onPrevMonth = { viewModel.previousMonth() },
                        onNextMonth = { viewModel.nextMonth() },
                        onGoToBudgets = { currentTab = NavigationTab.BUDGETS },
                        onDownloadReport = { viewModel.exportTransactions(context) },
                        onNotificationClick = { showNotificationDialog = true },
                        onProfileClick = { showBudgetDialog = true }
                    )
                }

                currentTab == NavigationTab.BUDGETS -> {
                    BudgetsScreen(
                        currentBudget = budget,
                        onSaveBudget = { updated ->
                            viewModel.updateBudget(updated)
                            Toast.makeText(context, "Budgets saved successfully!", Toast.LENGTH_SHORT).show()
                        },
                        onNotificationClick = { showNotificationDialog = true },
                        onProfileClick = { showBudgetDialog = true }
                    )
                }
            }

            // Quick Budget Modal Dialog
            if (showBudgetDialog) {
                SetBudgetDialog(
                    currentBudget = budget,
                    onDismiss = { showBudgetDialog = false },
                    onSave = { updated ->
                        viewModel.updateBudget(updated)
                        showBudgetDialog = false
                        Toast.makeText(context, "Budget ceiling updated!", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            // Notification Center Modal Dialog
            if (showNotificationDialog) {
                NotificationCenterDialog(
                    onDismiss = { showNotificationDialog = false }
                )
            }
        }
    }
}
