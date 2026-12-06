package com.rey.vinilo.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rey.vinilo.BuildConfig
import com.rey.vinilo.R
import com.rey.vinilo.domain.groupAlbums
import com.rey.vinilo.ui.components.IosDivider
import com.rey.vinilo.ui.components.IosLargeTitle
import com.rey.vinilo.ui.components.IosSectionHeader
import com.rey.vinilo.ui.components.iosClickable
import com.rey.vinilo.ui.library.LibraryViewModel
import com.rey.vinilo.ui.theme.iosCardBackground
import com.rey.vinilo.ui.theme.iosGroupedBackground

/** Ajustes con el formulario agrupado de iOS. */
@Composable
fun SettingsScreen(
    viewModel: LibraryViewModel = viewModel(),
    bottomInset: Dp = 0.dp
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val albumCount = remember(state.tracks) { groupAlbums(state.tracks).size }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(iosGroupedBackground())
    ) {
        IosLargeTitle(stringResource(R.string.tab_settings))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = bottomInset + 24.dp)
        ) {
            IosSectionHeader(stringResource(R.string.settings_section_library))

            SettingsCard {
                SettingsValueRow(
                    label = stringResource(R.string.settings_folder_label),
                    value = state.folderName ?: stringResource(R.string.settings_none)
                )
                IosDivider(startIndent = 16.dp)
                SettingsValueRow(
                    label = stringResource(R.string.settings_songs_label),
                    value = state.tracks.size.toString()
                )
                IosDivider(startIndent = 16.dp)
                SettingsValueRow(
                    label = stringResource(R.string.settings_albums_label),
                    value = albumCount.toString()
                )
                IosDivider(startIndent = 16.dp)
                SettingsValueRow(
                    label = stringResource(R.string.settings_hidden_label),
                    value = state.hiddenCount.toString()
                )
                IosDivider(startIndent = 16.dp)
                SettingsActionRow(
                    label = stringResource(R.string.action_refresh),
                    enabled = state.hasFolder && !state.isLoading,
                    onClick = viewModel::rescan
                )
                IosDivider(startIndent = 16.dp)
                SettingsActionRow(
                    label = stringResource(R.string.action_restore_hidden),
                    enabled = state.hiddenCount > 0,
                    onClick = viewModel::restoreHidden
                )
            }

            IosSectionHeader(stringResource(R.string.settings_section_about))

            SettingsCard {
                SettingsValueRow(
                    label = stringResource(R.string.settings_version_label),
                    value = BuildConfig.VERSION_NAME
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(iosCardBackground()),
        content = content
    )
}

@Composable
private fun SettingsValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SettingsActionRow(label: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.4f)
            .iosClickable(enabled = enabled, onClick = onClick)
            .semantics { role = Role.Button }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}
