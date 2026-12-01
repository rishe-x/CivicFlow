package com.example.civicflow.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Grievances : Screen("grievances", "Grievances", Icons.Default.Assignment)
    object Track : Screen("track/{complaintId}", "Track", Icons.Default.TrackChanges) {
        fun createRoute(complaintId: String) = "track/$complaintId"
    }
    object Help : Screen("help", "1076 Help", Icons.Default.HeadsetMic)
    object Submit : Screen("submit", "New Complaint", Icons.Default.Assignment)
    object Analysis : Screen("analysis/{complaintId}", "AI Triage", Icons.Default.Assignment) {
        fun createRoute(complaintId: String) = "analysis/$complaintId"
    }
}

val bottomNavItems = listOf(Screen.Home, Screen.Grievances, Screen.Help)