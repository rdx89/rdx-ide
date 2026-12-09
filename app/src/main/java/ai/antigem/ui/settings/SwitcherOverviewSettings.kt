package ai.antigem.ui.settings

import ai.antigem.data.preferences.AuthPreferences
import ai.antigem.theme.ClaudeTerracotta
import ai.antigem.ui.components.mergedIntoRow
import ai.antigem.ui.components.toggleRowSemantics
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ai.antigem.i18n.L

/** The page overview's mode as state: "SWITCHER" (the switcher pill opens it), "OWN_PILL" (a second pill) or "OFF". */
@Composable
fun rememberPageOverviewMode(): String {
    val context = LocalContext.current
    val prefs = remember(context) { AuthPreferences(context) }
    val mode by prefs.pageOverviewMode.collectAsState(initial = prefs.getPageOverviewModeSync())
    return mode
}

@Composable
fun SwitcherOverviewOptions() {
    val context = LocalContext.current
    val prefs = remember(context) { AuthPreferences(context) }
    val scope = rememberCoroutineScope()
    val mode = rememberPageOverviewMode()
    val layout by prefs.pageOverviewLayout.collectAsState(initial = prefs.getPageOverviewLayoutSync())
    val keepScroll by prefs.pageOverviewKeepScroll.collectAsState(initial = prefs.getPageOverviewKeepScrollSync())
    val twoFingerTap by prefs.pageOverviewTwoFingerTap.collectAsState(initial = prefs.getPageOverviewTwoFingerTapSync())
    val overviewOn = mode == "SWITCHER" || mode == "OWN_PILL"
    val saveMode: (String) -> Unit = { m -> scope.launch { prefs.savePageOverviewMode(m) } }

    Column(modifier = Modifier.fillMaxWidth()) {
        SettingSwitchRow(
            title = L.settings.switcherOverviewSettings.pageOverview,
            description = L.settings.switcherOverviewSettings.everyPageAsACardWith,
            checked = overviewOn,
            onCheckedChange = { on -> saveMode(if (on) "SWITCHER" else "OFF") }
        )
        if (overviewOn) {
            Spacer(modifier = Modifier.height(12.dp))
            ChoiceRow(
                title = L.settings.switcherOverviewSettings.overviewLayout,
                options = listOf(
                    Triple("LARGE", L.settings.switcherOverviewSettings.largeCards, L.settings.switcherOverviewSettings.twoBigCardsARowScrolls),
                    Triple("FIT", L.settings.switcherOverviewSettings.fitScreen, L.settings.switcherOverviewSettings.everyPageAtOnceNoScrolling),
                    Triple("LIST", L.common.list, L.settings.switcherOverviewSettings.namesAndStatusNoPictures)
                ),
                selected = layout,
                onSelect = { l -> scope.launch { prefs.savePageOverviewLayout(l) } }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingSwitchRow(
                title = L.settings.switcherOverviewSettings.keepScrollPosition,
                description = L.settings.switcherOverviewSettings.keepScrollPositionHint,
                checked = keepScroll,
                onCheckedChange = { on -> scope.launch { prefs.savePageOverviewKeepScroll(on) } }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingSwitchRow(
                title = L.settings.switcherOverviewSettings.twoFingerTap,
                description = L.settings.switcherOverviewSettings.twoFingerTapHint,
                checked = twoFingerTap,
                onCheckedChange = { on -> scope.launch { prefs.savePageOverviewTwoFingerTap(on) } }
            )
        }
    }
}

/** A title, the chosen option's explanation and one button per option (the first option is the default). */
@Composable
private fun ChoiceRow(
    title: String,
    options: List<Triple<String, String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val current = options.firstOrNull { it.first == selected } ?: options.first()
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = current.third,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (id, label, _) ->
                val isSelected = id == current.first
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { if (!isSelected) onSelect(id) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) ClaudeTerracotta.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) ClaudeTerracotta else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) ClaudeTerracotta else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().toggleRowSemantics(checked, onCheckedChange),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ClaudeTerracotta
            ),
            modifier = Modifier.mergedIntoRow()
        )
    }
}

/**
 * Size slider (60%–140% in 5% steps) with a preview of the collapsed pill at that size (the pill itself is hidden
 * behind Settings, so the preview shows the size while dragging).
 */
