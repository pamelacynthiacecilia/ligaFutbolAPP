package com.example.ligalocalfutbol.ui.categorias;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ligalocalfutbol.databinding.FragmentDetalleCategoriaBinding;
import com.example.ligalocalfutbol.modelo.Categoria;
import com.example.ligalocalfutbol.request.SessionManager;

public class DetalleCategoriaFragment extends Fragment {

    private FragmentDetalleCategoriaBinding binding;
    private DetalleCategoriaViewModel viewModel;

    private int idCategoria;
    private boolean modoEdicion = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        binding = FragmentDetalleCategoriaBinding.inflate(
                inflater, container, false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        idCategoria = requireArguments().getInt("idCategoria", -1);

        viewModel = new ViewModelProvider(this)
                .get(DetalleCategoriaViewModel.class);

        // EDITAR
        binding.btnEditarCategoria.setOnClickListener(v -> {
            modoEdicion = true;
            actualizarEstadoPantalla();
        });

        // CANCELAR EDICIÓN
        binding.btnCancelarEdicionCategoria.setOnClickListener(v -> {
            modoEdicion = false;

            Categoria actual = viewModel.getCategoria().getValue();

            if (actual != null) {
                mostrarDatos(actual);
            }

            actualizarEstadoPantalla();
        });

        // GUARDAR CAMBIOS
        binding.btnGuardarCategoriaDetalle.setOnClickListener(v -> {

            String nombre = binding.editNombreCategoriaDetalle
                    .getText().toString().trim();

            String edadMinTexto = binding.editEdadMinCategoriaDetalle
                    .getText().toString().trim();

            String edadMaxTexto = binding.editEdadMaxCategoriaDetalle
                    .getText().toString().trim();

            if (edadMinTexto.isEmpty() || edadMaxTexto.isEmpty()) {
                mostrarError("Ingresá ambas edades.");
                return;
            }

            try {
                int edadMin = Integer.parseInt(edadMinTexto);
                int edadMax = Integer.parseInt(edadMaxTexto);

                viewModel.actualizarCategoria(
                        idCategoria,
                        nombre,
                        edadMin,
                        edadMax
                );

            } catch (NumberFormatException e) {
                mostrarError("Las edades deben ser números válidos.");
            }
        });

        // ELIMINAR
        binding.btnEliminarCategoria.setOnClickListener(v -> {

            Categoria actual = viewModel.getCategoria().getValue();

            if (actual == null) return;

            new AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar categoría")
                    .setMessage(
                            "¿Deseás eliminar la categoría "
                                    + actual.getNombre() + "?"
                    )
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Eliminar", (dialog, which) ->
                            viewModel.eliminarCategoria(idCategoria)
                    )
                    .show();
        });

        // OBSERVAR DATOS DE LA CATEGORÍA
        viewModel.getCategoria().observe(
                getViewLifecycleOwner(),
                categoria -> {

                    if (categoria != null) {
                        mostrarDatos(categoria);
                    }

                    actualizarEstadoPantalla();
                }
        );

