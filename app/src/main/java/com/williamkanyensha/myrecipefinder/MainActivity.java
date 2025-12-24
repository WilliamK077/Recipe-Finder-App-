package com.williamkanyensha.myrecipefinder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.williamkanyensha.myrecipefinder.activities.FavoritesActivity;
import com.williamkanyensha.myrecipefinder.activities.LoginActivity;
import com.williamkanyensha.myrecipefinder.activities.RecipeDetailActivity;
import com.williamkanyensha.myrecipefinder.activities.SearchHistoryActivity;
import com.williamkanyensha.myrecipefinder.adapters.IngredientAdapter;
import com.williamkanyensha.myrecipefinder.adapters.RecipeAdapter;
import com.williamkanyensha.myrecipefinder.databinding.ActivityMainBinding;
import com.williamkanyensha.myrecipefinder.models.Recipe;
import com.williamkanyensha.myrecipefinder.repository.OfflineRecipeRepository;
import com.williamkanyensha.myrecipefinder.utils.NetworkUtil;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private OfflineRecipeRepository repository;
    private IngredientAdapter ingredientAdapter;
    private RecipeAdapter recipeAdapter;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        auth = FirebaseAuth.getInstance();
        repository = new OfflineRecipeRepository(this);
        
        // Check if user is logged in
        if (auth.getCurrentUser() == null) {
            navigateToLogin();
            return;
        }
        
        // Set up toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Recipe Finder");
        }
        
        setupRecyclerViews();
        setupClickListeners();
    }
    
    private void setupRecyclerViews() {
        // Ingredient RecyclerView
        ingredientAdapter = new IngredientAdapter(this, position -> {
            ingredientAdapter.removeIngredient(position);
        });
        binding.ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.ingredientsRecyclerView.setAdapter(ingredientAdapter);
        
        // Recipe RecyclerView
        recipeAdapter = new RecipeAdapter(this, this::openRecipeDetail);
        binding.recipesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recipesRecyclerView.setAdapter(recipeAdapter);
    }
    
    private void setupClickListeners() {
        binding.addIngredientButton.setOnClickListener(v -> addIngredient());
        binding.searchButton.setOnClickListener(v -> searchRecipes());
    }
    
    private void addIngredient() {
        String ingredient = binding.ingredientEditText.getText().toString().trim();
        
        if (TextUtils.isEmpty(ingredient)) {
            binding.ingredientEditText.setError("Enter an ingredient");
            return;
        }
        
        ingredientAdapter.addIngredient(ingredient);
        binding.ingredientEditText.setText("");
        binding.ingredientEditText.clearFocus();
    }
    
    private void searchRecipes() {
        List<String> ingredients = ingredientAdapter.getIngredients();
        
        if (ingredients.isEmpty()) {
            Toast.makeText(this, "Please add at least one ingredient", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Convert ingredients list to comma-separated string
        String ingredientsString = TextUtils.join(",", ingredients);
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.recipesRecyclerView.setVisibility(View.GONE);
        binding.emptyView.setVisibility(View.GONE);
        
        // Show offline indicator if not connected
        boolean isOnline = NetworkUtil.isNetworkAvailable(this);
        if (!isOnline) {
            Toast.makeText(this, "Offline mode: Showing cached results", Toast.LENGTH_SHORT).show();
        }
        
        repository.searchRecipesByIngredients(ingredientsString, new OfflineRecipeRepository.RecipeCallback() {
            @Override
            public void onSuccess(List<Recipe> recipes) {
                binding.progressBar.setVisibility(View.GONE);
                
                if (recipes.isEmpty()) {
                    binding.emptyView.setVisibility(View.VISIBLE);
                    binding.recipesRecyclerView.setVisibility(View.GONE);
                } else {
                    binding.emptyView.setVisibility(View.GONE);
                    binding.recipesRecyclerView.setVisibility(View.VISIBLE);
                    recipeAdapter.setRecipes(recipes);
                }
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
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
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_favorites) {
            startActivity(new Intent(this, FavoritesActivity.class));
            return true;
        } else if (id == R.id.action_search_history) {
            startActivityForResult(new Intent(this, SearchHistoryActivity.class), 1001);
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void logout() {
        auth.signOut();
        navigateToLogin();
    }
    
    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Handle return from search history with a query to search
        if (requestCode == 1001 && resultCode == RESULT_OK && data != null) {
            String searchQuery = data.getStringExtra("SEARCH_QUERY");
            if (searchQuery != null && !searchQuery.isEmpty()) {
                // Clear current ingredients and add the ones from history
                ingredientAdapter.clear();
                String[] ingredients = searchQuery.split(",");
                for (String ingredient : ingredients) {
                    ingredientAdapter.addIngredient(ingredient.trim());
                }

                // Perform the search immediately
                searchRecipes();
            }
        }
    }
}