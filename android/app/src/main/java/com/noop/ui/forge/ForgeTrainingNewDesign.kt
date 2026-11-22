package com.noop.ui.forge

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noop.R
import com.noop.core.CoreTraining
import com.noop.data.WorkoutRow

/*
 * Fork (DX23876), Forge parity 2026-11: the Training tab's cards in the new design, rebuilt from iOS's
 * `ForgeTrainingView`: today's planned routine with its Start, "Your week" over the week's training goals, the
 * routines as a sideways row of cards, the recent activities as one grouped list with Effort on the right, the
 * grouped analysis rows under Key metrics and the Tools group.
 */

/**
 * A sport's colour, as iOS's `AppleInspiredColors.role(forSport:)` picks it in the new design: walks mint, runs green,
 * rides yellow, water sports cyan, strength teal, combat and intervals pink, mind and body purple, ball games indigo,
 * snow and climbing teal, anything else grey.
 */
@Composable
internal fun forgeSportTint(sport: String): Color {
    val s = sport.lowercase()
    fun has(vararg t: String) = t.any { s.contains(it) }
    val c = ForgeTokens.Color
    return when {
        has("walk", "hik", "stroll", "rucking") -> c.systemMint
        has("run", "jog", "sprint") -> c.systemGreen
        has("cycl", "bike", "biking", "spin") -> c.systemYellow
        has("swim", "row", "paddl", "kayak", "canoe", "surf", "water", "sail", "dive", "diving") -> c.systemCyan
        has("strength", "weight", "lift", "bodybuild", "functional", "crossfit", "powerlift", "calisthen") -> c.systemTeal
        has("hiit", "interval", "box", "kick", "martial", "muay", "judo", "jiu", "karate", "wrestl", "mma") -> c.systemPink
        has("yoga", "pilates", "stretch", "barre", "ballet", "danc", "mobility", "meditat", "tai chi") -> c.systemPurple
        has("ball", "tennis", "padel", "squash", "golf", "hockey", "cricket", "rugby", "lacrosse", "badminton",
            "racquet", "pickle", "volley", "soccer", "football") -> c.systemIndigo
        has("ski", "snowboard", "skat", "climb", "boulder") -> c.systemTeal
        else -> c.systemGray
    }.resolve()
}

/** A light capsule chip, as iOS's `ForgeChip`: prominent ones read in the accent colour. */
@Composable
internal fun ForgeCapsuleChip(title: String, icon: ImageVector? = null, prominent: Boolean = false, onClick: () -> Unit) {
    val colors = Forge.colors
    val ink = if (prominent) colors.accent else colors.text
    Row(Modifier.heightIn(min = 36.dp).background(colors.inset, RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(title, style = Forge.type.subhead.copy(fontWeight = FontWeight.Medium), color = ink, maxLines = 1)
    }
}

/** A section head with a link on the right, as iOS's `sectionHeader(_:link:route:)`. */
@Composable
internal fun TrainingSectionHead(title: String, link: String?, onLink: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(horizontal = ForgeMetrics.space1).padding(top = ForgeMetrics.space3),
        verticalAlignment = Alignment.Bottom) {
        Text(title, style = Forge.type.title2, color = Forge.sceneInk.text, modifier = Modifier.weight(1f))
        if (link != null) Text(link, style = Forge.type.subhead, color = Forge.colors.trainingAccent,
                               modifier = Modifier.clickable(role = Role.Button, onClick = onLink).padding(vertical = 4.dp))
    }
}

/** Today's routine from the plan with its Start, as iOS's `todayPlan`; nothing when no routine is planned today. */
@Composable
internal fun TrainingPlannedToday(routine: CoreTraining.Routine, onStart: () -> Unit, onAsk: ((String) -> Unit)? = null) {
    val colors = Forge.colors
    ForgeCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = colors.effort, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.forge_tr_planned_today), style = Forge.type.subhead.copy(fontWeight = FontWeight.SemiBold),
                 color = colors.trainingAccent)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().background(colors.inset.copy(alpha = 0.6f), RoundedCornerShape(10.dp)).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            GradientCircleIcon(Icons.Rounded.FitnessCenter, colors.effort, 30.dp)
            Spacer(Modifier.width(ForgeMetrics.space3))
            Column(Modifier.weight(1f)) {
                Text(routine.title, style = Forge.type.body.copy(fontWeight = FontWeight.SemiBold), color = colors.text,
                     maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(pluralStringResource(R.plurals.forge_nx_exercises, routine.exerciseIds.size, routine.exerciseIds.size),
                     style = Forge.type.caption, color = colors.textSecondary)
            }
            Row(Modifier.heightIn(min = 40.dp).background(colors.trainingAccent, CircleShape)
                    .clickable(role = Role.Button, onClick = onStart).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.forge_nx_start), style = Forge.type.subhead.copy(fontWeight = FontWeight.SemiBold),
                     color = Color.White)
            }
        }
        // While the coach is on, its two quick asks sit under the routine, as on iOS.
        if (onAsk != null) {
            val shorter = stringResource(R.string.forge_tr_coach_shorter_prompt)
            val other = stringResource(R.string.forge_tr_coach_other_prompt)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ForgeCapsuleChip(stringResource(R.string.forge_tr_coach_shorter)) { onAsk(shorter) }
                ForgeCapsuleChip(stringResource(R.string.forge_tr_coach_other)) { onAsk(other) }
            }
        }
    }
}

