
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

public class EditarClubViewModel extends AndroidViewModel {

    private final MutableLiveData<Club> club =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    private final MutableLiveData<String> resultado =
            new MutableLiveData<>();

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public EditarClubViewModel(@NonNull Application application) {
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

    public LiveData<String> getResultado() {
        return resultado;
    }

    public void limpiarResultado() {
        resultado.setValue(null);
    }

    // Recuperar los datos del club seleccionado
    public void cargarClub(int idClub) {

        if (club.getValue() != null
                && club.getValue().getId() == idClub) {
            return;
        }

        String token = obtenerToken();

        if (token == null) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        cargando.setValue(true);
        error.setValue(null);

        ApiClient.getApiClientInterface()
                .obtenerClubPorId(token, idClub)
                .enqueue(new Callback<Club>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Club> call,
                            @NonNull Response<Club> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            club.setValue(response.body());

                        } else {
                            error.setValue(
                                    "No se pudo cargar el club. HTTP: "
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

    // Actualizar los datos del club
    public void actualizarClub(
            String nombre,
            String barrio,
            String localidad,
            String fechaFundacion,
            boolean estado,
            Uri nuevoEscudoUri) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        Club clubActual = club.getValue();

        if (clubActual == null) {
            error.setValue("No se cargaron los datos del club.");
            return;
        }

        if (nombre.trim().isEmpty()
                || barrio.trim().isEmpty()
                || localidad.trim().isEmpty()
                || fechaFundacion.trim().isEmpty()) {

            error.setValue("Completá todos los campos.");
            return;
        }

        String token = obtenerToken();

        if (token == null) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        Club clubActualizado = new Club(
                nombre.trim(),
                barrio.trim(),
                localidad.trim(),
                fechaFundacion.trim(),
                estado
        );

        // Conservamos la ruta del escudo existente.
        // Si se seleccionó otra imagen, se subirá
        // después de actualizar los datos.
        clubActualizado.setEscudo(clubActual.getEscudo());

        cargando.setValue(true);
        error.setValue(null);
        resultado.setValue(null);

        int idClub = clubActual.getId();

        ApiClient.getApiClientInterface()
                .actualizarClub(token, idClub, clubActualizado)
                .enqueue(new Callback<Club>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Club> call,
                            @NonNull Response<Club> response) {

                        if (response.isSuccessful()) {

                            if (nuevoEscudoUri != null) {
                                subirEscudo(
                                        idClub,
                                        token,
                                        nuevoEscudoUri
                                );
                            } else {
                                cargando.setValue(false);
                                resultado.setValue(
                                        "Club actualizado correctamente."
                                );
                            }

                        } else {
                            cargando.setValue(false);

                            if (response.code() == 403) {
                                error.setValue(
                                        "No tenés permisos para editar clubes."
                                );
                            } else if (response.code() == 401) {
                                error.setValue(
                                        "La sesión no es válida o venció."
                                );
                            } else {
                                error.setValue(
                                        "No se pudo actualizar el club. HTTP: "
                                                + response.code()
                                );
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Club> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);
                        error.setValue(
                                "No se pudo confirmar la actualización: "
                                        + t.getMessage()
                                        + ". Revisá el detalle antes de reintentar."
                        );
                    }
                });
    }

    // Subir un nuevo escudo después del PUT
    private void subirEscudo(
            int idClub,
            String token,
            Uri imagenUri) {

        executor.execute(() -> {

            File archivoTemporal = null;

            try {
                String mime = getApplication()
                        .getContentResolver()
                        .getType(imagenUri);

                if (mime == null || !mime.startsWith("image/")) {
                    throw new IOException(
                            "El archivo seleccionado no es una imagen."
                    );
                }

                String extension = MimeTypeMap.getSingleton()
                        .getExtensionFromMimeType(mime);

                if (extension == null) {
                    throw new IOException(
                            "No se reconoce el formato de la imagen."
                    );
                }

                archivoTemporal = File.createTempFile(
                        "escudo_",
                        "." + extension,
                        getApplication().getCacheDir()
                );

                try (InputStream entrada = getApplication()
                        .getContentResolver()
                        .openInputStream(imagenUri);

                     FileOutputStream salida =
                             new FileOutputStream(archivoTemporal)) {

                    if (entrada == null) {
                        throw new IOException(
                                "No se pudo leer la imagen."
                        );
                    }

                    byte[] buffer = new byte[8192];
                    int cantidad;

                    while ((cantidad = entrada.read(buffer)) != -1) {
                        salida.write(buffer, 0, cantidad);
                    }
                }

                RequestBody cuerpo = RequestBody.create(
                        MediaType.parse(mime),
                        archivoTemporal
                );

                MultipartBody.Part archivo =
                        MultipartBody.Part.createFormData(
                                "Archivo",
                                archivoTemporal.getName(),
                                cuerpo
                        );

                File archivoParaEliminar = archivoTemporal;

                ApiClient.getApiClientInterface()
                        .subirEscudoClub(token, idClub, archivo)
                        .enqueue(new Callback<Void>() {

                            @Override
                            public void onResponse(
                                    @NonNull Call<Void> call,
                                    @NonNull Response<Void> response) {

                                archivoParaEliminar.delete();
                                cargando.setValue(false);

                                if (response.isSuccessful()) {
                                    resultado.setValue(
                                            "Club y escudo actualizados correctamente."
                                    );
                                } else {
                                    resultado.setValue(
                                            "Los datos del club se actualizaron, "
                                                    + "pero falló la carga del escudo. HTTP: "
                                                    + response.code()
                                    );
                                }
                            }

                            @Override
                            public void onFailure(
                                    @NonNull Call<Void> call,
                                    @NonNull Throwable t) {

                                archivoParaEliminar.delete();
                                cargando.setValue(false);

                                resultado.setValue(
                                        "Los datos del club se actualizaron, "
                                                + "pero no se pudo confirmar la carga "
                                                + "del escudo: " + t.getMessage()
                                );
                            }
                        });

            } catch (IOException e) {

                if (archivoTemporal != null) {
                    archivoTemporal.delete();
                }

                cargando.postValue(false);
                resultado.postValue(
                        "Los datos del club se actualizaron, "
                                + "pero falló el procesamiento del escudo: "
                                + e.getMessage()
                );
            }
        });
    }

    private String obtenerToken() {

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.isEmpty()) {
            return null;
        }

        return "Bearer " + token;
    }

    @Override
    protected void onCleared() {
        executor.shutdown();
        super.onCleared();
    }
}
