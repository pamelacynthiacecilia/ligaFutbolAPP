
package com.example.ligalocalfutbol.ui.clubes;

import android.app.Application;
import android.net.Uri;
import android.webkit.MimeTypeMap;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Club;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CrearClubViewModel extends AndroidViewModel {

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> resultadoError =
            new MutableLiveData<>();

    private final MutableLiveData<String> resultadoFinal =
            new MutableLiveData<>();

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public CrearClubViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getResultadoError() {
        return resultadoError;
    }

    public LiveData<String> getResultadoFinal() {
        return resultadoFinal;
    }

    public void limpiarResultadoFinal() {
        resultadoFinal.setValue(null);
    }

    public void crearClub(
            String nombre,
            String barrio,
            String localidad,
            String fechaFundacion,
            boolean estado,
            Uri escudoUri) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        if (nombre == null || nombre.trim().isEmpty()
                || barrio == null || barrio.trim().isEmpty()
                || localidad == null || localidad.trim().isEmpty()
                || fechaFundacion == null
                || fechaFundacion.trim().isEmpty()) {

            resultadoError.setValue(
                    "Completá todos los campos del club."
            );
            return;
        }

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.isEmpty()) {
            resultadoError.setValue(
                    "No hay una sesión activa."
            );
            return;
        }

        Club nuevoClub = new Club(
                nombre.trim(),
                barrio.trim(),
                localidad.trim(),
                fechaFundacion.trim(),
                estado
        );

        resultadoError.setValue(null);
        resultadoFinal.setValue(null);
        cargando.setValue(true);

        String autorizacion = "Bearer " + token;

        // Primera operación: registrar el club
        ApiClient.getApiClientInterface()
                .crearClub(autorizacion, nuevoClub)
                .enqueue(new Callback<Club>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Club> call,
                            @NonNull Response<Club> response) {

                        if (response.isSuccessful()) {

                            Club clubCreado = response.body();

                            if (clubCreado == null
                                    || clubCreado.getId() <= 0) {

                                cargando.setValue(false);
                                resultadoFinal.setValue(
                                        "La API confirmó la creación, "
                                                + "pero no devolvió un ID válido. "
                                                + "Revisá el listado antes de "
                                                + "intentar nuevamente."
                                );
                                return;
                            }

                            int idClub = clubCreado.getId();

                            if (escudoUri == null) {

                                cargando.setValue(false);
                                resultadoFinal.setValue(
                                        "Club creado correctamente. "
                                                + "ID: " + idClub
                                );

                            } else {

                                // Segunda operación: subir el escudo
                                subirEscudo(
                                        idClub,
                                        autorizacion,
                                        escudoUri
                                );
                            }

                        } else if (response.code() == 401) {

                            cargando.setValue(false);
                            resultadoError.setValue(
                                    "La sesión no es válida o venció."
                            );

                        } else if (response.code() == 403) {

                            cargando.setValue(false);
                            resultadoError.setValue(
                                    "No tenés permisos para crear clubes."
                            );

                        } else {

                            cargando.setValue(false);
                            resultadoError.setValue(
                                    "No se pudo crear el club. HTTP: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Club> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);

                        resultadoError.setValue(
                                "No se pudo confirmar la creación: "
                                        + t.getMessage()
                                        + ". Revisá el listado antes "
                                        + "de reintentar."
                        );
                    }
                });
    }

    private void subirEscudo(
            int idClub,
            String token,
            Uri imagenUri) {

        // Procesa el archivo fuera del hilo de la IU
        executor.execute(() -> {

            try {
                String mime = getApplication()
                        .getContentResolver()
                        .getType(imagenUri);

                if (mime == null || !mime.startsWith("image/")) {
                    throw new IOException(
                            "El archivo seleccionado no es una imagen válida."
                    );
                }

                String extension = MimeTypeMap.getSingleton()
                        .getExtensionFromMimeType(mime);

                if (extension == null) {
                    extension = "jpg";
                }

                File imagenFile = File.createTempFile(
                        "escudo_",
                        "." + extension,
                        getApplication().getCacheDir()
                );

                try (InputStream entrada = getApplication()
                        .getContentResolver()
                        .openInputStream(imagenUri);

                     FileOutputStream salida =
                             new FileOutputStream(imagenFile)) {

                    if (entrada == null) {
                        throw new IOException(
                                "No se pudo leer la imagen."
                        );
                    }

                    byte[] buffer = new byte[8192];
                    int bytesLeidos;

                    while ((bytesLeidos = entrada.read(buffer)) != -1) {
                        salida.write(buffer, 0, bytesLeidos);
                    }
                }

                RequestBody imagenBody = RequestBody.create(
                        MediaType.parse(mime),
                        imagenFile
                );

                MultipartBody.Part archivo =
                        MultipartBody.Part.createFormData(
                                "Archivo",
                                imagenFile.getName(),
                                imagenBody
                        );

                ApiClient.getApiClientInterface()
                        .subirEscudoClub(token, idClub, archivo)
                        .enqueue(new Callback<Void>() {

                            @Override
                            public void onResponse(
                                    @NonNull Call<Void> call,
                                    @NonNull Response<Void> response) {

                                imagenFile.delete();
                                cargando.setValue(false);

                                if (response.isSuccessful()) {
                                    resultadoFinal.setValue(
                                            "Club y escudo guardados "
                                                    + "correctamente. ID: "
                                                    + idClub
                                    );
                                } else {
                                    resultadoFinal.setValue(
                                            "El club fue creado con ID "
                                                    + idClub
                                                    + ", pero no se pudo subir "
                                                    + "el escudo. HTTP: "
                                                    + response.code()
                                    );
                                }
                            }

                            @Override
                            public void onFailure(
                                    @NonNull Call<Void> call,
                                    @NonNull Throwable t) {

                                imagenFile.delete();
                                cargando.setValue(false);

                                resultadoFinal.setValue(
                                        "El club fue creado con ID "
                                                + idClub
                                                + ", pero falló la carga "
                                                + "del escudo: "
                                                + t.getMessage()
                                );
                            }
                        });

            } catch (IOException e) {

                cargando.postValue(false);

                resultadoFinal.postValue(
                        "El club fue creado con ID "
                                + idClub
                                + ", pero no se pudo procesar "
                                + "el escudo: " + e.getMessage()
                );
            }
        });
    }

    @Override
    protected void onCleared() {
        executor.shutdown();
        super.onCleared();
    }
}
