package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String, // Groceries, Dining, Shopping, Transport, Leisure, Bills, Health, Income, Others
    val type: String = "EXPENSE", // EXPENSE, INCOME
    val dateMillis: Long = System.currentTimeMillis(),
    val note: String = "",
    val paymentMethod: String = "Apple Pay", // Apple Pay, Chase (...4921), Amex Gold, Cash, Debit Card, etc.
    val receiptName: String? = null,
    val isRecurring: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
