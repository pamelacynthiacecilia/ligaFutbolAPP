package com.example.ligalocalfutbol.ui.clubes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ligalocalfutbol.databinding.FragmentClubesBinding;

public class ClubesFragment extends Fragment {

    private FragmentClubesBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        ClubesViewModel galleryViewModel =
                new ViewModelProvider(this).get(ClubesViewModel.class);

        binding = FragmentClubesBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textClubes;
        galleryViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}