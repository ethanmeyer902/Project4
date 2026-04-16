package com.example.project4.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.SQLException
import android.net.Uri

class EventProvider : ContentProvider() {

    private lateinit var dbHelper: EventDbHelper

    override fun onCreate(): Boolean {
        dbHelper = EventDbHelper(requireNotNull(context))
        return true
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (uriMatcher.match(uri) != EVENTS) {
            throw IllegalArgumentException("Insertion not supported for URI: $uri")
        }

        val db = dbHelper.writableDatabase
        val id = db.insert(EventContract.EventEntry.TABLE_NAME, null, values)

        if (id == -1L) {
            throw SQLException("Failed to insert row into $uri")
        }

        val returnUri = ContentUris.withAppendedId(EventContract.CONTENT_URI, id)
        context?.contentResolver?.notifyChange(uri, null)
        return returnUri
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val db = dbHelper.readableDatabase

        return when (uriMatcher.match(uri)) {
            EVENTS -> {
                val cursor = db.query(
                    EventContract.EventEntry.TABLE_NAME,
                    projection,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    sortOrder
                )
                cursor.setNotificationUri(context?.contentResolver, uri)
                cursor
            }

            EVENT_ID -> {
                val id = uri.lastPathSegment
                val cursor = db.query(
                    EventContract.EventEntry.TABLE_NAME,
                    projection,
                    "${android.provider.BaseColumns._ID}=?",
                    arrayOf(id),
                    null,
                    null,
                    sortOrder
                )
                cursor.setNotificationUri(context?.contentResolver, uri)
                cursor
            }

            else -> throw IllegalArgumentException("Query not supported for URI: $uri")
        }
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val db = dbHelper.writableDatabase

        val rowsDeleted = when (uriMatcher.match(uri)) {
            EVENTS -> db.delete(EventContract.EventEntry.TABLE_NAME, selection, selectionArgs)
            EVENT_ID -> {
                val id = uri.lastPathSegment
                db.delete(
                    EventContract.EventEntry.TABLE_NAME,
                    "${android.provider.BaseColumns._ID}=?",
                    arrayOf(id)
                )
            }

            else -> throw IllegalArgumentException("Delete not supported for URI: $uri")
        }

        if (rowsDeleted != 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }

        return rowsDeleted
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        val db = dbHelper.writableDatabase

        val rowsUpdated = when (uriMatcher.match(uri)) {
            EVENTS -> db.update(
                EventContract.EventEntry.TABLE_NAME,
                values,
                selection,
                selectionArgs
            )

            EVENT_ID -> {
                val id = uri.lastPathSegment
                db.update(
                    EventContract.EventEntry.TABLE_NAME,
                    values,
                    "${android.provider.BaseColumns._ID}=?",
                    arrayOf(id)
                )
            }

            else -> throw IllegalArgumentException("Update not supported for URI: $uri")
        }

        if (rowsUpdated != 0) {
            context?.contentResolver?.notifyChange(uri, null)
        }

        return rowsUpdated
    }

    override fun getType(uri: Uri): String {
        return when (uriMatcher.match(uri)) {
            EVENTS -> "vnd.android.cursor.dir/${EventContract.AUTHORITY}.${EventContract.EventEntry.TABLE_NAME}"
            EVENT_ID -> "vnd.android.cursor.item/${EventContract.AUTHORITY}.${EventContract.EventEntry.TABLE_NAME}"
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
    }

    companion object {
        private const val EVENTS = 100
        private const val EVENT_ID = 101

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(EventContract.AUTHORITY, "events", EVENTS)
            addURI(EventContract.AUTHORITY, "events/#", EVENT_ID)
        }
    }
}