
package com.example.ligalocalfutbol.ui.login;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.LoginView;
import com.example.ligalocalfutbol.modelo.LoginResponse;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginViewModel extends AndroidViewModel {

    private final MutableLiveData<LoginResponse> resultadoExito =
            new MutableLiveData<>();

    private final MutableLiveData<String> resultadoError =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    public LoginViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<LoginResponse> getResultadoExito() {
        return resultadoExito;
    }

    public LiveData<String> getResultadoError() {
        return resultadoError;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public void iniciarSesion(String email, String password) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        if (email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {

            resultadoError.setValue(
                    "Ingresá tu correo y contraseña."
            );
            return;
        }

        resultadoError.setValue(null);
        cargando.setValue(true);

        LoginView credenciales = new LoginView(
                email.trim(),
                password
        );

        ApiClient.getApiClientInterface()
                .login(credenciales)
                .enqueue(new Callback<LoginResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<LoginResponse> call,
                            @NonNull Response<LoginResponse> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getToken() != null
                                && !response.body().getToken().isEmpty()) {

                            LoginResponse usuario = response.body();

                            SessionManager.guardarToken(
                                    getApplication(),
                                    usuario.getToken()
                            );

                            SessionManager.guardarEmail(
                                    getApplication(),
                                    usuario.getEmail()
                            );

                            SessionManager.guardarRol(
                                    getApplication(),
                                    usuario.getRol()
                            );

                            SessionManager.guardarDatosPerfil(
                                    getApplication(),
                                    usuario.getNombre(),
                                    usuario.getApellido()
                            );

                            resultadoExito.setValue(usuario);

                        } else if (response.code() == 401) {

                            resultadoError.setValue(
                                    "Correo o contraseña incorrectos."
                            );

                        } else {

                            resultadoError.setValue(
                                    "No se pudo iniciar sesión. Código HTTP: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<LoginResponse> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);

                        resultadoError.setValue(
                                "No se pudo conectar con el servidor: "
                                        + t.getMessage()
                        );
                    }
                });
    }

    public void limpiarResultado() {
        resultadoExito.setValue(null);
        resultadoError.setValue(null);
    }
}
