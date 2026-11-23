package com.noop.ui

import com.noop.ui.forge.Forge
import com.noop.ui.forge.ForgeMetrics
import com.noop.ui.forge.ForgeCard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.SouthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noop.R
import com.noop.core.CoreCoach
import org.json.JSONObject

/**
 * The coaching and data-access cards of the iOS coach settings (`CoachSettingsView`'s Coaching and Privacy & data
 * pages): coaching style, reply length, proactive messages, emoji, summarising past chats, the privacy level and
 * each data-access purpose. Every value lives in the shared coach; every label comes from the iOS catalogue.
 */
@Composable
internal fun CoachSharedSettingsCards(vm: CoachViewModel) {
    val settings by vm.coachSettings.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.loadCoachSettings() }
    val s = settings ?: return
    fun set(key: String, value: Any) = vm.updateCoachSettings(JSONObject().put(key, value))
    val l = s.labels

    // Quick presets (`presetBar`): one tap sets style, voice, emoji, proactive messages and reply length.
    if (s.presets.isNotEmpty()) ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(l["presets"].orEmpty(), style = Forge.type.subhead, color = Forge.colors.text)
            Text(l["presetsDetail"].orEmpty(), style = Forge.type.footnote, color = Forge.colors.textSecondary)
            s.presets.forEach { p ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { set("preset", p.id) }
                        .padding(vertical = 4.dp)) {
                    Text(p.label, style = Forge.type.subhead, color = Forge.colors.text)
                    Text(p.detail, style = Forge.type.footnote, color = Forge.colors.textSecondary)
                }
            }
        }
    }
    ChoiceCard(uiString(R.string.coach_settings_style), s.personas, s.persona) { set("persona", it) }
    ChoiceCard(uiString(R.string.coach_settings_length), s.verbosities, s.verbosity) { set("verbosity", it) }
    ChoiceCard(uiString(R.string.coach_settings_proactive), s.proactives, s.proactive) { set("proactive", it) }
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ToggleRow(uiString(R.string.coach_settings_emoji), null, s.emoji) { set("emoji", it) }
            ToggleRow(uiString(R.string.coach_settings_summarise), s.autoSummarizeDetail, s.autoSummarize) {
                set("autoSummarize", it)
            }
        }
    }
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Overline(uiString(R.string.coach_settings_privacy_level))
            Segmented(s.accessModes, s.accessMode) { set("accessMode", it) }
            s.purposes.forEach { p ->
                ToggleRow(p.label, p.detail, p.on) { vm.updateCoachSettings(JSONObject().put("purpose", p.id).put("on", it)) }
            }
        }
    }
}

/** "Show Coach on Today" and its avatar switch (`coachVisibilityBar`); shown while the coach is switched on. */
@Composable
internal fun CoachTodayCard(vm: CoachViewModel) {
    val settings by vm.coachSettings.collectAsStateWithLifecycle()
    val s = settings ?: return
    val context = androidx.compose.ui.platform.LocalContext.current
    if (!BottomBarStyleStore.coachEnabled) return
    var shown by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(CoachTodayPrefs.shown(context)) }
    var avatar by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(CoachTodayPrefs.avatar(context)) }
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ToggleRow(s.labels["today"].orEmpty(), s.labels["todayDetail"], shown) { shown = it; CoachTodayPrefs.setShown(context, it) }
            if (shown) ToggleRow(s.labels["todayAvatar"].orEmpty(), s.labels["todayAvatarDetail"], avatar) {
                avatar = it; CoachTodayPrefs.setAvatar(context, it)
            }
        }
    }
    if (shown) CoachEntryCard(s.labels)
}

/**
 * "Coach entry" (`coachEntryBar`): the banner and the floating button, each on its own, and while the button shows,
 * its corner (`buttonPlacementControls`: four icons, none lit once it was dragged) and the lock.
 */
@Composable
private fun CoachEntryCard(labels: Map<String, String>) {
    val context = androidx.compose.ui.platform.LocalContext.current
    CoachTodayPrefs.version // read, so a change made here draws the card again
    val floating = CoachTodayPrefs.floating(context)
    val corner = CoachTodayPrefs.corner(context)
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(labels["entry"].orEmpty(), style = Forge.type.subhead, color = Forge.colors.text)
                Text(labels["entryDetail"].orEmpty(), style = Forge.type.footnote, color = Forge.colors.textSecondary)
            }
            ToggleRow(labels["banner"].orEmpty(), labels["bannerDetail"], CoachTodayPrefs.banner(context)) {
                CoachTodayPrefs.setBanner(context, it)
            }
            ToggleRow(labels["floating"].orEmpty(), labels["floatingDetail"], floating) {
                CoachTodayPrefs.setFloating(context, it)
            }
            if (floating) {
                Overline(labels["position"].orEmpty())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CoachTodayPrefs.corners.forEach { c ->
                        val on = c == corner
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .background(if (on) Forge.colors.accent else Forge.colors.inset)
                                .clickable { CoachTodayPrefs.setCorner(context, c) }
                                .padding(vertical = 9.dp)
                                .semantics { this.selected = on },
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.material3.Icon(cornerIcon(c), contentDescription = labels["corner.$c"],
                                tint = if (on) Color.White else Forge.colors.textSecondary)
                        }
                    }
                }
                val cornerKey = if (corner == "custom") "dragged" else "pinned.$corner"
                Text(labels[cornerKey].orEmpty(), style = Forge.type.footnote, color = Forge.colors.textSecondary)
                ToggleRow(labels["lock"].orEmpty(), labels["lockDetail"], CoachTodayPrefs.locked(context)) {
                    CoachTodayPrefs.setLocked(context, it)
                }
            }
        }
    }
}

