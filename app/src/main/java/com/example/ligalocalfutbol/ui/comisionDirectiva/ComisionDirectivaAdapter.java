package com.example.ligalocalfutbol.ui.comisionDirectiva;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ligalocalfutbol.databinding.ItemIntegranteComisionBinding;
import com.example.ligalocalfutbol.modelo.ComisionDirectiva;

import java.util.ArrayList;
import java.util.List;

public class ComisionDirectivaAdapter
        extends RecyclerView.Adapter<ComisionDirectivaAdapter.IntegranteViewHolder> {

    private final List<ComisionDirectiva> integrantes = new ArrayList<>();

    // Actualizar datos del listado
    public void actualizarIntegrantes(List<ComisionDirectiva> nuevaLista) {

        integrantes.clear();

        if (nuevaLista != null) {
            integrantes.addAll(nuevaLista);
        }

        notifyDataSetChanged();
    }

    // Crear la vista de cada integrante
    @NonNull
    @Override
    public IntegranteViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        ItemIntegranteComisionBinding binding =
                ItemIntegranteComisionBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new IntegranteViewHolder(binding);
    }

    // Asignar los datos a cada vista
    @Override
    public void onBindViewHolder(
            @NonNull IntegranteViewHolder holder, int position) {

        ComisionDirectiva integrante = integrantes.get(position);

        holder.binding.textNombreIntegrante.setText(
                mostrar(integrante.getNombre()) + " " +
                        mostrar(integrante.getApellido())
        );

        holder.binding.textPuestoIntegrante.setText(
                "Cargo: " + mostrar(integrante.getPuesto())
        );

        holder.binding.textClubIntegrante.setText(
                "Club ID: " + integrante.getIdClub()
        );

        holder.binding.textContactoIntegrante.setText(
                "DNI: " + mostrar(integrante.getDni()) +
                        "  |  Tel: " + mostrar(integrante.getTelefono())
        );
        //fila seleccionable
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(integrante);
            }
        });
    }

    @Override
    public int getItemCount() {
        return integrantes.size();
    }

    private String mostrar(String valor) {
        return valor == null || valor.trim().isEmpty()
                ? "-"
                : valor;
    }

    // Mantener la referencia a las vistas
    static class IntegranteViewHolder extends RecyclerView.ViewHolder {

        final ItemIntegranteComisionBinding binding;

        IntegranteViewHolder(ItemIntegranteComisionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }


    public interface OnIntegranteClickListener {
        void onClick(ComisionDirectiva integrante);
    }

    private OnIntegranteClickListener listener;

    public void setOnIntegranteClickListener(
            OnIntegranteClickListener listener) {

        this.listener = listener;
    }

}
