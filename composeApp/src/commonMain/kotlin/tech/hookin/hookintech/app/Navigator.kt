package tech.hookin.hookintech.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavHostController
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Target

/** Opens links. */
class Navigator(private val controller: NavHostController, private val openAddress: (String) -> Unit) {
    /** The part of the home page that should come into view. */
    var section by mutableStateOf<String?>(null)
        private set

    private val canGoBack get() = controller.previousBackStackEntry != null

    fun open(target: Target) = when (target) {
        is Target.To -> {
            if (target.page == Page.Home && !canGoBack) section = TOP
            open(target.page)
        }
        is Target.Section -> {
            section = target.id
            open(Page.Home)
        }
        is Target.Outside -> openAddress(target.address)
    }

    private fun open(page: Page) {
        if (page == Page.Home) controller.popBackStack(page.name, inclusive = false)
        else controller.navigate(page.name) { launchSingleTop = true }
    }

    fun sectionIsShown() {
        section = null
    }

    fun goBack() {
        if (canGoBack) controller.popBackStack()
    }

    companion object {
        /** The section that the home page starts with. */
        const val TOP = "top"
    }
}

val LocalNavigator = staticCompositionLocalOf<Navigator> { error("There is no navigator") }
