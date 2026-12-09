package com.example.ligalocalfutbol.ui.perfil;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ligalocalfutbol.databinding.FragmentPerfilBinding;
import com.example.ligalocalfutbol.request.SessionManager;

public class PerfilFragment extends Fragment {

    private FragmentPerfilBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        binding = FragmentPerfilBinding.inflate(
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

        cargarPerfil();
    }

    private void cargarPerfil() {

        String nombre =
                SessionManager.leerNombre(requireContext());

        String apellido =
                SessionManager.leerApellido(requireContext());

        String email =
                SessionManager.leerEmail(requireContext());

        String rol =
                SessionManager.leerRol(requireContext());

        binding.textNombrePerfil.setText(nombre);
        binding.textApellidoPerfil.setText(apellido);
        binding.textEmailPerfil.setText(email);
        binding.textRolPerfil.setText(rol);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
