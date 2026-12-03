package com.example.ligalocalfutbol.modelo;

public class Club {

    private Integer id;
    private String nombre;
    private String escudo;
    private String barrio;
    private String localidad;
    private String fechaFundacion;
    private boolean estado;

    // Constructor para Gson
    public Club() {
    }

    // Constructor para crear un club
    public Club(
            String nombre,
            String barrio,
            String localidad,
            String fechaFundacion,
            boolean estado) {

        this.nombre = nombre;
        this.escudo = null;
        this.barrio = barrio;
        this.localidad = localidad;
        this.fechaFundacion = fechaFundacion;
        this.estado = estado;
    }

    public int getId() {
        return id != null ? id : 0;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEscudo() {
        return escudo;
    }

    public void setEscudo(String escudo) {
        this.escudo = escudo;
    }


    public String getBarrio() {
        return barrio;
    }

    public String getLocalidad() {
        return localidad;
    }

    public String getFechaFundacion() {
        return fechaFundacion;
    }

    public boolean isEstado() {
        return estado;
    }
}
