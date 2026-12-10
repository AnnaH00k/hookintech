package tech.hookin.hookintech.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalStillness
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.media.VideoView
import tech.hookin.hookintech.app.ui.PictureView
import tech.hookin.hookintech.app.ui.RoundButton
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.opens
import tech.hookin.hookintech.app.ui.watchVisibility
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.content.Preview
import tech.hookin.hookintech.content.Target

/** A website as a silent, slowly scrolling video, or its first picture. Fills its parent. */
@Composable
fun SiteScreen(preview: Preview, hasVideo: Boolean, isPlaying: Boolean) {
    PictureView(Picture(preview.poster, ""), Modifier.fillMaxSize())
    if (hasVideo) VideoView(preview.mp4, isPlaying, Modifier.fillMaxSize())
}

/** A website in a browser frame. Its video plays while it is in view. A tap opens the site. */
@Composable
fun SitePreview(preview: Preview) {
    val isStill = LocalStillness.current
    var isInView by remember { mutableStateOf(false) }
    var mayPlay by remember { mutableStateOf(!isStill) }
    val shape = RoundedCornerShape(12.dp)
    Column(Modifier.clip(shape).background(Palette.raised).border(1.dp, Palette.edge, shape).opens(Target.Outside(preview.url))) {
        Words(
            preview.address,
            Size.SM,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            align = TextAlign.Center,
            isOneLine = true,
        )
        Box(Modifier.fillMaxWidth().aspectRatio(1.6f).watchVisibility { isInView = it }) {
            SiteScreen(preview, hasVideo = isInView, isPlaying = mayPlay)
            RoundButton(
                if (mayPlay) Icon.Pause else Icon.Play,
                "${if (mayPlay) "Pause" else "Play"} the ${preview.name} video",
                Modifier.align(Alignment.BottomEnd).padding(12.dp),
                background = Palette.background.copy(alpha = 0.8f),
            ) { mayPlay = !mayPlay }
        }
    }
}
