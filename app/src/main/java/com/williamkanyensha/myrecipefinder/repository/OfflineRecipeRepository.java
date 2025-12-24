package com.williamkanyensha.myrecipefinder.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.williamkanyensha.myrecipefinder.api.RecipeSearchResponse;
import com.williamkanyensha.myrecipefinder.api.RetrofitClient;
import com.williamkanyensha.myrecipefinder.api.SpoonacularApiService;
import com.williamkanyensha.myrecipefinder.database.AppDatabase;
import com.williamkanyensha.myrecipefinder.database.converters.ListConverter;
import com.williamkanyensha.myrecipefinder.database.dao.FavoriteDao;
import com.williamkanyensha.myrecipefinder.database.dao.RecipeDao;
import com.williamkanyensha.myrecipefinder.database.dao.SearchHistoryDao;
import com.williamkanyensha.myrecipefinder.database.entities.FavoriteEntity;
import com.williamkanyensha.myrecipefinder.database.entities.RecipeEntity;
import com.williamkanyensha.myrecipefinder.database.entities.SearchHistoryEntity;
import com.williamkanyensha.myrecipefinder.models.ExtendedIngredient;
import com.williamkanyensha.myrecipefinder.models.Ingredient;
import com.williamkanyensha.myrecipefinder.models.Recipe;
import com.williamkanyensha.myrecipefinder.utils.Constants;
import com.williamkanyensha.myrecipefinder.utils.NetworkUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Offline-First Repository Pattern
 * Manages data from both Firebase (online) and SQLite (offline)
 * Automatically syncs when online, uses cached data when offline
 */
public class OfflineRecipeRepository {
    private static final String TAG = "OfflineRecipeRepository";
    
    private final Context context;
    private final SpoonacularApiService apiService;
    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;
    private final AppDatabase database;
    private final RecipeDao recipeDao;
    private final FavoriteDao favoriteDao;
    private final SearchHistoryDao searchHistoryDao;
    private final Gson gson;
    private final Handler mainHandler;
    
    public OfflineRecipeRepository(Context context) {
        this.context = context.getApplicationContext();
        this.apiService = RetrofitClient.getApiService();
        this.firestore = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
        this.database = AppDatabase.getInstance(this.context);
        this.recipeDao = database.recipeDao();
        this.favoriteDao = database.favoriteDao();
        this.searchHistoryDao = database.searchHistoryDao();
        this.gson = new Gson();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }
    
    /**
     * Search recipes by ingredients with offline fallback
     * Priority: Network available -> API -> Cache | Network unavailable -> Cache only
     */
    public void searchRecipesByIngredients(String ingredients, RecipeCallback callback) {
        boolean isOnline = NetworkUtil.isNetworkAvailable(context);
        
        if (isOnline) {
            // Try to fetch from API and cache results
            fetchRecipesFromApi(ingredients, callback);
        } else {
            // Load from cache only
            loadRecipesFromCache(ingredients, callback);
        }
    }
    
    /**
     * Fetch recipes from Spoonacular API and cache them
     */
    private void fetchRecipesFromApi(String ingredients, RecipeCallback callback) {
        Call<List<Recipe>> call = apiService.findRecipesByIngredients(
                ingredients,
                Constants.DEFAULT_RECIPE_COUNT,
                1,
                true,
                Constants.SPOONACULAR_API_KEY
        );
        
        call.enqueue(new Callback<List<Recipe>>() {
            @Override
            public void onResponse(@NonNull Call<List<Recipe>> call, @NonNull Response<List<Recipe>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Recipe> recipes = response.body();
                    Log.d(TAG, "Successfully fetched " + recipes.size() + " recipes from API");
                    
                    // Cache recipes in database
                    cacheRecipes(recipes);
                    
                    // Record search history
                    recordSearchHistory(ingredients, recipes.size());
                    
                    callback.onSuccess(recipes);
                } else {
                    String errorMsg = "Failed to fetch recipes: " + response.message();
                    Log.e(TAG, errorMsg);
                    
                    // Fallback to cache on API error
                    loadRecipesFromCache(ingredients, callback);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<List<Recipe>> call, @NonNull Throwable t) {
                String errorMsg = "Network error: " + t.getClass().getSimpleName() + " - " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                
                // Fallback to cache on network error
                loadRecipesFromCache(ingredients, callback);
            }
        });
    }
    
