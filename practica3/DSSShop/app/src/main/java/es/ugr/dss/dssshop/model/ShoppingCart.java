package es.ugr.dss.dssshop.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Carrito de la compra (guardado en memoria mientras la app está abierta).
 *
 * Usa el patrón Singleton: solo existe una instancia en toda la app,
 * a la que se accede con ShoppingCart.getInstance(). Así MainActivity
 * (que añade productos) y CartActivity (que los muestra) trabajan
 * sobre el mismo carrito.
 *
 * Si se cierra la app, el carrito se pierde.
 */
public class ShoppingCart {

    // La única instancia
    private static ShoppingCart instance;

    // Productos del carrito.
    private final List<Product> items = new ArrayList<>();

    // Constructor privado
    private ShoppingCart() { }

    // Devuelve el carrito único
    public static synchronized ShoppingCart getInstance() {
        if (instance == null) {
            instance = new ShoppingCart();
        }
        return instance;
    }

    // Añade un producto al carrito.
    public void addProduct(Product product) {
        items.add(product);
    }

    // Quita el producto que está en la posición indicada (fila del carrito)
    public void removeProduct(int position) {
        if (position >= 0 && position < items.size()) {
            items.remove(position);
        }
    }

    // Devuelve los productos del carrito
    public List<Product> getItems() {
        return items;
    }

    // Cuenta cuántas unidades de ese producto hay en el carrito
    public int countOf(Product product) {
        int count = 0;
        for (Product p : items) {
            if (Objects.equals(p.getId(), product.getId())) {
                count++;
            }
        }
        return count;
    }

    // Número total de productos en el carrito
    public int size() {
        return items.size();
    }

    // Suma de los precios de todos los productos
    public double getTotal() {
        double total = 0;
        for (Product p : items) {
            total += p.getPrice();
        }
        return total;
    }

    // Vacía el carrito
    public void clear() {
        items.clear();
    }
}