/** The routines as a sideways row of cards, as iOS's `routines`: a tap starts one, a long press edits it. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TrainingRoutineRow(routines: List<CoreTraining.Routine>, onStart: (CoreTraining.Routine) -> Unit,
                                onEdit: (CoreTraining.Routine) -> Unit, onAsk: ((String) -> Unit)? = null) {
    val colors = Forge.colors
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        routines.forEach { routine ->
            val label = stringResource(R.string.forge_tr_start_named, routine.title)
            Column(Modifier.width(150.dp).height(158.dp).background(colors.surface, RoundedCornerShape(10.dp))
                       .combinedClickable(role = Role.Button, onClick = { onStart(routine) }, onLongClick = { onEdit(routine) })
                       .semantics { contentDescription = label }.padding(14.dp)) {
                if (routine.muscles.values.any { it > 0 }) {
                    MiniMusclePreview(values = routine.muscles, height = 72.dp)
                } else {
                    CoachPicture(mainIcon = Icons.Rounded.FitnessCenter, accentAIcon = Icons.Rounded.LocalFireDepartment,
                                 accentBIcon = Icons.Rounded.Star, tint = ForgeTokens.StrandPalette.trainingData.resolve(), size = 56)
                }
                Spacer(Modifier.weight(1f))
                Text(routine.title, style = Forge.type.subhead.copy(fontWeight = FontWeight.SemiBold), color = colors.text,
                     maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(pluralStringResource(R.plurals.forge_nx_exercises, routine.exerciseIds.size, routine.exerciseIds.size),
                     style = Forge.type.caption, color = colors.textSecondary, maxLines = 1)
            }
        }
        // While the coach is on, the row ends on a card that builds a new routine with it, as on iOS.
        if (onAsk != null) {
            val prompt = stringResource(R.string.forge_tr_coach_create_prompt)
            Column(Modifier.width(150.dp).height(158.dp).background(colors.surface, RoundedCornerShape(10.dp))
                       .clickable(role = Role.Button) { onAsk(prompt) }.padding(14.dp)) {
                CoachPicture(mainIcon = Icons.Rounded.AutoAwesome, accentAIcon = Icons.Rounded.LocalFireDepartment,
                             accentBIcon = Icons.Rounded.Star, tint = ForgeTokens.StrandPalette.trainingData.resolve(), size = 56)
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.forge_tr_coach_create), style = Forge.type.subhead.copy(fontWeight = FontWeight.SemiBold),
                     color = colors.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(stringResource(R.string.forge_tr_coach_from_goals), style = Forge.type.caption, color = colors.textSecondary, maxLines = 1)
            }
        }
    }
}

/** The last five sessions of any kind as one grouped list, as iOS's `recentActivities`, Effort on the right. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TrainingRecentList(workouts: List<WorkoutRow>, viewModel: com.noop.ui.AppViewModel,
                                onEdit: (WorkoutRow, Boolean) -> Unit, onOpen: (WorkoutRow) -> Unit) {
    val colors = Forge.colors
    val now = System.currentTimeMillis() / 1000
    val rows = workouts.filter { it.startTs >= now - 30 * 86_400 }.sortedByDescending { it.startTs }.take(5)
    if (rows.isEmpty()) {
        Text(stringResource(R.string.forge_tr_recent_empty), style = Forge.type.body, color = colors.textSecondary,
             modifier = Modifier.padding(horizontal = ForgeMetrics.space1))
        return
    }
    val effortFormat = rememberEffortFormat()
    val zone = java.time.ZoneId.systemDefault()
    val locale = java.util.Locale.getDefault()
    val dayFormat = java.time.format.DateTimeFormatter.ofPattern(android.text.format.DateFormat.getBestDateTimePattern(locale, "EEEdMMM"), locale)
    val clock = rememberClockFormatter()
    val distanceSystem = com.noop.ui.UnitPrefs.distanceSystem(androidx.compose.ui.platform.LocalContext.current)
    ForgeCard(Modifier.fillMaxWidth(), contentPadding = 0.dp) {
        rows.forEachIndexed { i, row ->
            if (i > 0) ForgeDivider(startPadding = 14.dp, endPadding = 14.dp)
            val start = java.time.Instant.ofEpochSecond(row.startTs).atZone(zone)
            val minutes = ((row.durationS ?: (row.endTs - row.startTs).coerceAtLeast(0).toDouble()) / 60).toInt()
            var menu by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            Box {
            Row(Modifier.fillMaxWidth().combinedClickable(role = Role.Button, onClick = { onOpen(row) }, onLongClick = { menu = true })
                    .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
                    .semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically) {
                val tint = forgeSportTint(row.sport)
                GradientCircleIcon(com.noop.ui.sportIcon(row.sport), tint, 30.dp)
                Spacer(Modifier.width(ForgeMetrics.space3))
                Column(Modifier.weight(1f)) {
                    Text(com.noop.ui.WorkoutEditing.displaySport(row.sport), style = Forge.type.subhead.copy(fontWeight = FontWeight.SemiBold),
                         color = colors.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val distance = row.distanceM?.takeIf { it > 0 }?.let { " · " + com.noop.ui.UnitFormatter.distanceFromMeters(it, distanceSystem) }.orEmpty()
                    Text(stringResource(R.string.forge_lw_when, start.format(dayFormat), start.format(clock),
                                        stringResource(R.string.forge_tw_min, minutes)) + distance,
                         style = Forge.type.caption, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                row.strain?.let { e ->
                    Spacer(Modifier.width(ForgeMetrics.space2))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(effortFormat(e), style = Forge.type.headline, color = colors.text)
                        Text(stringResource(R.string.forge_effort), style = Forge.type.caption, color = colors.textSecondary)
                    }
                }
                // Visible, as in the classic list (owner, 2026-11-21): the redesign had no way to delete from here.
                // The menu hangs from the button, as iOS's; a long press on the row opens the same one there.
                Box {
                    ForgeWorkoutMoreButton { menu = true }
                    ForgeWorkoutMenu(viewModel, row, expanded = menu, onDismiss = { menu = false }, onEdit = onEdit)
                }
            }
            }
        }
    }
}

/** One row of a grouped list: a coloured icon tile, title and subtitle, the chevron, as iOS's `ForgeRow`. */
@Composable
internal fun TrainingGroupRow(icon: ImageVector, tint: Color, title: String, subtitle: String, divider: Boolean, onClick: () -> Unit) {
    // iOS's `ForgeRow` without `compact`: a coloured glyph on a wash circle, not the dense settings tile.
    val colors = Forge.colors
    if (divider) ForgeDivider(startPadding = ForgeMetrics.space4, endPadding = ForgeMetrics.space4)
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = ForgeMetrics.space4, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        GradientCircleIcon(icon, tint, 26.dp)
        Spacer(Modifier.width(ForgeMetrics.space3))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, style = Forge.type.body.copy(fontWeight = FontWeight.SemiBold), color = colors.text)
            Text(subtitle, style = Forge.type.footnote, color = colors.textSecondary, maxLines = 2)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(18.dp))
    }
}

