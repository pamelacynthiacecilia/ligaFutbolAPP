
package com.example.ligalocalfutbol.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.ligalocalfutbol.R;
import com.example.ligalocalfutbol.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(
                inflater, container, false);

        binding.btnClubes.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.nav_clubes));

        binding.btnJugadores.setOnClickListener(v ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.nav_jugadores));

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
