package com.williamkanyensha.myrecipefinder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.williamkanyensha.myrecipefinder.R;
import java.util.ArrayList;
import java.util.List;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.IngredientViewHolder> {
    private Context context;
    private List<String> ingredients;
    private OnIngredientRemoveListener listener;
    
    public interface OnIngredientRemoveListener {
        void onIngredientRemove(int position);
    }
    
    public IngredientAdapter(Context context, OnIngredientRemoveListener listener) {
        this.context = context;
        this.ingredients = new ArrayList<>();
        this.listener = listener;
    }
    
    public void setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
        notifyDataSetChanged();
    }
    
    public void addIngredient(String ingredient) {
        this.ingredients.add(ingredient);
        notifyItemInserted(ingredients.size() - 1);
    }
    
    public void removeIngredient(int position) {
        if (position >= 0 && position < ingredients.size()) {
            this.ingredients.remove(position);
            notifyItemRemoved(position);
        }
    }
    
    public void clear() {
        int size = ingredients.size();
        this.ingredients.clear();
        notifyItemRangeRemoved(0, size);
    }
    
    public List<String> getIngredients() {
        return ingredients;
    }
    
    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ingredient, parent, false);
        return new IngredientViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        String ingredient = ingredients.get(position);
        holder.bind(ingredient, position);
    }
    
    @Override
    public int getItemCount() {
        return ingredients.size();
    }
    
    class IngredientViewHolder extends RecyclerView.ViewHolder {
        TextView ingredientName;
        ImageButton removeButton;
        
        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            ingredientName = itemView.findViewById(R.id.ingredientName);
            removeButton = itemView.findViewById(R.id.removeButton);
        }
        
        public void bind(String ingredient, int position) {
            ingredientName.setText(ingredient);
            
            removeButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onIngredientRemove(position);
                }
            });
        }
    }
}
