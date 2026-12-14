package com.example.tapedot

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tapedot.ui.components.MiniPlayer
import com.example.tapedot.ui.screens.LibraryScreen
import com.example.tapedot.ui.screens.NowPlayingScreen
import com.example.tapedot.ui.theme.Ndot82
import com.example.tapedot.ui.theme.TapedotTheme
import com.example.tapedot.viewmodel.MusicViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val musicViewModel: MusicViewModel = viewModel()
            val settings by musicViewModel.settings.collectAsStateWithLifecycle()

            TapedotTheme(isDarkMode = settings.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TapedotRoot(viewModel = musicViewModel)
                }
            }
        }
    }
}

@Composable
fun TapedotRoot(viewModel: MusicViewModel) {
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var selectedNavTab by remember { mutableIntStateOf(0) }
    var permissionGranted by remember { mutableStateOf(false) }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) viewModel.scanLocalMusic()
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(audioPermission)
    }

    val toggleTheme: () -> Unit = {
        scope.launch { viewModel.prefsRepo.setDarkMode(!settings.isDarkMode) }
    }

    Scaffold(
        bottomBar = {
            Column {
                val activeSong = viewModel.currentSong
                if (selectedNavTab == 1 && activeSong != null) {
                    val progress = (viewModel.positionMs.toFloat() / viewModel.durationMs.toFloat()).coerceIn(0f, 1f)
                    MiniPlayer(
                        song = activeSong,
                        isPlaying = viewModel.isPlaying,
                        progress = progress,
                        onTogglePlay = { viewModel.togglePlayPause() },
                        onNext = { viewModel.skipNext() },
                        onOpenPlayer = { selectedNavTab = 0 }
                    )
                }

                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = selectedNavTab == 0,
                        onClick = { selectedNavTab = 0 },
                        icon = { Icon(Icons.Rounded.Album, contentDescription = null) },
                        label = { Text("PLAYER", fontFamily = Ndot82) }
                    )
                    NavigationBarItem(
                        selected = selectedNavTab == 1,
                        onClick = { selectedNavTab = 1 },
                        icon = { Icon(Icons.Rounded.LibraryMusic, contentDescription = null) },
                        label = { Text("LIBRARY (${viewModel.allSongs.size})", fontFamily = Ndot82) }
                    )
                }
            }
        }
    ) { innerPadding ->
        if (!permissionGranted && viewModel.allSongs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("AUDIO PERMISSION REQUIRED", fontFamily = Ndot82, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Grant local audio storage access to scan your music library.")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { permissionLauncher.launch(audioPermission) }) {
                    Text("GRANT ACCESS", fontFamily = Ndot82)
                }
            }
        } else {
            when (selectedNavTab) {
                0 -> NowPlayingScreen(
                    viewModel = viewModel,
                    settings = settings,
                    onToggleTheme = toggleTheme,
                    modifier = Modifier.padding(innerPadding)
                )
                1 -> LibraryScreen(
                    viewModel = viewModel,
                    settings = settings,
                    onToggleTheme = toggleTheme,
                    onSongSelected = { selectedNavTab = 0 },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
