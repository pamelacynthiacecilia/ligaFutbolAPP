package com.example.ligalocalfutbol.modelo;

public class Jugador {

    private int id;
    private String nombre;
    private String apellido;
    private String fechaNac;
    private String dni;
    private boolean dispPase;
    private String estado;
    private int idClub;
    private int idCategoria;
    private String imagenPerfil;
    private String nombreClub;
    private String nombreCategoria;

    // Constructor vacío para Gson
    public Jugador() {
    }

    // Constructor para crear un jugador
    public Jugador(
            String nombre,
            String apellido,
            String fechaNac,
            String dni,
            int idClub,
            int idCategoria) {

        this.nombre = nombre;
        this.apellido = apellido;
        this.fechaNac = fechaNac;
        this.dni = dni;
        this.idClub = idClub;
        this.idCategoria = idCategoria;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getFechaNac() {
        return fechaNac;
    }

    public String getDni() {
        return dni;
    }

    public boolean getDispPase() {
        return dispPase;
    }

    public String getEstado() {
        return estado;
    }

    public int getIdClub() {
        return idClub;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public String getImagenPerfil() {
        return imagenPerfil;
    }

    public String getNombreClub() {
        return nombreClub;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }
}
