package com.any.thing.tester.ui.composables

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private const val TAG = "VideoTester"

@Preview
@Composable
fun VideoTesterScreen(modifier: Modifier) {

    val context = LocalContext.current

    var videoUrl by remember { mutableStateOf("") }
    var showPlayer by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    var player: ExoPlayer? by remember { mutableStateOf(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        OutlinedTextField(
            value = videoUrl,
            onValueChange = { videoUrl = it },
            label = { Text("Enter video URL") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                errorText = null
                if (videoUrl.isNotBlank()) {
                    Log.d(TAG, "Play clicked with URL: $videoUrl")
                    showPlayer = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Play Video")
        }

        errorText?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (showPlayer) {

            DisposableEffect(videoUrl) {

                Log.d(TAG, "Initializing player")

                player = ExoPlayer.Builder(context).build().apply {

                    addListener(object : Player.Listener {

                        override fun onPlaybackStateChanged(state: Int) {
                            Log.d(
                                TAG,
                                "Playback state changed: ${
                                    when (state) {
                                        Player.STATE_IDLE -> "IDLE"
                                        Player.STATE_BUFFERING -> "BUFFERING"
                                        Player.STATE_READY -> "READY"
                                        Player.STATE_ENDED -> "ENDED"
                                        else -> "UNKNOWN"
                                    }
                                }"
                            )
                        }

                        override fun onPlayerError(error: PlaybackException) {
                            Log.e(
                                TAG,
                                "Player error: ${error.errorCodeName}",
                                error
                            )

                            errorText =
                                "Playback error: ${error.errorCodeName}"
                        }
                    })

                    val uri = Uri.parse(videoUrl.trim())
                    Log.d(TAG, "Preparing media item: $uri")

                    setMediaItem(MediaItem.fromUri(uri))
                    prepare()
                    playWhenReady = true
                }

                onDispose {
                    Log.d(TAG, "Releasing player")
                    player?.release()
                    player = null
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {

                AndroidView(
                    factory = {
                        PlayerView(it).apply {
                            this.player = player
                            useController = true
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = {
                        Log.d(TAG, "Close player clicked")
                        showPlayer = false
                        errorText = null
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Player"
                    )
                }
            }
        }
    }
}