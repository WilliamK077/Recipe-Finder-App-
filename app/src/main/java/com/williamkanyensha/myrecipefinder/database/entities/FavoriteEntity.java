package com.williamkanyensha.myrecipefinder.database.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Room Entity for Favorite Recipes
 * Stores user's favorite recipes locally with sync status
 */
@Entity(tableName = "favorites",
        foreignKeys = @ForeignKey(entity = RecipeEntity.class,
                parentColumns = "id",
                childColumns = "recipeId",
                onDelete = ForeignKey.CASCADE),
        indices = @Index(value = {"userId", "recipeId"}))
public class FavoriteEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private int recipeId;
    private String userId;
    private long timestamp;
    private boolean synced;
    private String syncStatus; // "pending", "synced", "failed"
    
    // Constructors
    public FavoriteEntity() {
    }
    
    @Ignore
    public FavoriteEntity(int recipeId, String userId) {
        this.recipeId = recipeId;
        this.userId = userId;
        this.timestamp = System.currentTimeMillis();
        this.synced = false;
        this.syncStatus = "pending";
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getRecipeId() {
        return recipeId;
    }
    
    public void setRecipeId(int recipeId) {
        this.recipeId = recipeId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public boolean isSynced() {
        return synced;
    }
    
    public void setSynced(boolean synced) {
        this.synced = synced;
    }
    
    public String getSyncStatus() {
        return syncStatus;
    }
    
    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }
}
