package com.example.myani.ui.animeitems

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedStatusDot(
    dotSize: Dp = 12.dp,
    rippleSize: Dp = 20.dp,
    containerSize: Dp = 48.dp,
    dotColor: Color = Color.Green,
    animationDuration: Int = 3000
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ripple animation")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = animationDuration, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(containerSize)
    ) {
        // Static dot
        Box(
            modifier = Modifier
                .size(dotSize)
                .background(dotColor, CircleShape)
        )
        // Animated ripple
        Box(
            modifier = Modifier
                .size(rippleSize)
                .scale(scale)
                .alpha(1 - scale / 2) // Adjusted alpha calculation
                .background(dotColor, CircleShape)
        )
    }
}