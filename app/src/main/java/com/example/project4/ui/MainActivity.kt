package com.example.project4.ui

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.project4.R
import com.example.project4.data.EventContract
import com.example.project4.notification.EventAlarmReceiver
import com.example.project4.notification.NotificationHelper
import com.example.project4.util.DateTimeUtils

class MainActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var spinnerDate: Spinner
    private lateinit var spinnerTime: Spinner
    private lateinit var btnSave: Button

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(
                this,
                "Notifications are disabled. Event will save, but reminder may not appear.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        NotificationHelper.createNotificationChannel(this)
        askForNotificationPermission()

        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        spinnerDate = findViewById(R.id.spinnerDate)
        spinnerTime = findViewById(R.id.spinnerTime)
        btnSave = findViewById(R.id.btnSave)

        setupSpinners()

        btnSave.setOnClickListener {
            saveEvent()
        }
    }

    private fun setupSpinners() {
        val dates = DateTimeUtils.generateNext30Dates()
        val times = DateTimeUtils.generate15MinuteIntervals()

        val dateAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            dates
        )
        dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDate.adapter = dateAdapter

        val timeAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            times
        )
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTime.adapter = timeAdapter
    }

    private fun saveEvent() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val date = spinnerDate.selectedItem.toString()
        val time = spinnerTime.selectedItem.toString()

        if (title.isEmpty()) {
            etTitle.error = "Title is required"
            etTitle.requestFocus()
            return
        }

        if (description.isEmpty()) {
            etDescription.error = "Description is required"
            etDescription.requestFocus()
            return
        }

        val triggerAtMillis = DateTimeUtils.toMillis(date, time)

        if (triggerAtMillis <= System.currentTimeMillis()) {
            Toast.makeText(this, "Please select a future time", Toast.LENGTH_SHORT).show()
            return
        }

        val values = ContentValues().apply {
            put(EventContract.EventEntry.COLUMN_TITLE, title)
            put(EventContract.EventEntry.COLUMN_DESCRIPTION, description)
            put(EventContract.EventEntry.COLUMN_DATE, date)
            put(EventContract.EventEntry.COLUMN_TIME, time)
            put(EventContract.EventEntry.COLUMN_TIMESTAMP, triggerAtMillis)
        }

        val uri = contentResolver.insert(EventContract.CONTENT_URI, values)

        if (uri != null) {
            scheduleAlarm(title, description, triggerAtMillis)
            Toast.makeText(this, "Event saved and scheduled", Toast.LENGTH_SHORT).show()
            clearForm()
        } else {
            Toast.makeText(this, "Failed to save event", Toast.LENGTH_SHORT).show()
        }
    }

    private fun scheduleAlarm(title: String, description: String, triggerAtMillis: Long) {
        val intent = Intent(this, EventAlarmReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("description", description)
        }

        val requestCode = triggerAtMillis.toInt()

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                Toast.makeText(
                    this,
                    "Exact alarm permission not granted. Opening settings.",
                    Toast.LENGTH_LONG
                ).show()

                val settingsIntent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(settingsIntent)

                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun clearForm() {
        etTitle.text.clear()
        etDescription.text.clear()
        spinnerDate.setSelection(0)
        spinnerTime.setSelection(0)
    }

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}