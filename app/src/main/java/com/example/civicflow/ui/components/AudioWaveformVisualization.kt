package com.example.civicflow.ui.components


import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.civicflow.ui.theme.BlueMedium

@Composable
fun AudioWaveformVisualization(
    isRecording: Boolean,
    modifier: Modifier = Modifier, //Allows parent UI to customize the component
    barCount: Int = 18,
    activeColor: Color = BlueMedium,
    inactiveColor: Color = Color.LightGray.copy(alpha = 0.5f)
) {
    val transition = rememberInfiniteTransition(label = "waveform_anim")
    //rememberInfiniteTransition() → Creates an animation that repeats continuously.

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
        //fillMaxWidth() → Uses the available width.
        //height(48.dp) → Sets height to 48 density-independent pixels.
        //SpaceEvenly → Distributes bars evenly.
        //CenterVertically → Aligns bars vertically in the centre.
    ) {
        for (i in 0 until barCount) {
            val animDuration = 400 + (i * 45) % 350 //Calculates a different animation duration for each bar.
            //This makes the bars move at different speeds instead of looking identical.

            val barHeightFraction by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = if (isRecording) 0.95f else 0.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),// control animation duration
                    repeatMode = RepeatMode.Reverse // moves up and down repeatedly
                ),
                label = "bar_$i"
            )

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight(if (isRecording) barHeightFraction else 0.2f)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isRecording) activeColor else inactiveColor)
            )
        }
    }
}