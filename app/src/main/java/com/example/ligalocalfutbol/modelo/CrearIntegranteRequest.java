
package com.example.ligalocalfutbol.modelo;

public class CrearIntegranteRequest {

    private String puesto;
    private String nombre;
    private String apellido;
    private String telefono;
    private String dni;
    private int idClub;
    private String email;
    private String password;

    public CrearIntegranteRequest(
            String puesto,
            String nombre,
            String apellido,
            String telefono,
            String dni,
            int idClub,
            String email,
            String password) {

        this.puesto = puesto;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.dni = dni;
        this.idClub = idClub;
        this.email = email;
        this.password = password;
    }
}
