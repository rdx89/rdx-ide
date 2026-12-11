package com.rdxide.ui.opencode

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rdxide.data.agent.opencode.OpenCodeChatBackend
import com.rdxide.data.agent.opencode.OpenCodePreferences
import com.rdxide.data.agent.opencode.OpenCodeState
import com.rdxide.data.agent.opencode.a
import com.rdxide.data.agent.opencode.obj
import com.rdxide.data.agent.opencode.str
import com.rdxide.ui.claude.ClaudeCard
import com.rdxide.ui.components.AppToastHelper
import com.rdxide.ui.components.ChatToastType
import com.rdxide.ui.components.OpenCodeAccent
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import com.rdxide.i18n.L
import com.rdxide.ui.components.mergedIntoRow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState

/** A built-inn OpenCode provider (integration) and the saved connections the user made for it. */
private data class Integration(val id: String, val name: String, val keyLogin: Boolean, val envNames: List<String>, val connections: List<Pair<String, String>>)

private fun toast(msg: String, ok: Boolean = true) =
    AppToastHelper.showToast(msg, if (ok) ChatToastType.SUCCESS else ChatToastType.ERROR)

/** The pages of Settings → OpenCode (each opens from the OpenCode row list). */
enum class OpenCodeSettingsPage(private val titleText: () -> String, private val subtitleText: () -> String) {
    SERVER({ L.opencode.settings.opencodeCli }, { L.opencode.settings.installUpdateAndRestartOpencode }),
    DEFAULTS({ L.common.permissions }, { L.opencode.settings.whatOpencodeAsksBeforeActingAnd }),
    PROVIDERS({ "Providers" }, { "Manage connected accounts" }),
    MCP({ L.common.mcpServers }, { L.opencode.settings.toolsOpencodeCanCallPresetsAnd }),
    SKILLS({ L.common.skills }, { L.opencode.settings.addSkillsFromGithubUpdateOr })
;
    val title: String get() = titleText()
    val subtitle: String get() = subtitleText()
}

/** Settings → OpenCode: one row per page, each with its current state. */
@Composable
fun OpenCodeSettingsGroup(backend: OpenCodeChatBackend, cardBg: Color, onOpen: (OpenCodeSettingsPage) -> Unit) {
    val state by backend.state.collectAsState()
    val status by backend.status.collectAsState()
    val mode by backend.prefs.permissionMode.collectAsState()
    val connected by backend.connectedProviders.collectAsState()
    val models by backend.availableModels.collectAsState()
    var mcp by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        backend.refreshStatus()
        backend.refreshModels()
        backend.client.mcpList().onSuccess { mcp = it.size }
    }
    fun row(page: OpenCodeSettingsPage, icon: androidx.compose.ui.graphics.vector.ImageVector, value: String? = null, valueColor: Color? = null) =
        com.rdxide.ui.settings.SettingsRowItem(icon, OpenCodeAccent, page.title, value, valueColor) { onOpen(page) }
    com.rdxide.ui.settings.SettingsRowList(
        cardBg = cardBg,
        groups = listOf(
            listOf(row(OpenCodeSettingsPage.SERVER, Icons.Outlined.Dns,
                if (state == OpenCodeState.READY) status?.version ?: state.label else state.label,
                if (state == OpenCodeState.READY) OpenCodeAccent else MaterialTheme.colorScheme.error)),
            listOf(
                row(OpenCodeSettingsPage.DEFAULTS, Icons.Outlined.Tune, openCodeModeLabel(mode)),
                row(OpenCodeSettingsPage.PROVIDERS, Icons.Outlined.Cloud, connected.size.takeIf { it > 0 }?.toString()),
                row(OpenCodeSettingsPage.MCP, Icons.Outlined.Hub, mcp?.takeIf { it > 0 }?.let { "$it servers" }),
                row(OpenCodeSettingsPage.SKILLS, Icons.Outlined.Psychology)
            )
        )
    )
}

