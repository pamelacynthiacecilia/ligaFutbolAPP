
package com.example.ligalocalfutbol.ui.clubes;

import android.app.DatePickerDialog;
import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentCrearClubBinding;
import com.example.ligalocalfutbol.request.ApiClient;

import java.util.Calendar;
import java.util.Locale;

public class CrearClubFragment extends Fragment {

    private FragmentCrearClubBinding binding;
    private CrearClubViewModel viewModel;
    private Uri escudoUri;
    private int idClub = -1;
    private boolean modoEdicion = false;
    private EditarClubViewModel editarViewModel;

    // Selector de imagen del dispositivo
    private final ActivityResultLauncher<String> seleccionarEscudo =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {

                        if (uri != null) {
                            escudoUri = uri;

                            if (binding != null) {
                                Glide.with(this)
                                        .load(uri)
                                        .into(binding.imageEscudoNuevo);
                            }
                        }
                    }
            );

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentCrearClubBinding.inflate(
                inflater, container, false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this)
                .get(CrearClubViewModel.class);

// Identificar el modo del formulario
        if (getArguments() != null) {
            idClub = getArguments().getInt("idClub", -1);
        }

        modoEdicion = idClub > 0;


        /*Toast.makeText(
                requireContext(),
                "CrearClubFragment abierto - ID: " + idClub
                        + " - Edición: " + modoEdicion,
                Toast.LENGTH_LONG
        ).show();*/


        if (modoEdicion) {

            binding.textTituloClub.setText("Editar club");
            binding.textDescripcionClub.setText(
                    "Modificá los datos del club seleccionado"
            );
            binding.btnGuardarClub.setText("Guardar cambios");
            binding.btnSeleccionarEscudo.setText("Cambiar escudo");
            binding.btnGuardarClub.setEnabled(false);

            editarViewModel = new ViewModelProvider(this)
                    .get(EditarClubViewModel.class);

            editarViewModel.getClub().observe(
                    getViewLifecycleOwner(),
                    club -> {

                        if (club != null) {
                            binding.editNombreClub.setText(club.getNombre());
                            binding.editBarrioClub.setText(club.getBarrio());
                            binding.editLocalidadClub.setText(club.getLocalidad());
                            binding.editFechaFundacion.setText(
                                    club.getFechaFundacion()
                            );

                            binding.switchEstadoClub.setChecked(
                                    club.isEstado()
                            );

                            String escudo = club.getEscudo();

                            if (escudo != null && !escudo.isEmpty()) {
                                String ruta = escudo.startsWith("/")
                                        ? escudo.substring(1)
                                        : escudo;

                                Glide.with(this)
                                        .load(ApiClient.getBaseUrl() + ruta)
                                        .into(binding.imageEscudoNuevo);
                            }

                            binding.btnGuardarClub.setEnabled(true);
                        }
                    }
            );

            editarViewModel.cargarClub(idClub);

        } else {

            binding.textTituloClub.setText("Nuevo club");
            binding.textDescripcionClub.setText(
                    "Completá los datos para registrar un club"
            );
            binding.btnGuardarClub.setText("Guardar club");
        }


        // Seleccionar escudo
        binding.btnSeleccionarEscudo.setOnClickListener(v -> {
            seleccionarEscudo.launch("image/*");
        });

        // Seleccionar fecha de fundación
        binding.editFechaFundacion.setOnClickListener(v -> {

            Calendar calendario = Calendar.getInstance();

            DatePickerDialog dialog = new DatePickerDialog(
                    requireContext(),
                    (datePicker, anio, mes, dia) -> {

                        String fecha = String.format(
                                Locale.US,
                                "%04d-%02d-%02d",
                                anio,
                                mes + 1,
                                dia
                        );

                        binding.editFechaFundacion.setText(fecha);
                    },
                    calendario.get(Calendar.YEAR),
                    calendario.get(Calendar.MONTH),
                    calendario.get(Calendar.DAY_OF_MONTH)
            );

            dialog.getDatePicker().setMaxDate(
                    System.currentTimeMillis()
            );

            dialog.show();
        });

        // Guardar nuevo club

        binding.btnGuardarClub.setOnClickListener(v -> {

            // Obtener los datos del formulario
            String nombre = obtenerTexto(
                    binding.editNombreClub.getText()
            );

            String barrio = obtenerTexto(
                    binding.editBarrioClub.getText()
            );

            String localidad = obtenerTexto(
                    binding.editLocalidadClub.getText()
            );

            String fechaFundacion = obtenerTexto(
                    binding.editFechaFundacion.getText()
            );

            boolean estado = binding.switchEstadoClub.isChecked();

            // Identificar si estamos creando o editando
            if (modoEdicion) {

                // EDITAR CLUB
                editarViewModel.actualizarClub(
                        nombre,
                        barrio,
                        localidad,
                        fechaFundacion,
                        estado,
                        escudoUri
                );

            } else {

                // CREAR CLUB
                viewModel.crearClub(
                        nombre,
                        barrio,
                        localidad,
                        fechaFundacion,
                        estado,
                        escudoUri
                );
            }
        });

        // Observar estado de carga
        if (!modoEdicion) {
            viewModel.getCargando().observe(
                    getViewLifecycleOwner(),
                    cargando -> {

                        boolean estaCargando =
                                Boolean.TRUE.equals(cargando);

                        binding.progressCrearClub.setVisibility(
                                estaCargando ? View.VISIBLE : View.GONE
                        );

                        binding.btnGuardarClub.setEnabled(!estaCargando);
                        binding.btnSeleccionarEscudo.setEnabled(!estaCargando);
                    }
            );

            // Observar errores de creación
            viewModel.getResultadoError().observe(
                    getViewLifecycleOwner(),
                    error -> {

                        boolean hayError =
                                error != null && !error.isEmpty();

                        binding.textErrorCrearClub.setVisibility(
                                hayError ? View.VISIBLE : View.GONE
                        );

                        if (hayError) {
                            binding.textErrorCrearClub.setText(error);
                        }
                    }
            );

            // Observar resultado de la creación
            viewModel.getResultadoFinal().observe(
                    getViewLifecycleOwner(),
                    mensaje -> {

                        if (mensaje != null) {

                            viewModel.limpiarResultadoFinal();

                            new AlertDialog.Builder(requireContext())
                                    .setTitle("Resultado del registro")
                                    .setMessage(mensaje)
                                    .setPositiveButton(
                                            "Aceptar",
                                            (dialog, which) -> {

                                                NavController navController =
                                                        NavHostFragment.findNavController(this);

                                                NavBackStackEntry anterior =
                                                        navController.getPreviousBackStackEntry();

                                                if (anterior != null) {
                                                    anterior.getSavedStateHandle()
                                                            .set("clubCreado", true);
                                                }

                                                navController.popBackStack();
                                            }
                                    )
                                    .setCancelable(false)
                                    .show();
                        }
                    }
            );
        }

