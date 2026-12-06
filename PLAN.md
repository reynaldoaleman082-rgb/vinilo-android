# Plan de Vinilo Android

La versión de iOS no se toca. Todo vive en este repositorio.

## Decisiones cerradas

| Tema | Decisión |
|---|---|
| Plataforma | Android 8.0 (API 26) o superior |
| Repositorio | Separado de `vinilo` (iOS) |
| Biblioteca | Carpeta elegida por el usuario mediante SAF, sin copiar archivos |
| Actualizaciones | Manuales: APK desde GitHub Releases |
| Firma | Clave estable guardada fuera del repo y en GitHub Secrets |
| Distribución | GitHub Releases; sin Obtainium ni Google Play por ahora |

## Stack

- Kotlin + Jetpack Compose + Material 3
- Media3 / ExoPlayer para reproducción
- MediaSessionService para segundo plano, notificación y pantalla bloqueada
- Coroutines + Flow
- `MediaMetadataRetriever` para etiquetas y carátulas
- `takePersistableUriPermission` para conservar el acceso a la carpeta elegida

## Hitos

### Hito 0 — Esqueleto

- Hecho. Proyecto Compose, tema claro/oscuro con el naranja de Vinilo.
- Hecho. Barra inferior con Canciones, Álbumes y Ajustes.
- Hecho. CI que compila un APK firmado y lo publica como artefacto.
- Hecho. Release con el APK al crear un tag `v*`.

### Hito 1 — Biblioteca

- Hecho. Selector de carpeta con SAF y permiso persistente.
- Hecho. Escaneo de MP3, M4A/AAC, FLAC, WAV y OGG/Opus.
- Hecho. Metadatos y carátulas con caché.
- Hecho. Lista y búsqueda por título, artista o álbum.
- Hecho. Recordar la carpeta entre arranques; pedirla de nuevo si el permiso se perdió.
- Hecho. Ocultar canciones sin borrar los archivos originales, con deshacer y restauración.

### Hito 2 — Reproducción

- Hecho. ExoPlayer sobre `content://`.
- Hecho. Cola, aleatorio, repetir todo y repetir una.
- Hecho. Servicio en primer plano, notificación y controles del sistema.
- Hecho. Pausa al desconectar auriculares o recibir una llamada.

### Hito 3 — Interfaz

- Hecho. Rejilla de álbumes y detalle.
- Hecho. Mini reproductor encima de la barra inferior, con zonas táctiles completas.
- Hecho. Pantalla de reproducción minimalista, adaptada a claro/oscuro.
- Hecho. Ajustes con recuento, carpeta, canciones ocultas y versión.

### Hito 4 — Release

- Hecho. Versión y `versionCode` en cada entrega.
- Hecho. Tag `v*` que publica el APK en GitHub Releases.
- Pendiente de comprobar en el teléfono: actualizar instala encima y conserva la
  carpeta elegida.

## Notas de la carpeta elegida

- Se guarda la URI del árbol con permiso de lectura persistente.
- No se copian canciones: la biblioteca de Android sigue siendo la fuente.
- Carpetas de proveedores en la nube o dentro de `Android/data` pueden no dar
  acceso; se recomienda una carpeta local.
- Si el usuario mueve o borra la carpeta, la app pedirá elegirla de nuevo.
