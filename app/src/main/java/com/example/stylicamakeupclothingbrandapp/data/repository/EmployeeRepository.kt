package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.Employee

class EmployeeRepository(context: Context) {
    private val db = AppDatabase(context)

    fun getAllEmployees(): List<Employee> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_EMPLOYEES, null, null, null, null, null, "firstName ASC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToEmployee(it)) } }
    }

    fun addEmployee(employee: Employee): Boolean {
        val values = ContentValues().apply {
            put("firstName", employee.firstName)
            put("lastName", employee.lastName)
            put("role", employee.role)
            put("dateJoined", employee.dateJoined)
        }
        return db.writableDatabase.insert(AppDatabase.TABLE_EMPLOYEES, null, values) > 0
    }

    fun updateEmployee(employee: Employee): Boolean {
        val values = ContentValues().apply {
            put("firstName", employee.firstName)
            put("lastName", employee.lastName)
            put("role", employee.role)
            put("dateJoined", employee.dateJoined)
        }
        return db.writableDatabase.update(
            AppDatabase.TABLE_EMPLOYEES, values, "id = ?", arrayOf(employee.id.toString())
        ) > 0
    }

    fun deleteEmployee(id: Int): Boolean {
        return db.writableDatabase.delete(
            AppDatabase.TABLE_EMPLOYEES, "id = ?", arrayOf(id.toString())
        ) > 0
    }

    fun searchEmployees(query: String): List<Employee> {
        val q = "%$query%"
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_EMPLOYEES, null,
            "CAST(id AS TEXT) LIKE ? OR firstName LIKE ? OR lastName LIKE ? OR role LIKE ?",
            arrayOf(q, q, q, q),
            null, null, "firstName ASC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToEmployee(it)) } }
    }

    private fun cursorToEmployee(cursor: android.database.Cursor) = Employee(
        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
        firstName = cursor.getString(cursor.getColumnIndexOrThrow("firstName")),
        lastName = cursor.getString(cursor.getColumnIndexOrThrow("lastName")),
        role = cursor.getString(cursor.getColumnIndexOrThrow("role")),
        dateJoined = cursor.getString(cursor.getColumnIndexOrThrow("dateJoined"))
    )
}
