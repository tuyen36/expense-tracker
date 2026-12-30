package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            val current by nav.currentBackStackEntryAsState()
                            val route = current?.destination?.route
                            NavigationBarItem(
                                selected = route == "home",
                                onClick = { nav.navigate("home") { launchSingleTop = true } },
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
                                selected = route == "add",
                                onClick = { nav.navigate("add") { launchSingleTop = true } },
                                icon = { Icon(Icons.Default.Add, null) },
                                label = { Text("Thêm") }
                            )
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = nav,
                        startDestination = "home",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("home") { HomeScreen(vm) }
                        composable("stats") { StatsScreen(vm) }
                        composable("add") { AddTransactionScreen(vm) { nav.popBackStack() } }
                    }
                }
            }
        }
    }
}
