
package com.example.ligalocalfutbol.ui.clubes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ClubesViewModel extends ViewModel {

    private final List<ClubItem> todosLosClubes;

    private final MutableLiveData<List<ClubItem>> clubesVisibles =
            new MutableLiveData<>();

    public ClubesViewModel() {

        // Datos temporales hasta integrar la API
        todosLosClubes = Arrays.asList(
                new ClubItem(1, "Club de ejemplo A"),
                new ClubItem(2, "Club de ejemplo B"),
                new ClubItem(3, "Club de ejemplo C")
        );

        clubesVisibles.setValue(
                new ArrayList<>(todosLosClubes)
        );
    }

    public LiveData<List<ClubItem>> getClubesVisibles() {
        return clubesVisibles;
    }

    public void buscarClubes(String texto) {

        String busqueda = texto == null
                ? ""
                : texto.trim().toLowerCase(Locale.ROOT);

        List<ClubItem> resultado = new ArrayList<>();

        for (ClubItem club : todosLosClubes) {

            if (club.nombre.toLowerCase(Locale.ROOT)
                    .contains(busqueda)) {

                resultado.add(club);
            }
        }

        clubesVisibles.setValue(resultado);
    }
}
