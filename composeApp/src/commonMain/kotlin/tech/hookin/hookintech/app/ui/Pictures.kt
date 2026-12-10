package tech.hookin.hookintech.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import tech.hookin.hookintech.app.resources.Res
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.LineIcon
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.graphics.Pixels

private suspend fun loadBitmap(path: String): ImageBitmap = withContext(Dispatchers.Default) {
    Res.readBytes("files/$path").decodeToImageBitmap()
}

/** Loads a picture and reads its pixels. */
suspend fun loadPixels(path: String): Pixels = withContext(Dispatchers.Default) {
    val bitmap = loadBitmap(path)
    val colors = IntArray(bitmap.width * bitmap.height)
    bitmap.readPixels(colors)
    val bytes = ByteArray(colors.size * 4)
    colors.forEachIndexed { index, color ->
        bytes[index * 4] = (color shr 16).toByte()
        bytes[index * 4 + 1] = (color shr 8).toByte()
        bytes[index * 4 + 2] = color.toByte()
        bytes[index * 4 + 3] = (color shr 24).toByte()
    }
    Pixels(bitmap.width, bitmap.height, bytes)
}

/** A picture of the app. It appears once it has loaded, so its place needs a size of its own. */
@Composable
fun PictureView(picture: Picture, modifier: Modifier, scale: ContentScale = ContentScale.Crop) {
    var bitmap by remember(picture.path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(picture.path) { bitmap = loadBitmap(picture.path) }
    Box(modifier) {
        bitmap?.let { Image(it, picture.alt.ifEmpty { null }, Modifier.matchParentSize(), contentScale = scale) }
    }
}

fun pathOf(svg: String): Path = PathParser().parsePathString(svg).toPath()

@Composable
fun IconView(icon: Icon, size: Dp, color: Color, modifier: Modifier = Modifier) =
    SvgIcon(icon.path, Icon.SIZE, size, color, Fill, modifier)

private val outline = Stroke(LineIcon.WIDTH.toFloat(), cap = StrokeCap.Round, join = StrokeJoin.Round)

@Composable
fun IconView(icon: LineIcon, size: Dp, color: Color, modifier: Modifier = Modifier) =
    SvgIcon(icon.path, LineIcon.SIZE, size, color, outline, modifier)

@Composable
private fun SvgIcon(svg: String, svgSize: Int, size: Dp, color: Color, style: DrawStyle, modifier: Modifier) {
    val path = remember(svg) { pathOf(svg) }
    Canvas(modifier.size(size)) {
        scale(this.size.width / svgSize, pivot = Offset.Zero) { drawPath(path, color, style = style) }
    }
}
