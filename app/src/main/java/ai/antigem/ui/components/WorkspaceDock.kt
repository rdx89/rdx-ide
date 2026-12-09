package ai.antigem.ui.components

import ai.antigem.AppViewMode
import ai.antigem.i18n.L
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun WorkspaceLayout(
    current: AppViewMode,
    onNavigate: (AppViewMode) -> Unit,
    onSettings: () -> Unit,
    networkAvailable: Boolean,
    onOverview: (() -> Unit)?,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize().navigationBarsPadding()) {
        val wide = maxWidth >= 700.dp
        val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.weight(1f)) {
                if (wide) {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                        Column(
                            Modifier.width(96.dp).fillMaxHeight().statusBarsPadding()
                                .padding(horizontal = 8.dp, vertical = 12.dp).selectableGroup(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AppIconImage(null, Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)))
                            HorizontalDivider(Modifier.padding(vertical = 4.dp))
                            WorkspaceDestinations(current, onNavigate, onSettings, networkAvailable, onOverview, itemModifier = Modifier.fillMaxWidth())
                        }
                    }
                    VerticalDivider()
                }
                Box(Modifier.weight(1f).fillMaxHeight()) { content() }
            }
            if (!wide && !keyboardOpen) {
                HorizontalDivider()
                Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp).selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        WorkspaceDestinations(current, onNavigate, onSettings, networkAvailable, onOverview, itemModifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceDestinations(
    current: AppViewMode,
    onNavigate: (AppViewMode) -> Unit,
    onSettings: () -> Unit,
    networkAvailable: Boolean,
    onOverview: (() -> Unit)?,
    itemModifier: Modifier
) {
    // The callers supply the row/column. Use the same items in either layout.
    val primary = listOf(AppViewMode.CHAT, AppViewMode.IDE, AppViewMode.TERMINAL)
    val labels = listOf(L.common.chat, L.common.projects, L.common.terminal)
    val icons = listOf(Icons.Outlined.ChatBubbleOutline, Icons.Outlined.FolderOpen, Icons.Outlined.Terminal)
    primary.forEachIndexed { index, destination ->
        DockItem(labels[index], icons[index], current == destination, itemModifier) { onNavigate(destination) }
    }
    var toolsOpen by remember { mutableStateOf(false) }
    Box(itemModifier) {
        DockItem(L.common.rdxWorkspaceTools, Icons.Outlined.Apps, current !in primary, Modifier.fillMaxWidth()) { toolsOpen = true }
        DropdownMenu(expanded = toolsOpen, onDismissRequest = { toolsOpen = false }) {
            val tools = listOf(
                Triple(AppViewMode.BROWSER, L.common.browser, L.common.rdxBrowserHint),
                Triple(AppViewMode.FILES, L.common.files, L.common.rdxFilesHint),
                Triple(AppViewMode.NOTES, L.common.notes, L.common.rdxNotesHint),
                Triple(AppViewMode.RUN, L.common.run, L.common.rdxRunHint),
                Triple(AppViewMode.PRIVATE_SPACE, L.privateSpace.title, L.common.rdxPrivateSpaceHint),
                Triple(AppViewMode.NETWORK, L.netcap.ui.title, L.common.rdxNetworkHint)
            )
            tools.filter { networkAvailable || it.first != AppViewMode.NETWORK }.forEach { (destination, label, hint) ->
                DropdownMenuItem(
                    text = {
                        Column(Modifier.widthIn(max = 230.dp)) {
                            Text(label, style = MaterialTheme.typography.labelLarge)
                            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    onClick = {
                        toolsOpen = false
                        onNavigate(destination)
                    }
                )
            }
            HorizontalDivider()
            if (onOverview != null) {
                DropdownMenuItem(text = { Text(L.common.rdxPageOverview) }, onClick = {
                    toolsOpen = false
                    onOverview()
                })
            }
            DropdownMenuItem(text = { Text(L.common.settings) }, onClick = {
                toolsOpen = false
                onSettings()
            })
        }
    }
}

@Composable
private fun DockItem(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (selected) colors.primaryContainer else colors.surfaceContainer, label = "dockSelection")
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier.heightIn(min = 52.dp).clip(shape).background(fill)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val foreground = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
        Icon(icon, contentDescription = null, tint = foreground, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = foreground, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
