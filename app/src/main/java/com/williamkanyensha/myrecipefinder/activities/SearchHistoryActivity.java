package com.williamkanyensha.myrecipefinder.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.williamkanyensha.myrecipefinder.adapters.SearchHistoryAdapter;
import com.williamkanyensha.myrecipefinder.databinding.ActivitySearchHistoryBinding;
import com.williamkanyensha.myrecipefinder.database.entities.SearchHistoryEntity;
import com.williamkanyensha.myrecipefinder.repository.OfflineRecipeRepository;
import com.williamkanyensha.myrecipefinder.utils.NetworkUtil;
import com.google.firebase.auth.FirebaseAuth;
import java.util.List;

public class SearchHistoryActivity extends AppCompatActivity {
    private ActivitySearchHistoryBinding binding;
    private OfflineRecipeRepository repository;
    private SearchHistoryAdapter adapter;
    private FirebaseAuth auth;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        repository = new OfflineRecipeRepository(this);
        auth = FirebaseAuth.getInstance();
        
        // Set up toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Search History");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        // Set up RecyclerView
        setupRecyclerView();
        
        // Load search history
        loadSearchHistory();
        
        // Set up clear history button
        binding.clearHistoryButton.setOnClickListener(v -> clearSearchHistory());
    }
    
    private void setupRecyclerView() {
        adapter = new SearchHistoryAdapter(this, this::onSearchHistoryItemClicked, this::onSearchHistoryItemDeleted);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }
    
    private void loadSearchHistory() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyView.setVisibility(View.GONE);
        
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "anonymous";
        
        // Show offline indicator if not connected
        boolean isOnline = NetworkUtil.isNetworkAvailable(this);
        if (!isOnline) {
            Toast.makeText(this, "Offline mode: Showing local search history", Toast.LENGTH_SHORT).show();
        }
        
        repository.getSearchHistory(userId, new OfflineRecipeRepository.SearchHistoryCallback() {
            @Override
            public void onSuccess(List<SearchHistoryEntity> searchHistory) {
                binding.progressBar.setVisibility(View.GONE);
                
                if (searchHistory.isEmpty()) {
                    binding.emptyView.setVisibility(View.VISIBLE);
                    binding.recyclerView.setVisibility(View.GONE);
                    binding.clearHistoryButton.setVisibility(View.GONE);
                } else {
                    binding.emptyView.setVisibility(View.GONE);
                    binding.recyclerView.setVisibility(View.VISIBLE);
                    binding.clearHistoryButton.setVisibility(View.VISIBLE);
                    adapter.setSearchHistory(searchHistory);
                }
            }
            
            @Override
            public void onError(String error) {
                binding.progressBar.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
                binding.clearHistoryButton.setVisibility(View.GONE);
                Toast.makeText(SearchHistoryActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void onSearchHistoryItemClicked(SearchHistoryEntity historyItem) {
        // Return to MainActivity with the search query
        Intent intent = new Intent();
        intent.putExtra("SEARCH_QUERY", historyItem.getSearchQuery());
        setResult(RESULT_OK, intent);
        finish();
    }
    
    private void onSearchHistoryItemDeleted(SearchHistoryEntity historyItem) {
        // Delete the item from repository
        repository.deleteSearchHistoryItem(historyItem, new OfflineRecipeRepository.VoidCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(SearchHistoryActivity.this, "Search removed", Toast.LENGTH_SHORT).show();
                loadSearchHistory();
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(SearchHistoryActivity.this, "Failed to delete: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void clearSearchHistory() {
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "anonymous";
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Clear Search History")
            .setMessage("Are you sure you want to clear all search history?")
            .setPositiveButton("Yes", (dialog, which) -> {
                repository.clearSearchHistoryByUser(userId, new OfflineRecipeRepository.VoidCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(SearchHistoryActivity.this, "Search history cleared", Toast.LENGTH_SHORT).show();
                        loadSearchHistory();
                    }
                    
                    @Override
                    public void onError(String error) {
                        Toast.makeText(SearchHistoryActivity.this, "Failed to clear: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton("No", null)
            .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload search history when returning to this activity
        loadSearchHistory();
    }
}
