package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;

/**
 * Adaptador de la lista del carrito. Igual que ProductAdapter, pero el
 * botón de cada fila es "Remove" en vez de "Add".
 *
 * El adaptador se encarga de avisar a CartActivity mediante un listener,
 * y la Activity decide qué hacer (borrar del carrito y refrescar la pantalla y el total).
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    // Avisa que se ha pulsado Remove en una fila
    public interface OnRemoveListener {
        void onRemove(int position);
    }

    private final List<Product> products;
    private final OnRemoveListener removeListener;
    private final String buttonText;

    //Constructores
    public CartAdapter(List<Product> products, OnRemoveListener removeListener) {
        this(products, "Remove", removeListener);
    }

    public CartAdapter(List<Product> products, String buttonText, OnRemoveListener removeListener) {
        this.products = products;
        this.buttonText = buttonText;
        this.removeListener = removeListener;
    }

    // Crea una fila reutilizando el layout de los productos del catálogo.
    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new CartViewHolder(row);
    }

    // Rellena la fila y configura el botón Remove
    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Product p = products.get(position);

        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f EUR", p.getPrice()));

        holder.btnRemove.setText(buttonText);
        holder.btnRemove.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition(); // Posición actual de la fila
            if (pos != RecyclerView.NO_POSITION) {
                removeListener.onRemove(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    // Guarda las referencias a los elementos de una fila.
    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView txtName;
        TextView txtPrice;
        Button btnRemove;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            // Mismos ids que en item_product.xml
            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
            btnRemove = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}