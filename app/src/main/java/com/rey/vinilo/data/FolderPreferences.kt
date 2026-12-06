package com.rey.vinilo.data

import android.content.Context
import android.net.Uri

/** Guarda la carpeta elegida entre arranques. */
class FolderPreferences(context: Context) {
    private val preferences =
        context.getSharedPreferences("vinilo", Context.MODE_PRIVATE)

    var folderUri: Uri?
        get() = preferences.getString(KEY_FOLDER, null)?.let { Uri.parse(it) }
        set(value) {
            preferences.edit().putString(KEY_FOLDER, value?.toString()).apply()
        }

    /** Canciones quitadas de la lista; los archivos siguen en la carpeta. */
    var hiddenTrackIds: Set<String>
        get() = preferences.getStringSet(KEY_HIDDEN, emptySet())?.toSet() ?: emptySet()
        set(value) {
            preferences.edit().putStringSet(KEY_HIDDEN, value).apply()
        }

    fun clear() {
        preferences.edit().remove(KEY_FOLDER).apply()
    }

    private companion object {
        const val KEY_FOLDER = "folder_uri"
        const val KEY_HIDDEN = "hidden_tracks"
    }
}
