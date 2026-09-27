package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_locations")
data class LocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val region: String = "",
    val country: String = "",
    val countryCode: String = "",
    val latitude: Double,
    val longitude: Double,
    val timezone: String = "auto",
    val isSelected: Boolean = false,
    val isCurrentGps: Boolean = false,
    val cachedTemp: Double? = null,
    val cachedConditionCode: Int? = null,
    val cachedConditionText: String? = null,
    val cachedHigh: Double? = null,
    val cachedLow: Double? = null,
    val lastUpdated: Long = System.currentTimeMillis()
)
