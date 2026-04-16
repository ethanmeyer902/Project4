package com.example.project4.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateTimeUtils {

    private val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.US)
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)

    fun generateNext30Dates(): List<String> {
        val dates = mutableListOf<String>()
        val calendar = Calendar.getInstance()

        repeat(30) {
            dates.add(dateFormat.format(calendar.time))
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return dates
    }

    fun generate15MinuteIntervals(): List<String> {
        val times = mutableListOf<String>()
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
        }

        repeat(96) {
            times.add(timeFormat.format(calendar.time))
            calendar.add(Calendar.MINUTE, 15)
        }

        return times
    }

    fun toMillis(date: String, time: String): Long {
        val dateParts = date.split("/")
        val month = dateParts[0].toInt() - 1
        val day = dateParts[1].toInt()
        val year = dateParts[2].toInt()

        val timeParts = time.split(" ")
        val hm = timeParts[0].split(":")
        var hour = hm[0].toInt()
        val minute = hm[1].toInt()
        val amPm = timeParts[1]

        if (amPm == "PM" && hour != 12) hour += 12
        if (amPm == "AM" && hour == 12) hour = 0

        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return calendar.timeInMillis
    }
}