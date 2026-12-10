package com.example.ligalocalfutbol.request;
import com.example.ligalocalfutbol.modelo.ActualizarIntegranteRequest;
import com.example.ligalocalfutbol.modelo.CambiarEstadoUsuarioRequest;
import com.example.ligalocalfutbol.modelo.CambiarPasswordView;
import com.example.ligalocalfutbol.modelo.Categoria;
import com.example.ligalocalfutbol.modelo.Club;
import com.example.ligalocalfutbol.modelo.ComisionDirectiva;
import com.example.ligalocalfutbol.modelo.CrearIntegranteRequest;
import com.example.ligalocalfutbol.modelo.Jugador;
import com.example.ligalocalfutbol.modelo.LoginResponse;
import com.example.ligalocalfutbol.modelo.LoginView;
import com.example.ligalocalfutbol.modelo.MiClubResponse;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.PUT;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiClientInterface {

    // Autenticación de usuarios
    @POST("api/auth/login")
    Call<LoginResponse> login(
            @Body LoginView credenciales
    );

    @PUT("api/usuarios/cambiarPassword")
    Call<Void> cambiarPassword(
            @Header("Authorization") String token,
            @Body CambiarPasswordView datos
    );

    //CLUB
    @GET("api/clubes/obtenerTodos")
    Call<List<Club>> obtenerTodosClubes(
            @Header("Authorization") String token
    );

    @GET("api/clubes/obtener/{id}")
    Call<Club> obtenerClubPorId(
            @Header("Authorization") String token,
            @Path("id") int id
    );


    @GET("api/clubes/miClub")
    Call<MiClubResponse> obtenerMiClub(
            @Header("Authorization") String token
    );

    @POST("api/clubes/crear")
    Call<Club> crearClub(
            @Header("Authorization") String token,
            @Body Club club
    );

    // Cargar el escudo de un club existente
    @Multipart
    @POST("api/clubes/{id}/escudo")
    Call<Void> subirEscudoClub(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Part MultipartBody.Part archivo
    );


    @PUT("api/clubes/actualizar/{id}")
    Call<Club> actualizarClub(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body Club club
    );


    @DELETE("api/clubes/eliminar/{id}")
    Call<Void> eliminarClub(
            @Header("Authorization") String token,
            @Path("id") int id
    );

    //COMISIÓN DIRECTIVA

    // Obtener todos los integrantes de comisiones directivas
    @GET("api/comisionDirectiva/obtenerTodos")
    Call<List<ComisionDirectiva>> obtenerTodasComisiones(
            @Header("Authorization") String token
    );

    // Obtener integrantes de un club específico
    @GET("api/comisionDirectiva/club/{idClub}")
    Call<List<ComisionDirectiva>> obtenerComisionPorClub(
            @Header("Authorization") String token,
            @Path("idClub") int idClub
    );


    @POST("api/comisionDirectiva/crear")
    Call<ComisionDirectiva> crearIntegrante(
            @Header("Authorization") String token,
            @Body CrearIntegranteRequest integrante
    );


    // Obtener detalle de un integrante
    @GET("api/comisionDirectiva/obtener/{id}")
    Call<ComisionDirectiva> obtenerIntegrantePorId(
            @Header("Authorization") String token,
            @Path("id") int id
    );

    // Actualizar integrante
    @PUT("api/comisionDirectiva/actualizar/{id}")
    Call<ComisionDirectiva> actualizarIntegrante(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body ActualizarIntegranteRequest integrante
    );

    @PATCH("api/comisionDirectiva/actualizarEstado/{id}")
    Call<ComisionDirectiva> cambiarEstadoIntegrante(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body CambiarEstadoUsuarioRequest solicitud
    );

    //CATEGORIAS
    @GET("api/categorias/obtenerTodos")
    Call<List<Categoria>> obtenerCategorias(
            @Header("Authorization") String token
    );

    // Consultar

    @GET("api/categorias/obtener/{id}")
    Call<Categoria> obtenerCategoriaPorId(
            @Header("Authorization") String token,
            @Path("id") int id
    );


    @DELETE("api/categorias/eliminar/{id}")
    Call<Void> eliminarCategoria(
            @Header("Authorization") String token,
            @Path("id") int id
    );


    // Crear
    @POST("api/categorias/crear")
    Call<Categoria> crearCategoria(
            @Header("Authorization") String token,
            @Body Categoria categoria
    );

    // Actualizar
    @PUT("api/categorias/actualizar/{id}")
    Call<Categoria> actualizarCategoria(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body Categoria categoria
    );


    // JUGADORES

    // Obtener todos los jugadores
    @GET("api/jugadores/obtenerTodos")
    Call<List<Jugador>> obtenerTodosJugadores(
            @Header("Authorization") String token
    );

    // Obtener jugador por ID
    @GET("api/jugadores/obtener/{id}")
    Call<Jugador> obtenerJugadorPorId(
            @Header("Authorization") String token,
            @Path("id") int id
    );

    // Obtener jugadores de un club
    @GET("api/jugadores/club/{idClub}")
    Call<List<Jugador>> obtenerJugadoresPorClub(
            @Header("Authorization") String token,
            @Path("idClub") int idClub
    );

    // Buscar jugadores por DNI
    @GET("api/jugadores/dni/{dni}")
    Call<List<Jugador>> obtenerJugadoresPorDni(
            @Header("Authorization") String token,
            @Path("dni") String dni
    );

    // Obtener jugadores por categoría
    @GET("api/jugadores/categoria/{idCategoria}")
    Call<List<Jugador>> obtenerJugadoresPorCategoria(
            @Header("Authorization") String token,
            @Path("idCategoria") int idCategoria
    );


    // Crear un nuevo jugador
    @POST("api/jugadores/crear")
    Call<Jugador> crearJugador(
            @Header("Authorization") String token,
            @Body Jugador jugador
    );


    // Subir fotografía de perfil del jugador
    @Multipart
    @POST("api/jugadores/{id}/imagenPerfil")
    Call<Void> subirImagenPerfilJugador(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Part MultipartBody.Part archivo
    );


    @PUT("api/jugadores/actualizar/{id}")
    Call<Jugador> actualizarJugador(
            @Header("Authorization") String token,
            @Path("id") int id,
            @Body Jugador jugador
    );

    // Consultar si el Presidente puede modificar el pase
    @GET("api/jugadores/puedeModificarDispPase/{id}")
    Call<Boolean> puedeModificarDispPase(
            @Header("Authorization") String token,
            @Path("id") int idJugador
    );

    // Modificar disponibilidad de pase

    @PUT("api/jugadores/actualizarDispPase/{id}")
    Call<Void> actualizarDispPase(
            @Header("Authorization") String token,
            @Path("id") int idJugador,
            @Body Map<String, Boolean> datos
    );



    @GET("api/jugadores/puedeConsultarClub/{idClub}")
    Call<Boolean> puedeConsultarClub(
            @Header("Authorization") String token,
            @Path("idClub") int idClub
    );


}


