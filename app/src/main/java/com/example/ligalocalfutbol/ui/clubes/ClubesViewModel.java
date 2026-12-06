
package com.example.ligalocalfutbol.ui.clubes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Club;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClubesViewModel extends AndroidViewModel {

    private final List<ClubItem> todosLosClubes =
            new ArrayList<>();

    private final MutableLiveData<List<ClubItem>> clubesVisibles =
            new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> resultadoError =
            new MutableLiveData<>();

    private String busquedaActual = "";
    private boolean datosCargados = false;

    public ClubesViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<ClubItem>> getClubesVisibles() {
        return clubesVisibles;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getResultadoError() {
        return resultadoError;
    }

    // Obtener clubes
    public void cargarClubes() {

        if (datosCargados ||
                Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        String token = SessionManager.leerToken(
                getApplication()
        );

        if (token == null || token.isEmpty()) {
            resultadoError.setValue(
                    "No hay una sesión activa. Iniciá sesión nuevamente."
            );
            return;
        }

        cargando.setValue(true);
        resultadoError.setValue(null);

        ApiClient.getApiClientInterface()
                .obtenerTodosClubes("Bearer " + token)
                .enqueue(new Callback<List<Club>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<Club>> call,
                            @NonNull Response<List<Club>> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            todosLosClubes.clear();

                            for (Club club : response.body()) {
                                todosLosClubes.add(
                                        new ClubItem(
                                                club.getId(),
                                                club.getNombre(),
                                                club.getEscudo()
                                        )
                                );
                            }

                            datosCargados = true;
                            buscarClubes(busquedaActual);

                        } else if (response.code() == 401) {

                            resultadoError.setValue(
                                    "La sesión venció o no es válida. " +
                                            "Cerrá sesión e ingresá nuevamente."
                            );

                        } else {

                            resultadoError.setValue(
                                    "Error al obtener clubes. Código HTTP: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<Club>> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);

                        resultadoError.setValue(
                                "No se pudo conectar con el servidor: "
                                        + t.getMessage()
                        );
                    }
                });
    }

    // Filtrar clubes por nombre
    public void buscarClubes(String texto) {

        busquedaActual = texto == null ? "" : texto;

        String busqueda = busquedaActual
                .trim()
                .toLowerCase(Locale.ROOT);

        List<ClubItem> resultado = new ArrayList<>();

        for (ClubItem club : todosLosClubes) {

            if (club.nombre != null &&
                    club.nombre.toLowerCase(Locale.ROOT)
                            .contains(busqueda)) {

                resultado.add(club);
            }
        }

        clubesVisibles.setValue(resultado);
    }

    //Refrescar clubes
    public void refrescarClubes() {
        datosCargados = false;
        cargarClubes();
    }
}
