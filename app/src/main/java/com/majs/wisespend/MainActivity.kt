package com.majs.wisespend // 👉 ENSURE THIS MATCHES YOUR ACTUAL PACKAGE NAME!

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.majs.wisespend.ui.theme.AmberAccent
import com.majs.wisespend.ui.theme.NavyBackground
import com.majs.wisespend.ui.theme.TextGray
import com.majs.wisespend.ui.theme.WiseSpendTheme

class MainActivity : ComponentActivity() {

    // 1. Initialize all ViewModels (The "Brains" of the app)
    private val authViewModel = AuthViewModel()
    private val dashboardViewModel = DashboardViewModel()
    private val insightsViewModel = InsightsViewModel()

    // 👉 Replace this with your actual Google Web Client ID
    private val webClientId = "YOUR_CLIENT_ID_IS_HERE.apps.googleusercontent.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 2. Enable modern transparent status bar (Android 15 standard)
        enableEdgeToEdge()

        setContent {
            WiseSpendTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    WiseSpendApp(
                        authViewModel = authViewModel,
                        dashboardViewModel = dashboardViewModel,
                        insightsViewModel = insightsViewModel,
                        webClientId = webClientId
                    )
                }
            }
        }
    }
}

@Composable
fun WiseSpendApp(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    insightsViewModel: InsightsViewModel,
    webClientId: String
) {
    val navController = rememberNavController()

    // 3. Centralized Navigation Tracker
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Only show the bottom bar on the main hub screens
    val showBottomBar = currentRoute in listOf("dashboard", "insights", "debts")

    // 4. The Master Scaffold
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = NavyBackground,
                    contentColor = AmberAccent
                ) {
                    // HOME TAB
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected = currentRoute == "dashboard",
                        onClick = {
                            if (currentRoute != "dashboard") {
                                navController.navigate("dashboard") {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NavyBackground, selectedTextColor = AmberAccent, indicatorColor = AmberAccent, unselectedIconColor = TextGray, unselectedTextColor = TextGray
                        )
                    )

                    // INSIGHTS TAB
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.PieChart, contentDescription = "Insights") },
                        label = { Text("Insights") },
                        selected = currentRoute == "insights",
                        onClick = {
                            if (currentRoute != "insights") {
                                navController.navigate("insights") {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NavyBackground, selectedTextColor = AmberAccent, indicatorColor = AmberAccent, unselectedIconColor = TextGray, unselectedTextColor = TextGray
                        )
                    )

                    // DEBTS TAB (Coming Soon)
                    NavigationBarItem(
                        icon = { Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = "Debts") },
                        label = { Text("Debts") },
                        selected = currentRoute == "debts",
                        onClick = { /* Coming soon */ },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NavyBackground, selectedTextColor = AmberAccent, indicatorColor = AmberAccent, unselectedIconColor = TextGray, unselectedTextColor = TextGray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        // 5. The Router (Nested inside the Scaffold padding)
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {

            // ROUTE: LOGIN
            composable("login") {
                AuthScreen(
                    viewModel = authViewModel,
                    webClientId = webClientId,
                    onSignInSuccess = { _ -> // Suppressed the unused user warning
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            // ROUTE: DASHBOARD
            composable("dashboard") {
                val authState = authViewModel.authState
                if (authState is AuthState.Authenticated) {
                    DashboardScreen(
                        user = authState.user,
                        viewModel = dashboardViewModel,
                        onSignOutRequest = {
                            authViewModel.signOut()
                            navController.navigate("login") {
                                popUpTo(0) // Completely clears backstack on sign out
                            }
                        },
                        onNavigateToAddTransaction = {
                            navController.navigate("add_transaction")
                        }
                    )
                } else {
                    navController.navigate("login")
                }
            }

            // ROUTE: INSIGHTS
            composable("insights") {
                val authState = authViewModel.authState
                if (authState is AuthState.Authenticated) {
                    InsightsScreen(
                        user = authState.user,
                        viewModel = insightsViewModel
                    )
                } else {
                    navController.navigate("login")
                }
            }

            // ROUTE: ADD TRANSACTION
            composable("add_transaction") {
                val authState = authViewModel.authState
                if (authState is AuthState.Authenticated) {
                    AddTransactionScreen(
                        user = authState.user,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                } else {
                    navController.navigate("login")
                }
            }
        }
    }
}