        // OBSERVAR GET
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarEstadoPantalla()
        );

        // OBSERVAR PUT
        viewModel.getGuardando().observe(
                getViewLifecycleOwner(),
                guardando -> actualizarEstadoPantalla()
        );

        // OBSERVAR DELETE
        viewModel.getEliminando().observe(
                getViewLifecycleOwner(),
                eliminando -> actualizarEstadoPantalla()
        );

        // OBSERVAR ERRORES
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> {

                    if (error == null || error.trim().isEmpty()) {
                        binding.textErrorDetalleCategoria
                                .setVisibility(View.GONE);
                    } else {
                        mostrarError(error);
                    }
                }
        );

        // ACTUALIZACIÓN EXITOSA
        viewModel.getActualizada().observe(
                getViewLifecycleOwner(),
                actualizada -> {

                    if (!Boolean.TRUE.equals(actualizada)) {
                        return;
                    }

                    viewModel.confirmarActualizacion();

                    modoEdicion = false;
                    actualizarEstadoPantalla();
                    notificarListado();

                    Toast.makeText(
                            requireContext(),
                            "Categoría actualizada correctamente",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );

        // ELIMINACIÓN EXITOSA
        viewModel.getEliminada().observe(
                getViewLifecycleOwner(),
                eliminada -> {

                    if (!Boolean.TRUE.equals(eliminada)) {
                        return;
                    }

                    viewModel.confirmarEliminacion();
                    notificarListado();

                    Toast.makeText(
                            requireContext(),
                            "Categoría eliminada correctamente",
                            Toast.LENGTH_SHORT
                    ).show();

                    NavHostFragment.findNavController(this)
                            .navigateUp();
                }
        );

        // CARGA INICIAL
        if (idCategoria > 0) {

            if (viewModel.getCategoria().getValue() == null) {
                viewModel.cargarCategoria(idCategoria);
            }

        } else {
            mostrarError("No se recibió una categoría válida.");
        }
    }

    private void mostrarDatos(Categoria categoria) {

        binding.editNombreCategoriaDetalle.setText(
                categoria.getNombre()
        );

        binding.editEdadMinCategoriaDetalle.setText(
                String.valueOf(categoria.getEdadMin())
        );

        binding.editEdadMaxCategoriaDetalle.setText(
                String.valueOf(categoria.getEdadMax())
        );
    }

    private void mostrarError(String mensaje) {

        binding.textErrorDetalleCategoria.setText(mensaje);
        binding.textErrorDetalleCategoria.setVisibility(View.VISIBLE);
    }

    private void actualizarEstadoPantalla() {

        boolean cargando = Boolean.TRUE.equals(
                viewModel.getCargando().getValue()
        );

        boolean guardando = Boolean.TRUE.equals(
                viewModel.getGuardando().getValue()
        );

        boolean eliminando = Boolean.TRUE.equals(
                viewModel.getEliminando().getValue()
        );

        boolean tieneDatos =
                viewModel.getCategoria().getValue() != null;

        boolean disponible =
                tieneDatos && !cargando && !guardando && !eliminando;

        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        boolean permitirEdicion =
                esAdmin && modoEdicion && disponible;

        binding.progressDetalleCategoria.setVisibility(
                (cargando || guardando || eliminando)
                        ? View.VISIBLE
                        : View.GONE
        );

        // HABILITAR O BLOQUEAR CAMPOS
        binding.editNombreCategoriaDetalle.setEnabled(permitirEdicion);
        binding.editEdadMinCategoriaDetalle.setEnabled(permitirEdicion);
        binding.editEdadMaxCategoriaDetalle.setEnabled(permitirEdicion);

        // BOTONES SEGÚN MODO
        binding.btnEditarCategoria.setVisibility(
                esAdmin && !modoEdicion
                        ? View.VISIBLE : View.GONE
        );

        binding.btnGuardarCategoriaDetalle.setVisibility(
                esAdmin && modoEdicion
                        ? View.VISIBLE : View.GONE
        );

        binding.btnCancelarEdicionCategoria.setVisibility(
                esAdmin && modoEdicion
                        ? View.VISIBLE : View.GONE
        );

        binding.btnEliminarCategoria.setVisibility(
                esAdmin && !modoEdicion
                        ? View.VISIBLE : View.GONE
        );

        binding.btnEditarCategoria.setEnabled(disponible);
        binding.btnGuardarCategoriaDetalle.setEnabled(disponible);

        binding.btnCancelarEdicionCategoria.setEnabled(
                !guardando && !eliminando
        );

        binding.btnEliminarCategoria.setEnabled(disponible);
    }

    private void notificarListado() {

        NavController navController =
                NavHostFragment.findNavController(this);

        NavBackStackEntry anterior =
                navController.getPreviousBackStackEntry();

        if (anterior != null) {
            anterior.getSavedStateHandle().set(
                    "categoriaModificada",
                    true
            );
        }
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
