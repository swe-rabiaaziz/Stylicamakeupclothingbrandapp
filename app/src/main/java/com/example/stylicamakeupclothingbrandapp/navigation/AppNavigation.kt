package com.example.stylicamakeupclothingbrandapp.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CART = "cart"
    const val FAVORITES = "favorites"
    const val CHECKOUT = "checkout"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val TRACK_ORDER = "track_order/{orderId}"
    const val ADDRESS_EDITOR = "address_editor"
    const val ADDRESS_EDITOR_EDIT = "address_editor/{addressId}"

    // Admin Routes
    const val ADMIN_PRODUCTS = "admin_products"
    const val ADMIN_ANNOUNCEMENTS = "admin_announcements"
    const val ADMIN_SERVICES = "admin_services"
    const val ADMIN_USERS = "admin_users"
    const val ADMIN_EMPLOYEES = "admin_employees"
    const val ADMIN_PAYMENTS = "admin_payments"

    fun productDetail(productId: String) = "product_detail/$productId"
    fun trackOrder(orderId: String) = "track_order/$orderId"
    fun addressEditor() = "address_editor"
}