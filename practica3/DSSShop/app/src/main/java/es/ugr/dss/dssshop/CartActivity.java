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
            // EN PROCESO
            Toast.makeText(this, "Checkout (pendiente)", Toast.LENGTH_SHORT).show();
        });

        refreshCart();
    }

    // Redibuja la lista y recalcula el total tras cualquier cambio.
    private void refreshCart() {
        adapter.notifyDataSetChanged();
        txtTotal.setText(String.format(Locale.getDefault(),
                "Total: %.2f EUR (%d items)", cart.getTotal(), cart.size()));
    }
}