
package com.example.secureauth

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "SecureAuth.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_PHONE = "phone"
        const val COL_EMAIL = "email"
        const val COL_PASSWORD = "password"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_USERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL UNIQUE,
                $COL_EMAIL TEXT NOT NULL UNIQUE,
                $COL_PASSWORD TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    fun registerUser(
        name: String,
        phone: String,
        email: String,
        password: String
    ): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_PHONE, phone)
            put(COL_EMAIL, email)
            put(COL_PASSWORD, password)
        }

        return try {
            db.insertOrThrow(TABLE_USERS, null, values) != -1L
        } catch (e: Exception) {
            false
        }
    }

    fun isEmailOrPhoneExists(
        email: String,
        phone: String
    ): Boolean {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT $COL_ID FROM $TABLE_USERS WHERE $COL_EMAIL = ? OR $COL_PHONE = ?",
            arrayOf(email, phone)
        )

        val exists = cursor.moveToFirst()
        cursor.close()

        return exists
    }

    fun loginUser(
        emailOrPhone: String,
        password: String
    ): Boolean {

        val db = readableDatabase

        val cursor = db.rawQuery(
            """
            SELECT $COL_ID FROM $TABLE_USERS
            WHERE ($COL_EMAIL = ? OR $COL_PHONE = ?)
            AND $COL_PASSWORD = ?
            """.trimIndent(),
            arrayOf(emailOrPhone, emailOrPhone, password)
        )

        val success = cursor.moveToFirst()
        cursor.close()

        return success
    }
}
