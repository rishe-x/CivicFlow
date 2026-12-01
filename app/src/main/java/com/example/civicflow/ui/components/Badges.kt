package com.example.civicflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.civicflow.data.model.ComplaintPriority
import com.example.civicflow.data.model.ComplaintStatus
import com.example.civicflow.ui.theme.*

//marks a func that creates UI
@Composable
//PriorityBadge – Shows complaint priority with different colours.
//priority-> receives the priority and Modifier allows the parent screen to customize its appearance
//Modifier = Modifier → Uses the default modifier if none is provided.
fun PriorityBadge(priority: ComplaintPriority, modifier: Modifier = Modifier) {

    val (bgColor, textColor, borderColor) = when (priority) { // when is similar to switch in c++

        ComplaintPriority.CRITICAL -> Triple(RedLight, CriticalRed, CriticalRed.copy(alpha = 0.4f)) // triple stores three values together
        ComplaintPriority.HIGH -> Triple(AmberLight, WarningAmber, WarningAmber.copy(alpha = 0.4f)) //copy(alpha = 0.4f) → Creates a colour with 40% opacity.
        ComplaintPriority.MEDIUM -> Triple(BlueLight, NavyP, NavyP.copy(alpha = 0.3f))
        ComplaintPriority.ROUTINE -> Triple(Color(0xFFF1F5F9), TextSecondary, BorderColor)
    }
//
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp)) // makes corner rounded
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = priority.label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
//StatusBadge – Shows complaint status with different colours.
fun StatusBadge(status: ComplaintStatus, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (status) {
        ComplaintStatus.RESOLVED -> Pair(GreenLight, SuccessGreen)
        ComplaintStatus.DISPATCHED, ComplaintStatus.IN_PROGRESS -> Pair(BlueLight, BlueMedium)

        else -> Pair(Color(0xFFF1F5F9), TextSecondary)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = status.label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}