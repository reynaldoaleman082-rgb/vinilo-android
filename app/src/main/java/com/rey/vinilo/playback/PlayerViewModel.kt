package com.rey.vinilo.playback

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.rey.vinilo.R
import com.rey.vinilo.domain.RepeatMode
import com.rey.vinilo.domain.Track
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/** Estado que la interfaz necesita para dibujar el reproductor. */
data class PlayerUiState(
    val track: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val error: String? = null
) {
    val progress: Float
        get() = if (durationMs <= 0L) 0f
        else (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
}

/**
 * Une la interfaz con el reproductor del servicio.
 *
 * La cola real vive en ExoPlayer: así la notificación, la pantalla de bloqueo
 * y los botones de los auriculares funcionan sin duplicar la lógica. Aquí solo
 * se traduce a [Track] y se guarda una copia de la cola para identificar la
 * canción actual.
 */
class PlayerViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private val controllerFuture: ListenableFuture<MediaController> =
        MediaController.Builder(
            application,
            SessionToken(application, ComponentName(application, PlaybackService::class.java))
        ).buildAsync()

    private var controller: MediaController? = null

    /** Copia de la cola reproducida, para traducir la pista actual. */
    private var queue: List<Track> = emptyList()
    private val failedIds = mutableSetOf<String>()
    private var pendingPlay: Pair<List<Track>, Int>? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = refresh()

        override fun onPlayerError(error: PlaybackException) = handleError()
    }

    init {
        controllerFuture.addListener(
            {
                val connected = runCatching { controllerFuture.get() }.getOrNull()
                    ?: return@addListener
                controller = connected
                connected.addListener(listener)
                refresh()
                pendingPlay?.let { (tracks, index) ->
                    pendingPlay = null
                    play(tracks, index)
                }
                pollProgress()
            },
            ContextCompat.getMainExecutor(application)
        )
    }

    /** Empieza a reproducir [tracks] desde [startIndex]. */
    fun play(tracks: List<Track>, startIndex: Int) {
        if (tracks.isEmpty()) return
        val index = startIndex.coerceIn(tracks.indices)
        val mediaController = controller
        if (mediaController == null) {
            pendingPlay = tracks to index
            return
        }

        queue = tracks
        failedIds.clear()
        _uiState.update { it.copy(error = null) }
        mediaController.setMediaItems(tracks.map(::mediaItem), index, 0L)
        mediaController.prepare()
        mediaController.play()
        refresh()
    }

    fun togglePlayPause() {
        val mediaController = controller ?: return
        if (mediaController.isPlaying) {
            mediaController.pause()
        } else {
            if (mediaController.playbackState == Player.STATE_IDLE) {
                mediaController.prepare()
            } else if (mediaController.playbackState == Player.STATE_ENDED) {
                mediaController.seekToDefaultPosition(0)
            }
            mediaController.play()
        }
    }

    fun next() {
        val mediaController = controller ?: return
        if (!mediaController.hasNextMediaItem()) return

        // Con «repetir una», ExoPlayer considera siguiente la misma canción.
        // Para el botón se avanza de verdad y luego se restaura el modo.
        val repeatOne = mediaController.repeatMode == Player.REPEAT_MODE_ONE
        if (repeatOne) mediaController.repeatMode = Player.REPEAT_MODE_OFF
        mediaController.seekToNextMediaItem()
        if (repeatOne) mediaController.repeatMode = Player.REPEAT_MODE_ONE

        mediaController.play()
        refresh()
    }

    fun previous() {
        val mediaController = controller ?: return
        when {
            mediaController.currentPosition > RESTART_THRESHOLD_MS ->
                mediaController.seekTo(0L)
            mediaController.hasPreviousMediaItem() ->
                mediaController.seekToPreviousMediaItem()
            else ->
                mediaController.seekTo(0L)
        }
        mediaController.play()
        refresh()
    }

    fun seekTo(positionMs: Long) {
        val mediaController = controller ?: return
        mediaController.seekTo(positionMs.coerceAtLeast(0L))
        refresh()
    }

    fun toggleShuffle() {
        val mediaController = controller ?: return
        mediaController.shuffleModeEnabled = !mediaController.shuffleModeEnabled
        refresh()
    }

    fun cycleRepeatMode() {
        val mediaController = controller ?: return
        mediaController.repeatMode = when (mediaController.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        refresh()
    }

    override fun onCleared() {
        controller?.removeListener(listener)
        controller = null
        MediaController.releaseFuture(controllerFuture)
        super.onCleared()
    }

    private fun refresh() {
        val mediaController = controller ?: return
        val track = trackFor(mediaController)
        val duration = mediaController.duration

        _uiState.update {
            it.copy(
                track = track,
                isPlaying = mediaController.isPlaying,
                positionMs = mediaController.currentPosition.coerceAtLeast(0L),
                durationMs = when {
                    duration != C.TIME_UNSET && duration > 0L -> duration
                    track != null && track.durationMs > 0L -> track.durationMs
                    else -> 0L
                },
                shuffleEnabled = mediaController.shuffleModeEnabled,
                repeatMode = mediaController.repeatMode.toRepeatMode()
            )
        }
    }

    /** Cada medio segundo, mientras suena, se actualiza la posición. */
    private fun pollProgress() {
        viewModelScope.launch {
            while (true) {
                delay(500)
                val mediaController = controller ?: continue
                if (!mediaController.isPlaying) continue

                val duration = mediaController.duration
                _uiState.update {
                    it.copy(
                        positionMs = mediaController.currentPosition.coerceAtLeast(0L),
                        durationMs = if (duration != C.TIME_UNSET && duration > 0L) {
                            duration
                        } else {
                            it.durationMs
                        }
                    )
                }
            }
        }
    }

    /**
     * Pista actual. Primero se busca en la copia de la cola; si la app se
     * reabrió con el servicio aún sonando, se reconstruye con los metadatos.
     */
    private fun trackFor(mediaController: MediaController): Track? {
        val item = mediaController.currentMediaItem ?: return null
        queue.firstOrNull { it.id == item.mediaId }?.let { return it }

        val metadata = item.mediaMetadata
        val fallback = getApplication<Application>().getString(R.string.track_untitled)
        return Track(
            id = item.mediaId,
            title = metadata.title?.toString()?.takeIf { it.isNotBlank() } ?: fallback,
            artist = metadata.artist?.toString().orEmpty(),
            album = metadata.albumTitle?.toString().orEmpty(),
            durationMs = _uiState.value.durationMs,
            artworkPath = metadata.artworkUri?.path
        )
    }

    /**
     * Si una canción no se puede reproducir, se avisa y se salta a la
     * siguiente. [failedIds] evita un bucle si toda la cola está rota.
     */
    private fun handleError() {
        val mediaController = controller ?: return
        val failedId = mediaController.currentMediaItem?.mediaId
            ?: return

        val title = trackFor(mediaController)?.title
            ?: getApplication<Application>().getString(R.string.player_nothing)
        _uiState.update {
            it.copy(
                isPlaying = false,
                error = getApplication<Application>().getString(R.string.player_error, title)
            )
        }

        if (!failedIds.add(failedId)) {
            mediaController.stop()
            return
        }

        if (!mediaController.hasNextMediaItem()) return
        val repeatOne = mediaController.repeatMode == Player.REPEAT_MODE_ONE
        if (repeatOne) mediaController.repeatMode = Player.REPEAT_MODE_OFF
        mediaController.seekToNextMediaItem()
        mediaController.prepare()
        mediaController.play()
        if (repeatOne) mediaController.repeatMode = Player.REPEAT_MODE_ONE
    }

    private fun mediaItem(track: Track): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.displayArtist)
            .setAlbumTitle(track.displayAlbum)

        track.artworkPath?.let { path ->
            val file = File(path)
            if (file.exists()) metadata.setArtworkUri(Uri.fromFile(file))
        }

        return MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(track.id)
            .setMediaMetadata(metadata.build())
            .build()
    }

    private fun Int.toRepeatMode(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }

    private companion object {
        const val RESTART_THRESHOLD_MS = 3_000L
    }
}