// OBSERVADORES PARA EDITAR CLUB
        if (modoEdicion) {

            // Observar estado de carga
            editarViewModel.getCargando().observe(
                    getViewLifecycleOwner(),
                    cargando -> {

                        boolean estaCargando =
                                Boolean.TRUE.equals(cargando);

                        binding.progressCrearClub.setVisibility(
                                estaCargando ? View.VISIBLE : View.GONE
                        );

                        binding.btnGuardarClub.setEnabled(
                                !estaCargando
                                        && editarViewModel.getClub().getValue() != null
                        );

                        binding.btnSeleccionarEscudo.setEnabled(!estaCargando);
                    }
            );

            // Observar errores de edición
            editarViewModel.getError().observe(
                    getViewLifecycleOwner(),
                    error -> {

                        boolean hayError =
                                error != null && !error.isEmpty();

                        binding.textErrorCrearClub.setVisibility(
                                hayError ? View.VISIBLE : View.GONE
                        );

                        if (hayError) {
                            binding.textErrorCrearClub.setText(error);
                        }
                    }
            );

            // Observar resultado de la edición

// Observar resultado de la edición
            editarViewModel.getResultado().observe(
                    getViewLifecycleOwner(),
                    mensaje -> {

                        if (mensaje != null && !mensaje.isEmpty()) {

                            editarViewModel.limpiarResultado();

                            new AlertDialog.Builder(requireContext())
                                    .setTitle("Actualización del club")
                                    .setMessage(mensaje)
                                    .setPositiveButton(
                                            "Aceptar",
                                            (dialog, which) -> {

                                                NavController navController =
                                                        NavHostFragment.findNavController(this);

                                                // Avisar al detalle que debe actualizarse
                                                NavBackStackEntry anterior =
                                                        navController.getPreviousBackStackEntry();

                                                if (anterior != null) {
                                                    anterior.getSavedStateHandle()
                                                            .set("clubActualizado", true);
                                                }

                                                // Avisar también al listado de clubes
                                                navController.getBackStackEntry(R.id.nav_clubes)
                                                        .getSavedStateHandle()
                                                        .set("clubActualizado", true);

                                                // Regresar al detalle solo después de aceptar
                                                navController.popBackStack();
                                            }
                                    )
                                    .setCancelable(false)
                                    .show();
                        }
                    }
            );




        }

    }

    private String obtenerTexto(CharSequence valor) {
        return valor == null
                ? ""
                : valor.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
