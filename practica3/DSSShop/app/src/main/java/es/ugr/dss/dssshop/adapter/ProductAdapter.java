package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.widget.Toast;
import es.ugr.dss.dssshop.model.ShoppingCart;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;

/**
 * El adaptador es el "puente" entre los DATOS (List<Product> que llega de Spring)
 * y la INTERFAZ (las filas item_product.xml que se ven en el RecyclerView).
 *
 * Se encarga de crear una fila (onCreateViewHolder), rellenar una fila con los datos
 * de un producto (onBindViewHolder) y decir cuántos productos hay (getItemCount)
 *
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    // Lista de productos a mostrar
    private final List<Product> products;

    public ProductAdapter(List<Product> products) {

        this.products = new ArrayList<>(products);
    }

    // Sustituye los productos mostrados al filtrar con el buscador
    public void updateList(List<Product> newProducts) {
        products.clear();
        products.addAll(newProducts);
        notifyDataSetChanged();   // avisa al RecyclerView para que vuelva a pintar las filas
    }

    /**
     * Crear una fila nueva: convierte item_product.xml en un objeto View
     *   y lo envuelve en un ViewHolder.
     */
    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(row);
    }

    /**
     * Rellenar la fila que está en 'position' con los datos de su producto.
     */
    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = products.get(position);

        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f EUR", p.getPrice()));

        // Al pulsar el botón "Add" se añade el producto al carrito y se avisa al usuario
        holder.btnAdd.setOnClickListener(v -> {
            ShoppingCart cart = ShoppingCart.getInstance();
            cart.addProduct(p);

            String msg = p.getName() + " añadido (" + cart.countOf(p) + " en el carrito)";
            Toast.makeText(v.getContext(), msg, Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Número de filas que tendrá la lista.
     */
    @Override
    public int getItemCount() {
        return products.size();
    }

    /**
     * Guarda las referencias a los elementos de UNA fila,
     * para no tener que buscarlos con findViewById cada vez que se recicla.
     */
    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView txtName;
        TextView txtPrice;
        Button btnAdd;

        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            // Los ids son los definidos en item_product.xml
            txtName = itemView.findViewById(R.id.txtProductName);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}