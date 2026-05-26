package com.majs.wisespend

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Data class to hold our aggregated chart data
data class CategoryTotal(val label: String, val totalAmount: Double, val percentage: Float)

class InsightsViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null
    private var currentUid: String? = null

    // Date Management
    private var calendar = Calendar.getInstance()
    var currentMonthDisplay by mutableStateOf("")
        private set

    // UI States
    var totalMonthExpense by mutableDoubleStateOf(0.0)
        private set
    val categoryTotals = mutableStateListOf<CategoryTotal>()
    val monthlyTransactions = mutableStateListOf<Transaction>()

    init {
        updateMonthDisplay()
    }

    fun loadDataForUser(uid: String) {
        currentUid = uid
        fetchDataForCurrentCalendarMonth()
    }

    fun previousMonth() {
        calendar.add(Calendar.MONTH, -1)
        updateMonthDisplay()
        fetchDataForCurrentCalendarMonth()
    }

    fun nextMonth() {
        calendar.add(Calendar.MONTH, 1)
        updateMonthDisplay()
        fetchDataForCurrentCalendarMonth()
    }

    private fun updateMonthDisplay() {
        val format = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        currentMonthDisplay = format.format(calendar.time)
    }

    private fun fetchDataForCurrentCalendarMonth() {
        val uid = currentUid ?: return
        listener?.remove()

        // 1. Calculate the exact start and end of the currently selected month
        val startCal = calendar.clone() as Calendar
        startCal.set(Calendar.DAY_OF_MONTH, 1)
        startCal.set(Calendar.HOUR_OF_DAY, 0)
        startCal.set(Calendar.MINUTE, 0)
        startCal.set(Calendar.SECOND, 0)
        startCal.set(Calendar.MILLISECOND, 0)
        val startTimestamp = Timestamp(startCal.time)

        val endCal = calendar.clone() as Calendar
        endCal.set(Calendar.DAY_OF_MONTH, endCal.getActualMaximum(Calendar.DAY_OF_MONTH))
        endCal.set(Calendar.HOUR_OF_DAY, 23)
        endCal.set(Calendar.MINUTE, 59)
        endCal.set(Calendar.SECOND, 59)
        endCal.set(Calendar.MILLISECOND, 999)
        val endTimestamp = Timestamp(endCal.time)

        // 2. Query Firestore for this exact time window
        listener = db.collection("users").document(uid).collection("transactions")
            .whereGreaterThanOrEqualTo("timestamp", startTimestamp)
            .whereLessThanOrEqualTo("timestamp", endTimestamp)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("WiseSpend_Insights", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val rawTransactions = mutableListOf<Transaction>()
                    val categoryMap = mutableMapOf<String, Double>()
                    var tempTotalExpense = 0.0

                    for (doc in snapshot.documents) {
                        val isExpense = doc.getBoolean("isExpense") ?: true
                        val amount = doc.getDouble("amount") ?: 0.0

                        // We ONLY care about expenses for the Donut Chart
                        if (isExpense) {
                            val label = doc.getString("label") ?: "Other"
                            val timestamp = doc.getTimestamp("timestamp")

                            rawTransactions.add(
                                Transaction(
                                    id = doc.id,
                                    amount = amount,
                                    description = doc.getString("description") ?: "",
                                    label = label,
                                    isExpense = true,
                                    timestamp = timestamp
                                )
                            )

                            // Aggregate the totals for the chart
                            categoryMap[label] = (categoryMap[label] ?: 0.0) + amount
                            tempTotalExpense += amount
                        }
                    }

                    // Calculate Percentages for the Donut Chart
                    val finalCategoryList = categoryMap.map { (label, amount) ->
                        val percentage = if (tempTotalExpense > 0) (amount / tempTotalExpense).toFloat() else 0f
                        CategoryTotal(label, amount, percentage)
                    }.sortedByDescending { it.totalAmount } // Biggest slices first

                    // Update UI State
                    totalMonthExpense = tempTotalExpense
                    categoryTotals.clear()
                    categoryTotals.addAll(finalCategoryList)
                    monthlyTransactions.clear()
                    monthlyTransactions.addAll(rawTransactions)
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.remove()
    }
}