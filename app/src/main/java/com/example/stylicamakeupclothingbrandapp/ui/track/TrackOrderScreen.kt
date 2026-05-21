package com.example.stylicamakeupclothingbrandapp.ui.track

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.components.AppSnackbar
import com.example.stylicamakeupclothingbrandapp.ui.components.rememberSnackbarState
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import kotlinx.coroutines.delay
import java.util.*

@Composable
fun TrackOrderScreen(
    navController: NavController,
    orderId: String
) {
    val clipboard = LocalClipboardManager.current
    val snackbar = rememberSnackbarState()

    var isLoading by remember { mutableStateOf(true) }
    val currentStep = 2

    val orderData = remember {
        OrderTrackingData(
            orderId = orderId,
            orderDate = Date(System.currentTimeMillis() - 2 * 24 * 3600 * 1000),
            estimatedDelivery = Date(System.currentTimeMillis() + 24 * 3600 * 1000),
            totalAmount = 89.99,
            itemCount = 3,
            shippingAddress = "123 Main St, New York, NY 10001",
            trackingNumber = "SPX${orderId}TRK"
        )
    }

    LaunchedEffect(Unit) {
        delay(800)
        isLoading = false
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
                    Text(
                        "Track Order",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppBlack,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        isLoading = true
                        snackbar.show("Tracking updated!")
                    }) {
                        Icon(Icons.Default.Refresh, null, tint = AppBlack)
                    }
                }

                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = YellowAccent)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        // Order Info
                        TrackingCard(title = "Order Information", icon = Icons.Outlined.ShoppingBag) {
                            InfoRow("Order ID", "#$orderId", isCopiable = true) {
                                clipboard.setText(AnnotatedString(orderId))
                                snackbar.show("Order ID copied!")
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            InfoRow("Order Date", formatDate(orderData.orderDate))
                            Spacer(modifier = Modifier.height(12.dp))
                            InfoRow("Items", "${orderData.itemCount} items")
                            Spacer(modifier = Modifier.height(12.dp))
                            InfoRow("Total Amount", "\$${String.format("%.2f", orderData.totalAmount)}")
                            Spacer(modifier = Modifier.height(12.dp))
                            InfoRow("Estimated Delivery", formatDate(orderData.estimatedDelivery))
                        }

                        // Tracking Progress
                        TrackingProgressCard(currentStep = currentStep, orderData = orderData)

                        // Tracking Details
                        TrackingDetailsCard(
                            trackingNumber = orderData.trackingNumber,
                            onCopy = {
                                clipboard.setText(AnnotatedString(orderData.trackingNumber))
                                snackbar.show("Tracking number copied!")
                            }
                        )

                        // Shipping Info
                        TrackingCard(title = "Shipping Information", icon = Icons.Outlined.LocationOn) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BackgroundBrown.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("Delivery Address", fontWeight = FontWeight.Bold, color = AppBlack)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(orderData.shippingAddress, fontSize = 14.sp, color = AppBlack.copy(alpha = 0.7f))
                                }
                            }
                        }

                        // Action buttons
                        Button(
                            onClick = { snackbar.show("Contact support coming soon!") },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack),
                            elevation = ButtonDefaults.buttonElevation(4.dp)
                        ) {
                            Text("Contact Support", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        OutlinedButton(
                            onClick = { snackbar.show("Delivery preferences coming soon!") },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, YellowAccent)
                        ) {
                            Text("Modify Delivery", color = YellowAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            if (snackbar.isVisible) {
                AppSnackbar(message = snackbar.message, onDismiss = { snackbar.dismiss() })
            }
        }
    }
}