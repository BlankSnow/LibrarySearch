# LibrarySearch 📚

Aplicación Android desarrollada como prueba técnica siguiendo principios de **Clean Architecture**, **Multimódulo** y las mejores prácticas de **Modern Android Development (MAD)**.

La aplicación permite buscar libros en tiempo real mediante la API pública de **Open Library**, ofreciendo una pantalla de búsqueda con filtrado y vista de detalle completa.

---

## 🛠️ Stack Tecnológico

- **Lenguaje:** Kotlin 2.1.0
- **UI:** Jetpack Compose + Material 3 + Navigation Compose
- **Inyección de Dependencias:** Koin 4.0.2 (`dataModule`, `domainModule`, `uiModule`)
- **Red & Serialización:** Retrofit 2.11 + OkHttp 4.12 + Kotlinx Serialization
- **Carga de Imágenes:** Coil Compose 2.7.0
- **Asincronía & Estado:** Kotlin Coroutines + `StateFlow`
- **Testing:** JUnit 4 + Kotlinx Coroutines Test + Turbine

---

## 📐 Arquitectura Multimódulo (Clean Architecture)

El proyecto está estructurado en 4 módulos desacoplados para garantizar la separación de responsabilidades y facilidad de testeo:

```text
├── :app       -> Punto de entrada, Application, MainActivity e inicialización del grafo Koin.
├── :domain    -> Módulo Kotlin JVM puro. Modelos de dominio (Book), interfaz de repositorio y caso de uso.
├── :data      -> Módulo Android/Kotlin. DTOs, Mappers, API Retrofit, caché en memoria TTL y repositorio.
└── :ui        -> Módulo Android/Compose. ViewModels, UiState, componentes UI, pantallas y navegación.
```

---

## 💡 Decisiones Técnicas Destacadas

### 1. Modelado de Estado de UI con `sealed interface`
- La interfaz de usuario se modela mediante la `sealed interface SearchUiState` con 4 estados mutuamente excluyentes (`Empty`, `Loading`, `Success` y `Error`).
- Elimina los estados imposibles en tiempo de compilación y permite un renderizado exhaustivo con `when (uiState)` en Jetpack Compose.

### 2. Manejo de Concurrencia, Debounce y Cancelación
- **Debounce de 300 ms:** Se aplica un retardo inteligente (`delay(300L)`) en el `SearchViewModel` mientras el usuario teclea. Solo se ejecuta la llamada a la red cuando el usuario deja de escribir, reduciendo drásticamente las peticiones innecesarias.
- **Cancelación Explícita (`searchJob?.cancel()`):** Cada nuevo cambio en la consulta cancela explícitamente la corrutina previa, evitando condiciones de carrera (*Race Conditions*).
- **Validación de Longitud Mínima (3 Caracteres):** La API de Open Library rechaza consultas de menos de 3 caracteres con un error HTTP 422. El `SearchBooksUseCase` intercepta y previene estas llamadas en el dominio.

### 3. Caché en Memoria con TTL (3 minutos)
- **Normalización de Claves:** Las consultas se almacenan bajo clave normalizada (`trim().lowercase()`).
- **Inyección de Reloj (`TimeProvider`):** Se inyecta una interfaz funcional para consultar el tiempo actual, haciendo deterministas y sencillos los tests de caducidad de caché.
- **Limpieza Oportunista (*Opportunistic Cleanup*):** En cada lectura/escritura (`get`/`put`) se purgan automáticamente las entradas que superen el TTL (3 minutos configurable), evitando fugas de memoria sin necesidad de hilos en segundo plano.

### 4. Testing
- **Estrategia de Fakes:** Se prefieren **Fake Repositories/APIs** frente a librerías de mocks para evitar problemas conocidos de bytecode/reflection con `kotlin.Result` (`value class`).
- **Tests con Turbine:** Verificación paso a paso de las emisiones de `StateFlow` en el `SearchViewModel`.

### 5. Localización y Manejo de Errores
- Textos extraídos en archivos de recursos `strings.xml`. Soporte multiidioma para **Español (por defecto)** e **Inglés (`values-en`)**.
- Mapeo de excepciones de red (`UnknownHostException`, `IOException`) a IDs de recursos (`R.string.error_network`), garantizando mensajes amigables y localizados sin cadenas hardcodeadas en el ViewModel.

---

## 🌐 API Utilizada

- **Endpoint de búsqueda:** `https://openlibrary.org/search.json?q={query}&fields=key,title,author_name,first_publish_year,publisher,number_of_pages_median,cover_i`
- **Imágenes de portada:** `https://covers.openlibrary.org/b/id/{cover_i}-M.jpg`

---

## 🚀 Cómo Ejecutar el Proyecto

### Requisitos previos
- Android Studio Ladybug / Panda o superior
- JDK 17 (o Java 11 target)
- Dispositivo o Emulador con Android 12+ (minSdk 31)

### Compilación y ejecución de la App
```bash
./gradlew :app:assembleDebug
```

### Ejecución de la Suite Completa de Tests
```bash
./gradlew test
```
