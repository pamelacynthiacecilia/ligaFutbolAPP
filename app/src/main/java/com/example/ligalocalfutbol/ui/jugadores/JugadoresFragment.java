
package com.example.ligalocalfutbol.ui.jugadores;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.navigation.NavBackStackEntry;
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

        // 2. Recuperar el club seleccionado
        String nombreClub = "";

        if (getArguments() != null) {

            idClubSeleccionado = getArguments()
                    .getInt("idClub", -1);

            nombreClub = getArguments()
                    .getString("nombreClub", "");
        }

        if (idClubSeleccionado > 0) {

            binding.textClubJugadores.setText(
                    nombreClub.trim().isEmpty()
                            ? "Jugadores del club seleccionado"
                            : "Club: " + nombreClub
            );

        } else {

            binding.textClubJugadores.setText(
                    "Jugadores de la liga"
            );
        }

        // 3. Controlar acciones según rol
        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        // La creación será desde un club seleccionado
        binding.btnNuevoJugador.setVisibility(
                esAdmin && idClubSeleccionado > 0
                        ? View.VISIBLE
                        : View.GONE
        );

        // Navegación a creación pendiente de implementar
        // Botón Nuevo Jugador
        final String nombreClubParaCrear = nombreClub;
        binding.btnNuevoJugador.setOnClickListener(v -> {

            if (!esAdmin || idClubSeleccionado <= 0) {
                return;
            }

            Bundle argumentos = new Bundle();
            argumentos.putInt("idClub", idClubSeleccionado);
            argumentos.putString("nombreClub", nombreClubParaCrear);

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_jugadores_to_crearJugador,
                    argumentos
            );
        });

        // 4. Configurar RecyclerView y Adapter
        adapter = new JugadoresAdapter();

        binding.recyclerJugadores.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        binding.recyclerJugadores.setAdapter(adapter);

        // Detectar selección de un jugador

        adapter.setOnJugadorClickListener(jugador -> {

            if (jugador.getId() <= 0) {
                return;
            }

            Bundle argumentos = new Bundle();
            argumentos.putInt("idJugador", jugador.getId());

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_jugadores_to_detalleJugador,
                    argumentos
            );
        });


        // 5. Configurar búsqueda local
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
                        actualizarPantalla();
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                }
        );

        // 6. Observar jugadores
        viewModel.getJugadores().observe(
                getViewLifecycleOwner(),
                jugadores -> {

                    adapter.actualizarJugadores(jugadores);
                    actualizarPantalla();
                }
        );

        // 7. Observar estado de carga
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarPantalla()
        );

        // 8. Observar errores
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> actualizarPantalla()
        );

        // Detectar cuando se creó un jugador

        NavController navController =
                NavHostFragment.findNavController(this);

        NavBackStackEntry entradaActual =
                navController.getCurrentBackStackEntry();

        if (entradaActual != null) {

            entradaActual.getSavedStateHandle()
                    .<Boolean>getLiveData("jugadorCreado")
                    .observe(getViewLifecycleOwner(), creado -> {

                        if (Boolean.TRUE.equals(creado)) {

                            entradaActual.getSavedStateHandle()
                                    .remove("jugadorCreado");

                            viewModel.cargarJugadores(idClubSeleccionado);
                        }
                    });


            // Detectar cuando se actualizó un jugador
            entradaActual.getSavedStateHandle()
                    .<Boolean>getLiveData("jugadorActualizado")
                    .observe(getViewLifecycleOwner(), actualizado -> {

                        if (Boolean.TRUE.equals(actualizado)) {

                            entradaActual.getSavedStateHandle()
                                    .remove("jugadorActualizado");

                            viewModel.cargarJugadores(idClubSeleccionado);
                        }
                    });

        }

        // 9. Consultar jugadores
        viewModel.cargarJugadores(idClubSeleccionado);

        actualizarPantalla();
    }

    private void actualizarPantalla() {

        if (binding == null) {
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
                adapter != null && adapter.getItemCount() > 0;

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

        // Error, listado vacío o búsqueda sin resultados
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
