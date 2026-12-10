package com.example.ligalocalfutbol.ui.jugadores;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentJugadoresBinding;
import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.request.SessionManager;

import java.util.List;

public class JugadoresFragment extends Fragment {

    private FragmentJugadoresBinding binding;
    private JugadoresViewModel viewModel;
    private JugadoresAdapter adapter;

    private int idClubSeleccionado = -1;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        // Inicializar View Binding
        binding = FragmentJugadoresBinding.inflate(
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

        // 1. Inicializar ViewModel
        viewModel = new ViewModelProvider(this)
                .get(JugadoresViewModel.class);

        // 2. Recuperar argumentos de navegación
        String nombreClub = "";

        if (getArguments() != null) {

            idClubSeleccionado = getArguments()
                    .getInt("idClub", -1);

            nombreClub = getArguments()
                    .getString("nombreClub", "");
        }

        // 3. Determinar origen de navegación
        boolean modoBusqueda = idClubSeleccionado <= 0;

        // 4. Identificar rol
        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        // 5. Configurar la pantalla según el origen
        if (modoBusqueda) {

            configurarBusquedaDni();

        } else {

            configurarListadoClub(nombreClub, esAdmin);
        }
    }

    // =============================================
    // MODO 1: BUSCADOR GENERAL POR DNI
    // =============================================

