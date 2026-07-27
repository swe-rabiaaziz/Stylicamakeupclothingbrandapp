package com.example.stylicamakeupclothingbrandapp.ui.moderator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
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
    var supportRequests by remember { mutableStateOf<List<SupportRequest>>(emptyList()) }
    var selectedTab by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            isLoading = true
            var p = productRepo.getUnapprovedProducts()
            // Add mock data to DB if entirely empty for preview purposes
            if (p.isEmpty()) {
                val timeId = System.currentTimeMillis().toString()
                productRepo.addProduct(Product(id = "unapproved_1_$timeId", name = "Matte Lipstick - Crimson", category = "Makeup", price = 19.99, imageUrl = "https://example.com/lipstick.jpg", isApproved = false, description = ""))
                productRepo.addProduct(Product(id = "unapproved_2_$timeId", name = "Silk Blouse - Emerald", category = "Clothing", price = 49.99, imageUrl = "https://example.com/blouse.jpg", isApproved = false, description = ""))
                productRepo.addProduct(Product(id = "unapproved_3_$timeId", name = "Highlighter Palette", category = "Makeup", price = 25.50, imageUrl = "https://example.com/highlighter.jpg", isApproved = false, description = ""))
                productRepo.addProduct(Product(id = "unapproved_4_$timeId", name = "Leather Handbag - Black", category = "Accessories", price = 89.99, imageUrl = "https://example.com/handbag.jpg", isApproved = false, description = ""))
                productRepo.addProduct(Product(id = "unapproved_5_$timeId", name = "Velvet Evening Dress", category = "Clothing", price = 129.99, imageUrl = "https://example.com/dress.jpg", isApproved = false, description = ""))
                p = productRepo.getUnapprovedProducts()
            }
            
            var o = orderRepo.getAllOrders()
            if (o.isEmpty()) {
                orderRepo.addOrder(Order(id = "1001", userId = 1, status = "Confirmed", total = 120.50, date = "2024-05-20"))
                orderRepo.addOrder(Order(id = "1002", userId = 2, status = "Shipped", total = 45.00, date = "2024-05-21"))
                orderRepo.addOrder(Order(id = "1003", userId = 3, status = "Out for Delivery", total = 89.99, date = "2024-05-22"))
                orderRepo.addOrder(Order(id = "1004", userId = 4, status = "Delivered", total = 210.00, date = "2024-05-23"))
                orderRepo.addOrder(Order(id = "1005", userId = 5, status = "Confirmed", total = 35.75, date = "2024-05-24"))
                o = orderRepo.getAllOrders()
            }

            // Dummy Support Requests
            val r = listOf(
                SupportRequest("REQ-001", "Jane Doe", "Received wrong item in order #1002", "Pending"),
                SupportRequest("REQ-002", "John Smith", "App is crashing on checkout", "In Progress"),
                SupportRequest("REQ-003", "Alice Johnson", "Need refund for order #1001", "Pending"),
                SupportRequest("REQ-004", "Bob Brown", "Where is my order #1003?", "Resolved"),
                SupportRequest("REQ-005", "Emma Davis", "Product damaged upon arrival", "Pending")
            )

            withContext(Dispatchers.Main) {
                unapprovedProducts = p
                orders = o
                supportRequests = r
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
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Default.Email, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Requests")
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
                } else if (selectedTab == 1) {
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
                } else {
                    if (supportRequests.isEmpty()) {
                        item { Text("No requests found.", modifier = Modifier.padding(16.dp)) }
                    }
                    items(supportRequests) { request ->
                        SupportRequestCard(request) { newStatus ->
                            val updatedRequests = supportRequests.map { 
                                if (it.id == request.id) it.copy(status = newStatus) else it 
                            }
                            supportRequests = updatedRequests
                        }
                    }
                }
            }
        }
    }
}


data class SupportRequest(val id: String, val user: String, val issue: String, val status: String)

@Composable
fun SupportRequestCard(request: SupportRequest, onStatusChange: (String) -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    val statuses = listOf("Pending", "In Progress", "Resolved")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Request #${request.id}", fontWeight = FontWeight.Bold)
                Text(request.user, fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(Modifier.height(8.dp))
            Text(request.issue, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Status: ", fontSize = 14.sp)
                Box {
                    TextButton(onClick = { showMenu = true }) {
                        Text(request.status, fontWeight = FontWeight.Bold, color = YellowAccent)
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
