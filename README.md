# Vinilo para Android

Reproductor de música local para Android, con el mismo diseño minimalista que
[Vinilo para iOS](https://github.com/reynaldoaleman082-rgb/vinilo). Proyecto
separado: no comparte código ni CI con la versión de iPhone/iPad.

**Estado:** Hito 1. La pestaña Canciones permite elegir una carpeta con el
selector de Android, escanea MP3, M4A, AAC, FLAC, WAV, OGG y OPUS, lee metadatos
y carátulas, y ofrece búsqueda por título, artista o álbum. Se pueden ocultar
canciones de la lista sin tocar los archivos (con deshacer y restauración desde
Ajustes). La pestaña Álbumes sigue pendiente.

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
  domain/     Track, búsqueda y canciones ocultas (sin Android, con tests)
  ui/         navegación, tema, biblioteca, filas y estados vacíos
app/src/main/res/       textos, tema del sistema, iconos
.github/workflows/      tests, compilación y release del APK
```

La app no pide permiso de almacenamiento: usa el selector de carpetas del
sistema y conserva el permiso de lectura que Android concede a esa carpeta.
