package tech.hookin.hookintech.app.media

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tech.hookin.hookintech.app.resources.Res

/** Compose draws the video's pictures itself, so that they turn and move with the tile they are on. */
@Composable
actual fun VideoView(path: String, isPlaying: Boolean, modifier: Modifier) {
    val video = remember(path) { Video(Res.getUri("files/$path")) }
    var picture by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    DisposableEffect(video) { onDispose { video.close() } }
    LaunchedEffect(video, isPlaying) {
        video.isPlaying = isPlaying
        while (true) {
            withFrameNanos { }
            withContext(Dispatchers.Default) { video.takePicture() }?.let { picture = it }
        }
    }
    Box(modifier) {
        picture?.let { Image(it, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop) }
    }
}
