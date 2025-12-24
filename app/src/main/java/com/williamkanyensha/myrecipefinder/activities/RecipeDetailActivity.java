package com.williamkanyensha.myrecipefinder.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.text.HtmlCompat;
import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.williamkanyensha.myrecipefinder.R;
import com.williamkanyensha.myrecipefinder.databinding.ActivityRecipeDetailBinding;
import com.williamkanyensha.myrecipefinder.models.ExtendedIngredient;
import com.williamkanyensha.myrecipefinder.models.Recipe;
import com.williamkanyensha.myrecipefinder.repository.OfflineRecipeRepository;
import com.williamkanyensha.myrecipefinder.utils.NetworkUtil;

public class RecipeDetailActivity extends AppCompatActivity {
    private ActivityRecipeDetailBinding binding;
    private OfflineRecipeRepository repository;
    private Recipe recipe;
    private int recipeId;
    private boolean isFavorite = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRecipeDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        repository = new OfflineRecipeRepository(this);
        
        // Get recipe ID from intent
        recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
        String recipeTitle = getIntent().getStringExtra("RECIPE_TITLE");
        String recipeImage = getIntent().getStringExtra("RECIPE_IMAGE");
        
        if (recipeId == -1) {
            Toast.makeText(this, "Invalid recipe", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Set up toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(recipeTitle);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        // Load basic info first
        if (recipeImage != null) {
            Glide.with(this)
                    .load(recipeImage)
                    .placeholder(R.drawable.ic_placeholder)
                    .into(binding.recipeImage);
        }
        
        // Load detailed recipe information
        loadRecipeDetails();
        
        // Check favorite status
        checkFavoriteStatus();
        
        // Set up favorite button
        binding.favoriteButton.setOnClickListener(v -> toggleFavorite());
    }
    
    private void loadRecipeDetails() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        repository.getRecipeDetails(recipeId, new OfflineRecipeRepository.SingleRecipeCallback() {
            @Override
            public void onSuccess(Recipe loadedRecipe) {
                recipe = loadedRecipe;
                binding.progressBar.setVisibility(View.GONE);
                displayRecipeDetails();
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(RecipeDetailActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void displayRecipeDetails() {
        if (recipe == null) return;
        
        // Set title
        binding.recipeTitle.setText(recipe.getTitle());
        
        // Set image
        Glide.with(this)
                .load(recipe.getImage())
                .placeholder(R.drawable.ic_placeholder)
                .into(binding.recipeImage);
        
        // Set cooking info
        if (recipe.getReadyInMinutes() > 0) {
            binding.cookingTime.setText(recipe.getReadyInMinutes() + " min");
        }
        
        if (recipe.getServings() > 0) {
            binding.servings.setText(recipe.getServings() + " servings");
        }
        
        // Set summary
        if (recipe.getSummary() != null) {
            binding.summary.setText(HtmlCompat.fromHtml(recipe.getSummary(), HtmlCompat.FROM_HTML_MODE_COMPACT));
        }
        
        // Set ingredients
        if (recipe.getExtendedIngredients() != null && !recipe.getExtendedIngredients().isEmpty()) {
            binding.ingredientsChipGroup.removeAllViews();
            for (ExtendedIngredient ingredient : recipe.getExtendedIngredients()) {
                Chip chip = new Chip(this);
                chip.setText(ingredient.getOriginal());
                chip.setChipBackgroundColorResource(R.color.chip_background);
                binding.ingredientsChipGroup.addView(chip);
            }
        }
        
        // Set instructions
        if (recipe.getInstructions() != null) {
            binding.instructions.setText(HtmlCompat.fromHtml(recipe.getInstructions(), HtmlCompat.FROM_HTML_MODE_COMPACT));
        } else {
            binding.instructions.setText("No instructions available.");
        }
    }
    
    private void checkFavoriteStatus() {
        repository.isFavorited(recipeId, isFav -> {
            isFavorite = isFav;
            updateFavoriteButton();
        });
    }
    
    private void toggleFavorite() {
        if (recipe == null) {
            // Create minimal recipe object for favorites
            recipe = new Recipe(recipeId, 
                    getIntent().getStringExtra("RECIPE_TITLE"),
                    getIntent().getStringExtra("RECIPE_IMAGE"));
        }
        
        if (isFavorite) {
            repository.removeFromFavorites(recipeId, new OfflineRecipeRepository.FavoriteCallback() {
                @Override
                public void onSuccess() {
                    isFavorite = false;
                    updateFavoriteButton();
                    Toast.makeText(RecipeDetailActivity.this, 
                            "Removed from favorites", Toast.LENGTH_SHORT).show();
                }
                
                @Override
                public void onError(String error) {
                    Toast.makeText(RecipeDetailActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            repository.addToFavorites(recipe, new OfflineRecipeRepository.FavoriteCallback() {
                @Override
                public void onSuccess() {
                    isFavorite = true;
                    updateFavoriteButton();
                    Toast.makeText(RecipeDetailActivity.this, 
                            "Added to favorites", Toast.LENGTH_SHORT).show();
                }
                
                @Override
                public void onError(String error) {
                    Toast.makeText(RecipeDetailActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
    
    private void updateFavoriteButton() {
        if (isFavorite) {
            binding.favoriteButton.setImageResource(R.drawable.ic_favorite_filled);
        } else {
            binding.favoriteButton.setImageResource(R.drawable.ic_favorite_border);
        }
    }
}
