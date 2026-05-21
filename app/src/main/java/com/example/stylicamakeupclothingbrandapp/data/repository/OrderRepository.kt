package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.Order

class OrderRepository(context: Context) {
    private val db = AppDatabase(context)

    fun getAllOrders(): List<Order> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_ORDERS, null, null, null, null, null, "date DESC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToOrder(it)) } }
    }

    fun addOrder(order: Order): Boolean {
        val values = ContentValues().apply {
            put("id", order.id)
            put("userId", order.userId)
            put("status", order.status)
            put("total", order.total)
            put("date", order.date)
        }
        val id = db.writableDatabase.insert(AppDatabase.TABLE_ORDERS, null, values)
        return id != -1L
    }

    fun updateOrderStatus(orderId: String, status: String): Boolean {
        val values = ContentValues().apply { put("status", status) }
        val rows = db.writableDatabase.update(
            AppDatabase.TABLE_ORDERS, values, "id = ?", arrayOf(orderId)
        )
        return rows > 0
    }

    private fun cursorToOrder(cursor: android.database.Cursor) = Order(
        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
        userId = cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
        status = cursor.getString(cursor.getColumnIndexOrThrow("status")),
        total = cursor.getDouble(cursor.getColumnIndexOrThrow("total")),
        date = cursor.getString(cursor.getColumnIndexOrThrow("date"))
    )
}
