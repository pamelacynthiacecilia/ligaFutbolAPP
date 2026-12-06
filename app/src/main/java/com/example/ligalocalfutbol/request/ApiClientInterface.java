package com.example.ligalocalfutbol.request;
import com.example.ligalocalfutbol.modelo.CambiarPasswordView;
import com.example.ligalocalfutbol.modelo.Club;
import com.example.ligalocalfutbol.modelo.LoginResponse;
import com.example.ligalocalfutbol.modelo.LoginView;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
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

}


