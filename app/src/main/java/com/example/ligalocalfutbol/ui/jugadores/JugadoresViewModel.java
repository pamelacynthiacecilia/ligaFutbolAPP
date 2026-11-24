package com.example.ligalocalfutbol.ui.jugadores;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class JugadoresViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public JugadoresViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is slideshow fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}