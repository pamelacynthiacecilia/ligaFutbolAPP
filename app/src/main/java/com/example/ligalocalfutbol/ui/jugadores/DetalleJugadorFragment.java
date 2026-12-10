
package com.example.ligalocalfutbol.ui.jugadores;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentDetalleJugadorBinding;
import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

public class DetalleJugadorFragment extends Fragment {

    private FragmentDetalleJugadorBinding binding;

    // ViewModels
    private DetalleJugadorViewModel viewModel;
    private DisponibilidadPaseViewModel paseViewModel;

    private int idJugador = -1;
    private boolean esPresidente = false;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentDetalleJugadorBinding.inflate(
                inflater,
                container,
                false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // 1. Inicializar ViewModels
        viewModel = new ViewModelProvider(this)
                .get(DetalleJugadorViewModel.class);

        paseViewModel = new ViewModelProvider(this)
                .get(DisponibilidadPaseViewModel.class);

        // 2. Recuperar ID del jugador
        if (getArguments() != null) {
            idJugador = getArguments().getInt("idJugador", -1);
        }

        // 3. Consultar rol del usuario autenticado
        String rol = SessionManager.leerRol(requireContext());

        boolean esAdmin = "Admin".equalsIgnoreCase(rol);
        esPresidente = "Presidente".equalsIgnoreCase(rol);

        // Edición general: solo Admin
        binding.btnEditarJugador.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

        binding.btnEditarJugador.setEnabled(false);

        // Disponibilidad de pase: inicialmente oculta
        binding.btnModificarDispPase.setVisibility(View.GONE);
        binding.btnModificarDispPase.setEnabled(false);

        // 4. Configurar botón Editar jugador
        binding.btnEditarJugador.setOnClickListener(v -> {

            if (!esAdmin) {
                return;
            }

            Jugador jugador = viewModel.getJugador().getValue();

            if (jugador == null || jugador.getId() <= 0) {
                return;
            }

            Bundle argumentos = new Bundle();

            argumentos.putInt(
                    "idJugador",
                    jugador.getId()
            );

            argumentos.putInt(
                    "idClub",
                    jugador.getIdClub()
            );

            argumentos.putString(
                    "nombreClub",
                    jugador.getNombreClub()
            );

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_detalleJugador_to_editarJugador,
                    argumentos
            );
        });

        // 5. Botón Modificar disponibilidad de pase
        binding.btnModificarDispPase.setOnClickListener(v -> {

            if (!esPresidente ||
                    !Boolean.TRUE.equals(
                            paseViewModel.getPuedeModificar().getValue())) {
                return;
            }

            Jugador jugador = viewModel.getJugador().getValue();

            if (jugador == null || jugador.getId() <= 0) {
                return;
            }

            mostrarDialogoDisponibilidad(jugador);
        });

        // 6. Observar datos del jugador
        viewModel.getJugador().observe(
                getViewLifecycleOwner(),
                jugador -> {

                    if (jugador != null) {
                        mostrarJugador(jugador);
                    }

                    boolean estaCargando = Boolean.TRUE.equals(
                            viewModel.getCargando().getValue()
                    );

                    binding.btnEditarJugador.setEnabled(
                            esAdmin && jugador != null && !estaCargando
                    );

                    actualizarBotonPase();
                }
        );

