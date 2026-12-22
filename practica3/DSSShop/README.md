# DSSShop – Cliente Android para el catálogo REST

Práctica 3 de **Desarrollo de Sistemas Basados en Componentes y Servicios (DSS)** – Máster en Ingeniería Informática, Universidad de Granada, curso 2026–2027.

**Autora:** María Ramos Martínez

Aplicación Android (Java) que consume la API REST del backend Spring Boot de la Práctica 1. Permite consultar el catálogo, gestionar un carrito, hacer pedidos autenticados, localizar las tiendas en un mapa con indicaciones a pie y, para administradores, crear y borrar productos.

---

## Índice

1. [Funcionalidades](#funcionalidades)
2. [Requisitos](#requisitos)
3. [Dependencias](#dependencias)
4. [Instalación y ejecución](#instalación-y-ejecución)
5. [Credenciales de prueba](#credenciales-de-prueba)
6. [Estructura del proyecto](#estructura-del-proyecto)
7. [Endpoints utilizados](#endpoints-utilizados)
8. [Capturas de pantalla](#capturas-de-pantalla)

---

## Funcionalidades

| Punto del guion | Funcionalidad |
| --- | --- |
| 1–2. Catálogo | Lista de productos obtenida de `GET /api/products` con `RecyclerView` |
| 3. Carrito | Añadir y quitar productos; carrito en memoria (`ShoppingCart`, patrón Singleton); total calculado |
| 4. Checkout | Login con HTTP Basic y envío del pedido a `POST /api/orders`; el servidor calcula el total |
| 5. Mapa | Mapa de OpenStreetMap (osmdroid) con las tiendas de `GET /api/stores`, ubicación del usuario, tienda más cercana y ruta a pie (OSRM) |
| 6. Gestión de productos | Solo administradores: login, comprobación del rol (`GET /api/auth/me`), crear y borrar productos |
| 7. Pruebas | Pruebas funcionales de todas las pantallas (ver documentación de pruebas) |

---

## Requisitos

- **Android Studio** Rabbit 2 (o posterior).
- **Android SDK**: `minSdk` 26 (Android 8.0).
- **Backend**: proyecto Spring Boot de la Práctica 1 **actualizado** con los cambios de la Práctica 3 (ver abajo), escuchando en el puerto **8080**.
- Conexión a internet en el dispositivo (mapas y rutas).

### Cambios añadidos al backend (Práctica 1)

Para que la app funcione, el proyecto Spring de la P1 incluye estas clases nuevas (paquete `com.practica1`):

| Clase | Función |
| --- | --- |
| `dto/OrderItem`, `dto/OrderRequest`, `dto/OrderResponse` | Formato del pedido y de su respuesta |
| `service/OrderService` | Valida el pedido y calcula el total con los precios de la base de datos |
| `controller/OrderApiController` | `POST /api/orders` |
| `model/Store`, `repository/StoreRepo` | Entidad y repositorio de tiendas |
| `config/StoreDataLoader` | Crea 4 tiendas de ejemplo si la tabla está vacía |
| `controller/StoreRestController` | `GET /api/stores` |
| `controller/AuthRestController` | `GET /api/auth/me` (usuario y roles) |
| `config/SecurityConfig` (modificada) | Reglas de acceso de la API (ver [Endpoints](#endpoints-utilizados)) |

En `application.properties`: `spring.jpa.hibernate.ddl-auto=update` y `server.error.include-message=always`.

---

## Dependencias

Declaradas en `app/build.gradle.kts`:

| Dependencia | Versión | Uso |
| --- | --- | --- |
| `com.squareup.retrofit2:retrofit` | 2.11.0 | Cliente HTTP declarativo para la API REST |
| `com.squareup.retrofit2:converter-gson` | 2.11.0 | Conversión JSON ↔ objetos Java (Gson) |
| `androidx.recyclerview:recyclerview` | 1.4.0 | Listas de productos, carrito y gestión |
| `org.osmdroid:osmdroid-android` | 6.1.20 | Mapa de OpenStreetMap, marcadores, ubicación y rutas |

> **Nota sobre Google Maps:** en lugar de Google Maps API se ha usado **OpenStreetMap + osmdroid**, que no requiere API key, cuenta ni certificado. Así la app funciona en cualquier equipo sin configuración adicional. Las rutas se calculan con el servicio público **OSRM** (servidor FOSSGIS, perfil a pie).

Permisos (`AndroidManifest.xml`): `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`. Se usa `usesCleartextTraffic="true"` **solo para desarrollo** (el backend local va por HTTP).

---

## Instalación y ejecución

### 1. Arrancar el backend

1. Abrir el proyecto Spring de la P1 (actualizado) en STS o IntelliJ.
2. Ejecutar `Practica1Application` (o `./mvnw spring-boot:run`).
3. Comprobar en el navegador:
   - `http://localhost:8080/api/products` → lista de productos en JSON
   - `http://localhost:8080/api/stores` → 4 tiendas

### 2a. Ejecutar en el emulador (recomendado)

1. Abrir la carpeta del proyecto `DSSShop` en Android Studio y esperar a que termine **Gradle Sync**.
2. Seleccionar un emulador (p. ej. Pixel 8, API 35) y pulsar **Run ▶**.
3. **Ubicación del emulador:** por defecto el emulador está en California. Para probar el mapa, abrir **⋯ (Extended controls) → Location**, buscar *Granada* y pulsar **Set location**.

La app detecta automáticamente que se ejecuta en un emulador y usa la URL `http://10.0.2.2:8080/`.
 **Spring debe ejecutarse en el mismo PC que el emulador.**

### 2b. Ejecutar en un móvil físico (USB)

1. Activar en el móvil *Opciones de desarrollador* → *Depuración USB* y conectarlo por cable.
2. Redirigir el puerto 8080 del móvil al PC:
   ```bash
   adb reverse tcp:8080 tcp:8080
   ```
   (Hay que repetirlo si se desconecta el cable o se reinicia el móvil o el PC.)
3. Seleccionar el móvil en Android Studio y pulsar **Run**.

En un dispositivo físico la app usa `http://127.0.0.1:8080/`, que `adb reverse` redirige al backend del PC.

### Selección automática de la URL

`api/ApiClient.java` decide la URL base con `isEmulator()`:

| Dispositivo | URL base |
| --- | --- |
| Emulador | `http://10.0.2.2:8080/` |
| Móvil físico (con `adb reverse`) | `http://127.0.0.1:8080/` |

---

## Credenciales de prueba

Usuarios definidos en memoria en `SecurityConfig` del backend:

| Usuario | Contraseña | Rol | Puede |
| --- | --- | --- | --- |
| `user` | `user` | USER | Ver catálogo, carrito, mapa y hacer pedidos |
| `admin` | `admin` | ADMIN | Todo lo anterior + gestionar productos |

---

## Estructura del proyecto

```
app/src/main/
├── AndroidManifest.xml
├── java/es/ugr/dss/dssshop/
│   ├── MainActivity.java        # Catálogo y navegación (carrito, mapa, gestión)
│   ├── CartActivity.java        # Carrito y checkout
│   ├── MapActivity.java         # Mapa, tiendas, ubicación y rutas
│   ├── AdminActivity.java       # Gestión de productos (solo admin)
│   ├── adapter/
│   │   ├── ProductAdapter.java  # Filas del catálogo (botón Add)
│   │   └── CartAdapter.java     # Filas del carrito / gestión (botón Remove / Delete)
│   ├── api/
│   │   ├── ApiClient.java       # Retrofit hacia el backend Spring (URL automática)
│   │   ├── ProductApi.java      # GET / POST / DELETE de productos
│   │   ├── OrderApi.java        # POST de pedidos
│   │   ├── StoreApi.java        # GET de tiendas
│   │   ├── AuthApi.java         # GET usuario y roles
│   │   ├── AdminSession.java    # Credenciales del admin en memoria
│   │   ├── RoutingClient.java   # Retrofit hacia OSRM (rutas)
│   │   └── RoutingApi.java      # GET de ruta a pie
│   └── model/
│       ├── Product.java
│       ├── ShoppingCart.java    # Carrito (Singleton, en memoria)
│       ├── OrderItem.java, OrderRequest.java, OrderResponse.java
│       ├── Store.java
│       ├── AuthInfo.java
│       └── RouteResponse.java
└── res/layout/
    ├── activity_main.xml        # Catálogo
    ├── activity_cart.xml        # Carrito
    ├── activity_map.xml         # Mapa
    ├── activity_admin.xml       # Gestión de productos
    ├── item_product.xml         # Fila reutilizada (catálogo, carrito y gestión)
    └── dialog_checkout.xml      # Diálogo de usuario y contraseña
```

Organización por capas: **`model`** (datos), **`api`** (comunicación REST), **`adapter`** (datos → vistas) y las **Activities** (pantallas y lógica de interfaz).

---

## Endpoints utilizados

### Backend propio (Spring Boot, puerto 8080)

| Método | Endpoint | Acceso | Interfaz · método | Uso en la app |
| --- | --- | --- | --- | --- |
| GET | `/api/products` | Público | `ProductApi.getProducts()` | Catálogo y lista de gestión |
| POST | `/api/products` | ADMIN | `ProductApi.createProduct()` | Crear producto. Cuerpo: `{"name":"...","price":1.5}` → `201` |
| DELETE | `/api/products/{id}` | ADMIN | `ProductApi.deleteProduct()` | Borrar producto → `204` |
| POST | `/api/orders` | Usuario autenticado | `OrderApi.createOrder()` | Checkout. Cuerpo: `{"items":[{"productId":1,"quantity":2}]}` → `{"orderId":1,"status":"CONFIRMED","total":19.9}` |
| GET | `/api/stores` | Público | `StoreApi.getStores()` | Tiendas del mapa |
| GET | `/api/auth/me` | Usuario autenticado | `AuthApi.me()` | Comprobar credenciales y rol: `{"username":"admin","roles":["ROLE_ADMIN",...]}` |
 
El backend ofrece además `GET /api/products/{id}` (público) y `PUT /api/products/{id}` (ADMIN), heredados de la Práctica 1, que esta app no utiliza.

Autenticación: **HTTP Basic** (cabecera `Authorization: Basic …`). Códigos de error tratados en la app: `401` (credenciales incorrectas), `403` (sin permiso), `400` / `404` (pedido o producto inválido).

### Servicios externos

| Servicio | Endpoint | Uso |
| --- | --- | --- |
| OpenStreetMap (teselas) | `https://tile.openstreetmap.org/{z}/{x}/{y}.png` (lo gestiona osmdroid) | Imágenes del mapa |
| OSRM – FOSSGIS | `GET https://routing.openstreetmap.de/routed-foot/route/v1/driving/{lon,lat;lon,lat}?overview=full&geometries=geojson` | Ruta a pie hasta la tienda |

### Ejemplos con curl

```bash
curl http://localhost:8080/api/products
curl http://localhost:8080/api/stores
curl -u user:user -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"items":[{"productId":1,"quantity":2}]}'
curl -u admin:admin http://localhost:8080/api/auth/me
curl -u user:user -X DELETE http://localhost:8080/api/products/1   # -> 403
```

---

## Capturas de pantalla

| Catálogo | Carrito | Pedido confirmado |
| --- | --- | --- |
| ![Catálogo](docs/screenshots/01_catalogo.png) | ![Carrito](docs/screenshots/03_carrito.png) | ![Pedido](docs/screenshots/05_pedido_confirmado.png) |

| Mapa con tiendas | Ruta a pie | Gestión de productos |
| --- | --- | --- |
| ![Mapa](docs/screenshots/06_mapa_tiendas.png) | ![Ruta](docs/screenshots/07_mapa_ruta.png) | ![Gestión](docs/screenshots/09_admin_gestion.png) |

