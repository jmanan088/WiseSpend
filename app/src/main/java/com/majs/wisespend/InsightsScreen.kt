package com.majs.wisespend

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseUser
import com.majs.wisespend.ui.theme.*

// Pre-defined vibrant colors for our chart slices
val ChartColors = listOf(
    Color(0xFF6C63FF), // Purple
    Color(0xFFFF6584), // Pink
    Color(0xFFFFD166), // Yellow
    Color(0xFF06D6A0), // Green
    Color(0xFF118AB2), // Blue
    Color(0xFFEF476F)  // Red
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    user: FirebaseUser,
    viewModel: InsightsViewModel
) {
    // Start listening to the database when the screen opens
    DisposableEffect(user.uid) {
        viewModel.loadDataForUser(user.uid)
        onDispose {}
    }

    Scaffold(
        containerColor = NavyBackground,
        topBar = {
            TopAppBar(
                title = { Text("Insights", color = TextWhite, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBackground)
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Time Selector
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.previousMonth() }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous", tint = TextWhite)
                }
                Text(text = viewModel.currentMonthDisplay, color = AmberAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { viewModel.nextMonth() }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = TextWhite)
                }
            }

            // 2. The Donut Chart
            if (viewModel.totalMonthExpense > 0) {
                Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                    DonutChart(categoryTotals = viewModel.categoryTotals)

                    // Center Text
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Spent", color = TextGray, fontSize = 14.sp)
                        Text(formatINR(viewModel.totalMonthExpense), color = ExpenseRed, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Category Legend
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(viewModel.categoryTotals.size) { index ->
                        val item = viewModel.categoryTotals[index]
                        val color = ChartColors[index % ChartColors.size]
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Card(modifier = Modifier.size(12.dp), shape = RoundedCornerShape(6.dp), colors = CardDefaults.cardColors(containerColor = color)) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item.label, color = TextWhite, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                // Empty State
                Box(modifier = Modifier.height(220.dp), contentAlignment = Alignment.Center) {
                    Text("No expenses recorded for this month.", color = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = GlassBorder)
            Spacer(modifier = Modifier.height(16.dp))

            // 4. Transaction List
            Text("Expense History", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.monthlyTransactions) { txn ->
                    TransactionItem(txn = txn) // REUSING OUR COMPOSABLE!
                }
            }
        }
    }
}

@Composable
fun DonutChart(categoryTotals: List<CategoryTotal>) {
    Canvas(modifier = Modifier.size(220.dp)) {
        var startAngle = -90f // Start drawing from the top (12 o'clock)
        val strokeWidth = 40.dp.toPx()

        categoryTotals.forEachIndexed { index, category ->
            val sweepAngle = category.percentage * 360f
            val color = ChartColors[index % ChartColors.size]

            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false, // false creates a donut, true creates a pie
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                size = Size(size.width, size.height),
                topLeft = Offset(0f, 0f)
            )
            startAngle += sweepAngle // Move starting point for the next slice
        }
    }
}