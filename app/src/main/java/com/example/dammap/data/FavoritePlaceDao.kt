package com.example.dammap.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FavoritePlaceDao {

    @Query("SELECT * FROM favorite_places WHERE userId = :userId ORDER BY placeName ASC")
    suspend fun getFavoritesForUser(userId: String): List<FavoritePlace>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_places WHERE userId = :userId AND placeName = :placeName)")
    suspend fun isFavorite(userId: String, placeName: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(place: FavoritePlace)

    @Query("DELETE FROM favorite_places WHERE userId = :userId AND placeName = :placeName")
    suspend fun deleteByUserAndPlace(userId: String, placeName: String)

    @Query("DELETE FROM favorite_places WHERE userId = :userId")
    suspend fun clearFavoritesForUser(userId: String)
}