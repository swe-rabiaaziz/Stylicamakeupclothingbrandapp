package com.example.stylicamakeupclothingbrandapp.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stylicamakeupclothingbrandapp.data.models.Product
import com.example.stylicamakeupclothingbrandapp.ui.components.ProductCard
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import com.google.accompanist.pager.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class QuickAction(val icon: ImageVector, val title: String, val color: Color)
data class BannerItem(val imageUrl: String, val title: String, val subtitle: String, val description: String)

@OptIn(ExperimentalPagerApi::class)
@Composable
fun HomeContent(
    products: List<Product>,
    recentlyViewed: List<Product>,
    isLoading: Boolean,
    isSearching: Boolean,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onFavoriteClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onRecentlyViewedClick: (Product) -> Unit,
    onClearRecentlyViewed: () -> Unit,
    scrollState: ScrollState,
    paddingValues: PaddingValues
) {
    val banners = remember {
        listOf(
            BannerItem("https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400", "Summer Sale", "Up to 50% Off", "Best deals on Clothing"),
            BannerItem("https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=400", "New Arrivals", "Latest Products", "Discover cutting-edge Products"),
            BannerItem("https://images.unsplash.com/photo-1588117305388-c2631a279f82?w=400", "Premium Collection", "Luxury Items", "Exclusive premium products")
        )
    }

    val categories = remember {
        listOf("All", "Makeup", "Clothing", "Shoes", "Accessories")
    }

    val quickActions = remember {
        listOf(
            QuickAction(Icons.Default.LocalFireDepartment, "Hot Deals", Color(0xFFFF6600)),
            QuickAction(Icons.Default.NewReleases, "New", Color(0xFF4CAF50)),
            QuickAction(Icons.Default.Star, "Popular", Color(0xFFFFC107)),
            QuickAction(Icons.Default.FlashOn, "Flash Sale", Color(0xFFF44336))
        )
    }

    val pagerState = rememberPagerState()
    val scope = rememberCoroutineScope()

    // Auto scroll carousel
    LaunchedEffect(pagerState) {
        while (true) {
            delay(3000)
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    VerticalScroll(scrollState = scrollState, paddingValues = paddingValues) {
        Column(modifier = Modifier.fillMaxWidth()) {

            Spacer(modifier = Modifier.height(16.dp))

            // Carousel
            FeaturedCarousel(
                banners = banners,
                pagerState = pagerState
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Carousel indicators
            CarouselIndicators(
                count = banners.size,
                currentIndex = pagerState.currentPage
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Actions
            QuickActionsSection(quickActions = quickActions)

            Spacer(modifier = Modifier.height(24.dp))

            // Category chips
            CategoryChips(
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelect = onCategorySelect
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = YellowAccent)
                }
            } else if (products.isEmpty()) {
                EmptyState()
            } else {
                // Products section
                SectionHeader(title = "Popular Products", actionText = null)
                Spacer(modifier = Modifier.height(16.dp))
                ProductsGrid(
                    products = products,
                    onProductClick = onProductClick,
                    onFavoriteClick = onFavoriteClick,
                    onAddToCart = onAddToCart
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Recently viewed
                if (!isSearching && recentlyViewed.isNotEmpty()) {
                    SectionHeader(title = "Recently Viewed", actionText = "Clear All", onAction = onClearRecentlyViewed)
                    Spacer(modifier = Modifier.height(16.dp))
                    RecentlyViewedList(
                        products = recentlyViewed,
                        onProductClick = onRecentlyViewedClick
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun VerticalScroll(
    scrollState: ScrollState,
    paddingValues: PaddingValues,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
private fun FeaturedCarousel(banners: List<BannerItem>, pagerState: PagerState) {
    HorizontalPager(
        count = banners.size,
        state = pagerState,
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentPadding = PaddingValues(horizontal = 32.dp),
        itemSpacing = 8.dp
    ) { page ->
        val banner = banners[page]
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Box {
                AsyncImage(
                    model = banner.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, AppBlack.copy(alpha = 0.7f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Text(banner.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(banner.subtitle, color = YellowAccent, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(banner.description, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun CarouselIndicators(count: Int, currentIndex: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .width(if (currentIndex == index) 24.dp else 8.dp)
                    .height(8.dp)
                    .background(
                        if (currentIndex == index) YellowAccent else AppBlack.copy(alpha = 0.3f),
                        RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}

@Composable
private fun QuickActionsSection(quickActions: List<QuickAction>) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            "Quick Actions",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = AppBlack
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            quickActions.forEachIndexed { index, action ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = if (index < quickActions.size - 1) 8.dp else 0.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AppWhite.copy(alpha = 0.9f)),
                    border = BorderStroke(1.dp, action.color.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(action.color.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(action.icon, null, tint = action.color, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(action.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AppBlack)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChips(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val selected = selectedCategory == category
            FilterChip(
                selected = selected,
                onClick = { onCategorySelect(category) },
                label = {
                    Text(
                        category,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = AppBlack
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = YellowAccent,
                    containerColor = AppWhite.copy(alpha = 0.8f)
                ),
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionText: String?, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppBlack)
        if (actionText != null) {
            TextButton(onClick = { onAction?.invoke() }) {
                Text(actionText, color = YellowAccent, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ProductsGrid(
    products: List<Product>,
    onProductClick: (Product) -> Unit,
    onFavoriteClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        products.chunked(2).forEach { rowProducts ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rowProducts.forEach { product ->
                    ProductCard(
                        product = product,
                        onProductClick = onProductClick,
                        onFavoriteClick = onFavoriteClick,
                        onAddToCart = onAddToCart,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowProducts.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RecentlyViewedList(products: List<Product>, onProductClick: (Product) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(products) { product ->
            Card(
                modifier = Modifier
                    .width(200.dp)
                    .height(80.dp)
                    .clickable { onProductClick(product) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AppWhite.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, YellowAccent.copy(alpha = 0.2f))
            ) {
                Row(modifier = Modifier.padding(8.dp)) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            product.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = AppBlack
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "\$${String.format("%.2f", product.price)}",
                            color = YellowAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(YellowAccent.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ShoppingBag, null, tint = YellowAccent, modifier = Modifier.size(60.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("No products found", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppBlack)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Try adjusting your filters or search terms",
            fontSize = 14.sp,
            color = AppBlack.copy(alpha = 0.6f)
        )
    }
}