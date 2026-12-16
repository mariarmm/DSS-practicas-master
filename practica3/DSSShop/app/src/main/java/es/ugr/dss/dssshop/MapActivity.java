package es.ugr.dss.dssshop;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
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
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.Locale;

/**
 * Pantalla con un mapa interactivo de OpenStreetMap (biblioteca osmdroid)
 * que muestra la ubicación de la tienda en Granada.
 *
 * El mapa se compone de imágenes de 256x256 px que osmdroid
 * descarga de los servidores de OpenStreetMap según la zona y el zoom.
 * Encima se dibujan capas: marcadores, rutas, ubicación...
 */
public class MapActivity extends AppCompatActivity {

    // Coordenadas de la tienda (latitud, longitud)
    private static final GeoPoint STORE_LOCATION = new GeoPoint(37.198143, -3.629491);
    private static final String STORE_ADDRESS = "Edificio Auxiliar ETSIIT, Granada";

    private MapView map;
    private TextView txtStoreAddress;

    // Capa de osmdroid para dibujar el punto azul de la ubicación del usuario
    private MyLocationNewOverlay myLocationOverlay;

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

        // Configuración de osmdroid ANTES de crear el mapa:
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
        map.getController().setZoom(16.0);
        map.getController().setCenter(STORE_LOCATION);

        // Marcador de la tienda
        Marker storeMarker = new Marker(map);
        storeMarker.setPosition(STORE_LOCATION);
        storeMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        storeMarker.setTitle("DSSShop Granada");
        storeMarker.setSnippet(STORE_ADDRESS);
        map.getOverlays().add(storeMarker);

        Button btnBack = findViewById(R.id.btnBackFromMap);
        btnBack.setOnClickListener(v -> finish());

        // Botón "My location" que centra el mapa en la ubicación del usuario
        Button btnMyLocation = findViewById(R.id.btnMyLocation);
        btnMyLocation.setOnClickListener(v -> centerOnUser());

        // Al abrir el mapa, activar la ubicación o pedir el permiso
        if (hasLocationPermission()) {
            enableMyLocation();
        } else {
            requestLocationPermission();
        }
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
        // Ese aviso llega en otro hilo, así que
        // volvemos al hilo principal con runOnUiThread para tocar la pantalla.
        myLocationOverlay.runOnFirstFix(() -> runOnUiThread(this::showDistanceToStore));
    }

    // Escribe la distancia del usuario a la tienda debajo del nombre
    private void showDistanceToStore() {
        GeoPoint me = myLocationOverlay.getMyLocation();
        if (me == null) return;
        double km = me.distanceToAsDouble(STORE_LOCATION) / 1000.0;
        txtStoreAddress.setText(String.format(Locale.getDefault(),
                "%s · %.1f km from you", STORE_ADDRESS, km));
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