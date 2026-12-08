package com.example.ligalocalfutbol.ui.categorias;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Categoria;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoriasViewModel extends AndroidViewModel {

    private final MutableLiveData<List<Categoria>> categorias =
            new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    public CategoriasViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Categoria>> getCategorias() {
        return categorias;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void cargarCategorias() {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.trim().isEmpty()) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        cargando.setValue(true);
        error.setValue(null);

        ApiClient.getApiClientInterface()
                .obtenerCategorias("Bearer " + token)
                .enqueue(new Callback<List<Categoria>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<Categoria>> call,
                            @NonNull Response<List<Categoria>> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            categorias.setValue(response.body());

                        } else if (response.code() == 401) {

                            error.setValue(
                                    "La sesión ha expirado o no es válida."
                            );

                        } else if (response.code() == 403) {

                            error.setValue(
                                    "No tenés permisos para consultar las categorías."
                            );

                        } else {

                            error.setValue(
                                    "Error al obtener categorías. HTTP "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<Categoria>> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);

                        error.setValue(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }
}
