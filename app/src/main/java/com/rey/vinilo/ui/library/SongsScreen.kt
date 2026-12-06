package com.rey.vinilo.ui.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rey.vinilo.R
import com.rey.vinilo.domain.Track
import com.rey.vinilo.domain.filterTracks
import com.rey.vinilo.playback.PlayerViewModel
import com.rey.vinilo.ui.components.IosIconButton
import com.rey.vinilo.ui.components.IosLargeTitle
import com.rey.vinilo.ui.components.IosSearchField
import kotlinx.coroutines.launch

@Composable
fun SongsScreen(
    viewModel: LibraryViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel(),
    bottomInset: Dp = 0.dp
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val player by playerViewModel.uiState.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) viewModel.selectFolder(uri)
    }
    val chooseFolder: () -> Unit = { folderPicker.launch(null) }

    val filtered = remember(state.tracks, query) {
        filterTracks(state.tracks, query)
    }

    val hiddenMessage = stringResource(R.string.snackbar_hidden)
    val undoLabel = stringResource(R.string.action_undo)
    val hideTrack: (Track) -> Unit = { track ->
        viewModel.hideTrack(track.id)
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = hiddenMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.unhideTrack(track.id)
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        IosLargeTitle(stringResource(R.string.tab_songs)) {
            if (state.hasFolder) {
                IosIconButton(
                    onClick = { viewModel.rescan() },
                    enabled = !state.isLoading
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_refresh),
                        contentDescription = stringResource(R.string.action_refresh),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IosIconButton(onClick = chooseFolder) {
                    Icon(
                        painter = painterResource(R.drawable.ic_folder),
                        contentDescription = stringResource(R.string.action_change_folder),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (state.hasFolder &&
            !state.isLoading &&
            state.error == null &&
            state.tracks.isNotEmpty()
        ) {
            IosSearchField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp)
            )
        }

        Box(Modifier.fillMaxSize()) {
            when {
                state.isLoading -> LoadingState()
                state.error != null -> ErrorState(
                    message = state.error!!,
                    onRetry = {
                        if (state.hasFolder) viewModel.rescan() else chooseFolder()
                    },
                    onChooseFolder = chooseFolder
                )
                !state.hasFolder -> NoFolderState(
                    notice = state.notice,
                    onChooseFolder = chooseFolder
                )
                state.tracks.isEmpty() && state.hiddenCount > 0 ->
                    AllHiddenState(onRestore = viewModel::restoreHidden)
                state.tracks.isEmpty() -> EmptyFolderState(
                    folderName = state.folderName.orEmpty(),
                    onRescan = viewModel::rescan,
                    onChooseFolder = chooseFolder
                )
                filtered.isEmpty() -> NoResultsState(query)
                else -> TrackList(
                    tracks = filtered,
                    currentTrackId = player.track?.id,
                    isPlaying = player.isPlaying,
                    bottomInset = bottomInset,
                    onPlay = { index -> playerViewModel.play(filtered, index) },
                    onHide = hideTrack
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bottomInset + 16.dp)
            )
        }
    }
}

@Composable
private fun TrackList(
    tracks: List<Track>,
    currentTrackId: String?,
    isPlaying: Boolean,
    bottomInset: Dp,
    onPlay: (Int) -> Unit,
    onHide: (Track) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomInset + 16.dp)
    ) {
        itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
            TrackRow(
                track = track,
                isCurrent = track.id == currentTrackId,
                isPlaying = isPlaying,
                onClick = { onPlay(index) },
                onHide = { onHide(track) }
            )
        }
    }
}
