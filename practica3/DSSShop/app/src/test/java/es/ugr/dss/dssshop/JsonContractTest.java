package es.ugr.dss.dssshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import es.ugr.dss.dssshop.model.AuthInfo;
import es.ugr.dss.dssshop.model.OrderItem;
import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.RouteResponse;
import es.ugr.dss.dssshop.model.Store;

/**
 * Pruebas del "contrato REST": comprueban que el JSON que envía Spring
 * se convierte bien en las clases del modelo, y que lo que envía la app
 * tiene el formato que espera el servidor.
 */
public class JsonContractTest {

    private static final double DELTA = 0.001;
    private final Gson gson = new Gson();

    // ---------- Lo que RECIBE la app ----------

    // Comprueba que la lista de productos de GET /api/products se convierte en List<Product>
    @Test
    public void listaDeProductos_seConvierteEnListOfProduct() {
        String json = "[{\"id\":1,\"name\":\"Tablet\",\"price\":235},"
                + " {\"id\":3,\"name\":\"Alfombrilla\",\"price\":2.80}]";
        Type tipo = new TypeToken<List<Product>>() {}.getType();

        List<Product> products = gson.fromJson(json, tipo);

        assertEquals(2, products.size());
        assertEquals(Long.valueOf(1), products.get(0).getId());
        assertEquals("Tablet", products.get(0).getName());
        assertEquals(2.80, products.get(1).getPrice(), DELTA);
    }

    // Comprueba que una tienda de GET /api/stores se convierte con su nombre y coordenadas
    @Test
    public void tienda_seConvierteConSusCoordenadas() {
        String json = "{\"id\":1,\"name\":\"DSSShop Centro\",\"address\":\"Puerta Real, Granada\","
                + "\"latitude\":37.1733,\"longitude\":-3.5995}";

        Store store = gson.fromJson(json, Store.class);

        assertEquals("DSSShop Centro", store.getName());
        assertEquals(37.1733, store.getLatitude(), DELTA);
        assertEquals(-3.5995, store.getLongitude(), DELTA);
    }

    // Comprueba que la respuesta del checkout se convierte en OrderResponse
    @Test
    public void respuestaDelPedido_seConvierteEnOrderResponse() {
        String json = "{\"orderId\":1,\"status\":\"CONFIRMED\",\"total\":22.7}";

        OrderResponse order = gson.fromJson(json, OrderResponse.class);

        assertEquals(Long.valueOf(1), order.getOrderId());
        assertEquals("CONFIRMED", order.getStatus());
        assertEquals(22.7, order.getTotal(), DELTA);
    }

    // Comprueba que un usuario con ROLE_ADMIN se reconoce como administrador
    @Test
    public void authInfo_conRoleAdmin_esAdmin() {
        String json = "{\"username\":\"admin\",\"roles\":[\"ROLE_ADMIN\",\"FACTOR_PASSWORD\"]}";

        AuthInfo info = gson.fromJson(json, AuthInfo.class);

        assertEquals("admin", info.getUsername());
        assertTrue(info.isAdmin());
    }

    // Comprueba que un usuario con ROLE_USER no se reconoce como administrador
    @Test
    public void authInfo_conRoleUser_noEsAdmin() {
        String json = "{\"username\":\"user\",\"roles\":[\"ROLE_USER\",\"FACTOR_PASSWORD\"]}";

        assertFalse(gson.fromJson(json, AuthInfo.class).isAdmin());
    }

    // Comprueba que si no llegan roles, el usuario no se considera administrador
    @Test
    public void authInfo_sinRoles_noEsAdmin() {
        // Si el servidor no enviara roles, la app no debe dejar pasar
        assertFalse(gson.fromJson("{\"username\":\"x\"}", AuthInfo.class).isAdmin());
    }

    // Comprueba que la ruta de OSRM se convierte bien y que los puntos vienen como [longitud, latitud]
    @Test
    public void rutaDeOsrm_coordenadasEnOrdenLonLat() {
        String json = "{\"code\":\"Ok\",\"routes\":[{\"distance\":1830.5,\"duration\":1318.2,"
                + "\"geometry\":{\"coordinates\":[[-3.6243,37.1971],[-3.5995,37.1733]]}}]}";

        RouteResponse r = gson.fromJson(json, RouteResponse.class);
        RouteResponse.Route route = r.getRoutes().get(0);
        List<Double> primerPunto = route.getGeometry().getCoordinates().get(0);

        assertEquals("Ok", r.getCode());
        assertEquals(1830.5, route.getDistance(), DELTA);
        assertEquals(-3.6243, primerPunto.get(0), DELTA);
        assertEquals(37.1971, primerPunto.get(1), DELTA);
    }

    // ---------- Lo que ENVÍA la app ----------

    // Comprueba que el pedido se envía con el JSON exacto que espera POST /api/orders
    @Test
    public void pedido_seEnviaConElFormatoQueEsperaSpring() {
        OrderRequest request = new OrderRequest(Arrays.asList(
                new OrderItem(1L, 2),
                new OrderItem(3L, 1)));

        String json = gson.toJson(request);

        assertEquals("{\"items\":[{\"productId\":1,\"quantity\":2},{\"productId\":3,\"quantity\":1}]}", json);
    }

    // Comprueba que al crear un producto se envían nombre y precio, pero no el id
    @Test
    public void productoNuevo_seEnviaSinId() {
        // Al crear un producto el id lo asigna Spring
        String json = gson.toJson(new Product("Ratón", 6.20));

        assertFalse(json.contains("id"));
        assertTrue(json.contains("\"name\":\"Ratón\""));
        assertTrue(json.contains("\"price\":6.2"));
    }

    // Comprueba que un producto creado en la app no tiene id hasta que lo asigna el servidor
    @Test
    public void productoNuevo_tieneIdNull() {
        assertNull(new Product("Ratón", 6.20).getId());
    }
}