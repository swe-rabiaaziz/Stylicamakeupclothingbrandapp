package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.PaymentRecord

class PaymentRepository(context: Context) {
    private val db = AppDatabase(context)

    fun getAllPayments(): List<PaymentRecord> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_PAYMENTS, null, null, null, null, null, "date DESC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToPayment(it)) } }
    }

    fun addPayment(payment: PaymentRecord): Boolean {
        val values = ContentValues().apply {
            put("orderId", payment.orderId)
            put("userId", payment.userId)
            put("amount", payment.amount)
            put("date", payment.date)
            put("method", payment.method)
            put("status", payment.status)
        }
        return db.writableDatabase.insert(AppDatabase.TABLE_PAYMENTS, null, values) > 0
    }

    fun updatePayment(payment: PaymentRecord): Boolean {
        val values = ContentValues().apply {
            put("orderId", payment.orderId)
            put("userId", payment.userId)
            put("amount", payment.amount)
            put("date", payment.date)
            put("method", payment.method)
            put("status", payment.status)
        }
        return db.writableDatabase.update(
            AppDatabase.TABLE_PAYMENTS, values, "id = ?", arrayOf(payment.id.toString())
        ) > 0
    }

    fun deletePayment(id: Int): Boolean {
        return db.writableDatabase.delete(
            AppDatabase.TABLE_PAYMENTS, "id = ?", arrayOf(id.toString())
        ) > 0
    }

    fun searchPayments(query: String): List<PaymentRecord> {
        val q = "%$query%"
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_PAYMENTS,
            null,
            "orderId LIKE ? OR userId LIKE ? OR method LIKE ? OR status LIKE ? OR date LIKE ? OR CAST(amount AS TEXT) LIKE ?",
            arrayOf(q, q, q, q, q, q),
            null, null, "date DESC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToPayment(it)) } }
    }

    private fun cursorToPayment(cursor: android.database.Cursor) = PaymentRecord(
        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
        orderId = cursor.getString(cursor.getColumnIndexOrThrow("orderId")),
        userId = cursor.getString(cursor.getColumnIndexOrThrow("userId")),
        amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
        date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
        method = cursor.getString(cursor.getColumnIndexOrThrow("method")),
        status = cursor.getString(cursor.getColumnIndexOrThrow("status"))
    )
}
