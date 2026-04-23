package com.countdown.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.countdown.widget.data.Event
import com.countdown.widget.data.EventDatabase
import com.countdown.widget.databinding.ActivityMainBinding
import com.countdown.widget.ui.AddEventActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: EventAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = EventAdapter(
            onDelete = { event ->
                lifecycleScope.launch {
                    EventDatabase.getDatabase(this@MainActivity).eventDao().deleteById(event.id)
                    refreshWidgets()
                }
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddEventActivity::class.java))
        }

        lifecycleScope.launch {
            EventDatabase.getDatabase(this@MainActivity)
                .eventDao()
                .getAllEvents()
                .collectLatest { events ->
                    adapter.submitList(events)
                    binding.emptyState.visibility = if (events.isEmpty()) View.VISIBLE else View.GONE
                }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshWidgets()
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

val CARD_COLORS = listOf(
    0xFFFF6B6B.toInt(),
    0xFF4ECDC4.toInt(),
    0xFFFFD93D.toInt(),
    0xFF6C63FF.toInt(),
    0xFFFF9A3C.toInt(),
    0xFF2ECC71.toInt(),
)

class EventAdapter(
    private val onDelete: (Event) -> Unit
) : RecyclerView.Adapter<EventAdapter.ViewHolder>() {

    private var events: List<Event> = emptyList()

    fun submitList(list: List<Event>) {
        events = list
        notifyDataSetChanged()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: View = view.findViewById(R.id.card)
        val name: TextView = view.findViewById(R.id.eventName)
        val date: TextView = view.findViewById(R.id.eventDate)
        val days: TextView = view.findViewById(R.id.days)
        val hours: TextView = view.findViewById(R.id.hours)
        val minutes: TextView = view.findViewById(R.id.minutes)
        val deleteBtn: View = view.findViewById(R.id.deleteBtn)
        val doneLabel: TextView = view.findViewById(R.id.doneLabel)
        val countdownGrid: View = view.findViewById(R.id.countdownGrid)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_event, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val event = events[position]
        val color = CARD_COLORS[event.colorIndex % CARD_COLORS.size]
        holder.card.setBackgroundColor(color)
        holder.name.text = event.name

        val sdf = java.text.SimpleDateFormat("MMM d, yyyy  h:mm a", java.util.Locale.getDefault())
        holder.date.text = sdf.format(java.util.Date(event.targetTimeMs))

        val diff = event.targetTimeMs - System.currentTimeMillis()
        if (diff <= 0) {
            holder.countdownGrid.visibility = View.GONE
            holder.doneLabel.visibility = View.VISIBLE
        } else {
            holder.countdownGrid.visibility = View.VISIBLE
            holder.doneLabel.visibility = View.GONE
            val d = TimeUnit.MILLISECONDS.toDays(diff)
            val h = TimeUnit.MILLISECONDS.toHours(diff) % 24
            val m = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
            holder.days.text = "%02d".format(abs(d))
            holder.hours.text = "%02d".format(abs(h))
            holder.minutes.text = "%02d".format(abs(m))
        }

        holder.deleteBtn.setOnClickListener { onDelete(event) }
    }

    override fun getItemCount() = events.size
}