/** One page of Settings → OpenCode. */
@Composable
fun OpenCodeSettingsScreen(
    backend: OpenCodeChatBackend,
    page: OpenCodeSettingsPage = OpenCodeSettingsPage.SERVER,
    onOpenRea: () -> Unit = {},
    onOpenReaGroups: () -> Unit = {}
) {
    if (page == OpenCodeSettingsPage.SKILLS) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            com.rdxide.ui.settings.AgentSkillsPanel(com.rdxide.domain.model.AgentKind.OPENCODE, OpenCodeAccent)
        }
        return
    }
    val scope = rememberCoroutineScope()
    val state by backend.state.collectAsState()
    val status by backend.status.collectAsState()
    val mode by backend.prefs.permissionMode.collectAsState()
    val defaultAgent by backend.prefs.agent.collectAsState()
    val agents by backend.agents.collectAsState()
    val models by backend.availableModels.collectAsState()
    var integrations by remember { mutableStateOf<List<Integration>>(emptyList()) }
    var integrationsError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var restarting by remember { mutableStateOf(false) }
    var showConnect by remember { mutableStateOf(false) }

    suspend fun reload() {
        loading = true
        backend.refreshStatus()
        backend.client.get("/integration")
            .onSuccess { res ->
                integrationsError = null
                integrations = res.obj().a("data").orEmpty().mapNotNull { it.obj() }.map { o ->
                    val methods = o.a("methods").orEmpty().mapNotNull { it.obj() }
                    Integration(
                        id = o.str("id").orEmpty(),
                        name = o.str("name") ?: o.str("id").orEmpty(),
                        keyLogin = methods.any { it.str("type") == "key" },
                        envNames = methods.filter { it.str("type") == "env" }.flatMap { m -> m.a("names").orEmpty().mapNotNull { (it as? kotlinx.serialization.json.JsonPrimitive)?.content } },
                        connections = o.a("connections").orEmpty().mapNotNull { it.obj() }.map { c ->
                            (c.str("id") ?: "") to (c.str("label") ?: c.str("method") ?: c.str("type") ?: "connected")
                        }
                    )
                }.sortedBy { it.name.lowercase() }
            }
            .onFailure { integrationsError = it.message }
        loading = false
    }

    LaunchedEffect(Unit) {
        backend.refreshCliJob()
        reload()
    }
    val job by backend.cliJob.collectAsState()
    val jobRunning = job?.running == true
    // a finished install changes everything on this page
    LaunchedEffect(jobRunning) { if (!jobRunning && job != null) reload() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- server
        if (page == OpenCodeSettingsPage.SERVER) ClaudeCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.rdxide.ui.agents.AgentMark(com.rdxide.domain.model.AgentKind.OPENCODE, size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("OpenCode", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        listOfNotNull(state.label, status?.version, if (status?.running == true) L.opencode.settings.serverRunning else null).joinToString(" · "),
                        fontSize = 12.sp,
                        color = if (state == OpenCodeState.READY) OpenCodeAccent else MaterialTheme.colorScheme.error
                    )
                }
                if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else IconButton(onClick = { scope.launch { reload() } }) { Icon(Icons.Outlined.Refresh, L.common.refresh) }
            }
            status?.binary?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
            }
            if (state == OpenCodeState.NOT_INSTALLED) {
                Spacer(Modifier.height(8.dp))
                Text(
                    L.opencode.settings.opencodeIsNotInstalledOnThe,
                    fontSize = 12.5.sp, lineHeight = 17.sp
                )
            }
            if (state == OpenCodeState.NOT_INSTALLED || state == OpenCodeState.READY) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state == OpenCodeState.NOT_INSTALLED) {
                        Button(
                            onClick = { backend.startCliJob("install") },
                            enabled = !jobRunning,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OpenCodeAccent, contentColor = Color.White)
                        ) { Text(if (jobRunning) L.common.installing else L.opencode.settings.installOpencode) }
                    } else {
                        OutlinedButton(onClick = { backend.startCliJob("update") }, enabled = !jobRunning, shape = RoundedCornerShape(12.dp)) {
                            Text(if (jobRunning) L.common.checking else L.common.checkForUpdates)
                        }
                    }
                    if (jobRunning) {
                        Spacer(Modifier.width(10.dp))
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = OpenCodeAccent)
                    }
                }
                job?.let { j ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        (if (j.kind == "update") L.common.update else L.common.install) + ": " + when {
                            j.running -> "running…"
                            j.exit_code == 0 -> "done"
                            else -> "failed"
                        },
                        fontSize = 12.sp,
                        color = if (!j.running && j.exit_code != 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        j.log.trim().lines().takeLast(14).joinToString("\n"),
                        fontSize = 10.5.sp, fontFamily = FontFamily.Monospace, lineHeight = 14.sp,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp).clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)).padding(8.dp)
                    )
                }
                if (state == OpenCodeState.NOT_INSTALLED) {
                    Text(
                        "Or in a terminal on the server: curl -fsSL https://opencode.ai/v2/install | bash",
                        fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            status?.error?.takeIf { state != OpenCodeState.READY || status?.running == false }?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.error, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
            if (state == OpenCodeState.READY) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        restarting = true
                        backend.restartServer { err ->
                            restarting = false
                            if (err == null) toast(L.opencode.settings.opencodeRestarted) else toast(L.opencode.settings.restartFailedErr(err), ok = false)
                            scope.launch { reload() }
                        }
                    },
                    enabled = !restarting,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (restarting) CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp) else Icon(Icons.Outlined.Refresh, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (status?.running == true) L.opencode.settings.restartOpencode else L.opencode.settings.startOpencode)
                }
                Text(
                    L.opencode.settings.runningRepliesStopWhenOpencodeRestarts,
                    fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // ---- defaults
        if (page == OpenCodeSettingsPage.DEFAULTS) {
        SectionTitle(L.common.approvals)
        ClaudeCard {
            listOf(OpenCodePreferences.MODE_ASK, OpenCodePreferences.MODE_AUTO, OpenCodePreferences.MODE_DEFAULT).forEach { m ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { backend.setPermissionMode(m) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = mode == m, onClick = { backend.setPermissionMode(m) })
                    Column {
                        Text(openCodeModeLabel(m), fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        Text(openCodeModeDescription(m), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
            }
            Text(
                L.opencode.settings.appliesToNewChatsAndTo,
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.padding(top = 4.dp)
            )
        }
        SectionTitle(L.opencode.settings.agentForNewChats)
        ClaudeCard {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                agents.ifEmpty {
                    listOf(com.rdxide.data.agent.opencode.OpenCodeAgent("build", "build", ""), com.rdxide.data.agent.opencode.OpenCodeAgent("plan", "plan", ""))
                }.forEach { a ->
                    FilterChip(selected = defaultAgent == a.id, onClick = { backend.prefs.setAgent(a.id) }, label = { Text(a.name.replaceFirstChar { it.uppercase() }) })
                }
            }
            Text(
                L.opencode.settings.buildMakesChangesPlanOnlyReads,
                fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(top = 6.dp)
            )
        }

        }

        // ---- built-in providers: accounts and signing in
        if (page == OpenCodeSettingsPage.PROVIDERS) OpenCodeProvidersPage(backend)

        if (page == OpenCodeSettingsPage.MCP) OpenCodeMcpPage(backend, onOpenRea, onOpenReaGroups)
        Spacer(Modifier.height(24.dp))
    }


}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}
