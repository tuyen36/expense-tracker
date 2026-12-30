package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.expensetracker.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExpenseTheme {
                val nav = rememberNavController()
                val vm: ExpenseViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

                val current by nav.currentBackStackEntryAsState()
                val route = current?.destination?.route

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = route == "home",
                                onClick = { nav.navigate("home") { launchSingleTop = true; popUpTo("home") { inclusive = true } } },
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text("Tổng quan") }
                            )
                            NavigationBarItem(
                                selected = route == "stats",
                                onClick = { nav.navigate("stats") { launchSingleTop = true } },
                                icon = { Icon(Icons.Default.BarChart, null) },
                                label = { Text("Thống kê") }
                            )
                            NavigationBarItem(
                                selected = route == "budget",
                                onClick = { nav.navigate("budget") { launchSingleTop = true } },
                                icon = { Icon(Icons.Default.Savings, null) },
                                label = { Text("Ngân sách") }
                            )
                            NavigationBarItem(
                                selected = route == "goals",
                                onClick = { nav.navigate("goals") { launchSingleTop = true } },
                                icon = { Icon(Icons.Default.Flag, null) },
                                label = { Text("Mục tiêu") }
                            )
                        }
                    },
                    floatingActionButton = {
                        if (route == "home" || route == "stats") {
                            FloatingActionButton(
                                onClick = { nav.navigate("add") { launchSingleTop = true } },
                                containerColor = MaterialTheme.colorScheme.primary
                            ) {
                                Icon(Icons.Default.Add, null)
                            }
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = nav,
                        startDestination = "home",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("home") { HomeScreen(vm, onOpenRecurring = { nav.navigate("recurring") { launchSingleTop = true } }) }
                        composable("stats") { StatsScreen(vm) }
                        composable("budget") { BudgetScreen(vm) }
                        composable("goals") { GoalsScreen(vm) }
                        composable("add") { AddTransactionScreen(vm) { nav.popBackStack() } }
                        composable("recurring") { RecurringScreen(vm) { nav.popBackStack() } }
                    }
                }
            }
        }
    }
}
