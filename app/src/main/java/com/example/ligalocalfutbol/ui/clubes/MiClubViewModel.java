package com.example.ligalocalfutbol.ui.clubes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.MiClubResponse;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MiClubViewModel extends AndroidViewModel {

    private final MutableLiveData<Integer> idClub =
            new MutableLiveData<>();

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    public MiClubViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Integer> getIdClub() {
        return idClub;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void limpiarIdClub() {
        idClub.setValue(null);
    }

    public void limpiarError() {
        error.setValue(null);
    }

    public void cargarMiClub() {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        idClub.setValue(null);
        error.setValue(null);

        String token = SessionManager.leerToken(
                getApplication()
        );

        if (token == null || token.isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        cargando.setValue(true);

        ApiClient.getApiClientInterface()
                .obtenerMiClub("Bearer " + token)
                .enqueue(new Callback<MiClubResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<MiClubResponse> call,
                            @NonNull Response<MiClubResponse> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getIdClub() > 0) {

                            idClub.setValue(
                                    response.body().getIdClub()
                            );

                        } else if (response.code() == 404) {

                            error.setValue(
                                    "No tenés un club asociado."
                            );

                        } else {

                            error.setValue(
                                    "No se pudo obtener tu club. HTTP: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<MiClubResponse> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);
                        error.setValue(
                                "Error de conexión al consultar tu club."
                        );
                    }
                });
    }
}