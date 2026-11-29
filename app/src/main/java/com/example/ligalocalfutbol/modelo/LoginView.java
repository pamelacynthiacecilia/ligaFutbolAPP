
package com.example.ligalocalfutbol.modelo;

public class LoginView {

    private String email;
    private String password;

    public LoginView(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}

