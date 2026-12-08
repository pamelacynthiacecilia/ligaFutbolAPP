package com.example.ligalocalfutbol.ui.categorias;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Categoria;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CrearCategoriaViewModel extends AndroidViewModel {

    private final MutableLiveData<Boolean> guardando =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> creada =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    public CrearCategoriaViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getGuardando() {
        return guardando;
    }

    public LiveData<Boolean> getCreada() {
        return creada;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void confirmarCreacion() {
        creada.setValue(false);
    }

    public void crearCategoria(
            String nombre,
            int edadMin,
            int edadMax) {

        if (Boolean.TRUE.equals(guardando.getValue())) {
            return;
        }

        String nombreLimpio =
                nombre == null ? "" : nombre.trim();

        // Validaciones
        if (nombreLimpio.isEmpty()) {
            error.setValue("El nombre de la categoría es obligatorio.");
            return;
        }

        if (nombreLimpio.length() > 50) {
            error.setValue("El nombre no puede superar los 50 caracteres.");
            return;
        }

        if (edadMin < 0 || edadMax < 0
                || edadMin > 120 || edadMax > 120) {
            error.setValue("Las edades deben estar entre 0 y 120.");
            return;
        }

        if (edadMin > edadMax) {
            error.setValue(
                    "La edad mínima no puede superar la edad máxima."
            );
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.trim().isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        Categoria categoria = new Categoria(nombreLimpio, edadMin, edadMax);

        error.setValue(null);
        creada.setValue(false);
        guardando.setValue(true);

        ApiClient.getApiClientInterface()
                .crearCategoria("Bearer " + token, categoria)
                .enqueue(new Callback<Categoria>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Categoria> call,
                            @NonNull Response<Categoria> response) {

                        guardando.setValue(false);

                        if (response.isSuccessful()) {

                            creada.setValue(true);

                        } else if (response.code() == 400) {

                            error.setValue(
                                    "Los datos ingresados no son válidos."
                            );

                        } else if (response.code() == 409) {

                            error.setValue(
                                    "Ya existe una categoría con ese nombre."
                            );

                        } else if (response.code() == 401) {

                            error.setValue(
                                    "La sesión no es válida o ha expirado."
                            );

                        } else if (response.code() == 403) {

                            error.setValue(
                                    "No tenés permisos para crear categorías."
                            );

                        } else {

                            error.setValue(
                                    "No se pudo crear la categoría. HTTP "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Categoria> call,
                            @NonNull Throwable t) {

                        guardando.setValue(false);

                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }
}
