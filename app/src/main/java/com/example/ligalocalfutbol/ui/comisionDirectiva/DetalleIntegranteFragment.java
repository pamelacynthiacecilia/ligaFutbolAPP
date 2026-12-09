package com.example.ligalocalfutbol.ui.comisionDirectiva;

import android.app.AlertDialog;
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
import androidx.navigation.fragment.NavHostFragment;

import com.example.ligalocalfutbol.databinding.FragmentDetalleIntegranteBinding;
import com.example.ligalocalfutbol.modelo.ComisionDirectiva;
import com.example.ligalocalfutbol.request.SessionManager;

public class DetalleIntegranteFragment extends Fragment {

    private FragmentDetalleIntegranteBinding binding;
    private DetalleYeditarIntegranteViewModel viewModel;

    private int idIntegrante;
    private String nombreClub = "";
    private boolean modoEdicion = false;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentDetalleIntegranteBinding.inflate(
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

        // 1. Inicializar el ViewModel
        viewModel = new ViewModelProvider(this)
                .get(DetalleYeditarIntegranteViewModel.class);

        // 2. Recuperar el ID recibido desde el listado
        idIntegrante = getArguments() != null
                ? getArguments().getInt("idIntegrante", -1)
                : -1;
        nombreClub = getArguments() != null
                ? getArguments().getString("nombreClub", "")
                : "";


        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        // Solo Admin puede editar integrantes
        binding.btnEditarIntegrante.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );


        // 3. Observar los datos del integrante
        viewModel.getIntegrante().observe(
                getViewLifecycleOwner(),
                integrante -> {

                    if (integrante != null) {
                        mostrarDatos(integrante);
                        actualizarEstadoPantalla();
                    }
                }
        );

