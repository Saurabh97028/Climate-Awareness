package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface GreenTipDao {
    @Query("SELECT * FROM green_tips")
    suspend fun getAllTips(): List<GreenTipEntity>

    @Query("SELECT * FROM green_tips ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomTip(): GreenTipEntity?

    @Query("SELECT * FROM green_tips WHERE isFavorite = 1")
    suspend fun getFavoriteTips(): List<GreenTipEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tips: List<GreenTipEntity>)

    @Query("UPDATE green_tips SET isFavorite = :isFav WHERE id = :id")
    suspend fun setFavorite(id: Int, isFav: Boolean)

    @Query("SELECT COUNT(*) FROM green_tips")
    suspend fun getCount(): Int
}
