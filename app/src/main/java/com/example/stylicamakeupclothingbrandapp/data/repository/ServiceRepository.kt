package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.ServiceCompany

class ServiceRepository(context: Context) {
    private val db = AppDatabase(context)

    fun getAllServices(): List<ServiceCompany> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_SERVICES, null, null, null, null, null, "name ASC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToService(it)) } }
    }

    fun addService(service: ServiceCompany): Boolean {
        val values = ContentValues().apply {
            put("name", service.name)
            put("type", service.type)
            put("address", service.address)
            put("phone", service.phone)
        }
        return db.writableDatabase.insert(AppDatabase.TABLE_SERVICES, null, values) > 0
    }

    fun updateService(service: ServiceCompany): Boolean {
        val values = ContentValues().apply {
            put("name", service.name)
            put("type", service.type)
            put("address", service.address)
            put("phone", service.phone)
        }
        return db.writableDatabase.update(
            AppDatabase.TABLE_SERVICES, values, "id = ?", arrayOf(service.id.toString())
        ) > 0
    }

    fun deleteService(id: Int): Boolean {
        return db.writableDatabase.delete(
            AppDatabase.TABLE_SERVICES, "id = ?", arrayOf(id.toString())
        ) > 0
    }

    fun searchServices(query: String): List<ServiceCompany> {
        val q = "%$query%"
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_SERVICES,
            null,
            "name LIKE ? OR type LIKE ? OR address LIKE ? OR phone LIKE ?",
            arrayOf(q, q, q, q),
            null, null, "name ASC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToService(it)) } }
    }

    private fun cursorToService(cursor: android.database.Cursor) = ServiceCompany(
        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
        name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
        type = cursor.getString(cursor.getColumnIndexOrThrow("type")),
        address = cursor.getString(cursor.getColumnIndexOrThrow("address")),
        phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
    )
}
