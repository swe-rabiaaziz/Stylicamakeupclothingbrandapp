package com.example.stylicamakeupclothingbrandapp.ui.moderator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stylicamakeupclothingbrandapp.data.models.Order
import com.example.stylicamakeupclothingbrandapp.data.models.Product
import com.example.stylicamakeupclothingbrandapp.data.repository.OrderRepository
import com.example.stylicamakeupclothingbrandapp.data.repository.ProductRepository
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ModeratorDashboard() {
    val context = LocalContext.current
    val productRepo = remember { ProductRepository(context) }
    val orderRepo = remember { OrderRepository(context) }
    val scope = rememberCoroutineScope()

    var unapprovedProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var selectedTab by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            isLoading = true
            val p = productRepo.getUnapprovedProducts().toMutableList()
            // Add mock data if empty for preview purposes
            if (p.isEmpty()) {
                p.add(Product("1", "Matte Lipstick - Crimson", "Makeup", 19.99, "https://example.com/lipstick.jpg", false))
                p.add(Product("2", "Silk Blouse - Emerald", "Clothing", 49.99, "https://example.com/blouse.jpg", false))
                p.add(Product("3", "Highlighter Palette", "Makeup", 25.50, "https://example.com/highlighter.jpg", false))
            }
            val o = orderRepo.getAllOrders()
            withContext(Dispatchers.Main) {
                unapprovedProducts = p
                orders = o
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadData() }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = AppWhite,
            contentColor = YellowAccent,
            indicator = { TabRowDefaults.Indicator(Modifier.tabIndicatorOffset(it[selectedTab]), color = YellowAccent) }
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Default.Gavel, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Quality Approval")
                }
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Default.LocalShipping, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Order Tracking")
                }
            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = YellowAccent)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedTab == 0) {
                    if (unapprovedProducts.isEmpty()) {
                        item { Text("No products pending approval.", modifier = Modifier.padding(16.dp)) }
                    }
                    items(unapprovedProducts) { product ->
                        ProductApprovalCard(product) {
                            scope.launch(Dispatchers.IO) {
                                productRepo.approveProduct(product.id)
                                loadData()
                            }
                        }
                    }
                } else {
                    if (orders.isEmpty()) {
                        item { Text("No orders found.", modifier = Modifier.padding(16.dp)) }
                    }
                    items(orders) { order ->
                        OrderTrackingModeratorCard(order) { newStatus ->
                            scope.launch(Dispatchers.IO) {
                                orderRepo.updateOrderStatus(order.id, newStatus)
                                loadData()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductApprovalCard(product: Product, onApprove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(product.category, fontSize = 12.sp, color = Color.Gray)
                Text("$${product.price}", fontWeight = FontWeight.SemiBold, color = YellowAccent)
            }
            IconButton(onClick = onApprove, modifier = Modifier.background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))) {
                Icon(Icons.Default.Check, "Approve", tint = Color(0xFF4CAF50))
            }
        }
    }
}

@Composable
fun OrderTrackingModeratorCard(order: Order, onStatusChange: (String) -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    val statuses = listOf("Confirmed", "Shipped", "Out for Delivery", "Delivered")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Order #${order.id}", fontWeight = FontWeight.Bold)
                Text(order.date, fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Status: ", fontSize = 14.sp)
                Box {
                    TextButton(onClick = { showMenu = true }) {
                        Text(order.status, fontWeight = FontWeight.Bold, color = YellowAccent)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        statuses.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {
                                    onStatusChange(status)
                                    showMenu = false
                                }
                            )
                        }
                    }
                }
            }
            Text("Total: $${order.total}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
