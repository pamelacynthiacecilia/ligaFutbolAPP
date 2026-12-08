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

public class DetalleCategoriaViewModel extends AndroidViewModel {

    private final MutableLiveData<Categoria> categoria =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> guardando =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> eliminando =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> actualizada =
            new MutableLiveData<>(false);

    private final MutableLiveData<Boolean> eliminada =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    public DetalleCategoriaViewModel(@NonNull Application application) {
        super(application);
    }

    // GETTERS

    public LiveData<Categoria> getCategoria() {
        return categoria;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<Boolean> getGuardando() {
        return guardando;
    }

    public LiveData<Boolean> getEliminando() {
        return eliminando;
    }

    public LiveData<Boolean> getActualizada() {
        return actualizada;
    }

    public LiveData<Boolean> getEliminada() {
        return eliminada;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void confirmarActualizacion() {
        actualizada.setValue(false);
    }

    public void confirmarEliminacion() {
        eliminada.setValue(false);
    }

    // Evitar solicitudes simultáneas
    private boolean operacionEnCurso() {
        return Boolean.TRUE.equals(cargando.getValue())
                || Boolean.TRUE.equals(guardando.getValue())
                || Boolean.TRUE.equals(eliminando.getValue());
    }

    private String obtenerToken() {

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.trim().isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return null;
        }

        return "Bearer " + token;
    }

    // CONSULTAR CATEGORÍA POR ID
    public void cargarCategoria(int idCategoria) {

        if (operacionEnCurso()) return;

        String token = obtenerToken();
        if (token == null) return;

        cargando.setValue(true);
        error.setValue(null);

        ApiClient.getApiClientInterface()
                .obtenerCategoriaPorId(token, idCategoria)
                .enqueue(new Callback<Categoria>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Categoria> call,
                            @NonNull Response<Categoria> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            categoria.setValue(response.body());

                        } else if (response.code() == 404) {

                            error.setValue("La categoría no existe.");

                        } else {

                            error.setValue(
                                    mensajeError(response.code())
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Categoria> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);
                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }

    // ACTUALIZAR CATEGORÍA
    public void actualizarCategoria(
            int idCategoria,
            String nombre,
            int edadMin,
            int edadMax) {

        if (operacionEnCurso()) return;

        String nombreLimpio =
                nombre == null ? "" : nombre.trim();

        if (nombreLimpio.isEmpty()) {
            error.setValue("El nombre es obligatorio.");
            return;
        }

        if (nombreLimpio.length() > 50) {
            error.setValue(
                    "El nombre no puede superar los 50 caracteres."
            );
            return;
        }

        if (edadMin < 0 || edadMax < 0
                || edadMin > 120 || edadMax > 120) {

            error.setValue("Las edades deben estar entre 0 y 120.");
            return;
        }

        if (edadMin > edadMax) {
            error.setValue(
                    "La edad mínima no puede superar la máxima."
            );
            return;
        }

        String token = obtenerToken();
        if (token == null) return;

        // Utilizamos el mismo modelo Categoria
        Categoria categoriaActualizada = new Categoria(
                nombreLimpio,
                edadMin,
                edadMax
        );

        error.setValue(null);
        actualizada.setValue(false);
        guardando.setValue(true);

        ApiClient.getApiClientInterface()
                .actualizarCategoria(
                        token,
                        idCategoria,
                        categoriaActualizada
                )
                .enqueue(new Callback<Categoria>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Categoria> call,
                            @NonNull Response<Categoria> response) {

                        guardando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            categoria.setValue(response.body());
                            actualizada.setValue(true);

                        } else if (response.code() == 409) {

                            error.setValue(
                                    "Ya existe otra categoría con ese nombre."
                            );

                        } else if (response.code() == 404) {

                            error.setValue("La categoría no existe.");

                        } else {

                            error.setValue(
                                    mensajeError(response.code())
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

    // ELIMINAR CATEGORÍA
    public void eliminarCategoria(int idCategoria) {

        if (operacionEnCurso()) return;

        String token = obtenerToken();
        if (token == null) return;

        error.setValue(null);
        eliminada.setValue(false);
        eliminando.setValue(true);

        ApiClient.getApiClientInterface()
                .eliminarCategoria(token, idCategoria)
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Void> call,
                            @NonNull Response<Void> response) {

                        eliminando.setValue(false);

                        if (response.isSuccessful()) {

                            eliminada.setValue(true);

                        } else if (response.code() == 409) {

                            error.setValue(
                                    "No se puede eliminar la categoría "
                                            + "porque tiene jugadores asociados."
                            );

                        } else if (response.code() == 404) {

                            error.setValue("La categoría no existe.");

                        } else {

                            error.setValue(
                                    mensajeError(response.code())
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Void> call,
                            @NonNull Throwable t) {

                        eliminando.setValue(false);
                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }

    private String mensajeError(int codigo) {

        if (codigo == 401) {
            return "La sesión no es válida o ha expirado.";
        }

        if (codigo == 403) {
            return "No tenés permisos para realizar esta operación.";
        }

        if (codigo == 400) {
            return "Los datos ingresados no son válidos.";
        }

        return "Error en la operación. HTTP " + codigo;
    }
}
