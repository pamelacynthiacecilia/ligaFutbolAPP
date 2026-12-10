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
import java.util.Collections;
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

    private final MutableLiveData<List<Jugador>> resultadoDni =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> buscandoDni =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> errorDni =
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

    public LiveData<List<Jugador>> getResultadoDni() {
        return resultadoDni;
    }

    public LiveData<Boolean> getBuscandoDni() {
        return buscandoDni;
    }

    public LiveData<String> getErrorDni() {
        return errorDni;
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


    public void buscarPorDni(String dni, String token) {

        resultadoDni.setValue(null);
        errorDni.setValue(null);

        dni = dni == null ? "" : dni.trim();

        if (dni.isEmpty() || !dni.matches("\\d+")) {
            errorDni.setValue("Ingresá un DNI válido.");
            return;
        }

        if (Boolean.TRUE.equals(buscandoDni.getValue())) {
            return;
        }

        if (token == null || token.trim().isEmpty()) {
            errorDni.setValue("No hay una sesión activa.");
            return;
        }

        token = token.trim();

        String autorizacion = token.regionMatches(
                true, 0, "Bearer ", 0, 7
        ) ? token : "Bearer " + token;

        buscandoDni.setValue(true);

        ApiClient.getApiClientInterface()
                .obtenerJugadoresPorDni(autorizacion, dni)
                .enqueue(new Callback<List<Jugador>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<Jugador>> call,
                            @NonNull Response<List<Jugador>> response) {

                        buscandoDni.setValue(false);

                        if (response.isSuccessful()) {

                            List<Jugador> jugadores = response.body();

                            resultadoDni.setValue(
                                    jugadores != null
                                            ? jugadores
                                            : Collections.emptyList()
                            );

                        } else if (response.code() == 401) {

                            errorDni.setValue("La sesión ha expirado.");

                        } else if (response.code() == 403) {

                            errorDni.setValue(
                                    "No tenés permiso para realizar esta búsqueda."
                            );

                        } else if (response.code() == 404) {

                            resultadoDni.setValue(Collections.emptyList());

                        } else {

                            errorDni.setValue(
                                    "No se pudo consultar el jugador. HTTP "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<Jugador>> call,
                            @NonNull Throwable t) {

                        buscandoDni.setValue(false);

                        errorDni.setValue(
                                "No se pudo conectar con la API: "
                                        + t.getMessage()
                        );
                    }
                });
    }

}
