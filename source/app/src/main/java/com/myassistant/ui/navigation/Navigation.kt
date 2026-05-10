package com.myassistant.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "首页", Icons.Default.Home)
    data object Company : Screen("company", "客户", Icons.Default.Person)
    data object Todo : Screen("todo", "待办", Icons.Default.List)
    data object Project : Screen("project", "项目", Icons.Default.Build)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Company,
    Screen.Todo,
    Screen.Project
)

import com.myassistant.ui.dashboard.DashboardScreen
import com.myassistant.ui.navigation.Screen
import com.myassistant.ui.navigation.bottomNavItems
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToTodo = { navController.navigate(Screen.Todo.route) },
                    onNavigateToProject = { navController.navigate(Screen.Project.route) },
                    onNavigateToCompany = { navController.navigate(Screen.Company.route) }
                )
            }
            composable(Screen.Company.route) {
                Text("客户管理 - 待实现")
            }
            composable(Screen.Todo.route) {
                Text("待办事项 - 待实现")
            }
            composable(Screen.Project.route) {
                Text("项目管理 - 待实现")
            }
        }
    }
}
