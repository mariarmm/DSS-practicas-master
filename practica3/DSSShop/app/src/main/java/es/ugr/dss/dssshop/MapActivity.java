package es.ugr.dss.dssshop;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.api.RoutingClient;
import es.ugr.dss.dssshop.model.RouteResponse;
import es.ugr.dss.dssshop.model.Store;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pantalla con un mapa interactivo de OpenStreetMap (biblioteca osmdroid)
 * que muestra las tiendas de Granada y la ubicación del usuario.
 *
 * El mapa se compone de imágenes de 256x256 px que osmdroid
 * descarga de los servidores de OpenStreetMap según la zona y el zoom.
 * Encima se dibujan capas: marcadores, rutas, ubicación...
 */
public class MapActivity extends AppCompatActivity {

    // Posición inicial mientras llegan las tiendas de Spring
    private static final GeoPoint GRANADA = new GeoPoint(37.1773, -3.5986);

    private MapView map;
    private TextView txtStoreAddress;

    // Capa de osmdroid para dibujar el punto azul de la ubicación del usuario
    private MyLocationNewOverlay myLocationOverlay;

    // Tiendas recibidas de Spring
    private final List<Store> stores = new ArrayList<>();

    // Tienda elegida al pulsar su marcador (si es null se usa la más cercana)
    private Store selectedStore;

    // Línea de la ruta dibujada
    private Polyline routeLine;

    // Lanzador del diálogo de permisos. Android muestra la ventana y, cuando el usuario responde, se ejecuta este callback.
    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean granted =
                        Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                                || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                if (granted) {
                    enableMyLocation();
                } else {
                    // Sin permiso la app sigue funcionando: solo no se ve el punto azul
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configuración de osmdroid antes de crear el mapa:
        //  load indica dónde guardar la caché de las imágenes
        //  User-Agent para identificar la app
        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osmdroid", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_map);

        txtStoreAddress = findViewById(R.id.txtStoreAddress);

        map = findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);  // estilo de mapa estándar de OSM
        map.setMultiTouchControls(true);

        // Posición inicial
        map.getController().setZoom(14.0);
        map.getController().setCenter(GRANADA);

        Button btnBack = findViewById(R.id.btnBackFromMap);
        btnBack.setOnClickListener(v -> finish());

        // Botón "My location" que centra el mapa en la ubicación del usuario
        Button btnMyLocation = findViewById(R.id.btnMyLocation);
        btnMyLocation.setOnClickListener(v -> centerOnUser());

        // Botón "Directions", ruta a pie hasta la tienda
        Button btnDirections = findViewById(R.id.btnDirections);
        btnDirections.setOnClickListener(v -> requestRoute());

        // Pide las tiendas a Spring
        loadStores();

