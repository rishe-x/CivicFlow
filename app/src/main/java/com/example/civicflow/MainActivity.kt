package com.example.civicflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.civicflow.navigation.Screen
import com.example.civicflow.navigation.bottomNavItems
import com.example.civicflow.ui.screens.*
import com.example.civicflow.ui.theme.NavyP
import com.example.civicflow.ui.theme.SutraTheme
import com.example.civicflow.viewmodel.ComplaintViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ComplaintViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SutraTheme {
                MainAppScaffold(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppScaffold(viewModel: ComplaintViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = NavyP) {
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NavyP,
                            selectedTextColor = androidx.compose.ui.graphics.Color.White,
                            unselectedIconColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                            indicatorColor = androidx.compose.ui.graphics.Color.White
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(navController = navController, viewModel = viewModel)
            }
            composable(Screen.Grievances.route) {
                GrievanceScreen(navController = navController, viewModel = viewModel)
            }
            composable(Screen.Help.route) {
                HelpScreen(viewModel = viewModel)
            }
            composable(Screen.Submit.route) {
                SubmitComplaintScreen(navController = navController, viewModel = viewModel)
            }
            composable(
                route = Screen.Track.route,
                arguments = listOf(navArgument("complaintId") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("complaintId") ?: ""
                TrackingScreen(complaintId = id, navController = navController, viewModel = viewModel)
            }
            composable(
                route = Screen.Analysis.route,
                arguments = listOf(navArgument("complaintId") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("complaintId") ?: ""
                AnalysisScreen(complaintId = id, navController = navController, viewModel = viewModel)
            }
        }
    }
}