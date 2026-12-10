package com.example.ligalocalfutbol.ui.comisionDirectiva;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentComisionDirectivaBinding;
import com.example.ligalocalfutbol.modelo.ComisionDirectiva;
import com.example.ligalocalfutbol.request.SessionManager;

import java.util.List;

public class ComisionDirectivaFragment extends Fragment {

    private FragmentComisionDirectivaBinding binding;
    private ComisionDirectivaViewModel viewModel;
    private ComisionDirectivaAdapter adapter;


    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentComisionDirectivaBinding.inflate(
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
                .get(ComisionDirectivaViewModel.class);

        // Consultar el rol del usuario autenticado
        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        int idClub = -1;

        // Recuperar los datos del club seleccionado
        String nombreClub = "";

        if (getArguments() != null) {

            idClub = getArguments().getInt("idClub", -1);

            nombreClub = getArguments().getString(
                    "nombreClub", ""
            );

            if (!nombreClub.trim().isEmpty()) {
                binding.textTituloComision.setText(nombreClub);
            }
        }

        final int idClubSeleccionado = idClub;

        // Detectar cuando regresamos después de crear un integrante
        NavController navController =
                NavHostFragment.findNavController(this);

        SavedStateHandle resultado =
                navController.getCurrentBackStackEntry()
                        .getSavedStateHandle();

        resultado.<Boolean>getLiveData("integranteCreado").observe(
                getViewLifecycleOwner(),
                integranteCreado -> {

                    if (Boolean.TRUE.equals(integranteCreado)) {

                        // Limpiar el aviso para no volver a procesarlo
                        resultado.set("integranteCreado", false);
                        Log.d("COMISION", "Consultando integrantes del club: " + idClubSeleccionado);

                        // Consultar la comisión del club
                        viewModel.cargarComision(idClubSeleccionado);
                    }
                }
        );

        // 2. Configurar RecyclerView y Adapter
        adapter = new ComisionDirectivaAdapter(
                esAdmin,
                nombreClub
        );

        adapter.setOnIntegranteClickListener(integrante -> {

            if (!esAdmin) {
                return;
            }

            Bundle argumentos = new Bundle();

            argumentos.putInt("idIntegrante", integrante.getId());

            argumentos.putString(
                    "nombreClub",
                    getArguments() != null
                            ? getArguments().getString("nombreClub", "")
                            : ""
            );

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_comision_to_detalleIntegrante,
                    argumentos
            );
        });


        binding.recyclerComision.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        binding.recyclerComision.setAdapter(adapter);


        // 3. Observar la lista de integrantes
        viewModel.getIntegrantes().observe(
                getViewLifecycleOwner(),
                integrantes -> {

                    adapter.actualizarIntegrantes(integrantes);
                    actualizarPantalla();
                }
        );

        // 4. Observar el estado de carga
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarPantalla()
        );

        // 5. Observar los errores
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> actualizarPantalla()
        );


        // 6. Consultar los integrantes al ingresar a la pantalla
        Log.d("COMISION", "Consulta inicial del club: " + idClubSeleccionado);

        viewModel.cargarComision(idClubSeleccionado);


        // Crear integrantes: solo Admin y con club seleccionado
        binding.btnNuevoIntegrante.setVisibility(
                esAdmin && idClubSeleccionado > 0
                        ? View.VISIBLE
                        : View.GONE
        );


        binding.btnNuevoIntegrante.setOnClickListener(v -> {

            // Impedir la creación si no es Administrador
            // o si no existe un club seleccionado
            if (!esAdmin || idClubSeleccionado <= 0) {
                return;
            }
            Bundle argumentos = new Bundle();

            argumentos.putInt("idClub", idClubSeleccionado);

            argumentos.putString(
                    "nombreClub",
                    getArguments() != null
                            ? getArguments().getString("nombreClub", "")
                            : ""
            );

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_comision_to_crearIntegrante,
                    argumentos
            );
        });
    }

    private void actualizarPantalla() {

        if (binding == null) {
            return;
        }

        boolean estaCargando = Boolean.TRUE.equals(
                viewModel.getCargando().getValue()
        );

        List<ComisionDirectiva> integrantes =
                viewModel.getIntegrantes().getValue();

        String error = viewModel.getError().getValue();

        boolean hayIntegrantes =
                integrantes != null && !integrantes.isEmpty();

        boolean hayError =
                error != null && !error.isEmpty();

        // Indicador de carga
        binding.progressComision.setVisibility(
                estaCargando ? View.VISIBLE : View.GONE
        );

        // Listado de integrantes
        binding.recyclerComision.setVisibility(
                !estaCargando && hayIntegrantes
                        ? View.VISIBLE
                        : View.GONE
        );

        // Mensaje de error o listado vacío
        boolean mostrarMensaje =
                !estaCargando &&
                        (hayError ||
                                (integrantes != null && integrantes.isEmpty()));

        binding.textMensajeComision.setVisibility(
                mostrarMensaje ? View.VISIBLE : View.GONE
        );

        if (hayError) {

            binding.textMensajeComision.setText(error);

        } else {

            binding.textMensajeComision.setText(
                    "No hay integrantes registrados."
            );
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
