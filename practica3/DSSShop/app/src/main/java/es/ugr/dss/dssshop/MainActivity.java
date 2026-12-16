package es.ugr.dss.dssshop;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.ugr.dss.dssshop.adapter.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import android.content.Intent;
import android.widget.Button;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerProducts;

    // Carga el layout activity_main.xml
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Carga activity_main.xml

        recyclerProducts = findViewById(R.id.recyclerProducts);
        // El LayoutManager indica que las filas se colocan una debajo de otra
        recyclerProducts.setLayoutManager(new LinearLayoutManager(this));

        loadProducts();

        // Al pulsar el botón "View cart" se abre la pantalla del carrito.
        Button btnViewCart = findViewById(R.id.btnViewCart);
        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CartActivity.class)));

        // Al pulsar el botón "View store map" se abre la pantalla del mapa
        Button btnViewMap = findViewById(R.id.btnViewMap);
        btnViewMap.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MapActivity.class)));
    }

    /** Pide los productos a Spring de forma asíncrona y, al llegar, los pasa al adaptador. */
    private void loadProducts() {

        ApiClient.getProductApi()
                .getProducts()
                .enqueue(new Callback<List<Product>>() {

                    // El servidor contestó.
                    @Override
                    public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {

                        // Si el código recibido es de error, muestra el error
                        if (!response.isSuccessful() || response.body() == null) {
                            showError("HTTP error: " + response.code());
                            return;
                        }

                        // Conecta datos y vista: el adaptador crea una fila por producto
                        recyclerProducts.setAdapter(new ProductAdapter(response.body()));
                    }

                    // No hay conexión
                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable t) {
                        showError("Connection error: " + t.getMessage());
                    }
                });
    }

    private void showError(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}