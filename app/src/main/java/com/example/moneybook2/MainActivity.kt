package com.example.moneybook2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.moneybook2.ui.AddScreen
import com.example.moneybook2.ui.CategoryStatsScreen
import com.example.moneybook2.ui.HomeScreen
import com.example.moneybook2.ui.MonthlyStatsScreen
import com.example.moneybook2.viewmodel.MoneyViewModel
import com.example.moneybook2.ui.FixedExpenseScreen
import com.example.moneybook2.ui.EditFixedExpenseScreen
import com.example.moneybook2.ui.EditTransactionScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val nav = rememberNavController()
            val vm: MoneyViewModel = viewModel()

            NavHost(navController = nav, startDestination = "home") {
                composable("home") {
                    HomeScreen(
                        viewModel = vm,
                        onAddClick = { nav.navigate("add") },
                        onStatsClick = { nav.navigate("monthlyStats") },
                        onFixedClick = { nav.navigate("fixedExpense") },
                        onEditClick = { transaction ->
                            nav.navigate("editTx/${transaction.id}")
                        }
                    )
                }
                composable(
                    "editTx/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getLong("id") ?: -1L
                    EditTransactionScreen(
                        viewModel = vm,
                        transactionId = id,
                        onBack = { nav.popBackStack() }
                    )
                }
                composable("fixedExpense") {
                    FixedExpenseScreen(
                        viewModel = vm,
                        onBack = { nav.popBackStack() },
                        onEditClick = { transaction ->
                            nav.navigate("editFixed/${transaction.id}")
                        }
                    )
                }
                composable(
                    "editFixed/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getLong("id") ?: -1L
                    EditFixedExpenseScreen(
                        viewModel = vm,
                        transactionId = id,     // ★ id로 전달
                        onBack = { nav.popBackStack() }
                    )
                }
                composable("add") {
                    AddScreen(viewModel = vm, onBack = { nav.popBackStack() })
                }
                composable("monthlyStats") {
                    MonthlyStatsScreen(
                        viewModel = vm,
                        onBack = { nav.popBackStack() },
                        onMonthClick = { month ->
                            nav.navigate("categoryStats/$month")
                        }
                    )
                }
                composable(
                    "categoryStats/{month}",
                    arguments = listOf(navArgument("month") { type = NavType.StringType })
                ) { backStackEntry ->
                    val month = backStackEntry.arguments?.getString("month") ?: ""
                    CategoryStatsScreen(
                        viewModel = vm,
                        month = month,
                        onBack = { nav.popBackStack() }
                    )
                }
            }
        }
    }
}