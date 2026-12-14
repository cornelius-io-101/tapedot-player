package com.example.tapedot.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tapedot.data.AppSettings
import com.example.tapedot.model.LibraryTab
import com.example.tapedot.model.Song
import com.example.tapedot.model.SortOrder
import com.example.tapedot.ui.theme.Ndot82
import com.example.tapedot.viewmodel.MusicViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: MusicViewModel,
    settings: AppSettings,
    onToggleTheme: () -> Unit,
    onSongSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(LibraryTab.SONGS) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showNewPlaylistDialog by remember { mutableStateOf(false) }
    var songForPlaylistMenu by remember { mutableStateOf<Song?>(null) }
    var drilldownTitle by remember { mutableStateOf<String?>(null) }
    var drilldownSongs by remember { mutableStateOf<List<Song>>(emptyList()) }

    val filteredSongs = remember(viewModel.allSongs, viewModel.searchQuery, viewModel.sortOrder) {
        val searched = if (viewModel.searchQuery.isBlank()) {
            viewModel.allSongs
        } else {
            val q = viewModel.searchQuery.lowercase()
            viewModel.allSongs.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q)
            }
        }
        when (viewModel.sortOrder) {
            SortOrder.TITLE_ASC -> searched.sortedBy { it.title.lowercase() }
            SortOrder.ARTIST_ASC -> searched.sortedBy { it.artist.lowercase() }
            SortOrder.ALBUM_ASC -> searched.sortedBy { it.album.lowercase() }
            SortOrder.DURATION_DESC -> searched.sortedByDescending { it.durationMs }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("TAPEDOT", style = MaterialTheme.typography.headlineMedium, fontFamily = Ndot82)
                Text("LIBRARY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row {
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Rounded.Sort, contentDescription = "Sort")
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        SortOrder.entries.forEach { order ->
                            DropdownMenuItem(
                                text = { Text(order.label, fontFamily = Ndot82) },
                                onClick = {
                                    viewModel.sortOrder = order
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        imageVector = if (settings.isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Switch Theme"
                    )
                }
            }
        }

        // Search Field
        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.searchQuery = it },
            placeholder = { Text("SEARCH TRACKS, ALBUMS...", style = MaterialTheme.typography.bodyMedium) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (viewModel.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
        )

        if (drilldownTitle != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { drilldownTitle = null }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = (drilldownTitle ?: "").uppercase(),
                    fontFamily = Ndot82,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = {
                        viewModel.setQueueAndPlay(drilldownSongs, 0, true)
                        onSongSelected()
                    }
                ) { Text("PLAY ALL", fontFamily = Ndot82) }
            }

            SongList(
                songs = drilldownSongs,
                currentSongId = viewModel.currentSong?.id,
                onPlay = { idx ->
                    viewModel.setQueueAndPlay(drilldownSongs, idx, true)
                    onSongSelected()
                },
                onAddToPlaylist = { songForPlaylistMenu = it }
            )
            return
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            LibraryTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = { Text(tab.label, fontFamily = Ndot82) }
                )
            }
        }

        when (selectedTab) {
            LibraryTab.SONGS -> SongList(
                songs = filteredSongs,
                currentSongId = viewModel.currentSong?.id,
                onPlay = { idx ->
                    viewModel.setQueueAndPlay(filteredSongs, idx, true)
                    onSongSelected()
                },
                onAddToPlaylist = { songForPlaylistMenu = it }
            )

            LibraryTab.ALBUMS -> {
                val albums = filteredSongs.groupBy { it.album }
                LazyColumn {
                    items(albums.keys.sorted()) { albumName ->
                        val albumSongs = albums[albumName].orEmpty()
                        ListItem(
                            headlineContent = { Text(albumName.uppercase(), fontFamily = Ndot82, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text("${albumSongs.firstOrNull()?.artist} • ${albumSongs.size} TRACKS".uppercase()) },
                            leadingContent = { Icon(Icons.Rounded.Album, contentDescription = null) },
                            modifier = Modifier.clickable {
                                drilldownTitle = albumName
                                drilldownSongs = albumSongs
                            }
                        )
                    }
                }
            }

            LibraryTab.ARTISTS -> {
                val artists = filteredSongs.groupBy { it.artist }
                LazyColumn {
                    items(artists.keys.sorted()) { artistName ->
                        val artistSongs = artists[artistName].orEmpty()
                        ListItem(
                            headlineContent = { Text(artistName.uppercase(), fontFamily = Ndot82, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text("${artistSongs.size} TRACKS") },
                            leadingContent = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            modifier = Modifier.clickable {
                                drilldownTitle = artistName
                                drilldownSongs = artistSongs
                            }
                        )
                    }
                }
            }

            LibraryTab.FOLDERS -> {
                val folders = filteredSongs.groupBy { it.folderName }
                LazyColumn {
                    items(folders.keys.sorted()) { folder ->
                        val folderSongs = folders[folder].orEmpty()
                        ListItem(
                            headlineContent = { Text(folder.uppercase(), fontFamily = Ndot82) },
                            supportingContent = { Text("${folderSongs.size} FILES") },
                            leadingContent = { Icon(Icons.Rounded.Folder, contentDescription = null) },
                            modifier = Modifier.clickable {
                                drilldownTitle = folder
                                drilldownSongs = folderSongs
                            }
                        )
                    }
                }
            }

            LibraryTab.PLAYLISTS -> {
                val favoriteSongs = viewModel.allSongs.filter { it.id in settings.favoriteSongIds }
                LazyColumn {
                    item {
                        ListItem(
                            headlineContent = { Text("NEW PLAYLIST", fontFamily = Ndot82) },
                            leadingContent = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            modifier = Modifier.clickable { showNewPlaylistDialog = true }
                        )
                    }
                    item {
                        ListItem(
                            headlineContent = { Text("FAVORITES", fontFamily = Ndot82) },
                            supportingContent = { Text("${favoriteSongs.size} TRACKS") },
                            leadingContent = { Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier.clickable {
                                drilldownTitle = "FAVORITES"
                                drilldownSongs = favoriteSongs
                            }
                        )
                    }
                    items(settings.playlists) { playlist ->
                        val plSongs = playlist.songIds.mapNotNull { id -> viewModel.allSongs.find { it.id == id } }
                        ListItem(
                            headlineContent = { Text(playlist.name.uppercase(), fontFamily = Ndot82) },
                            supportingContent = { Text("${plSongs.size} TRACKS") },
                            leadingContent = { Icon(Icons.Rounded.QueueMusic, contentDescription = null) },
                            trailingContent = {
                                IconButton(onClick = { viewModel.deletePlaylist(playlist.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                                }
                            },
                            modifier = Modifier.clickable {
                                drilldownTitle = playlist.name
                                drilldownSongs = plSongs
                            }
                        )
                    }
                }
            }
        }
    }

    if (showNewPlaylistDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewPlaylistDialog = false },
            title = { Text("NEW PLAYLIST", fontFamily = Ndot82) },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("PLAYLIST NAME") }, singleLine = true)
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createPlaylist(name)
                    showNewPlaylistDialog = false
                }) { Text("CREATE", fontFamily = Ndot82) }
            },
            dismissButton = { TextButton(onClick = { showNewPlaylistDialog = false }) { Text("CANCEL", fontFamily = Ndot82) } }
        )
    }

    songForPlaylistMenu?.let { targetSong ->
        AlertDialog(
            onDismissRequest = { songForPlaylistMenu = null },
            title = { Text("ADD TO PLAYLIST", fontFamily = Ndot82) },
            text = {
                if (settings.playlists.isEmpty()) {
                    Text("Create a playlist first in the PLAYLISTS tab.")
                } else {
                    Column {
                        settings.playlists.forEach { pl ->
                            TextButton(
                                onClick = {
                                    viewModel.addSongToPlaylist(pl.id, targetSong.id)
                                    songForPlaylistMenu = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(pl.name.uppercase(), fontFamily = Ndot82) }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { songForPlaylistMenu = null }) { Text("CLOSE", fontFamily = Ndot82) } }
        )
    }
}

@Composable
private fun SongList(
    songs: List<Song>,
    currentSongId: Long?,
    onPlay: (Int) -> Unit,
    onAddToPlaylist: (Song) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        itemsIndexed(songs) { idx, song ->
            val active = song.id == currentSongId
            ListItem(
                headlineContent = {
                    Text(
                        text = song.title.uppercase(),
                        fontFamily = Ndot82,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (active) MaterialTheme.colorScheme.primary else LocalContentColor.current
                    )
                },
                supportingContent = {
                    Text("${song.artist} • ${song.album}".uppercase(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(formatDuration(song.durationMs), style = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = { onAddToPlaylist(song) }) {
                            Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Add to playlist")
                        }
                    }
                },
                modifier = Modifier.clickable { onPlay(idx) }
            )
        }
    }
}
