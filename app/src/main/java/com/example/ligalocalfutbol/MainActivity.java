package com.example.ligalocalfutbol;

import android.os.Bundle;
import android.view.Menu;

import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.ImageView;

import com.example.ligalocalfutbol.ui.clubes.MiClubViewModel;
import com.google.android.material.navigation.NavigationView;

import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ligalocalfutbol.databinding.ActivityMainBinding;
import android.content.Intent;
import android.widget.Toast;

import com.example.ligalocalfutbol.request.SessionManager;


public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String token = SessionManager.leerToken(this);

        if (token == null || token.trim().isEmpty()) {

            Intent intent = new Intent(
                    this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }


        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;


        String rol = SessionManager.leerRol(this);
        String email = SessionManager.leerEmail(this);

        // Personalizar el encabezado del menú
        if (navigationView.getHeaderCount() > 0) {

            View header = navigationView.getHeaderView(0);

            TextView textRolUsuario =
                    header.findViewById(R.id.textRolUsuario);

            TextView textEmailUsuario =
                    header.findViewById(R.id.textEmailUsuario);

            ImageView imagenRol =
                    header.findViewById(R.id.imageView);

            // Mostrar el correo del usuario autenticado
            textEmailUsuario.setText(
                    email != null ? email : ""
            );

            // Mostrar título e imagen según el rol
            if ("Admin".equalsIgnoreCase(rol)) {

                textRolUsuario.setText("Administrador de Liga");
                imagenRol.setImageResource(
                 R.drawable.usuario_admin
                );

            } else if ("Presidente".equalsIgnoreCase(rol)) {

                textRolUsuario.setText("Presidente de club");
                imagenRol.setImageResource(
                        R.drawable.presidente
                );

            } else if ("Secretario".equalsIgnoreCase(rol)) {

                textRolUsuario.setText("Secretario de club");
                imagenRol.setImageResource(
                        R.drawable.secretario
                );

            } else {

                textRolUsuario.setText("Usuario");
                imagenRol.setImageResource(
                        R.mipmap.ic_launcher_round
                );
            }
        }


        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home,
                R.id.nav_clubes,
                R.id.nav_categorias,
                R.id.nav_jugadores,
                R.id.nav_comision_directiva,
                R.id.nav_usuarios,
                R.id.nav_perfil)
                .setOpenableLayout(drawer)
                .build();

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);


        // ViewModel para acceder directamente al club del usuario
        MiClubViewModel miClubViewModel =
                new ViewModelProvider(this)
                        .get(MiClubViewModel.class);

        // Observar el ID del club obtenido desde la API
        miClubViewModel.getIdClub().observe(this, idClub -> {

            if (idClub == null || idClub <= 0) {
                return;
            }

            // Limpiar el resultado para evitar repetir la navegación
            miClubViewModel.limpiarIdClub();

            // Abrir el detalle del club correspondiente
            Bundle argumentos = new Bundle();
            argumentos.putInt("idClub", idClub);

            navController.navigate(
                    R.id.action_global_detalleClub,
                    argumentos
            );
        });

        // Observar posibles errores
        miClubViewModel.getError().observe(this, error -> {

            if (error != null && !error.isEmpty()) {

                miClubViewModel.limpiarError();

                Toast.makeText(
                        this,
                        error,
                        Toast.LENGTH_LONG
                ).show();
            }
        });

// Solo Admin puede acceder a las opciones administrativas

        // VISIBILIDAD DEL MENÚ SEGÚN EL ROL
        boolean esAdmin = "Admin".equalsIgnoreCase(rol);
        boolean esDirectivo =
                "Presidente".equalsIgnoreCase(rol)
                        || "Secretario".equalsIgnoreCase(rol);

        Menu menu = navigationView.getMenu();


        /* Personalizar el nombre según el rol
        menu.findItem(R.id.nav_clubes)
                .setTitle(esAdmin ? "Clubes" : "Buscar clubes");*/


        MenuItem itemClubes = menu.findItem(R.id.nav_clubes);

        itemClubes.setTitle(
                esAdmin ? "Clubes" : "Buscar clubes"
        );

        itemClubes.setIcon(
                esAdmin
                        ? R.drawable.escudo
                        : R.drawable.baseline_search_white
        );



        // Acceso directo al club propio
        menu.findItem(R.id.nav_mi_club)
                .setVisible(esDirectivo);

        // Opciones comunes
        menu.findItem(R.id.nav_home)
                .setVisible(esAdmin || esDirectivo);

        menu.findItem(R.id.nav_jugadores)
                .setVisible(esAdmin || esDirectivo);

        menu.findItem(R.id.nav_categorias)
                .setVisible(esAdmin || esDirectivo);

        // pantalla de perfil
        menu.findItem(R.id.nav_perfil)
                .setVisible(esAdmin || esDirectivo);


        // Opciones del Administrador
        menu.findItem(R.id.nav_clubes)
                .setVisible(esAdmin || esDirectivo);

        menu.findItem(R.id.nav_usuarios)
                .setVisible(esAdmin);

        // vistas específicas del club
        menu.findItem(R.id.nav_comision_directiva)
                .setVisible(false);




        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            // Acceso directo a Mi club
            if (id == R.id.nav_mi_club) {

                if (!esDirectivo) {
                    return false;
                }

                // Cerrar el menú lateral
                drawer.closeDrawer(
                        androidx.core.view.GravityCompat.START
                );

                // Consultar el club del usuario autenticado
                miClubViewModel.cargarMiClub();

                return true;
            }

            if (id == R.id.action_logout) {

                // Eliminar los datos de sesión
                SessionManager.cerrarSesion(this);

                // Regresar al Login
                Intent intent = new Intent(
                        this,
                        LoginActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

                startActivity(intent);
                finish();

                return true;
            }


            android.util.Log.d("MENU_DRAWER",
                    "Opción pulsada: " + getResources()
                            .getResourceEntryName(id));

            boolean navego;

            if (id == R.id.nav_home) {

                // Regresar al Inicio que ya existe en la pila.
                navego = navController.popBackStack(
                        R.id.nav_home, false);

                if (!navego) {
                    if (navController.getCurrentDestination() != null
                            && navController.getCurrentDestination().getId()
                            == R.id.nav_home) {
                        navego = true;
                    } else {
                        navController.navigate(R.id.nav_home);
                        navego = true;
                    }
                }

            } else {
                // Clubes y Jugadores conservan la navegación normal.
                navego = NavigationUI.onNavDestinationSelected(
                        item, navController);
            }

            if (navego) {
                navigationView.setCheckedItem(item);
                drawer.closeDrawer(
                        androidx.core.view.GravityCompat.START);
            }

            return navego;
        });


        navController.addOnDestinationChangedListener(
                (controller, destination, arguments) -> {
                    android.util.Log.d(
                            "NAVEGACION",
                            "Destino: " + getResources()
                                    .getResourceEntryName(destination.getId())
                    );
                }
        );
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}