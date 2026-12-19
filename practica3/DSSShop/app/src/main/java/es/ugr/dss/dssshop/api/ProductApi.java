package es.ugr.dss.dssshop.api;

import java.util.List;
import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ProductApi {

    @GET("api/products")
    Call<List<Product>> getProducts();

    // Crear producto (solo admin)
    @POST("api/products")
    Call<Product> createProduct(@Header("Authorization") String authorization,
                                @Body Product product);

    // Borrar producto (solo admin)
    @DELETE("api/products/{id}")
    Call<Void> deleteProduct(@Header("Authorization") String authorization,
                             @Path("id") Long id);
}