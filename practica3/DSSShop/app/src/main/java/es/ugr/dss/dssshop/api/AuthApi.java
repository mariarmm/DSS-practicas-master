package es.ugr.dss.dssshop.api;

import es.ugr.dss.dssshop.model.AuthInfo;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

// Comprueba unas credenciales y devuelve el usuario y sus roles
public interface AuthApi {

    @GET("api/auth/me")
    Call<AuthInfo> me(@Header("Authorization") String authorization);
}