package com.example.ligalocalfutbol.ui.jugadores;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class JugadoresViewModel extends AndroidViewModel {

    // Datos de los jugadores
    private final MutableLiveData<List<Jugador>> jugadores =
            new MutableLiveData<>();

    // Estado de carga
    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    // Mensajes de error
    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    public JugadoresViewModel(@NonNull Application application) {
        super(application);
    }

    // LiveData que observará el Fragment
    public LiveData<List<Jugador>> getJugadores() {
        return jugadores;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getError() {
        return error;
    }

    // Consultar jugadores de un club o de toda la liga
    public void cargarJugadores(int idClub) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        error.setValue(null);

        if (token == null || token.isEmpty()) {
            jugadores.setValue(new ArrayList<>());
            error.setValue("No hay una sesión activa.");
            return;
        }

        cargando.setValue(true);

        String autorizacion = "Bearer " + token;

        Call<List<Jugador>> consultaJugadores;

        // Si tenemos un club, consultar sus jugadores.
        // Si no, consultar todos los jugadores.
        if (idClub > 0) {

            consultaJugadores = ApiClient.getApiClientInterface()
                    .obtenerJugadoresPorClub(autorizacion, idClub);

        } else {

            consultaJugadores = ApiClient.getApiClientInterface()
                    .obtenerTodosJugadores(autorizacion);
        }

        consultaJugadores.enqueue(new Callback<List<Jugador>>() {

            @Override
            public void onResponse(
                    @NonNull Call<List<Jugador>> call,
                    @NonNull Response<List<Jugador>> response) {

                cargando.setValue(false);

                if (response.isSuccessful()) {

                    List<Jugador> resultado = response.body();

                    jugadores.setValue(
                            resultado != null
                                    ? resultado
                                    : new ArrayList<>()
                    );

                } else {

                    jugadores.setValue(new ArrayList<>());

                    if (response.code() == 401) {

                        error.setValue(
                                "La sesión no es válida o ha expirado."
                        );

                    } else if (response.code() == 403) {

                        error.setValue(
                                "No tenés permisos para consultar jugadores."
                        );

                    } else {

                        error.setValue(
                                "Error al consultar jugadores. Código HTTP: "
                                        + response.code()
                        );
                    }
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<List<Jugador>> call,
                    @NonNull Throwable t) {

                cargando.setValue(false);
                jugadores.setValue(new ArrayList<>());

                error.setValue(
                        "Error de conexión: " + t.getMessage()
                );
            }
        });
    }
}
