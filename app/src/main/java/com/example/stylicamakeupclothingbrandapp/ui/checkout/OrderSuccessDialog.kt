package com.example.stylicamakeupclothingbrandapp.ui.checkout

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

@Composable
fun OrderSuccessDialog(
    total: Double,
    itemCount: Int,
    onContinue: () -> Unit,
    onTrackOrder: (String) -> Unit
) {
    val orderId = remember {
        System.currentTimeMillis().toString().takeLast(6)
    }

    val checkScale = remember { Animatable(0f) }
    val glowAnim = rememberInfiniteTransition(label = "glow")
    val glowValue by glowAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(900), RepeatMode.Reverse
        ),
        label = "glowVal"
    )

    val clipboard = LocalClipboardManager.current

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(200)
        checkScale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy))
    }

    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = AppWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Animated check
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        YellowAccent.copy(alpha = 0.3f * glowValue),
                                        Color.Transparent
                                    )
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(YellowAccent, CircleShape)
                            .graphicsLayer { scaleX = checkScale.value; scaleY = checkScale.value },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Check, null, tint = AppBlack, modifier = Modifier.size(40.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "Order Placed Successfully!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = AppBlack,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Copyable order ID
                Box(
                    modifier = Modifier
                        .background(YellowAccent.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(orderId))
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Order #$orderId", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AppBlack)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.ContentCopy, null, tint = AppBlack, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Thank you for your purchase of $itemCount ${if (itemCount == 1) "item" else "items"} worth \$${String.format("%.2f", total)}",
                    fontSize = 16.sp,
                    color = AppBlack.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "You will receive a confirmation email shortly.",
                    fontSize = 14.sp,
                    color = AppBlack.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { onTrackOrder(orderId) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, YellowAccent)
                    ) {
                        Text("Track Order", color = YellowAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = onContinue,
                        modifier = Modifier.weight(2f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)
                    ) {
                        Text("Continue Shopping", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}