package com.example.ligalocalfutbol.ui.comisionDirectiva;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentCrearIntegranteBinding;

public class CrearIntegranteFragment extends Fragment {

    private FragmentCrearIntegranteBinding binding;
    private CrearIntegranteViewModel viewModel;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentCrearIntegranteBinding.inflate(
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
                .get(CrearIntegranteViewModel.class);

        // 2. Obtener el club seleccionado
        final int idClub = getArguments() != null
                ? getArguments().getInt("idClub", -1)
                : -1;

        String nombreClub = getArguments() != null
                ? getArguments().getString("nombreClub", "")
                : "";

        // Mostrar el nombre del club en pantalla
        if (!nombreClub.trim().isEmpty()) {
            binding.textClubAsociado.setText(
                    "El integrante se asociará al club: " + nombreClub
            );
        }


        // Configurar los puestos de comisión directiva
        String[] puestos = getResources().getStringArray(
                R.array.puestos_comision_directiva
        );

        ArrayAdapter<String> adapterPuestos = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                puestos
        );

        binding.editPuesto.setAdapter(adapterPuestos);


        // Mostrar campos de acceso según el puesto seleccionado
        binding.editPuesto.setOnItemClickListener(
                (parent, viewItem, position, id) -> {

                    String puestoSeleccionado =
                            adapterPuestos.getItem(position);

                    boolean requiereCuenta =
                            "Presidente".equalsIgnoreCase(puestoSeleccionado) ||
                                    "Secretario".equalsIgnoreCase(puestoSeleccionado);

                    binding.layoutCuentaAcceso.setVisibility(
                            requiereCuenta ? View.VISIBLE : View.GONE
                    );

                    // Evitar conservar credenciales si cambiamos
                    // a un puesto que no necesita usuario
                    if (!requiereCuenta) {
                        binding.editEmailUsuario.setText("");
                        binding.editPasswordUsuario.setText("");
                    }
                }
        );

        // 3. Observar estado de carga
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> {

                    boolean estaCargando =
                            Boolean.TRUE.equals(cargando);

                    binding.progressCrearIntegrante.setVisibility(
                            estaCargando ? View.VISIBLE : View.GONE
                    );

                    binding.btnGuardarIntegrante.setEnabled(!estaCargando);
                }
        );

        // 4. Observar mensajes de error
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> {

                    boolean hayError =
                            error != null && !error.isEmpty();

                    binding.textErrorCrearIntegrante.setVisibility(
                            hayError ? View.VISIBLE : View.GONE
                    );

                    if (hayError) {
                        binding.textErrorCrearIntegrante.setText(error);
                    }
                }
        );

        // 5. Observar creación exitosa
        viewModel.getCreado().observe(
                getViewLifecycleOwner(),
                creado -> {

                    if (Boolean.TRUE.equals(creado)) {

                        Toast.makeText(
                                requireContext(),
                                "Integrante creado correctamente.",
                                Toast.LENGTH_SHORT
                        ).show();

                        NavController navController =
                                NavHostFragment.findNavController(this);

                        // Notificar al listado para actualizar sus datos
                        if (navController.getPreviousBackStackEntry() != null) {

                            navController.getPreviousBackStackEntry()
                                    .getSavedStateHandle()
                                    .set("integranteCreado", true);
                        }

                        // Regresar a Comisión Directiva
                        navController.popBackStack();
                    }
                }
        );

        // 6. Evento para guardar el integrante

        binding.btnGuardarIntegrante.setOnClickListener(v -> {

            viewModel.crearIntegrante(
                    idClub,
                    binding.editPuesto.getText().toString(),
                    binding.editNombre.getText().toString(),
                    binding.editApellido.getText().toString(),
                    binding.editTelefono.getText().toString(),
                    binding.editDni.getText().toString(),
                    binding.editEmailUsuario.getText().toString(),
                    binding.editPasswordUsuario.getText().toString()
            );
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
