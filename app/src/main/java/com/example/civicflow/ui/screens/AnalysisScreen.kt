package com.example.civicflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.civicflow.data.model.SampleComplaints
import com.example.civicflow.navigation.Screen
import com.example.civicflow.ui.components.PriorityBadge
import com.example.civicflow.ui.theme.*
import com.example.civicflow.viewmodel.ComplaintViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(complaintId: String, navController: NavController, viewModel: ComplaintViewModel) {
    val complaints by viewModel.complaints.collectAsState()
    val complaint = complaints.find { it.id == complaintId } ?: SampleComplaints.list.first()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Triage & Cloud Routing", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(Screen.Home.route) { popUpTo(Screen.Home.route) { inclusive = true } } }) {
                        Icon(Icons.Default.Home, contentDescription = "Home")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyP,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BlueSurface)
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Success Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(GreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(34.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Grievance Successfully Registered!", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = NavyP)
                    Text("Token ID: ${complaint.id}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextSecondary)
                }
            }

            // Triage Details
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Automated Department Routing", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = NavyP)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Category", color = TextSecondary, fontSize = 13.sp)
                        Text(complaint.category, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Department", color = TextSecondary, fontSize = 13.sp)
                        Text(complaint.department, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = NavyP)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Priority Level", color = TextSecondary, fontSize = 13.sp)
                        PriorityBadge(priority = complaint.priority)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("AI Confidence", color = TextSecondary, fontSize = 13.sp)
                        Text("${complaint.aiConfidence}% (Auto-Routed)", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    if (complaint.isDuplicate) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(AmberLight)
                                .padding(10.dp)
                        ) {
                            Text(
                                "Duplicate Cluster: Clustered under incident ${complaint.masterIncidentId ?: "UTR-8492"}",
                                color = WarningAmber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { navController.navigate(Screen.Track.createRoute(complaint.id)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyP),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.TrackChanges, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Track Real-time Resolution", fontWeight = FontWeight.Bold)
            }
        }
    }
}