        // 7. Observar carga del detalle
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> {

                    boolean estaCargando =
                            Boolean.TRUE.equals(cargando);

                    binding.progressDetalleJugador.setVisibility(
                            estaCargando ? View.VISIBLE : View.GONE
                    );

                    Jugador jugador =
                            viewModel.getJugador().getValue();

                    binding.btnEditarJugador.setEnabled(
                            esAdmin && !estaCargando && jugador != null
                    );

                    actualizarBotonPase();
                }
        );

        // 8. Observar errores del detalle
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> {

                    boolean hayError =
                            error != null && !error.isEmpty();

                    binding.textErrorDetalleJugador.setVisibility(
                            hayError ? View.VISIBLE : View.GONE
                    );

                    if (hayError) {
                        binding.textErrorDetalleJugador.setText(error);
                    }
                }
        );

        // 9. Observar permiso del Presidente
        paseViewModel.getPuedeModificar().observe(
                getViewLifecycleOwner(),
                permitido -> actualizarBotonPase()
        );

        // 10. Observar actualización en proceso
        paseViewModel.getGuardando().observe(
                getViewLifecycleOwner(),
                guardando -> actualizarBotonPase()
        );

        // 11. Observar actualización exitosa
        paseViewModel.getActualizado().observe(
                getViewLifecycleOwner(),
                actualizado -> {

                    if (Boolean.TRUE.equals(actualizado)) {

                        paseViewModel.limpiarActualizado();

                        Toast.makeText(
                                requireContext(),
                                "Disponibilidad de pase actualizada correctamente.",
                                Toast.LENGTH_SHORT
                        ).show();

                        // Refrescar los datos del jugador
                        viewModel.cargarJugador(idJugador);

                        // Avisar al listado que debe actualizarse
                        NavController navController =
                                NavHostFragment.findNavController(this);

                        try {

                            navController.getBackStackEntry(
                                            R.id.nav_jugadores
                                    ).getSavedStateHandle()
                                    .set("jugadorActualizado", true);

                        } catch (IllegalArgumentException ignored) {
                            // El listado no está en la pila
                        }
                    }
                }
        );

        // 12. Observar errores de disponibilidad
        paseViewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> {

                    if (error != null && !error.isEmpty()) {

                        paseViewModel.limpiarError();

                        Toast.makeText(
                                requireContext(),
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // 13. Controlar visibilidad de disponibilidad
    private void actualizarBotonPase() {

        if (binding == null || paseViewModel == null) {
            return;
        }

        boolean autorizado = Boolean.TRUE.equals(
                paseViewModel.getPuedeModificar().getValue()
        );

        boolean guardando = Boolean.TRUE.equals(
                paseViewModel.getGuardando().getValue()
        );

        boolean cargandoDetalle = Boolean.TRUE.equals(
                viewModel.getCargando().getValue()
        );

        Jugador jugador = viewModel.getJugador().getValue();

        boolean mostrarBoton =
                esPresidente && autorizado;

        binding.btnModificarDispPase.setVisibility(
                mostrarBoton ? View.VISIBLE : View.GONE
        );

        binding.btnModificarDispPase.setEnabled(
                mostrarBoton
                        && !guardando
                        && !cargandoDetalle
                        && jugador != null
        );
    }

    // 14. Diálogo para modificar disponibilidad

    private void mostrarDialogoDisponibilidad(Jugador jugador) {

        String[] opciones = {
                "Sí - Disponible para pase",
                "No - No disponible para pase"
        };

        String disponibilidadActual = jugador.getDispPase() ? "Sí" : "No";

        int seleccionInicial;

        if ("Sí".equalsIgnoreCase(disponibilidadActual)
                || "Si".equalsIgnoreCase(disponibilidadActual)) {
            seleccionInicial = 0;

        } else if ("No".equalsIgnoreCase(disponibilidadActual)) {
            seleccionInicial = 1;

        } else {
            seleccionInicial = -1;
        }

        final int[] seleccion = {seleccionInicial};

        new AlertDialog.Builder(requireContext())
                .setTitle(
                        "Disponibilidad de pase\n"
                                + jugador.getNombre() + " "
                                + jugador.getApellido()
                )
                .setSingleChoiceItems(
                        opciones,
                        seleccionInicial,
                        (dialog, which) -> {
                            seleccion[0] = which;
                        }
                )
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(
                        "Guardar",
                        (dialog, which) -> {

                            if (seleccion[0] < 0) {

                                Toast.makeText(
                                        requireContext(),
                                        "Seleccioná una opción.",
                                        Toast.LENGTH_SHORT
                                ).show();
                                return;
                            }

                            String nuevoValor =
                                    seleccion[0] == 0 ? "Sí" : "No";

                            // Evitar guardar el mismo valor
                            if (seleccion[0] == seleccionInicial) {

                                Toast.makeText(
                                        requireContext(),
                                        "La disponibilidad no fue modificada.",
                                        Toast.LENGTH_SHORT
                                ).show();
                                return;
                            }

                            paseViewModel.actualizarDisponibilidad(
                                    jugador.getId(),
                                    nuevoValor
                            );
                        }
                )
                .show();
    }

    // 15. Actualizar datos y permisos al ingresar
    @Override
    public void onResume() {
        super.onResume();

        if (idJugador <= 0) {
            return;
        }

        // Consultar datos actualizados del jugador
        if (viewModel != null) {
            viewModel.cargarJugador(idJugador);
        }

        // Solo Presidente consulta permiso de pase
        if (esPresidente && paseViewModel != null) {
            paseViewModel.verificarPermiso(idJugador);
        }
    }

    // 16. Mostrar información del jugador
    private void mostrarJugador(Jugador jugador) {

        binding.textNombreDetalleJugador.setText(
                jugador.getNombre() + " " + jugador.getApellido()
        );

        binding.textDniDetalleJugador.setText(
                "DNI: " + (
                        jugador.getDni() != null
                                && !jugador.getDni().trim().isEmpty()
                                ? jugador.getDni()
                                : "Sin registrar"
                )
        );

        binding.textFechaNacDetalleJugador.setText(
                "Fecha de nacimiento: " + jugador.getFechaNac()
        );

        binding.textClubDetalleJugador.setText(
                "Club: " + mostrarValor(jugador.getNombreClub())
        );

        binding.textCategoriaDetalleJugador.setText(
                "Categoría: " + mostrarValor(
                        jugador.getNombreCategoria()
                )
        );

        binding.textEstadoDetalleJugador.setText(
                "Estado: " + jugador.getEstado()
        );


        binding.textPaseDetalleJugador.setText(
                "Disponibilidad de pase: "
                        + (jugador.getDispPase() ? "Sí" : "No")
        );


        // Fotografía del jugador
        String imagenPerfil = jugador.getImagenPerfil();

        if (imagenPerfil != null
                && !imagenPerfil.trim().isEmpty()) {

            String ruta = imagenPerfil.startsWith("/")
                    ? imagenPerfil.substring(1)
                    : imagenPerfil;

            String urlImagen = ApiClient.getBaseUrl() + ruta;

            Glide.with(this)
                    .load(urlImagen)
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .error(android.R.drawable.ic_menu_myplaces)
                    .into(binding.imagenPerfilDetalle);

        } else {

            Glide.with(this).clear(
                    binding.imagenPerfilDetalle
            );

            binding.imagenPerfilDetalle.setImageResource(
                    android.R.drawable.ic_menu_myplaces
            );
        }
    }

    // Mostrar valor o texto predeterminado
    private String mostrarValor(String valor) {

        return valor == null || valor.trim().isEmpty()
                ? "Sin información"
                : valor;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
