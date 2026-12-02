
package com.example.ligalocalfutbol.ui.clubes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Club;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalleClubViewModel extends AndroidViewModel {

    private final MutableLiveData<Club> club =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    public DetalleClubViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Club> getClub() {
        return club;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void obtenerClub(int id) {

        if (id <= 0) {
            error.setValue("Identificador de club inválido.");
            return;
        }

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        if (club.getValue() != null
                && club.getValue().getId() == id) {
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        club.setValue(null);
        error.setValue(null);
        cargando.setValue(true);

        ApiClient.getApiClientInterface()
                .obtenerClubPorId("Bearer " + token, id)
                .enqueue(new Callback<Club>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Club> call,
                            @NonNull Response<Club> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            club.setValue(response.body());

                        } else if (response.code() == 404) {

                            error.setValue("No se encontró el club.");

                        } else if (response.code() == 401) {

                            error.setValue(
                                    "La sesión no es válida o venció."
                            );

                        } else {

                            error.setValue(
                                    "Error al consultar el club: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Club> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);

                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }
}
