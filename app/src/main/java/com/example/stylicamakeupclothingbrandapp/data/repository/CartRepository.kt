package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.CartItem
import com.example.stylicamakeupclothingbrandapp.data.models.Product

class CartRepository(context: Context) {

    private val db = AppDatabase(context)

    fun getCartItems(): List<CartItem> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_CART, null, null, null, null, null, null
        )
        return cursor.use {
            buildList {
                while (it.moveToNext()) {
                    val product = Product(
                        id = it.getString(it.getColumnIndexOrThrow("productId")),
                        name = it.getString(it.getColumnIndexOrThrow("name")),
                        imageUrl = it.getString(it.getColumnIndexOrThrow("imageUrl")),
                        description = it.getString(it.getColumnIndexOrThrow("description")),
                        price = it.getDouble(it.getColumnIndexOrThrow("price")),
                        category = it.getString(it.getColumnIndexOrThrow("category")),
                        isFavorite = it.getInt(it.getColumnIndexOrThrow("isFavorite")) == 1
                    )
                    add(CartItem(product = product, quantity = it.getInt(it.getColumnIndexOrThrow("quantity"))))
                }
            }
        }
    }

    fun addOrUpdateItem(product: Product, quantity: Int = 1) {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_CART, arrayOf("quantity"),
            "productId = ?", arrayOf(product.id), null, null, null
        )
        val existingQty = cursor.use {
            if (it.moveToFirst()) it.getInt(it.getColumnIndexOrThrow("quantity")) else null
        }

        if (existingQty != null) {
            val values = ContentValues().apply { put("quantity", existingQty + quantity) }
            db.writableDatabase.update(AppDatabase.TABLE_CART, values, "productId = ?", arrayOf(product.id))
        } else {
            val values = ContentValues().apply {
                put("productId", product.id)
                put("name", product.name)
                put("imageUrl", product.imageUrl)
                put("description", product.description)
                put("price", product.price)
                put("category", product.category)
                put("isFavorite", if (product.isFavorite) 1 else 0)
                put("quantity", quantity)
            }
            db.writableDatabase.insertOrThrow(AppDatabase.TABLE_CART, null, values)
        }
    }

    fun updateQuantity(productId: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItem(productId)
        } else {
            val values = ContentValues().apply { put("quantity", newQuantity) }
            db.writableDatabase.update(AppDatabase.TABLE_CART, values, "productId = ?", arrayOf(productId))
        }
    }

    fun removeItem(productId: String) {
        db.writableDatabase.delete(AppDatabase.TABLE_CART, "productId = ?", arrayOf(productId))
    }

    fun clearCart() {
        db.writableDatabase.delete(AppDatabase.TABLE_CART, null, null)
    }

    fun getCartCount(): Int {
        val cursor = db.readableDatabase.rawQuery("SELECT COUNT(*) FROM ${AppDatabase.TABLE_CART}", null)
        return cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
}