    /**
     * Load recipes from local SQLite cache
     */
    private void loadRecipesFromCache(String ingredients, RecipeCallback callback) {
        new Thread(() -> {
            try {
                List<RecipeEntity> cachedEntities = recipeDao.getAllRecipesSync();
                
                if (cachedEntities == null || cachedEntities.isEmpty()) {
                    Log.w(TAG, "No cached recipes found");
                    mainHandler.post(() -> callback.onError("No recipes found. Please search while online to cache recipes."));
                    return;
                }
                
                List<Recipe> recipes = convertEntitiesToRecipes(cachedEntities);
                
                // Filter by ingredients if needed
                List<Recipe> filteredRecipes = filterRecipesByIngredients(recipes, ingredients);
                
                Log.d(TAG, "Loaded " + filteredRecipes.size() + " recipes from cache");
                mainHandler.post(() -> callback.onSuccess(filteredRecipes));
            } catch (Exception e) {
                Log.e(TAG, "Error loading recipes from cache", e);
                mainHandler.post(() -> callback.onError("Error loading cached recipes: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Cache recipes in local database
     */
    private void cacheRecipes(List<Recipe> recipes) {
        new Thread(() -> {
            try {
                List<RecipeEntity> entities = new ArrayList<>();
                
                for (Recipe recipe : recipes) {
                    RecipeEntity entity = convertRecipeToEntity(recipe);
                    entities.add(entity);
                }
                
                recipeDao.insertRecipes(entities);
                Log.d(TAG, "Cached " + entities.size() + " recipes");
            } catch (Exception e) {
                Log.e(TAG, "Error caching recipes", e);
            }
        }).start();
    }
    
    /**
     * Get recipe details with offline fallback
     */
    public void getRecipeDetails(int recipeId, SingleRecipeCallback callback) {
        boolean isOnline = NetworkUtil.isNetworkAvailable(context);
        
        if (isOnline) {
            fetchRecipeDetailsFromApi(recipeId, callback);
        } else {
            loadRecipeDetailsFromCache(recipeId, callback);
        }
    }
    
    /**
     * Fetch recipe details from API
     */
    private void fetchRecipeDetailsFromApi(int recipeId, SingleRecipeCallback callback) {
        Call<Recipe> call = apiService.getRecipeInformation(
                recipeId,
                false,
                Constants.SPOONACULAR_API_KEY
        );
        
        call.enqueue(new Callback<Recipe>() {
            @Override
            public void onResponse(@NonNull Call<Recipe> call, @NonNull Response<Recipe> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Recipe recipe = response.body();
                    
                    // Cache the detailed recipe
                    cacheRecipe(recipe);
                    
                    callback.onSuccess(recipe);
                } else {
                    // Fallback to cache
                    loadRecipeDetailsFromCache(recipeId, callback);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<Recipe> call, @NonNull Throwable t) {
                // Fallback to cache on network error
                loadRecipeDetailsFromCache(recipeId, callback);
            }
        });
    }
    
    /**
     * Load recipe details from cache
     */
    private void loadRecipeDetailsFromCache(int recipeId, SingleRecipeCallback callback) {
        new Thread(() -> {
            try {
                RecipeEntity entity = recipeDao.getRecipeByIdSync(recipeId);
                
                if (entity == null) {
                    mainHandler.post(() -> callback.onError("Recipe not found in cache"));
                    return;
                }
                
                Recipe recipe = convertEntityToRecipe(entity);
                mainHandler.post(() -> callback.onSuccess(recipe));
            } catch (Exception e) {
                Log.e(TAG, "Error loading recipe from cache", e);
                mainHandler.post(() -> callback.onError("Error loading recipe: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Cache a single recipe
     */
    private void cacheRecipe(Recipe recipe) {
        new Thread(() -> {
            try {
                RecipeEntity entity = convertRecipeToEntity(recipe);
                recipeDao.insertRecipe(entity);
                Log.d(TAG, "Cached recipe: " + recipe.getTitle());
            } catch (Exception e) {
                Log.e(TAG, "Error caching recipe", e);
            }
        }).start();
    }
    
    /**
     * Record search history
     */
    private void recordSearchHistory(String ingredients, int resultCount) {
        new Thread(() -> {
            try {
                String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "anonymous";
                
                SearchHistoryEntity search = new SearchHistoryEntity(
                        userId,
                        ingredients,
                        resultCount
                );
                
                searchHistoryDao.insertSearch(search);
                Log.d(TAG, "Recorded search history for user " + userId + ": " + ingredients);
            } catch (Exception e) {
                Log.e(TAG, "Error recording search history", e);
            }
        }).start();
    }
    
    /**
     * Add recipe to favorites with sync
     */
    public void addToFavorites(Recipe recipe, FavoriteCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        
        new Thread(() -> {
            try {
                // Set userId on recipe before caching (IMPORTANT)
                recipe.setUserId(userId);
                recipe.setTimestamp(System.currentTimeMillis());
                
                // Cache the recipe SYNCHRONOUSLY on this thread
                RecipeEntity entity = convertRecipeToEntity(recipe);
                entity.setUserId(userId);
                recipeDao.insertRecipe(entity);
                Log.d(TAG, "Recipe cached with userId for favorites: " + recipe.getTitle());
                
                // Add to local favorites
                FavoriteEntity favorite = new FavoriteEntity(recipe.getId(), userId);
                favorite.setTimestamp(System.currentTimeMillis());
                favorite.setSyncStatus("pending");
                
                long result = favoriteDao.insertFavorite(favorite);
                
                if (result > 0) {
                    Log.d(TAG, "Recipe added to local favorites for user: " + userId);
                    
                    // If online, sync to Firebase
                    if (NetworkUtil.isNetworkAvailable(context)) {
                        syncFavoriteToFirebase(recipe, userId, callback);
                    } else {
                        // Will sync when online
                        mainHandler.post(callback::onSuccess);
                    }
                } else {
                    mainHandler.post(() -> callback.onError("Failed to add to favorites"));
                }
            } catch (Exception e) {
                Log.e(TAG, "Error adding to favorites", e);
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Sync favorite to Firebase
     */
    private void syncFavoriteToFirebase(Recipe recipe, String userId, FavoriteCallback callback) {
        recipe.setUserId(userId);
        recipe.setTimestamp(System.currentTimeMillis());
        
        Map<String, Object> favoriteData = new HashMap<>();
        favoriteData.put("recipeId", recipe.getId());
        favoriteData.put("title", recipe.getTitle());
        favoriteData.put("image", recipe.getImage());
        favoriteData.put("userId", userId);
        favoriteData.put("timestamp", recipe.getTimestamp());
        
        firestore.collection(Constants.COLLECTION_FAVORITES)
                .document(userId + "_" + recipe.getId())
                .set(favoriteData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Recipe synced to Firebase favorites");
                    
                    // Mark as synced in local database
                    new Thread(() -> {
                        FavoriteEntity favorite = favoriteDao.getFavorite(recipe.getId(), userId);
                        if (favorite != null) {
                            favorite.setSynced(true);
                            favorite.setSyncStatus("synced");
                            favoriteDao.updateFavorite(favorite);
                        }
                    }).start();
                    
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error syncing to Firebase", e);
                    callback.onError("Sync error: " + e.getMessage());
                });
    }
    
    /**
     * Remove recipe from favorites with sync
     */
    public void removeFromFavorites(int recipeId, FavoriteCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        
        new Thread(() -> {
            try {
                favoriteDao.deleteFavoriteByRecipeId(recipeId, userId);
                Log.d(TAG, "Recipe removed from local favorites");
                
                // If online, sync removal to Firebase
                if (NetworkUtil.isNetworkAvailable(context)) {
                    firestore.collection(Constants.COLLECTION_FAVORITES)
                            .document(userId + "_" + recipeId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Log.d(TAG, "Favorite removed from Firebase");
                                callback.onSuccess();
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error removing from Firebase", e);
                                callback.onError("Error: " + e.getMessage());
                            });
                } else {
                    callback.onSuccess();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error removing favorite", e);
                callback.onError("Error: " + e.getMessage());
            }
        }).start();
    }
    
    /**
     * Get all favorites for current user
     */
    public void getFavorites(RecipeCallback callback) {
        if (auth.getCurrentUser() == null) {
            mainHandler.post(() -> callback.onError("User not authenticated"));
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        
        new Thread(() -> {
            try {
                List<FavoriteEntity> favoriteEntities = favoriteDao.getFavoritesByUserSync(userId);
                Log.d(TAG, "Found " + favoriteEntities.size() + " favorites for user: " + userId);
                
                List<Recipe> recipes = new ArrayList<>();
                
                for (FavoriteEntity favorite : favoriteEntities) {
                    RecipeEntity recipe = recipeDao.getRecipeByIdSync(favorite.getRecipeId());
                    if (recipe != null) {
                        Log.d(TAG, "Found recipe for favorite: " + recipe.getTitle() + ", userId: " + recipe.getUserId());
                        recipes.add(convertEntityToRecipe(recipe));
                    } else {
                        Log.w(TAG, "Recipe not found for favorite recipeId: " + favorite.getRecipeId());
                    }
                }
                
                Log.d(TAG, "Returning " + recipes.size() + " recipes from favorites");
                mainHandler.post(() -> callback.onSuccess(recipes));
            } catch (Exception e) {
                Log.e(TAG, "Error getting favorites", e);
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Check if recipe is favorited
     */
    public void isFavorited(int recipeId, FavoritedCallback callback) {
        if (auth.getCurrentUser() == null) {
            mainHandler.post(() -> callback.onFavoritedStatus(false));
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        
        new Thread(() -> {
            try {
                int count = favoriteDao.isFavorited(recipeId, userId);
                mainHandler.post(() -> callback.onFavoritedStatus(count > 0));
            } catch (Exception e) {
                Log.e(TAG, "Error checking favorite status", e);
                mainHandler.post(() -> callback.onFavoritedStatus(false));
            }
        }).start();
    }
    
    // ==================== Entity Conversion Methods ====================
    
    /**
     * Convert Recipe model to RecipeEntity for storage
     */
    private RecipeEntity convertRecipeToEntity(Recipe recipe) {
        RecipeEntity entity = new RecipeEntity();
        entity.setId(recipe.getId());
        entity.setTitle(recipe.getTitle());
        entity.setImage(recipe.getImage());
        entity.setImageType(recipe.getImageType());
        entity.setUsedIngredientCount(recipe.getUsedIngredientCount());
        entity.setMissedIngredientCount(recipe.getMissedIngredientCount());
        entity.setLikes(recipe.getLikes());
        entity.setReadyInMinutes(recipe.getReadyInMinutes());
        entity.setServings(recipe.getServings());
        entity.setSourceUrl(recipe.getSourceUrl());
        entity.setSummary(recipe.getSummary());
        entity.setInstructions(recipe.getInstructions());
        entity.setUserId(recipe.getUserId());
        entity.setTimestamp(recipe.getTimestamp() > 0 ? recipe.getTimestamp() : System.currentTimeMillis());
        entity.setLastUpdated(System.currentTimeMillis());
        
        // Convert ingredient lists to JSON
        entity.setMissedIngredientsJson(ListConverter.toJson(recipe.getMissedIngredients()));
        entity.setUsedIngredientsJson(ListConverter.toJson(recipe.getUsedIngredients()));
        entity.setUnusedIngredientsJson(ListConverter.toJson(recipe.getUnusedIngredients()));
        entity.setExtendedIngredientsJson(ListConverter.toJson(recipe.getExtendedIngredients()));
        
        entity.setSyncStatus("pending");
        
        return entity;
    }
    
    /**
     * Convert RecipeEntity to Recipe model
     */
    private Recipe convertEntityToRecipe(RecipeEntity entity) {
        Recipe recipe = new Recipe();
        recipe.setId(entity.getId());
        recipe.setTitle(entity.getTitle());
        recipe.setImage(entity.getImage());
        recipe.setImageType(entity.getImageType());
        recipe.setUsedIngredientCount(entity.getUsedIngredientCount());
        recipe.setMissedIngredientCount(entity.getMissedIngredientCount());
        recipe.setLikes(entity.getLikes());
        recipe.setReadyInMinutes(entity.getReadyInMinutes());
        recipe.setServings(entity.getServings());
        recipe.setSourceUrl(entity.getSourceUrl());
        recipe.setSummary(entity.getSummary());
        recipe.setInstructions(entity.getInstructions());
        recipe.setUserId(entity.getUserId());
        recipe.setTimestamp(entity.getTimestamp());
        
        // Deserialize ingredient lists from JSON
        recipe.setMissedIngredients(
                ListConverter.fromJson(entity.getMissedIngredientsJson(), new TypeToken<List<Ingredient>>(){}.getType())
        );
        recipe.setUsedIngredients(
                ListConverter.fromJson(entity.getUsedIngredientsJson(), new TypeToken<List<Ingredient>>(){}.getType())
        );
        recipe.setUnusedIngredients(
                ListConverter.fromJson(entity.getUnusedIngredientsJson(), new TypeToken<List<Ingredient>>(){}.getType())
        );
        recipe.setExtendedIngredients(
                ListConverter.fromJson(entity.getExtendedIngredientsJson(), new TypeToken<List<ExtendedIngredient>>(){}.getType())
        );
        
        return recipe;
    }
    
    /**
     * Convert list of RecipeEntities to Recipes
     */
    private List<Recipe> convertEntitiesToRecipes(List<RecipeEntity> entities) {
        List<Recipe> recipes = new ArrayList<>();
        for (RecipeEntity entity : entities) {
            recipes.add(convertEntityToRecipe(entity));
        }
        return recipes;
    }
    
    /**
     * Filter recipes by ingredients
     */
    private List<Recipe> filterRecipesByIngredients(List<Recipe> recipes, String ingredientsQuery) {
        if (ingredientsQuery == null || ingredientsQuery.isEmpty()) {
            return recipes;
        }
        
        String[] queryIngredients = ingredientsQuery.toLowerCase().split(",");
        List<Recipe> filtered = new ArrayList<>();
        
        for (Recipe recipe : recipes) {
            boolean matches = false;
            
            if (recipe.getUsedIngredients() != null) {
                for (Ingredient ingredient : recipe.getUsedIngredients()) {
                    for (String query : queryIngredients) {
                        if (ingredient.getName().toLowerCase().contains(query.trim())) {
                            matches = true;
                            break;
                        }
                    }
                    if (matches) break;
                }
            }
            
            if (matches) {
                filtered.add(recipe);
            }
        }
        
        return filtered;
    }
    
    // ==================== Callback Interfaces ====================
    
    public interface RecipeCallback {
        void onSuccess(List<Recipe> recipes);
        void onError(String error);
    }
    
    public interface SingleRecipeCallback {
        void onSuccess(Recipe recipe);
        void onError(String error);
    }
    
    public interface FavoriteCallback {
        void onSuccess();
        void onError(String error);
    }
    
    public interface FavoritedCallback {
        void onFavoritedStatus(boolean isFavorited);
    }
    
    public interface SearchHistoryCallback {
        void onSuccess(List<SearchHistoryEntity> searchHistory);
        void onError(String error);
    }
    
    public interface VoidCallback {
        void onSuccess();
        void onError(String error);
    }
    
    // ==================== Search History Methods ====================
    
    /**
     * Get search history for a user
     */
    public void getSearchHistory(String userId, SearchHistoryCallback callback) {
        new Thread(() -> {
            try {
                List<SearchHistoryEntity> historyResult = searchHistoryDao.getSearchHistoryByUserSync(userId);
                
                if (historyResult == null) {
                    historyResult = new ArrayList<>();
                }
                
                final List<SearchHistoryEntity> finalHistory = historyResult;
                Log.d(TAG, "Retrieved " + finalHistory.size() + " search history items for user: " + userId);
                mainHandler.post(() -> callback.onSuccess(finalHistory));
            } catch (Exception e) {
                Log.e(TAG, "Error retrieving search history", e);
                mainHandler.post(() -> callback.onError("Error retrieving search history: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Delete a search history item
     */
    public void deleteSearchHistoryItem(SearchHistoryEntity historyItem, VoidCallback callback) {
        new Thread(() -> {
            try {
                searchHistoryDao.deleteSearch(historyItem);
                Log.d(TAG, "Deleted search history item: " + historyItem.getSearchQuery());
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                Log.e(TAG, "Error deleting search history item", e);
                mainHandler.post(() -> callback.onError("Error deleting: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Clear search history for a user
     */
    public void clearSearchHistoryByUser(String userId, VoidCallback callback) {
        new Thread(() -> {
            try {
                searchHistoryDao.deleteSearchHistoryByUser(userId);
                Log.d(TAG, "Cleared search history for user: " + userId);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e) {
                Log.e(TAG, "Error clearing search history", e);
                mainHandler.post(() -> callback.onError("Error clearing history: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Get recent searches for a user
     */
    public void getRecentSearches(String userId, int limit, SearchHistoryCallback callback) {
        new Thread(() -> {
            try {
                List<SearchHistoryEntity> historyResult = searchHistoryDao.getRecentSearchesSync(userId, limit);
                
                if (historyResult == null) {
                    historyResult = new ArrayList<>();
                }
                
                final List<SearchHistoryEntity> finalHistory = historyResult;
                Log.d(TAG, "Retrieved " + finalHistory.size() + " recent searches for user: " + userId);
                mainHandler.post(() -> callback.onSuccess(finalHistory));
            } catch (Exception e) {
                Log.e(TAG, "Error retrieving recent searches", e);
                mainHandler.post(() -> callback.onError("Error retrieving searches: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Search history by query string
     */
    public void searchHistoryByQuery(String userId, String query, SearchHistoryCallback callback) {
        new Thread(() -> {
            try {
                List<SearchHistoryEntity> historyResult = searchHistoryDao.searchHistorySync(userId, query);
                
                if (historyResult == null) {
                    historyResult = new ArrayList<>();
                }
                
                final List<SearchHistoryEntity> finalHistory = historyResult;
                Log.d(TAG, "Found " + finalHistory.size() + " search history items matching: " + query);
                mainHandler.post(() -> callback.onSuccess(finalHistory));
            } catch (Exception e) {
                Log.e(TAG, "Error searching history", e);
                mainHandler.post(() -> callback.onError("Error searching: " + e.getMessage()));
            }
        }).start();
    }
}
