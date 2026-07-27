package com.example.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "set_records")
data class SetRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,            // e.g. "2026-07-27"
    val timeSession: String,     // "12:01 PM", "4:30 PM", "9:30 AM", "2:00 PM"
    val setIndex: String,        // e.g. "1636.31"
    val setValue: String,        // e.g. "51195.33"
    val twodResult: String,      // e.g. "15"
    val modernNumber: String = "",
    val internetNumber: String = "",
    @ColumnInfo(defaultValue = "")
    val twNumber: String = "",   // e.g. "44" for 9:30 AM TW or 2:00 PM 05:29 PM
    val isManual: Boolean = false, // True if typed manually
    val note: String = "",         // Remarks or status description
    val timestamp: Long = System.currentTimeMillis()
)
