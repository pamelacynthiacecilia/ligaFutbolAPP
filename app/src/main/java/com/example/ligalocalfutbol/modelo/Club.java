
package com.example.ligalocalfutbol.modelo;

public class Club {

    private int id;
    private String nombre;
    private String escudo;
    private String barrio;
    private String localidad;
    private String fechaFundacion;
    private boolean estado;

    public Club() {
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEscudo() {
        return escudo;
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
