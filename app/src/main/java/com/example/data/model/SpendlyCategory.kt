package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CategoryBills
import com.example.ui.theme.CategoryBillsBg
import com.example.ui.theme.CategoryDining
import com.example.ui.theme.CategoryDiningBg
import com.example.ui.theme.CategoryEntertainment
import com.example.ui.theme.CategoryEntertainmentBg
import com.example.ui.theme.CategoryGroceries
import com.example.ui.theme.CategoryGroceriesBg
import com.example.ui.theme.CategoryHealth
import com.example.ui.theme.CategoryHealthBg
import com.example.ui.theme.CategoryIncome
import com.example.ui.theme.CategoryIncomeBg
import com.example.ui.theme.CategoryOthers
import com.example.ui.theme.CategoryOthersBg
import com.example.ui.theme.CategoryShopping
import com.example.ui.theme.CategoryShoppingBg
import com.example.ui.theme.CategoryTransport
import com.example.ui.theme.CategoryTransportBg

data class SpendlyCategory(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val containerColor: Color,
    val defaultBudget: Double
) {
    companion object {
        val ALL = listOf(
            SpendlyCategory("Groceries", Icons.Rounded.ShoppingCart, CategoryGroceries, CategoryGroceriesBg, 600.0),
            SpendlyCategory("Dining", Icons.Rounded.Restaurant, CategoryDining, CategoryDiningBg, 750.0),
            SpendlyCategory("Shopping", Icons.Rounded.ShoppingBag, CategoryShopping, CategoryShoppingBg, 400.0),
            SpendlyCategory("Transport", Icons.Rounded.DirectionsCar, CategoryTransport, CategoryTransportBg, 300.0),
            SpendlyCategory("Leisure", Icons.Rounded.Movie, CategoryEntertainment, CategoryEntertainmentBg, 250.0),
            SpendlyCategory("Bills", Icons.Rounded.ReceiptLong, CategoryBills, CategoryBillsBg, 200.0),
            SpendlyCategory("Health", Icons.Rounded.Favorite, CategoryHealth, CategoryHealthBg, 150.0),
            SpendlyCategory("Others", Icons.Rounded.MoreHoriz, CategoryOthers, CategoryOthersBg, 100.0)
        )

        fun fromName(name: String): SpendlyCategory {
            val normalized = name.lowercase().trim()
            return when {
                normalized.contains("grocer") -> ALL[0]
                normalized.contains("din") || normalized.contains("food") -> ALL[1]
                normalized.contains("shop") -> ALL[2]
                normalized.contains("trans") || normalized.contains("car") || normalized.contains("fuel") || normalized.contains("ride") -> ALL[3]
                normalized.contains("leis") || normalized.contains("entertain") || normalized.contains("movie") -> ALL[4]
                normalized.contains("bill") || normalized.contains("util") -> ALL[5]
                normalized.contains("health") || normalized.contains("gym") || normalized.contains("med") -> ALL[6]
                normalized.contains("income") || normalized.contains("salar") || normalized.contains("payout") ->
                    SpendlyCategory("Income", Icons.Rounded.Payments, CategoryIncome, CategoryIncomeBg, 0.0)
                else -> ALL[7]
            }
        }
    }
}
