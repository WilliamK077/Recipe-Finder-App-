package com.williamkanyensha.myrecipefinder.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.williamkanyensha.myrecipefinder.database.converters.ListConverter;
import com.williamkanyensha.myrecipefinder.database.dao.FavoriteDao;
import com.williamkanyensha.myrecipefinder.database.dao.RecipeDao;
import com.williamkanyensha.myrecipefinder.database.dao.SearchHistoryDao;
import com.williamkanyensha.myrecipefinder.database.entities.FavoriteEntity;
import com.williamkanyensha.myrecipefinder.database.entities.RecipeEntity;
import com.williamkanyensha.myrecipefinder.database.entities.SearchHistoryEntity;

/**
 * Room Database for Recipe Finder
 * Singleton pattern ensures only one database instance
 * Stores recipes, favorites, and search history locally for offline access
 */
@Database(
        entities = {
                RecipeEntity.class,
                FavoriteEntity.class,
                SearchHistoryEntity.class
        },
        version = 1,
        exportSchema = false
)
@TypeConverters(ListConverter.class)
public abstract class AppDatabase extends RoomDatabase {
    private static final String DATABASE_NAME = "recipe_finder_db";
    private static volatile AppDatabase INSTANCE;
    
    /**
     * Get database instance (singleton)
     */
    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = create(context);
        }
        return INSTANCE;
    }
    
    /**
     * Create database instance
     */
    private static AppDatabase create(Context context) {
        return Room.databaseBuilder(
                context.getApplicationContext(),
                AppDatabase.class,
                DATABASE_NAME
        )
                .fallbackToDestructiveMigration() // For development; handle migrations properly for production
                .build();
    }
    
    /**
     * Force database instance refresh (mainly for testing)
     */
    public static void resetInstance() {
        INSTANCE = null;
    }
    
    // DAOs
    public abstract RecipeDao recipeDao();
    public abstract FavoriteDao favoriteDao();
    public abstract SearchHistoryDao searchHistoryDao();
}
