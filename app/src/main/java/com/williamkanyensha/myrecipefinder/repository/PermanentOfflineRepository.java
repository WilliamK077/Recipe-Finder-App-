package com.williamkanyensha.myrecipefinder.repository;

import android.os.Handler;
import android.os.Looper;
import com.williamkanyensha.myrecipefinder.database.AppDatabase;
import com.williamkanyensha.myrecipefinder.database.entities.FavoriteEntity;
import com.williamkanyensha.myrecipefinder.database.entities.RecipeEntity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Permanent Offline Repository
 * 
 * Handles permanent, per-user offline storage with Firebase sync.
 * Unlike temporary cache, this repository:
 * - Stores ALL searched recipes permanently in SQLite
 * - Stores complete recipe data (ingredients, instructions, images)
 * - Syncs favorites from Firebase to SQLite per user
 * - Provides per-user data isolation
 * - Persists across sessions and app restarts
 * 
 * Architecture:
 * 1. When user searches recipe ONLINE: save complete recipe to SQLite with userId
 * 2. When user searches recipe OFFLINE: query SQLite by userId + title
 * 3. When user logs in: pull Firebase favorites and store in SQLite per userId
 * 4. When user goes offline: all favorites available from SQLite
 * 5. Each user sees only their own stored recipes and favorites
 */
public class PermanentOfflineRepository {
    
    private static final String TAG = "PermanentOfflineRepository";
    private final AppDatabase database;
    private final FirebaseFirestore firestore;
    private final Handler mainHandler;
    private final Executor backgroundExecutor;
    private final String userId;
    
    public interface OnRecipesLoadedCallback {
        void onRecipesLoaded(List<RecipeEntity> recipes);
        void onError(String error);
    }
    
    public interface OnFavoritesLoadedCallback {
        void onFavoritesLoaded(List<FavoriteEntity> favorites);
        void onError(String error);
    }
    
    public interface OnSyncCompleteCallback {
        void onSyncComplete();
        void onError(String error);
    }
    
    public interface OnIsFavoriteCallback {
        void onResult(boolean isFavorite);
        void onError(String error);
    }
    
    /**
     * Constructor
     * @param database AppDatabase instance
     * @param firestore FirebaseFirestore instance
     * @param userId Current user ID for per-user data isolation
     */
    public PermanentOfflineRepository(AppDatabase database, FirebaseFirestore firestore, String userId) {
        this.database = database;
        this.firestore = firestore;
        this.userId = userId;
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.backgroundExecutor = Executors.newFixedThreadPool(2);
    }
    
