package com.williamkanyensha.myrecipefinder.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.williamkanyensha.myrecipefinder.database.entities.RecipeEntity;
import java.util.List;

/**
 * Data Access Object for Recipe entities
 * Provides methods for database operations on recipes
 */
@Dao
public interface RecipeDao {
    
    /**
     * Insert a new recipe (or replace if exists)
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRecipe(RecipeEntity recipe);
    
    /**
     * Insert multiple recipes
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRecipes(List<RecipeEntity> recipes);
    
    /**
     * Update existing recipe
     */
    @Update
    void updateRecipe(RecipeEntity recipe);
    
    /**
     * Delete a recipe
     */
    @Delete
    void deleteRecipe(RecipeEntity recipe);
    
    /**
     * Get recipe by ID
     */
    @Query("SELECT * FROM recipes WHERE id = :recipeId")
    LiveData<RecipeEntity> getRecipeById(int recipeId);
    
    /**
     * Get recipe by ID (non-live data version for immediate access)
     */
    @Query("SELECT * FROM recipes WHERE id = :recipeId")
    RecipeEntity getRecipeByIdSync(int recipeId);
    
    /**
     * Get all recipes
     */
    @Query("SELECT * FROM recipes ORDER BY lastUpdated DESC")
    LiveData<List<RecipeEntity>> getAllRecipes();
    
    /**
     * Get all recipes (non-live data)
     */
    @Query("SELECT * FROM recipes ORDER BY lastUpdated DESC")
    List<RecipeEntity> getAllRecipesSync();
    
    /**
     * Search recipes by title
     */
    @Query("SELECT * FROM recipes WHERE title LIKE '%' || :query || '%' ORDER BY lastUpdated DESC")
    LiveData<List<RecipeEntity>> searchRecipesByTitle(String query);
    
    /**
     * Get recipes by user ID
     */
    @Query("SELECT * FROM recipes WHERE userId = :userId ORDER BY lastUpdated DESC")
    LiveData<List<RecipeEntity>> getRecipesByUserId(String userId);
    
    /**
     * Get unsync ed recipes
     */
    @Query("SELECT * FROM recipes WHERE syncStatus = 'pending' OR syncStatus = 'failed'")
    List<RecipeEntity> getUnsyncedRecipes();
    
    /**
     * Mark recipes as synced
     */
    @Query("UPDATE recipes SET synced = 1, syncStatus = 'synced' WHERE id IN (:recipeIds)")
    void markRecipesAsSynced(List<Integer> recipeIds);
    
    /**
     * Delete all recipes
     */
    @Query("DELETE FROM recipes")
    void deleteAllRecipes();
    
    /**
     * Get count of recipes
     */
    @Query("SELECT COUNT(*) FROM recipes")
    int getRecipeCount();
    
    /**
     * Get recipes added in last N days
     */
    @Query("SELECT * FROM recipes WHERE timestamp > :timeInMs ORDER BY lastUpdated DESC")
    LiveData<List<RecipeEntity>> getRecentRecipes(long timeInMs);
    
    /**
     * Get recipes by user ID (non-live, for immediate access)
     * Used for permanent offline storage per user
     */
    @Query("SELECT * FROM recipes WHERE userId = :userId ORDER BY lastUpdated DESC")
    List<RecipeEntity> getRecipesByUserIdSync(String userId);
    
    /**
     * Get recipes for user that match search query
     * Permanent storage search
     */
    @Query("SELECT * FROM recipes WHERE userId = :userId AND title LIKE '%' || :query || '%' ORDER BY lastUpdated DESC")
    List<RecipeEntity> searchRecipesByUserAndTitle(String userId, String query);
    
    /**
     * Store recipe permanently (called after every search/view)
     * Updates userId to associate with current user
     */
    @Query("UPDATE recipes SET userId = :userId, lastUpdated = :timestamp WHERE id = :recipeId")
    void permanentlyStoreRecipe(int recipeId, String userId, long timestamp);
    
    /**
     * Get all recipes for current user (for offline browsing)
     */
    @Query("SELECT * FROM recipes WHERE userId = :userId ORDER BY lastUpdated DESC LIMIT :limit")
    List<RecipeEntity> getStoredRecipesForUser(String userId, int limit);
    
    /**
     * Check if recipe is stored for user
     */
    @Query("SELECT COUNT(*) FROM recipes WHERE id = :recipeId AND userId = :userId")
    int isRecipeStoredForUser(int recipeId, String userId);
    
    /**
     * Get complete recipe details (all ingredients and instructions)
     */
    @Query("SELECT * FROM recipes WHERE id = :recipeId AND userId = :userId")
    RecipeEntity getCompleteRecipeForUser(int recipeId, String userId);
    
    /**
     * Delete all recipes for a specific user
     * Called on logout to clear user's offline data
     */
    @Query("DELETE FROM recipes WHERE userId = :userId")
    void deleteAllRecipesForUser(String userId);
}
