package com.example.stylicamakeupclothingbrandapp.ui.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.data.models.Address
import com.example.stylicamakeupclothingbrandapp.data.models.CartItem
import com.example.stylicamakeupclothingbrandapp.data.repository.AddressRepository
import com.example.stylicamakeupclothingbrandapp.data.repository.CartRepository
import com.example.stylicamakeupclothingbrandapp.navigation.Routes
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.components.AppSnackbar
import com.example.stylicamakeupclothingbrandapp.ui.components.rememberSnackbarState
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CheckoutScreen(
    navController: NavController,
    initialItems: List<CartItem>,
    onOrderPlaced: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val cartRepo = remember { CartRepository(context) }
    val addressRepo = remember { AddressRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbar = rememberSnackbarState()

    var selectedAddress by remember { mutableStateOf<Address?>(null) }
    var selectedPayment by remember { mutableStateOf("Card") }
    var deliverySpeed by remember { mutableStateOf("Standard") }
    var promoCode by remember { mutableStateOf("") }
    var discount by remember { mutableStateOf(0.0) }
    var isPlacingOrder by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }

    val deliveryFee = 3.0
    val subtotal = initialItems.sumOf { it.product.price * it.quantity }
    val delivery = if (deliverySpeed == "Express") deliveryFee * 2 else deliveryFee
    val total = (subtotal + delivery - discount).coerceAtLeast(0.0)
    val totalItems = initialItems.sumOf { it.quantity }

    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) {
            val addresses = addressRepo.getAllAddresses()
            withContext(Dispatchers.Main) {
                selectedAddress = addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()
            }
        }
    }

    fun applyPromo(code: String) {
        when (code.lowercase()) {
            "save10" -> { discount = subtotal * 0.10; promoCode = "SAVE10"; snackbar.show("10% discount applied!") }
            "flat5" -> { discount = 5.0; promoCode = "FLAT5"; snackbar.show("\$5 discount applied!") }
            else -> snackbar.show("Invalid promo code")
        }
    }

    fun placeOrder() {
        if (selectedAddress == null) { snackbar.show("Please add a shipping address."); return }
        isPlacingOrder = true
        scope.launch(Dispatchers.IO) {
            val orderId = "ORD" + (System.currentTimeMillis() % 100000)
            val order = com.example.stylicamakeupclothingbrandapp.data.models.Order(
                id = orderId,
                userId = 1,
                status = "Confirmed",
                total = total,
                date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            )
            
            val orderRepo = com.example.stylicamakeupclothingbrandapp.data.repository.OrderRepository(context)
            val success = orderRepo.addOrder(order)
            
            if (success) {
                initialItems.forEach { cartRepo.removeItem(it.product.id) }
                withContext(Dispatchers.Main) {
                    isPlacingOrder = false
                    onOrderPlaced?.invoke()
                    showSuccess = true
                }
            } else {
                withContext(Dispatchers.Main) {
                    isPlacingOrder = false
                    snackbar.show("Failed to place order.")
                }
            }
        }
    }

    if (showSuccess) {
        OrderSuccessDialog(
            total = total,
            itemCount = totalItems,
            onContinue = {
                showSuccess = false
                navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) }
            },
            onTrackOrder = { orderId ->
                showSuccess = false
                navController.navigate(Routes.trackOrder(orderId))
            }
        )
    }

    AppBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = AppBlack)
                    }
                    Text("Checkout", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppBlack)
                }

                // Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))

                    OrderSummaryCard(items = initialItems)

                    // Shipping address
                    SectionCard(title = "Shipping Address", icon = Icons.Default.LocationOn) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BackgroundBrown.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                .clickable { navController.navigate(Routes.ADDRESS_EDITOR) }
                                .padding(12.dp)
                        ) {
                            if (selectedAddress != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(selectedAddress!!.fullName, fontWeight = FontWeight.Bold, color = AppBlack)
                                            if (selectedAddress!!.isDefault) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .background(YellowAccent, RoundedCornerShape(8.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("Default", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AppBlack)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "${selectedAddress!!.addressLine1}, ${selectedAddress!!.city}, ${selectedAddress!!.state} ${selectedAddress!!.postalCode}",
                                            fontSize = 14.sp,
                                            color = AppBlack.copy(alpha = 0.8f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(selectedAddress!!.phone, fontSize = 13.sp, color = AppBlack.copy(alpha = 0.6f))
                                    }
                                    Icon(Icons.Default.Edit, null, tint = YellowAccent, modifier = Modifier.size(18.dp))
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("No address selected", fontWeight = FontWeight.Bold, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Tap to add your shipping address", fontSize = 14.sp, color = Color.Gray)
                                    }
                                    Icon(Icons.Default.AddCircleOutline, null, tint = YellowAccent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    PromoCard(
                        promoCode = promoCode,
                        discount = discount,
                        onApply = { applyPromo(it) },
                        onRemove = { promoCode = ""; discount = 0.0 }
                    )

                    DeliveryCard(
                        selectedSpeed = deliverySpeed,
                        deliveryFee = deliveryFee,
                        onSpeedSelect = { deliverySpeed = it }
                    )

                    PaymentCard(
                        selectedPayment = selectedPayment,
                        onPaymentSelect = { selectedPayment = it }
                    )

                    Spacer(modifier = Modifier.height(100.dp))
                }

                // Bottom section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppWhite),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        PriceRow("Subtotal", subtotal)
                        Spacer(modifier = Modifier.height(8.dp))
                        PriceRow("Delivery", delivery)
                        if (discount > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            PriceRow("Discount", -discount, isDiscount = true)
                        }
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        PriceRow("Total", total, isTotal = true)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { placeOrder() },
                            enabled = !isPlacingOrder,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)
                        ) {
                            if (isPlacingOrder) {
                                CircularProgressIndicator(color = AppBlack, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Processing...", fontWeight = FontWeight.Bold)
                            } else {
                                Text("Place Order • \$${String.format("%.2f", total)}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }

            if (snackbar.isVisible) {
                AppSnackbar(message = snackbar.message, onDismiss = { snackbar.dismiss() })
            }
        }
    }
}

@Composable
private fun PriceRow(label: String, amount: Double, isDiscount: Boolean = false, isTotal: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = if (isTotal) 16.sp else 14.sp, fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal, color = AppBlack)
        Text(
            "${if (isDiscount) "-" else ""}\$${String.format("%.2f", kotlin.math.abs(amount))}",
            fontSize = if (isTotal) 16.sp else 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDiscount) Color.Green else AppBlack
        )
    }
}

// Reusable card wrapper used across checkout files
@Composable
fun SectionCard(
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
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppBlack)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}