package com.example.ligalocalfutbol;

import android.os.Bundle;
import android.view.View;
import android.view.Menu;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ligalocalfutbol.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarMain.toolbar);
        binding.appBarMain.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null)
                        .setAnchorView(R.id.fab).show();
            }
        });
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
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


        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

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
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}