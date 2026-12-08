
package com.example.ligalocalfutbol.ui.comisionDirectiva;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.ComisionDirectiva;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ComisionDirectivaViewModel extends AndroidViewModel {

    // Datos de los integrantes
    private final MutableLiveData<List<ComisionDirectiva>> integrantes =
            new MutableLiveData<>();

    // Estado de carga
    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    // Mensajes de error
    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    public ComisionDirectivaViewModel(@NonNull Application application) {
        super(application);
    }

    // LiveData que observará el Fragment
    public LiveData<List<ComisionDirectiva>> getIntegrantes() {
        return integrantes;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getError() {
        return error;
    }

    // Consultar integrantes de comisión directiva
    public void cargarComision(int idClub) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        error.setValue(null);

        if (token == null || token.isEmpty()) {
            integrantes.setValue(new ArrayList<>());
            error.setValue("No hay una sesión activa.");
            return;
        }

        cargando.setValue(true);

        String autorizacion = "Bearer " + token;

        Call<List<ComisionDirectiva>> consultaIntegrantes;

        // Si tenemos un club, consultamos sus integrantes.
        // Si no, consultamos todas las comisiones.
        if (idClub > 0) {

            consultaIntegrantes = ApiClient.getApiClientInterface()
                    .obtenerComisionPorClub(autorizacion, idClub);

        } else {

            consultaIntegrantes = ApiClient.getApiClientInterface()
                    .obtenerTodasComisiones(autorizacion);
        }

        consultaIntegrantes.enqueue(new Callback<List<ComisionDirectiva>>() {

            @Override
            public void onResponse(
                    @NonNull Call<List<ComisionDirectiva>> call,
                    @NonNull Response<List<ComisionDirectiva>> response) {

                cargando.setValue(false);

                if (response.isSuccessful()) {

                    List<ComisionDirectiva> resultado = response.body();

                    integrantes.setValue(
                            resultado != null
                                    ? resultado
                                    : new ArrayList<>()
                    );

                } else {

                    integrantes.setValue(new ArrayList<>());

                    if (response.code() == 401) {

                        error.setValue(
                                "La sesión no es válida o ha expirado."
                        );

                    } else if (response.code() == 403) {

                        error.setValue(
                                "No tenés permisos para consultar la comisión directiva."
                        );

                    } else {

                        error.setValue(
                                "Error al consultar integrantes. Código HTTP: "
                                        + response.code()
                        );
                    }
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<List<ComisionDirectiva>> call,
                    @NonNull Throwable t) {

                cargando.setValue(false);
                integrantes.setValue(new ArrayList<>());

                error.setValue(
                        "Error de conexión: " + t.getMessage()
                );
            }
        });
    }
}
