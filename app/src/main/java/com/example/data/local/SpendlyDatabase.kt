package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.BudgetEntity
import com.example.data.model.ExpenseEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(
    entities = [ExpenseEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SpendlyDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        @Volatile
        private var INSTANCE: SpendlyDatabase? = null

        fun getDatabase(context: Context): SpendlyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SpendlyDatabase::class.java,
                    "spendly_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }
        }

        suspend fun populateInitialData(database: SpendlyDatabase) {
            val budgetDao = database.budgetDao()
            val expenseDao = database.expenseDao()

            val existing = budgetDao.getBudgetSync()
            if (existing == null) {
                budgetDao.insertBudget(
                    BudgetEntity(
                        id = "primary",
                        totalBudget = 2500.0,
                        initialBalance = 7384.70,
                        userName = "Sarah",
                        currencySymbol = "₹",
                        groceriesBudget = 600.0,
                        diningBudget = 750.0,
                        shoppingBudget = 400.0,
                        transportBudget = 300.0,
                        entertainmentBudget = 250.0,
                        billsBudget = 200.0,
                        healthBudget = 150.0,
                        othersBudget = 100.0
                    )
                )
            } else if (existing.currencySymbol != "₹") {
                budgetDao.updateBudget(existing.copy(currencySymbol = "₹"))
            }

            if (expenseDao.getCount() == 0) {
                val now = Calendar.getInstance()
                val currentYear = now.get(Calendar.YEAR)
                val currentMonth = now.get(Calendar.MONTH)

                fun calendarTime(day: Int, hour: Int, minute: Int, monthOffset: Int = 0): Long {
                    val cal = Calendar.getInstance()
                    cal.set(Calendar.YEAR, currentYear)
                    cal.set(Calendar.MONTH, currentMonth + monthOffset)
                    cal.set(Calendar.DAY_OF_MONTH, day)
                    cal.set(Calendar.HOUR_OF_DAY, hour)
                    cal.set(Calendar.MINUTE, minute)
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    return cal.timeInMillis
                }

                val initialItems = listOf(
                    // Today
                    ExpenseEntity(
                        title = "Bistro Verde",
                        amount = 48.50,
                        category = "Dining",
                        type = "EXPENSE",
                        dateMillis = calendarTime(24, 13, 15),
                        note = "Dinner with Alex at Bistro Verde",
                        paymentMethod = "Chase (...4921)",
                        receiptName = "bistro_verde_receipt.jpg"
                    ),
                    ExpenseEntity(
                        title = "Blue Bottle Coffee",
                        amount = 6.80,
                        category = "Dining",
                        type = "EXPENSE",
                        dateMillis = calendarTime(24, 8, 42),
                        note = "Morning espresso",
                        paymentMethod = "Apple Pay"
                    ),
                    // Yesterday
                    ExpenseEntity(
                        title = "Whole Foods Market",
                        amount = 84.20,
                        category = "Groceries",
                        type = "EXPENSE",
                        dateMillis = calendarTime(23, 18, 20),
                        note = "Weekly groceries and organic produce",
                        paymentMethod = "Apple Pay"
                    ),
                    ExpenseEntity(
                        title = "Shell Oil Gas Station",
                        amount = 42.10,
                        category = "Transport",
                        type = "EXPENSE",
                        dateMillis = calendarTime(23, 9, 12),
                        note = "Full fuel tank",
                        paymentMethod = "Chase (...4921)"
                    ),
                    // Two days ago
                    ExpenseEntity(
                        title = "Target Superstore",
                        amount = 112.45,
                        category = "Shopping",
                        type = "EXPENSE",
                        dateMillis = calendarTime(22, 19, 5),
                        note = "Home decor & supplies",
                        paymentMethod = "Debit Card"
                    ),
                    ExpenseEntity(
                        title = "Apple One Subscription",
                        amount = 19.95,
                        category = "Leisure",
                        type = "EXPENSE",
                        dateMillis = calendarTime(22, 15, 10),
                        note = "Apple Music, TV+, Cloud bundle",
                        paymentMethod = "Apple Pay",
                        isRecurring = true
                    ),
                    ExpenseEntity(
                        title = "Freelance Design Payout",
                        amount = 1250.00,
                        category = "Income",
                        type = "INCOME",
                        dateMillis = calendarTime(22, 10, 0),
                        note = "Fintech Mobile Design Milestone",
                        paymentMethod = "Direct Deposit"
                    ),
                    // Oct 20
                    ExpenseEntity(
                        title = "ConEdison Utility",
                        amount = 74.30,
                        category = "Bills",
                        type = "EXPENSE",
                        dateMillis = calendarTime(20, 16, 45),
                        note = "Electric & gas power statement",
                        paymentMethod = "Bank Transfer"
                    ),
                    ExpenseEntity(
                        title = "Trader Joe's",
                        amount = 56.80,
                        category = "Groceries",
                        type = "EXPENSE",
                        dateMillis = calendarTime(20, 11, 30),
                        note = "Fresh fruit and bakery items",
                        paymentMethod = "Apple Pay"
                    ),
                    // Earlier this month
                    ExpenseEntity(
                        title = "Uber Ride",
                        amount = 24.50,
                        category = "Transport",
                        type = "EXPENSE",
                        dateMillis = calendarTime(18, 20, 40),
                        note = "Downtown transit",
                        paymentMethod = "Chase (...4921)"
                    ),
                    ExpenseEntity(
                        title = "Netflix Subscription",
                        amount = 15.99,
                        category = "Leisure",
                        type = "EXPENSE",
                        dateMillis = calendarTime(17, 12, 0),
                        note = "Monthly streaming membership",
                        paymentMethod = "Apple Pay",
                        isRecurring = true
                    ),
                    ExpenseEntity(
                        title = "Sweetgreen Salad",
                        amount = 18.50,
                        category = "Dining",
                        type = "EXPENSE",
                        dateMillis = calendarTime(16, 13, 0),
                        note = "Lunch with team",
                        paymentMethod = "Apple Pay"
                    ),
                    ExpenseEntity(
                        title = "City Gym Membership",
                        amount = 95.00,
                        category = "Health",
                        type = "EXPENSE",
                        dateMillis = calendarTime(15, 9, 30),
                        note = "Monthly fitness pass",
                        paymentMethod = "Debit Card",
                        isRecurring = true
                    ),
                    ExpenseEntity(
                        title = "Zara Fashion",
                        amount = 135.00,
                        category = "Shopping",
                        type = "EXPENSE",
                        dateMillis = calendarTime(13, 17, 30),
                        note = "Work casual wear",
                        paymentMethod = "Amex Gold"
                    ),
                    ExpenseEntity(
                        title = "CVS Pharmacy",
                        amount = 32.40,
                        category = "Health",
                        type = "EXPENSE",
                        dateMillis = calendarTime(11, 14, 20),
                        note = "Supplements and skincare",
                        paymentMethod = "Apple Pay"
                    ),
                    ExpenseEntity(
                        title = "Subway Pass",
                        amount = 33.00,
                        category = "Transport",
                        type = "EXPENSE",
                        dateMillis = calendarTime(9, 8, 30),
                        note = "Weekly transit pass",
                        paymentMethod = "Apple Pay"
                    ),
                    ExpenseEntity(
                        title = "Trader Joe's",
                        amount = 92.50,
                        category = "Groceries",
                        type = "EXPENSE",
                        dateMillis = calendarTime(7, 18, 0),
                        note = "Monthly pantry stocking",
                        paymentMethod = "Apple Pay"
                    ),
                    ExpenseEntity(
                        title = "Internet Fiber Bill",
                        amount = 65.00,
                        category = "Bills",
                        type = "EXPENSE",
                        dateMillis = calendarTime(5, 10, 0),
                        note = "High speed home wifi",
                        paymentMethod = "Bank Transfer",
                        isRecurring = true
                    ),
                    ExpenseEntity(
                        title = "Coffee & Bakery",
                        amount = 12.20,
                        category = "Dining",
                        type = "EXPENSE",
                        dateMillis = calendarTime(4, 9, 15),
                        note = "Croissant and cold brew",
                        paymentMethod = "Apple Pay"
                    ),
                    ExpenseEntity(
                        title = "Freelance Consulting",
                        amount = 2000.00,
                        category = "Income",
                        type = "INCOME",
                        dateMillis = calendarTime(1, 9, 0),
                        note = "Design systems sprint",
                        paymentMethod = "Direct Deposit"
                    ),
                    // Previous month comparison data (Sept)
                    ExpenseEntity(
                        title = "Costco Wholesale",
                        amount = 145.00,
                        category = "Groceries",
                        type = "EXPENSE",
                        dateMillis = calendarTime(26, 15, 0, monthOffset = -1),
                        note = "Bulk items",
                        paymentMethod = "Debit Card"
                    ),
                    ExpenseEntity(
                        title = "Italian Trattoria",
                        amount = 88.00,
                        category = "Dining",
                        type = "EXPENSE",
                        dateMillis = calendarTime(20, 20, 0, monthOffset = -1),
                        note = "Dinner date",
                        paymentMethod = "Chase (...4921)"
                    ),
                    ExpenseEntity(
                        title = "Fuel & Tolls",
                        amount = 54.00,
                        category = "Transport",
                        type = "EXPENSE",
                        dateMillis = calendarTime(15, 11, 0, monthOffset = -1),
                        note = "Upstate drive",
                        paymentMethod = "Chase (...4921)"
                    )
                )

                expenseDao.insertAll(initialItems)
            }
        }
    }
}
