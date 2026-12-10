package com.example.ligalocalfutbol.ui.comisionDirectiva;

import android.view.LayoutInflater;
import android.view.View;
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

    // Datos recibidos desde el Fragment
    private final boolean esAdmin;
    private final String nombreClub;

    private OnIntegranteClickListener listener;

    public ComisionDirectivaAdapter(
            boolean esAdmin,
            String nombreClub) {

        this.esAdmin = esAdmin;
        this.nombreClub = nombreClub != null ? nombreClub : "";
    }

    // Actualizar datos del listado
    public void actualizarIntegrantes(List<ComisionDirectiva> nuevaLista) {

        integrantes.clear();

        if (nuevaLista != null) {
            integrantes.addAll(nuevaLista);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IntegranteViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        ItemIntegranteComisionBinding binding =
                ItemIntegranteComisionBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new IntegranteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull IntegranteViewHolder holder,
            int position) {

        ComisionDirectiva integrante = integrantes.get(position);

        // Nombre y apellido
        holder.binding.textNombreIntegrante.setText(
                mostrar(integrante.getNombre()) + " " +
                        mostrar(integrante.getApellido())
        );

        // Cargo
        holder.binding.textPuestoIntegrante.setText(
                "Cargo: " + mostrar(integrante.getPuesto())
        );

        // Mostrar nombre del club en lugar del ID
        holder.binding.textClubIntegrante.setText(
                "Club: " + mostrar(nombreClub)
        );


        // Información de contacto: solo Admin
        holder.binding.textContactoIntegrante.setText(
                "DNI: " + mostrar(integrante.getDni()) +
                        "  |  Tel: " + mostrar(integrante.getTelefono())
        );

        holder.binding.textContactoIntegrante.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

        // Flecha de navegación: solo Admin
        holder.binding.textFlechaDetalle.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );


        // Datos personales: solo Admin
        holder.binding.textContactoIntegrante.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

        if (esAdmin) {

            // Permitir navegar al detalle
            holder.itemView.setClickable(true);
            holder.itemView.setFocusable(true);

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onClick(integrante);
                }
            });

        } else {

            // Solo consulta: deshabilitar navegación
            holder.itemView.setOnClickListener(null);
            holder.itemView.setClickable(false);
            holder.itemView.setFocusable(false);
        }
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

    static class IntegranteViewHolder
            extends RecyclerView.ViewHolder {

        final ItemIntegranteComisionBinding binding;

        IntegranteViewHolder(
                ItemIntegranteComisionBinding binding) {

            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public interface OnIntegranteClickListener {
        void onClick(ComisionDirectiva integrante);
    }

    public void setOnIntegranteClickListener(
            OnIntegranteClickListener listener) {

        this.listener = listener;
    }
}
