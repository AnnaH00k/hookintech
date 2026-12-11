package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

private const val STEPS = 200

/** Two things on top of each other, and a handle to move the border between them. */
@Composable
fun BeforeAfter(
    label: String,
    classes: String,
    before: @Composable () -> Unit,
    after: @Composable () -> Unit,
) {
    var split by remember { mutableStateOf(STEPS / 2) }
    Div({
        css("before-after $classes")
        style { property("--split", "${split * 100.0 / STEPS}%") }
    }) {
        Div({ css("absolute inset-0") }) { before() }
        Div({ css("before-after-cover absolute inset-0") }) { after() }
        Input(InputType.Range) {
            css("before-after-slider")
            attr("min", "0")
            attr("max", "$STEPS")
            value(split)
            aria("label", label)
            onInput { split = it.value?.toInt() ?: split }
        }
        Div({
            css("before-after-handle")
            hideFromReaders()
        })
    }
}
