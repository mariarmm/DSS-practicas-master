package es.ugr.dss.dssshop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.model.ShoppingCart;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.OrderItem;
import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;
import es.ugr.dss.dssshop.model.Product;

import okhttp3.Credentials;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pantalla del carrito: muestra los productos añadidos, el total,
 * y permite eliminar productos, hacer checkout o volver al catálogo.
 */
public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private TextView txtTotal;
    private CartAdapter adapter;

    // Se utiliza la misma instancia de carrito que en MainActivity
    private final ShoppingCart cart = ShoppingCart.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerCart = findViewById(R.id.recyclerCart);
        txtTotal = findViewById(R.id.txtTotal);
        Button btnCheckout = findViewById(R.id.btnCheckout);
        Button btnBack = findViewById(R.id.btnBackToCatalog);

        recyclerCart.setLayoutManager(new LinearLayoutManager(this));

        // El adaptador recibe la lista del carrito y qué hacer al pulsar Remove
        adapter = new CartAdapter(cart.getItems(), position -> {
            cart.removeProduct(position);
            refreshCart();
        });
        recyclerCart.setAdapter(adapter);

        // Volver al catálogo. finish() cierra esta pantalla y se ve la anterior
        btnBack.setOnClickListener(v -> finish());

        // Checkout
        btnCheckout.setOnClickListener(v -> {
            if (cart.size() == 0) {
                Toast.makeText(this, "The cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            showCheckoutDialog();
        });

        refreshCart();
    }

    // Redibuja la lista y recalcula el total tras cualquier cambio.
    private void refreshCart() {
        adapter.notifyDataSetChanged();
        txtTotal.setText(String.format(Locale.getDefault(),
                "Total: %.2f EUR (%d items)", cart.getTotal(), cart.size()));
    }

    // Muestra un diálogo antes de enviar el pedido pidiendo usuario y contraseña
    private void showCheckoutDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_checkout, null);
        EditText edtUser = form.findViewById(R.id.edtUsername);
        EditText edtPass = form.findViewById(R.id.edtPassword);

        new AlertDialog.Builder(this)
                .setTitle(String.format(Locale.getDefault(),
                        "Checkout - %.2f EUR", cart.getTotal()))
                .setView(form)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    String user = edtUser.getText().toString().trim();
                    String pass = edtPass.getText().toString();
                    if (user.isEmpty() || pass.isEmpty()) {
                        Toast.makeText(this, "Username and password are required",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    sendOrder(user, pass);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Agrupa el carrito en líneas (productId, cantidad)
    private List<OrderItem> buildOrderItems() {

        // LinkedHashMap permite mantener el orden en que se añadieron los productos
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (Product p : cart.getItems()) {
            Integer q = quantities.get(p.getId());
            quantities.put(p.getId(), q == null ? 1 : q + 1);
        }
        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : quantities.entrySet()) {
            items.add(new OrderItem(e.getKey(), e.getValue()));
        }
        return items;
    }

    // Envía el pedido a Spring (POST /api/orders) con autenticación HTTP Basic
    private void sendOrder(String user, String pass) {

        String auth = Credentials.basic(user, pass);
        OrderRequest request = new OrderRequest(buildOrderItems());

        ApiClient.getOrderApi().createOrder(auth, request)
                .enqueue(new Callback<OrderResponse>() {

                    @Override
                    public void onResponse(Call<OrderResponse> call, Response<OrderResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            OrderResponse order = response.body();
                            new AlertDialog.Builder(CartActivity.this)
                                    .setTitle("Order confirmed")
                                    .setMessage(String.format(Locale.getDefault(),
                                            "Order #%d - %s\nTotal: %.2f EUR",
                                            order.getOrderId(), order.getStatus(), order.getTotal()))
                                    .setPositiveButton("OK", null)
                                    .show();
                            cart.clear();      // pedido hecho, vacia el carrito
                            refreshCart();
                        } else if (response.code() == 401) {
                            showError("Invalid username or password");
                        } else {
                            showError("Order rejected (HTTP " + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(Call<OrderResponse> call, Throwable t) {
                        showError("Connection error: " + t.getMessage());
                    }
                });
    }

    //Muestra error
    private void showError(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}