        // 4. Observar la carga del GET
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarEstadoPantalla()
        );

        // 5. Observar el guardado del PUT
        viewModel.getGuardando().observe(
                getViewLifecycleOwner(),
                guardando -> actualizarEstadoPantalla()
        );

        // 6. Observar errores
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> {

                    boolean hayError =
                            error != null && !error.isEmpty();

                    binding.textErrorDetalleIntegrante.setVisibility(
                            hayError ? View.VISIBLE : View.GONE
                    );

                    if (hayError) {
                        binding.textErrorDetalleIntegrante.setText(error);
                    }
                }
        );

        // 7. Observar actualización exitosa
        viewModel.getActualizado().observe(
                getViewLifecycleOwner(),
                actualizado -> {

                    if (!Boolean.TRUE.equals(actualizado)) {
                        return;
                    }

                    // Consumir el resultado para evitar repetirlo
                    viewModel.confirmarActualizacion();

                    Toast.makeText(
                            requireContext(),
                            "Integrante actualizado correctamente",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Avisar al listado que hay cambios
                    NavBackStackEntry anterior =
                            NavHostFragment.findNavController(this)
                                    .getPreviousBackStackEntry();

                    if (anterior != null) {
                        anterior.getSavedStateHandle().set(
                                "integranteActualizado",
                                true
                        );
                    }

                    // Volver al modo consulta
                    modoEdicion = false;
                    actualizarEstadoPantalla();

                    // Consultar nuevamente los datos actualizados
                    viewModel.cargarIntegrante(idIntegrante);
                }
        );

        viewModel.getEstadoCambiado().observe(
                getViewLifecycleOwner(),
                cambiado -> {

                    if (!Boolean.TRUE.equals(cambiado)) {
                        return;
                    }

                    viewModel.confirmarCambioEstado();

                    Toast.makeText(
                            requireContext(),
                            "Estado actualizado correctamente",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Refrescar los datos del integrante
                    viewModel.cargarIntegrante(idIntegrante);
                }
        );


        // 8. Botón Editar
        binding.btnEditarIntegrante.setOnClickListener(v -> {
            modoEdicion = true;
            actualizarEstadoPantalla();
        });

        // 9. Botón Cancelar
        binding.btnCancelarEdicionIntegrante.setOnClickListener(v -> {

            // Recuperar los datos originales del GET
            ComisionDirectiva original =
                    viewModel.getIntegrante().getValue();

            if (original != null) {
                mostrarDatos(original);
            }

            modoEdicion = false;
            actualizarEstadoPantalla();
        });

        // 10. Botón Guardar cambios
        binding.btnGuardarCambiosIntegrante.setOnClickListener(v -> {

            String nombre = binding.editNombreIntegrante
                    .getText().toString().trim();

            String apellido = binding.editApellidoIntegrante
                    .getText().toString().trim();

            String dni = binding.editDniIntegrante
                    .getText().toString().trim();

            String telefono = binding.editTelefonoIntegrante
                    .getText().toString().trim();

            String email = binding.editEmailIntegrante
                    .getText().toString().trim();

            if (nombre.isEmpty() || apellido.isEmpty()) {

                binding.textErrorDetalleIntegrante.setText(
                        "Nombre y apellido son obligatorios."
                );

                binding.textErrorDetalleIntegrante.setVisibility(
                        View.VISIBLE
                );

                return;
            }

            ComisionDirectiva actual =
                    viewModel.getIntegrante().getValue();

            if (actual != null && actual.getIdUsuario() != null) {

                if (email.isEmpty() ||
                        !android.util.Patterns.EMAIL_ADDRESS
                                .matcher(email).matches()) {

                    binding.textErrorDetalleIntegrante.setText(
                            "Ingresá un correo electrónico válido."
                    );

                    binding.textErrorDetalleIntegrante.setVisibility(
                            View.VISIBLE
                    );

                    return;
                }
            }

            // Solicitar actualización al ViewModel
            viewModel.actualizarIntegrante(
                    idIntegrante,
                    nombre,
                    apellido,
                    dni,
                    telefono,
                    email
            );
        });


        binding.btnCambiarEstadoAcceso.setOnClickListener(v -> {

            ComisionDirectiva actual =
                    viewModel.getIntegrante().getValue();

            if (actual == null || actual.getActivo() == null) {
                return;
            }

            boolean nuevoEstado = !actual.getActivo();

            new AlertDialog.Builder(requireContext())
                    .setTitle(
                            nuevoEstado
                                    ? "Reactivar acceso"
                                    : "Desactivar acceso"
                    )
                    .setMessage(
                            nuevoEstado
                                    ? "¿Deseás reactivar la cuenta de este integrante?"
                                    : "¿Deseás desactivar la cuenta? No podrá iniciar nuevas sesiones."
                    )
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton(
                            nuevoEstado ? "Reactivar" : "Desactivar",
                            (dialog, which) -> viewModel.cambiarEstado(
                                    idIntegrante,
                                    nuevoEstado
                            )
                    )
                    .show();
        });


        // 11. Cargar los datos al abrir la pantalla
        if (idIntegrante > 0) {
            viewModel.cargarIntegrante(idIntegrante);
        } else {
            binding.textErrorDetalleIntegrante.setText(
                    "No se recibió un ID de integrante válido."
            );

            binding.textErrorDetalleIntegrante.setVisibility(
                    View.VISIBLE
            );
        }

        actualizarEstadoPantalla();
    }

    // Completa el XML con los datos que devuelve la API
    private void mostrarDatos(ComisionDirectiva integrante) {

        if (integrante.getActivo() != null) {

            binding.textEstadoAcceso.setText(
                    "Estado de acceso: " +
                            (integrante.getActivo() ? "Activo" : "Inactivo")
            );

            binding.btnCambiarEstadoAcceso.setText(
                    integrante.getActivo()
                            ? "Desactivar acceso"
                            : "Reactivar acceso"
            );
        }

        binding.editPuestoIntegrante.setText(
                integrante.getPuesto()
        );

        binding.editClubIntegrante.setText(
                String.valueOf(integrante.getIdClub())
        );

        binding.editNombreIntegrante.setText(
                integrante.getNombre()
        );

        binding.editApellidoIntegrante.setText(
                integrante.getApellido()
        );

        binding.editDniIntegrante.setText(
                integrante.getDni()
        );

        binding.editTelefonoIntegrante.setText(
                integrante.getTelefono()
        );

        binding.editClubIntegrante.setText(
                !nombreClub.trim().isEmpty()
                        ? nombreClub
                        : "Nombre del club no disponible"
        );

        // Mostrar email solamente si hay usuario asociado
        boolean tieneCuenta =
                integrante.getIdUsuario() != null;

        binding.layoutEmailIntegrante.setVisibility(
                tieneCuenta ? View.VISIBLE : View.GONE
        );

        if (tieneCuenta) {
            binding.editEmailIntegrante.setText(
                    integrante.getEmail()
            );
        } else {
            binding.editEmailIntegrante.setText("");
        }
    }

    // Controla qué campos y botones están habilitados

    private void actualizarEstadoPantalla() {

        boolean cargando = Boolean.TRUE.equals(
                viewModel.getCargando().getValue()
        );

        boolean guardando = Boolean.TRUE.equals(
                viewModel.getGuardando().getValue()
        );

        boolean cambiandoEstado = Boolean.TRUE.equals(
                viewModel.getCambiandoEstado().getValue()
        );

        ComisionDirectiva integrante =
                viewModel.getIntegrante().getValue();



        boolean tieneDatos = integrante != null;

        boolean disponible =
                tieneDatos && !cargando && !guardando && !cambiandoEstado;

        // Estado de acceso: solo Admin y cuentas asociadas

        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        boolean permitirEdicion =
                esAdmin && modoEdicion && disponible;


        // Indicador de actividad: GET, PUT o PATCH
        binding.progressDetalleIntegrante.setVisibility(
                (cargando || guardando || cambiandoEstado)
                        ? View.VISIBLE
                        : View.GONE
        );

        // Nunca se permite modificar puesto ni club
        binding.editPuestoIntegrante.setEnabled(false);
        binding.editClubIntegrante.setEnabled(false);

        // Campos editables
        binding.editNombreIntegrante.setEnabled(permitirEdicion);
        binding.editApellidoIntegrante.setEnabled(permitirEdicion);
        binding.editDniIntegrante.setEnabled(permitirEdicion);
        binding.editTelefonoIntegrante.setEnabled(permitirEdicion);

        boolean tieneCuenta =
                tieneDatos && integrante.getIdUsuario() != null;

        binding.editEmailIntegrante.setEnabled(
                permitirEdicion && tieneCuenta
        );


        boolean estadoConocido =
                tieneCuenta && integrante.getActivo() != null;

        binding.textEstadoAcceso.setVisibility(
                esAdmin && estadoConocido
                        ? View.VISIBLE
                        : View.GONE
        );

        binding.btnCambiarEstadoAcceso.setVisibility(
                esAdmin && estadoConocido && !modoEdicion
                        ? View.VISIBLE
                        : View.GONE
        );

        binding.btnCambiarEstadoAcceso.setEnabled(
                disponible && estadoConocido
        );

        // Alternar botones según el rol y el modo
        binding.btnEditarIntegrante.setVisibility(
                esAdmin && !modoEdicion
                        ? View.VISIBLE
                        : View.GONE
        );

        binding.btnGuardarCambiosIntegrante.setVisibility(
                esAdmin && modoEdicion
                        ? View.VISIBLE
                        : View.GONE
        );

        binding.btnCancelarEdicionIntegrante.setVisibility(
                esAdmin && modoEdicion
                        ? View.VISIBLE
                        : View.GONE
        );

        binding.btnEditarIntegrante.setEnabled(
                esAdmin && disponible
        );

        binding.btnGuardarCambiosIntegrante.setEnabled(
                esAdmin && disponible
        );

        binding.btnCancelarEdicionIntegrante.setEnabled(
                esAdmin && !guardando && !cambiandoEstado
        );

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
