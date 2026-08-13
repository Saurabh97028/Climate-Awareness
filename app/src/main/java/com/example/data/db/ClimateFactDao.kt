package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ClimateFactDao {
    @Query("SELECT * FROM climate_facts")
    suspend fun getAllFacts(): List<ClimateFactEntity>

    @Query("SELECT * FROM climate_facts ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomFact(): ClimateFactEntity?

    @Query("SELECT * FROM climate_facts WHERE isFavorite = 1")
    suspend fun getFavoriteFacts(): List<ClimateFactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(facts: List<ClimateFactEntity>)

    @Query("UPDATE climate_facts SET isFavorite = :isFav WHERE id = :id")
    suspend fun setFavorite(id: Int, isFav: Boolean)

    @Query("SELECT COUNT(*) FROM climate_facts")
    suspend fun getCount(): Int
}
