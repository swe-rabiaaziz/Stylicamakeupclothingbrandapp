package com.example.stylicamakeupclothingbrandapp.ui.track

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// Reusable section card
@Composable
fun TrackingCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = YellowAccent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppBlack)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

// Order info row
@Composable
fun InfoRow(
    label: String,
    value: String,
    isCopiable: Boolean = false,
    onCopy: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp, color = AppBlack.copy(alpha = 0.7f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppBlack)
            if (isCopiable) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    Icons.Default.ContentCopy,
                    null,
                    tint = YellowAccent,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onCopy?.invoke() }
                )
            }
        }
    }
}

// Tracking steps
@Composable
fun TrackingProgressCard(currentStep: Int, orderData: OrderTrackingData) {
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progressAnim.animateTo(1f, animationSpec = tween(1200, easing = EaseInOut))
    }

    val steps = remember(orderData) {
        listOf(
            TrackingStep(
                title = "Order Placed",
                subtitle = "We have received your order",
                time = formatTime(orderData.orderDate),
                icon = Icons.Outlined.Receipt,
                isCompleted = currentStep >= 0,
                isActive = currentStep == 0
            ),
            TrackingStep(
                title = "Processing",
                subtitle = "Your order is being prepared",
                time = formatTime(Date(orderData.orderDate.time + 6 * 3600 * 1000)),
                icon = Icons.Outlined.Inventory,
                isCompleted = currentStep >= 1,
                isActive = currentStep == 1
            ),
            TrackingStep(
                title = "Shipped",
                subtitle = "Your order is on the way",
                time = formatTime(Date(orderData.orderDate.time + 24 * 3600 * 1000)),
                icon = Icons.Outlined.LocalShipping,
                isCompleted = currentStep >= 2,
                isActive = currentStep == 2
            ),
            TrackingStep(
                title = "Delivered",
                subtitle = "Your order has been delivered",
                time = if (currentStep >= 3) formatTime(orderData.estimatedDelivery) else "Pending",
                icon = Icons.Outlined.CheckCircle,
                isCompleted = currentStep >= 3,
                isActive = currentStep == 3
            )
        )
    }

    TrackingCard(title = "Tracking Progress", icon = Icons.Outlined.LocalShipping) {
        LinearProgressIndicator(
            progress = (currentStep / 3f) * progressAnim.value,
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
            color = YellowAccent,
            trackColor = Color.Gray.copy(alpha = 0.2f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        steps.forEachIndexed { index, step ->
            TrackingStepItem(step = step)
            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .padding(start = 20.dp)
                        .width(2.dp)
                        .height(30.dp)
                        .background(if (index < currentStep) YellowAccent else Color.Gray.copy(alpha = 0.3f))
                )
            }
        }
    }
}

@Composable
private fun TrackingStepItem(step: TrackingStep) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    when {
                        step.isCompleted -> YellowAccent
                        step.isActive -> YellowAccent.copy(alpha = 0.2f)
                        else -> Color.Gray.copy(alpha = 0.2f)
                    },
                    CircleShape
                )
                .border(
                    2.dp,
                    if (step.isCompleted || step.isActive) YellowAccent else Color.Gray.copy(alpha = 0.3f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (step.isCompleted) Icons.Default.Check else step.icon,
                null,
                tint = when {
                    step.isCompleted -> AppBlack
                    step.isActive -> YellowAccent
                    else -> Color.Gray
                },
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                step.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (step.isCompleted || step.isActive) AppBlack else Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(step.subtitle, fontSize = 14.sp, color = AppBlack.copy(alpha = 0.6f))
        }

        Text(step.time, fontSize = 12.sp, color = AppBlack.copy(alpha = 0.5f))
    }
}

// Tracking number card
@Composable
fun TrackingDetailsCard(trackingNumber: String, onCopy: () -> Unit) {
    TrackingCard(title = "Tracking Details", icon = Icons.Outlined.Info) {
        // Tracking number box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(YellowAccent.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                .border(1.dp, YellowAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.LocalShipping, null, tint = YellowAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Tracking Number", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AppBlack)
                Spacer(modifier = Modifier.height(4.dp))
                Text(trackingNumber, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppBlack)
            }
            Box(
                modifier = Modifier
                    .background(YellowAccent, RoundedCornerShape(6.dp))
                    .clickable { onCopy() }
                    .padding(8.dp)
            ) {
                Icon(Icons.Default.ContentCopy, null, tint = AppBlack, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Latest update
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2196F3).copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Default.Update, null, tint = Color(0xFF1E88E5), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Latest Update", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppBlack)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Your package is out for delivery. Expected delivery today by 6:00 PM",
                    fontSize = 14.sp,
                    color = AppBlack.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("2 hours ago", fontSize = 12.sp, color = AppBlack.copy(alpha = 0.5f))
            }
        }
    }
}

// Helper functions
fun formatDate(date: Date): String {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val cal = Calendar.getInstance().apply { time = date }
    return "${months[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.DAY_OF_MONTH)}, ${cal.get(Calendar.YEAR)}"
}

fun formatTime(date: Date): String {
    val cal = Calendar.getInstance().apply { time = date }
    val hour = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
    val minute = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
    val period = if (cal.get(Calendar.AM_PM) == Calendar.PM) "PM" else "AM"
    return "$hour:$minute $period"
}