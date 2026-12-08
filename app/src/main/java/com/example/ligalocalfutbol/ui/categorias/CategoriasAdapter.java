package com.example.ligalocalfutbol.ui.categorias;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ligalocalfutbol.databinding.ItemCategoriaBinding;
import com.example.ligalocalfutbol.modelo.Categoria;

import java.util.ArrayList;
import java.util.List;

public class CategoriasAdapter extends
        RecyclerView.Adapter<CategoriasAdapter.CategoriaViewHolder> {

    private final List<Categoria> categorias = new ArrayList<>();

    @NonNull
    @Override
    public CategoriaViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        ItemCategoriaBinding binding =
                ItemCategoriaBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new CategoriaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CategoriaViewHolder holder,
            int position) {

        Categoria categoria = categorias.get(position);

        holder.binding.textNombreCategoria.setText(
                categoria.getNombre()
        );

        holder.binding.textEdadesCategoria.setText(
                "Edad mínima: " + categoria.getEdadMin()
                        + " | Edad máxima: " + categoria.getEdadMax()
        );

        holder.binding.getRoot().setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoriaClick(categoria);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categorias.size();
    }

    public void actualizarCategorias(List<Categoria> nuevasCategorias) {
        categorias.clear();

        if (nuevasCategorias != null) {
            categorias.addAll(nuevasCategorias);
        }

        notifyDataSetChanged();
    }


    public interface OnCategoriaClickListener {
        void onCategoriaClick(Categoria categoria);
    }

    private OnCategoriaClickListener listener;

    public void setOnCategoriaClickListener(
            OnCategoriaClickListener listener) {
        this.listener = listener;
    }

    static class CategoriaViewHolder
            extends RecyclerView.ViewHolder {

        final ItemCategoriaBinding binding;

        public CategoriaViewHolder(ItemCategoriaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
