@file:OptIn(ExperimentalForeignApi::class)

package tech.hookin.hookintech.app.media

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.AVPlayerItemVideoOutput
import platform.AVFoundation.addOutput
import platform.AVFoundation.muted
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.preventsDisplaySleepDuringVideoPlayback
import platform.AVFoundation.seekToTime
import platform.CoreFoundation.CFRetain
import platform.CoreFoundation.CFStringRef
import platform.CoreMedia.CMTimeMake
import platform.CoreVideo.CVPixelBufferGetBaseAddress
import platform.CoreVideo.CVPixelBufferGetBytesPerRow
import platform.CoreVideo.CVPixelBufferGetHeight
import platform.CoreVideo.CVPixelBufferGetWidth
import platform.CoreVideo.CVPixelBufferLockBaseAddress
import platform.CoreVideo.CVPixelBufferRef
import platform.CoreVideo.CVPixelBufferRelease
import platform.CoreVideo.CVPixelBufferUnlockBaseAddress
import platform.CoreVideo.kCVPixelBufferHeightKey
import platform.CoreVideo.kCVPixelBufferLock_ReadOnly
import platform.CoreVideo.kCVPixelBufferPixelFormatTypeKey
import platform.CoreVideo.kCVPixelBufferWidthKey
import platform.CoreVideo.kCVPixelFormatType_32BGRA
import platform.Foundation.CFBridgingRelease
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.QuartzCore.CACurrentMediaTime

/** Pictures are asked for in this size. More would not be seen on a phone. */
private const val WIDTH = 800
private const val HEIGHT = 500

/** A silent video without end, as a row of pictures. */
internal class Video(address: String) {
    private val output = AVPlayerItemVideoOutput(
        pixelBufferAttributes = mapOf(
            textOf(kCVPixelBufferPixelFormatTypeKey) to kCVPixelFormatType_32BGRA,
            textOf(kCVPixelBufferWidthKey) to WIDTH,
            textOf(kCVPixelBufferHeightKey) to HEIGHT,
        ),
    )
    private val item = AVPlayerItem(uRL = NSURL(string = address)).apply { addOutput(output) }
    private val player = AVPlayer(playerItem = item).apply {
        muted = true
        preventsDisplaySleepDuringVideoPlayback = false
    }
    private val repetition = NSNotificationCenter.defaultCenter.addObserverForName(
        AVPlayerItemDidPlayToEndTimeNotification,
        item,
        NSOperationQueue.mainQueue,
    ) {
        player.seekToTime(CMTimeMake(0, 1))
        if (isPlaying) player.play()
    }

    var isPlaying = false
        set(value) {
            field = value
            if (value) player.play() else player.pause()
        }

    /** The picture for this moment, or null if it is still the same. */
    fun takePicture(): ImageBitmap? {
        val time = output.itemTimeForHostTime(CACurrentMediaTime())
        if (!output.hasNewPixelBufferForItemTime(time)) return null
        val buffer = output.copyPixelBufferForItemTime(time, null) ?: return null
        return read(buffer).also { CVPixelBufferRelease(buffer) }
    }

    private fun read(buffer: CVPixelBufferRef): ImageBitmap? {
        CVPixelBufferLockBaseAddress(buffer, kCVPixelBufferLock_ReadOnly)
        val height = CVPixelBufferGetHeight(buffer).toInt()
        val rowBytes = CVPixelBufferGetBytesPerRow(buffer).toInt()
        val bytes = CVPixelBufferGetBaseAddress(buffer)?.reinterpret<ByteVar>()?.readBytes(rowBytes * height)
        CVPixelBufferUnlockBaseAddress(buffer, kCVPixelBufferLock_ReadOnly)
        val info = ImageInfo(CVPixelBufferGetWidth(buffer).toInt(), height, ColorType.BGRA_8888, ColorAlphaType.OPAQUE)
        return bytes?.let { Image.makeRaster(info, it, rowBytes).toComposeImageBitmap() }
    }

    fun close() {
        NSNotificationCenter.defaultCenter.removeObserver(repetition)
        player.pause()
    }
}

private fun textOf(text: CFStringRef?): Any? = CFBridgingRelease(CFRetain(text))