        // Al abrir el mapa, activa la ubicación o pide el permiso
        if (hasLocationPermission()) {
            enableMyLocation();
        } else {
            requestLocationPermission();
        }
    }

    // GET /api/stores (asíncrono, igual que los productos)
    private void loadStores() {
        ApiClient.getStoreApi().getStores().enqueue(new Callback<List<Store>>() {
            @Override
            public void onResponse(Call<List<Store>> call, Response<List<Store>> response) {
                if (!response.isSuccessful() || response.body() == null || response.body().isEmpty()) {
                    txtStoreAddress.setText("No stores available (HTTP " + response.code() + ")");
                    return;
                }
                stores.clear();
                stores.addAll(response.body());
                showStoresOnMap();
                updateNearestStore();   // por si la ubicación llegó antes que las tiendas
            }

            @Override
            public void onFailure(Call<List<Store>> call, Throwable t) {
                txtStoreAddress.setText("Could not load stores: " + t.getMessage());
            }
        });
    }

    // Un marcador por tienda y zoom para que se vean todas
    private void showStoresOnMap() {
        List<GeoPoint> points = new ArrayList<>();

        for (Store s : stores) {
            GeoPoint p = new GeoPoint(s.getLatitude(), s.getLongitude());
            points.add(p);

            Marker marker = new Marker(map);
            marker.setPosition(p);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(s.getName());       // se ve al pulsar el marcador
            marker.setSnippet(s.getAddress());

            // Al pulsar el marcador, esa tienda queda seleccionada como destino del botón "Directions"
            marker.setOnMarkerClickListener((m, mapView) -> {
                selectedStore = s;
                m.showInfoWindow();
                txtStoreAddress.setText("Selected: " + s.getName() + " · tap Directions");
                return true;
            });

            map.getOverlays().add(marker);
        }

        txtStoreAddress.setText(stores.size() + " stores in Granada");

        // Ajustar el zoom al rectángulo que contiene todas las tiendas.
        // map.post(...) espera a que el mapa tenga tamaño en pantalla;
        // 100 = margen en píxeles para que los marcadores no queden pegados al borde.
        if (points.size() > 1) {
            BoundingBox box = BoundingBox.fromGeoPoints(points);
            map.post(() -> map.zoomToBoundingBox(box, true, 100));
        } else {
            map.getController().setCenter(points.get(0));
        }
        map.invalidate();   // redibujar el mapa con los nuevos marcadores
    }

    // Busca la tienda más cercana al usuario y la escribe debajo del nombre con su distancia.
    // Se llama desde dos sitios (al llegar las tiendas y al llegar la ubicación)
    // porque son dos peticiones asíncronas y no se sabe cuál termina antes.
    private void updateNearestStore() {
        if (myLocationOverlay == null || stores.isEmpty()) return;
        GeoPoint me = myLocationOverlay.getMyLocation();
        if (me == null) return;


        Store nearest = findNearestStore(me);
        double km = me.distanceToAsDouble(new GeoPoint(nearest.getLatitude(), nearest.getLongitude())) / 1000.0;
        txtStoreAddress.setText(String.format(Locale.getDefault(),
                "Nearest: %s · %.1f km from you", nearest.getName(), km));
    }

    // Devuelve la tienda más cercana a un punto
    private Store findNearestStore(GeoPoint me) {
        Store nearest = null;
        double best = Double.MAX_VALUE;
        for (Store s : stores) {
            double d = me.distanceToAsDouble(new GeoPoint(s.getLatitude(), s.getLongitude()));
            if (d < best) {
                best = d;
                nearest = s;
            }
        }
        return nearest;
    }

    // Pide a OSRM la ruta desde el usuario hasta la tienda seleccionada (o la más cercana si no se ha pulsado ningún marcador)
    private void requestRoute() {
        if (!hasLocationPermission()) {
            requestLocationPermission();
            return;
        }
        GeoPoint me = (myLocationOverlay != null) ? myLocationOverlay.getMyLocation() : null;
        if (me == null) {
            Toast.makeText(this, "Searching your location...", Toast.LENGTH_SHORT).show();
            return;
        }
        if (stores.isEmpty()) {
            Toast.makeText(this, "Stores not loaded yet", Toast.LENGTH_SHORT).show();
            return;
        }

        Store target = (selectedStore != null) ? selectedStore : findNearestStore(me);

        // Se indican las coordenadas en el formato correcto para OSRM
        String coords = String.format(Locale.US, "%f,%f;%f,%f",
                me.getLongitude(), me.getLatitude(),
                target.getLongitude(), target.getLatitude());

        txtStoreAddress.setText("Calculating route to " + target.getName() + "...");

        RoutingClient.getRoutingApi().getRoute(coords, "full", "geojson")
                .enqueue(new Callback<RouteResponse>() {
                    @Override
                    public void onResponse(Call<RouteResponse> call, Response<RouteResponse> response) {
                        RouteResponse body = response.body();
                        if (!response.isSuccessful() || body == null || !"Ok".equals(body.getCode())
                                || body.getRoutes() == null || body.getRoutes().isEmpty()) {
                            txtStoreAddress.setText("No route found to " + target.getName());
                            return;
                        }
                        drawRoute(body.getRoutes().get(0), target);
                    }

                    @Override
                    public void onFailure(Call<RouteResponse> call, Throwable t) {
                        txtStoreAddress.setText("Routing service error: " + t.getMessage());
                    }
                });
    }

    // Dibuja la ruta como una línea azul y muestra distancia y tiempo
    private void drawRoute(RouteResponse.Route route, Store target) {
        // Convierte [lon, lat] de OSRM en GeoPoint(lat, lon) de osmdroid
        List<GeoPoint> points = new ArrayList<>();
        for (List<Double> c : route.getGeometry().getCoordinates()) {
            points.add(new GeoPoint(c.get(1), c.get(0)));
        }

        // Elimina la ruta anterior
        if (routeLine != null) {
            map.getOverlays().remove(routeLine);
        }

        routeLine = new Polyline(map);
        routeLine.setPoints(points);
        routeLine.getOutlinePaint().setColor(Color.BLUE);
        routeLine.getOutlinePaint().setStrokeWidth(10f);

        map.getOverlays().add(0, routeLine);

        // Zoom para que se vea la ruta entera
        map.zoomToBoundingBox(routeLine.getBounds(), true, 100);
        map.invalidate();

        txtStoreAddress.setText(String.format(Locale.getDefault(),
                "Walking to %s: %.1f km · %d min",
                target.getName(), route.getDistance() / 1000.0,
                Math.round(route.getDuration() / 60.0)));
    }

    // Comprueba si el usuario ya ha concedido algún permiso de ubicación
    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    //
    private void requestLocationPermission() {
        locationPermissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    // Crea la capa del punto azul y empieza a recibir la ubicación
    private void enableMyLocation() {
        if (myLocationOverlay == null) {
            // GpsMyLocationProvider escucha el GPS y la red del móvil
            myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), map);
            map.getOverlays().add(myLocationOverlay);
        }
        myLocationOverlay.enableMyLocation();

        // Cuando llegue la primera ubicación calcula la distancia.
        // Ese aviso llega en otro hilo, así que vuelve al hilo principal con runOnUiThread para tocar la pantalla.
        myLocationOverlay.runOnFirstFix(() -> runOnUiThread(this::updateNearestStore));
    }

    // Botón "My location", que mueve el mapa hasta el usuario
    private void centerOnUser() {
        if (!hasLocationPermission()) {
            requestLocationPermission();
            return;
        }
        GeoPoint me = (myLocationOverlay != null) ? myLocationOverlay.getMyLocation() : null;
        if (me == null) {
            Toast.makeText(this, "Searching your location...", Toast.LENGTH_SHORT).show();
            return;
        }
        map.getController().animateTo(me);   // desplazamiento animado
        updateNearestStore();   // Refresca la tienda más cercana por si el usuario no se ha movido
    }

    // Cuando la pantalla pasa a primer plano o deja de verse, libera recursos
    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
        if (myLocationOverlay != null) myLocationOverlay.enableMyLocation();
    }

    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
        if (myLocationOverlay != null) myLocationOverlay.disableMyLocation();
    }
}