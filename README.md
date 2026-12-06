# Vinilo para Android

Reproductor de música local para Android, con el mismo diseño minimalista que
[Vinilo para iOS](https://github.com/reynaldoaleman082-rgb/vinilo). Proyecto
separado: no comparte código ni CI con la versión de iPhone/iPad.

**Estado:** 1.1.0. Interfaz con la estética de iOS: títulos grandes, listas
planas con separadores finos, deslizar para ocultar, mini reproductor flotante,
controles planos y ajustes agrupados. Elige una carpeta con el selector de
Android, escanea MP3,
M4A, AAC, FLAC, WAV, OGG y OPUS, lee metadatos y carátulas, y permite buscar por
título, artista o álbum. Reproduce con cola, aleatorio y repetir, sigue sonando
en segundo plano con notificación y controles del sistema, y ofrece mini
reproductor, pantalla completa, álbumes con detalle y ajustes. Las canciones se
pueden ocultar de la lista sin tocar los archivos, con deshacer y restauración.

## Decisiones del proyecto

- **Android 8.0 (API 26) como mínimo.**
- **Repositorio separado** de la app de iOS.
- **Carpeta elegida por el usuario**, no una copia dentro de la app: se usa el
  selector de carpetas del sistema (Storage Access Framework) y se conserva el
  permiso de lectura. Los archivos no se mueven ni se duplican. Si la carpeta se
  borra, se mueve o se revoca el permiso, hay que volver a elegirla.
- **Actualizaciones manuales**: se descarga el APK nuevo desde GitHub Releases y
  se instala encima. Sin Obtainium y sin Google Play.
- **Firma estable**: todas las versiones usan la misma clave, así la
  actualización conserva los datos y no obliga a desinstalar. La clave vive
  fuera del repo y en los secretos de GitHub.

## Instalar en el teléfono

1. Abrir la página de [Releases](https://github.com/reynaldoaleman082-rgb/vinilo-android/releases).
2. Descargar `Vinilo.apk` en el teléfono.
3. Abrirlo y permitir la instalación desde esa aplicación si Android lo pide.
4. Para actualizar, repetir con el APK nuevo: se instala encima de la versión
   anterior.

La primera vez que reproduzcas algo, Android pedirá permiso para mostrar
notificaciones. Sin él la música suena igual, pero no se ve el control en la
notificación.

## Compilar

El CI usa Java 17, Gradle 8.9 y el SDK 35. En local, con el SDK de Android y las
variables de firma:

```bash
export VINILO_KEYSTORE=/ruta/vinilo-release.keystore
export VINILO_KEYSTORE_PASSWORD=...
export VINILO_KEY_ALIAS=vinilo
export VINILO_KEY_PASSWORD=...
gradle :app:assembleRelease
```

Sin las variables de firma, el build de release usa la clave de depuración. Ese
APK sirve para probar, pero no para actualizar una instalación anterior.

Secretos del repositorio: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`,
`KEY_PASSWORD`.

## Estructura

```text
app/src/main/java/com/rey/vinilo/
  MainActivity.kt
  data/       carpeta guardada, caché de metadatos y escáner SAF
  domain/     Track, álbumes, búsqueda, tiempos y canciones ocultas (con tests)
  playback/   servicio Media3, cola y estado del reproductor
  ui/         navegación, tema, biblioteca, álbumes, reproductor y ajustes
app/src/main/res/       textos, tema del sistema, iconos
.github/workflows/      tests, compilación y release del APK
```

La app no pide permiso de almacenamiento: usa el selector de carpetas del
sistema y conserva el permiso de lectura que Android concede a esa carpeta.
