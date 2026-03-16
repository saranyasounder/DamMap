package com.example.dammap.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// DAO (Data Access Object) for accessing the favorite_places table in the Room database.
// This interface defines all database operations related to user favorite locations.
@Dao
interface FavoritePlaceDao {

    // Returns all favorite places for a specific user.
    // Results are ordered alphabetically by place name.
    @Query("SELECT * FROM favorite_places WHERE userId = :userId ORDER BY placeName ASC")
    suspend fun getFavoritesForUser(userId: String): List<FavoritePlace>

    // Checks if a specific place is already saved as a favorite for the user.
    // Returns true if it exists, false otherwise.
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_places WHERE userId = :userId AND placeName = :placeName)")
    suspend fun isFavorite(userId: String, placeName: String): Boolean

    // Inserts a favorite place into the database.
    // If the same place already exists for that user, it replaces the existing entry.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(place: FavoritePlace)

    // Deletes a specific favorite place for a specific user.
    @Query("DELETE FROM favorite_places WHERE userId = :userId AND placeName = :placeName")
    suspend fun deleteByUserAndPlace(userId: String, placeName: String)

    // Removes all favorite places associated with a specific user.
    // Useful when clearing user data or resetting favorites.
    @Query("DELETE FROM favorite_places WHERE userId = :userId")
    suspend fun clearFavoritesForUser(userId: String)
}