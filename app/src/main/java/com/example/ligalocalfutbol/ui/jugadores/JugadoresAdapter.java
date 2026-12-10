package com.example.ligalocalfutbol.ui.jugadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.request.ApiClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JugadoresAdapter
        extends RecyclerView.Adapter<JugadoresAdapter.JugadorViewHolder> {

    // Listado completo recibido desde la API
    private final List<Jugador> jugadoresOriginales = new ArrayList<>();

    // Listado que se muestra en pantalla
    private final List<Jugador> jugadoresVisibles = new ArrayList<>();

    // Texto de búsqueda actual
    private String filtroActual = "";

    // Evento para seleccionar un jugador
    private OnJugadorClickListener listener;

    public interface OnJugadorClickListener {
        void onJugadorClick(Jugador jugador);
    }

    public void setOnJugadorClickListener(OnJugadorClickListener listener) {
        this.listener = listener;
    }

    // Crear la vista de cada jugador
    @NonNull
    @Override
    public JugadorViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_jugador, parent, false);

        return new JugadorViewHolder(view);
    }

    // Mostrar los datos del jugador
    @Override
    public void onBindViewHolder(
            @NonNull JugadorViewHolder holder,
            int position) {

        Jugador jugador = jugadoresVisibles.get(position);

        String nombreCompleto =
                jugador.getNombre() + " " + jugador.getApellido();

        holder.textNombreJugador.setText(nombreCompleto);

        holder.textDniJugador.setText(
                "DNI: " + (
                        jugador.getDni() != null
                                ? jugador.getDni()
                                : "Sin registrar"
                )
        );

        // Mostrar el nombre de la categoría
        holder.textCategoriaJugador.setText(
                "Categoría: " + jugador.getNombreCategoria()
        );

        holder.textEstadoJugador.setText(
                "Estado: " + jugador.getEstado()
        );

        holder.textDispPaseJugador.setText(
                "Disponibilidad de pase: " + (jugador.getDispPase()? "Sí" : "No")
        );

        // Imagen provisional hasta incorporar la foto real

        String imagenPerfil = jugador.getImagenPerfil();

        if (imagenPerfil != null && !imagenPerfil.trim().isEmpty()) {

            // Quitar la barra inicial de la ruta relativa
            String ruta = imagenPerfil.startsWith("/")
                    ? imagenPerfil.substring(1)
                    : imagenPerfil;

            // Construir la URL con la misma configuración de Clubes
            String urlImagen = ApiClient.getBaseUrl() + ruta;

            Glide.with(holder.itemView)
                    .load(urlImagen)
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .error(android.R.drawable.ic_menu_myplaces)
                    .into(holder.imagenJugador);

        } else {

            // Jugador sin fotografía
            Glide.with(holder.itemView)
                    .load((String) null)
                    .fallback(android.R.drawable.ic_menu_myplaces)
                    .into(holder.imagenJugador);
        }


        // Seleccionar jugador
        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {
                listener.onJugadorClick(jugador);
            }
        });
    }

    @Override
    public int getItemCount() {
        return jugadoresVisibles.size();
    }

    // Actualizar jugadores recibidos desde el ViewModel
    public void actualizarJugadores(List<Jugador> jugadores) {

        jugadoresOriginales.clear();

        if (jugadores != null) {
            jugadoresOriginales.addAll(jugadores);
        }

        // Mantener el filtro si había una búsqueda activa
        filtrar(filtroActual);
    }

    // Buscar jugadores por nombre, apellido o DNI
    public void filtrar(String texto) {

        filtroActual = texto == null
                ? ""
                : texto.trim().toLowerCase(Locale.ROOT);

        jugadoresVisibles.clear();

        for (Jugador jugador : jugadoresOriginales) {

            String nombre = jugador.getNombre() != null
                    ? jugador.getNombre()
                    : "";

            String apellido = jugador.getApellido() != null
                    ? jugador.getApellido()
                    : "";

            String dni = jugador.getDni() != null
                    ? jugador.getDni()
                    : "";

            String nombreCompleto =
                    (nombre + " " + apellido)
                            .toLowerCase(Locale.ROOT);

            boolean coincideNombre =
                    nombreCompleto.contains(filtroActual);

            boolean coincideDni =
                    dni.contains(filtroActual);

            if (coincideNombre || coincideDni) {
                jugadoresVisibles.add(jugador);
            }
        }

        notifyDataSetChanged();
    }

    // ViewHolder: referencias a los elementos del XML
    public static class JugadorViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imagenJugador;

        TextView textNombreJugador;
        TextView textDniJugador;
        TextView textCategoriaJugador;
        TextView textEstadoJugador;
        TextView textDispPaseJugador;

        public JugadorViewHolder(@NonNull View itemView) {
            super(itemView);

            imagenJugador = itemView.findViewById(
                    R.id.imagenJugador
            );

            textNombreJugador = itemView.findViewById(
                    R.id.textNombreJugador
            );

            textDniJugador = itemView.findViewById(
                    R.id.textDniJugador
            );

            textCategoriaJugador = itemView.findViewById(
                    R.id.textCategoriaJugador
            );

            textEstadoJugador = itemView.findViewById(
                    R.id.textEstadoJugador
            );

            textDispPaseJugador = itemView.findViewById(
                    R.id.textDispPaseJugador
            );
        }
    }
}