    private void configurarBusquedaDni() {

        // Título de la pantalla
        binding.textClubJugadores.setText(
                "Buscar jugadores por DNI"
        );

        // Ocultar acciones y listado del club
        binding.btnNuevoJugador.setVisibility(View.GONE);
        binding.recyclerJugadores.setVisibility(View.GONE);
        binding.textMensajeJugadores.setVisibility(View.GONE);

        // Mostrar controles del buscador
        binding.btnBuscarJugador.setVisibility(View.VISIBLE);
        binding.textResultadoDni.setVisibility(View.GONE);
        binding.progressJugadores.setVisibility(View.GONE);

        binding.editBuscarJugador.setHint("Ingresá el DNI");

        binding.editBuscarJugador.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        // Al modificar el DNI, ocultar el resultado anterior
        binding.editBuscarJugador.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        binding.textResultadoDni.setVisibility(
                                View.GONE
                        );
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                }
        );

        // Buscar solamente cuando se presiona el botón
        binding.btnBuscarJugador.setOnClickListener(v -> {

            String dni = binding.editBuscarJugador
                    .getText()
                    .toString()
                    .trim();

            String token = SessionManager.leerToken(
                    requireContext()
            );

            viewModel.buscarPorDni(dni, token);
        });

        // Observar resultados de la búsqueda
        viewModel.getResultadoDni().observe(
                getViewLifecycleOwner(),
                jugadores -> {

                    if (jugadores == null) {
                        binding.textResultadoDni.setVisibility(
                                View.GONE
                        );
                        return;
                    }

                    binding.textResultadoDni.setVisibility(
                            View.VISIBLE
                    );

                    if (jugadores.isEmpty()) {

                        binding.textResultadoDni.setText(
                                "No se encontraron jugadores con ese DNI."
                        );

                        return;
                    }

                    // El DNI es único en nuestra API
                    Jugador jugador = jugadores.get(0);

                    mostrarResultadoDni(jugador);
                }
        );

        // Observar estado de carga
        viewModel.getBuscandoDni().observe(
                getViewLifecycleOwner(),
                buscando -> {

                    boolean estaBuscando =
                            Boolean.TRUE.equals(buscando);

                    binding.progressJugadores.setVisibility(
                            estaBuscando ? View.VISIBLE : View.GONE
                    );

                    binding.btnBuscarJugador.setEnabled(
                            !estaBuscando
                    );
                }
        );

        // Observar errores del buscador
        viewModel.getErrorDni().observe(
                getViewLifecycleOwner(),
                error -> {

                    if (error != null && !error.isEmpty()) {

                        binding.textResultadoDni.setText(error);

                        binding.textResultadoDni.setVisibility(
                                View.VISIBLE
                        );
                    }
                }
        );

        // No se ejecuta ninguna consulta automática
    }

    // Mostrar datos del jugador encontrado
    private void mostrarResultadoDni(Jugador jugador) {

        String detalle =
                jugador.getNombre() + " " + jugador.getApellido()
                        + "\n\nDNI: " + mostrarValor(jugador.getDni())
                        + "\nClub: " + mostrarValor(jugador.getNombreClub())
                        + "\nCategoría: " + mostrarValor(
                        jugador.getNombreCategoria()
                )
                        + "\nFecha de nacimiento: "
                        + mostrarValor(jugador.getFechaNac())
                        + "\nEstado: " + mostrarValor(jugador.getEstado())
                        + "\nDisponibilidad de pase: "
                        + (jugador.getDispPase() ? "Sí" : "No");

        binding.textResultadoDni.setText(detalle);
        binding.textResultadoDni.setVisibility(View.VISIBLE);
    }

    // =============================================
    // MODO 2: LISTADO DE JUGADORES DE UN CLUB
    // =============================================

    private void configurarListadoClub(
            String nombreClub,
            boolean esAdmin) {

        // Mostrar club seleccionado
        binding.textClubJugadores.setText(
                nombreClub.trim().isEmpty()
                        ? "Jugadores del club seleccionado"
                        : "Club: " + nombreClub
        );

        // Ocultar buscador general
        binding.btnBuscarJugador.setVisibility(View.GONE);
        binding.textResultadoDni.setVisibility(View.GONE);

        // Creación exclusiva de Admin desde un club
        binding.btnNuevoJugador.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

        // Botón Nuevo jugador
        final String nombreClubParaCrear = nombreClub;

        binding.btnNuevoJugador.setOnClickListener(v -> {

            if (!esAdmin || idClubSeleccionado <= 0) {
                return;
            }

            Bundle argumentos = new Bundle();

            argumentos.putInt(
                    "idClub",
                    idClubSeleccionado
            );

            argumentos.putString(
                    "nombreClub",
                    nombreClubParaCrear
            );

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_jugadores_to_crearJugador,
                    argumentos
            );
        });

        // Configurar RecyclerView
        adapter = new JugadoresAdapter();

        binding.recyclerJugadores.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        binding.recyclerJugadores.setAdapter(adapter);

        // Navegar al detalle de un jugador del club
        adapter.setOnJugadorClickListener(jugador -> {

            if (jugador.getId() <= 0) {
                return;
            }

            Bundle argumentos = new Bundle();

            argumentos.putInt(
                    "idJugador",
                    jugador.getId()
            );

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_jugadores_to_detalleJugador,
                    argumentos
            );
        });

        // Búsqueda local dentro del plantel
        binding.editBuscarJugador.setHint(
                "Buscar por nombre o DNI"
        );

        binding.editBuscarJugador.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        adapter.filtrar(s.toString());
                        actualizarPantallaListado();
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                }
        );

        // Observar listado
        viewModel.getJugadores().observe(
                getViewLifecycleOwner(),
                jugadores -> {

                    adapter.actualizarJugadores(jugadores);
                    actualizarPantallaListado();
                }
        );

        // Observar carga
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarPantallaListado()
        );

        // Observar errores
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> actualizarPantallaListado()
        );

        // Detectar cambios al regresar de otra pantalla
        NavController navController =
                NavHostFragment.findNavController(this);

        NavBackStackEntry entradaActual =
                navController.getCurrentBackStackEntry();

        if (entradaActual != null) {

            // Jugador creado
            entradaActual.getSavedStateHandle()
                    .<Boolean>getLiveData("jugadorCreado")
                    .observe(getViewLifecycleOwner(), creado -> {

                        if (Boolean.TRUE.equals(creado)) {

                            entradaActual.getSavedStateHandle()
                                    .remove("jugadorCreado");

                            viewModel.cargarJugadores(
                                    idClubSeleccionado
                            );
                        }
                    });

            // Jugador actualizado
            entradaActual.getSavedStateHandle()
                    .<Boolean>getLiveData("jugadorActualizado")
                    .observe(getViewLifecycleOwner(), actualizado -> {

                        if (Boolean.TRUE.equals(actualizado)) {

                            entradaActual.getSavedStateHandle()
                                    .remove("jugadorActualizado");

                            viewModel.cargarJugadores(
                                    idClubSeleccionado
                            );
                        }
                    });
        }

        // Consultar plantel del club seleccionado
        viewModel.cargarJugadores(idClubSeleccionado);

        actualizarPantallaListado();
    }

    // =============================================
    // ESTADO VISUAL DEL LISTADO DEL CLUB
    // =============================================

    private void actualizarPantallaListado() {

        if (binding == null || adapter == null) {
            return;
        }

        boolean estaCargando = Boolean.TRUE.equals(
                viewModel.getCargando().getValue()
        );

        List<Jugador> jugadores =
                viewModel.getJugadores().getValue();

        String error = viewModel.getError().getValue();

        boolean hayError =
                error != null && !error.isEmpty();

        boolean hayDatosCargados =
                jugadores != null;

        boolean hayResultadosVisibles =
                adapter.getItemCount() > 0;

        // Indicador de carga
        binding.progressJugadores.setVisibility(
                estaCargando ? View.VISIBLE : View.GONE
        );

        // Listado
        binding.recyclerJugadores.setVisibility(
                !estaCargando && !hayError && hayResultadosVisibles
                        ? View.VISIBLE
                        : View.GONE
        );

        // Mensajes
        boolean mostrarMensaje =
                !estaCargando
                        && (hayError ||
                        (hayDatosCargados && !hayResultadosVisibles));

        binding.textMensajeJugadores.setVisibility(
                mostrarMensaje ? View.VISIBLE : View.GONE
        );

        if (hayError) {

            binding.textMensajeJugadores.setText(error);

        } else if (hayDatosCargados && jugadores.isEmpty()) {

            binding.textMensajeJugadores.setText(
                    "No hay jugadores registrados."
            );

        } else {

            binding.textMensajeJugadores.setText(
                    "No se encontraron jugadores con ese criterio."
            );
        }
    }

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
