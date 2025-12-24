package com.williamkanyensha.myrecipefinder.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.williamkanyensha.myrecipefinder.database.entities.FavoriteEntity;
import java.util.List;

/**
 * Data Access Object for Favorite entities
 * Provides methods for managing favorite recipes
 */
@Dao
public interface FavoriteDao {
    
    /**
     * Insert a new favorite
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertFavorite(FavoriteEntity favorite);
    
    /**
     * Insert multiple favorites
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertFavorites(List<FavoriteEntity> favorites);
    
    /**
     * Update favorite
     */
    @Update
    void updateFavorite(FavoriteEntity favorite);
    
    /**
     * Delete favorite
     */
    @Delete
    void deleteFavorite(FavoriteEntity favorite);
    
    /**
     * Check if recipe is favorited
     */
    @Query("SELECT COUNT(*) FROM favorites WHERE recipeId = :recipeId AND userId = :userId")
    int isFavorited(int recipeId, String userId);
    
    /**
     * Get all favorites for a user
     */
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY timestamp DESC")
    LiveData<List<FavoriteEntity>> getFavoritesByUser(String userId);
    
    /**
     * Get favorites (non-live data)
     */
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY timestamp DESC")
    List<FavoriteEntity> getFavoritesByUserSync(String userId);
    
    /**
     * Get favorite by recipe ID and user
     */
    @Query("SELECT * FROM favorites WHERE recipeId = :recipeId AND userId = :userId")
    FavoriteEntity getFavorite(int recipeId, String userId);
    
    /**
     * Delete favorite by recipe ID and user
     */
    @Query("DELETE FROM favorites WHERE recipeId = :recipeId AND userId = :userId")
    void deleteFavoriteByRecipeId(int recipeId, String userId);
    
    /**
     * Delete all favorites for a user
     */
    @Query("DELETE FROM favorites WHERE userId = :userId")
    void deleteFavoritesByUser(String userId);
    
    /**
     * Get unsynced favorites
     */
    @Query("SELECT * FROM favorites WHERE syncStatus = 'pending' OR syncStatus = 'failed'")
    List<FavoriteEntity> getUnsyncedFavorites();
    
    /**
     * Mark favorites as synced
     */
    @Query("UPDATE favorites SET synced = 1, syncStatus = 'synced' WHERE id IN (:favoriteIds)")
    void markFavoritesAsSynced(List<Integer> favoriteIds);
    
    /**
     * Get count of favorites
     */
    @Query("SELECT COUNT(*) FROM favorites WHERE userId = :userId")
    int getFavoriteCount(String userId);
    
    /**
     * Delete all favorites
     */
    @Query("DELETE FROM favorites")
    void deleteAllFavorites();
    
    /**
     * Mark favorite as synced by recipe and user
     */
    @Query("UPDATE favorites SET syncStatus = 'synced', synced = 1 WHERE recipeId = :recipeId AND userId = :userId")
    void markFavoriteSynced(int recipeId, String userId);
    
    /**
     * Sync Firebase favorites to local database
     * Called when online to pull favorites from Firebase
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void syncFromFirebase(List<FavoriteEntity> favorites);
    
    /**
     * Check if recipe is favorite for user
     */
    @Query("SELECT * FROM favorites WHERE recipeId = :recipeId AND userId = :userId LIMIT 1")
    FavoriteEntity getFavoriteForUser(int recipeId, String userId);
    
    /**
     * Delete all favorites for a specific user
     */
    @Query("DELETE FROM favorites WHERE userId = :userId")
    void deleteAllFavoritesForUser(String userId);
}
