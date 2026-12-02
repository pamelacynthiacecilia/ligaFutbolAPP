package com.example.ligalocalfutbol.request;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final
   // String BASE_URL=  "http://10.0.2.2:5046/"; //dirección IP para usar desde el emulador a la API
    String BASE_URL= "http://127.0.0.1:5046/";//dirección IP para usar desde el fisico a la API


    private static Retrofit retrofit;

    public static String getBaseUrl() {
        return BASE_URL;
    }

    public static ApiClientInterface getApiClientInterface() {

        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();
        }

        return retrofit.create(ApiClientInterface.class);
    }

}
