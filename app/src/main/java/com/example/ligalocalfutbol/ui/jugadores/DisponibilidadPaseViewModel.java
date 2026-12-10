
package com.example.ligalocalfutbol.ui.jugadores;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DisponibilidadPaseViewModel extends AndroidViewModel {

    // Indica si el Presidente puede modificar el pase
    private final MutableLiveData<Boolean> puedeModificar =
            new MutableLiveData<>(false);

    // Estado de la actualización
    private final MutableLiveData<Boolean> guardando =
            new MutableLiveData<>(false);

    // Resultado de actualización exitosa
    private final MutableLiveData<Boolean> actualizado =
            new MutableLiveData<>();

    // Mensajes de error
    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    public DisponibilidadPaseViewModel(
            @NonNull Application application) {

        super(application);
    }

    // GETTERS DE LIVEDATA

    public LiveData<Boolean> getPuedeModificar() {
        return puedeModificar;
    }

    public LiveData<Boolean> getGuardando() {
        return guardando;
    }

    public LiveData<Boolean> getActualizado() {
        return actualizado;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void limpiarActualizado() {
        actualizado.setValue(null);
    }

    public void limpiarError() {
        error.setValue(null);
    }

    // OBTENER TOKEN DEL USUARIO AUTENTICADO

    private String obtenerToken() {

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.trim().isEmpty()) {
            return null;
        }

        token = token.trim();

        return token.regionMatches(
                true, 0, "Bearer ", 0, 7
        ) ? token : "Bearer " + token;
    }

    // 1. VERIFICAR SI PUEDE MODIFICAR EL PASE

    public void verificarPermiso(int idJugador) {

        // Ocultar acción hasta confirmar autorización
        puedeModificar.setValue(false);
        error.setValue(null);

        if (idJugador <= 0) {
            return;
        }

        String token = obtenerToken();

        if (token == null) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        ApiClient.getApiClientInterface()
                .puedeModificarDispPase(token, idJugador)
                .enqueue(new Callback<Boolean>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Boolean> call,
                            @NonNull Response<Boolean> response) {

                        if (response.isSuccessful()) {

                            puedeModificar.setValue(
                                    Boolean.TRUE.equals(response.body())
                            );

                        } else {

                            puedeModificar.setValue(false);

                            if (response.code() == 401) {

                                error.setValue(
                                        "La sesión no es válida o venció."
                                );

                            } else if (response.code() != 403) {

                                error.setValue(
                                        "No se pudo verificar el permiso. HTTP: "
                                                + response.code()
                                );
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Boolean> call,
                            @NonNull Throwable t) {

                        puedeModificar.setValue(false);

                        error.setValue(
                                "No se pudo verificar el permiso: "
                                        + t.getMessage()
                        );
                    }
                });
    }

    // 2. ACTUALIZAR DISPONIBILIDAD DE PASE
    public void actualizarDisponibilidad(
            int idJugador,
            String disponibilidad) {

        // Verificar autorización y evitar solicitudes duplicadas
        if (!Boolean.TRUE.equals(puedeModificar.getValue())
                || Boolean.TRUE.equals(guardando.getValue())) {
            return;
        }

        if (idJugador <= 0) {
            error.setValue("El jugador seleccionado no es válido.");
            return;
        }

        // Validar los valores permitidos
        if (!"Sí".equals(disponibilidad)
                && !"No".equals(disponibilidad)) {

            error.setValue(
                    "La disponibilidad debe ser Sí o No."
            );
            return;
        }

        String token = obtenerToken();

        if (token == null) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        guardando.setValue(true);
        error.setValue(null);
        actualizado.setValue(null);

        // Construir únicamente el dato requerido por la API

        // Convertir "Sí" o "No" a boolean
        boolean disponible = "Sí".equals(disponibilidad);

        // Construir el cuerpo de la petición
        Map<String, Boolean> datos = new HashMap<>();
        datos.put("dispPase", disponible);


        // Enviar actualización
        ApiClient.getApiClientInterface()
                .actualizarDispPase(
                        token,
                        idJugador,
                        datos
                )
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Void> call,
                            @NonNull Response<Void> response) {

                        guardando.setValue(false);

                        if (response.isSuccessful()) {

                            actualizado.setValue(true);

                        } else if (response.code() == 403) {

                            puedeModificar.setValue(false);

                            error.setValue(
                                    "No tenés permiso para modificar "
                                            + "la disponibilidad de este jugador."
                            );

                        } else if (response.code() == 401) {

                            puedeModificar.setValue(false);

                            error.setValue(
                                    "La sesión no es válida o venció."
                            );

                        } else {

                            error.setValue(
                                    "No se pudo actualizar la disponibilidad. HTTP: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Void> call,
                            @NonNull Throwable t) {

                        guardando.setValue(false);

                        error.setValue(
                                "No se pudo confirmar la actualización. "
                                        + "Revisá la disponibilidad actual "
                                        + "antes de volver a intentarlo."
                        );
                    }
                });
    }
}
