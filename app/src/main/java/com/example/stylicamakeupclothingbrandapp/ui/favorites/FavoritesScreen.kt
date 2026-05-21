package com.example.stylicamakeupclothingbrandapp.ui.favorites

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.data.models.Product
import com.example.stylicamakeupclothingbrandapp.data.repository.CartRepository
import com.example.stylicamakeupclothingbrandapp.data.repository.ProductRepository
import com.example.stylicamakeupclothingbrandapp.navigation.Routes
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.components.AppSnackbar
import com.example.stylicamakeupclothingbrandapp.ui.components.rememberSnackbarState
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun FavoritesScreen(
    navController: NavController,
    onCartChanged: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val productRepo = remember { ProductRepository(context) }
    val cartRepo = remember { CartRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbar = rememberSnackbarState()

    var favorites by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isGridView by remember { mutableStateOf(true) }

    fun loadFavorites() {
        scope.launch(Dispatchers.IO) {
            isLoading = true
            val data = productRepo.getFavoriteProducts()
            withContext(Dispatchers.Main) {
                favorites = data
                isLoading = false
            }
        }
    }

    fun toggleFavorite(product: Product) {
        scope.launch(Dispatchers.IO) {
            val newStatus = !product.isFavorite
            productRepo.updateFavoriteStatus(product.id, newStatus)
            withContext(Dispatchers.Main) {
                favorites = favorites.filter { it.id != product.id }
                snackbar.show(if (newStatus) "Added to favorites!" else "Removed from favorites!")
                onCartChanged?.invoke()
            }
        }
    }

    fun addToCart(product: Product) {
        scope.launch(Dispatchers.IO) {
            cartRepo.addOrUpdateItem(product)
            withContext(Dispatchers.Main) {
                snackbar.show("Added to cart!")
                onCartChanged?.invoke()
            }
        }
    }

    LaunchedEffect(Unit) { loadFavorites() }

    AppBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = AppBlack)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Favorites",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppBlack,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { isGridView = !isGridView }) {
                        Icon(
                            if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                            null,
                            tint = AppBlack
                        )
                    }
                }

                // Content
                when {
                    isLoading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = YellowAccent)
                        }
                    }
                    favorites.isEmpty() -> {
                        EmptyFavoritesState(onShopClick = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        })
                    }
                    isGridView -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(favorites.size) { index ->
                                val product = favorites[index]
                                AnimatedCard(index = index) {
                                    FavoriteProductCard(
                                        product = product,
                                        onProductClick = {
                                            navController.navigate(Routes.productDetail(it.id))
                                        },
                                        onFavoriteClick = { toggleFavorite(it) },
                                        onAddToCart = { addToCart(it) }
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            favorites.forEachIndexed { index, product ->
                                AnimatedListItem(index = index) {
                                    FavoriteListCard(
                                        product = product,
                                        onProductClick = {
                                            navController.navigate(Routes.productDetail(it.id))
                                        },
                                        onFavoriteClick = { toggleFavorite(it) },
                                        onAddToCart = { addToCart(it) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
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
private fun AnimatedCard(index: Int, content: @Composable () -> Unit) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay((index * 80).toLong())
        scale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        alpha.animateTo(1f, animationSpec = tween(200))
    }

    Box(modifier = Modifier.scale(scale.value).alpha(alpha.value)) {
        content()
    }
}

@Composable
private fun AnimatedListItem(index: Int, content: @Composable () -> Unit) {
    val offsetX = remember { Animatable(50f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay((index * 50).toLong())
        offsetX.animateTo(0f, animationSpec = tween(300))
        alpha.animateTo(1f, animationSpec = tween(200))
    }

    Box(modifier = Modifier.offset(x = offsetX.value.dp).alpha(alpha.value)) {
        content()
    }
}

@Composable
private fun EmptyFavoritesState(onShopClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.FavoriteBorder,
            null,
            tint = AppBlack.copy(alpha = 0.4f),
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("No favorites yet!", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = AppBlack.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Add some products to get started.", fontSize = 14.sp, color = AppBlack.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onShopClick,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack),
            contentPadding = PaddingValues(horizontal = 30.dp, vertical = 12.dp)
        ) {
            Icon(Icons.Default.Store, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Continue Shopping", fontWeight = FontWeight.SemiBold)
        }
    }
}