package com.williamkanyensha.myrecipefinder.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Recipe {
    @SerializedName("id")
    private int id;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("image")
    private String image;
    
    @SerializedName("imageType")
    private String imageType;
    
    @SerializedName("usedIngredientCount")
    private int usedIngredientCount;
    
    @SerializedName("missedIngredientCount")
    private int missedIngredientCount;
    
    @SerializedName("missedIngredients")
    private List<Ingredient> missedIngredients;
    
    @SerializedName("usedIngredients")
    private List<Ingredient> usedIngredients;
    
    @SerializedName("unusedIngredients")
    private List<Ingredient> unusedIngredients;
    
    @SerializedName("likes")
    private int likes;
    
    // For detailed recipe
    @SerializedName("readyInMinutes")
    private int readyInMinutes;
    
    @SerializedName("servings")
    private int servings;
    
    @SerializedName("sourceUrl")
    private String sourceUrl;
    
    @SerializedName("summary")
    private String summary;
    
    @SerializedName("instructions")
    private String instructions;
    
    @SerializedName("extendedIngredients")
    private List<ExtendedIngredient> extendedIngredients;
    
    // Firebase fields
    private String userId;
    private long timestamp;
    
    // Constructors
    public Recipe() {
    }
    
    public Recipe(int id, String title, String image) {
        this.id = id;
        this.title = title;
        this.image = image;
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
    
    public List<Ingredient> getMissedIngredients() {
        return missedIngredients;
    }
    
    public void setMissedIngredients(List<Ingredient> missedIngredients) {
        this.missedIngredients = missedIngredients;
    }
    
    public List<Ingredient> getUsedIngredients() {
        return usedIngredients;
    }
    
    public void setUsedIngredients(List<Ingredient> usedIngredients) {
        this.usedIngredients = usedIngredients;
    }
    
    public List<Ingredient> getUnusedIngredients() {
        return unusedIngredients;
    }
    
    public void setUnusedIngredients(List<Ingredient> unusedIngredients) {
        this.unusedIngredients = unusedIngredients;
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
    
    public List<ExtendedIngredient> getExtendedIngredients() {
        return extendedIngredients;
    }
    
    public void setExtendedIngredients(List<ExtendedIngredient> extendedIngredients) {
        this.extendedIngredients = extendedIngredients;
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
}
