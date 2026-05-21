package com.example.stylicamakeupclothingbrandapp.ui.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.stylicamakeupclothingbrandapp.ui.theme.AppBlack
import com.example.stylicamakeupclothingbrandapp.ui.theme.AppWhite
import com.example.stylicamakeupclothingbrandapp.ui.theme.YellowAccent
import kotlin.math.cos
import kotlin.math.sin

private data class Ball(val color: Color, val size: Dp, val dx: Dp, val dy: Dp)

@Composable
fun AnimatedBackground() {
    val sw = LocalConfiguration.current.screenWidthDp.dp
    val sh = LocalConfiguration.current.screenHeightDp.dp

    val balls = remember {
        listOf(
            Ball(AppBlack.copy(alpha = 0.6f), 80.dp, 40.dp, 100.dp),
            Ball(AppWhite.copy(alpha = 0.6f), 90.dp, 230.dp, 200.dp),
            Ball(AppBlack.copy(alpha = 0.6f), 65.dp, 260.dp, 400.dp),
            Ball(YellowAccent.copy(alpha = 0.6f), 80.dp, 20.dp, 300.dp),
            Ball(AppWhite.copy(alpha = 0.6f), 55.dp, 150.dp, 500.dp),
            Ball(AppWhite.copy(alpha = 0.6f), 70.dp, 300.dp, 250.dp),
            Ball(YellowAccent.copy(alpha = 0.6f), 75.dp, 120.dp, 150.dp),
            Ball(YellowAccent.copy(alpha = 0.6f), 100.dp, 100.dp, 450.dp),
        )
    }

    val moveAnim = rememberInfiniteTransition(label = "move")
    val moveValue by moveAnim.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "moveVal"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        balls.forEachIndexed { _, ball ->
            val dx = ball.dx + (sin((moveValue + ball.dy.value).toDouble()) * 25).dp
            val dy = ball.dy + (cos((moveValue + ball.dx.value).toDouble()) * 35).dp

            Box(
                modifier = Modifier
                    .offset(dx, dy)
                    .size(ball.size)
                    .clip(CircleShape)
                    .shadow(
                        elevation = 0.dp,
                        shape = CircleShape,
                        ambientColor = ball.color.copy(alpha = 0.15f)
                    )
                    .background(ball.color)
            )
        }
    }
}