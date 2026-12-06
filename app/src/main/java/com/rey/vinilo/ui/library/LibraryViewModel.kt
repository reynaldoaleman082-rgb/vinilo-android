package com.rey.vinilo.ui.library

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rey.vinilo.R
import com.rey.vinilo.data.FolderPreferences
import com.rey.vinilo.data.MetadataCache
import com.rey.vinilo.data.MusicScanner
import com.rey.vinilo.domain.Track
import com.rey.vinilo.domain.visibleTracks
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LibraryUiState(
    val folderUri: String? = null,
    val folderName: String? = null,
    val isLoading: Boolean = false,
    val tracks: List<Track> = emptyList(),
    val hiddenIds: Set<String> = emptySet(),
    val error: String? = null,
    val notice: String? = null
) {
    val hasFolder: Boolean get() = folderUri != null
    val hiddenCount: Int get() = hiddenIds.size
}

/**
 * Estado de la biblioteca: carpeta elegida, escaneo, permiso persistente,
 * canciones ocultas y errores. La lectura del disco ocurre fuera del hilo
 * principal.
 */
class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = FolderPreferences(application)
    private val scanner = MusicScanner(application, MetadataCache(application))
    private val _uiState = MutableStateFlow(
        LibraryUiState(hiddenIds = preferences.hiddenTrackIds)
    )
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    /** Todas las canciones escaneadas; la lista visible se deriva de aquí. */
    private var allTracks: List<Track> = emptyList()
    private var scanJob: Job? = null

    init {
        restore()
    }

    fun selectFolder(uri: Uri) {
        val resolver = getApplication<Application>().contentResolver
        runCatching {
            resolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        preferences.folderUri = uri
        scan(uri, notice = null)
    }

    fun rescan() {
        val uri = preferences.folderUri ?: return
        if (!hasReadPermission(uri)) {
            preferences.clear()
            allTracks = emptyList()
            _uiState.update {
                it.copy(
                    folderUri = null,
                    folderName = null,
                    tracks = emptyList(),
                    isLoading = false,
                    error = null,
                    notice = permissionLostMessage()
                )
            }
            return
        }
        scan(uri, notice = null)
    }

    /** Quita la canción de la lista sin tocar el archivo original. */
    fun hideTrack(id: String) {
        updateHidden(_uiState.value.hiddenIds + id)
    }

    fun unhideTrack(id: String) {
        updateHidden(_uiState.value.hiddenIds - id)
    }

    fun restoreHidden() {
        updateHidden(emptySet())
    }

    private fun updateHidden(hidden: Set<String>) {
        preferences.hiddenTrackIds = hidden
        _uiState.update {
            it.copy(
                hiddenIds = hidden,
                tracks = visibleTracks(allTracks, hidden)
            )
        }
    }

    private fun restore() {
        val uri = preferences.folderUri ?: return
        if (!hasReadPermission(uri)) {
            preferences.clear()
            allTracks = emptyList()
            _uiState.update {
                it.copy(notice = permissionLostMessage())
            }
            return
        }
        scan(uri, notice = null)
    }

    private fun scan(uri: Uri, notice: String?) {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    folderUri = uri.toString(),
                    isLoading = true,
                    tracks = emptyList(),
                    error = null,
                    notice = notice
                )
            }

            try {
                val result = withContext(Dispatchers.IO) { scanner.scan(uri) }
                allTracks = result.tracks

                // Las canciones ocultas que ya no existen en la carpeta sobran.
                val present = result.tracks.mapTo(mutableSetOf()) { it.id }
                val hidden = _uiState.value.hiddenIds.intersect(present)
                if (hidden != _uiState.value.hiddenIds) {
                    preferences.hiddenTrackIds = hidden
                }

                _uiState.update {
                    it.copy(
                        folderUri = uri.toString(),
                        folderName = result.folderName,
                        isLoading = false,
                        tracks = visibleTracks(result.tracks, hidden),
                        hiddenIds = hidden,
                        error = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                allTracks = emptyList()
                _uiState.update {
                    it.copy(
                        folderUri = uri.toString(),
                        isLoading = false,
                        tracks = emptyList(),
                        error = error.message ?: "No se pudo leer la carpeta"
                    )
                }
            }
        }
    }

    private fun hasReadPermission(uri: Uri): Boolean =
        getApplication<Application>().contentResolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }

    private fun permissionLostMessage(): String =
        getApplication<Application>().getString(R.string.state_permission_lost)
}