/** The four analysis rows under Key metrics, as iOS's `analysis` group. */
@Composable
internal fun TrainingAnalysisGroup(onLoad: () -> Unit, onStrength: () -> Unit, onCardio: () -> Unit, onGoals: () -> Unit) {
    ForgeCard(Modifier.fillMaxWidth(), contentPadding = 0.dp) {
        TrainingGroupRow(Icons.Rounded.BarChart, ForgeTokens.Color.systemRed.resolve(), stringResource(R.string.forge_w_training_load),
                         stringResource(R.string.forge_tr_load_sub), false, onLoad)
        TrainingGroupRow(Icons.Rounded.FitnessCenter, ForgeTokens.Color.systemOrange.resolve(), stringResource(R.string.forge_th_strength),
                         stringResource(R.string.forge_tr_strength_sub), true, onStrength)
        TrainingGroupRow(Icons.Rounded.DirectionsRun, ForgeTokens.Color.systemGreen.resolve(), stringResource(R.string.forge_tl_cardio),
                         stringResource(R.string.forge_tr_cardio_sub), true, onCardio)
        TrainingGroupRow(Icons.Rounded.Flag, ForgeTokens.Color.systemBlue.resolve(), stringResource(R.string.forge_tr_goals),
                         stringResource(R.string.forge_tr_goals_sub), true, onGoals)
    }
}

/** The planning rows iOS's Tools group opens with: this week, and the plan and library. */
@Composable
internal fun TrainingPlanRows(onWeekPlan: () -> Unit, onLibrary: () -> Unit) {
    val tint = Forge.colors.trainingAccent
    TrainingGroupRow(Icons.Rounded.EventNote, tint, stringResource(R.string.forge_tr_week_plan),
                     stringResource(R.string.forge_tr_week_plan_sub), false, onWeekPlan)
    TrainingGroupRow(Icons.Rounded.CalendarMonth, tint, stringResource(R.string.forge_tr_plan_library),
                     stringResource(R.string.forge_tr_plan_library_sub), true, onLibrary)
}
