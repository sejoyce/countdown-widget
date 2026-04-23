package com.countdown.widget.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val targetTimeMs: Long,   // epoch millis
    val colorIndex: Int = 0   // for card color variety
)
