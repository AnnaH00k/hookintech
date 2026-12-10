package tech.hookin.hookintech.app.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.PictureView
import tech.hookin.hookintech.app.ui.RoundButton
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.orb
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Photo

/** A few small photos. A tap shows one of them large. */
@Composable
fun LabPhotos() {
    var opened by remember { mutableStateOf<Photo?>(null) }
    val isWide = LocalWindow.current.isWide
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Title(HomeContent.PHOTOS, if (isWide) Size.XL3 else Size.XL2, modifier = Modifier.orb(), align = TextAlign.Center)
        Grid(
            HomeContent.labPhotos,
            columns = if (isWide) 4 else 2,
            gap = 12.dp,
            Modifier.padding(top = 24.dp).widthIn(max = if (isWide) 672.dp else 320.dp),
        ) { photo ->
            PictureView(
                photo.small,
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button) { opened = photo },
            )
        }
    }
    opened?.let { PhotoDialog(it) { opened = null } }
}

/** A tap anywhere closes it. */
@Composable
private fun PhotoDialog(photo: Photo, close: () -> Unit) =
    Dialog(close, DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().clickable(onClick = close), contentAlignment = Alignment.Center) {
            Box(Modifier.widthIn(max = 1000.dp).fillMaxWidth(0.92f)) {
                PictureView(photo.large, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)))
                RoundButton(
                    Icon.Close,
                    "Close",
                    Modifier.align(Alignment.TopEnd).padding(12.dp),
                    Palette.background.copy(alpha = 0.8f),
                    onClick = close,
                )
            }
        }
    }
