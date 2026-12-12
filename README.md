# Directorio y Quehacer CENAMAD

Aplicación móvil Android desarrollada para el Centro Nacional de Excelencia para la
Industria de la Madera (CENAMAD). Además del directorio de investigadores, permite
explorar el quehacer científico y tecnológico del centro y utilizar herramientas
móviles de apoyo en terreno sin conexión.

Proyecto de la asignatura DSY1105 – Desarrollo de Aplicaciones Móviles, Duoc UC.
Los datos de investigadores, proyectos, publicaciones y transferencias son ficticios.

## Integrantes
- Diego Silva
- Cristian Retamales
- Joaquín Rodriguez

## Funcionalidades
- Inicio de sesión con persistencia local, validación de campos y contraseña guardada como hash (SHA-256)
- Registro de usuarios con validación de cada campo y modal de confirmación
- **Inicio (Investigadores):** listado con buscador por nombre, filtro por línea de investigación, modal con sus proyectos y contacto directo por correo
- **Quehacer CENAMAD:**
  - **Indicadores y visualización de resultados:** resumen de proyectos, publicaciones y barras de resultados por línea de investigación
  - **Proyectos I+D:** buscador, filtro por línea, porcentaje de avance y código ANID
  - **Publicaciones científicas:** artículos WoS / Scopus con autores, revista, resumen y DOI
  - **Transferencia tecnológica:** patentes, licencias y pilotos con nivel de madurez **TRL (1 a 9)** y aliado industrial
- **Terreno (Diferenciadores móviles):**
  - **Bitácora offline con cámara:** registro local en Room de observaciones y fotos en obra o bosque sin depender de internet
  - **Calculadora móvil de carbono ($\text{CO}_2$):** estima el carbono almacenado en madera vs. hormigón según los $\text{m}^2$ y permite compartir el cálculo
- **Mi Perfil:** foto tomada desde la cámara, datos del usuario conectado y cierre de sesión con confirmación

## Tecnologías
- Kotlin + Jetpack Compose
- Arquitectura MVVM
- Retrofit + Xano (con respaldo local en Room sin conexión)
- Room + KSP
- Navigation Compose
- JUnit + Coroutines Test (pruebas unitarias)

## Estructura del proyecto
| Carpeta | Contenido |
|---|---|
| `model` | Tablas de Room, DAO, base de datos, datos iniciales y estados de las pantallas |
| `network` | Cliente Retrofit y servicio de la API en Xano |
| `repository` | Acceso a los datos (Xano + Room), sesión y validaciones de formularios |
| `viewmodel` | Lógica y estado de cada pantalla |
| `ui` | Pantallas en Compose y barra de navegación inferior |
| `ui/theme` | Colores institucionales y tipografía |

## Cómo ejecutar
1. Clonar el repositorio y abrirlo en Android Studio.
2. Esperar a que termine la sincronización de Gradle.
3. Ejecutar en un emulador o dispositivo con Android 7.0 o superior.

**Usuario de prueba:** `demo@cenamad.cl` / `Demo1234`

## Flujo de trabajo en Git
Cada integrante trabaja en su rama (`dev/nombre`) y los cambios se integran
a `develop` mediante Pull Requests. La versión final se lleva a `main`.
