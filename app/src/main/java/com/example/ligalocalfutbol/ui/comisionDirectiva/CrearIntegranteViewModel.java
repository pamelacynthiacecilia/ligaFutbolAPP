
package com.example.ligalocalfutbol.ui.comisionDirectiva;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.ComisionDirectiva;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.ligalocalfutbol.modelo.CrearIntegranteRequest;


public class CrearIntegranteViewModel extends AndroidViewModel {

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> creado =
            new MutableLiveData<>(false);

    public CrearIntegranteViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getCreado() {
        return creado;
    }


    public void crearIntegrante(
            int idClub,
            String puesto,
            String nombre,
            String apellido,
            String telefono,
            String dni,
            String email,
            String password) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        error.setValue(null);
        creado.setValue(false);

        puesto = puesto.trim();
        nombre = nombre.trim();
        apellido = apellido.trim();
        telefono = telefono.trim();
        dni = dni.trim();

        // Validar datos del integrante
        if (idClub <= 0) {
            error.setValue("No se identificó el club.");
            return;
        }

        if (puesto.isEmpty() || nombre.isEmpty() || apellido.isEmpty()) {
            error.setValue(
                    "Puesto, nombre y apellido son obligatorios."
            );
            return;
        }

        // Determinar si necesitamos crear una cuenta
        boolean requiereCuenta =
                puesto.equalsIgnoreCase("Presidente") ||
                        puesto.equalsIgnoreCase("Secretario");

        String emailUsuario = null;
        String passwordUsuario = null;

        if (requiereCuenta) {

            if (email == null || email.trim().isEmpty() ||
                    password == null || password.isEmpty()) {

                error.setValue(
                        "El Presidente o Secretario requiere correo y contraseña."
                );
                return;
            }

            if (password.length() < 8) {
                error.setValue(
                        "La contraseña debe tener al menos 8 caracteres."
                );
                return;
            }

            emailUsuario = email.trim();
            passwordUsuario = password;
        }

        // Verificar sesión
        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        // Preparar el objeto que enviaremos a la API
        CrearIntegranteRequest solicitud = new CrearIntegranteRequest(
                puesto,
                nombre,
                apellido,
                telefono,
                dni,
                idClub,
                emailUsuario,
                passwordUsuario
        );

        cargando.setValue(true);

        // Ejecutar POST
        ApiClient.getApiClientInterface()
                .crearIntegrante("Bearer " + token, solicitud)
                .enqueue(new Callback<ComisionDirectiva>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<ComisionDirectiva> call,
                            @NonNull Response<ComisionDirectiva> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()) {

                            creado.setValue(true);

                        } else if (response.code() == 401) {

                            error.setValue("La sesión ha expirado.");

                        } else if (response.code() == 403) {

                            error.setValue(
                                    "No tenés permisos para crear integrantes."
                            );

                        } else if (response.code() == 409) {

                            error.setValue(
                                    "Ya existe el puesto en el club o el correo está registrado."
                            );

                        } else if (response.code() == 400) {

                            error.setValue(
                                    "Datos inválidos. Verificá la información ingresada."
                            );

                        } else {

                            error.setValue(
                                    "Error al crear integrante. HTTP "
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
}
