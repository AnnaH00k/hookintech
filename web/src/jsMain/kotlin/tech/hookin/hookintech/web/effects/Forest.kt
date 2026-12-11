package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.math.roundToInt
import kotlin.random.Random
import org.jetbrains.compose.web.dom.Div
import tech.hookin.hookintech.web.ui.Svg
import tech.hookin.hookintech.web.ui.SvgPath
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** How firs at a certain distance look, and how fast they move out of the way. */
private class FirRow(val color: String, val height: Int, val trees: Int, val speed: Double, val seed: Int)

private val rows = listOf(
    FirRow("#24361c", height = 480, trees = 11, speed = 0.45, seed = 3),
    FirRow("#152110", height = 680, trees = 7, speed = 0.8, seed = 8),
    FirRow("#0a1109", height = 900, trees = 5, speed = 1.3, seed = 21),
)

private const val WIDTH = 800
private const val HEIGHT = 1000
private const val GROUND = 40
private const val BRANCHES = 13

/** Rows of firs that part while scrolling, as if you walked between them. The style needs --progress. */
@Composable
fun Forest() = Div({
    css("pointer-events-none absolute inset-0 overflow-hidden")
    hideFromReaders()
}) {
    for (row in rows) for (side in listOf(-1, 1)) {
        val path = remember { drawFirs(row, Random(row.seed + side)) }
        Svg("forest-row ${if (side < 0) "forest-left" else "forest-right"}", "0 0 $WIDTH $HEIGHT", {
            attr("preserveAspectRatio", if (side < 0) "xMaxYMax slice" else "xMinYMax slice")
            attr("style", "--speed: ${row.speed * side}; --grow: ${row.speed}")
        }) {
            SvgPath(path) { attr("fill", row.color) }
        }
    }
}

private fun drawFirs(row: FirRow, random: Random): String = buildString {
    val step = WIDTH / row.trees
    for (tree in 0..row.trees) {
        val middle = tree * step + random.nextInt(-step / 4, step / 4 + 1)
        val height = row.height * random.nextDouble(0.65, 1.0)
        append(drawFir(middle, height, height * random.nextDouble(0.17, 0.23), random))
    }
    append("M0 ${HEIGHT - GROUND}H${WIDTH}V${HEIGHT}H0Z")
}

/** Down along one side from branch to branch, and up again on the other. */
private fun drawFir(middle: Int, height: Double, half: Double, random: Random): String {
    val top = HEIGHT - height
    val left = mutableListOf<String>()
    val right = mutableListOf<String>()
    fun point(x: Double, y: Double) = "L${x.roundToInt()} ${y.roundToInt()}"
    for (branch in 1..BRANCHES) {
        val y = top + height * branch / BRANCHES
        val root = y - height * 0.018
        val reach = half * branch / BRANCHES
        val one = reach * random.nextDouble(0.8, 1.15)
        val other = reach * random.nextDouble(0.8, 1.15)
        left += point(middle - one, y) + point(middle - one * 0.5, root)
        right += point(middle + other * 0.5, root) + point(middle + other, y)
    }
    return "M$middle ${top.roundToInt()}" + left.joinToString("") + right.asReversed().joinToString("") + "Z"
}
