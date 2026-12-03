<p align="center">
  <img src="app/src/main/res/drawable-nodpi/qpiquelogo1_logo.png" width="170" alt="Qpique Mobile" />
</p>

<h1 align="center">Qpique Mobile</h1>

<p align="center">
  Aplicación Android para el punto de venta y la gestión de inventario de una casa de pesca.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Material%203-UI-6750A4" alt="Material 3" />
  <img src="https://img.shields.io/badge/Retrofit-REST%20API-48B983" alt="Retrofit" />
</p>

## Descripción

**Qpique Mobile** es una aplicación Android nativa desarrollada en Kotlin para administrar las operaciones diarias de un local de pesca. Permite registrar ventas, controlar el stock, gestionar productos, categorías, clientes y usuarios, y consultar un resumen del día desde el celular, una tablet o una pantalla grande.

La aplicación consume una API REST externa desarrollada con ASP.NET Core y PostgreSQL, autenticada mediante JWT y con permisos según el rol del usuario.

## Funcionalidades

### Acceso y roles

- Inicio de sesión con email/usuario y contraseña.
- Registro de nuevas cuentas.
- Persistencia de sesión mediante token JWT en `SharedPreferences`.
- Roles de **Administrador**, **Empleado** y estado **Sin rol**.
- El menú de administración se oculta para usuarios sin permisos.
- Los usuarios sin rol quedan en una pantalla de espera hasta que un administrador les asigne uno.

### Inicio / Dashboard

- Resumen de las ventas del día.
- Total vendido, cantidad de operaciones, artículos vendidos y ticket promedio.
- Últimas ventas registradas.
- Alertas de productos con stock bajo.
- Accesos rápidos para escanear un producto o ingresar stock.

### Ventas

- Carrito de compra con selección de productos y cantidades.
- Selección y cambio de cliente.
- Confirmación de venta con cálculo automático del total.
- Métodos de pago disponibles:
  - **Efectivo**
  - **MercadoPago**
  - **Tarjeta**
- Edición de ventas existentes, incluyendo productos y método de pago.
- Eliminación de ventas con reposición automática de stock desde el backend.
- Historial paginado con búsqueda y filtro por fecha.
- Detalle desplegable de los productos de cada venta.

### Productos y categorías

- Listado paginado de productos con búsqueda y filtro por categoría.
- Creación y edición de productos con imagen, precio, stock y categoría.
- Eliminación de productos.
- Gestión de categorías con nombre e imagen.
- Visualización y descarga del código de barras de cada producto.

### Clientes

- Listado paginado con búsqueda.
- Creación, edición y eliminación de clientes.
- Selección rápida de un cliente para asociarlo a una venta.

### Inventario

- Detección de productos con stock bajo o sin stock.
- Filtros por estado del inventario.
- Reposición de stock desde la app.

### Escaneo de códigos de barras

- Lectura de códigos **Code 128** con cámara.
- Integración con CameraX y ML Kit.
- Búsqueda automática del producto y agregado directo al carrito.
- Generación de códigos de barras con ZXing.
- Guardado del código de barras en la galería.

### Perfil y configuración

- Consulta y edición de datos del perfil.
- Cambio de imagen de avatar.
- Visualización del rol y del servidor configurado.
- Configuración de la URL del backend desde la pantalla de login.
- Cierre de sesión.

### Interfaz

- Diseño con **Material 3**.
- Tema claro y oscuro.
- Navegación inferior en teléfonos.
- Menú lateral en tablets (`w600dp`).
- Menú lateral fijo en pantallas grandes (`w1240dp`).

## Stack tecnológico

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin |
| Plataforma | Android nativo, `minSdk 24`, `compileSdk/targetSdk 36` |
| UI | Material 3, View Binding, layouts responsivos |
| Navegación | AndroidX Navigation Component |
| Estado | ViewModel + LiveData |
| Red | Retrofit 2 + Gson + OkHttp |
| Imágenes remotas | Glide |
| Escaneo de códigos | CameraX + ML Kit Barcode Scanning |
| Generación de códigos | ZXing |
| Build | Gradle Kotlin DSL, AGP 9.5.3 |
| Autenticación | JWT Bearer Token |

## Arquitectura

La app sigue una arquitectura basada en **MVVM**, separando la interfaz, el estado y el acceso a datos:

```text
LoginActivity / MainActivity
          │
       Fragments
          │ observan LiveData
       ViewModels
          │
   ApiClient (Retrofit)
          │ HTTP + JWT
   API Qpique (ASP.NET Core + PostgreSQL)
```

- Los **Fragments** contienen la lógica de presentación y navegación.
- Los **ViewModels** mantienen el estado y ejecutan las operaciones asincrónicas.
- **ApiClient** centraliza la configuración de Retrofit, el manejo del token, la URL del servidor y los endpoints de la API.
- Algunos ViewModels se comparten a nivel de actividad, por ejemplo el carrito y la venta en curso.

