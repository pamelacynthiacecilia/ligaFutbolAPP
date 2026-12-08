package com.example.ligalocalfutbol.ui.categorias;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.request.SessionManager;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.fragment.NavHostFragment;
import com.example.ligalocalfutbol.databinding.FragmentCategoriasBinding;

public class CategoriasFragment extends Fragment {

    private FragmentCategoriasBinding binding;
    private CategoriasViewModel viewModel;
    private CategoriasAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        binding = FragmentCategoriasBinding.inflate(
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
                .get(CategoriasViewModel.class);

        // Configurar RecyclerView
        adapter = new CategoriasAdapter();


        adapter.setOnCategoriaClickListener(categoria -> {

            Bundle args = new Bundle();
            args.putInt("idCategoria", categoria.getId());

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_nav_categorias_to_detalleCategoriaFragment,
                    args
            );
        });

        binding.recyclerCategorias.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        binding.recyclerCategorias.setAdapter(adapter);

        // Observar categorías
        viewModel.getCategorias().observe(
                getViewLifecycleOwner(),
                categorias -> {
                    adapter.actualizarCategorias(categorias);
                    actualizarEstadoPantalla();
                }
        );

        // Observar carga
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarEstadoPantalla()
        );

        // Observar errores
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> actualizarEstadoPantalla()
        );


// Mostrar creación únicamente al Administrador
        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        binding.btnNuevaCategoria.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

// Navegar al formulario de creación
        binding.btnNuevaCategoria.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(
                        R.id.action_nav_categorias_to_crearCategoriaFragment
                )
        );

// Escuchar si se creó una categoría
        NavBackStackEntry entrada =
                NavHostFragment.findNavController(this)
                        .getCurrentBackStackEntry();

        if (entrada != null) {

            entrada.getSavedStateHandle()
                    .<Boolean>getLiveData("categoriaCreada", false)
                    .observe(getViewLifecycleOwner(), creada -> {

                        if (!Boolean.TRUE.equals(creada)) {
                            return;
                        }

                        entrada.getSavedStateHandle().set(
                                "categoriaCreada",
                                false
                        );

                        // Actualizar el RecyclerView desde la API
                        viewModel.cargarCategorias();
                    });


            entrada.getSavedStateHandle()
                    .<Boolean>getLiveData("categoriaModificada", false)
                    .observe(getViewLifecycleOwner(), modificada -> {

                        if (!Boolean.TRUE.equals(modificada)) {
                            return;
                        }

                        entrada.getSavedStateHandle().set(
                                "categoriaModificada", false
                        );

                        viewModel.cargarCategorias();
                    });

        }

        // Consultar la API
        viewModel.cargarCategorias();
    }

    private void actualizarEstadoPantalla() {

        boolean cargando = Boolean.TRUE.equals(
                viewModel.getCargando().getValue()
        );

        String error = viewModel.getError().getValue();

        boolean hayError =
                error != null && !error.trim().isEmpty();

        boolean sinCategorias =
                viewModel.getCategorias().getValue() == null
                        || viewModel.getCategorias().getValue().isEmpty();

        binding.progressCategorias.setVisibility(
                cargando ? View.VISIBLE : View.GONE
        );

        binding.textErrorCategorias.setVisibility(
                !cargando && hayError ? View.VISIBLE : View.GONE
        );

        if (hayError) {
            binding.textErrorCategorias.setText(error);
        }

        binding.textVacioCategorias.setVisibility(
                !cargando && !hayError && sinCategorias
                        ? View.VISIBLE
                        : View.GONE
        );
    }

    @Override
    public void onDestroyView() {
        binding.recyclerCategorias.setAdapter(null);
        binding = null;
        super.onDestroyView();
    }
}
