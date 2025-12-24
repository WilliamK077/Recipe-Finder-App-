package com.williamkanyensha.myrecipefinder.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.williamkanyensha.myrecipefinder.database.entities.SearchHistoryEntity;
import java.util.List;

/**
 * Data Access Object for Search History entities
 * Provides methods for managing user search history
 */
@Dao
public interface SearchHistoryDao {
    
    /**
     * Insert a new search history entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSearch(SearchHistoryEntity search);
    
    /**
     * Update search history entry
     */
    @Update
    void updateSearch(SearchHistoryEntity search);
    
    /**
     * Delete search history entry
     */
    @Delete
    void deleteSearch(SearchHistoryEntity search);
    
    /**
     * Get all search history for a user
     */
    @Query("SELECT * FROM search_history WHERE userId = :userId ORDER BY timestamp DESC")
    LiveData<List<SearchHistoryEntity>> getSearchHistoryByUser(String userId);
    
    /**
     * Get search history (non-live data)
     */
    @Query("SELECT * FROM search_history WHERE userId = :userId ORDER BY timestamp DESC")
    List<SearchHistoryEntity> getSearchHistoryByUserSync(String userId);
    
    /**
     * Get recent searches for a user (limited)
     */
    @Query("SELECT * FROM search_history WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    LiveData<List<SearchHistoryEntity>> getRecentSearches(String userId, int limit);
    
    /**
     * Get recent searches (non-live data)
     */
    @Query("SELECT * FROM search_history WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    List<SearchHistoryEntity> getRecentSearchesSync(String userId, int limit);
    
    /**
     * Search by query string
     */
    @Query("SELECT * FROM search_history WHERE userId = :userId AND searchQuery LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    LiveData<List<SearchHistoryEntity>> searchHistory(String userId, String query);
    
    /**
     * Search by query string (non-live data)
     */
    @Query("SELECT * FROM search_history WHERE userId = :userId AND searchQuery LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    List<SearchHistoryEntity> searchHistorySync(String userId, String query);
    
    /**
     * Delete search history for a user
     */
    @Query("DELETE FROM search_history WHERE userId = :userId")
    void deleteSearchHistoryByUser(String userId);
    
    /**
     * Delete all search history
     */
    @Query("DELETE FROM search_history")
    void deleteAllSearchHistory();
    
    /**
     * Get count of searches
     */
    @Query("SELECT COUNT(*) FROM search_history WHERE userId = :userId")
    int getSearchCount(String userId);
}
