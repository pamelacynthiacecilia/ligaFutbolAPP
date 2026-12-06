
package com.example.ligalocalfutbol.ui.clubes;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentClubesBinding;

import java.util.List;

public class ClubesFragment extends Fragment {

    private FragmentClubesBinding binding;
    private ClubesViewModel viewModel;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentClubesBinding.inflate(
                inflater, container, false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        //iniciar viewModel
        viewModel = new ViewModelProvider(this)
                .get(ClubesViewModel.class);

        // Configurar RecyclerView
        ClubAdapter adapter = new ClubAdapter(club -> {

            Bundle argumentos = new Bundle();
            argumentos.putInt("idClub", club.id);

            NavHostFragment.findNavController(this)
                    .navigate(R.id.nav_detalle_club, argumentos);
        });


        binding.recyclerClubes.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        binding.recyclerClubes.setAdapter(adapter);

        //btn Nuevo CLub
        binding.btnNuevoClub.setOnClickListener(v -> {
            NavHostFragment.findNavController(this)
                    .navigate(R.id.nav_crear_club);
        });

        // Buscador de clubes
        binding.editBuscarClubes.addTextChangedListener(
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

                        viewModel.buscarClubes(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                }
        );

        // Observar listado de clubes
        viewModel.getClubesVisibles().observe(
                getViewLifecycleOwner(),
                clubes -> {

                    if (clubes != null) {
                        adapter.actualizarClubes(clubes);
                    }

                    actualizarEstadoPantalla();
                }
        );

        // Observar indicador de carga
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarEstadoPantalla()
        );

        // Observar errores
        viewModel.getResultadoError().observe(
                getViewLifecycleOwner(),
                error -> actualizarEstadoPantalla()
        );


        // Detectar cuando se creó un nuevo club
        NavController navController =
                NavHostFragment.findNavController(this);

        NavBackStackEntry entradaActual =
                navController.getCurrentBackStackEntry();

        if (entradaActual != null) {

            entradaActual.getSavedStateHandle()
                    .<Boolean>getLiveData("clubCreado")
                    .observe(getViewLifecycleOwner(), creado -> {

                        if (Boolean.TRUE.equals(creado)) {

                            // Consumir la señal una sola vez
                            entradaActual.getSavedStateHandle()
                                    .remove("clubCreado");

                            // Recuperar el listado actualizado
                            viewModel.refrescarClubes();
                        }
                    });
        }


        // Detectar cuando se eliminó un club
        if (entradaActual != null) {

            entradaActual.getSavedStateHandle()
                    .<Boolean>getLiveData("clubEliminado")
                    .observe(getViewLifecycleOwner(), eliminado -> {

                        if (Boolean.TRUE.equals(eliminado)) {

                            // Consumir la señal
                            entradaActual.getSavedStateHandle()
                                    .remove("clubEliminado");

                            // Actualizar el listado desde la API
                            viewModel.refrescarClubes();
                        }
                    });
        }

        // Detectar cuando se actualizó un club
        if (entradaActual != null) {

            entradaActual.getSavedStateHandle()
                    .<Boolean>getLiveData("clubActualizado")
                    .observe(getViewLifecycleOwner(), actualizado -> {

                        if (Boolean.TRUE.equals(actualizado)) {

                            entradaActual.getSavedStateHandle()
                                    .remove("clubActualizado");

                            viewModel.refrescarClubes();
                        }
                    });
        }


        // Solicitar clubes a la API
        viewModel.cargarClubes();
    }

    private void actualizarEstadoPantalla() {

        if (binding == null) {
            return;
        }

        boolean estaCargando = Boolean.TRUE.equals(
                viewModel.getCargando().getValue()
        );

        List<ClubItem> clubes =
                viewModel.getClubesVisibles().getValue();

        boolean hayClubes =
                clubes != null && !clubes.isEmpty();

        String error =
                viewModel.getResultadoError().getValue();

        binding.progressClubes.setVisibility(
                estaCargando ? View.VISIBLE : View.GONE
        );

        binding.recyclerClubes.setVisibility(
                !estaCargando && hayClubes
                        ? View.VISIBLE
                        : View.GONE
        );

        binding.textSinClubes.setVisibility(
                !estaCargando && !hayClubes
                        ? View.VISIBLE
                        : View.GONE
        );

        if (error != null && !error.isEmpty()) {
            binding.textSinClubes.setText(error);
        } else {
            binding.textSinClubes.setText(
                    "No se encontraron clubes."
            );
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
