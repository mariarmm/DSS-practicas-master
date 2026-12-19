package es.ugr.dss.dssshop.api;

import es.ugr.dss.dssshop.model.RouteResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Path;
import retrofit2.http.Query;

// Contrato REST del servicio de rutas OSRM
public interface RoutingApi {

    // GET routed-foot/route/v1/driving/{lon1,lat1;lon2,lat2}?overview=full&geometries=geojson
     // encoded = true: no escapar las comas y el punto y coma de las coordenadas
     // overview=full: queremos TODOS los puntos del camino para dibujarlo
     // geometries=geojson: los puntos como lista de [lon, lat]
     // User-Agent: los servidores públicos de OSM piden identificar la aplicación
    @Headers("User-Agent: DSSShop-Android (UGR student project)")
    @GET("routed-foot/route/v1/driving/{coords}")
    Call<RouteResponse> getRoute(@Path(value = "coords", encoded = true) String coords,
                                 @Query("overview") String overview,
                                 @Query("geometries") String geometries);
}