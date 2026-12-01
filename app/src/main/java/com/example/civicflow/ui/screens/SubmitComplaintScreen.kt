package com.example.civicflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.civicflow.navigation.Screen
import com.example.civicflow.ui.theme.*
import com.example.civicflow.viewmodel.ComplaintViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitComplaintScreen(navController: NavController, viewModel: ComplaintViewModel) {
    var text by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Barabanki") }
    var locality by remember { mutableStateOf("") }
    val submissionState by viewModel.submissionState.collectAsState()

    val upDistricts = listOf("Barabanki", "Lucknow", "Ayodhya", "Sitapur", "Rae Bareli", "Unnao")
    var expandedDistrict by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Grievance Registration", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Grievance Description",
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        placeholder = { Text("Describe the issue in detail (e.g. Broken transformer, dirty water, damaged road)...") },
                        shape = RoundedCornerShape(8.dp)
                    )

                    Text(
                        text = "District (UP)",
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    ExposedDropdownMenuBox(
                        expanded = expandedDistrict,
                        onExpandedChange = { expandedDistrict = it }
                    ) {
                        OutlinedTextField(
                            value = district,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDistrict) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedDistrict,
                            onDismissRequest = { expandedDistrict = false }
                        ) {
                            upDistricts.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        district = item
                                        expandedDistrict = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Locality / Village / Landmark",
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    OutlinedTextField(
                        value = locality,
                        onValueChange = { locality = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. Near Primary School, Main Chowk") },
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        viewModel.submitComplaint(
                            text = text,
                            district = district,
                            locality = locality.ifBlank { "Central Area" },
                            onSuccess = { complaint ->
                                navController.navigate(Screen.Analysis.createRoute(complaint.id)) {
                                    popUpTo(Screen.Home.route)
                                }
                            }
                        )
                    }
                },
                enabled = text.isNotBlank() && !submissionState.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyP)
            ) {
                if (submissionState.isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving to Cloud Firestore...")
                } else {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Grievance", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}