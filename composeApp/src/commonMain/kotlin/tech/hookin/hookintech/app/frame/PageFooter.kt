package tech.hookin.hookintech.app.frame

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.hookin.hookintech.app.LocalNavigator
import tech.hookin.hookintech.app.LocalWindow
import tech.hookin.hookintech.app.Palette
import tech.hookin.hookintech.app.ui.Grid
import tech.hookin.hookintech.app.ui.RoundButton
import tech.hookin.hookintech.app.ui.ShimmeringLine
import tech.hookin.hookintech.app.ui.Size
import tech.hookin.hookintech.app.ui.Title
import tech.hookin.hookintech.app.ui.Words
import tech.hookin.hookintech.app.ui.opens
import tech.hookin.hookintech.content.Navigation

@Composable
fun PageFooter() = Column(Modifier.fillMaxWidth().background(Palette.background).navigationBarsPadding()) {
    val isLarge = LocalWindow.current.isLarge
    ShimmeringLine()
    val modifier = Modifier.padding(horizontal = 24.dp, vertical = 56.dp)
    if (isLarge) Row(modifier, Arrangement.spacedBy(80.dp)) {
        Contacts()
        Pages(columns = 3)
    } else Column(modifier, Arrangement.spacedBy(40.dp)) {
        Contacts()
        Pages(columns = 2)
    }
}

@Composable
private fun Contacts() = Column {
    val navigator = LocalNavigator.current
    Title("Contact us", Size.XL3)
    FlowRow(Modifier.padding(top = 16.dp), Arrangement.spacedBy(4.dp)) {
        for (contact in Navigation.contacts) {
            RoundButton(contact.icon, contact.label, color = Palette.bark, size = 48.dp) { navigator.open(contact.target) }
        }
    }
}

@Composable
private fun Pages(columns: Int) = Grid(Navigation.footer, columns, 0.dp) { link ->
    Words(link.label, modifier = Modifier.opens(link.target).padding(vertical = 8.dp))
}
