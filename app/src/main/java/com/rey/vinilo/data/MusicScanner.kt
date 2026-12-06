package com.rey.vinilo.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.rey.vinilo.R
import com.rey.vinilo.domain.Track
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

data class ScanResult(
    val folderName: String,
    val tracks: List<Track>
)

/**
 * Recorre la carpeta elegida con SAF y extrae los metadatos de cada audio.
 *
 * No mueve ni copia archivos: solo lee. Las carátulas se guardan reducidas en
 * la caché de la app para que la lista no tenga que decodificarlas cada vez.
 */
class MusicScanner(
    private val context: Context,
    private val cache: MetadataCache
) {
    suspend fun scan(treeUri: Uri): ScanResult {
        val root = DocumentFile.fromTreeUri(context, treeUri)
            ?: throw IOException("No se pudo abrir la carpeta")
        if (!root.isDirectory) throw IOException("La selección no es una carpeta")

        val documents = mutableListOf<DocumentFile>()
        collect(root, documents)

        val tracks = mutableListOf<Track>()
        for (document in documents) {
            currentCoroutineContext().ensureActive()
            readTrack(document)?.let { tracks.add(it) }
        }
        tracks.sortBy { it.title.lowercase() }

        cache.save(tracks.map { it.id }.toSet())
        return ScanResult(
            folderName = root.name?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.folder_fallback),
            tracks = tracks
        )
    }

    private suspend fun collect(
        directory: DocumentFile,
        output: MutableList<DocumentFile>
    ) {
        currentCoroutineContext().ensureActive()
        val children = try {
            directory.listFiles()
        } catch (_: Exception) {
            return
        }

        for (child in children) {
            currentCoroutineContext().ensureActive()
            try {
                val name = child.name ?: continue
                if (name.startsWith(".")) continue

                when {
                    child.isDirectory -> collect(child, output)
                    child.isFile && isAudio(name) -> output.add(child)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Un documento inaccesible no debe tumbar el resto del escaneo.
            }
        }
    }

    private fun readTrack(document: DocumentFile): Track? {
        val uri = document.uri
        val fallbackTitle = document.name
            ?.substringBeforeLast('.')
            ?.takeIf { it.isNotBlank() }
            ?: "Sin título"
        val size = document.length()
        val modified = document.lastModified()

        cache.get(uri, size, modified)?.let { cached ->
            return Track(
                id = uri.toString(),
                title = cached.title,
                artist = cached.artist,
                album = cached.album,
                durationMs = cached.durationMs,
                artworkPath = cached.artworkName
                    ?.let { cache.artwork(it).absolutePath }
            )
        }

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)

            val title = retriever.text(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?: fallbackTitle
            val artist = retriever.text(MediaMetadataRetriever.METADATA_KEY_ARTIST).orEmpty()
            val album = retriever.text(MediaMetadataRetriever.METADATA_KEY_ALBUM).orEmpty()
            val duration = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: 0L

            val artworkName = retriever.embeddedPicture?.let { bytes ->
                runCatching {
                    val artworkFile = cache.artworkFile(uri)
                    saveArtwork(bytes, artworkFile)
                    artworkFile.name
                }.getOrNull()
            }
            if (artworkName == null) cache.artworkFile(uri).delete()

            cache.put(
                uri,
                CachedMetadata(
                    size = size,
                    modified = modified,
                    title = title,
                    artist = artist,
                    album = album,
                    durationMs = duration,
                    artworkName = artworkName
                )
            )

            Track(
                id = uri.toString(),
                title = title,
                artist = artist,
                album = album,
                durationMs = duration,
                artworkPath = artworkName?.let { cache.artwork(it).absolutePath }
            )
        } catch (_: Exception) {
            Track(
                id = uri.toString(),
                title = fallbackTitle,
                artist = "",
                album = "",
                durationMs = 0,
                artworkPath = null
            )
        } finally {
            retriever.release()
        }
    }

    private fun MediaMetadataRetriever.text(key: Int): String? =
        extractMetadata(key)?.trim()?.takeIf { it.isNotEmpty() }

    /** Reduce la carátula a unos 512 px antes de guardarla. */
    private fun saveArtwork(bytes: ByteArray, file: File) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)

        var sample = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        if (maxSide > 0) {
            while (maxSide / (sample * 2) >= 512) sample *= 2
        }

        val bitmap = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: run {
            file.writeBytes(bytes)
            return
        }

        try {
            FileOutputStream(file).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
            }
        } finally {
            bitmap.recycle()
        }
    }

    private companion object {
        val AUDIO_EXTENSIONS = setOf(
            "mp3", "m4a", "m4b", "aac", "wav", "flac", "ogg", "oga", "opus"
        )

        fun isAudio(name: String): Boolean =
            name.substringAfterLast('.', "").lowercase() in AUDIO_EXTENSIONS
    }
}
