package tech.hookin.hookintech.app.media

import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import tech.hookin.hookintech.app.resources.Res

@Composable
actual fun VideoView(path: String, isPlaying: Boolean, modifier: Modifier) {
    val context = LocalContext.current
    val player = remember(path) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            trackSelectionParameters = trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                .build()
            setMediaItem(MediaItem.fromUri(Res.getUri("files/$path")))
            prepare()
        }
    }
    val state by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val mayPlay = isPlaying && state.isAtLeast(Lifecycle.State.STARTED)
    LaunchedEffect(player, mayPlay) { player.playWhenReady = mayPlay }
    DisposableEffect(player) { onDispose { player.release() } }
    AndroidView(
        factory = { TextureView(it).apply { isOpaque = false } },
        modifier = modifier,
        update = { player.setVideoTextureView(it) },
    )
}
