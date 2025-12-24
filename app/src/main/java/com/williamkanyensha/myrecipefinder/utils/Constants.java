package com.williamkanyensha.myrecipefinder.utils;

public class Constants {
    // Spoonacular API
    // IMPORTANT: Replace with your actual Spoonacular API key
    public static final String SPOONACULAR_API_KEY = "25c6a44beab942948aa5ef1373ed9894";
    
    // Firebase Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_FAVORITES = "favorites";
    
    // Shared Preferences
    public static final String PREF_NAME = "RecipeFinderPrefs";
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_USER_EMAIL = "userEmail";
    
    // Recipe search defaults
    public static final int DEFAULT_RECIPE_COUNT = 10;
    public static final int MAX_RECIPE_COUNT = 100;
    
    // Image URLs
    public static final String SPOONACULAR_IMAGE_BASE_URL = "https://spoonacular.com/cdn/ingredients_100x100/";
}
