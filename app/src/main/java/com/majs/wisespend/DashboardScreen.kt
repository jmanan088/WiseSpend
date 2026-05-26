package com.majs.wisespend // Ensure this matches your actual package name!

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import com.majs.wisespend.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    user: FirebaseUser,
    viewModel: DashboardViewModel,
    onSignOutRequest: () -> Unit,
    onNavigateToAddTransaction: () -> Unit
) {
    // UI States
    var showProfileMenu by remember { mutableStateOf(false) }
    var selectedBottomTab by remember { mutableIntStateOf(0) }

    // Database Lifecycle Management
    // This connects to Firestore when the screen opens, and disconnects when you leave
    DisposableEffect(user.uid) {
        viewModel.startListening(user.uid)
        onDispose {
            viewModel.stopListening()
        }
    }

    Scaffold(
        containerColor = NavyBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hello, ${user.displayName?.split(" ")?.firstOrNull() ?: "User"}!",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    Box {
                        // Profile Icon
                        IconButton(onClick = { showProfileMenu = true }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = TextGray)
                        }
                        // Dropdown Menu
                        DropdownMenu(
                            expanded = showProfileMenu,
                            onDismissRequest = { showProfileMenu = false },
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Text(
                                text = user.displayName ?: "No Name",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                            Text(
                                text = user.email ?: "No Email",
                                fontSize = 12.sp,
                                color = TextGray,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            DropdownMenuItem(
                                text = { Text("Sign Out", color = ExpenseRed) },
                                onClick = {
                                    showProfileMenu = false
                                    onSignOutRequest()
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddTransaction,
                containerColor = AmberAccent,
                contentColor = NavyBackground,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction", modifier = Modifier.size(32.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            if (selectedBottomTab == 0) {
                // 1. The Glassy Balance Card (Passing Live Data)
                GlassyBalanceCard(
                    balance = viewModel.totalBalance,
                    income = viewModel.totalIncome,
                    expense = viewModel.totalExpense
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 2. The Transactions List
                Text("This Cycle", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(16.dp))

                if (viewModel.currentCycleTransactions.isEmpty()) {
                    // Empty State
                    Text("No transactions in current cycle.", color = TextGray, fontSize = 14.sp)
                } else {
                    // Live List
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp) // Spacing between items
                    ) {
                        items(viewModel.currentCycleTransactions) { txn ->
                            TransactionItem(txn = txn)
                        }
                    }
                }
            } else {
                // Placeholder for Debts UI
                Text("Owe & Debt Tracker Coming Soon", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun GlassyBalanceCard(balance: Double, income: Double, expense: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Total Balance", color = TextGray, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // Format to INR
            Text(text = formatINR(balance), color = TextWhite, fontSize = 42.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Income", color = TextGray, fontSize = 14.sp)
                    Text("+${formatINR(income)}", color = IncomeGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Expense", color = TextGray, fontSize = 14.sp)
                    Text("-${formatINR(expense)}", color = ExpenseRed, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TransactionItem(txn: Transaction) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Icon Box (Uses the first letter of the category label)
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (txn.isExpense) GlassSurface else IncomeGreen.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxSize()
            ) {}
            Text(
                text = txn.label.take(1).uppercase(),
                color = if (txn.isExpense) TextWhite else IncomeGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 2. Text Details
        Column(modifier = Modifier.weight(1f)) {
            Text(text = txn.label, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            if (txn.description.isNotBlank()) {
                Text(text = txn.description, color = TextGray, fontSize = 12.sp)
            }
        }

        // 3. Formatted Amount
        Text(
            text = (if (txn.isExpense) "-" else "+") + formatINR(txn.amount),
            color = if (txn.isExpense) TextWhite else IncomeGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}