package com.example.civicflow.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.civicflow.navigation.Screen
import com.example.civicflow.ui.components.AudioWaveformVisualization
import com.example.civicflow.ui.components.ComplaintCard
import com.example.civicflow.ui.theme.*
import com.example.civicflow.viewmodel.ComplaintViewModel

@Composable
fun HomeScreen(navController: NavController, viewModel: ComplaintViewModel) {
    val context = LocalContext.current
    val complaints by viewModel.complaints.collectAsState()
    val voiceState by viewModel.voiceState.collectAsState()
    val submissionState by viewModel.submissionState.collectAsState()

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (isGranted) viewModel.startListening()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BlueSurface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Civic Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyP),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UP CM HELPLINE 1076",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlueLight,
                            letterSpacing = 1.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen)
                            )
                            Text(
                                text = "Firestore Live",
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "अपनी समस्या बोलकर दर्ज करें",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Speak in Hindi, Awadhi, Bhojpuri or English. AI will route it directly to the responsible division.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Voice Intake Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (voiceState.isRecording) "सुन रहे हैं... (Listening...)" else "Tap to Speak Grievance",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (voiceState.isRecording) CriticalRed else NavyP
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Microphone Button
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(if (voiceState.isRecording) RedLight else BlueLight)
                            .border(
                                2.dp,
                                if (voiceState.isRecording) CriticalRed else BlueMedium,
                                CircleShape
                            )
                            .clickable {
                                if (voiceState.isRecording) {
                                    viewModel.stopListening()
                                } else {
                                    if (hasAudioPermission) {
                                        viewModel.startListening()
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (voiceState.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = "Voice Input",
                            tint = if (voiceState.isRecording) CriticalRed else NavyP,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Waveform Animation
                    AudioWaveformVisualization(
                        isRecording = voiceState.isRecording,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    // Spoken transcript preview with direct Firestore submit
                    if (voiceState.spokenText.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BlueSurface)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "“${voiceState.spokenText}”",
                                fontSize = 14.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                viewModel.submitComplaint(
                                    text = voiceState.spokenText,
                                    onSuccess = { complaint ->
                                        navController.navigate(Screen.Analysis.createRoute(complaint.id))
                                    }
                                )
                            },
                            enabled = !submissionState.isSubmitting,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyP)
                        ) {
                            if (submissionState.isSubmitting) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Routing via Firestore...")
                            } else {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Submit Grievance to Cloud")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { navController.navigate(Screen.Submit.route) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Type Grievance Instead")
                    }
                }
            }
        }

        // Section Title: Live Grievances
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Grievances (${complaints.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Real-time Sync",
                    fontSize = 12.sp,
                    color = SuccessGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Real-time Complaint Cards
        items(complaints.take(5)) { complaint ->
            ComplaintCard(
                complaint = complaint,
                onClick = { navController.navigate(Screen.Track.createRoute(complaint.id)) }
            )
        }
    }
}