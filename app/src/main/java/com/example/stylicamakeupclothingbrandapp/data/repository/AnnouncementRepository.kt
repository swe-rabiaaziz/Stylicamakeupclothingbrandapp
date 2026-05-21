package com.example.stylicamakeupclothingbrandapp.data.repository

import android.content.ContentValues
import android.content.Context
import com.example.stylicamakeupclothingbrandapp.data.db.AppDatabase
import com.example.stylicamakeupclothingbrandapp.data.models.Announcement

class AnnouncementRepository(context: Context) {
    private val db = AppDatabase(context)

    fun getAllAnnouncements(): List<Announcement> {
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_ANNOUNCEMENTS, null, null, null, null, null, "date DESC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToAnnouncement(it)) } }
    }

    fun addAnnouncement(announcement: Announcement): Boolean {
        val values = ContentValues().apply {
            put("title", announcement.title)
            put("description", announcement.description)
            put("date", announcement.date)
            put("type", announcement.type)
        }
        return db.writableDatabase.insert(AppDatabase.TABLE_ANNOUNCEMENTS, null, values) > 0
    }

    fun updateAnnouncement(announcement: Announcement): Boolean {
        val values = ContentValues().apply {
            put("title", announcement.title)
            put("description", announcement.description)
            put("date", announcement.date)
            put("type", announcement.type)
        }
        return db.writableDatabase.update(
            AppDatabase.TABLE_ANNOUNCEMENTS, values, "id = ?", arrayOf(announcement.id.toString())
        ) > 0
    }

    fun deleteAnnouncement(id: Int): Boolean {
        return db.writableDatabase.delete(
            AppDatabase.TABLE_ANNOUNCEMENTS, "id = ?", arrayOf(id.toString())
        ) > 0
    }

    fun searchAnnouncements(query: String): List<Announcement> {
        val q = "%$query%"
        val cursor = db.readableDatabase.query(
            AppDatabase.TABLE_ANNOUNCEMENTS,
            null,
            "date LIKE ? OR type LIKE ? OR title LIKE ? OR description LIKE ?",
            arrayOf(q, q, q, q),
            null, null, "date DESC"
        )
        return cursor.use { buildList { while (it.moveToNext()) add(cursorToAnnouncement(it)) } }
    }

    private fun cursorToAnnouncement(cursor: android.database.Cursor) = Announcement(
        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
        title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
        description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
        date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
        type = cursor.getString(cursor.getColumnIndexOrThrow("type"))
    )
}
