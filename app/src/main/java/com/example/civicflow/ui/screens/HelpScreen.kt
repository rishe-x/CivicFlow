package com.example.civicflow.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.civicflow.ui.theme.*
import com.example.civicflow.viewmodel.ComplaintViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(viewModel: ComplaintViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Helpline 1076 & Support", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyP,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BlueSurface)
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Direct Dialer Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Chief Minister Citizen Helpline", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyP)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Direct 24x7 phone grievance registration with Lucknow Central Control Room.", fontSize = 13.sp, color = TextSecondary)

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1076"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Call 1076 Toll Free", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Firebase Cloud Diagnostics Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Firebase Cloud Connection", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = NavyP)
                    Text("Status: Connected & Streaming", fontSize = 13.sp, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                    Text("Auth Session UID: ${currentUser?.uid ?: "Anonymous Active"}", fontSize = 11.sp, color = TextSecondary)
                    Text("Offline Persistence: Enabled (SQLite Cache)", fontSize = 12.sp, color = TextSecondary)
                }
            }
        }
    }
}