package com.example.ligalocalfutbol.ui.comisionDirectiva;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.ligalocalfutbol.R;

public class ComisionDirectivaFragment extends Fragment {

    private ComisionDirectivaViewModel mViewModel;

    public static ComisionDirectivaFragment newInstance() {
        return new ComisionDirectivaFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_comision_directiva, container, false);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(ComisionDirectivaViewModel.class);
        // TODO: Use the ViewModel
    }

}