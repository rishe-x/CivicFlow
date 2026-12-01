package com.example.civicflow.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Engineering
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
import com.example.civicflow.data.model.ComplaintStatus
import com.example.civicflow.data.model.SampleComplaints
import com.example.civicflow.navigation.Screen
import com.example.civicflow.ui.components.PriorityBadge
import com.example.civicflow.ui.theme.*
import com.example.civicflow.viewmodel.ComplaintViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(complaintId: String, navController: NavController, viewModel: ComplaintViewModel) {
    val complaints by viewModel.complaints.collectAsState()
    val complaint = complaints.find { it.id == complaintId } ?: complaints.firstOrNull() ?: SampleComplaints.list.first()

    val timelineStages = listOf(
        "Complaint Submitted" to "Received via AI Voice Intake",
        "AI Analysis Completed" to "Categorized as ${complaint.category} (${complaint.aiConfidence}% confidence)",
        "Department Recommended" to complaint.department,
        "Department Assigned" to "Dispatched to Divisional Office",
        "Officer Acknowledged" to (complaint.assignedOfficer ?: "Pending field officer"),
        "Action Initiated" to "Lineman/Inspection Team En Route",
        "Resolution Completed" to "Resolved & Verified on Field"
    )

    val currentStageIndex = when (complaint.status) {
        ComplaintStatus.SUBMITTED -> 0
        ComplaintStatus.AI_ANALYZED -> 1
        ComplaintStatus.DEPARTMENT_ASSIGNED -> 3
        ComplaintStatus.DISPATCHED -> 4
        ComplaintStatus.IN_PROGRESS -> 5
        ComplaintStatus.RESOLVED -> 6
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Grievance Tracking: ${complaint.id}", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(complaint.id, fontWeight = FontWeight.Bold, color = NavyP, fontSize = 16.sp)
                        PriorityBadge(priority = complaint.priority)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(complaint.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(complaint.location, fontSize = 13.sp, color = TextSecondary)

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = BorderColor)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("SLA Remaining:", fontSize = 12.sp, color = TextSecondary)
                        Text(complaint.slaRemaining, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WarningAmber)
                    }
                }
            }

            // Timeline Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Live Resolution Lifecycle", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = NavyP)
                    Spacer(modifier = Modifier.height(16.dp))

                    timelineStages.forEachIndexed { index, (stageTitle, stageSubtitle) ->
                        val isDone = index <= currentStageIndex
                        val isCurrent = index == currentStageIndex

                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Timeline Icon & Line
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (isDone) NavyP else Color.LightGray.copy(alpha = 0.4f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }

                                if (index < timelineStages.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(34.dp)
                                            .background(if (index < currentStageIndex) NavyP else BorderColor)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = stageTitle,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = if (isCurrent) NavyP else if (isDone) TextPrimary else TextSecondary
                                )
                                Text(
                                    text = stageSubtitle,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }
                    }
                }
            }

            // Officer Simulation Control (Simulates Field Lineman updating status in Firestore)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = BlueLight.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Officer Simulation Controls (Updates Cloud Firestore)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyD
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.updateComplaintStatus(complaint.id, ComplaintStatus.DISPATCHED) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BlueMedium)
                        ) {
                            Text("Dispatch", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { viewModel.updateComplaintStatus(complaint.id, ComplaintStatus.RESOLVED) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Text("Resolve", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}