package es.ugr.dss.dssshop.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Cliente Retrofit para el servicio externo de rutas (OSRM)
public class RoutingClient {

    private static final String BASE_URL = "https://routing.openstreetmap.de/";

    private static final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    public static RoutingApi getRoutingApi() {
        return retrofit.create(RoutingApi.class);
    }
}