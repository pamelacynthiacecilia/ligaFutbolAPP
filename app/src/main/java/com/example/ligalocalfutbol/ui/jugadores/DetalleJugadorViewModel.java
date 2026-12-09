
package com.example.ligalocalfutbol.ui.jugadores;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalleJugadorViewModel extends AndroidViewModel {

    private final MutableLiveData<Jugador> jugador =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    public DetalleJugadorViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Jugador> getJugador() {
        return jugador;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void cargarJugador(int idJugador) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        error.setValue(null);

        if (idJugador <= 0) {
            error.setValue("ID de jugador inválido.");
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        cargando.setValue(true);

        ApiClient.getApiClientInterface()
                .obtenerJugadorPorId("Bearer " + token, idJugador)
                .enqueue(new Callback<Jugador>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Jugador> call,
                            @NonNull Response<Jugador> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            jugador.setValue(response.body());

                        } else {
                            jugador.setValue(null);

                            if (response.code() == 404) {
                                error.setValue("El jugador no existe.");
                            } else if (response.code() == 401) {
                                error.setValue("La sesión ha expirado.");
                            } else if (response.code() == 403) {
                                error.setValue("No tenés permisos para consultar este jugador.");
                            } else {
                                error.setValue(
                                        "Error al consultar el jugador. HTTP: "
                                                + response.code()
                                );
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Jugador> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);
                        jugador.setValue(null);
                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }
}
