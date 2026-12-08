
package com.example.ligalocalfutbol.modelo;

public class ComisionDirectiva {

    private Integer id;
    private String puesto;
    private String nombre;
    private String apellido;
    private String telefono;
    private String dni;
    private int idClub;
    private Integer idUsuario;
    private Boolean activo;


    private String email;


    public ComisionDirectiva() {
    }

    public ComisionDirectiva(
            String puesto,
            String nombre,
            String apellido,
            String telefono,
            String dni,
            int idClub,
            Integer idUsuario) {

        this.puesto = puesto;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.dni = dni;
        this.idClub = idClub;
        this.idUsuario = idUsuario;
    }


    public Integer getId() {
        return id;
    }

    public String getPuesto() {
        return puesto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDni() {
        return dni;
    }

    public int getIdClub() {
        return idClub;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public String getEmail() {
        return email;
    }

    public Boolean getActivo() {
        return activo;
    }
}
