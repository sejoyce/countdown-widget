package com.countdown.widget.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.countdown.widget.CARD_COLORS
import com.countdown.widget.CountdownWidget
import com.countdown.widget.R
import com.countdown.widget.data.Event
import com.countdown.widget.data.EventDatabase
import com.countdown.widget.databinding.ActivityAddEventBinding
import kotlinx.coroutines.launch
import java.util.Calendar

class AddEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEventBinding
    private val calendar = Calendar.getInstance().also { it.add(Calendar.DAY_OF_YEAR, 30) }
    private var colorIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateDateTimeDisplay()

        binding.btnPickDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, day)
                    updateDateTimeDisplay()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.btnPickTime.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    updateDateTimeDisplay()
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()
        }

        // Cycle through card colors
        val colorSwatches = listOf(
            binding.color0, binding.color1, binding.color2,
            binding.color3, binding.color4, binding.color5
        )
        colorSwatches.forEachIndexed { i, view ->
            view.setBackgroundColor(CARD_COLORS[i])
            view.setOnClickListener {
                colorIndex = i
                colorSwatches.forEach { it.scaleX = 1f; it.scaleY = 1f }
                view.scaleX = 1.25f
                view.scaleY = 1.25f
            }
        }
        colorSwatches[0].scaleX = 1.25f
        colorSwatches[0].scaleY = 1.25f

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            if (name.isEmpty()) {
                binding.etName.error = "Please enter an event name"
                return@setOnClickListener
            }
            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                Toast.makeText(this, "Please pick a future date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val event = Event(
                name = name,
                targetTimeMs = calendar.timeInMillis,
                colorIndex = colorIndex
            )
            lifecycleScope.launch {
                EventDatabase.getDatabase(this@AddEventActivity).eventDao().insert(event)
                refreshWidgets()
                finish()
            }
        }

        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun updateDateTimeDisplay() {
        val sdf = java.text.SimpleDateFormat("EEE, MMM d yyyy", java.util.Locale.getDefault())
        val stf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
        binding.tvDate.text = sdf.format(calendar.time)
        binding.tvTime.text = stf.format(calendar.time)
    }

    private fun refreshWidgets() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, CountdownWidget::class.java))
        if (ids.isNotEmpty()) {
            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                setPackage(packageName)
            }
            sendBroadcast(intent)
        }
    }
}
