package com.example.stylicamakeupclothingbrandapp.ui.profile

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

data class StatItem(val title: String, val value: String, val icon: ImageVector)
data class ActivityItem(val title: String, val subtitle: String, val time: String, val icon: ImageVector, val color: Color)

@Composable
fun ProfileStatsSection(loyaltyPoints: Int) {
    val stats = remember {
        listOf(
            StatItem("Orders", "24", Icons.Outlined.ShoppingBag),
            StatItem("Wishlist", "12", Icons.Outlined.FavoriteBorder),
            StatItem("Reviews", "18", Icons.Outlined.StarBorder),
            StatItem("Points", "1.2K", Icons.Outlined.Loyalty)
        )
    }

    val activities = remember {
        listOf(
            ActivityItem("Order #12847 Delivered", "3 items - \$89.99", "2 days ago", Icons.Outlined.CheckCircle, Color(0xFF4CAF50)),
            ActivityItem("Added to Wishlist", "Wireless Headphones Pro", "5 days ago", Icons.Outlined.FavoriteBorder, Color(0xFFF5D268)),
            ActivityItem("Review Posted", "Bluetooth Speaker - 5 stars", "1 week ago", Icons.Outlined.RateReview, Color(0xFF2196F3)),
            ActivityItem("Order #12832 Placed", "2 items - \$156.50", "2 weeks ago", Icons.Outlined.ShoppingCart, Color(0xFFFF9800))
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        // Stats
        ProfileSectionCard(title = "Your Stats", icon = Icons.Default.Analytics) {
            Row(modifier = Modifier.fillMaxWidth()) {
                stats.forEachIndexed { index, stat ->
                    val scale = remember { Animatable(0f) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay((index * 80).toLong())
                        scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .scale(scale.value)
                            .padding(horizontal = 4.dp)
                            .background(BackgroundBrown.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(stat.icon, null, tint = YellowAccent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(stat.value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppBlack)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(stat.title, fontSize = 12.sp, color = AppBlack.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }

        // Loyalty
        val progressValue = (loyaltyPoints / 2000f).coerceIn(0f, 1f)
        val pointsToNext = 2000 - loyaltyPoints

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(colors = listOf(YellowAccent.copy(alpha = 0.1f), YellowAccent.copy(alpha = 0.05f))),
                    RoundedCornerShape(16.dp)
                )
                .border(1.dp, YellowAccent.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(YellowAccent, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.Loyalty, null, tint = AppBlack, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Loyalty Program", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppBlack, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .background(YellowAccent, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("GOLD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppBlack)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("$loyaltyPoints Points", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = AppBlack)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Earn $pointsToNext more points to reach Platinum tier", fontSize = 14.sp, color = AppBlack.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = progressValue,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = YellowAccent,
                    trackColor = AppWhite.copy(alpha = 0.3f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Gold", fontSize = 12.sp, color = AppBlack.copy(alpha = 0.6f))
                    Text("Platinum", fontSize = 12.sp, color = AppBlack.copy(alpha = 0.6f))
                }
            }
        }

        // Recent Activity
        ProfileSectionCard(
            title = "Recent Activity",
            icon = Icons.Default.History,
            actionText = "View All",
            onAction = {}
        ) {
            activities.take(3).forEachIndexed { index, activity ->
                val offsetX = remember { Animatable(30f) }
                val alpha = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay((index * 80).toLong())
                    offsetX.animateTo(0f, tween(300))
                    alpha.animateTo(1f, tween(200))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = offsetX.value.dp)
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(activity.color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Icon(activity.icon, null, tint = activity.color, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activity.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppBlack)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(activity.subtitle, fontSize = 12.sp, color = AppBlack.copy(alpha = 0.6f))
                    }
                    Text(activity.time, fontSize = 11.sp, color = AppBlack.copy(alpha = 0.4f))
                }
                if (index < 2) Divider(color = Color.Gray.copy(alpha = 0.1f))
            }
        }
    }
}

@Composable
fun ProfileSectionCard(
    title: String,
    icon: ImageVector,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(YellowAccent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Icon(icon, null, tint = YellowAccent, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppBlack, modifier = Modifier.weight(1f))
                if (actionText != null) {
                    TextButton(onClick = { onAction?.invoke() }) {
                        Text(actionText, color = YellowAccent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}