private fun cornerIcon(corner: String) = when (corner) {
    "topLeading" -> androidx.compose.material.icons.Icons.Rounded.NorthWest
    "topTrailing" -> androidx.compose.material.icons.Icons.Rounded.NorthEast
    "bottomLeading" -> androidx.compose.material.icons.Icons.Rounded.SouthWest
    else -> androidx.compose.material.icons.Icons.Rounded.SouthEast
}

/** "Enable AI Coach" (`coachFeatureBar`): off hides the coach and its check-ins; chats and data stay saved. */
@Composable
internal fun CoachFeatureCard(vm: CoachViewModel) {
    val settings by vm.coachSettings.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.loadCoachSettings() }
    val s = settings ?: return
    val context = androidx.compose.ui.platform.LocalContext.current
    val on = BottomBarStyleStore.coachEnabled
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        ToggleRow(s.labels["feature"].orEmpty(), s.labels[if (on) "featureOn" else "featureOff"], on) {
            vm.setCoachFeature(context, it)
        }
    }
}

/**
 * The background models per role (`backgroundModelsSection`): chat summaries, card analyses and the closer look,
 * each empty to fall back as on iOS. A model name is saved when the field loses focus or Done is pressed.
 */
@Composable
internal fun CoachBackgroundModelsCard(vm: CoachViewModel) {
    val settings by vm.coachSettings.collectAsStateWithLifecycle()
    val s = settings ?: return
    val l = s.labels
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(l["models"].orEmpty(), style = Forge.type.subhead, color = Forge.colors.text)
                Text(l["modelsDetail"].orEmpty(), style = Forge.type.footnote, color = Forge.colors.textSecondary)
            }
            RoleModelField(l["summary"], l["summaryDetail"], s.memoryModel, null) {
                vm.updateCoachSettings(JSONObject().put("memoryModel", it))
            }
            RoleModelField(l["card"], l["cardDetail"], s.cardModel, null) {
                vm.updateCoachSettings(JSONObject().put("cardModel", it))
            }
            RoleModelField(l["deep"], l["deepDetail"], s.deepModel, l["deepOff"]) {
                vm.updateCoachSettings(JSONObject().put("deepModel", it))
            }
        }
    }
}

@Composable
private fun RoleModelField(title: String?, caption: String?, value: String, emptyLabel: String?, onSave: (String) -> Unit) {
    var draft by androidx.compose.runtime.saveable.rememberSaveable(value) { androidx.compose.runtime.mutableStateOf(value) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title.orEmpty(), style = Forge.type.subhead, color = Forge.colors.text)
        Text(caption.orEmpty(), style = Forge.type.footnote, color = Forge.colors.textSecondary)
        androidx.compose.material3.OutlinedTextField(
            value = draft, onValueChange = { draft = it }, singleLine = true, colors = noopFieldColors(),
            placeholder = emptyLabel?.let { { Text(it, color = Forge.colors.textTertiary) } },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { if (draft != value) onSave(draft.trim()) }),
            modifier = Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused && draft != value) onSave(draft.trim()) },
        )
    }
}

/** What the questions cost (`tokenUsageBar`, `cumulativeUsageBar`), shown once a question was counted. */
@Composable
internal fun CoachUsageCard(vm: CoachViewModel) {
    val settings by vm.coachSettings.collectAsStateWithLifecycle()
    val s = settings ?: return
    if (s.usage.isEmpty()) return
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(s.labels["usage"].orEmpty(), style = Forge.type.subhead, color = Forge.colors.text)
            s.usage.forEach { u ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(u.title, style = Forge.type.caption, color = Forge.colors.textTertiary)
                    Text(u.line, style = Forge.type.footnote, color = Forge.colors.textSecondary)
                    u.detail?.let { Text(it, style = Forge.type.footnote, color = Forge.colors.textTertiary) }
                }
            }
            Text(s.labels["usageNote"].orEmpty(), style = Forge.type.caption, color = Forge.colors.textSecondary)
        }
    }
}

/** A segmented choice with the selected option's one-line explanation under it. */
@Composable
private fun ChoiceCard(title: String, choices: List<CoreCoach.Choice>, selected: String, onPick: (String) -> Unit) {
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Overline(title)
            Segmented(choices, selected, onPick)
            choices.firstOrNull { it.id == selected }?.detail?.takeIf { it.isNotEmpty() }?.let {
                Text(it, style = Forge.type.footnote, color = Forge.colors.textSecondary)
            }
        }
    }
}

@Composable
private fun Segmented(choices: List<CoreCoach.Choice>, selected: String, onPick: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Forge.colors.inset).padding(3.dp)) {
        choices.forEach { c ->
            val on = c.id == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                    .background(if (on) Forge.colors.surface else Color.Transparent)
                    .clickable { onPick(c.id) }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .semantics { this.selected = on },
                contentAlignment = Alignment.Center,
            ) {
                Text(c.label, style = Forge.type.subhead, textAlign = TextAlign.Center, maxLines = 2,
                     color = if (on) Forge.colors.text else Forge.colors.textSecondary)
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, detail: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = Forge.type.subhead, color = Forge.colors.text)
            if (!detail.isNullOrEmpty()) Text(detail, style = Forge.type.footnote, color = Forge.colors.textSecondary)
        }
        ToggleCheckbox(checked = checked, onCheckedChange = onChange)
    }
}
