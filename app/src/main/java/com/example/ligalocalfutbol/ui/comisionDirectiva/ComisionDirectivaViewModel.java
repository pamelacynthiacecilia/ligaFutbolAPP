package com.example.ligalocalfutbol.ui.comisionDirectiva;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class ComisionDirectivaViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public ComisionDirectivaViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Comisión Directiva");
    }

    public LiveData<String> getText() {
        return mText;
    }
}