    /**
     * Search recipes in permanent offline storage
     * Returns recipes stored in SQLite by user
     * 
     * @param searchQuery Search term (recipe title or ingredient)
     * @param callback Called with matching recipes
     */
    public void searchRecipesOffline(String searchQuery, OnRecipesLoadedCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                List<RecipeEntity> recipes = database.recipeDao()
                        .searchRecipesByUserAndTitle(userId, "%" + searchQuery + "%");
                
                mainHandler.post(() -> callback.onRecipesLoaded(recipes));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error searching offline recipes: " + e.getMessage()));
            }
        });
    }
    
    /**
     * Store recipe permanently in offline database
     * Called after successful API search
     * Stores complete recipe data including ingredients and instructions
     * 
     * @param recipe Recipe to store
     */
    public void permanentlyStoreRecipe(RecipeEntity recipe) {
        if (recipe == null) return;
        
        // Set userId for per-user isolation
        recipe.setUserId(userId);
        recipe.setTimestamp(System.currentTimeMillis());
        recipe.setLastUpdated(System.currentTimeMillis());
        recipe.setSyncStatus("synced");
        
        backgroundExecutor.execute(() -> {
            try {
                database.recipeDao().insertRecipe(recipe);
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error permanently storing recipe: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Permanently store multiple recipes
     * Called after batch API search
     * 
     * @param recipes List of recipes to store
     */
    public void permanentlyStoreRecipes(List<RecipeEntity> recipes) {
        if (recipes == null || recipes.isEmpty()) return;
        
        // Mark all recipes with userId
        for (RecipeEntity recipe : recipes) {
            recipe.setUserId(userId);
            recipe.setTimestamp(System.currentTimeMillis());
            recipe.setLastUpdated(System.currentTimeMillis());
            recipe.setSyncStatus("synced");
        }
        
        backgroundExecutor.execute(() -> {
            try {
                database.recipeDao().insertRecipes(recipes);
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error permanently storing multiple recipes: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Get all stored recipes for current user
     * Used for offline recipe browsing
     * 
     * @param limit Maximum number of recipes to return
     * @param callback Called with stored recipes
     */
    public void getStoredRecipesForUser(int limit, OnRecipesLoadedCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                List<RecipeEntity> recipes = database.recipeDao()
                        .getStoredRecipesForUser(userId, limit);
                
                mainHandler.post(() -> callback.onRecipesLoaded(recipes));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error loading stored recipes: " + e.getMessage()));
            }
        });
    }
    
    /**
     * Get complete recipe details for current user
     * Includes all ingredients and instructions for offline viewing
     * 
     * @param recipeId Recipe ID to fetch
     * @param callback Called with complete recipe or error
     */
    public void getCompleteRecipeForUser(int recipeId, OnRecipesLoadedCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                RecipeEntity recipe = database.recipeDao()
                        .getCompleteRecipeForUser(recipeId, userId);
                
                if (recipe != null) {
                    mainHandler.post(() -> {
                        List<RecipeEntity> recipes = new java.util.ArrayList<>();
                        recipes.add(recipe);
                        callback.onRecipesLoaded(recipes);
                    });
                } else {
                    mainHandler.post(() -> callback.onError("Recipe not found in offline storage"));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error loading recipe: " + e.getMessage()));
            }
        });
    }
    
    /**
     * Sync favorites from Firebase to local SQLite
     * Called on user login to populate local favorites with cloud data
     * Per-user: only syncs favorites for current user
     * 
     * @param callback Called when sync completes
     */
    public void syncFavoritesFromFirebase(OnSyncCompleteCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                firestore.collection("favorites")
                        .whereEqualTo("userId", userId)
                        .get()
                        .addOnSuccessListener(querySnapshot -> {
                            try {
                                List<FavoriteEntity> favorites = new java.util.ArrayList<>();
                                
                                for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                                    try {
                                        Integer recipeId = doc.getLong("recipeId").intValue();
                                        long timestamp = doc.getBoolean("timestamp") != null ? 
                                                System.currentTimeMillis() : doc.getLong("timestamp");
                                        
                                        FavoriteEntity favorite = new FavoriteEntity();
                                        favorite.setRecipeId(recipeId);
                                        favorite.setUserId(userId);
                                        favorite.setTimestamp(timestamp);
                                        favorite.setSyncStatus("synced");
                                        favorite.setSynced(true);
                                        
                                        favorites.add(favorite);
                                    } catch (Exception e) {
                                        android.util.Log.e(TAG, "Error parsing favorite: " + e.getMessage());
                                    }
                                }
                                
                                // Batch insert/update favorites in SQLite
                                if (!favorites.isEmpty()) {
                                    database.favoriteDao().syncFromFirebase(favorites);
                                }
                                
                                mainHandler.post(callback::onSyncComplete);
                            } catch (Exception e) {
                                mainHandler.post(() -> callback.onError("Error syncing favorites: " + e.getMessage()));
                            }
                        })
                        .addOnFailureListener(e -> {
                            mainHandler.post(() -> callback.onError("Firebase sync failed: " + e.getMessage()));
                        });
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error initiating Firebase sync: " + e.getMessage()));
            }
        });
    }
    
    /**
     * Add favorite and sync to Firebase
     * Stores in SQLite immediately, syncs to Firebase when online
     * Per-user: favorites associated with current userId
     * 
     * @param recipeId Recipe ID to favorite
     * @param recipe Complete recipe entity (for storing locally)
     */
    public void addFavorite(int recipeId, RecipeEntity recipe) {
        // Create favorite entity
        FavoriteEntity favorite = new FavoriteEntity();
        favorite.setRecipeId(recipeId);
        favorite.setUserId(userId);
        favorite.setTimestamp(System.currentTimeMillis());
        favorite.setSyncStatus("pending"); // Mark as pending sync
        favorite.setSynced(false);
        
        backgroundExecutor.execute(() -> {
            try {
                // Add to SQLite
                database.favoriteDao().insertFavorite(favorite);
                
                // Also permanently store recipe if provided
                if (recipe != null) {
                    permanentlyStoreRecipe(recipe);
                }
                
                // Sync to Firebase in background
                firestore.collection("favorites")
                        .document(userId + "_" + recipeId)
                        .set(favorite)
                        .addOnSuccessListener(aVoid -> {
                            // Mark as synced when successfully uploaded
                            database.favoriteDao()
                                    .markFavoriteSynced(recipeId, userId);
                        })
                        .addOnFailureListener(e -> {
                            android.util.Log.e(TAG, "Error syncing favorite to Firebase: " + e.getMessage());
                        });
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error adding favorite: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Remove favorite and sync to Firebase
     * Removes from SQLite immediately, syncs deletion to Firebase when online
     * 
     * @param recipeId Recipe ID to unfavorite
     */
    public void removeFavorite(int recipeId) {
        backgroundExecutor.execute(() -> {
            try {
                // Remove from SQLite
                database.favoriteDao().deleteFavoriteByRecipeId(recipeId, userId);
                
                // Remove from Firebase
                firestore.collection("favorites")
                        .document(userId + "_" + recipeId)
                        .delete()
                        .addOnFailureListener(e -> {
                            android.util.Log.e(TAG, "Error removing favorite from Firebase: " + e.getMessage());
                        });
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error removing favorite: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Check if recipe is favorited by current user
     * Queries SQLite for instant response (no network needed)
     * 
     * @param recipeId Recipe ID to check
     * @param callback Called with boolean result
     */
    public void isFavorited(int recipeId, OnIsFavoriteCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                FavoriteEntity favorite = database.favoriteDao()
                        .getFavoriteForUser(recipeId, userId);
                
                mainHandler.post(() -> callback.onResult(favorite != null));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error checking favorite: " + e.getMessage()));
            }
        });
    }
    
    /**
     * Get all favorites for current user
     * Offline-capable: returns SQLite favorites with no network required
     * 
     * @param callback Called with user's favorites
     */
    public void getFavoritesForUser(OnFavoritesLoadedCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                List<FavoriteEntity> favorites = database.favoriteDao()
                        .getFavoritesByUserSync(userId);
                
                mainHandler.post(() -> callback.onFavoritesLoaded(favorites));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error loading favorites: " + e.getMessage()));
            }
        });
    }
    
    /**
     * Sync pending local changes to Firebase
     * Called when coming online after offline operations
     * 
     * @param callback Called when sync completes
     */
    public void syncPendingChangesToFirebase(OnSyncCompleteCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                // Get unsynced favorites
                List<FavoriteEntity> unsyncedFavorites = database.favoriteDao()
                        .getUnsyncedFavorites();
                
                if (unsyncedFavorites.isEmpty()) {
                    mainHandler.post(callback::onSyncComplete);
                    return;
                }
                
                // Sync each unsynced favorite
                java.util.concurrent.atomic.AtomicInteger syncCount = 
                        new java.util.concurrent.atomic.AtomicInteger(0);
                
                for (FavoriteEntity favorite : unsyncedFavorites) {
                    firestore.collection("favorites")
                            .document(userId + "_" + favorite.getRecipeId())
                            .set(favorite)
                            .addOnSuccessListener(aVoid -> {
                                database.favoriteDao()
                                        .markFavoriteSynced(favorite.getRecipeId(), userId);
                                
                                if (syncCount.incrementAndGet() == unsyncedFavorites.size()) {
                                    mainHandler.post(callback::onSyncComplete);
                                }
                            })
                            .addOnFailureListener(e -> {
                                android.util.Log.e(TAG, "Error syncing favorite: " + e.getMessage());
                                if (syncCount.incrementAndGet() == unsyncedFavorites.size()) {
                                    mainHandler.post(() -> callback.onError("Some favorites failed to sync"));
                                }
                            });
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error syncing pending changes: " + e.getMessage()));
            }
        });
    }
    
    /**
     * Check if recipe is stored in permanent offline storage for current user
     * 
     * @param recipeId Recipe ID to check
     * @param callback Called with boolean result
     */
    public void isRecipeStoredForUser(int recipeId, OnIsFavoriteCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                int count = database.recipeDao()
                        .isRecipeStoredForUser(recipeId, userId);
                
                mainHandler.post(() -> callback.onResult(count > 0));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error checking stored recipe: " + e.getMessage()));
            }
        });
    }
    
    /**
     * Clear all offline data for current user
     * Called on logout to purge user-specific data
     */
    public void clearUserOfflineData() {
        backgroundExecutor.execute(() -> {
            try {
                // Delete user's recipes
                database.recipeDao().deleteAllRecipesForUser(userId);
                
                // Delete user's favorites
                database.favoriteDao().deleteAllFavoritesForUser(userId);
                
                android.util.Log.d(TAG, "Cleared offline data for user: " + userId);
            } catch (Exception e) {
                android.util.Log.e(TAG, "Error clearing user data: " + e.getMessage(), e);
            }
        });
    }
}
