package com.example.stylicamakeupclothingbrandapp.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.navigation.Routes
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.theme.*

@Composable
fun AdminDashboard(navController: NavController) {
    val adminActions = remember {
        listOf(
            AdminAction("Products", Icons.Default.Inventory, YellowAccent, Routes.ADMIN_PRODUCTS),
            AdminAction("Announcements", Icons.Default.Announcement, Color(0xFF2196F3), Routes.ADMIN_ANNOUNCEMENTS),
            AdminAction("Services", Icons.Default.Business, Color(0xFF4CAF50), Routes.ADMIN_SERVICES),
            AdminAction("Employees", Icons.Default.Badge, Color(0xFFFF9800), Routes.ADMIN_EMPLOYEES),
            AdminAction("Moderators", Icons.Default.Gavel, Color(0xFF9C27B0), Routes.ADMIN_USERS),
            AdminAction("Payments", Icons.Default.Payments, Color(0xFFE91E63), Routes.ADMIN_PAYMENTS)
        )
    }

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
        Column(modifier = Modifier.fillMaxSize()) {
            // Dashboard Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 0.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Overview Statistics",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppBlack
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                // Stats Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Sales", "$12.5k", Icons.Default.TrendingUp, Color(0xFF4CAF50), Modifier.weight(1f))
                    StatCard("Orders", "154", Icons.Default.ShoppingCart, Color(0xFF2196F3), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Users", "1.2k", Icons.Default.Group, Color(0xFFFF9800), Modifier.weight(1f))
                    StatCard("Products", "48", Icons.Default.Inventory2, Color(0xFF9C27B0), Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Quick Management",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppBlack
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                // Actions Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(400.dp)
                ) {
                    items(adminActions) { action ->
                        AdminActionCard(action) {
                            navController.navigate(action.route)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Recent Activity Placeholder
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppWhite)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Recent System Activity", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        repeat(3) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                Box(Modifier.size(8.dp).background(YellowAccent, RoundedCornerShape(4.dp)))
                                Spacer(Modifier.width(8.dp))
                                Text("New product added by moderator", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(label, fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = AppBlack)
        }
    }
}

data class AdminAction(val title: String, val icon: ImageVector, val color: Color, val route: String)

@Composable
fun AdminActionCard(action: AdminAction, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle gradient background
            Box(modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, action.color.copy(alpha = 0.05f)))
            ))
            
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = action.color.copy(alpha = 0.1f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(action.icon, null, tint = action.color, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    action.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = AppBlack
                )
            }
        }
    }
}
