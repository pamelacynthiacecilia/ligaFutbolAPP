
package com.example.ligalocalfutbol.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ligalocalfutbol.MainActivity;
import com.example.ligalocalfutbol.databinding.FragmentLoginBinding;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private LoginViewModel viewModel;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentLoginBinding.inflate(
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
                .get(LoginViewModel.class);

        configurarEventos();
        observarViewModel();
    }

    private void configurarEventos() {

        binding.btnIniciarSesion.setOnClickListener(v -> {

            String email = binding.editEmail.getText() == null
                    ? ""
                    : binding.editEmail.getText()
                    .toString().trim();

            String password =
                    binding.editPassword.getText() == null
                            ? ""
                            : binding.editPassword.getText()
                            .toString();

            // Validaciones básicas del formulario
            if (email.isEmpty() || password.isEmpty()) {
                mostrarError(
                        "Ingresá tu correo y contraseña."
                );
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                mostrarError(
                        "Ingresá un correo electrónico válido."
                );
                return;
            }

            binding.textError.setVisibility(View.GONE);

            // Solicitud de autenticación a la API
            viewModel.iniciarSesion(email, password);
        });
    }

    private void observarViewModel() {

        // Indicador de carga
        viewModel.getCargando().observe(
                getViewLifecycleOwner(),
                cargando -> {

                    boolean estaCargando =
                            Boolean.TRUE.equals(cargando);

                    binding.progressLogin.setVisibility(
                            estaCargando ? View.VISIBLE : View.GONE
                    );

                    binding.btnIniciarSesion.setEnabled(
                            !estaCargando
                    );

                    binding.editEmail.setEnabled(!estaCargando);
                    binding.editPassword.setEnabled(!estaCargando);
                }
        );

        // Error de autenticación
        viewModel.getResultadoError().observe(
                getViewLifecycleOwner(),
                error -> {

                    if (error != null && !error.isEmpty()) {
                        mostrarError(error);
                    }
                }
        );

        // Autenticación exitosa
        viewModel.getResultadoExito().observe(
                getViewLifecycleOwner(),
                usuario -> {

                    if (usuario != null) {

                        Intent intent = new Intent(
                                requireContext(),
                                MainActivity.class
                        );

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);
                        requireActivity().finish();
                    }
                }
        );
    }

    private void mostrarError(String mensaje) {

        binding.textError.setText(mensaje);
        binding.textError.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
