package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.Product

class ProductRepository(context: Context) {

    private val db = AppDatabase(context)

    fun getAllProducts(): List<Product> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_PRODUCTS, null, "isApproved = 1", null, null, null, null
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToProduct(it)) } }
    }

    fun getUnapprovedProducts(): List<Product> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_PRODUCTS, null, "isApproved = 0", null, null, null, null
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToProduct(it)) } }
    }

    fun approveProduct(productId: String): Boolean {
        val values = ContentValues().apply { put("isApproved", 1) }
        val rows = db.writableDatabase.update(
            AppDatabase.TABLE_PRODUCTS, values, "id = ?", arrayOf(productId)
        )
        return rows > 0
    }

    fun getProductsByCategory(category: String): List<Product> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_PRODUCTS, null, "category = ? AND isApproved = 1", arrayOf(category), null, null, null
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToProduct(it)) } }
    }

    fun getFavoriteProducts(): List<Product> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_PRODUCTS, null, "isFavorite = 1 AND isApproved = 1", null, null, null, null
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToProduct(it)) } }
    }
fun searchProducts(query: String): List<Product> {
    val q = "%$query%"
    val cursor = db.readableDatabase.query(
        AppDatabase.TABLE_PRODUCTS,
        null,
        "name LIKE ? OR category LIKE ? OR subCategory LIKE ? OR firstName LIKE ? OR lastName LIKE ? OR dateOfRegistration LIKE ? OR description LIKE ?",
        arrayOf(q, q, q, q, q, q, q),
        null, null, null
    )
    return cursor.use { buildList { while (it.moveToNext()) add(cursorToProduct(it)) } }
}

fun adminAdvancedSearch(query: String): List<Product> {
    return searchProducts(query)
}

    fun updateFavoriteStatus(productId: String, isFavorite: Boolean): Boolean {
        val values = ContentValues().apply { put("isFavorite", if (isFavorite) 1 else 0) }
        val rows = db.writableDatabase.update(
            AppDatabase.TABLE_PRODUCTS, values, "id = ?", arrayOf(productId)
        )
        return rows > 0
    }

    fun addProduct(product: Product): Boolean {
        return try {
            db.writableDatabase.insertOrThrow(AppDatabase.TABLE_PRODUCTS, null, productToValues(product))
            true
        } catch (e: Exception) { false }
    }

    fun updateProduct(product: Product): Boolean {
        val rows = db.writableDatabase.update(
            AppDatabase.TABLE_PRODUCTS, productToValues(product), "id = ?", arrayOf(product.id)
        )
        return rows > 0
    }

    fun deleteProduct(productId: String): Boolean {
        val rows = db.writableDatabase.delete(
            AppDatabase.TABLE_PRODUCTS, "id = ?", arrayOf(productId)
        )
        return rows > 0
    }

    private fun productToValues(product: Product) = ContentValues().apply {
        put("id", product.id)
        put("name", product.name)
        put("imageUrl", product.imageUrl)
        put("description", product.description)
        put("price", product.price)
        put("category", product.category)
        put("subCategory", product.subCategory)
        put("firstName", product.firstName)
        put("lastName", product.lastName)
        put("dateOfRegistration", product.dateOfRegistration)
        put("isFavorite", if (product.isFavorite) 1 else 0)
        put("isApproved", if (product.isApproved) 1 else 0)
    }

    private fun cursorToProduct(cursor: android.database.Cursor) = Product(
        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
        name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
        imageUrl = cursor.getString(cursor.getColumnIndexOrThrow("imageUrl")),
        description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
        price = cursor.getDouble(cursor.getColumnIndexOrThrow("price")),
        category = cursor.getString(cursor.getColumnIndexOrThrow("category")),
        subCategory = cursor.getString(cursor.getColumnIndexOrThrow("subCategory")),
        firstName = cursor.getString(cursor.getColumnIndexOrThrow("firstName")),
        lastName = cursor.getString(cursor.getColumnIndexOrThrow("lastName")),
        dateOfRegistration = cursor.getString(cursor.getColumnIndexOrThrow("dateOfRegistration")),
        isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow("isFavorite")) == 1,
        isApproved = cursor.getInt(cursor.getColumnIndexOrThrow("isApproved")) == 1
    )
}