package com.rey.vinilo.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
    Songs(R.string.tab_songs, R.drawable.ic_music_note_list),
    Albums(R.string.tab_albums, R.drawable.ic_square_stack),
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
    val miniVisible = player.track != null
    val miniInset: Dp = if (miniVisible) 86.dp else 0.dp

    Scaffold(
        bottomBar = {
            IosTabBar(
                tabs = tabs,
                selected = selected,
                onSelect = { selected = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            stateHolder.SaveableStateProvider(selected) {
                when (tabs[selected]) {
                    Tab.Songs -> SongsScreen(
                        playerViewModel = playerViewModel,
                        bottomInset = miniInset
                    )
                    Tab.Albums -> AlbumsScreen(
                        playerViewModel = playerViewModel,
                        bottomInset = miniInset
                    )
                    Tab.Settings -> SettingsScreen(bottomInset = miniInset)
                }
            }

            if (miniVisible) {
                MiniPlayer(
                    state = player,
                    onOpen = { playerExpanded = true },
                    onTogglePlay = playerViewModel::togglePlayPause,
                    onNext = playerViewModel::next,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                )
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

/** Barra de pestañas plana, sin el indicador redondeado de Material. */
@Composable
private fun IosTabBar(
    tabs: List<Tab>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(Modifier.background(MaterialTheme.colorScheme.background)) {
        HorizontalDivider(
            thickness = Dp.Hairline,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp
        ) {
            tabs.forEachIndexed { index, tab ->
                val colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NavigationBarItem(
                    selected = selected == index,
                    onClick = { onSelect(index) },
                    icon = {
                        Icon(
                            painter = painterResource(tab.icon),
                            contentDescription = null
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(tab.label),
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = colors
                )
            }
        }
    }
}
