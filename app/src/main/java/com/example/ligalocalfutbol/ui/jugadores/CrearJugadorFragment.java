
package com.example.ligalocalfutbol.ui.jugadores;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentCrearJugadorBinding;
import com.example.ligalocalfutbol.modelo.Categoria;
import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CrearJugadorFragment extends Fragment {

    private FragmentCrearJugadorBinding binding;

    private CrearJugadorViewModel crearViewModel;
    private EditarJugadorViewModel editarViewModel;

    private int idJugador = -1;
    private int idClub = -1;
    private boolean modoEdicion = false;

    private Uri imagenPerfilUri;

    private final List<Categoria> categoriasDisponibles =
            new ArrayList<>();

    // Selector de fotografía
    private final ActivityResultLauncher<String> seleccionarImagenPerfil =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {

                        if (uri != null) {

                            imagenPerfilUri = uri;

                            if (binding != null && isAdded()) {

                                Glide.with(this)
                                        .load(uri)
                                        .centerCrop()
                                        .into(binding.imagePerfilNuevoJugador);
                            }
                        }
                    }
            );

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentCrearJugadorBinding.inflate(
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

        // 1. Validar rol
        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        if (!esAdmin) {

            Toast.makeText(
                    requireContext(),
                    "No tenés permisos para gestionar jugadores.",
                    Toast.LENGTH_SHORT
            ).show();

            NavHostFragment.findNavController(this)
                    .popBackStack();

            return;
        }

        // 2. Recuperar argumentos
        String nombreClub = "";

        if (getArguments() != null) {

            idJugador = getArguments().getInt(
                    "idJugador", -1
            );

            idClub = getArguments().getInt(
                    "idClub", -1
            );

            nombreClub = getArguments().getString(
                    "nombreClub", ""
            );
        }

        modoEdicion = idJugador > 0;

        // Para crear necesitamos un club seleccionado
        if (!modoEdicion && idClub <= 0) {

            Toast.makeText(
                    requireContext(),
                    "Debés seleccionar un club.",
                    Toast.LENGTH_SHORT
            ).show();

            NavHostFragment.findNavController(this)
                    .popBackStack();

            return;
        }

        // 3. Inicializar ViewModels
        crearViewModel = new ViewModelProvider(this)
                .get(CrearJugadorViewModel.class);

        if (modoEdicion) {

            editarViewModel = new ViewModelProvider(this)
                    .get(EditarJugadorViewModel.class);
        }

        // 4. Configurar formulario según modo
        if (modoEdicion) {

            binding.textTituloCrearJugador.setText(
                    "Editar jugador"
            );

            binding.textDescripcionCrearJugador.setText(
                    "Modificá los datos del jugador seleccionado."
            );

            binding.btnGuardarJugador.setText(
                    "Guardar cambios"
            );

            binding.btnSeleccionarImagenJugador.setText(
                    "Cambiar fotografía"
            );

        } else {

            binding.textTituloCrearJugador.setText(
                    "Nuevo jugador"
            );

            binding.textDescripcionCrearJugador.setText(
                    "Completá los datos para registrar un jugador."
            );

            binding.btnGuardarJugador.setText(
                    "Guardar jugador"
            );

            binding.btnSeleccionarImagenJugador.setText(
                    "Seleccionar fotografía"
            );
        }

        binding.textClubCrearJugador.setText(
                nombreClub.trim().isEmpty()
                        ? "Club seleccionado"
                        : "Club: " + nombreClub
        );

        // 5. Selección de fotografía
        binding.btnSeleccionarImagenJugador.setOnClickListener(v -> {
            seleccionarImagenPerfil.launch("image/*");
        });

        // 6. Selector de fecha
        binding.editFechaNacJugador.setOnClickListener(v -> {

            Calendar calendario = Calendar.getInstance();

            // En edición, abrir en la fecha existente
            String fechaActual = binding.editFechaNacJugador
                    .getText().toString().trim();

            if (!fechaActual.isEmpty()) {

                try {

                    String[] partes = fechaActual.split("-");

                    if (partes.length == 3) {

                        calendario.set(
                                Integer.parseInt(partes[0]),
                                Integer.parseInt(partes[1]) - 1,
                                Integer.parseInt(partes[2])
                        );
                    }

                } catch (NumberFormatException ignored) {
                    // Utilizar fecha actual
                }
            }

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

                        binding.editFechaNacJugador.setText(fecha);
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

        // 7. Cancelar
        binding.btnCancelarJugador.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .popBackStack()
        );

        // 8. Guardar
        binding.btnGuardarJugador.setOnClickListener(v ->
                guardarJugador()
        );

        // 9. Observar categorías
        crearViewModel.getCategorias().observe(
                getViewLifecycleOwner(),
                categorias -> {

                    mostrarCategorias(categorias);

                    // Si ya cargó el jugador, seleccionar
                    // su categoría actual
                    if (modoEdicion && editarViewModel != null) {

                        Jugador actual =
                                editarViewModel.getJugador().getValue();

                        if (actual != null) {
                            seleccionarCategoria(actual.getIdCategoria());
                        }
                    }

                    actualizarControles();
                }
        );

        // 10. Observar carga de categorías o creación
        crearViewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarControles()
        );

        crearViewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> actualizarError()
        );

        // 11. Resultado de creación
        if (!modoEdicion) {

            crearViewModel.getResultadoFinal().observe(
                    getViewLifecycleOwner(),
                    mensaje -> {

                        if (mensaje != null && !mensaje.isEmpty()) {

                            crearViewModel.limpiarResultadoFinal();

                            mostrarResultado(mensaje);
                        }
                    }
            );
        }

        // 12. Configuración exclusiva de edición
        if (modoEdicion) {

            // Observar jugador actual
            editarViewModel.getJugador().observe(
                    getViewLifecycleOwner(),
                    jugador -> {

                        if (jugador != null) {

                            mostrarJugador(jugador);
                            seleccionarCategoria(
                                    jugador.getIdCategoria()
                            );
                        }

                        actualizarControles();
                    }
            );

            // Observar carga de edición
            editarViewModel.getCargando().observe(
                    getViewLifecycleOwner(),
                    cargando -> actualizarControles()
            );

            // Observar errores de edición
            editarViewModel.getError().observe(
                    getViewLifecycleOwner(),
                    error -> actualizarError()
            );

            // Observar resultado de actualización
            editarViewModel.getResultado().observe(
                    getViewLifecycleOwner(),
                    mensaje -> {

                        if (mensaje != null && !mensaje.isEmpty()) {

                            editarViewModel.limpiarResultado();

                            mostrarResultado(mensaje);
                        }
                    }
            );
        }

        // 13. Estado inicial
        actualizarControles();

        // 14. Cargar categorías
        crearViewModel.cargarCategorias();

        // 15. Cargar jugador en modo edición
        if (modoEdicion) {
            editarViewModel.cargarJugador(idJugador);
        }
    }

    // Mostrar los datos existentes del jugador
    private void mostrarJugador(Jugador jugador) {

        idClub = jugador.getIdClub();

        binding.editNombreJugador.setText(
                jugador.getNombre()
        );

        binding.editApellidoJugador.setText(
                jugador.getApellido()
        );

        binding.editFechaNacJugador.setText(
                jugador.getFechaNac()
        );

        binding.editDniJugador.setText(
                jugador.getDni() == null
                        ? ""
                        : jugador.getDni()
        );

        binding.textClubCrearJugador.setText(
                "Club: " + mostrarValor(jugador.getNombreClub())
        );

        // Conservar fotografía existente
        // si no se seleccionó una nueva
        if (imagenPerfilUri != null) {

            Glide.with(this)
                    .load(imagenPerfilUri)
                    .centerCrop()
                    .into(binding.imagePerfilNuevoJugador);

            return;
        }

        String imagenPerfil = jugador.getImagenPerfil();

        if (imagenPerfil != null
                && !imagenPerfil.trim().isEmpty()) {

            String ruta = imagenPerfil.startsWith("/")
                    ? imagenPerfil.substring(1)
                    : imagenPerfil;

            Glide.with(this)
                    .load(ApiClient.getBaseUrl() + ruta)
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_myplaces)
                    .error(android.R.drawable.ic_menu_myplaces)
                    .into(binding.imagePerfilNuevoJugador);

        } else {

            Glide.with(this).clear(
                    binding.imagePerfilNuevoJugador
            );

            binding.imagePerfilNuevoJugador.setImageResource(
                    android.R.drawable.ic_menu_myplaces
            );
        }
    }

    // Mostrar categorías en el Spinner
    private void mostrarCategorias(List<Categoria> categorias) {

        categoriasDisponibles.clear();

        List<String> opciones = new ArrayList<>();
        opciones.add("Seleccionar categoría");

        if (categorias != null) {

            categoriasDisponibles.addAll(categorias);

            for (Categoria categoria : categorias) {

                opciones.add(
                        categoria.getNombre()
                                + " ("
                                + categoria.getEdadMin()
                                + " a "
                                + categoria.getEdadMax()
                                + " años)"
                );
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                opciones
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        binding.spinnerCategoriaJugador.setAdapter(adapter);
    }

    // Seleccionar categoría actual del jugador
    private void seleccionarCategoria(int idCategoria) {

        for (int i = 0; i < categoriasDisponibles.size(); i++) {

            if (categoriasDisponibles.get(i).getId() == idCategoria) {

                // Primera posición: opción predeterminada
                binding.spinnerCategoriaJugador.setSelection(i + 1);
                return;
            }
        }

        // Categoría no encontrada en el listado
        binding.spinnerCategoriaJugador.setSelection(0);
    }

    // Validar formulario y guardar
    private void guardarJugador() {

        mostrarError(null);

        String nombre = binding.editNombreJugador
                .getText().toString().trim();

        String apellido = binding.editApellidoJugador
                .getText().toString().trim();

        String fechaNac = binding.editFechaNacJugador
                .getText().toString().trim();

        String dni = binding.editDniJugador
                .getText().toString().trim();

        // Validar nombre
        if (nombre.isEmpty()) {

            binding.editNombreJugador.setError(
                    "El nombre es obligatorio."
            );

            binding.editNombreJugador.requestFocus();
            return;
        }

        // Validar apellido
        if (apellido.isEmpty()) {

            binding.editApellidoJugador.setError(
                    "El apellido es obligatorio."
            );

            binding.editApellidoJugador.requestFocus();
            return;
        }

        // Validar fecha
        if (fechaNac.isEmpty()) {

            mostrarError(
                    "Debés seleccionar la fecha de nacimiento."
            );
            return;
        }

        // Validar categoría
        int posicion =
                binding.spinnerCategoriaJugador
                        .getSelectedItemPosition();

        if (posicion <= 0
                || posicion > categoriasDisponibles.size()) {

            mostrarError(
                    "Debés seleccionar una categoría."
            );
            return;
        }

        Categoria categoria =
                categoriasDisponibles.get(posicion - 1);

        if (categoria.getId() <= 0) {

            mostrarError(
                    "La categoría seleccionada no es válida."
            );
            return;
        }

        if (idClub <= 0) {

            mostrarError("El club seleccionado no es válido.");
            return;
        }

        // Objeto para creación o actualización
        Jugador datosJugador = new Jugador(
                nombre,
                apellido,
                fechaNac,
                dni.isEmpty() ? null : dni,
                idClub,
                categoria.getId()
        );

        if (modoEdicion) {

            editarViewModel.actualizarJugador(
                    datosJugador,
                    imagenPerfilUri
            );

        } else {

            crearViewModel.crearJugador(
                    datosJugador,
                    imagenPerfilUri
            );
        }
    }

    // Estado de carga y disponibilidad de controles
    private void actualizarControles() {

        if (binding == null || crearViewModel == null) {
            return;
        }

        boolean cargandoCreacion = Boolean.TRUE.equals(
                crearViewModel.getCargando().getValue()
        );

        boolean cargandoEdicion =
                modoEdicion
                        && editarViewModel != null
                        && Boolean.TRUE.equals(
                        editarViewModel.getCargando().getValue()
                );

        boolean estaCargando =
                cargandoCreacion || cargandoEdicion;

        boolean hayCategorias =
                !categoriasDisponibles.isEmpty();

        boolean jugadorCargado =
                !modoEdicion
                        || (editarViewModel != null
                        && editarViewModel.getJugador().getValue() != null);

        boolean permitirFormulario =
                !estaCargando && jugadorCargado;

        binding.progressCrearJugador.setVisibility(
                estaCargando ? View.VISIBLE : View.GONE
        );

        binding.btnGuardarJugador.setEnabled(
                permitirFormulario && hayCategorias
        );

        binding.spinnerCategoriaJugador.setEnabled(
                permitirFormulario && hayCategorias
        );

        binding.btnSeleccionarImagenJugador.setEnabled(
                permitirFormulario
        );

        binding.btnCancelarJugador.setEnabled(
                !estaCargando
        );

        binding.editNombreJugador.setEnabled(
                permitirFormulario
        );

        binding.editApellidoJugador.setEnabled(
                permitirFormulario
        );

        binding.editFechaNacJugador.setEnabled(
                permitirFormulario
        );

        binding.editDniJugador.setEnabled(
                permitirFormulario
        );
    }

    // Mostrar errores de los ViewModels
    private void actualizarError() {

        String errorActual =
                crearViewModel.getError().getValue();

        if (modoEdicion && editarViewModel != null) {

            String errorEdicion =
                    editarViewModel.getError().getValue();

            if (errorEdicion != null
                    && !errorEdicion.isEmpty()) {

                errorActual = errorEdicion;
            }
        }

        mostrarError(errorActual);
    }

    private void mostrarError(String error) {

        if (binding == null) {
            return;
        }

        boolean hayError =
                error != null && !error.isEmpty();

        binding.textErrorCrearJugador.setVisibility(
                hayError ? View.VISIBLE : View.GONE
        );

        if (hayError) {
            binding.textErrorCrearJugador.setText(error);
        }
    }

    private String mostrarValor(String valor) {

        return valor == null || valor.trim().isEmpty()
                ? "Sin información"
                : valor;
    }

    // Confirmación de creación o edición
    private void mostrarResultado(String mensaje) {

        new AlertDialog.Builder(requireContext())
                .setTitle(
                        modoEdicion
                                ? "Actualización del jugador"
                                : "Registro de jugador"
                )
                .setMessage(mensaje)
                .setPositiveButton(
                        "Aceptar",
                        (dialog, which) -> {

                            NavController navController =
                                    NavHostFragment
                                            .findNavController(this);

                            NavBackStackEntry anterior =
                                    navController
                                            .getPreviousBackStackEntry();

                            if (modoEdicion) {

                                // Avisar al detalle
                                if (anterior != null) {

                                    anterior.getSavedStateHandle()
                                            .set("jugadorActualizado", true);
                                }

                                // Avisar también al listado
                                try {

                                    navController.getBackStackEntry(
                                                    R.id.nav_jugadores
                                            ).getSavedStateHandle()
                                            .set("jugadorActualizado", true);

                                } catch (IllegalArgumentException ignored) {
                                    // El listado no está en la pila
                                }

                            } else {

                                // Avisar al listado de creación
                                if (anterior != null) {

                                    anterior.getSavedStateHandle()
                                            .set("jugadorCreado", true);
                                }
                            }

                            navController.popBackStack();
                        }
                )
                .setCancelable(false)
                .show();
    }

    @Override
    public void onDestroyView() {

        super.onDestroyView();
        binding = null;
    }
}
