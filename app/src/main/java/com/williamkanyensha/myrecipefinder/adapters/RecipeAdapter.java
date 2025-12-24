package com.williamkanyensha.myrecipefinder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.williamkanyensha.myrecipefinder.R;
import com.williamkanyensha.myrecipefinder.models.Recipe;
import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {
    private Context context;
    private List<Recipe> recipes;
    private OnRecipeClickListener listener;
    
    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }
    
    public RecipeAdapter(Context context, OnRecipeClickListener listener) {
        this.context = context;
        this.recipes = new ArrayList<>();
        this.listener = listener;
    }
    
    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes;
        notifyDataSetChanged();
    }
    
    public void addRecipes(List<Recipe> newRecipes) {
        this.recipes.addAll(newRecipes);
        notifyDataSetChanged();
    }
    
    public void clearRecipes() {
        this.recipes.clear();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.bind(recipe);
    }
    
    @Override
    public int getItemCount() {
        return recipes.size();
    }
    
    class RecipeViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView recipeImage;
        TextView recipeTitle;
        TextView usedIngredients;
        TextView missedIngredients;
        
        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            recipeImage = itemView.findViewById(R.id.recipeImage);
            recipeTitle = itemView.findViewById(R.id.recipeTitle);
            usedIngredients = itemView.findViewById(R.id.usedIngredients);
            missedIngredients = itemView.findViewById(R.id.missedIngredients);
        }
        
        public void bind(Recipe recipe) {
            recipeTitle.setText(recipe.getTitle());
            
            // Load image with Glide
            Glide.with(context)
                    .load(recipe.getImage())
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .centerCrop()
                    .into(recipeImage);
            
            // Display ingredient counts if available
            if (recipe.getUsedIngredientCount() > 0) {
                usedIngredients.setText("Used: " + recipe.getUsedIngredientCount());
                usedIngredients.setVisibility(View.VISIBLE);
            } else {
                usedIngredients.setVisibility(View.GONE);
            }
            
            if (recipe.getMissedIngredientCount() > 0) {
                missedIngredients.setText("Missing: " + recipe.getMissedIngredientCount());
                missedIngredients.setVisibility(View.VISIBLE);
            } else {
                missedIngredients.setVisibility(View.GONE);
            }
            
            // Set click listener
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRecipeClick(recipe);
                }
            });
        }
    }
}
