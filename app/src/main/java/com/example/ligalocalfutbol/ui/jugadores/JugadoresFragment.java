package com.example.ligalocalfutbol.ui.jugadores;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ligalocalfutbol.databinding.FragmentJugadoresBinding;
import com.example.ligalocalfutbol.databinding.FragmentJugadoresBinding;

public class JugadoresFragment extends Fragment {

    private FragmentJugadoresBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        JugadoresViewModel slideshowViewModel =
                new ViewModelProvider(this).get(JugadoresViewModel.class);

        binding = FragmentJugadoresBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textJugadores;
        slideshowViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}