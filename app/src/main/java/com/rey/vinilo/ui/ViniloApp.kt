package com.rey.vinilo.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rey.vinilo.R
import com.rey.vinilo.playback.PlayerViewModel
import com.rey.vinilo.ui.albums.AlbumsScreen
import com.rey.vinilo.ui.library.SongsScreen
import com.rey.vinilo.ui.player.MiniPlayer
import com.rey.vinilo.ui.player.PlayerDialog
import com.rey.vinilo.ui.settings.SettingsScreen

private enum class Tab(
    @StringRes val label: Int,
    @DrawableRes val icon: Int
) {
    Songs(R.string.tab_songs, R.drawable.ic_music_note),
    Albums(R.string.tab_albums, R.drawable.ic_album),
    Settings(R.string.tab_settings, R.drawable.ic_settings)
}

/** Contenedor de la app: pestañas, mini reproductor y reproductor grande. */
@Composable
fun ViniloApp(
    playerViewModel: PlayerViewModel = viewModel()
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var playerExpanded by rememberSaveable { mutableStateOf(false) }
    val player by playerViewModel.uiState.collectAsStateWithLifecycle()
    val stateHolder = rememberSaveableStateHolder()
    val tabs = Tab.entries

    Scaffold(
        bottomBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.background)) {
                MiniPlayer(
                    state = player,
                    onOpen = { playerExpanded = true },
                    onTogglePlay = playerViewModel::togglePlayPause,
                    onNext = playerViewModel::next
                )
                NavigationBar {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = {
                                Icon(
                                    painter = painterResource(tab.icon),
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(tab.label)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            stateHolder.SaveableStateProvider(selected) {
                when (tabs[selected]) {
                    Tab.Songs -> SongsScreen(playerViewModel = playerViewModel)
                    Tab.Albums -> AlbumsScreen(playerViewModel = playerViewModel)
                    Tab.Settings -> SettingsScreen()
                }
            }
        }
    }

    if (playerExpanded && player.track != null) {
        PlayerDialog(
            state = player,
            onDismiss = { playerExpanded = false },
            onTogglePlay = playerViewModel::togglePlayPause,
            onNext = playerViewModel::next,
            onPrevious = playerViewModel::previous,
            onSeek = playerViewModel::seekTo,
            onToggleShuffle = playerViewModel::toggleShuffle,
            onCycleRepeat = playerViewModel::cycleRepeatMode
        )
    }
}
