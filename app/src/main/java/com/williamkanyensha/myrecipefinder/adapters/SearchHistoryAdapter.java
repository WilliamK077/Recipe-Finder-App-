package com.williamkanyensha.myrecipefinder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.williamkanyensha.myrecipefinder.databinding.ItemSearchHistoryBinding;
import com.williamkanyensha.myrecipefinder.database.entities.SearchHistoryEntity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SearchHistoryAdapter extends RecyclerView.Adapter<SearchHistoryAdapter.SearchHistoryViewHolder> {
    private Context context;
    private List<SearchHistoryEntity> searchHistory;
    private OnSearchHistoryClickListener clickListener;
    private OnSearchHistoryDeleteListener deleteListener;
    
    public interface OnSearchHistoryClickListener {
        void onSearchHistoryClick(SearchHistoryEntity historyItem);
    }
    
    public interface OnSearchHistoryDeleteListener {
        void onSearchHistoryDelete(SearchHistoryEntity historyItem);
    }
    
    public SearchHistoryAdapter(Context context, OnSearchHistoryClickListener clickListener, 
                                OnSearchHistoryDeleteListener deleteListener) {
        this.context = context;
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
        this.searchHistory = new ArrayList<>();
    }
    
    @NonNull
    @Override
    public SearchHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSearchHistoryBinding binding = ItemSearchHistoryBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new SearchHistoryViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SearchHistoryViewHolder holder, int position) {
        SearchHistoryEntity item = searchHistory.get(position);
        holder.bind(item);
    }
    
    @Override
    public int getItemCount() {
        return searchHistory.size();
    }
    
    public void setSearchHistory(List<SearchHistoryEntity> history) {
        this.searchHistory = new ArrayList<>(history);
        notifyDataSetChanged();
    }
    
    public void removeItem(int position) {
        if (position >= 0 && position < searchHistory.size()) {
            searchHistory.remove(position);
            notifyItemRemoved(position);
        }
    }
    
    private String getRelativeTimeString(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;
        
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (seconds < 60) {
            return "Just now";
        } else if (minutes < 60) {
            return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
        } else if (hours < 24) {
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        } else if (days < 7) {
            return days + (days == 1 ? " day ago" : " days ago");
        } else {
            SimpleDateFormat format = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return format.format(new Date(timestamp));
        }
    }
    
    class SearchHistoryViewHolder extends RecyclerView.ViewHolder {
        private ItemSearchHistoryBinding binding;
        
        SearchHistoryViewHolder(ItemSearchHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        void bind(SearchHistoryEntity item) {
            // Set search query text
            binding.searchQuery.setText(item.getSearchQuery());
            
            // Set timestamp
            binding.timestamp.setText(getRelativeTimeString(item.getTimestamp()));
            
            // Set result count
            String resultText = item.getResultCount() + (item.getResultCount() == 1 ? " result" : " results");
            binding.resultCount.setText(resultText);
            
            // Set click listener for the card
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onSearchHistoryClick(item);
                }
            });
            
            // Set delete button click listener
            binding.deleteButton.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onSearchHistoryDelete(item);
                }
            });
        }
    }
}
