package com.williamkanyensha.myrecipefinder.api;

import com.google.gson.annotations.SerializedName;
import com.williamkanyensha.myrecipefinder.models.Recipe;
import java.util.List;

public class RecipeSearchResponse {
    @SerializedName("results")
    private List<Recipe> results;
    
    @SerializedName("offset")
    private int offset;
    
    @SerializedName("number")
    private int number;
    
    @SerializedName("totalResults")
    private int totalResults;
    
    public RecipeSearchResponse() {
    }
    
    public List<Recipe> getResults() {
        return results;
    }
    
    public void setResults(List<Recipe> results) {
        this.results = results;
    }
    
    public int getOffset() {
        return offset;
    }
    
    public void setOffset(int offset) {
        this.offset = offset;
    }
    
    public int getNumber() {
        return number;
    }
    
    public void setNumber(int number) {
        this.number = number;
    }
    
    public int getTotalResults() {
        return totalResults;
    }
    
    public void setTotalResults(int totalResults) {
        this.totalResults = totalResults;
    }
}
