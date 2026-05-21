package com.example.stylicamakeupclothingbrandapp.ui.profile

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

data class QuickActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun ProfileActionsSection(userRole: String, onActionClick: (String) -> Unit) {
    val actions = remember(userRole) {
        buildList {
            add(QuickActionItem("Order History", "View past orders", Icons.Outlined.ReceiptLong, Color(0xFF2196F3)))
            if (userRole == "user") {
                add(QuickActionItem("Track Order", "Follow your active delivery", Icons.Outlined.LocalShipping, Color(0xFFFFC107)))
            }
            add(QuickActionItem("Addresses", "Manage shipping addresses", Icons.Outlined.LocationOn, Color(0xFF4CAF50)))
            add(QuickActionItem("Payment Methods", "Manage cards & payments", Icons.Outlined.CreditCard, Color(0xFF9C27B0)))
            add(QuickActionItem("Help & Support", "Get assistance", Icons.Outlined.HelpCenter, Color(0xFFFF9800)))
            add(QuickActionItem("Logout", "Sign out of your account", Icons.Outlined.Logout, Color(0xFFF44336)))
        }
    }

    ProfileSectionCard(title = "Quick Actions", icon = Icons.Default.FlashOn) {
        actions.forEachIndexed { index, action ->
            val scale = remember { Animatable(0.8f) }
            val alpha = remember { Animatable(0f) }

            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay((index * 80).toLong())
                scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                alpha.animateTo(1f, tween(200))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(scale.value)
                    .clickable { onActionClick(action.title) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(action.color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Icon(action.icon, null, tint = action.color, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(action.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = AppBlack)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(action.subtitle, fontSize = 14.sp, color = AppBlack.copy(alpha = 0.6f))
                }
                Icon(Icons.Default.ArrowForwardIos, null, tint = AppBlack.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
            }

            if (index < actions.size - 1) {
                Divider(color = Color.Gray.copy(alpha = 0.1f))
            }
        }
    }
}