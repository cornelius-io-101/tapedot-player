package com.example.tapedot.model

import android.net.Uri

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val uri: Uri,
    val folderPath: String,
    val folderName: String
)

data class UserPlaylist(
    val id: String,
    val name: String,
    val songIds: List<Long>
)

enum class LibraryTab(val label: String) {
    SONGS("SONGS"),
    ALBUMS("ALBUMS"),
    ARTISTS("ARTISTS"),
    FOLDERS("FOLDERS"),
    PLAYLISTS("PLAYLISTS")
}

enum class SortOrder(val label: String) {
    TITLE_ASC("TITLE (A-Z)"),
    ARTIST_ASC("ARTIST (A-Z)"),
    ALBUM_ASC("ALBUM (A-Z)"),
    DURATION_DESC("DURATION")
}
