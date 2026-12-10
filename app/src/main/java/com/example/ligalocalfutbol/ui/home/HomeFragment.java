
package com.example.ligalocalfutbol.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentHomeBinding;
import com.example.ligalocalfutbol.request.SessionManager;
import com.example.ligalocalfutbol.ui.clubes.MiClubViewModel;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(
                inflater, container, false
        );

        // Identificar el rol del usuario autenticado
        String rol = SessionManager.leerRol(requireContext());

        boolean esDirectivo =
                "Presidente".equalsIgnoreCase(rol)
                        || "Secretario".equalsIgnoreCase(rol);

        // Reutilizar el ViewModel de Mi club de MainActivity
        MiClubViewModel miClubViewModel =
                new ViewModelProvider(requireActivity())
                        .get(MiClubViewModel.class);

        // Personalizar el primer acceso según el rol
        binding.btnClubes.setText(
                esDirectivo ? "Mi club" : "Clubes"
        );

        // Acceso a Clubes o Mi club
        binding.btnClubes.setOnClickListener(v -> {

            if (esDirectivo) {

                // Consultar el club del usuario autenticado.
                // MainActivity observa el resultado y navega.
                miClubViewModel.cargarMiClub();

            } else {

                // Admin conserva acceso a todos los clubes
                NavHostFragment.findNavController(this)
                        .navigate(R.id.nav_clubes);
            }
        });

        // Buscar jugadores: todos los roles autorizados
        binding.btnJugadores.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.nav_jugadores)
        );

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
