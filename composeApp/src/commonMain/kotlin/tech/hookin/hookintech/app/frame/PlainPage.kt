package tech.hookin.hookintech.app.frame

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/** The frame of a page with a look of its own. */
@Composable
fun PlainPage(background: Color, content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().background(background).verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    content = content,
)
