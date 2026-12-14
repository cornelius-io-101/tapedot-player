package com.example.tapedot.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.tapedot.data.AppSettings
import com.example.tapedot.ui.components.AnimatedCassette
import com.example.tapedot.ui.theme.Ndot82
import com.example.tapedot.viewmodel.MusicViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    viewModel: MusicViewModel,
    settings: AppSettings,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val song = viewModel.currentSong
    val progress = (viewModel.positionMs.toFloat() / viewModel.durationMs.toFloat()).coerceIn(0f, 1f)
    val isFavorite = song != null && song.id in settings.favoriteSongIds

    var showQueueSheet by remember { mutableStateOf(false) }
    var showEqDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header with Ndot82 Title & Light/Dark Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TAPEDOT",
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = Ndot82
                )
                Text(
                    text = "NOW PLAYING",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { showEqDialog = true }) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = "Equalizer")
                }
                IconButton(onClick = { showSleepDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Sleep Timer",
                        tint = if (viewModel.sleepTimerRemainingSec > 0) MaterialTheme.colorScheme.primary
                        else LocalContentColor.current
                    )
                }
                IconButton(onClick = { showQueueSheet = true }) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Queue")
                }
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        imageVector = if (settings.isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Switch Light/Dark Mode"
                    )
                }
            }
        }

        // Animated Distressed Cassette Deck
        AnimatedCassette(
            songTitle = song?.title ?: "NO TAPE LOADED",
            artistName = song?.artist ?: "SELECT TRACK FROM LIBRARY",
            isPlaying = viewModel.isPlaying,
            progress = progress,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        // Track Title & Artist
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = (song?.title ?: "NO TRACK SELECTED").uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = Ndot82,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${song?.artist ?: "—"} • ${song?.album ?: "—"}".uppercase(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = { song?.let { scope.launch { viewModel.prefsRepo.toggleFavorite(it.id) } } }
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Progress Slider
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = progress,
                onValueChange = { viewModel.seekToFraction(it) },
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.outline
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatDuration(viewModel.positionMs), style = MaterialTheme.typography.labelSmall)
                if (viewModel.sleepTimerRemainingSec > 0) {
                    Text(
                        text = "SLEEP ${viewModel.sleepTimerRemainingSec / 60}M ${viewModel.sleepTimerRemainingSec % 60}S",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(formatDuration(viewModel.durationMs), style = MaterialTheme.typography.labelSmall)
            }
        }

        // Monochrome Transport Controls with Red Play/Pause Glyph
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.toggleShuffle() }) {
                Icon(
                    Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (viewModel.shuffleEnabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = { viewModel.skipPrevious() }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(30.dp))
            }

            Surface(
                onClick = { viewModel.togglePlayPause() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (viewModel.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            IconButton(onClick = { viewModel.skipNext() }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(30.dp))
            }

            IconButton(onClick = { viewModel.cycleRepeatMode() }) {
                Icon(
                    imageVector = if (viewModel.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Repeat",
                    tint = if (viewModel.repeatMode != Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showQueueSheet) {
        ModalBottomSheet(onDismissRequest = { showQueueSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("QUEUE (${viewModel.currentQueue.size})", fontFamily = Ndot82, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    itemsIndexed(viewModel.currentQueue) { idx, item ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    item.title.uppercase(),
                                    fontFamily = Ndot82,
                                    color = if (item.id == song?.id) MaterialTheme.colorScheme.primary else LocalContentColor.current
                                )
                            },
                            supportingContent = { Text(item.artist.uppercase()) },
                            trailingContent = { Text(formatDuration(item.durationMs)) },
                            modifier = Modifier.clickable {
                                viewModel.setQueueAndPlay(viewModel.currentQueue, idx, true)
                                showQueueSheet = false
                            }
                        )
                    }
                }
            }
        }
    }

    if (showEqDialog) {
        val eq = viewModel.equalizerManager
        AlertDialog(
            onDismissRequest = { showEqDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("EQUALIZER & SPEED", fontFamily = Ndot82)
                    Switch(checked = eq.isEnabled, onCheckedChange = { eq.toggleEnabled(it) })
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (eq.bands.isEmpty()) {
                        Text("Start playback to initialize the hardware equalizer.")
                    } else {
                        eq.bands.forEach { band ->
                            Column {
                                Text("${band.centerFreqHz} HZ (${band.levelMillibels / 100} DB)", style = MaterialTheme.typography.labelSmall)
                                Slider(
                                    value = band.levelMillibels.toFloat(),
                                    onValueChange = { eq.setBandLevel(band.index, it.toInt().toShort()) },
                                    valueRange = eq.minLevelMb.toFloat()..eq.maxLevelMb.toFloat(),
                                    enabled = eq.isEnabled
                                )
                            }
                        }
                    }
                    HorizontalDivider()
                    Text("SPEED: ${"%.2f".format(viewModel.playbackSpeed)}X", style = MaterialTheme.typography.labelSmall)
                    Slider(
                        value = viewModel.playbackSpeed,
                        onValueChange = { viewModel.setSpeed(it) },
                        valueRange = 0.5f..2.0f
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showEqDialog = false }) { Text("DONE", fontFamily = Ndot82) } }
        )
    }

    if (showSleepDialog) {
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            title = { Text("SLEEP TIMER", fontFamily = Ndot82) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "OFF", 15 to "15 MINUTES", 30 to "30 MINUTES", 45 to "45 MINUTES", 60 to "60 MINUTES").forEach { (mins, label) ->
                        TextButton(
                            onClick = {
                                viewModel.startSleepTimer(mins)
                                showSleepDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(label, fontFamily = Ndot82) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSleepDialog = false }) { Text("CLOSE", fontFamily = Ndot82) } }
        )
    }
}

fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%02d:%02d".format(totalSec / 60L, totalSec % 60L)
}
