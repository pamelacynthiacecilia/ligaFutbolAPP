package com.example.ligalocalfutbol.modelo;

    public class ActualizarIntegranteRequest {

        private final String puesto;
        private final String nombre;
        private final String apellido;
        private final String telefono;
        private final String dni;
        private final int idClub;
        private final String email;

        public ActualizarIntegranteRequest(
                String puesto,
                String nombre,
                String apellido,
                String telefono,
                String dni,
                int idClub,
                String email) {

            this.puesto = puesto;
            this.nombre = nombre;
            this.apellido = apellido;
            this.telefono = telefono;
            this.dni = dni;
            this.idClub = idClub;
            this.email = email;
        }
    }


