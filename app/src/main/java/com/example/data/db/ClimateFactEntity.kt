package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "climate_facts")
data class ClimateFactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val fact: String,
    val source: String,
    val category: String,
    val isFavorite: Boolean = false
)
