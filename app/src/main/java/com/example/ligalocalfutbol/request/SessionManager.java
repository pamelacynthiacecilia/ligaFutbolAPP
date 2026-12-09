package com.example.ligalocalfutbol.request;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS_NAME = "sesion";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROL = "rol";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_APELLIDO = "apellido";


    // Guardar token JWT
    public static void guardarToken(Context context, String token) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        sp.edit().putString(KEY_TOKEN, token).apply();
    }

    // Leer token JWT
    public static String leerToken(Context context) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        return sp.getString(KEY_TOKEN, null);
    }

    // Guardar correo del usuario
    public static void guardarEmail(Context context, String email) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        sp.edit().putString(KEY_EMAIL, email).apply();
    }

    // Leer correo del usuario
    public static String leerEmail(Context context) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        return sp.getString(KEY_EMAIL, null);
    }


    public static void guardarRol(Context context, String rol) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        sp.edit().putString(KEY_ROL, rol).apply();
    }

    public static String leerRol(Context context) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        return sp.getString(KEY_ROL, null);
    }


    // Guardar nombre y apellido del usuario autenticado
    public static void guardarDatosPerfil(
            Context context,
            String nombre,
            String apellido) {

        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        sp.edit()
                .putString(KEY_NOMBRE, nombre)
                .putString(KEY_APELLIDO, apellido)
                .apply();
    }

    // Leer nombre del usuario
    public static String leerNombre(Context context) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        return sp.getString(KEY_NOMBRE, "");
    }

    // Leer apellido del usuario
    public static String leerApellido(Context context) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        return sp.getString(KEY_APELLIDO, "");
    }


    // Cerrar sesión
    public static void cerrarSesion(Context context) {
        SharedPreferences sp = context.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE);

        sp.edit().clear().apply();
    }
}

