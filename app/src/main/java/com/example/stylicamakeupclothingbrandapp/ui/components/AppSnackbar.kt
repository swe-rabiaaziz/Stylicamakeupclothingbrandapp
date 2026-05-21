package com.example.stylicamakeupclothingbrandapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import kotlinx.coroutines.delay

@Composable
fun AppSnackbar(
    message: String,
    onDismiss: () -> Unit
) {
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(message) {
        alpha.animateTo(1f, animationSpec = tween(300))
        delay(2000)
        alpha.animateTo(0f, animationSpec = tween(300))
        onDismiss()
    }

    Popup(alignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha.value),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 30.dp)
                    .background(
                        Color.Black.copy(alpha = 0.68f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = message,
                    color = Color.White,
                    fontSize = 14.sp,
                    textDecoration = TextDecoration.None
                )
            }
        }
    }
}

@Composable
fun rememberSnackbarState(): SnackbarState {
    return remember { SnackbarState() }
}

class SnackbarState {
    var message by mutableStateOf("")
    var isVisible by mutableStateOf(false)

    fun show(msg: String) {
        message = msg
        isVisible = true
    }

    fun dismiss() {
        isVisible = false
        message = ""
    }
}