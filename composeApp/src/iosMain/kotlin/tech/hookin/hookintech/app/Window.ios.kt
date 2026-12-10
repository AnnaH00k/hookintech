package tech.hookin.hookintech.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
actual fun prefersStillness(): Boolean = remember { UIAccessibilityIsReduceMotionEnabled() }
