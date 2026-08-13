package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "green_tips")
data class GreenTipEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val actionTip: String,
    val impactLevel: String,
    val category: String,
    val isFavorite: Boolean = false
)
