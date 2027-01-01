package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey
    val id: String = "primary",
    val totalBudget: Double = 2500.0,
    val initialBalance: Double = 9384.70, // Base starting balance so (InitialBalance + Income - Expenses) = $8,450.20 initially
    val userName: String = "Sarah",
    val currencySymbol: String = "₹",
    val groceriesBudget: Double = 600.0,
    val diningBudget: Double = 750.0,
    val shoppingBudget: Double = 400.0,
    val transportBudget: Double = 300.0,
    val entertainmentBudget: Double = 250.0,
    val billsBudget: Double = 200.0,
    val healthBudget: Double = 150.0,
    val othersBudget: Double = 100.0
)
