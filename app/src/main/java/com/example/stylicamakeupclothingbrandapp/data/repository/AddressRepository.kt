package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.Address

class AddressRepository(context: Context) {

    private val db = AppDatabase(context)

    fun getAllAddresses(): List<Address> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_ADDRESSES, null, null, null, null, null, null
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToAddress(it)) } }
    }

    fun saveAddress(address: Address) {
        val values = ContentValues().apply {
            put("id", address.id)
            put("fullName", address.fullName)
            put("phone", address.phone)
            put("addressLine1", address.addressLine1)
            put("addressLine2", address.addressLine2)
            put("city", address.city)
            put("state", address.state)
            put("postalCode", address.postalCode)
            put("country", address.country)
            put("type", address.type)
            put("isDefault", if (address.isDefault) 1 else 0)
            put("deliveryInstructions", address.deliveryInstructions)
        }
        db.writableDatabase.insertWithOnConflict(
            AppDatabase.TABLE_ADDRESSES, null, values,
            android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun deleteAddress(id: String) {
        db.writableDatabase.delete(AppDatabase.TABLE_ADDRESSES, "id = ?", arrayOf(id))
    }

    fun getDefaultAddress(): Address? {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_ADDRESSES, null, "isDefault = 1", null, null, null, null
        )
        return cursor.use { if (it.moveToFirst()) cursorToAddress(it) else null }
    }

    private fun cursorToAddress(cursor: android.database.Cursor) = Address(
        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
        fullName = cursor.getString(cursor.getColumnIndexOrThrow("fullName")),
        phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
        addressLine1 = cursor.getString(cursor.getColumnIndexOrThrow("addressLine1")),
        addressLine2 = cursor.getString(cursor.getColumnIndexOrThrow("addressLine2")),
        city = cursor.getString(cursor.getColumnIndexOrThrow("city")),
        state = cursor.getString(cursor.getColumnIndexOrThrow("state")),
        postalCode = cursor.getString(cursor.getColumnIndexOrThrow("postalCode")),
        country = cursor.getString(cursor.getColumnIndexOrThrow("country")),
        type = cursor.getString(cursor.getColumnIndexOrThrow("type")),
        isDefault = cursor.getInt(cursor.getColumnIndexOrThrow("isDefault")) == 1,
        deliveryInstructions = cursor.getString(cursor.getColumnIndexOrThrow("deliveryInstructions"))
    )
}