package es.ugr.dss.dssshop.api;
import android.os.Build;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
public class ApiClient {
    // Emulador de Android Studio: 10.0.2.2
    private static final String EMULATOR_URL = "http://10.0.2.2:8080/";

    // Móvil físico por USB tras ejecutar: adb reverse tcp:8080 tcp:8080
    // (el localhost del móvil se redirige al localhost del PC)
    private static final String DEVICE_URL = "http://127.0.0.1:8080/";

    // Se elige la URL según dónde se esté ejecutando la app
    private static final String BASE_URL = isEmulator() ? EMULATOR_URL : DEVICE_URL;

    private static final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    // Detecta el emulador oficial (Pixel 8 API 35 usa hardware "ranchu" y producto "sdk_gphone...")
    private static boolean isEmulator() {
        return Build.HARDWARE.contains("ranchu")
                || Build.HARDWARE.contains("goldfish")
                || Build.PRODUCT.contains("sdk")
                || Build.FINGERPRINT.startsWith("generic")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for");
    }

    public static ProductApi getProductApi() {
        return retrofit.create(ProductApi.class);
    }

    public static OrderApi getOrderApi() {
        return retrofit.create(OrderApi.class);
    }

    public static StoreApi getStoreApi() {
        return retrofit.create(StoreApi.class);
    }

    public static AuthApi getAuthApi() {
        return retrofit.create(AuthApi.class);
    }
}