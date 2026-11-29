
package com.example.ligalocalfutbol.modelo;

public class CambiarPasswordView {

    private String passwordActual;
    private String passwordNueva;
    private String confirmarPassword;

    public CambiarPasswordView(
            String passwordActual,
            String passwordNueva,
            String confirmarPassword) {

        this.passwordActual = passwordActual;
        this.passwordNueva = passwordNueva;
        this.confirmarPassword = confirmarPassword;
    }

    public String getPasswordActual() {
        return passwordActual;
    }

    public String getPasswordNueva() {
        return passwordNueva;
    }

    public String getConfirmarPassword() {
        return confirmarPassword;
    }
}
