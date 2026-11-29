
package com.example.ligalocalfutbol.ui.clubes;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ligalocalfutbol.databinding.FragmentClubesBinding;

import java.util.List;

public class ClubesFragment extends Fragment {

    private FragmentClubesBinding binding;
    private ClubesViewModel viewModel;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentClubesBinding.inflate(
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
                .get(ClubesViewModel.class);

        // Configurar listado
        ClubAdapter adapter = new ClubAdapter(club -> {
            Toast.makeText(
                    requireContext(),
                    "Club seleccionado: " + club.nombre,
                    Toast.LENGTH_SHORT
            ).show();
        });

        binding.recyclerClubes.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        binding.recyclerClubes.setAdapter(adapter);

        // Observar cambios en el listado
        viewModel.getClubesVisibles().observe(
                getViewLifecycleOwner(),
                clubes -> {

                    List<ClubItem> lista = clubes;

                    if (lista == null) {
                        return;
                    }

                    adapter.actualizarClubes(lista);

                    boolean vacio = lista.isEmpty();

                    binding.recyclerClubes.setVisibility(
                            vacio ? View.GONE : View.VISIBLE
                    );

                    binding.textSinClubes.setVisibility(
                            vacio ? View.VISIBLE : View.GONE
                    );
                }
        );

        // Detectar cambios en el buscador
        binding.editBuscarClubes.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        viewModel.buscarClubes(s.toString());
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                }
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
