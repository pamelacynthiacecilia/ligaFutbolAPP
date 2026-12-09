
package com.example.ligalocalfutbol.ui.jugadores;

import android.app.Application;
import android.content.ContentResolver;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ligalocalfutbol.modelo.Categoria;
import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.request.ApiClient;
import com.example.ligalocalfutbol.request.SessionManager;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CrearJugadorViewModel extends AndroidViewModel {

    // Categorías disponibles
    private final MutableLiveData<List<Categoria>> categorias =
            new MutableLiveData<>();

    // Estado de carga
    private final MutableLiveData<Boolean> cargando =
            new MutableLiveData<>(false);

    // Errores
    private final MutableLiveData<String> error =
            new MutableLiveData<>();

    // Resultado del registro
    private final MutableLiveData<String> resultadoFinal =
            new MutableLiveData<>();

    // Procesar imágenes fuera del hilo principal
    private final ExecutorService executorImagen =
            Executors.newSingleThreadExecutor();

    public CrearJugadorViewModel(@NonNull Application application) {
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

    public LiveData<String> getResultadoFinal() {
        return resultadoFinal;
    }

    public void limpiarResultadoFinal() {
        resultadoFinal.setValue(null);
    }

    // Obtener token de autenticación
    private String obtenerAutorizacion() {

        String token = SessionManager.leerToken(getApplication());

        if (token == null || token.trim().isEmpty()) {
            error.setValue("No se encontró una sesión activa.");
            return null;
        }

        token = token.trim();

        return token.regionMatches(true, 0, "Bearer ", 0, 7)
                ? token
                : "Bearer " + token;
    }

    // 1. CONSULTAR CATEGORÍAS
    public void cargarCategorias() {

        String autorizacion = obtenerAutorizacion();

        if (autorizacion == null) {
            return;
        }

        cargando.setValue(true);
        error.setValue(null);

        ApiClient.getApiClientInterface()
                .obtenerCategorias(autorizacion)
                .enqueue(new Callback<List<Categoria>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<Categoria>> call,
                            @NonNull Response<List<Categoria>> response) {

                        cargando.setValue(false);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            List<Categoria> lista = response.body();

                            categorias.setValue(lista);

                            if (lista.isEmpty()) {
                                error.setValue(
                                        "No hay categorías registradas."
                                );
                            }

                        } else {
                            error.setValue(obtenerErrorHttp(response));
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<Categoria>> call,
                            @NonNull Throwable t) {

                        cargando.setValue(false);

                        error.setValue(
                                "No se pudieron cargar las categorías: "
                                        + t.getMessage()
                        );
                    }
                });
    }

    // 2. CREAR JUGADOR CON FOTOGRAFÍA OPCIONAL
    public void crearJugador(
            Jugador jugador,
            @Nullable Uri imagenUri) {

        // Evitar solicitudes duplicadas
        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }

        String token = obtenerAutorizacion();

        if (token == null) {
            return;
        }

        cargando.setValue(true);
        error.setValue(null);
        resultadoFinal.setValue(null);

        // Registrar sin fotografía
        if (imagenUri == null) {
            enviarRegistro(jugador, token, null);
            return;
        }

        // Preparar fotografía en segundo plano
        executorImagen.execute(() -> {

            try {

                File archivoTemporal = prepararImagen(imagenUri);

                enviarRegistro(
                        jugador,
                        token,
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

    // 3. PREPARAR FOTOGRAFÍA
    private File prepararImagen(Uri uri) throws IOException {

        ContentResolver resolver =
                getApplication().getContentResolver();

        String mime = resolver.getType(uri);

        boolean esPng =
                "image/png".equalsIgnoreCase(mime);

        boolean esJpeg =
                "image/jpeg".equalsIgnoreCase(mime);

        if (!esPng && !esJpeg) {
            throw new IOException(
                    "Solo se permiten imágenes JPG o PNG."
            );
        }

        String extension = esPng ? ".png" : ".jpg";

        File archivoTemporal = File.createTempFile(
                "jugador_",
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
            long tamañoTotal = 0;

            final long tamañoMaximo = 2 * 1024 * 1024;

            while ((cantidad = entrada.read(buffer)) != -1) {

                tamañoTotal += cantidad;

                if (tamañoTotal > tamañoMaximo) {
                    throw new IOException(
                            "La fotografía no puede superar los 2 MB."
                    );
                }

                salida.write(buffer, 0, cantidad);
            }

            if (tamañoTotal == 0) {
                throw new IOException(
                        "La fotografía seleccionada está vacía."
                );
            }

        } catch (IOException | SecurityException e) {

            archivoTemporal.delete();
            throw new IOException(e.getMessage(), e);
        }

        return archivoTemporal;
    }

    // 4. REGISTRAR JUGADOR EN LA API
    private void enviarRegistro(
            Jugador jugador,
            String token,
            @Nullable File imagenTemporal) {

        ApiClient.getApiClientInterface()
                .crearJugador(token, jugador)
                .enqueue(new Callback<Jugador>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<Jugador> call,
                            @NonNull Response<Jugador> response) {

                        if (!response.isSuccessful()) {

                            eliminarTemporal(imagenTemporal);

                            cargando.setValue(false);
                            error.setValue(obtenerErrorHttp(response));
                            return;
                        }

                        Jugador creado = response.body();

                        // Registro sin fotografía
                        if (imagenTemporal == null) {

                            cargando.setValue(false);

                            resultadoFinal.setValue(
                                    "El jugador se registró correctamente."
                            );
                            return;
                        }

                        // Obtener ID del jugador registrado
                        if (creado == null || creado.getId() <= 0) {

                            eliminarTemporal(imagenTemporal);
                            cargando.setValue(false);

                            resultadoFinal.setValue(
                                    "El jugador fue registrado, "
                                            + "pero no se obtuvo su ID "
                                            + "para cargar la fotografía."
                            );
                            return;
                        }

                        // Subir fotografía con el ID generado
                        subirImagenPerfil(
                                creado.getId(),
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
                                "No se pudo confirmar el registro: "
                                        + t.getMessage()
                                        + ". Revisá el listado antes de reintentar."
                        );
                    }
                });
    }

    // 5. SUBIR FOTOGRAFÍA DEL JUGADOR
    private void subirImagenPerfil(
            int idJugador,
            String token,
            File imagenTemporal) {

        boolean esPng = imagenTemporal.getName()
                .toLowerCase(Locale.ROOT)
                .endsWith(".png");

        String mime = esPng
                ? "image/png"
                : "image/jpeg";

        RequestBody cuerpo = RequestBody.create(
                MediaType.parse(mime),
                imagenTemporal
        );

        // El nombre Archivo debe coincidir
        // con SubirImagenPerfilDto de la API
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

                            resultadoFinal.setValue(
                                    "Jugador y fotografía registrados correctamente."
                            );

                        } else {

                            resultadoFinal.setValue(
                                    "El jugador se registró correctamente, "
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

                        resultadoFinal.setValue(
                                "El jugador fue registrado, "
                                        + "pero no se pudo confirmar "
                                        + "la carga de la fotografía. "
                                        + "Revisá el detalle del jugador."
                        );
                    }
                });
    }

    // Eliminar archivo temporal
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
            return "No tenés permisos para realizar esta operación.";
        }

        try {

            if (response.errorBody() != null) {

                String contenido = response.errorBody().string();

                JSONObject json = new JSONObject(contenido);

                String[] campos = {
                        "mensaje",
                        "message",
                        "detail",
                        "error",
                        "title"
                };

                for (String campo : campos) {

                    String mensaje = json.optString(campo, "");

                    if (!mensaje.trim().isEmpty()) {
                        return mensaje;
                    }
                }
            }

        } catch (Exception ignored) {
            // Si no se puede interpretar el mensaje,
            // mostrar el código HTTP.
        }

        return "La solicitud no pudo completarse. HTTP: "
                + response.code();
    }

    @Override
    protected void onCleared() {

        executorImagen.shutdown();
        super.onCleared();
    }
}
