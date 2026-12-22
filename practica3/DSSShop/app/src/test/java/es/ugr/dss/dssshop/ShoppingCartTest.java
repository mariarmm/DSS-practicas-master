package es.ugr.dss.dssshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;

import org.junit.Before;
import org.junit.Test;

import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;

/**
 * Pruebas unitarias del carrito (ShoppingCart).
 */
public class ShoppingCartTest {
    
    private static final double DELTA = 0.001;

    private ShoppingCart cart;
    private Product tele;   
    private Product raton;  

    // Crea un producto con id a partir de JSON
    private static Product product(long id, String name, double price) {
        String json = "{\"id\":" + id + ",\"name\":\"" + name + "\",\"price\":" + price + "}";
        return new Gson().fromJson(json, Product.class);
    }

    // Se ejecuta antes de cada test.
    @Before
    public void setUp() {
        cart = ShoppingCart.getInstance();
        cart.clear();
        tele = product(1, "Televisor 55 pulgadas", 499.99);    
        raton = product(3, "Ratón inalámbrico", 19.95);        
    }

    // Comprueba que el Singleton funciona y siempre se obtiene el mismo carrito
    @Test
    public void getInstance_siempreDevuelveElMismoCarrito() {
        assertSame(ShoppingCart.getInstance(), ShoppingCart.getInstance());
    }

    // Comprueba que un carrito recién vaciado no tiene productos y su total es 0
    @Test
    public void carritoNuevo_estaVacioYTotalCero() {
        assertEquals(0, cart.size());
        assertEquals(0.0, cart.getTotal(), DELTA);
        assertTrue(cart.getItems().isEmpty());
    }

    // Comprueba que al añadir productos aumenta el número de artículos y se suma bien el total
    @Test
    public void addProduct_aumentaTamanoYTotal() {
        cart.addProduct(tele);    
        cart.addProduct(raton);   

        assertEquals(2, cart.size());
        assertEquals(499.99 + 19.95, cart.getTotal(), DELTA);   
    }

    // Comprueba que countOf devuelve cuántas unidades hay de cada producto
    @Test
    public void countOf_cuentaUnidadesDelMismoProducto() {
        cart.addProduct(raton); 
        cart.addProduct(raton);
        cart.addProduct(tele);

        assertEquals(2, cart.countOf(raton));   
        assertEquals(1, cart.countOf(tele));    
    }

    // Comprueba que countOf reconoce el mismo producto por su id aunque sea otro objeto
    @Test
    public void countOf_comparaPorIdNoPorObjeto() {
        cart.addProduct(tele); 
        // Otro objeto distinto pero con el mismo id
        Product mismaTele = product(1, "Televisor 55 pulgadas", 499.99);   

        assertEquals(1, cart.countOf(mismaTele));   
    }

    // Comprueba que removeProduct quita el producto de la fila indicada y actualiza el total
    @Test
    public void removeProduct_quitaLaPosicionIndicada() {
        cart.addProduct(tele);    
        cart.addProduct(raton);   

        cart.removeProduct(0);   // quita la tele

        assertEquals(1, cart.size());
        assertEquals("Ratón inalámbrico", cart.getItems().get(0).getName());   
        assertEquals(19.95, cart.getTotal(), DELTA);                           
    }

    // Comprueba que quitar una posición que no existe no da error ni cambia el carrito
    @Test
    public void removeProduct_posicionInvalida_noHaceNada() {
        cart.addProduct(tele);   

        cart.removeProduct(5);    // no existe
        cart.removeProduct(-1);   // no existe

        assertEquals(1, cart.size());
    }

    // Comprueba que clear vacía el carrito
    @Test
    public void clear_vaciaElCarrito() {
        cart.addProduct(tele);    
        cart.addProduct(raton);   

        cart.clear();

        assertEquals(0, cart.size());
        assertEquals(0.0, cart.getTotal(), DELTA);
    }
}