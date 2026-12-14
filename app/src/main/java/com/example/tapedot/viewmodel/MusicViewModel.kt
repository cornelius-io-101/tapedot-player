package com.example.tapedot.viewmodel

import android.app.Application
import android.content.*
import android.os.Build
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.tapedot.audio.EqualizerManager
import com.example.tapedot.data.AppSettings
import com.example.tapedot.data.LocalMusicRepository
import com.example.tapedot.data.UserPreferencesRepository
import com.example.tapedot.model.Song
import com.example.tapedot.model.SortOrder
import com.example.tapedot.model.UserPlaylist
import com.example.tapedot.service.PlaybackService
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val musicRepo = LocalMusicRepository(context)
    val prefsRepo = UserPreferencesRepository(context)
    val equalizerManager = EqualizerManager()

    val settings = prefsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings()
    )

    var allSongs by mutableStateOf<List<Song>>(emptyList())
        private set
    var currentQueue by mutableStateOf<List<Song>>(emptyList())
        private set
    var currentSong by mutableStateOf<Song?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var durationMs by mutableLongStateOf(1L)
        private set
    var shuffleEnabled by mutableStateOf(false)
        private set
    var repeatMode by mutableIntStateOf(Player.REPEAT_MODE_OFF)
        private set
    var playbackSpeed by mutableFloatStateOf(1.0f)
        private set
    var searchQuery by mutableStateOf("")
    var sortOrder by mutableStateOf(SortOrder.TITLE_ASC)

    var sleepTimerRemainingSec by mutableIntStateOf(0)
        private set
    private var sleepTimerJob: Job? = null
    private var mediaController: MediaController? = null

    private val sessionReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val sessionId = intent?.getIntExtra(PlaybackService.EXTRA_AUDIO_SESSION_ID, -1) ?: -1
            if (sessionId > 0) equalizerManager.attachToSession(sessionId)
        }
    }

    init {
        connectMediaController()
        registerSessionReceiver()
        startProgressTicker()
    }

    private fun registerSessionReceiver() {
        val filter = IntentFilter(PlaybackService.ACTION_AUDIO_SESSION_ID)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(sessionReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(sessionReceiver, filter)
        }
        if (PlaybackService.currentAudioSessionId > 0) {
            equalizerManager.attachToSession(PlaybackService.currentAudioSessionId)
        }
    }

    private fun connectMediaController() {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            val controller = future.get()
            mediaController = controller
            controller.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val idx = controller.currentMediaItemIndex
                    if (idx in currentQueue.indices) {
                        currentSong = currentQueue[idx]
                        durationMs = currentSong?.durationMs?.coerceAtLeast(1L) ?: 1L
                    }
                }
            })
        }, MoreExecutors.directExecutor())
    }

    private fun startProgressTicker() {
        viewModelScope.launch {
            while (true) {
                mediaController?.let { ctrl ->
                    positionMs = ctrl.currentPosition.coerceAtLeast(0L)
                    if (ctrl.duration > 0) durationMs = ctrl.duration
                }
                delay(200L)
            }
        }
    }

    fun scanLocalMusic() {
        viewModelScope.launch {
            val loaded = musicRepo.getAllSongs()
            allSongs = loaded
            if (currentQueue.isEmpty() && loaded.isNotEmpty()) {
                setQueueAndPlay(loaded, startIndex = 0, autoPlay = false)
            }
        }
    }

    fun setQueueAndPlay(songs: List<Song>, startIndex: Int = 0, autoPlay: Boolean = true) {
        if (songs.isEmpty()) return
        currentQueue = songs
        val safeIdx = startIndex.coerceIn(0, songs.lastIndex)
        currentSong = songs[safeIdx]
        durationMs = songs[safeIdx].durationMs.coerceAtLeast(1L)

        val mediaItems = songs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id.toString())
                .setUri(song.uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .build()
                )
                .build()
        }

        mediaController?.apply {
            setMediaItems(mediaItems, safeIdx, 0L)
            prepare()
            if (autoPlay) play()
        }
    }

    fun togglePlayPause() {
        mediaController?.let { if (it.isPlaying) it.pause() else it.play() }
    }

    fun skipNext() = mediaController?.seekToNext()
    fun skipPrevious() = mediaController?.seekToPrevious()

    fun seekToFraction(fraction: Float) {
        val target = (fraction.coerceIn(0f, 1f) * durationMs).toLong()
        positionMs = target
        mediaController?.seekTo(target)
    }

    fun toggleShuffle() {
        shuffleEnabled = !shuffleEnabled
        mediaController?.shuffleModeEnabled = shuffleEnabled
    }

    fun cycleRepeatMode() {
        repeatMode = when (repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        mediaController?.repeatMode = repeatMode
    }

    fun setSpeed(speed: Float) {
        playbackSpeed = speed
        mediaController?.setPlaybackSpeed(speed)
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            sleepTimerRemainingSec = 0
            return
        }
        sleepTimerRemainingSec = minutes * 60
        sleepTimerJob = viewModelScope.launch {
            while (sleepTimerRemainingSec > 0) {
                delay(1_000L)
                sleepTimerRemainingSec--
            }
            mediaController?.pause()
        }
    }

    fun createPlaylist(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val updated = settings.value.playlists + UserPlaylist(
                id = UUID.randomUUID().toString(),
                name = trimmed,
                songIds = emptyList()
            )
            prefsRepo.savePlaylists(updated)
        }
    }

    fun addSongToPlaylist(playlistId: String, songId: Long) {
        viewModelScope.launch {
            val updated = settings.value.playlists.map { pl ->
                if (pl.id == playlistId && songId !in pl.songIds) {
                    pl.copy(songIds = pl.songIds + songId)
                } else pl
            }
            prefsRepo.savePlaylists(updated)
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            val updated = settings.value.playlists.filterNot { it.id == playlistId }
            prefsRepo.savePlaylists(updated)
        }
    }

    override fun onCleared() {
        runCatching { context.unregisterReceiver(sessionReceiver) }
        equalizerManager.release()
        super.onCleared()
    }
}
