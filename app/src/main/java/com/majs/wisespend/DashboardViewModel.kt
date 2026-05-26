package com.majs.wisespend

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

class DashboardViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    var totalBalance by mutableDoubleStateOf(0.0)
        private set
    var totalIncome by mutableDoubleStateOf(0.0)
        private set
    var totalExpense by mutableDoubleStateOf(0.0)
        private set

    // We will store all transactions for the CURRENT cycle here
    val currentCycleTransactions = mutableStateListOf<Transaction>()

    fun startListening(uid: String) {
        if (listener != null) return

        // Fetch ordered by newest first
        listener = db.collection("users").document(uid).collection("transactions")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {

                    val allFetchedTxns = mutableListOf<Transaction>()

                    // 1. Convert all database documents to our Kotlin object
                    for (doc in snapshot.documents) {
                        allFetchedTxns.add(
                            Transaction(
                                id = doc.id,
                                amount = doc.getDouble("amount") ?: 0.0,
                                description = doc.getString("description") ?: "",
                                label = doc.getString("label") ?: "Uncategorized",
                                isExpense = doc.getBoolean("isExpense") ?: true,
                                timestamp = doc.getTimestamp("timestamp")
                            )
                        )
                    }

                    // 2. Find the index of the last Salary!
                    val lastSalaryIndex = allFetchedTxns.indexOfFirst {
                        !it.isExpense && it.label.equals("Salary", ignoreCase = true)
                    }

                    // 3. Slice the list. Take everything from right now, back to that salary.
                    val activeTxns = if (lastSalaryIndex != -1) {
                        allFetchedTxns.subList(0, lastSalaryIndex + 1)
                    } else {
                        allFetchedTxns // If no salary found ever, just show everything
                    }

                    // 4. Do the Math for the current cycle
                    var tempIncome = 0.0
                    var tempExpense = 0.0

                    activeTxns.forEach { txn ->
                        if (txn.isExpense) tempExpense += txn.amount else tempIncome += txn.amount
                    }

                    // 5. Update the UI States
                    currentCycleTransactions.clear()
                    currentCycleTransactions.addAll(activeTxns)

                    totalIncome = tempIncome
                    totalExpense = tempExpense
                    totalBalance = tempIncome - tempExpense
                }
            }
    }

    fun stopListening() {
        listener?.remove()
        listener = null
    }
}