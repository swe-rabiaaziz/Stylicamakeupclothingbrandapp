package com.example.stylicamakeupclothingbrandapp.ui.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.navigation.Routes
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.theme.AppBlack
import com.example.stylicamakeupclothingbrandapp.ui.theme.YellowAccent
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val scale = remember { Animatable(0.85f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(durationMillis = 1200))
        scale.animateTo(1.05f, animationSpec = tween(durationMillis = 1200))
        scale.animateTo(1.0f, animationSpec = tween(durationMillis = 700))

        delay(1400)

        navController.navigate(Routes.LOGIN) {
            popUpTo(Routes.SPLASH) { inclusive = true }
        }
    }

    AppBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Logo",
                    tint = AppBlack,
                    modifier = Modifier
                        .size(140.dp)
                        .scale(scale.value)
                        .alpha(alpha.value)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Stylica",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppBlack,
                    modifier = Modifier.alpha(alpha.value)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Makeup + Clothing Brand",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppBlack.copy(alpha = 0.75f),
                    modifier = Modifier.alpha(alpha.value)
                )

                Spacer(modifier = Modifier.height(28.dp))

                CircularProgressIndicator(
                    color = YellowAccent,
                    modifier = Modifier.size(34.dp),
                    strokeWidth = 3.dp
                )
            }
        }
    }
}