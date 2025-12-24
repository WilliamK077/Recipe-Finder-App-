package com.williamkanyensha.myrecipefinder.database.entities;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import com.williamkanyensha.myrecipefinder.database.converters.ListConverter;
import java.util.List;

/**
 * Room Entity for Recipe data
 * This table stores all recipes that have been searched and downloaded
 */
@Entity(tableName = "recipes")
@TypeConverters(ListConverter.class)
public class RecipeEntity {
    @PrimaryKey
    private int id;
    
    private String title;
    private String image;
    private String imageType;
    private int usedIngredientCount;
    private int missedIngredientCount;
    private int likes;
    
    // For detailed recipe
    private int readyInMinutes;
    private int servings;
    private String sourceUrl;
    private String summary;
    private String instructions;
    
    // Relationship and metadata
    private String userId;
    private long timestamp;
    private long lastUpdated;
    
    // Ingredients stored as JSON string
    private String missedIngredientsJson;
    private String usedIngredientsJson;
    private String unusedIngredientsJson;
    private String extendedIngredientsJson;
    
    // Sync status
    private boolean synced;
    private String syncStatus; // "pending", "synced", "failed"
    
    // Constructors
    public RecipeEntity() {
    }
    
    @Ignore
    public RecipeEntity(int id, String title, String image) {
        this.id = id;
        this.title = title;
        this.image = image;
        this.timestamp = System.currentTimeMillis();
        this.lastUpdated = System.currentTimeMillis();
        this.syncStatus = "pending";
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getImage() {
        return image;
    }
    
    public void setImage(String image) {
        this.image = image;
    }
    
    public String getImageType() {
        return imageType;
    }
    
    public void setImageType(String imageType) {
        this.imageType = imageType;
    }
    
    public int getUsedIngredientCount() {
        return usedIngredientCount;
    }
    
    public void setUsedIngredientCount(int usedIngredientCount) {
        this.usedIngredientCount = usedIngredientCount;
    }
    
    public int getMissedIngredientCount() {
        return missedIngredientCount;
    }
    
    public void setMissedIngredientCount(int missedIngredientCount) {
        this.missedIngredientCount = missedIngredientCount;
    }
    
    public int getLikes() {
        return likes;
    }
    
    public void setLikes(int likes) {
        this.likes = likes;
    }
    
    public int getReadyInMinutes() {
        return readyInMinutes;
    }
    
    public void setReadyInMinutes(int readyInMinutes) {
        this.readyInMinutes = readyInMinutes;
    }
    
    public int getServings() {
        return servings;
    }
    
    public void setServings(int servings) {
        this.servings = servings;
    }
    
    public String getSourceUrl() {
        return sourceUrl;
    }
    
    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }
    
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
    
    public String getInstructions() {
        return instructions;
    }
    
    public void setInstructions(String instructions) {
        this.instructions = instructions;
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
    
    public long getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    public String getMissedIngredientsJson() {
        return missedIngredientsJson;
    }
    
    public void setMissedIngredientsJson(String missedIngredientsJson) {
        this.missedIngredientsJson = missedIngredientsJson;
    }
    
    public String getUsedIngredientsJson() {
        return usedIngredientsJson;
    }
    
    public void setUsedIngredientsJson(String usedIngredientsJson) {
        this.usedIngredientsJson = usedIngredientsJson;
    }
    
    public String getUnusedIngredientsJson() {
        return unusedIngredientsJson;
    }
    
    public void setUnusedIngredientsJson(String unusedIngredientsJson) {
        this.unusedIngredientsJson = unusedIngredientsJson;
    }
    
    public String getExtendedIngredientsJson() {
        return extendedIngredientsJson;
    }
    
    public void setExtendedIngredientsJson(String extendedIngredientsJson) {
        this.extendedIngredientsJson = extendedIngredientsJson;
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
