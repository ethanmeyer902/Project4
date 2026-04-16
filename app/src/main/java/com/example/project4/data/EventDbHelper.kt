package com.example.project4.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class EventDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE ${EventContract.EventEntry.TABLE_NAME} (
                ${android.provider.BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${EventContract.EventEntry.COLUMN_TITLE} TEXT NOT NULL,
                ${EventContract.EventEntry.COLUMN_DESCRIPTION} TEXT NOT NULL,
                ${EventContract.EventEntry.COLUMN_DATE} TEXT NOT NULL,
                ${EventContract.EventEntry.COLUMN_TIME} TEXT NOT NULL,
                ${EventContract.EventEntry.COLUMN_TIMESTAMP} INTEGER NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${EventContract.EventEntry.TABLE_NAME}")
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "events.db"
        private const val DATABASE_VERSION = 1
    }
}