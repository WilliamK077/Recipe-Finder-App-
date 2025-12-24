package com.williamkanyensha.myrecipefinder.database.converters;

import androidx.room.TypeConverter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.williamkanyensha.myrecipefinder.models.ExtendedIngredient;
import com.williamkanyensha.myrecipefinder.models.Ingredient;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Type converters for Room database
 * Converts complex types to/from JSON strings for storage
 */
public class ListConverter {
    private static final Gson gson = new Gson();
    
    /**
     * Convert List of Ingredients to JSON string
     */
    @TypeConverter
    public static String ingredientListToJson(List<Ingredient> ingredients) {
        if (ingredients == null) {
            return null;
        }
        return gson.toJson(ingredients);
    }
    
    /**
     * Convert JSON string to List of Ingredients
     */
    @TypeConverter
    public static List<Ingredient> jsonToIngredientList(String json) {
        if (json == null) {
            return null;
        }
        Type type = new TypeToken<List<Ingredient>>() {}.getType();
        return gson.fromJson(json, type);
    }
    
    /**
     * Convert List of ExtendedIngredients to JSON string
     */
    @TypeConverter
    public static String extendedIngredientListToJson(List<ExtendedIngredient> ingredients) {
        if (ingredients == null) {
            return null;
        }
        return gson.toJson(ingredients);
    }
    
    /**
     * Convert JSON string to List of ExtendedIngredients
     */
    @TypeConverter
    public static List<ExtendedIngredient> jsonToExtendedIngredientList(String json) {
        if (json == null) {
            return null;
        }
        Type type = new TypeToken<List<ExtendedIngredient>>() {}.getType();
        return gson.fromJson(json, type);
    }
    
    /**
     * Convert any object to JSON string
     */
    public static String toJson(Object object) {
        if (object == null) {
            return null;
        }
        return gson.toJson(object);
    }
    
    /**
     * Convert JSON string to object of given type
     */
    public static <T> T fromJson(String json, Type typeOfT) {
        if (json == null) {
            return null;
        }
        return gson.fromJson(json, typeOfT);
    }
    
    /**
     * Convert JSON string to object of given class
     */
    public static <T> T fromJson(String json, Class<T> classOfT) {
        if (json == null) {
            return null;
        }
        return gson.fromJson(json, classOfT);
    }
}
