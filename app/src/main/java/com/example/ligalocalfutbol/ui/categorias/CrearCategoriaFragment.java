package com.example.ligalocalfutbol.ui.categorias;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import com.example.ligalocalfutbol.databinding.FragmentCrearCategoriaBinding;

public class CrearCategoriaFragment extends Fragment {

    private FragmentCrearCategoriaBinding binding;
    private CrearCategoriaViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        binding = FragmentCrearCategoriaBinding.inflate(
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

        viewModel = new ViewModelProvider(this)
                .get(CrearCategoriaViewModel.class);

        // Guardar categoría
        binding.btnGuardarCategoria.setOnClickListener(v -> {

            String nombre = binding.editNombreCategoria
                    .getText().toString().trim();

            String edadMinTexto = binding.editEdadMinCategoria
                    .getText().toString().trim();

            String edadMaxTexto = binding.editEdadMaxCategoria
                    .getText().toString().trim();

            if (edadMinTexto.isEmpty() || edadMaxTexto.isEmpty()) {
                binding.textErrorCrearCategoria.setText(
                        "Ingresá la edad mínima y máxima."
                );
                binding.textErrorCrearCategoria.setVisibility(View.VISIBLE);
                return;
            }

            try {
                int edadMin = Integer.parseInt(edadMinTexto);
                int edadMax = Integer.parseInt(edadMaxTexto);

                viewModel.crearCategoria(
                        nombre,
                        edadMin,
                        edadMax
                );

            } catch (NumberFormatException e) {

                binding.textErrorCrearCategoria.setText(
                        "Las edades deben ser números válidos."
                );

                binding.textErrorCrearCategoria.setVisibility(View.VISIBLE);
            }
        });

        // Cancelar creación
        binding.btnCancelarCreacion.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigateUp()
        );

        // Observar indicador de carga
        viewModel.getGuardando().observe(
                getViewLifecycleOwner(),
                guardando -> actualizarEstadoPantalla()
        );

        // Observar errores
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> {

                    boolean hayError =
                            error != null && !error.trim().isEmpty();

                    binding.textErrorCrearCategoria.setVisibility(
                            hayError ? View.VISIBLE : View.GONE
                    );

                    if (hayError) {
                        binding.textErrorCrearCategoria.setText(error);
                    }
                }
        );

        // Observar creación exitosa
        viewModel.getCreada().observe(
                getViewLifecycleOwner(),
                creada -> {

                    if (!Boolean.TRUE.equals(creada)) {
                        return;
                    }

                    viewModel.confirmarCreacion();

                    Toast.makeText(
                            requireContext(),
                            "Categoría creada correctamente",
                            Toast.LENGTH_SHORT
                    ).show();

                    NavController navController =
                            NavHostFragment.findNavController(this);

                    NavBackStackEntry anterior =
                            navController.getPreviousBackStackEntry();

                    if (anterior != null) {
                        anterior.getSavedStateHandle().set(
                                "categoriaCreada",
                                true
                        );
                    }

                    navController.navigateUp();
                }
        );
    }

    private void actualizarEstadoPantalla() {

        boolean guardando = Boolean.TRUE.equals(
                viewModel.getGuardando().getValue()
        );

        binding.progressCrearCategoria.setVisibility(
                guardando ? View.VISIBLE : View.GONE
        );

        binding.editNombreCategoria.setEnabled(!guardando);
        binding.editEdadMinCategoria.setEnabled(!guardando);
        binding.editEdadMaxCategoria.setEnabled(!guardando);

        binding.btnGuardarCategoria.setEnabled(!guardando);
        binding.btnCancelarCreacion.setEnabled(!guardando);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}

