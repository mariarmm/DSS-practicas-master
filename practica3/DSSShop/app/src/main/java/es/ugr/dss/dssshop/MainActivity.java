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

import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import es.ugr.dss.dssshop.api.AdminSession;
import es.ugr.dss.dssshop.model.AuthInfo;
import okhttp3.Credentials;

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

        // Al pulsar el botón "View cart" se abre la pantalla del carrito.
        Button btnViewCart = findViewById(R.id.btnViewCart);
        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CartActivity.class)));

        // Al pulsar el botón "View store map" se abre la pantalla del mapa
        Button btnViewMap = findViewById(R.id.btnViewMap);
        btnViewMap.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MapActivity.class)));

        // Gestión de productos: primero se piden credenciales y se comprueba el rol
        Button btnManage = findViewById(R.id.btnManageProducts);
        btnManage.setOnClickListener(v -> showAdminLoginDialog());
    }

    // Se ejecuta al abrir la pantalla y cada vez que se vuelve a ella, mantiene el catálogo actualizado
    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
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

    /** Pide usuario y contraseña para entrar en la gestión de productos. */
    private void showAdminLoginDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_checkout, null);
        EditText edtUser = form.findViewById(R.id.edtUsername);
        EditText edtPass = form.findViewById(R.id.edtPassword);

        new AlertDialog.Builder(this)
                .setTitle("Admin login")
                .setView(form)
                .setPositiveButton("Login", (dialog, which) -> {
                    String user = edtUser.getText().toString().trim();
                    String pass = edtPass.getText().toString();
                    if (user.isEmpty() || pass.isEmpty()) {
                        showError("Username and password are required");
                        return;
                    }
                    checkAdmin(Credentials.basic(user, pass));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Pregunta a Spring quién es el usuario (GET /api/auth/me).
     * Solo si es admin se abre la pantalla de gestión.
     */
    private void checkAdmin(String authHeader) {
        ApiClient.getAuthApi().me(authHeader).enqueue(new Callback<AuthInfo>() {
            @Override
            public void onResponse(Call<AuthInfo> call, Response<AuthInfo> response) {
                if (response.code() == 401) {
                    showError("Invalid username or password");
                } else if (!response.isSuccessful() || response.body() == null) {
                    showError("Login error (HTTP " + response.code() + ")");
                } else if (!response.body().isAdmin()) {
                    showError("Access denied: only administrators can manage products");
                } else {
                    AdminSession.login(authHeader);
                    startActivity(new Intent(MainActivity.this, AdminActivity.class));
                }
            }

            @Override
            public void onFailure(Call<AuthInfo> call, Throwable t) {
                showError("Connection error: " + t.getMessage());
            }
        });
    }

    private void showError(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}