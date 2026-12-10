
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


    // Estado de la operación de eliminación
    private final MutableLiveData<Boolean> eliminando =
            new MutableLiveData<>(false);

    // Resultado exitoso de la eliminación
    private final MutableLiveData<Boolean> eliminado =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> puedeConsultarJugadores =
            new MutableLiveData<>(false);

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


    public LiveData<Boolean> getEliminando() {
        return eliminando;
    }

    public LiveData<Boolean> getEliminado() {
        return eliminado;
    }

    public void limpiarEliminado() {
        eliminado.setValue(false);
    }


    public LiveData<Boolean> getPuedeConsultarJugadores() {
        return puedeConsultarJugadores;
    }


    public void obtenerClub(int id) {

        if (id <= 0) {
            error.setValue("Identificador de club inválido.");
            return;
        }

        // Evitar solicitudes simultáneas
        if (Boolean.TRUE.equals(cargando.getValue())) {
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


    public void eliminarClub(int idClub) {

        if (idClub <= 0) {
            error.setValue("Identificador de club inválido.");
            return;
        }

        if (Boolean.TRUE.equals(eliminando.getValue())
                || Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        error.setValue(null);
        eliminando.setValue(true);

        ApiClient.getApiClientInterface()
                .eliminarClub("Bearer " + token, idClub)
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Void> call,
                            @NonNull Response<Void> response) {

                        eliminando.setValue(false);

                        if (response.isSuccessful()) {

                            eliminado.setValue(true);

                        } else if (response.code() == 401) {

                            error.setValue(
                                    "La sesión no es válida o venció."
                            );

                        } else if (response.code() == 403) {

                            error.setValue(
                                    "No tenés permisos para eliminar clubes."
                            );

                        } else if (response.code() == 404) {

                            error.setValue(
                                    "El club ya no existe."
                            );

                        } else {

                            error.setValue(
                                    "No se pudo eliminar el club. HTTP: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Void> call,
                            @NonNull Throwable t) {

                        eliminando.setValue(false);

                        error.setValue(
                                "No se pudo confirmar la eliminación: "
                                        + t.getMessage()
                        );
                    }
                });
    }


    public void consultarAccesoJugadores(int idClub, String token) {
        // Mantener el botón oculto hasta verificar el permiso.
        puedeConsultarJugadores.setValue(false);

        if (idClub <= 0 || token == null || token.isEmpty()) {
            return;
        }

        ApiClient.getApiClientInterface()
                .puedeConsultarClub(token, idClub)
                .enqueue(new Callback<Boolean>() {

                    @Override
                    public void onResponse(
                            Call<Boolean> call,
                            Response<Boolean> response) {

                        boolean permitido =
                                response.isSuccessful()
                                        && Boolean.TRUE.equals(response.body());

                        puedeConsultarJugadores.setValue(permitido);
                    }

                    @Override
                    public void onFailure(
                            Call<Boolean> call,
                            Throwable t) {

                        puedeConsultarJugadores.setValue(false);
                    }
                });
    }


}
