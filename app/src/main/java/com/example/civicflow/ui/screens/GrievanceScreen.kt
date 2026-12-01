package com.example.civicflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.civicflow.navigation.Screen
import com.example.civicflow.ui.components.ComplaintCard
import com.example.civicflow.ui.theme.*
import com.example.civicflow.viewmodel.ComplaintViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrievanceScreen(navController: NavController, viewModel: ComplaintViewModel) {
    val complaints by viewModel.complaints.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Citizen Grievances Directory", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyP,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BlueSurface)
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(complaints) { complaint ->
                ComplaintCard(
                    complaint = complaint,
                    onClick = { navController.navigate(Screen.Track.createRoute(complaint.id)) }
                )
            }
        }
    }
}