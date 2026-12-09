
package com.example.ligalocalfutbol.ui.jugadores;

import android.app.Application;
import android.content.ContentResolver;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditarJugadorViewModel extends AndroidViewModel {

    private final MutableLiveData<Jugador> jugador =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    private final MutableLiveData<String> resultado =
            new MutableLiveData<>();

    private final ExecutorService executorImagen =
            Executors.newSingleThreadExecutor();

    public EditarJugadorViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Jugador> getJugador() {
        return jugador;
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

    // Obtener token de autenticación
    private String obtenerToken() {

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.trim().isEmpty()) {
            return null;
        }

        token = token.trim();

        return token.regionMatches(true, 0, "Bearer ", 0, 7)
                ? token
                : "Bearer " + token;
    }

    // 1. Consultar los datos actuales del jugador
    public void cargarJugador(int idJugador) {

        if (idJugador <= 0) {
            error.setValue("El jugador seleccionado no es válido.");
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
                .obtenerJugadorPorId(token, idJugador)
                .enqueue(new Callback<Jugador>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Jugador> call,
                            @NonNull Response<Jugador> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            jugador.setValue(response.body());

                        } else {
                            error.setValue(
                                    obtenerErrorHttp(response)
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Jugador> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);

                        error.setValue(
                                "No se pudo cargar el jugador: "
                                        + t.getMessage()
                        );
                    }
                });
    }

    // 2. Actualizar los datos del jugador
    public void actualizarJugador(
            Jugador datosActualizados,
            @Nullable Uri nuevaImagenUri) {

        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        Jugador jugadorActual = jugador.getValue();

        if (jugadorActual == null || jugadorActual.getId() <= 0) {
            error.setValue("No se cargaron los datos del jugador.");
            return;
        }

        String token = obtenerToken();

        if (token == null) {
            error.setValue("No hay una sesión activa.");
            return;
        }

        cargando.setValue(true);
        error.setValue(null);
        resultado.setValue(null);

        int idJugador = jugadorActual.getId();

        // Si no se seleccionó otra fotografía,
        // actualizar únicamente los datos.
        if (nuevaImagenUri == null) {

            enviarActualizacion(
                    idJugador,
                    token,
                    datosActualizados,
                    null
            );
            return;
        }

        // Validar y preparar fotografía antes del PUT
        executorImagen.execute(() -> {

            try {

                File archivoTemporal =
                        prepararImagen(nuevaImagenUri);

                enviarActualizacion(
                        idJugador,
                        token,
                        datosActualizados,
                        archivoTemporal
                );

            } catch (Exception e) {

                cargando.postValue(false);

                error.postValue(
                        "No se pudo preparar la fotografía: "
                                + e.getMessage()
                );
            }
        });
    }

    // 3. Preparar la fotografía seleccionada
    private File prepararImagen(Uri uri) throws IOException {

        ContentResolver resolver =
                getApplication().getContentResolver();

        String mime = resolver.getType(uri);

        boolean esPng = "image/png".equalsIgnoreCase(mime);
        boolean esJpeg = "image/jpeg".equalsIgnoreCase(mime);

        if (!esPng && !esJpeg) {
            throw new IOException(
                    "Solo se permiten imágenes JPG o PNG."
            );
        }

        String extension = esPng ? ".png" : ".jpg";

        File archivoTemporal = File.createTempFile(
                "jugador_editar_",
                extension,
                getApplication().getCacheDir()
        );

        try (
                InputStream entrada = resolver.openInputStream(uri);
                FileOutputStream salida =
                        new FileOutputStream(archivoTemporal)
        ) {

            if (entrada == null) {
                throw new IOException(
                        "No se pudo leer la fotografía."
                );
            }

            byte[] buffer = new byte[8192];
            int cantidad;
            long total = 0;

            final long maximo = 2 * 1024 * 1024;

            while ((cantidad = entrada.read(buffer)) != -1) {

                total += cantidad;

                if (total > maximo) {
                    throw new IOException(
                            "La fotografía no puede superar los 2 MB."
                    );
                }

                salida.write(buffer, 0, cantidad);
            }

            if (total == 0) {
                throw new IOException(
                        "La fotografía está vacía."
                );
            }

        } catch (IOException | SecurityException e) {

            archivoTemporal.delete();
            throw new IOException(e.getMessage(), e);
        }

        return archivoTemporal;
    }

    // 4. Enviar actualización a la API
    private void enviarActualizacion(
            int idJugador,
            String token,
            Jugador datosActualizados,
            @Nullable File imagenTemporal) {

        ApiClient.getApiClientInterface()
                .actualizarJugador(
                        token,
                        idJugador,
                        datosActualizados
                )
                .enqueue(new Callback<Jugador>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Jugador> call,
                            @NonNull Response<Jugador> response) {

                        if (!response.isSuccessful()) {

                            eliminarTemporal(imagenTemporal);
                            cargando.setValue(false);

                            error.setValue(
                                    obtenerErrorHttp(response)
                            );
                            return;
                        }

                        // Guardar resultado recibido
                        if (response.body() != null) {
                            jugador.setValue(response.body());
                        }

                        // No se seleccionó una fotografía nueva
                        if (imagenTemporal == null) {

                            cargando.setValue(false);

                            resultado.setValue(
                                    "Jugador actualizado correctamente."
                            );
                            return;
                        }

                        // Actualizar la fotografía
                        subirImagenPerfil(
                                idJugador,
                                token,
                                imagenTemporal
                        );
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Jugador> call,
                            @NonNull Throwable t) {

                        eliminarTemporal(imagenTemporal);
                        cargando.setValue(false);

                        error.setValue(
                                "No se pudo confirmar la actualización: "
                                        + t.getMessage()
                                        + ". Revisá el detalle antes de reintentar."
                        );
                    }
                });
    }

    // 5. Subir nueva fotografía
    private void subirImagenPerfil(
            int idJugador,
            String token,
            File imagenTemporal) {

        boolean esPng = imagenTemporal.getName()
                .toLowerCase(Locale.ROOT)
                .endsWith(".png");

        String mime = esPng ? "image/png" : "image/jpeg";

        RequestBody cuerpo = RequestBody.create(
                MediaType.parse(mime),
                imagenTemporal
        );

        MultipartBody.Part archivo =
                MultipartBody.Part.createFormData(
                        "Archivo",
                        imagenTemporal.getName(),
                        cuerpo
                );

        ApiClient.getApiClientInterface()
                .subirImagenPerfilJugador(
                        token,
                        idJugador,
                        archivo
                )
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Void> call,
                            @NonNull Response<Void> response) {

                        eliminarTemporal(imagenTemporal);
                        cargando.setValue(false);

                        if (response.isSuccessful()) {

                            resultado.setValue(
                                    "Jugador y fotografía actualizados correctamente."
                            );

                        } else {

                            resultado.setValue(
                                    "Los datos del jugador se actualizaron, "
                                            + "pero falló la carga de la fotografía. "
                                            + "HTTP: " + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<Void> call,
                            @NonNull Throwable t) {

                        eliminarTemporal(imagenTemporal);
                        cargando.setValue(false);

                        resultado.setValue(
                                "Los datos del jugador se actualizaron, "
                                        + "pero no se pudo confirmar la carga "
                                        + "de la fotografía. Revisá el detalle."
                        );
                    }
                });
    }

    private void eliminarTemporal(@Nullable File archivo) {

        if (archivo != null && archivo.exists()) {
            archivo.delete();
        }
    }

    // Interpretar errores HTTP
    private String obtenerErrorHttp(Response<?> response) {

        if (response.code() == 401) {
            return "La sesión no es válida o venció.";
        }

        if (response.code() == 403) {
            return "No tenés permisos para editar jugadores.";
        }

        try {

            if (response.errorBody() != null) {

                String contenido =
                        response.errorBody().string().trim();

                if (contenido.startsWith("{")) {

                    JSONObject json = new JSONObject(contenido);

                    String[] campos = {
                            "mensaje", "message",
                            "detail", "error", "title"
                    };

                    for (String campo : campos) {

                        String mensaje = json.optString(campo, "");

                        if (!mensaje.isEmpty()) {
                            return mensaje;
                        }
                    }
                }

                // La API también devuelve errores
                // como texto plano.
                if (!contenido.isEmpty()
                        && !contenido.startsWith("{")) {

                    if (contenido.startsWith("\"")
                            && contenido.endsWith("\"")) {

                        contenido = contenido.substring(
                                1, contenido.length() - 1
                        );
                    }

                    return contenido;
                }
            }

        } catch (Exception ignored) {
            // Utilizar código HTTP como respaldo
        }

        return "No se pudo actualizar el jugador. HTTP: "
                + response.code();
    }

    @Override
    protected void onCleared() {

        executorImagen.shutdown();
        super.onCleared();
    }
}
