package com.williamkanyensha.myrecipefinder.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.williamkanyensha.myrecipefinder.adapters.RecipeAdapter;
import com.williamkanyensha.myrecipefinder.databinding.ActivityFavoritesBinding;
import com.williamkanyensha.myrecipefinder.models.Recipe;
import com.williamkanyensha.myrecipefinder.repository.OfflineRecipeRepository;
import com.williamkanyensha.myrecipefinder.utils.NetworkUtil;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {
    private ActivityFavoritesBinding binding;
    private OfflineRecipeRepository repository;
    private RecipeAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        repository = new OfflineRecipeRepository(this);
        
        // Set up toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Favorite Recipes");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        // Set up RecyclerView
        setupRecyclerView();
        
        // Load favorites
        loadFavorites();
    }
    
    private void setupRecyclerView() {
        adapter = new RecipeAdapter(this, this::openRecipeDetail);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }
    
    private void loadFavorites() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyView.setVisibility(View.GONE);
        
        // Show offline indicator if not connected
        boolean isOnline = NetworkUtil.isNetworkAvailable(this);
        if (!isOnline) {
            Toast.makeText(this, "Offline mode: Showing local favorites", Toast.LENGTH_SHORT).show();
        }
        
        repository.getFavorites(new OfflineRecipeRepository.RecipeCallback() {
            @Override
            public void onSuccess(List<Recipe> recipes) {
                binding.progressBar.setVisibility(View.GONE);
                
                if (recipes.isEmpty()) {
                    binding.emptyView.setVisibility(View.VISIBLE);
                    binding.recyclerView.setVisibility(View.GONE);
                } else {
                    binding.emptyView.setVisibility(View.GONE);
                    binding.recyclerView.setVisibility(View.VISIBLE);
                    adapter.setRecipes(recipes);
                }
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
                Toast.makeText(FavoritesActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void openRecipeDetail(Recipe recipe) {
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        intent.putExtra("RECIPE_ID", recipe.getId());
        intent.putExtra("RECIPE_TITLE", recipe.getTitle());
        intent.putExtra("RECIPE_IMAGE", recipe.getImage());
        startActivity(intent);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload favorites when returning to this activity
        loadFavorites();
    }
}
