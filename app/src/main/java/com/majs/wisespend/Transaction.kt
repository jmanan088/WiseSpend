package com.majs.wisespend

import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.util.Locale

data class Transaction(
    val id: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val label: String = "", // NEW: Label field
    val isExpense: Boolean = true,
    val timestamp: Timestamp? = null
)

// This automatically formats Double to standard Indian ₹x,xx,xxx.xx
fun formatINR(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(amount)
}