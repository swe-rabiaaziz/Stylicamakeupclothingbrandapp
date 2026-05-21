package com.example.stylicamakeupclothingbrandapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.stylicamakeupclothingbrandapp.ui.theme.AppBlack
import com.example.stylicamakeupclothingbrandapp.ui.theme.AppWhite
import com.example.stylicamakeupclothingbrandapp.ui.theme.BackgroundBrown
import com.example.stylicamakeupclothingbrandapp.ui.theme.YellowAccent

@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    val config = LocalConfiguration.current
    val sw = config.screenWidthDp.dp
    val sh = config.screenHeightDp.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        BackgroundBrown.copy(alpha = 0.98f),
                        BackgroundBrown.copy(alpha = 0.95f),
                        BackgroundBrown.copy(alpha = 0.92f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
    ) {
        DecorCircle(160.dp, YellowAccent.copy(0.12f), Modifier.offset((-60).dp, (-60).dp))
        DecorCircle(100.dp, AppWhite.copy(0.08f), Modifier.offset(sw - 110.dp, 30.dp))
        DecorCircle(90.dp, AppBlack.copy(0.06f), Modifier.offset(40.dp, sh - 170.dp))
        DecorCircle(190.dp, AppBlack.copy(0.05f), Modifier.offset(sw - 130.dp, sh - 130.dp))
        DecorCircle(110.dp, YellowAccent.copy(0.09f), Modifier.offset((-40).dp, sh * 0.4f))
        DecorCircle(60.dp, AppWhite.copy(0.07f), Modifier.offset(sw - 120.dp, sh - 220.dp))
        DecorCircle(220.dp, YellowAccent.copy(0.04f), Modifier.offset(sw * 0.25f, sh * 0.35f))
        DecorCircle(8.dp, AppWhite.copy(0.1f), Modifier.offset(sw - 108.dp, 100.dp))
        DecorCircle(6.dp, YellowAccent.copy(0.08f), Modifier.offset(100.dp, sh - 240.dp))

        DecorSquare(170.dp, AppBlack.copy(0.07f), 28.6f, Modifier.offset(sw - 110.dp, sh * 0.2f))
        DecorSquare(65.dp, AppWhite.copy(0.1f), (-11.5f), Modifier.offset(15.dp, sh - 105.dp))
        DecorSquare(50.dp, AppWhite.copy(0.06f), 22.9f, Modifier.offset(50.dp, 120.dp))

        DecorLine(180.dp, 18.dp, YellowAccent.copy(0.13f), 45.8f, Modifier.offset(sw - 220.dp, 10.dp))
        DecorLine(160.dp, 14.dp, AppBlack.copy(0.08f), (-34.4f), Modifier.offset((-30).dp, sh * 0.55f))
        DecorLine(140.dp, 15.dp, AppWhite.copy(0.1f), 51.6f, Modifier.offset(sw - 150.dp, sh - 120.dp))

        content()
    }
}

@Composable
private fun DecorCircle(size: Dp, color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(size).clip(CircleShape).background(color))
}

@Composable
private fun DecorSquare(size: Dp, color: Color, angle: Float, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(size).rotate(angle).clip(RoundedCornerShape(20.dp)).background(color))
}

@Composable
private fun DecorLine(width: Dp, height: Dp, color: Color, angle: Float, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(width, height).rotate(angle).clip(RoundedCornerShape(10.dp)).background(color))
}