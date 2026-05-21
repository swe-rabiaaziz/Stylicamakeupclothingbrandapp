package com.example.stylicamakeupclothingbrandapp.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "stylica.db"
        const val DATABASE_VERSION = 8

        // Table names
        const val TABLE_USERS = "users"
        const val TABLE_PRODUCTS = "products"
        const val TABLE_CART = "cart"
        const val TABLE_ADDRESSES = "addresses"
        const val TABLE_ORDERS = "orders"
        const val TABLE_ANNOUNCEMENTS = "announcements"
        const val TABLE_SERVICES = "services"
        const val TABLE_EMPLOYEES = "employees"
        const val TABLE_PAYMENTS = "payment_records"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                firstName TEXT DEFAULT '',
                lastName TEXT DEFAULT '',
                gender TEXT DEFAULT '',
                phone TEXT DEFAULT '',
                address TEXT DEFAULT '',
                domain TEXT DEFAULT '',
                dateOfRegistration TEXT DEFAULT '',
                role TEXT DEFAULT 'user'
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_PRODUCTS (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                imageUrl TEXT NOT NULL,
                description TEXT NOT NULL,
                price REAL NOT NULL,
                category TEXT DEFAULT 'Uncategorized',
                subCategory TEXT DEFAULT '',
                firstName TEXT DEFAULT '',
                lastName TEXT DEFAULT '',
                dateOfRegistration TEXT DEFAULT '',
                isFavorite INTEGER DEFAULT 0,
                isApproved INTEGER DEFAULT 1
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_ORDERS (
                id TEXT PRIMARY KEY,
                userId INTEGER NOT NULL,
                status TEXT DEFAULT 'Confirmed',
                total REAL NOT NULL,
                date TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_CART (
                productId TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                imageUrl TEXT NOT NULL,
                description TEXT NOT NULL,
                price REAL NOT NULL,
                category TEXT DEFAULT 'Uncategorized',
                isFavorite INTEGER DEFAULT 0,
                quantity INTEGER DEFAULT 1
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_ADDRESSES (
                id TEXT PRIMARY KEY,
                fullName TEXT NOT NULL,
                phone TEXT NOT NULL,
                addressLine1 TEXT NOT NULL,
                addressLine2 TEXT,
                city TEXT NOT NULL,
                state TEXT DEFAULT '',
                postalCode TEXT NOT NULL,
                country TEXT NOT NULL,
                type TEXT DEFAULT 'Home',
                isDefault INTEGER DEFAULT 0,
                deliveryInstructions TEXT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_ANNOUNCEMENTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                date TEXT NOT NULL,
                type TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_SERVICES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                address TEXT DEFAULT '',
                phone TEXT DEFAULT ''
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_EMPLOYEES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                firstName TEXT NOT NULL,
                lastName TEXT NOT NULL,
                role TEXT NOT NULL,
                dateJoined TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE $TABLE_PAYMENTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                orderId TEXT NOT NULL,
                userId TEXT NOT NULL,
                amount REAL NOT NULL,
                date TEXT NOT NULL,
                method TEXT NOT NULL,
                status TEXT NOT NULL
            )
        """.trimIndent())

        insertSampleProducts(db)
        insertSampleOrders(db)
        insertSampleAnnouncements(db)
        insertSampleServices(db)
        insertSampleEmployees(db)
        insertSamplePayments(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CART")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ADDRESSES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ORDERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ANNOUNCEMENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SERVICES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EMPLOYEES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PAYMENTS")
        onCreate(db)
    }

    private fun insertSampleAnnouncements(db: SQLiteDatabase) {
        val announcements = listOf(
            arrayOf("Summer Collection Launch", "Our new summer collection is now live! Explore the latest trends.", "2026-05-18", "Update"),
            arrayOf("Flash Sale: 20% Off", "Get 20% off on all makeup items this weekend only.", "2026-05-19", "Sale"),
            arrayOf("New Courier Partner", "We've partnered with FastDeliver for faster shipping.", "2026-05-15", "General")
        )
        announcements.forEach { a ->
            val values = android.content.ContentValues().apply {
                put("title", a[0])
                put("description", a[1])
                put("date", a[2])
                put("type", a[3])
            }
            db.insert(TABLE_ANNOUNCEMENTS, null, values)
        }
    }

    private fun insertSampleServices(db: SQLiteDatabase) {
        val services = listOf(
            arrayOf("FastDeliver Express", "Courier", "123 Logistic Way, NY", "+1-555-0101"),
            arrayOf("SecurePay Systems", "Payment", "456 Finance St, CA", "+1-555-0202"),
            arrayOf("Global Shipping Co", "Courier", "789 Port Ave, TX", "+1-555-0303"),
            arrayOf("SafeGuard Insurance", "Insurance", "321 Protection Blvd, IL", "+1-555-0404")
        )
        services.forEach { s ->
            val values = android.content.ContentValues().apply {
                put("name", s[0])
                put("type", s[1])
                put("address", s[2])
                put("phone", s[3])
            }
            db.insert(TABLE_SERVICES, null, values)
        }
    }

    private fun insertSampleEmployees(db: SQLiteDatabase) {
        val employees = listOf(
            arrayOf("John", "Doe", "Manager", "2025-01-10"),
            arrayOf("Jane", "Smith", "Staff", "2025-03-22"),
            arrayOf("Mike", "Ross", "Support", "2025-05-05")
        )
        employees.forEach { e ->
            val values = android.content.ContentValues().apply {
                put("firstName", e[0])
                put("lastName", e[1])
                put("role", e[2])
                put("dateJoined", e[3])
            }
            db.insert(TABLE_EMPLOYEES, null, values)
        }
    }

    private fun insertSampleOrders(db: SQLiteDatabase) {
        val orders = listOf(
            arrayOf("ORD101", "1", "Confirmed", "125.50", "2026-05-15"),
            arrayOf("ORD102", "1", "Delivered", "45.00", "2026-05-10"),
            arrayOf("ORD103", "1", "Shipped", "89.99", "2026-05-18")
        )
        orders.forEach { o ->
            val values = android.content.ContentValues().apply {
                put("id", o[0])
                put("userId", o[1].toInt())
                put("status", o[2])
                put("total", o[3].toDouble())
                put("date", o[4])
            }
            db.insert(TABLE_ORDERS, null, values)
        }
    }

    private fun insertSamplePayments(db: SQLiteDatabase) {
        val payments = listOf(
            arrayOf("ORD101", "125.50", "2026-05-15", "Visa", "Paid"),
            arrayOf("ORD102", "45.00", "2026-05-10", "MasterCard", "Paid"),
            arrayOf("ORD103", "89.99", "2026-05-18", "PayPal", "Pending")
        )
        payments.forEach { p ->
            val values = android.content.ContentValues().apply {
                put("orderId", p[0])
                put("amount", p[1].toDouble())
                put("date", p[2])
                put("method", p[3])
                put("status", p[4])
            }
            db.insert(TABLE_PAYMENTS, null, values)
        }
    }

    private fun insertSampleProducts(db: SQLiteDatabase) {
        val products = listOf(
            arrayOf("1", "Maybelline Fit Me Foundation", "https://images.unsplash.com/photo-1631214524020-7e18db9a8f92?w=400", "Lightweight foundation that matches skin tone and controls shine.", "12.99", "Makeup", "Foundation", "Admin", "User", "2026-05-10", "1"),
            arrayOf("2", "Urban Decay Naked Palette", "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400", "12 gorgeous neutral eyeshadow shades.", "54.00", "Makeup", "Eyeshadow", "Admin", "User", "2026-05-11", "1"),
            arrayOf("11", "Classic White T-Shirt", "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400", "Essential wardrobe staple made from premium cotton.", "19.99", "Clothing", "T-Shirts", "Admin", "User", "2026-05-12", "1"),
            arrayOf("14", "Floral Summer Dress", "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=400", "Breezy maxi dress with vibrant floral print.", "54.99", "Clothing", "Dresses", "Admin", "User", "2026-05-13", "1"),
            arrayOf("99", "Pending Quality Product", "https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400", "A new product waiting for moderator approval.", "25.00", "Makeup", "Blush", "Moderator", "Jane", "2026-05-19", "0")
        )

        products.forEach { p ->
            val values = android.content.ContentValues().apply {
                put("id", p[0])
                put("name", p[1])
                put("imageUrl", p[2])
                put("description", p[3])
                put("price", p[4].toDouble())
                put("category", p[5])
                put("subCategory", p[6])
                put("firstName", p[7])
                put("lastName", p[8])
                put("dateOfRegistration", p[9])
                put("isFavorite", 0)
                put("isApproved", p[10].toInt())
            }
            db.insertWithOnConflict(TABLE_PRODUCTS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }
}