package com.example.app1.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onAnimationFinished: () -> Unit) {
    val scale = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(key1 = true) {
        // Animate scale and rotation together
        scale.animateTo(
            targetValue = 3.0f,
            animationSpec = tween(durationMillis = 1500)
        )
        rotation.animateTo(
            targetValue = 360f,
            animationSpec = tween(durationMillis = 1200)
        )
        delay(500)
        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF9C4)), // Cheesy background color
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "🧀",
            fontSize = 60.sp,
            modifier = Modifier
                .scale(scale.value)
                .rotate(rotation.value)
        )
    }
}
