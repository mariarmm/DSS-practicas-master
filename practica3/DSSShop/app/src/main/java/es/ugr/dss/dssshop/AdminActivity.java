package es.ugr.dss.dssshop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.api.AdminSession;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pantalla de gestión de productos (solo admin)
 * Permite crear productos (POST) y borrarlos (DELETE).
 * Todas las peticiones de escritura llevan las credenciales del admin
 */
public class AdminActivity extends AppCompatActivity {

    private RecyclerView recyclerAdmin;

    // Campos del formulario de alta
    private EditText edtNewName;
    private EditText edtNewPrice;

    // Productos mostrados en la lista y su adaptador
    private final List<Product> products = new ArrayList<>();
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Si se abre sin sesión de admin, se cierra
        if (!AdminSession.isLoggedIn()) {
            finish();
            return;
        }

        setContentView(R.layout.activity_admin);

        recyclerAdmin = findViewById(R.id.recyclerAdmin);
        recyclerAdmin.setLayoutManager(new LinearLayoutManager(this));

        // Reutiliza CartAdapter con el botón "Delete", se pide confirmación antes de borrar
        adapter = new CartAdapter(products, "Delete", this::confirmDelete);
        recyclerAdmin.setAdapter(adapter);

        // Formulario de alta
        edtNewName = findViewById(R.id.edtNewName);
        edtNewPrice = findViewById(R.id.edtNewPrice);
        Button btnAdd = findViewById(R.id.btnAddProduct);
        btnAdd.setOnClickListener(v -> addProduct());

        // Para salir se borran las credenciales de memoria y se vuelve al catálogo
        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            AdminSession.logout();
            finish();
        });

        loadProducts();
    }

    // Se actualizan los datos y se avisa al adaptador para que repinte
    private void loadProducts() {
        ApiClient.getProductApi().getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Actualiza la lista que ya usa el adaptador
                    products.clear();
                    products.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    showError("HTTP error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                showError("Connection error: " + t.getMessage());
            }
        });
    }

    // Valida el formulario de crear producto y envía POST /api/products
    private void addProduct() {
        String name = edtNewName.getText().toString().trim();
        // Se acepta coma o punto como separador decimal
        String priceText = edtNewPrice.getText().toString().trim().replace(',', '.');

        // Validación en el cliente: evita peticiones inútiles y da mensajes claros
        if (name.isEmpty()) {
            edtNewName.setError("Name is required");   // marca el campo en rojo
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            edtNewPrice.setError("Invalid price");
            return;
        }
        if (price <= 0) {
            edtNewPrice.setError("Price must be greater than 0");
            return;
        }

        ApiClient.getProductApi()
                .createProduct(AdminSession.getAuthHeader(), new Product(name, price))
                .enqueue(new Callback<Product>() {
                    @Override
                    public void onResponse(Call<Product> call, Response<Product> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(AdminActivity.this,
                                    "Product created (id " + response.body().getId() + ")",
                                    Toast.LENGTH_SHORT).show();
                            edtNewName.setText("");
                            edtNewPrice.setText("");
                            loadProducts();
                        } else {
                            handleHttpError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<Product> call, Throwable t) {
                        showError("Connection error: " + t.getMessage());
                    }
                });
    }

    // Pide confirmación antes de borrar un producto
    private void confirmDelete(int position) {
        Product p = products.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Delete product")
                .setMessage("Delete \"" + p.getName() + "\"? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteProduct(p))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Elimina un producto (DELETE /api/products/{id}).
    private void deleteProduct(Product p) {
        ApiClient.getProductApi()
                .deleteProduct(AdminSession.getAuthHeader(), p.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(AdminActivity.this,
                                    "\"" + p.getName() + "\" deleted", Toast.LENGTH_SHORT).show();
                            loadProducts();
                        } else {
                            handleHttpError(response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        showError("Connection error: " + t.getMessage());
                    }
                });
    }

    // Traduce los códigos HTTP de error a mensajes para el usuario
    private void handleHttpError(int code) {
        if (code == 401) {
            // Credenciales no válidas, se cierra la sesión
            showError("Session not valid, please log in again");
            AdminSession.logout();
            finish();
        } else if (code == 403) {
            showError("Forbidden: only administrators can modify the catalog");
        } else if (code == 404) {
            showError("Product not found (maybe already deleted)");
            loadProducts();
        } else {
            showError("Operation failed (HTTP " + code + ")");
        }
    }

    private void showError(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}