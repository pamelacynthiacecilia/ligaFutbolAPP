
package com.example.ligalocalfutbol.ui.clubes;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ligalocalfutbol.databinding.ItemClubBinding;

import java.util.ArrayList;
import java.util.List;

public class ClubAdapter
        extends RecyclerView.Adapter<ClubAdapter.ClubViewHolder> {

    public interface OnClubClickListener {
        void onClubClick(ClubItem club);
    }

    private final List<ClubItem> clubes = new ArrayList<>();
    private final OnClubClickListener listener;

    public ClubAdapter(OnClubClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ClubViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        ItemClubBinding binding = ItemClubBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new ClubViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ClubViewHolder holder,
            int position) {

        ClubItem club = clubes.get(position);

        holder.binding.textNombreClub.setText(club.nombre);

        holder.binding.getRoot().setOnClickListener(v -> {
            if (listener != null) {
                listener.onClubClick(club);
            }
        });
    }

    @Override
    public int getItemCount() {
        return clubes.size();
    }

    public void actualizarClubes(List<ClubItem> nuevaLista) {
        clubes.clear();
        clubes.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    static class ClubViewHolder extends RecyclerView.ViewHolder {

        final ItemClubBinding binding;

        ClubViewHolder(ItemClubBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
