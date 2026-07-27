package com.example.stylicamakeupclothingbrandapp.ui.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.stylicamakeupclothingbrandapp.data.models.Product
import com.example.stylicamakeupclothingbrandapp.data.repository.CartRepository
import com.example.stylicamakeupclothingbrandapp.data.repository.ProductRepository
import com.example.stylicamakeupclothingbrandapp.navigation.Routes
import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground
import com.example.stylicamakeupclothingbrandapp.ui.favorites.FavoritesScreen
import com.example.stylicamakeupclothingbrandapp.ui.profile.ProfileScreen
import com.example.stylicamakeupclothingbrandapp.ui.settings.SettingsScreen
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import com.example.stylicamakeupclothingbrandapp.utils.NavigationThrottle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.stylicamakeupclothingbrandapp.ui.moderator.ModeratorDashboard
import com.example.stylicamakeupclothingbrandapp.ui.admin.AdminDashboard
import com.example.stylicamakeupclothingbrandapp.utils.SessionManager

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val productRepo = remember { ProductRepository(context) }
    val cartRepo = remember { CartRepository(context) }
    val sessionManager = remember { SessionManager(context) }
    val userRole = remember { sessionManager.getRole() ?: "user" }

    var allProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var displayedProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var recentlyViewed by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var cartCount by remember { mutableStateOf(0) }
    var bottomNavIndex by remember { mutableStateOf(0) }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val showFab by remember { derivedStateOf { scrollState.value > 300 } }

    fun loadCartCount() {
        scope.launch(Dispatchers.IO) {
            val count = cartRepo.getCartCount()
            withContext(Dispatchers.Main) {
                cartCount = count
            }
        }
    }

    fun filterProducts() {
        var filtered = allProducts
        if (isSearching && searchQuery.isNotEmpty()) {
            val q = searchQuery.lowercase()
            filtered = filtered.filter {
                it.name.lowercase().contains(q) || it.description.lowercase().contains(q)
            }
        }
        if (selectedCategory != "All") {
            filtered = filtered.filter { it.category == selectedCategory }
        }
        displayedProducts = filtered
    }

    fun loadProducts() {
        scope.launch(Dispatchers.IO) {
            isLoading = true
            try {
                val data = productRepo.getAllProducts()
                withContext(Dispatchers.Main) {
                    allProducts = data
                    recentlyViewed = data.reversed().take(4)
                    filterProducts()
                    isLoading = false
                    loadCartCount()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    isLoading = false
                }
            }
        }
    }

    LaunchedEffect(Unit) { loadProducts() }
    LaunchedEffect(searchQuery, selectedCategory) { filterProducts() }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = AppWhite,
                tonalElevation = 0.dp
            ) {
                val navItems = when (userRole) {
                    "admin" -> listOf("Admin Panel", "Profile", "Settings")
                    "moderator" -> listOf("Dashboard", "Profile", "Settings")
                    else -> listOf("Home", "Favorites", "Profile", "Settings")
                }
                               
                navItems.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = bottomNavIndex == index,
                        onClick = { bottomNavIndex = index },
                        icon = {
                            Icon(
                                when (label) {
                                    "Home", "Dashboard", "Admin Panel" -> Icons.Filled.Home
                                    "Favorites" -> Icons.Filled.Favorite
                                    "Profile" -> Icons.Filled.Person
                                    else -> Icons.Filled.Settings
                                },
                                contentDescription = label
                            )
                        },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = YellowAccent,
                            selectedTextColor = YellowAccent,
                            unselectedIconColor = AppBlack.copy(alpha = 0.6f),
                            unselectedTextColor = AppBlack.copy(alpha = 0.6f),
                            indicatorColor = AppWhite
                        )
                    )
                }
            }
        },
        containerColor = BackgroundBrown
    ) { padding ->
        AppBackground {
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                val currentPage = when (userRole) {
                    "admin" -> {
                        when (bottomNavIndex) {
                            0 -> "ADMIN_HOME"
                            1 -> "PROFILE"
                            2 -> "SETTINGS"
                            else -> "ADMIN_HOME"
                        }
                    }
                    "moderator" -> {
                        when (bottomNavIndex) {
                            0 -> "MODERATOR_HOME"
                            1 -> "PROFILE"
                            2 -> "SETTINGS"
                            else -> "MODERATOR_HOME"
                        }
                    }
                    else -> {
                        when (bottomNavIndex) {
                            0 -> "USER_HOME"
                            1 -> "FAVORITES"
                            2 -> "PROFILE"
                            3 -> "SETTINGS"
                            else -> "USER_HOME"
                        }
                    }
                }

                when (currentPage) {
                    "ADMIN_HOME" -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Admin Panel",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AppBlack,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            AdminDashboard(navController)
                        }
                    }
                    "MODERATOR_HOME" -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Moderator Panel",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AppBlack,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ModeratorDashboard()
                        }
                    }
                    "USER_HOME" -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // top bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSearching) {
                                    TextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        placeholder = {
                                            Text("Search products...", color = AppBlack.copy(alpha = 0.5f), fontSize = 14.sp)
                                        },
                                        modifier = Modifier.weight(1f).padding(start = 8.dp).height(44.dp),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = AppWhite.copy(alpha = 0.9f),
                                            unfocusedContainerColor = AppWhite.copy(alpha = 0.9f),
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            cursorColor = AppBlack
                                        ),
                                        leadingIcon = {
                                            Icon(Icons.Default.Search, null, tint = AppBlack.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                                        },
                                        trailingIcon = {
                                            if (searchQuery.isNotEmpty()) {
                                                IconButton(onClick = { searchQuery = "" }) {
                                                    Icon(Icons.Default.Close, null, tint = AppBlack, modifier = Modifier.size(20.dp))
                                                }
                                            }
                                        },
                                        singleLine = true
                                    )
                                    IconButton(onClick = { isSearching = false; searchQuery = "" }) {
                                        Icon(Icons.Default.Close, null, tint = AppBlack)
                                    }
                                } else {
                                    Text(
                                        text = "Stylica",
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                        color = AppBlack,
                                        modifier = Modifier.weight(1f).padding(start = 12.dp)
                                    )
                                    IconButton(onClick = { isSearching = true }) {
                                        Icon(Icons.Default.Search, null, tint = AppBlack)
                                    }
                                    Box {
                                        IconButton(onClick = {}) {
                                            Icon(Icons.Default.Notifications, null, tint = AppBlack)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(RedAccent, CircleShape)
                                                .align(Alignment.TopEnd)
                                                .offset(x = (-8).dp, y = 8.dp)
                                        )
                                    }
                                    Box {
                                        IconButton(onClick = {
                                            if (NavigationThrottle.canNavigate())
                                                navController.navigate(Routes.CART)
                                        }) {
                                            Icon(Icons.Default.ShoppingCart, null, tint = AppBlack)
                                        }
                                        if (cartCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = (-5).dp, y = 5.dp)
                                                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                                    .background(YellowAccent, RoundedCornerShape(10.dp))
                                                    .padding(horizontal = 4.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("$cartCount", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AppBlack)
                                            }
                                        }
                                    }
                                }
                            }

                            // Content
                            Box(modifier = Modifier.weight(1f)) {
                                HomeContent(
                                    products = displayedProducts,
                                    recentlyViewed = recentlyViewed,
                                    isLoading = isLoading,
                                    isSearching = isSearching,
                                    selectedCategory = selectedCategory,
                                    onCategorySelect = { selectedCategory = it },
                                    onProductClick = { product ->
                                        recentlyViewed = buildList {
                                            add(product)
                                            addAll(recentlyViewed.filter { it.id != product.id }.take(7))
                                        }
                                        if (NavigationThrottle.canNavigate())
                                            navController.navigate(Routes.productDetail(product.id))
                                    },
                                    onFavoriteClick = { product ->
                                        product.isFavorite = !product.isFavorite
                                        productRepo.updateFavoriteStatus(product.id, product.isFavorite)
                                        allProducts = allProducts.map {
                                            if (it.id == product.id) it.copy(isFavorite = product.isFavorite) else it
                                        }
                                        filterProducts()
                                    },
                                    onAddToCart = { product ->
                                        cartRepo.addOrUpdateItem(product)
                                        loadCartCount()
                                    },
                                    onRecentlyViewedClick = { product ->
                                        if (NavigationThrottle.canNavigate())
                                            navController.navigate(Routes.productDetail(product.id))
                                    },
                                    onClearRecentlyViewed = { recentlyViewed = emptyList() },
                                    scrollState = scrollState,
                                    paddingValues = PaddingValues(0.dp)
                                )
                                if (showFab) {
                                    FloatingActionButton(
                                        onClick = { scope.launch { scrollState.animateScrollTo(0) } },
                                        containerColor = YellowAccent,
                                        contentColor = AppBlack,
                                        modifier = Modifier.size(40.dp).align(Alignment.BottomEnd).padding(8.dp)
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowUp, null)
                                    }
                                }
                            }
                        }
                    }
                    "FAVORITES" -> {
                        FavoritesScreen(
                            navController = navController,
                            onCartChanged = { loadCartCount() }
                        )
                    }
                    "PROFILE" -> { ProfileScreen(navController = navController) }

                    "SETTINGS" -> { 
                        SettingsScreen(
                            onBack = { bottomNavIndex = 0 },
                            onSignOut = {
                                navController.navigate(com.example.stylicamakeupclothingbrandapp.navigation.Routes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        ) 
                    }
                }
            }
        }
    }
}
