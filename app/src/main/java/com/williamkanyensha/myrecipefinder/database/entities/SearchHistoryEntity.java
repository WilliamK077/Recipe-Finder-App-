package com.williamkanyensha.myrecipefinder.database.entities;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Room Entity for Search History
 * Tracks all searches performed by users for quick access to previous searches
 */
@Entity(tableName = "search_history")
public class SearchHistoryEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String userId;
    private String searchQuery; // comma-separated ingredients
    private long timestamp;
    private int resultCount;
    
    // Constructors
    public SearchHistoryEntity() {
    }
    
    @Ignore
    public SearchHistoryEntity(String userId, String searchQuery, int resultCount) {
        this.userId = userId;
        this.searchQuery = searchQuery;
        this.resultCount = resultCount;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getSearchQuery() {
        return searchQuery;
    }
    
    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public int getResultCount() {
        return resultCount;
    }
    
    public void setResultCount(int resultCount) {
        this.resultCount = resultCount;
    }
}
