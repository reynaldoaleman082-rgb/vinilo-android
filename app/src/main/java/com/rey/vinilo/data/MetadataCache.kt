package com.rey.vinilo.data

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/** Metadatos guardados para no releer un archivo que no ha cambiado. */
data class CachedMetadata(
    val size: Long,
    val modified: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val artworkName: String?
)

/**
 * Caché en `filesDir` para los metadatos y en `cacheDir` para las carátulas.
 *
 * La clave es la URI del documento. Se invalida si cambian el tamaño o la
 * fecha de modificación, o si Android borra la carátula de la caché.
 */
class MetadataCache(context: Context) {
    private val directory = context.filesDir
    private val file = File(directory, "metadata-cache.json")
    val artworkDir = File(context.cacheDir, "artwork").apply { mkdirs() }
    private val entries: MutableMap<String, CachedMetadata> = load()

    fun get(uri: Uri, size: Long, modified: Long): CachedMetadata? {
        if (modified <= 0) return null
        val entry = entries[uri.toString()] ?: return null
        if (entry.size != size || entry.modified != modified) return null
        if (entry.artworkName != null && !artwork(entry.artworkName).exists()) {
            return null
        }
        return entry
    }

    fun put(uri: Uri, metadata: CachedMetadata) {
        entries[uri.toString()] = metadata
    }

    fun artwork(name: String): File = File(artworkDir, name)

    fun artworkFile(uri: Uri): File = artwork("${sha256(uri.toString())}.img")

    /** Guarda la caché y borra las carátulas que ya no usa ninguna canción. */
    fun save(usedUris: Set<String>) {
        entries.keys.retainAll(usedUris)

        val entriesJson = JSONObject()
        for ((key, entry) in entries) {
            entriesJson.put(
                key,
                JSONObject().apply {
                    put("size", entry.size)
                    put("modified", entry.modified)
                    put("title", entry.title)
                    put("artist", entry.artist)
                    put("album", entry.album)
                    put("duration", entry.durationMs)
                    put("artwork", entry.artworkName ?: JSONObject.NULL)
                }
            )
        }

        val root = JSONObject().apply {
            put("version", 1)
            put("entries", entriesJson)
        }

        val temporary = File(directory, "${file.name}.tmp")
        temporary.writeText(root.toString())
        if (!temporary.renameTo(file)) {
            file.writeText(root.toString())
            temporary.delete()
        }

        val usedArtwork = entries.values.mapNotNull { it.artworkName }.toSet()
        artworkDir.listFiles()?.forEach { cached ->
            if (cached.name !in usedArtwork) cached.delete()
        }
    }

    private fun load(): MutableMap<String, CachedMetadata> {
        if (!file.exists()) return mutableMapOf()
        return try {
            val entriesJson = JSONObject(file.readText()).optJSONObject("entries")
                ?: return mutableMapOf()
            buildMap {
                val keys = entriesJson.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val entry = entriesJson.optJSONObject(key) ?: continue
                    put(
                        key,
                        CachedMetadata(
                            size = entry.optLong("size"),
                            modified = entry.optLong("modified"),
                            title = entry.optString("title"),
                            artist = entry.optString("artist"),
                            album = entry.optString("album"),
                            durationMs = entry.optLong("duration"),
                            artworkName = if (entry.isNull("artwork")) {
                                null
                            } else {
                                entry.optString("artwork").takeIf { it.isNotBlank() }
                            }
                        )
                    )
                }
            }.toMutableMap()
        } catch (_: Exception) {
            mutableMapOf()
        }
    }

    private fun sha256(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray())
            .joinToString("") { byte -> "%02x".format(byte) }
}
