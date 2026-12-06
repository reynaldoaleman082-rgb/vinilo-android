package com.rey.vinilo.ui.library

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rey.vinilo.R

@Composable
fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.state_loading),
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun NoFolderState(
    notice: String?,
    onChooseFolder: () -> Unit
) {
    MessageState(
        icon = R.drawable.ic_folder,
        title = stringResource(R.string.state_choose_title),
        body = stringResource(R.string.state_choose_body),
        notice = notice
    ) {
        Button(
            onClick = onChooseFolder,
            shape = RoundedCornerShape(10.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text(stringResource(R.string.action_choose_folder))
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    onChooseFolder: () -> Unit
) {
    MessageState(
        icon = R.drawable.ic_folder,
        title = stringResource(R.string.state_error_title),
        body = message
    ) {
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(10.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text(stringResource(R.string.action_retry))
        }
        TextButton(onClick = onChooseFolder) {
            Text(stringResource(R.string.action_choose_other_folder))
        }
    }
}

@Composable
fun EmptyFolderState(
    folderName: String,
    onRescan: () -> Unit,
    onChooseFolder: () -> Unit
) {
    MessageState(
        icon = R.drawable.ic_music_note,
        title = stringResource(R.string.state_empty_title),
        body = stringResource(R.string.state_empty_body, folderName)
    ) {
        Button(
            onClick = onRescan,
            shape = RoundedCornerShape(10.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text(stringResource(R.string.action_refresh))
        }
        TextButton(onClick = onChooseFolder) {
            Text(stringResource(R.string.action_change_folder))
        }
    }
}

@Composable
fun NoResultsState(query: String) {
    MessageState(
        icon = R.drawable.ic_search,
        title = stringResource(R.string.state_no_results_title),
        body = stringResource(R.string.state_no_results_body, query.trim())
    ) {}
}

@Composable
fun AllHiddenState(onRestore: () -> Unit) {
    MessageState(
        icon = R.drawable.ic_music_note,
        title = stringResource(R.string.state_all_hidden_title),
        body = stringResource(R.string.state_all_hidden_body)
    ) {
        Button(
            onClick = onRestore,
            shape = RoundedCornerShape(10.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text(stringResource(R.string.action_restore_hidden))
        }
    }
}

@Composable
private fun MessageState(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    notice: String? = null,
    actions: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = body,
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (notice != null) {
                Text(
                    text = notice,
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            Column(
                modifier = Modifier.padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = actions
            )
        }
    }
}
