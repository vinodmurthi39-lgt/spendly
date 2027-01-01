package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    val indianLocale = Locale("en", "IN")

    private val indianDecimalFormatSymbols = DecimalFormatSymbols(indianLocale).apply {
        currencySymbol = "₹"
        groupingSeparator = ','
        decimalSeparator = '.'
    }

    // Standard Indian grouping format: ##,##,##0.00 (lakhs/crores system)
    private val indianFormat = DecimalFormat("##,##,##0.00", indianDecimalFormatSymbols)
    private val indianIntFormat = DecimalFormat("##,##,##0", indianDecimalFormatSymbols)

    fun format(amount: Double, withSymbol: Boolean = true, includeDecimals: Boolean = true): String {
        val formatted = if (includeDecimals) {
            indianFormat.format(amount)
        } else {
            indianIntFormat.format(amount)
        }
        return if (withSymbol) "₹$formatted" else formatted
    }

    fun formatCompact(amount: Double): String {
        return "₹" + indianIntFormat.format(amount)
    }

    fun symbol(): String = "₹"
}
