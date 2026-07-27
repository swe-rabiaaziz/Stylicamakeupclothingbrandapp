package com.example.stylicamakeupclothingbrandapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.stylicamakeupclothingbrandapp.data.models.CartItem
import com.example.stylicamakeupclothingbrandapp.data.repository.ProductRepository
import com.example.stylicamakeupclothingbrandapp.navigation.Routes
import com.example.stylicamakeupclothingbrandapp.ui.address.AddressEditorScreen
import com.example.stylicamakeupclothingbrandapp.ui.auth.LoginScreen
import com.example.stylicamakeupclothingbrandapp.ui.auth.SplashScreen
import com.example.stylicamakeupclothingbrandapp.ui.cart.CartScreen
import com.example.stylicamakeupclothingbrandapp.ui.checkout.CheckoutScreen
import com.example.stylicamakeupclothingbrandapp.ui.home.HomeScreen
import com.example.stylicamakeupclothingbrandapp.ui.product.ProductDetailScreen
import com.example.stylicamakeupclothingbrandapp.ui.settings.SettingsScreen
import com.example.stylicamakeupclothingbrandapp.ui.theme.StylicaTheme
import com.example.stylicamakeupclothingbrandapp.ui.track.TrackOrderScreen

import com.example.stylicamakeupclothingbrandapp.ui.admin.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StylicaTheme {
                StylicaApp()
            }
        }
    }
}

@Composable
fun StylicaApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(navController)
        }
        composable(Routes.LOGIN) {
            LoginScreen(navController)
        }
        composable(Routes.HOME) {
            HomeScreen(navController)
        }
        composable(Routes.PRODUCT_DETAIL) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: return@composable
            val context = LocalContext.current
            val product = remember(productId) {
                ProductRepository(context).getAllProducts().find { it.id == productId }
            } ?: return@composable
            ProductDetailScreen(
                product = product,
                navController = navController
            )
        }
        composable(Routes.CART) {
            CartScreen(navController = navController)
        }
        composable(Routes.TRACK_ORDER) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            TrackOrderScreen(navController = navController, orderId = orderId)
        }
        composable(Routes.CHECKOUT) {
            val items = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<List<CartItem>>("checkoutItems") ?: emptyList()
            CheckoutScreen(
                navController = navController,
                initialItems = items,
                onOrderPlaced = {}
            )
        }
        composable(Routes.ADDRESS_EDITOR) {
            AddressEditorScreen(navController = navController)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onSignOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.FAVORITES) {
        }
        composable(Routes.PROFILE) {
        }
        
        // Admin Management Routes
        composable(Routes.ADMIN_PRODUCTS) {
            AdminProductManagementScreen(navController)
        }
    composable(Routes.ADMIN_ANNOUNCEMENTS) {
            AdminAnnouncementManagementScreen(navController)
        }
        composable(Routes.ADMIN_SERVICES) {
            AdminServiceManagementScreen(navController)
        }
        composable(Routes.ADMIN_USERS) {
            AdminUserManagementScreen(navController)
        }

        composable(Routes.ADMIN_EMPLOYEES) {
            AdminEmployeeManagementScreen(navController)
        }
        composable(Routes.ADMIN_PAYMENTS) {
            AdminPaymentRecordScreen(navController)
        }
    }
}