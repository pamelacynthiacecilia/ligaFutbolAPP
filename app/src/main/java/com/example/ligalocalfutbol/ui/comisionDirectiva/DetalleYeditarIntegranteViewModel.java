package com.example.ligalocalfutbol.ui.comisionDirectiva;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.ComisionDirectiva;
import com.example.ligalocalfutbol.modelo.ActualizarIntegranteRequest;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;
import com.example.ligalocalfutbol.modelo.CambiarEstadoUsuarioRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalleYeditarIntegranteViewModel extends AndroidViewModel {

    // Datos que observan los Fragments
    private final MutableLiveData<ComisionDirectiva> integrante =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> guardando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> actualizado =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> cambiandoEstado =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> estadoCambiado =
            new MutableLiveData<>(false);


    public DetalleYeditarIntegranteViewModel(
            @NonNull Application application) {
        super(application);
    }

    // Getters para los Observers
    public LiveData<ComisionDirectiva> getIntegrante() {
        return integrante;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<Boolean> getGuardando() {
        return guardando;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getActualizado() {
        return actualizado;
    }

    // Indica si el PATCH terminó correctamente
    public LiveData<Boolean> getEstadoCambiado() {
        return estadoCambiado;
    }

    // Indica si el PATCH se está ejecutando
    public LiveData<Boolean> getCambiandoEstado() {
        return cambiandoEstado;
    }

    // GET: Obtener los datos actuales del integrante
    public void cargarIntegrante(int id) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        if (id <= 0 || token == null || token.isEmpty()) {
            error.setValue("No se pudo consultar el integrante.");
            return;
        }

        cargando.setValue(true);
        error.setValue(null);

        ApiClient.getApiClientInterface()
                .obtenerIntegrantePorId("Bearer " + token, id)
                .enqueue(new Callback<ComisionDirectiva>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<ComisionDirectiva> call,
                            @NonNull Response<ComisionDirectiva> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            integrante.setValue(response.body());

                        } else {
                            error.setValue(
                                    "No se pudo obtener el integrante. HTTP "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<ComisionDirectiva> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);
                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }


    // PUT: Actualizar los datos del integrante
    public void actualizarIntegrante(
            int id,
            String nombre,
            String apellido,
            String dni,
            String telefono,
            String email) {

        if (Boolean.TRUE.equals(guardando.getValue())) {
            return;
        }

        error.setValue(null);

        ComisionDirectiva actual = integrante.getValue();

        if (actual == null) {
            error.setValue("Primero debemos cargar el integrante.");
            return;
        }

        nombre = nombre.trim();
        apellido = apellido.trim();

        if (nombre.isEmpty() || apellido.isEmpty()) {
            error.setValue("Nombre y apellido son obligatorios.");
            return;
        }

        // Solo enviamos email cuando tiene un usuario asociado
        String emailUsuario = null;

        if (actual.getIdUsuario() != null) {

            if (email == null || email.trim().isEmpty()) {
                error.setValue("El correo electrónico es obligatorio.");
                return;
            }

            emailUsuario = email.trim();
        }

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        // Conservamos el puesto y el club originales
        ActualizarIntegranteRequest solicitud =
                new ActualizarIntegranteRequest(
                        actual.getPuesto(),
                        nombre,
                        apellido,
                        telefono != null ? telefono.trim() : "",
                        dni != null ? dni.trim() : "",
                        actual.getIdClub(),
                        emailUsuario
                );

        guardando.setValue(true);
        actualizado.setValue(false);

        ApiClient.getApiClientInterface()
                .actualizarIntegrante("Bearer " + token, id, solicitud)
                .enqueue(new Callback<ComisionDirectiva>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<ComisionDirectiva> call,
                            @NonNull Response<ComisionDirectiva> response) {

                        guardando.setValue(false);

                        if (response.isSuccessful()) {
                            actualizado.setValue(true);
                        } else {
                            error.setValue(
                                    "No se pudo actualizar el integrante. HTTP "
                                            + response.code()
                            );
                        }
                    }


                    @Override
                    public void onFailure(
                            @NonNull Call<ComisionDirectiva> call,
                            @NonNull Throwable t) {

                        guardando.setValue(false);
                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }


    public void cambiarEstado(int idIntegrante, boolean activo) {

        // Evitar solicitudes simultáneas
        if (Boolean.TRUE.equals(cambiandoEstado.getValue())
                || Boolean.TRUE.equals(guardando.getValue())
                || Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        ComisionDirectiva actual = integrante.getValue();

        // Validar que exista un usuario asociado
        if (actual == null || actual.getIdUsuario() == null) {
            error.setValue(
                    "Este integrante no tiene una cuenta de usuario asociada."
            );
            return;
        }

        // Verificar que conocemos el estado actual
        if (actual.getActivo() == null) {
            error.setValue(
                    "No se pudo determinar el estado actual de la cuenta."
            );
            return;
        }

        // Recuperar el token del Administrador
        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.trim().isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        // Construir el cuerpo de la solicitud PATCH
        CambiarEstadoUsuarioRequest solicitud =
                new CambiarEstadoUsuarioRequest(activo);

        error.setValue(null);


        estadoCambiado.setValue(false);
        cambiandoEstado.setValue(true);

        ApiClient.getApiClientInterface()
                .cambiarEstadoIntegrante(
                        "Bearer " + token,
                        idIntegrante,
                        solicitud
                )
                .enqueue(new Callback<ComisionDirectiva>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<ComisionDirectiva> call,
                            @NonNull Response<ComisionDirectiva> response) {

                        cambiandoEstado.setValue(false);

                        if (response.isSuccessful()) {

                            // Volvemos a consultar el integrante para
                            // obtener su estado actualizado desde la API.
                            estadoCambiado.setValue(true);

                        } else if (response.code() == 401) {

                            error.setValue(
                                    "La sesión no es válida o ha expirado."
                            );

                        } else if (response.code() == 403) {

                            error.setValue(
                                    "No tenés permisos para cambiar el estado."
                            );

                        } else {
                            error.setValue(
                                    "No se pudo cambiar el estado. HTTP "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<ComisionDirectiva> call,
                            @NonNull Throwable t) {

                        cambiandoEstado.setValue(false);

                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }


    public void confirmarActualizacion() {
        actualizado.setValue(false);
    }

    public void confirmarCambioEstado() {
        estadoCambiado.setValue(false);
    }
}

