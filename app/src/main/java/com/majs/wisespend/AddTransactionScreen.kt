package com.majs.wisespend // Ensure this matches your actual package name!

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.majs.wisespend.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    user: FirebaseUser,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }

    // Core Input States
    var amountInput by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isExpense by remember { mutableStateOf(true) }

    // Label States
    var selectedLabel by remember { mutableStateOf("") }
    val defaultExpenseLabels = listOf("Eating out", "Food delivery", "Grocery", "Transport", "Bills")
    val defaultIncomeLabels = listOf("Salary", "Freelance", "Gift", "Refund")

    // Network & Calculation States
    var isSaving by remember { mutableStateOf(false) }
    val calculatedAmount = remember(amountInput) { evaluateSimpleMath(amountInput) }

    Scaffold(
        containerColor = NavyBackground,
        topBar = {
            TopAppBar(
                title = { Text("New Transaction", color = TextWhite) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isSaving) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {
            // 1. Toggle Switch (Expense vs Income)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                FilterChip(
                    selected = isExpense,
                    onClick = {
                        if (!isSaving) {
                            isExpense = true
                            selectedLabel = "" // Reset label when switching types
                        }
                    },
                    label = { Text("Expense") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ExpenseRed.copy(alpha = 0.2f),
                        selectedLabelColor = ExpenseRed
                    )
                )
                Spacer(modifier = Modifier.width(16.dp))
                FilterChip(
                    selected = !isExpense,
                    onClick = {
                        if (!isSaving) {
                            isExpense = false
                            selectedLabel = "" // Reset label when switching types
                        }
                    },
                    label = { Text("Income") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IncomeGreen.copy(alpha = 0.2f),
                        selectedLabelColor = IncomeGreen
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 2. Amount Input (Accepts Math like 200/4)
            Text("Amount (Try typing 2000/4)", color = TextGray, fontSize = 14.sp)
            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                modifier = Modifier.fillMaxWidth(),
                prefix = { Text("₹", color = TextWhite) },
                enabled = !isSaving,
                textStyle = LocalTextStyle.current.copy(color = TextWhite, fontSize = 24.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberAccent,
                    unfocusedBorderColor = GlassBorder,
                    disabledTextColor = TextGray
                )
            )

            // Show real-time calculation if math is detected
            if (calculatedAmount != null && calculatedAmount != amountInput) {
                Text(
                    text = "= ₹${formatINR(calculatedAmount.toDoubleOrNull() ?: 0.0)}",
                    color = AmberAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else if (amountInput.isNotEmpty() && calculatedAmount == null) {
                Text("Invalid math format", color = ExpenseRed, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Category Label (Mandatory)
            Text("Category Label (Mandatory)", color = TextGray, fontSize = 14.sp)

            // Horizontal scrollable row for quick-pick default labels
            val currentLabels = if (isExpense) defaultExpenseLabels else defaultIncomeLabels

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                items(currentLabels.size) { index ->
                    val label = currentLabels[index]
                    FilterChip(
                        selected = selectedLabel.equals(label, ignoreCase = true),
                        onClick = { if (!isSaving) selectedLabel = label },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberAccent,
                            selectedLabelColor = NavyBackground,
                            labelColor = TextWhite
                        )
                    )
                }
            }

            // Custom Label input if they don't want the defaults
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = { selectedLabel = it },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving,
                placeholder = { Text("Or type a custom label...", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = AmberAccent,
                    unfocusedBorderColor = GlassBorder
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Description Input (Now Optional)
            Text("Description (Optional)", color = TextGray, fontSize = 14.sp)
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving,
                placeholder = { Text("e.g. Dinner with friends", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = AmberAccent,
                    unfocusedBorderColor = GlassBorder
                )
            )

            Spacer(modifier = Modifier.weight(1f))

            // 5. Database Save Logic
            Button(
                onClick = {
                    val finalValue = calculatedAmount?.toDoubleOrNull()

                    // Validation 1: Math/Amount Check
                    if (finalValue == null || finalValue <= 0) {
                        Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    // Validation 2: Label Check
                    if (selectedLabel.isBlank()) {
                        Toast.makeText(context, "Please select or type a label", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isSaving = true

                    try {
                        val transactionData = hashMapOf(
                            "amount" to finalValue,
                            "description" to description.trim(),
                            "label" to selectedLabel.trim(),
                            "isExpense" to isExpense,
                            "timestamp" to FieldValue.serverTimestamp()
                        )

                        db.collection("users").document(user.uid).collection("transactions")
                            .add(transactionData)
                            .addOnSuccessListener {
                                isSaving = false
                                Toast.makeText(context, "Transaction saved!", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                            .addOnFailureListener { exception ->
                                isSaving = false
                                Log.e("WiseSpend_DB", "Error writing document", exception)
                                Toast.makeText(context, "Failed to save: ${exception.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                    } catch (e: Exception) {
                        isSaving = false
                        Log.e("WiseSpend_DB", "Unexpected error", e)
                        Toast.makeText(context, "An unexpected error occurred", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberAccent,
                    disabledContainerColor = AmberAccent.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp),
                enabled = calculatedAmount != null && !isSaving && selectedLabel.isNotBlank()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = NavyBackground, modifier = Modifier.size(24.dp))
                } else {
                    Text("Save Transaction", color = NavyBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Evaluates simple math strings.
 * Returns a String so we don't lose precision on the UI until we hit save.
 */
fun evaluateSimpleMath(input: String): String? {
    if (input.isBlank()) return ""
    return try {
        val cleanInput = input.replace(" ", "")
        when {
            cleanInput.contains("/") -> {
                val parts = cleanInput.split("/")
                (parts[0].toDouble() / parts[1].toDouble()).toString()
            }
            cleanInput.contains("*") -> {
                val parts = cleanInput.split("*")
                (parts[0].toDouble() * parts[1].toDouble()).toString()
            }
            cleanInput.contains("+") -> {
                val parts = cleanInput.split("+")
                (parts[0].toDouble() + parts[1].toDouble()).toString()
            }
            cleanInput.contains("-") -> {
                if (cleanInput.startsWith("-")) return cleanInput
                val parts = cleanInput.split("-")
                (parts[0].toDouble() - parts[1].toDouble()).toString()
            }
            else -> cleanInput.toDouble().toString()
        }
    } catch (e: Exception) {
        Log.w("WiseSpend_Math", "Failed to parse math input: '$input'", e)
        null
    }
}