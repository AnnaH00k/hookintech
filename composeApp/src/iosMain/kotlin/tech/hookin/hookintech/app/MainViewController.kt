@file:OptIn(ExperimentalForeignApi::class)

package tech.hookin.hookintech.app

import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.UIKit.UIViewController

/** The whole app, for Swift. */
fun MainViewController(): UIViewController {
    // The silent videos must not stop the music of other apps.
    AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, null)
    return ComposeUIViewController { App() }
}
