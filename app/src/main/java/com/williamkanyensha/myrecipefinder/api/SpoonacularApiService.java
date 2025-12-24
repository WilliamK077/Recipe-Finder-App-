package com.williamkanyensha.myrecipefinder.api;

import com.williamkanyensha.myrecipefinder.models.Recipe;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SpoonacularApiService {
    
    // Search recipes by ingredients
    @GET("recipes/findByIngredients")
    Call<List<Recipe>> findRecipesByIngredients(
            @Query("ingredients") String ingredients,
            @Query("number") int number,
            @Query("ranking") int ranking,
            @Query("ignorePantry") boolean ignorePantry,
            @Query("apiKey") String apiKey
    );
    
    // Get recipe information by ID
    @GET("recipes/{id}/information")
    Call<Recipe> getRecipeInformation(
            @Path("id") int recipeId,
            @Query("includeNutrition") boolean includeNutrition,
            @Query("apiKey") String apiKey
    );
    
    // Search recipes with complex query
    @GET("recipes/complexSearch")
    Call<RecipeSearchResponse> searchRecipes(
            @Query("query") String query,
            @Query("number") int number,
            @Query("addRecipeInformation") boolean addRecipeInformation,
            @Query("apiKey") String apiKey
    );
}
