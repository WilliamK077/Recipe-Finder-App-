package com.williamkanyensha.myrecipefinder.repository;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.williamkanyensha.myrecipefinder.api.RecipeSearchResponse;
import com.williamkanyensha.myrecipefinder.api.RetrofitClient;
import com.williamkanyensha.myrecipefinder.api.SpoonacularApiService;
import com.williamkanyensha.myrecipefinder.models.Recipe;
import com.williamkanyensha.myrecipefinder.utils.Constants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecipeRepository {
    private static final String TAG = "RecipeRepository";
    private final SpoonacularApiService apiService;
    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;
    
    public RecipeRepository() {
        this.apiService = RetrofitClient.getApiService();
        this.firestore = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }
    
    // Search recipes by ingredients
    public void searchRecipesByIngredients(String ingredients, RecipeCallback callback) {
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
                    Log.d(TAG, "Successfully fetched recipes");
                    callback.onSuccess(response.body());
                } else {
                    String errorMsg = "Failed to fetch recipes: " + response.message();
                    Log.e(TAG, errorMsg);
                    callback.onError(errorMsg);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<List<Recipe>> call, @NonNull Throwable t) {
                String errorMsg = "Network error: " + t.getClass().getSimpleName() + " - " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                callback.onError(errorMsg);
            }
        });
    }
    
    // Get recipe details by ID
    public void getRecipeDetails(int recipeId, SingleRecipeCallback callback) {
        Call<Recipe> call = apiService.getRecipeInformation(
                recipeId,
                false,
                Constants.SPOONACULAR_API_KEY
        );
        
        call.enqueue(new Callback<Recipe>() {
            @Override
            public void onResponse(@NonNull Call<Recipe> call, @NonNull Response<Recipe> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch recipe details: " + response.message());
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<Recipe> call, @NonNull Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }
    
    // Search recipes with query
    public void searchRecipes(String query, RecipeCallback callback) {
        Call<RecipeSearchResponse> call = apiService.searchRecipes(
                query,
                Constants.DEFAULT_RECIPE_COUNT,
                true,
                Constants.SPOONACULAR_API_KEY
        );
        
        call.enqueue(new Callback<RecipeSearchResponse>() {
            @Override
            public void onResponse(@NonNull Call<RecipeSearchResponse> call, @NonNull Response<RecipeSearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().getResults());
                } else {
                    callback.onError("Failed to search recipes: " + response.message());
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<RecipeSearchResponse> call, @NonNull Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }
    
    // Add recipe to favorites
    public void addToFavorites(Recipe recipe, FavoriteCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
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
                    Log.d(TAG, "Recipe added to favorites");
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding to favorites", e);
                    callback.onError("Failed to add to favorites: " + e.getMessage());
                });
    }
    
    // Remove recipe from favorites
    public void removeFromFavorites(int recipeId, FavoriteCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        
        firestore.collection(Constants.COLLECTION_FAVORITES)
                .document(userId + "_" + recipeId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Recipe removed from favorites");
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error removing from favorites", e);
                    callback.onError("Failed to remove from favorites: " + e.getMessage());
                });
    }
    
    // Get all favorite recipes
    public void getFavorites(RecipeCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onError("User not authenticated");
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        
        firestore.collection(Constants.COLLECTION_FAVORITES)
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Recipe> favorites = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Recipe recipe = new Recipe();
                        recipe.setId(document.getLong("recipeId").intValue());
                        recipe.setTitle(document.getString("title"));
                        recipe.setImage(document.getString("image"));
                        recipe.setUserId(document.getString("userId"));
                        recipe.setTimestamp(document.getLong("timestamp"));
                        favorites.add(recipe);
                    }
                    callback.onSuccess(favorites);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting favorites", e);
                    callback.onError("Failed to get favorites: " + e.getMessage());
                });
    }
    
    // Check if recipe is favorite
    public void isFavorite(int recipeId, FavoriteCheckCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onResult(false);
            return;
        }
        
        String userId = auth.getCurrentUser().getUid();
        
        firestore.collection(Constants.COLLECTION_FAVORITES)
                .document(userId + "_" + recipeId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    callback.onResult(documentSnapshot.exists());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking favorite status", e);
                    callback.onResult(false);
                });
    }
    
    // Callbacks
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
    
    public interface FavoriteCheckCallback {
        void onResult(boolean isFavorite);
    }
}
