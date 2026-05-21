package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.User

class UserRepository(context: Context) {

    private val db = AppDatabase(context)

    fun registerUser(user: User): Boolean {
        return try {
            val values = ContentValues().apply {
                put("username", user.username)
                put("password", user.password)
                put("firstName", user.firstName)
                put("lastName", user.lastName)
                put("gender", user.gender)
                put("phone", user.phone)
                put("address", user.address)
                put("domain", user.domain)
                put("dateOfRegistration", user.dateOfRegistration)
                put("role", user.role)
            }
            db.writableDatabase.insertOrThrow(AppDatabase.TABLE_USERS, null, values)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun loginUser(username: String, password: String): User? {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_USERS,
            null,
            "username = ? AND password = ?",
            arrayOf(username, password),
            null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) cursorToUser(it) else null
        }
    }

    fun getUserByUsername(username: String): User? {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_USERS, null, "username = ?", arrayOf(username), null, null, null
        )
        return cursor.use { if (it.moveToFirst()) cursorToUser(it) else null }
    }

    fun getAllUsers(): List<User> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_USERS, null, null, null, null, null, null
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToUser(it)) } }
    }

    fun updateUser(user: User): Boolean {
        val values = ContentValues().apply {
            put("firstName", user.firstName)
            put("lastName", user.lastName)
            put("gender", user.gender)
            put("phone", user.phone)
            put("address", user.address)
            put("domain", user.domain)
            put("role", user.role)
        }
        val rows = db.writableDatabase.update(
            AppDatabase.TABLE_USERS, values, "id = ?", arrayOf(user.id.toString())
        )
        return rows > 0
    }

    fun deleteUser(id: Int): Boolean {
        return db.writableDatabase.delete(
            AppDatabase.TABLE_USERS, "id = ?", arrayOf(id.toString())
        ) > 0
    }

    fun searchUsers(query: String): List<User> {
        val q = "%$query%"
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_USERS,
            null,
            "username LIKE ? OR firstName LIKE ? OR lastName LIKE ? OR domain LIKE ? OR role LIKE ? OR dateOfRegistration LIKE ?",
            arrayOf(q, q, q, q, q, q),
            null, null, "username ASC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToUser(it)) } }
    }

    private fun cursorToUser(cursor: android.database.Cursor): User {
        return User(
            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
            username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
            password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
            firstName = cursor.getString(cursor.getColumnIndexOrThrow("firstName")),
            lastName = cursor.getString(cursor.getColumnIndexOrThrow("lastName")),
            gender = cursor.getString(cursor.getColumnIndexOrThrow("gender")),
            phone = cursor.getString(cursor.getColumnIndexOrThrow("phone")),
            address = cursor.getString(cursor.getColumnIndexOrThrow("address")),
            domain = cursor.getString(cursor.getColumnIndexOrThrow("domain")),
            dateOfRegistration = cursor.getString(cursor.getColumnIndexOrThrow("dateOfRegistration")),
            role = cursor.getString(cursor.getColumnIndexOrThrow("role"))
        )
    }
}