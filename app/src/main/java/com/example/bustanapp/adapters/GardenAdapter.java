package com.example.bustanapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bustanapp.R;
import com.example.bustanapp.util.GardenState;

/**
 * Renders the garden as a grid of pots. The first {@code plants} pots show a grown
 * plant; the rest are empty pots waiting to be planted by a focus session.
 */
public class GardenAdapter extends RecyclerView.Adapter<GardenAdapter.PotHolder> {

    private int plants;

    public GardenAdapter(int plants) {
        this.plants = plants;
    }

    public void setPlants(int plants) {
        this.plants = plants;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PotHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_garden_pot, parent, false);
        return new PotHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PotHolder holder, int position) {
        boolean grown = position < plants;
        holder.pot.setImageResource(grown ? R.drawable.plant_stage3 : R.drawable.plant_stage0);
        holder.pot.setBackgroundResource(grown ? R.drawable.bg_pot : R.drawable.bg_pot_empty);
    }

    @Override
    public int getItemCount() {
        return GardenState.SLOTS;
    }

    static class PotHolder extends RecyclerView.ViewHolder {
        ImageView pot;
        PotHolder(@NonNull View itemView) {
            super(itemView);
            pot = itemView.findViewById(R.id.potImage);
        }
    }
}
