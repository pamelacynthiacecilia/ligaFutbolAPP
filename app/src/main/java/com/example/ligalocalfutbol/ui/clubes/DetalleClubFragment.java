
package com.example.ligalocalfutbol.ui.clubes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ligalocalfutbol.modelo.Club;
import com.example.ligalocalfutbol.databinding.FragmentDetalleClubBinding;
import com.bumptech.glide.Glide;
import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.request.ApiClient;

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

        // Configurar botón Editar club
        binding.btnEditarClub.setOnClickListener(v -> {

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
    }


    @Override
    public void onResume() {
        super.onResume();

        // Obtener ID del club seleccionado
        int idClub = requireArguments().getInt("idClub", -1);

        // Recuperar los datos actuales desde la API
        if (viewModel != null && idClub > 0) {
            viewModel.obtenerClub(idClub);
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

        Club club = viewModel.getClub().getValue();
        String error = viewModel.getError().getValue();

        binding.progressDetalleClub.setVisibility(
                estaCargando ? View.VISIBLE : View.GONE
        );

        binding.contenidoDetalleClub.setVisibility(
                !estaCargando && club != null
                        ? View.VISIBLE : View.GONE
        );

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
