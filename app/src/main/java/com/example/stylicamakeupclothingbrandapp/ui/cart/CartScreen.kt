package com.example.stylicamakeupclothingbrandapp.ui.cart

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.data.models.CartItem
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
fun CartScreen(
    navController: NavController,
    onCartChanged: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val cartRepo = remember { CartRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbar = rememberSnackbarState()

    var cartItems by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var selected by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var selectAll by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val selectedTotal = cartItems.fold(0.0) { sum, item ->
        if (selected[item.product.id] == true) sum + item.product.price * item.quantity else sum
    }

    fun fetchCartItems() {
        scope.launch(Dispatchers.IO) {
            val items = cartRepo.getCartItems()
            withContext(Dispatchers.Main) {
                cartItems = items
                selected = items.associate { it.product.id to (selected[it.product.id] ?: false) }
                selectAll = selected.values.isNotEmpty() && selected.values.all { it }
                isLoading = false
            }
        }
    }

    fun updateSelectAll() {
        selectAll = selected.values.isNotEmpty() && selected.values.all { it }
    }

    fun deleteSelected() {
        scope.launch(Dispatchers.IO) {
            selected.filter { it.value }.keys.forEach { id ->
                cartRepo.removeItem(id)
            }
            withContext(Dispatchers.Main) {
                onCartChanged?.invoke()
                fetchCartItems()
            }
        }
    }

    fun incrementQuantity(item: CartItem) {
        scope.launch(Dispatchers.IO) {
            cartRepo.updateQuantity(item.product.id, item.quantity + 1)
            withContext(Dispatchers.Main) {
                onCartChanged?.invoke()
                fetchCartItems()
            }
        }
    }

    fun decrementQuantity(item: CartItem) {
        if (item.quantity > 1) {
            scope.launch(Dispatchers.IO) {
                cartRepo.updateQuantity(item.product.id, item.quantity - 1)
                withContext(Dispatchers.Main) {
                    onCartChanged?.invoke()
                    fetchCartItems()
                }
            }
        }
    }

    LaunchedEffect(Unit) { fetchCartItems() }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = AppWhite,
            shape = RoundedCornerShape(20.dp),
            icon = {
                Icon(Icons.Default.Warning, null, tint = YellowAccent, modifier = Modifier.size(50.dp))
            },
            title = {
                Text("Are you sure?", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppBlack)
            },
            text = {
                Text(
                    "This will delete the selected item(s) from your cart.",
                    color = AppBlack.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { showDeleteDialog = false; deleteSelected() },
                    colors = ButtonDefaults.buttonColors(containerColor = RedAccent),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Delete", color = AppWhite) }
            },
            dismissButton = {
                Button(
                    onClick = { showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Cancel", color = AppBlack) }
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
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = AppBlack)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Your Cart",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppBlack
                    )
                }

                if (isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = YellowAccent)
                    }
                } else if (cartItems.isEmpty()) {
                    // Empty state
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Store,
                            null,
                            tint = AppBlack.copy(alpha = 0.4f),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Your cart is empty!", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = AppBlack.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Add some products to get started.", fontSize = 14.sp, color = AppBlack.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) } },
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack),
                            contentPadding = PaddingValues(horizontal = 30.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.Store, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Continue Shopping", fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    // Select All + Delete row
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectAll,
                            onCheckedChange = { value ->
                                selectAll = value
                                selected = selected.mapValues { value }
                            },
                            colors = CheckboxDefaults.colors(checkedColor = YellowAccent, checkmarkColor = AppBlack)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Select All", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            enabled = selected.values.any { it }
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                null,
                                tint = if (selected.values.any { it }) RedAccent else AppBlack.copy(alpha = 0.3f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Items list
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(cartItems, key = { it.product.id }) { item ->
                            CartItemCard(
                                item = item,
                                isSelected = selected[item.product.id] ?: false,
                                onSelect = { value ->
                                    selected = selected.toMutableMap().also { it[item.product.id] = value }
                                    updateSelectAll()
                                },
                                onProductClick = {
                                    navController.navigate(Routes.productDetail(item.product.id))
                                },
                                onIncrement = { incrementQuantity(item) },
                                onDecrement = { decrementQuantity(item) }
                            )
                        }
                    }

                    // Total + Checkout
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AppWhite.copy(alpha = 0.9f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total:", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = AppBlack)
                                Text(
                                    "\$${String.format("%.2f", selectedTotal)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppBlack
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val selectedItems = cartItems.filter { selected[it.product.id] == true }
                                    navController.currentBackStackEntry?.savedStateHandle?.set("checkoutItems", selectedItems)
                                    navController.navigate(Routes.CHECKOUT)
                                },
                                enabled = selectedTotal > 0,
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = YellowAccent,
                                    contentColor = AppBlack,
                                    disabledContainerColor = YellowAccent.copy(alpha = 0.4f)
                                )
                            ) {
                                Text("Continue to Checkout", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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