## Estructura del proyecto

```text
QpiqueMobile/
├── app/
│   └── src/main/
│       ├── java/com/example/qpiqueapp/
│       │   ├── modelo/        # Modelos y DTOs de la API
│       │   ├── request/       # ApiClient y definición de endpoints Retrofit
│       │   ├── ui/            # Pantallas y ViewModels organizados por módulo
│       │   ├── util/          # Utilidades de códigos de barras
│       │   └── MainActivity.kt
│       └── res/
│           ├── layout/        # Layouts base para teléfonos
│           ├── layout-w600dp/ # Variantes para tablets
│           ├── layout-w1240dp/# Variantes para pantallas grandes
│           ├── navigation/    # Grafo de navegación
│           ├── values/        # Strings, colores, estilos y dimensiones
│           └── values-night/  # Tema oscuro
├── gradle/
│   └── libs.versions.toml     # Catálogo de versiones
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Requisitos

- Android Studio con el JDK incluido.
- Android SDK 36.
- Un emulador o dispositivo Android con Android 7.0 (API 24) o superior.
- El backend de Qpique en ejecución y accesible desde el dispositivo.
- Para el escaneo de códigos: cámara y permiso de cámara.

## Configuración y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/Nahuel1798/QpiqueMobile.git
cd QpiqueMobile
```

### 2. Abrir el proyecto

Abrí la carpeta del proyecto con Android Studio y esperá a que finalice la sincronización de Gradle.

Si es necesario, verificá que `local.properties` apunte al SDK local:

```properties
sdk.dir=/ruta/a/Android/Sdk
```

### 3. Iniciar el backend

La app necesita la API de Qpique ejecutándose en el puerto `5210` y escuchando en la red local, por ejemplo:

```text
0.0.0.0:5210
```

### 4. Configurar el servidor en la app

En la pantalla de login, tocá la opción **Servidor** e ingresá la URL correspondiente:

| Entorno | URL |
|---|---|
| Emulador Android | `http://10.0.2.2:5210/` |
| Dispositivo físico en la misma Wi-Fi | `http://IP-DE-LA-PC:5210/` |

La URL se guarda en `SharedPreferences` y se reutiliza en los siguientes inicios de sesión.

### 5. Compilar y ejecutar

```bash
# Compilar el APK de debug
./gradlew :app:assembleDebug

# Instalar en un emulador o dispositivo conectado
./gradlew :app:installDebug
```

En Windows:

```bat
gradlew.bat :app:assembleDebug
```

El APK generado se encuentra en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Flujo principal de una venta

1. Escanear el código de barras de un producto o agregarlo desde el listado.
2. Revisar el carrito y seleccionar un cliente.
3. Confirmar la compra.
4. Elegir el método de pago: efectivo, MercadoPago o tarjeta.
5. Registrar la venta.
6. El backend descuenta el stock y la venta aparece en el historial.

## API principal consumida

Todas las rutas protegidas se envían con el encabezado:

```http
Authorization: Bearer <token>
```

| Recurso | Endpoints principales |
|---|---|
| Autenticación | `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/auth/me`, `PUT /api/auth/profile` |
| Productos | `GET /api/ProductosApi/Filtrados`, `POST /api/ProductosApi`, `PUT /api/ProductosApi/Editar/{id}`, `DELETE /api/ProductosApi/Eliminar/{id}` |
| Categorías | `GET /api/CategoriasApi`, `POST /api/CategoriasApi`, `PUT /api/CategoriasApi/{id}`, `DELETE /api/CategoriasApi/{id}` |
| Clientes | `GET /api/ClientesApi/Paginado`, `POST /api/ClientesApi`, `PUT /api/ClientesApi/{id}`, `DELETE /api/ClientesApi/{id}` |
| Ventas | `GET /api/VentasApi/Filtradas`, `POST /api/VentasApi`, `PUT /api/VentasApi/{id}`, `DELETE /api/VentasApi/{id}` |
| Usuarios | `GET /api/RolesApi/Usuarios`, `GET /api/RolesApi/{id}`, `PUT /api/RolesApi/{id}`, `DELETE /api/RolesApi/{id}` |

## Notas técnicas

- Los métodos de pago se envían a la API con los valores exactos `Efectivo`, `MercadoPago` y `Tarjeta`.
- La sesión se almacena localmente con `SharedPreferences`; cerrar sesión elimina el token y el rol.
- La app permite tráfico HTTP en texto plano para facilitar las pruebas contra un backend local. Para producción se recomienda usar HTTPS y desactivar `usesCleartextTraffic`.
- El backend es un proyecto independiente y no forma parte de este repositorio.
- La app usa `viewBinding` para acceder a las vistas de forma segura.

## Estado del proyecto

Proyecto Android funcional en desarrollo, con soporte para operaciones de punto de venta, inventario y administración desde dispositivos móviles y tablets.
