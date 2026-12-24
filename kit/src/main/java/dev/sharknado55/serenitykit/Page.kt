package dev.sharknado55.serenitykit

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp

/** A whole screen that scrolls, with its name at the top. [moves] reads whatever moves it, see [LocalMoves]. */
@Composable
fun Page(title: String, moves: () -> Unit, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    // Another page in the same place starts at its top.
    val scroll = key(title) { rememberScrollState() }
    CompositionLocalProvider(LocalMoves provides { moves(); scroll.value }, LocalOverscrollFactory provides null) {
        Column(
            modifier.fillMaxSize().verticalScroll(scroll).statusBarsPadding().padding(top = 60.dp)
                .navigationBarsPadding().padding(16.dp, 0.dp, 16.dp, 28.dp),
        ) {
            Title(title, Modifier.padding(12.dp, 8.dp, 12.dp, 20.dp))
            content()
        }
    }
}

@Composable
fun Section(title: String) = Words(title, Type.section, Modifier.padding(12.dp, 28.dp, 12.dp, 12.dp))

@Composable
fun Group(content: @Composable ColumnScope.() -> Unit) = Column(Modifier.fillMaxWidth().glass(32.dp).padding(8.dp), content = content)

@Composable
fun Link(sign: Sign, title: String, detail: String, onTap: () -> Unit) = Row(
    Modifier.fillMaxWidth().tap(onTap = onTap).heightIn(min = 68.dp).padding(horizontal = 16.dp, vertical = 8.dp),
    Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
) {
    SignIcon(sign, 26.dp)
    Column(Modifier.weight(1f)) {
        Words(title, Type.body)
        Words(detail, Type.small, color = Ink.soft)
    }
    SignIcon(Sign.Next, 18.dp, color = Ink.soft)
}

@Composable
fun Toggle(title: String, detail: String, on: Boolean, onChange: (Boolean) -> Unit) = Row(
    Modifier.fillMaxWidth().tap(role = Role.Switch) { onChange(!on) }.semantics { toggleableState = ToggleableState(on) }
        .heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 8.dp),
    Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
) {
    Column(Modifier.weight(1f)) {
        Words(title, Type.body, lines = 1)
        if (detail.isNotEmpty()) Words(detail, Type.small, color = Ink.soft)
    }
    Switch(on)
}
