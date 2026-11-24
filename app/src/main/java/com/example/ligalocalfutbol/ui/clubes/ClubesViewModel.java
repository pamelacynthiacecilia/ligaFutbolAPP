package com.example.ligalocalfutbol.ui.clubes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class ClubesViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public ClubesViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is gallery fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}