
package com.example.ligalocalfutbol.ui.clubes;

//import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ligalocalfutbol.modelo.Club;
import com.example.ligalocalfutbol.databinding.FragmentDetalleClubBinding;
import com.bumptech.glide.Glide;
import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.request.ApiClient;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.example.ligalocalfutbol.request.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;

public class DetalleClubFragment extends Fragment {

    private FragmentDetalleClubBinding binding;
    private DetalleClubViewModel viewModel;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentDetalleClubBinding.inflate(
                inflater, container, false);

        return binding.getRoot();
    }



    @Override
    public void onViewCreated(
            @NonNull View view,
            Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Inicializar ViewModel
        viewModel = new ViewModelProvider(this)
                .get(DetalleClubViewModel.class);


        // Obtener el rol del usuario autenticado
        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        // Acciones exclusivas del Administrador
        binding.btnEditarClub.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

        binding.btnInactivarClub.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

        // Todos los usuarios autenticados pueden
        // consultar la Comisión Directiva del club
        binding.btnVerComisionDirectiva.setVisibility(View.VISIBLE);


        // Configurar botón Editar club
        binding.btnEditarClub.setOnClickListener(v -> {
            if (!esAdmin) return;
            int idClub = requireArguments().getInt("idClub", -1);

            if (idClub > 0) {

                Bundle argumentos = new Bundle();
                argumentos.putInt("idClub", idClub);

                NavHostFragment.findNavController(this)
                        .navigate(
                                R.id.action_detalleClub_to_crearClub,
                                argumentos
                        );
            }
        });


        // Configurar botón Inactivar club
        binding.btnInactivarClub.setOnClickListener(v -> {
            if (!esAdmin) return;
            Club club = viewModel.getClub().getValue();

            if (club == null) {
                return;
            }
            boolean estaActivo = club.isEstado();

            String textoTitulo = estaActivo
                    ? "Inactivar club"
                    : "Activar club";

            String mensaje = estaActivo
                    ? "¿Querés inactivar el club " + club.getNombre()
                    + "?\n\nEl club conservará su información y podrá reactivarse."
                    : "¿Querés activar el club " + club.getNombre() + "?";

            String textoBoton = estaActivo
                    ? "Inactivar"
                    : "Activar";

            int colorAdvertencia = ContextCompat.getColor(
                    requireContext(),
                    R.color.dialog_advertencia
            );

            int colorSecundario = ContextCompat.getColor(
                    requireContext(),
                    R.color.dialog_secundario
            );


            // Estilo del encabezado

            SpannableString titulo =
                    new SpannableString(textoTitulo);

            titulo.setSpan(
                    new ForegroundColorSpan(colorAdvertencia),
                    0,
                    titulo.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            titulo.setSpan(
                    new StyleSpan(Typeface.BOLD),
                    0,
                    titulo.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            // Construir diálogo
            AlertDialog dialog =
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle(titulo)
                            .setMessage(mensaje)
                            .setNegativeButton("Cancelar", null)
                            .setPositiveButton(
                                    textoBoton,
                                    (d, which) -> viewModel.eliminarClub(club.getId())
                            )
                            .create();

            dialog.show();

            // Botón principal
            dialog.getButton(DialogInterface.BUTTON_POSITIVE)
                    .setTextColor(colorAdvertencia);

            dialog.getButton(DialogInterface.BUTTON_POSITIVE)
                    .setTypeface(null, Typeface.BOLD);

            // Botón secundario
            dialog.getButton(DialogInterface.BUTTON_NEGATIVE)
                    .setTextColor(colorSecundario);
        });


        // Navegar a la comisión directiva del club
        binding.btnVerComisionDirectiva.setOnClickListener(v -> {

            int idClub = requireArguments().getInt("idClub", -1);

            if (idClub > 0) {

                Bundle argumentos = new Bundle();
                argumentos.putInt("idClub", idClub);
                argumentos.putString(
                        "nombreClub",
                        binding.textNombreClubDetalle.getText().toString()

                );

                NavHostFragment.findNavController(this)
                        .navigate(
                                R.id.action_detalleClub_to_comision,
                                argumentos
                        );
            }
        });


        // Navegar al listado de jugadores del club
        binding.btnVerJugadores.setOnClickListener(v -> {

            Club club = viewModel.getClub().getValue();

            if (club == null || club.getId() <= 0) {
                return;
            }

            Bundle argumentos = new Bundle();

            argumentos.putInt("idClub", club.getId());
            argumentos.putString("nombreClub", club.getNombre());

            NavHostFragment.findNavController(this).navigate(
                    R.id.action_detalleClub_to_jugadores,
                    argumentos
            );
        });


        // Observar datos del club
        viewModel.getClub().observe(
                getViewLifecycleOwner(),
                club -> {

                    if (club != null) {
                        mostrarClub(club);
                    }

                    actualizarPantalla();
                }
        );

        // Observar indicador de carga
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> actualizarPantalla()
        );

        // Observar errores
        viewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> actualizarPantalla()
        );


        // Observar estado de eliminación
        viewModel.getEliminando().observe(
                getViewLifecycleOwner(),
                eliminando -> actualizarPantalla()
        );

        // Observar eliminación exitosa
        viewModel.getEliminado().observe(
                getViewLifecycleOwner(),
                eliminado -> {

                    if (Boolean.TRUE.equals(eliminado)) {

                        viewModel.limpiarEliminado();

                        Toast.makeText(
                                requireContext(),
                                "El estado del club se actualizó correctamente.",
                                Toast.LENGTH_LONG
                        ).show();

                        NavController navController =
                                NavHostFragment.findNavController(this);

                        NavBackStackEntry anterior =
                                navController.getPreviousBackStackEntry();

                        if (anterior != null) {
                            anterior.getSavedStateHandle()
                                    .set("clubEliminado", true);
                        }

                        navController.popBackStack();
                    }
                }
        );

        viewModel.getPuedeConsultarJugadores().observe(
                getViewLifecycleOwner(),
                permitido -> actualizarPantalla()
        );

    }



    @Override
    public void onResume() {
        super.onResume();

        int idClub = requireArguments().getInt("idClub", -1);

        if (viewModel != null && idClub > 0) {

            viewModel.obtenerClub(idClub);

            boolean esAdmin = "Admin".equalsIgnoreCase(
                    SessionManager.leerRol(requireContext())
            );

            if (!esAdmin) {

                String token = SessionManager.leerToken(
                        requireContext()
                );

                viewModel.consultarAccesoJugadores(
                        idClub,
                        token == null ? null : "Bearer " + token
                );
            }
        }
    }

    private void mostrarClub(Club club) {

        binding.textNombreClubDetalle.setText(
                club.getNombre()
        );

        binding.textBarrioClubDetalle.setText(
                "Barrio: " + mostrarValor(club.getBarrio())
        );

        binding.textLocalidadClubDetalle.setText(
                "Localidad: " + mostrarValor(club.getLocalidad())
        );

        binding.textFechaFundacionDetalle.setText(
                "Fecha de fundación: "
                        + mostrarValor(club.getFechaFundacion())
        );

        binding.textEstadoClubDetalle.setText(
                "Estado: " + (club.isEstado() ? "Activo" : "Inactivo")
        );

        binding.btnInactivarClub.setVisibility(
                club.isEstado() ? View.VISIBLE : View.GONE
        );
        //mostrar la imagen del escudo del club
        String escudo = club.getEscudo();

        if (escudo != null && !escudo.trim().isEmpty()) {

            // Quitar la barra inicial de la ruta relativa
            String ruta = escudo.startsWith("/")
                    ? escudo.substring(1)
                    : escudo;

            // Construir la URL completa
            String urlEscudo = ApiClient.getBaseUrl() + ruta;

            // Cargar la imagen desde la API
            Glide.with(this)
                    .load(urlEscudo)
                    .placeholder(R.drawable.ic_menu_gallery)
                    .error(R.drawable.ic_menu_gallery)
                    .into(binding.imageEscudoDetalle);

        } else {

            // Si el club no tiene escudo, mostrar imagen predeterminada
            Glide.with(this).clear(binding.imageEscudoDetalle);

            binding.imageEscudoDetalle.setImageResource(
                    R.drawable.ic_menu_gallery
            );
        }

    }

    private String mostrarValor(String valor) {
        return valor == null || valor.trim().isEmpty()
                ? "Sin información"
                : valor;
    }

    private void actualizarPantalla() {

        if (binding == null) {
            return;
        }

        boolean estaCargando = Boolean.TRUE.equals(
                viewModel.getCargando().getValue()
        );

        boolean estaEliminando = Boolean.TRUE.equals(
                viewModel.getEliminando().getValue()
        );

        Club club = viewModel.getClub().getValue();
        if (club != null) {
            binding.btnInactivarClub.setText(
                    club.isEstado() ? "Inactivar club" : "Activar club"
            );
        }

        String error = viewModel.getError().getValue();

        // Obtener rol del usuario autenticado
        boolean esAdmin = "Admin".equalsIgnoreCase(
                SessionManager.leerRol(requireContext())
        );

        boolean permitirAcciones =
                !estaCargando
                        && !estaEliminando
                        && club != null;

        // Acciones administrativas: solo Admin
        binding.btnEditarClub.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

        binding.btnInactivarClub.setVisibility(
                esAdmin ? View.VISIBLE : View.GONE
        );

        binding.btnEditarClub.setEnabled(
                esAdmin && permitirAcciones
        );

        binding.btnInactivarClub.setEnabled(
                esAdmin && permitirAcciones
        );

        // Consultar Comisión Directiva: todos los roles autenticados
        binding.btnVerComisionDirectiva.setVisibility(View.VISIBLE);
        binding.btnVerComisionDirectiva.setEnabled(permitirAcciones);

        // Consultar listado de jugadores: solo Admin

        // Admin puede consultar cualquier club.
        // Presidente y Secretario solo su propio club.
        boolean puedeVerJugadores =
                esAdmin ||
                        Boolean.TRUE.equals(
                                viewModel.getPuedeConsultarJugadores().getValue()
                        );

        binding.btnVerJugadores.setVisibility(
                puedeVerJugadores ? View.VISIBLE : View.GONE
        );

        binding.btnVerJugadores.setEnabled(
                puedeVerJugadores && permitirAcciones
        );


        // Indicador de carga
        binding.progressDetalleClub.setVisibility(
                estaCargando ? View.VISIBLE : View.GONE
        );

        // Mostrar información del club
        binding.contenidoDetalleClub.setVisibility(
                !estaCargando && club != null
                        ? View.VISIBLE : View.GONE
        );

        // Mostrar errores
        binding.textErrorDetalleClub.setVisibility(
                !estaCargando && error != null
                        ? View.VISIBLE : View.GONE
        );

        if (error != null) {
            binding.textErrorDetalleClub.setText(error);
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
