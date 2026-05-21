package com.example.stylicamakeupclothingbrandapp.ui.product

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.stylicamakeupclothingbrandapp.data.models.Product
import com.example.stylicamakeupclothingbrandapp.data.repository.CartRepository
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.components.AppSnackbar
import com.example.stylicamakeupclothingbrandapp.ui.components.rememberSnackbarState
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProductDetailScreen(
    product: Product,
    navController: NavController,
    onCartChanged: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val cartRepo = remember { CartRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbar = rememberSnackbarState()

    AppBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBackIos,
                            contentDescription = null,
                            tint = AppBlack
                        )
                    }
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = AppBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                    )
                }
            },
            bottomBar = {
                Surface(
                    color = androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                cartRepo.addOrUpdateItem(product)
                                withContext(Dispatchers.Main) {
                                    onCartChanged?.invoke()
                                    snackbar.show("Added to cart!")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = YellowAccent,
                            contentColor = AppBlack
                        )
                    ) {
                        Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Add to Cart",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
            ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Product Image
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Product Name
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = AppBlack
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Price
                    Text(
                        text = "\$${String.format("%.2f", product.price)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        color = YellowAccent
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Description label
                    Text(
                        text = "Description:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = AppBlack
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Description
                    Text(
                        text = product.description,
                        fontSize = 16.sp,
                        color = AppBlack.copy(alpha = 0.8f),
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
                // Snackbar
                if (snackbar.isVisible) {
                    AppSnackbar(
                        message = snackbar.message,
                        onDismiss = { snackbar.dismiss() }
                    )
                }
            }
        }
    }
}