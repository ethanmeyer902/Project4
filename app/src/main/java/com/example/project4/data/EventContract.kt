package com.example.project4.data

import android.net.Uri
import android.provider.BaseColumns

object EventContract {
    const val AUTHORITY = "com.example.project4.provider"
    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/events")

    object EventEntry : BaseColumns {
        const val TABLE_NAME = "events"
        const val COLUMN_TITLE = "title"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_DATE = "date"
        const val COLUMN_TIME = "time"
        const val COLUMN_TIMESTAMP = "timestamp"
    }
}