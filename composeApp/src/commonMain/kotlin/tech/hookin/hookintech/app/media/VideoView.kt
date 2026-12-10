package tech.hookin.hookintech.app.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** A silent video without end. It is see-through until its first frame is there. */
@Composable
expect fun VideoView(path: String, isPlaying: Boolean, modifier: Modifier)
