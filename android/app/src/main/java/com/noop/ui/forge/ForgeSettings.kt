package com.noop.ui.forge

import com.noop.ui.ToggleCheckbox

import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.noop.ingest.WhoopCsvExporter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.runtime.CompositionLocalProvider
import com.noop.ui.LightTokens
import com.noop.ui.DarkTokens
import com.noop.ui.PaletteTokens
import com.noop.ui.HostedPalette
import com.noop.ui.LocalHostedChrome
import com.noop.ui.HostedChrome
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeviceHub
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Battery5Bar
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SettingsInputAntenna
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noop.BuildConfig
import com.noop.BuildIdentity
import com.noop.R
import android.widget.Toast
import androidx.lifecycle.viewmodel.compose.viewModel
import com.noop.analytics.ClockFormatPreference
import com.noop.analytics.DayCycleMode
import com.noop.analytics.SkinTempDisplay
import com.noop.ble.PuffinExperiment
import com.noop.core.CoreShadow
import com.noop.push.SelfHostedPushScreen
import com.noop.ui.AppViewModel
import com.noop.ui.AutomationsScreen
import com.noop.ui.AppleHealthScreen
import com.noop.ui.DevicesScreen
import com.noop.ui.MiBandScreen
import com.noop.ui.FusedRecordRoute
import com.noop.ui.CardAppearance
import com.noop.ui.BackupSyncScreen
import com.noop.ui.ClassicSettingsCard
import com.noop.ui.CoachSettingsScreen
import com.noop.ui.CoachViewModel
import com.noop.ui.DataSourcesScreen
import com.noop.ui.HealthConnectWeightSync
import com.noop.ui.HowNoopWorksScreen
import com.noop.ui.HrvWindow
import com.noop.ui.NoopLimitationsScreen
import com.noop.ui.NotificationsSettingsScreen
import com.noop.ui.Palette
import com.noop.ui.PowerSavingScreen
import com.noop.ui.ScoringGuideScreen
import com.noop.ui.SettingsScreen
import com.noop.ui.StepsCalibrationScreen
import com.noop.ui.TemperatureUnit
import com.noop.ui.TestCentreScreen
import com.noop.ui.WhatsNewSheet
import com.noop.ui.WhoopModelComparisonScreen
import com.noop.ui.setAppIcon
import com.noop.ui.waistCmStep
import com.noop.ui.waistInchesStep
import com.noop.ui.AppLanguage
import com.noop.ui.AppLanguagePrefs
import com.noop.ui.AppearanceMode
import com.noop.ui.AppearancePrefs
import com.noop.ui.ClockPrefs
import com.noop.ui.EffortScale
import com.noop.ui.NoopPrefs
import com.noop.ui.ProfileStore
import com.noop.ui.BiofeedbackPrefs
import com.noop.ui.RhythmConsent
import com.noop.ui.LiveSessionPrefs
import com.noop.ui.cycleOptInApplies
import com.noop.ingest.RawSensorExport
import com.noop.ui.TrendsReportExportSection
import com.noop.ui.UnitFormatter
import com.noop.ui.UnitPrefs
import com.noop.ui.UnitSystem
import com.noop.ui.NotifPrefs
import com.noop.ui.TimeChip
import com.noop.ui.BuzzPattern
import com.noop.ui.NotifCategory
import com.noop.ui.notifCatalog
import com.noop.ui.appsIn
import com.noop.ui.activeCategories
import com.noop.notif.CallAlertController
import com.noop.notif.CallAlertSource
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.mutableStateMapOf
import com.noop.update.UpdateCheck
import com.noop.update.UpdateWatch
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** The sex choices the profile stores, by tag, with the onboarding's labels. */
private val SEX_CHOICES = listOf("male" to R.string.onboarding_male, "female" to R.string.onboarding_female,
                                 "nonbinary" to R.string.onboarding_other)

private const val SOURCE_URL = "https://github.com/DX23876/noop"
private const val ISSUES_URL = "https://github.com/DX23876/noop/issues"

/**
 * The Forge Settings pages, as the iOS hub lists them (`SettingsPage`): title, subtitle and icon. [hosted] marks the
 * pages that are a classic screen of their own, as iOS marks `isStandaloneScreen` (Strap hosts the classic Strap
 * card, which keeps its Bluetooth controls in one place).
 */
enum class ForgeSettingsPage(val titleRes: Int, val subtitleRes: Int, val icon: ImageVector, val hosted: Boolean = false) {
    Roadmap(R.string.project_page_title, R.string.project_page_subtitle, Icons.Rounded.Map),
    Profile(R.string.l10n_settings_screen_profile_ff4fc027, R.string.forge_settings_profile_subtitle, Icons.Rounded.AccountCircle),
    Goals(R.string.forge_goals_more_title, R.string.forge_sg_goals_subtitle, Icons.Rounded.TrackChanges),
    Strap(R.string.l10n_settings_screen_strap_02b88eeb, R.string.forge_settings_strap_subtitle, Icons.Rounded.SettingsInputAntenna, hosted = true),
    BatteryRecording(R.string.forge_settings_battery, R.string.forge_settings_battery_subtitle, Icons.Rounded.Battery5Bar, hosted = true),
    StrapActions(R.string.forge_settings_actions, R.string.forge_settings_actions_subtitle, Icons.Rounded.TouchApp, hosted = true),
    StrapHub(R.string.l10n_settings_screen_strap_02b88eeb, R.string.forge_strap_hub_detail, Icons.Rounded.SettingsInputAntenna),
    DevicesSources(R.string.forge_set_devices_sources, R.string.forge_set_devices_sources_detail, Icons.Rounded.DeviceHub),
    HowScores(R.string.forge_set_how_scores, R.string.forge_set_how_scores_detail, Icons.Rounded.Science),
    Training(R.string.forge_training, R.string.forge_st_subtitle, Icons.Rounded.FitnessCenter),
    TodayTrends(R.string.forge_settings_today_trends, R.string.forge_settings_today_cards, Icons.Rounded.Dashboard),
    Notifications(R.string.forge_settings_notifications, R.string.forge_settings_notifications_subtitle, Icons.Rounded.NotificationsActive, hosted = false),
    Coach(R.string.forge_settings_coach, R.string.forge_settings_coach_subtitle, Icons.Rounded.AutoAwesome, hosted = true),
    LanguageUnits(R.string.forge_settings_language_units, R.string.forge_settings_language_units_subtitle, Icons.Rounded.Language),
    Appearance(R.string.l10n_settings_screen_appearance_41def7a0, R.string.forge_settings_appearance_subtitle, Icons.Rounded.Contrast),
    Calculations(R.string.forge_settings_calculations, R.string.forge_settings_calculations_subtitle, Icons.Rounded.Functions),
    DataBackup(R.string.forge_settings_data_backup, R.string.forge_settings_data_backup_subtitle, Icons.Rounded.Storage),
    Help(R.string.forge_settings_help, R.string.forge_settings_help_subtitle, Icons.AutoMirrored.Rounded.Help),
    Lab(R.string.forge_settings_lab, R.string.forge_settings_lab_subtitle, Icons.Rounded.Science),
    About(R.string.l10n_settings_screen_about_6b21fb79, R.string.forge_settings_about_subtitle, Icons.Rounded.Info),
}

/** Search words for each page, after iOS `SettingsSearchCatalog.entries` (English, as iOS keeps them). */
internal val SETTINGS_SEARCH_WORDS: Map<ForgeSettingsPage, List<String>> = mapOf(
    ForgeSettingsPage.Roadmap to listOf("roadmap", "plan", "planned", "what's next", "coming", "issues", "bugs",
                                        "known problems", "reported", "fixed", "project"),
    ForgeSettingsPage.Profile to listOf("photo", "picture", "avatar", "name", "date of birth", "age", "sex", "weight",
                                        "height", "waist", "max heart rate", "heart-rate zones"),
    ForgeSettingsPage.Goals to listOf("goal", "rest days", "step goal", "daily steps", "streak", "badges", "records",
                                      "motivation", "goal notifications"),
    ForgeSettingsPage.Strap to listOf("bluetooth", "pairing", "connection", "re-scan", "disconnect", "strap log", "steps",
                                      "step count", "calibration", "heart rate sharing", "broadcast"),
    ForgeSettingsPage.BatteryRecording to listOf("battery", "power saving", "low power", "strap battery", "continuous HRV"),
    ForgeSettingsPage.StrapActions to listOf("double-tap", "haptics", "buzz", "vibration", "heart-rate ceiling"),
    ForgeSettingsPage.Training to listOf("strength", "workout", "session rating", "rest timer", "weight unit", "sets",
                                         "exercise media", "workout suggestions", "auto-detect workouts"),
    ForgeSettingsPage.TodayTrends to listOf("dashboard", "today cards", "water", "hydration", "journal", "journal card"),
    ForgeSettingsPage.Notifications to listOf("wrist alerts", "inactivity", "reminders", "daily report", "calls"),
    ForgeSettingsPage.Coach to listOf("chat", "API key", "provider", "model", "memory", "coach"),
    ForgeSettingsPage.LanguageUnits to listOf("language", "clock", "12-hour", "24-hour", "week start", "Monday", "Sunday",
                                              "metric", "imperial", "distance", "pace", "temperature"),
    ForgeSettingsPage.Appearance to listOf("theme", "dark mode", "light mode", "accent colour", "background", "sky",
                                           "charts", "motion", "animation"),
    ForgeSettingsPage.Calculations to listOf("day start", "day cycle", "midnight", "recalibrate",
                                             "reset baseline", "charge baseline"),
    ForgeSettingsPage.DataBackup to listOf("export", "import", "backup file", "noopbak", "restore", "Health Connect",
                                           "data sources", "WHOOP export", "CSV"),
    ForgeSettingsPage.Help to listOf("how NOOP works", "how your scores work", "limitations", "test centre", "diagnostics",
                                     "bug report", "strap log"),
    ForgeSettingsPage.Lab to listOf("experimental", "beta", "stress baseline", "training-based VO2max", "AgeLess",
                                    "daily rhythm"),
    ForgeSettingsPage.About to listOf("version", "what's new", "update check", "source code", "GitHub", "licence"),
)

/**
 * The hub's groups in iOS order (`SettingsHubLayout`). Siri has no Android counterpart, so its row is left out;
 * Today & Trends carries only its cards.
 */
internal val HUB_GROUPS = listOf(
    // Its own card above everything else, with no heading: the quickest reach in Settings, as on iOS.
    0 to listOf(ForgeSettingsPage.Roadmap),
    R.string.forge_settings_group_you to listOf(ForgeSettingsPage.Profile, ForgeSettingsPage.Goals),
    R.string.forge_settings_group_strap to listOf(ForgeSettingsPage.Strap, ForgeSettingsPage.BatteryRecording,
                                                  ForgeSettingsPage.StrapActions, ForgeSettingsPage.StrapHub,
                                                  ForgeSettingsPage.DevicesSources, ForgeSettingsPage.HowScores),
    R.string.forge_settings_group_training to listOf(ForgeSettingsPage.Training, ForgeSettingsPage.TodayTrends, ForgeSettingsPage.Notifications,
                                                     ForgeSettingsPage.Coach),
    R.string.forge_settings_group_display to listOf(ForgeSettingsPage.LanguageUnits, ForgeSettingsPage.Appearance),
    R.string.forge_settings_group_data to listOf(ForgeSettingsPage.Calculations, ForgeSettingsPage.DataBackup),
    R.string.forge_settings_group_help to listOf(ForgeSettingsPage.Help, ForgeSettingsPage.Lab, ForgeSettingsPage.About),
)

/**
 * The screens a page opens one level further down. [cards] hosts those cards of the classic Settings under a Forge
 * title; [closes] marks the classic screens that draw their own close button and fill the page.
 */
enum class ForgeSettingsSub(val titleRes: Int, val cards: Set<ClassicSettingsCard>? = null, val closes: Boolean = false) {
    StepsCalibration(R.string.l10n_settings_screen_steps_estimate_ce7a604d, closes = true),
    Charge(R.string.l10n_settings_screen_charge_d4e1aee4, cards = setOf(ClassicSettingsCard.Charge)),
    BackupSync(R.string.l10n_settings_screen_automatic_backups_8a772f3c),
    DataSources(R.string.nav_data_sources),
    SelfHostedPush(R.string.nav_self_hosted_push),
    HowNoopWorks(R.string.l10n_settings_screen_how_noop_works_3396b27a, closes = true),
    ScoringGuide(R.string.l10n_settings_screen_how_your_scores_work_21a0e2be, closes = true),
    ModelComparison(R.string.l10n_settings_screen_whoop_4_0_vs_5_0_2babb05a, closes = true),
    Limitations(R.string.nav_noop_limitations),
    TestCentre(R.string.nav_test_centre),
    WhatsNew(R.string.l10n_settings_screen_what_s_new_4d8dc5fe, closes = true),
    Acknowledgements(R.string.forge_provider_acknowledgements),
    ExerciseMedia(R.string.forge_st_manage_media),
    ProjectRoadmap(R.string.forge_roadmap_title),
    ProjectProblems(R.string.project_card_problems_title),
    ProjectWishes(R.string.project_card_wishes_title),
    RawDonation(R.string.donation_title, closes = false),
    AllSettings(R.string.forge_settings_all),
    Devices(R.string.forge_ds_devices_title),
    AppleHealth(R.string.forge_ds_apple_health_title),
    MiBand(R.string.forge_ds_mi_band_title),
    ValuesBySource(R.string.forge_ds_values_by_source_title),
}

/** One step of the Settings stack: a hub page or a screen below it. */
private sealed interface Route {
    data class Page(val page: ForgeSettingsPage) : Route
    data class Sub(val sub: ForgeSettingsSub) : Route
}

/** The stack as one saveable string, so a rotation or a process restart keeps the open page. */
private fun List<Route>.encode(): String = joinToString(",") {
    when (it) {
        is Route.Page -> "p:${it.page.name}"
        is Route.Sub -> "s:${it.sub.name}"
    }
}

private fun decodeRoutes(raw: String): List<Route> = raw.split(",").mapNotNull { part ->
    val name = part.substringAfter(":")
    when (part.substringBefore(":")) {
        "p" -> ForgeSettingsPage.entries.firstOrNull { it.name == name }?.let { Route.Page(it) }
        "s" -> ForgeSettingsSub.entries.firstOrNull { it.name == name }?.let { Route.Sub(it) }
        else -> null
    }
}

/** The tile colour of a page's icon, the iOS system colour `AppleInspiredColors` gives its colour key. */
@Composable
internal fun ForgeSettingsPage.tint(): Color {
    val token = when (this) {
        ForgeSettingsPage.Profile, ForgeSettingsPage.DataBackup -> ForgeTokens.Color.systemBlue
        ForgeSettingsPage.Goals, ForgeSettingsPage.Training -> ForgeTokens.Color.systemOrange
        ForgeSettingsPage.Strap, ForgeSettingsPage.StrapHub -> ForgeTokens.Color.systemGreen
        ForgeSettingsPage.DevicesSources -> ForgeTokens.Color.systemIndigo
        ForgeSettingsPage.HowScores -> ForgeTokens.Color.systemGreen
        ForgeSettingsPage.BatteryRecording -> ForgeTokens.Color.systemYellow
        ForgeSettingsPage.StrapActions, ForgeSettingsPage.Notifications, ForgeSettingsPage.Coach,
        ForgeSettingsPage.Appearance -> ForgeTokens.Color.systemPurple
        ForgeSettingsPage.LanguageUnits -> ForgeTokens.Color.systemOrange
        ForgeSettingsPage.Roadmap, ForgeSettingsPage.Calculations, ForgeSettingsPage.Lab -> ForgeTokens.Color.systemIndigo
        ForgeSettingsPage.Help -> ForgeTokens.Color.systemTeal
        ForgeSettingsPage.TodayTrends -> ForgeTokens.Color.systemCyan
        ForgeSettingsPage.About -> ForgeTokens.Color.systemGray
    }
    return token.resolve()
}

@Composable
internal fun ForgeColor.resolve(): Color = Color(if (Forge.colors.dark) dark else light)

/**
 * Fork (DX23876), Android plan E-3 (D15 lists settings in the first testing build): Forge Settings as the iOS
 * hub has them, groups of pages with an icon tile, title and subtitle, each opening its own page. The native pages
 * read and write the same stores the classic Settings use (`ProfileStore`, `AppLanguagePrefs`, `ClockPrefs`,
 * `NoopPrefs`, `UnitPrefs`, `AppearancePrefs`, `PuffinExperiment`, `UpdateWatch`) and the same view-model calls, so
 * the two never disagree. The pages iOS keeps as screens of their own host the classic Android screens, and the
 * last row hosts the whole classic Settings, so no Android setting is out of reach from here.
 */
@Composable
fun ForgeSettings(viewModel: AppViewModel, onClose: () -> Unit, initialPage: ForgeSettingsPage? = null,
                  onSearch: (() -> Unit)? = null) {
    // Opened on one page (More's profile row, as iOS opens `SettingsView(initialPage: .profile)`), Back from it closes.
    var stackRaw by rememberSaveable { mutableStateOf(initialPage?.let { listOf<Route>(Route.Page(it)).encode() } ?: "") }
    val stack = decodeRoutes(stackRaw)
    // Each page on the stack keeps its own saved state, its scroll position above all, while a page above it is
    // shown, so Back returns to where the wearer left it, as a navigation stack does. A popped page's state goes.
    val pageStates = rememberSaveableStateHolder()
    fun push(route: Route) { stackRaw = (stack + route).encode() }
    fun pop() {
        if (initialPage != null && stack.size == 1) onClose()
        else { pageStates.removeState(stack.encode()); stackRaw = stack.dropLast(1).encode() }
    }
    BackHandler(enabled = stack.isNotEmpty()) { pop() }
    ForgeSceneBackdrop(ForgeBackdrop.Sky) {
        AnimatedContent(
            targetState = stack,
            transitionSpec = {
                // A push slides in from the end, back slides out to it, as a navigation stack does.
                val forward = targetState.size > initialState.size
                (slideInHorizontally { w -> if (forward) w else -w / 3 } + fadeIn()) togetherWith
                    (slideOutHorizontally { w -> if (forward) -w / 3 else w } + fadeOut())
            },
        ) { shown ->
            pageStates.SaveableStateProvider(shown.encode()) {
            when (val top = shown.lastOrNull()) {
                null -> NewDesignHub(onClose, onOpen = { push(Route.Page(it)) },
                                     onSub = { push(Route.Sub(it)) }, onSearch = onSearch)
                is Route.Page ->
                    if (top.page.hosted) HostedPage(top.page, viewModel, onBack = ::pop)
                    else Page(top.page, viewModel, onBack = ::pop, onOpen = { push(Route.Sub(it)) }, onOpenPage = { push(Route.Page(it)) })
                is Route.Sub -> SubScreen(top.sub, viewModel, onBack = ::pop, onOpen = { push(Route.Sub(it)) })
            }
            }
        }
    }
}


/**
 * The new design's Settings, as iOS `ForgeSettingsView` opens them from the profile photo: the profile first, the one
 * search, then the pages in the prototype's groups. The strap keeps its three Android pages in its group, and
 * "All settings" stays last, since the classic screen still holds settings no page has.
 */
@Composable
private fun NewDesignHub(onClose: () -> Unit, onOpen: (ForgeSettingsPage) -> Unit, onSub: (ForgeSettingsSub) -> Unit,
                         onSearch: (() -> Unit)?) {
    val context = LocalContext.current
    val colors = Forge.colors
    LaunchedEffect(Unit) { ForgeBackground.load(context) }
    @Composable
    fun group(title: Int?, rows: List<@Composable () -> Unit>) {
        if (title != null) SectionHeader(stringResource(title))
        ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 0.dp) {
            rows.forEachIndexed { i, row -> row(); if (i < rows.lastIndex) HubDivider() }
        }
    }
    fun page(p: ForgeSettingsPage): @Composable () -> Unit = {
        HubRow(p.icon, p.tint(), stringResource(p.titleRes), stringResource(p.subtitleRes)) { onOpen(p) }
    }
    SettingsColumn {
        Row(Modifier.fillMaxWidth().padding(top = ForgeMetrics.space2), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.l10n_settings_screen_settings_c7f73bb5), style = Forge.type.title1,
                 color = Forge.sceneInk.text, modifier = Modifier.weight(1f))
            androidx.compose.material3.TextButton(onClick = onClose) {
                Text(stringResource(R.string.forge_set_done), style = Forge.type.body.copy(fontWeight = FontWeight.SemiBold),
                     color = colors.accent)
            }
        }
        Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(ForgeSettingsPage.Profile) }
                .padding(horizontal = ForgeMetrics.space1, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            com.noop.ui.ProfileAvatar(size = 64.dp, contentDescription = null)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.forge_set_your_profile), style = Forge.type.title2.copy(fontWeight = FontWeight.Bold),
                     color = Forge.sceneInk.text)
                Text(stringResource(R.string.forge_set_profile_detail), style = Forge.type.caption, color = Forge.sceneInk.secondary)
            }
        }
        if (onSearch != null) {
            Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).background(colors.surfaceTop, RoundedCornerShape(ForgeMetrics.groupedRadius))
                    .clickable(role = Role.Button, onClick = onSearch).padding(horizontal = ForgeMetrics.space3),
                horizontalArrangement = Arrangement.spacedBy(ForgeMetrics.space2), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
                Text(stringResource(R.string.forge_set_search), style = Forge.type.body, color = colors.textSecondary)
            }
        }
        // One card above the groups, without a heading: one tap from the top, and quiet enough that
        // someone who does not care never notices it.
        group(null, listOf(page(ForgeSettingsPage.Roadmap)))
        group(R.string.forge_settings_group_you, listOf(page(ForgeSettingsPage.Goals)))
        group(R.string.forge_set_strap_devices, listOf(
            page(ForgeSettingsPage.StrapHub), page(ForgeSettingsPage.DevicesSources),
        ))
        group(R.string.forge_set_alerts, listOf(page(ForgeSettingsPage.Notifications)))
        group(R.string.forge_set_app, listOf(page(ForgeSettingsPage.Appearance), page(ForgeSettingsPage.LanguageUnits),
                                             page(ForgeSettingsPage.TodayTrends), page(ForgeSettingsPage.Training),
                                             page(ForgeSettingsPage.Coach)))
        group(R.string.forge_set_data_help, listOf(
            page(ForgeSettingsPage.DataBackup), page(ForgeSettingsPage.Calculations),
            page(ForgeSettingsPage.HowScores),
            page(ForgeSettingsPage.Help),
        ))
        group(null, listOf(page(ForgeSettingsPage.Lab), page(ForgeSettingsPage.About),
            ))
    }
}

/** A page title with its back arrow, as the pages and the hosted screens open. */
@Composable
internal fun PageTitle(title: String?, onBack: (() -> Unit)?, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = ForgeMetrics.space2), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.forge_settings_back),
                     tint = Forge.sceneInk.text)
            }
        }
        if (title != null) {
            Text(title, style = Forge.type.title1, color = Forge.sceneInk.text,
                 maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (trailing != null) trailing()
    }
}

@Composable
private fun Page(page: ForgeSettingsPage, viewModel: AppViewModel, onBack: () -> Unit, onOpen: (ForgeSettingsSub) -> Unit, onOpenPage: (ForgeSettingsPage) -> Unit) {
    val context = LocalContext.current
    val profile = remember { ProfileStore.from(context) }
    // The stores are plain preferences; one counter re-reads them after a change, as the classic screen does.
    var revision by remember { mutableIntStateOf(0) }
    fun change(block: () -> Unit) { block(); revision++ }
    // Outside the revision key, so a change made while editing the profile keeps the page in edit mode.
    var profileEditing by remember { mutableStateOf(false) }
    SettingsColumn {
        PageTitle(stringResource(page.titleRes), onBack)
        key(revision) {
            when (page) {
                ForgeSettingsPage.Roadmap -> ProjectHubSection(
                    onRoadmap = { onOpen(ForgeSettingsSub.ProjectRoadmap) },
                    onProblems = { onOpen(ForgeSettingsSub.ProjectProblems) },
                    onWishes = { onOpen(ForgeSettingsSub.ProjectWishes) },
                    onDonation = { onOpen(ForgeSettingsSub.RawDonation) },
                )
                ForgeSettingsPage.Profile -> ProfileSection(profile, viewModel, ::change, onOpen, profileEditing) { profileEditing = it }
                ForgeSettingsPage.Goals -> GoalsSettingsSection(viewModel)
                ForgeSettingsPage.Training -> {
                    TrainingSettingsSection(onOpenMedia = { onOpen(ForgeSettingsSub.ExerciseMedia) })
                    // The donation page, reached from the sport settings because that is where the
                    // ticks apply. Named for what it does for the wearer, not for the data it moves.
                    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = 0.dp) {
                        HubRow(Icons.Rounded.School, ForgeTokens.Color.systemTeal.resolve(),
                               stringResource(R.string.donation_title),
                               stringResource(R.string.donation_subtitle)) { onOpen(ForgeSettingsSub.RawDonation) }
                    }
                }
                ForgeSettingsPage.LanguageUnits -> LanguageUnitsSection(context, ::change)
                ForgeSettingsPage.Appearance -> AppearanceSection(::change)
                ForgeSettingsPage.Notifications -> NotificationsSection(viewModel, ::change)
                // The dashboard styles were the Today screens under the old design; with no way back to it
                // they would only offer a Today nobody reaches. The Mac still has them, where there is no
                // new design (iOS `todayLayoutCard`, macOS only since the same day).
                ForgeSettingsPage.TodayTrends -> TodayCardsSection(::change)
                ForgeSettingsPage.Calculations -> CalculationsSection(viewModel, ::change, onOpen)
                ForgeSettingsPage.DataBackup -> DataBackupSection(viewModel, onOpen)
                ForgeSettingsPage.Help -> HelpSection(viewModel, onOpen)
                ForgeSettingsPage.Lab -> LabSection(viewModel, onOpen)
                ForgeSettingsPage.About -> AboutSection(onOpen)
                ForgeSettingsPage.StrapHub -> ForgeStrapHubPage(
                    viewModel = viewModel,
                    onOpenPage = onOpenPage,
                    onOpenSub = onOpen
                )
                ForgeSettingsPage.DevicesSources -> ForgeDevicesSourcesPage(
                    onOpenSub = onOpen
                )
                ForgeSettingsPage.HowScores -> ForgeHowScoresPage(
                    viewModel = viewModel,
                    onBack = onBack
                )
                else -> Unit
            }
        }
    }
}

/** A classic screen under a Forge back bar. Screens that carry their own title get the bar without one. */
@Composable
internal fun Hosted(title: String?, onBack: (() -> Unit)?, padStatusBars: Boolean = true, content: @Composable () -> Unit) {
    // Every Settings page has one look, as on iOS: the classic screen takes the Forge colours (no beige canvas),
    // draws nothing behind itself so the backdrop runs through, and puts the Forge title at the top of its own
    // scroll instead of under a fixed bar.
    val colors = Forge.colors
    val ink = Forge.sceneInk
    val tokens = remember(colors) { hostedTokens(colors) }
    val chrome = remember(title, onBack, ink) {
        HostedChrome(
            horizontalPadding = ForgeMetrics.screenPadding, maxContentWidth = ForgeMetrics.maxContentWidth,
            rowSpacing = ForgeMetrics.gap, cardRadius = ForgeMetrics.groupedRadius,
        ) { pageTitle, subtitle, trailing ->
            Column(verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
                PageTitle(title ?: pageTitle, onBack, trailing)
                if (subtitle != null) {
                    Text(subtitle, style = Forge.type.subhead, color = ink.secondary,
                         modifier = Modifier.padding(horizontal = ForgeMetrics.space1))
                }
            }
        }
    }
    HostedPalette(tokens, colors.dark) {
        CompositionLocalProvider(LocalHostedChrome provides chrome) {
            Box(Modifier.fillMaxSize().then(if (padStatusBars) Modifier.statusBarsPadding() else Modifier).navigationBarsPadding()) { content() }
        }
    }
}

/**
 * A classic screen drawn in the Forge colours on its own, outside any Forge page: the terms gate and the onboarding
 * run before the Forge shell exists, and without this they showed ryanbr's warm-paper palette (2026-11-14, the owner:
 * that beige must not appear any more).
 */
@Composable
fun ForgeHostedClassic(content: @Composable () -> Unit) {
    ForgeTheme {
        val colors = Forge.colors
        val tokens = remember(colors) { hostedTokens(colors) }
        HostedPalette(tokens, colors.dark) { content() }
    }
}

/**
 * The classic palette as iOS colours it, for a classic screen in the Settings: the Forge surfaces, text and accent,
 * Effort and Rest in the colours of their rings, and every other token (Charge, status, sleep stages, zones) from
 * the iOS palette of the same name, so a page reads like its iOS twin. Tokens iOS has no twin for keep the classic
 * value.
 */
internal fun hostedTokens(c: ForgeColors): PaletteTokens {
    fun ios(color: ForgeColor) = Color(if (c.dark) color.dark else color.light)
    with(ForgeTokens.StrandPalette) {
        return (if (c.dark) DarkTokens else LightTokens).copy(
            surfaceBase = c.canvas,
            surfaceRaised = c.surface,
            surfaceOverlay = c.surfaceTop,
            surfaceInset = c.inset,
            hairline = c.divider,
            hairlineStrong = c.border,
            textPrimary = c.text,
            textSecondary = c.textSecondary,
            textTertiary = c.textTertiary,
            accent = c.accent,
            recovery000 = ios(recovery000),
            recovery030 = ios(recovery030),
            recovery055 = ios(recovery055),
            recovery078 = ios(recovery078),
            recovery100 = ios(recovery100),
            strain000 = ios(strain000),
            strain033 = ios(strain033),
            strain066 = ios(strain066),
            strain100 = ios(strain100),
            sleepAwake = ios(sleepAwake),
            sleepLight = ios(sleepLight),
            sleepDeep = ios(sleepDeep),
            sleepREM = ios(sleepREM),
            zone1 = ios(zone1),
            zone2 = ios(zone2),
            zone3 = ios(zone3),
            zone4 = ios(zone4),
            zone5 = ios(zone5),
            statusPositive = ios(statusPositive),
            statusWarning = ios(statusWarning),
            statusCritical = ios(statusCritical),
            metricCyan = ios(metricCyan),
            metricPurple = ios(metricPurple),
            metricAmber = ios(metricAmber),
            metricRose = ios(metricRose),
            chargeColor = ios(chargeColor),
            chargeDeep = ios(chargeDeep),
            chargeBright = ios(chargeBright),
            effortColor = c.effort,
            effortDeep = c.effort,
            effortBright = c.effort,
            restColor = c.rest,
            restDeep = c.rest,
            restBright = c.rest,
            restGlow = c.rest,
            stressColor = ios(stressColor),
            stressDeep = ios(stressDeep),
            stressBright = ios(stressBright),
            scenicCenter = ios(scenicCenter),
            scenicEdge = ios(scenicEdge),
            scenicStar = ios(scenicStar),
            cardFillTop = ios(cardFillTop),
            cardFillBottom = ios(cardFillBottom),
            gold = ios(gold),
            goldLight = ios(goldLight),
            goldDeep = ios(goldDeep),
            goldDeepText = ios(goldDeepText),
            signalYellow = ios(signalYellow),
            titaniumTop = ios(titaniumTop),
            titaniumMid = ios(titaniumMid),
            titaniumLow = ios(titaniumLow),
            titaniumDeep = ios(titaniumDeep),
            tipCore = ios(tipCore),
            heroFill = c.heroFill,
            heroBorder = c.heroBorder,
            chargeGlow = ios(chargeColor), effortGlow = c.effort, stressGlow = ios(stressColor),
            accentHover = c.accent, accentMuted = c.accent.copy(alpha = 0.16f), focusRing = c.accent,
        )
    }
}

@Composable
private fun HostedPage(page: ForgeSettingsPage, viewModel: AppViewModel, onBack: () -> Unit) {
    when (page) {
        ForgeSettingsPage.Strap -> Hosted(stringResource(page.titleRes), onBack) {
            SettingsScreen(viewModel, cards = setOf(ClassicSettingsCard.Strap))
        }
        ForgeSettingsPage.BatteryRecording -> Hosted(stringResource(page.titleRes), onBack) { PowerSavingScreen(viewModel) }
        ForgeSettingsPage.StrapActions -> Hosted(stringResource(page.titleRes), onBack) { AutomationsScreen(viewModel) }
        ForgeSettingsPage.Coach -> {
            val vm = viewModel<CoachViewModel>()
            var sub by remember { mutableStateOf<String?>(null) }
            androidx.activity.compose.BackHandler(enabled = sub != null) { sub = null }
            when (sub) {
                "identity" -> Hosted(stringResource(R.string.coach_identity), { sub = null }) { com.noop.ui.CoachIdentityEditor(vm) }
                "memory" -> Hosted(stringResource(R.string.coach_memory), { sub = null }) { com.noop.ui.CoachMemoryPage() }
                "info" -> Hosted(vm.info.collectAsStateWithLifecycle().value?.infoTitle.orEmpty(), { sub = null }) {
                    com.noop.ui.CoachInfoPage(vm)
                }
                else -> Hosted(stringResource(page.titleRes), onBack) {
                    CoachSettingsScreen(vm, onOpenIdentity = { sub = "identity" }, onOpenMemory = { sub = "memory" },
                                        onOpenInfo = { sub = "info" })
                }
            }
        }
        else -> Unit
    }
}

@Composable
private fun SubScreen(sub: ForgeSettingsSub, viewModel: AppViewModel, onBack: () -> Unit, onOpen: (ForgeSettingsSub) -> Unit) {
    val context = LocalContext.current
    when (sub) {
        ForgeSettingsSub.StepsCalibration -> Hosted(stringResource(sub.titleRes), onBack) {
            val profile = remember { ProfileStore.from(context) }
            var revision by remember { mutableIntStateOf(0) }
            key(revision) {
                StepsCalibrationScreen(vm = viewModel, profile = profile, onProfileChanged = { revision++ }, onClose = onBack)
            }
        }
        ForgeSettingsSub.HowNoopWorks -> Hosted(stringResource(sub.titleRes), onBack) { HowNoopWorksScreen(onClose = onBack) }
        ForgeSettingsSub.ScoringGuide -> Hosted(stringResource(sub.titleRes), onBack) { ScoringGuideScreen(onClose = onBack) }
        ForgeSettingsSub.ModelComparison -> Hosted(stringResource(sub.titleRes), onBack) { WhoopModelComparisonScreen(onClose = onBack) }
        ForgeSettingsSub.WhatsNew -> Hosted(stringResource(sub.titleRes), onBack) { WhatsNewSheet(onClose = onBack) }
        ForgeSettingsSub.BackupSync -> Hosted(stringResource(sub.titleRes), onBack) { BackupSyncScreen() }
        ForgeSettingsSub.DataSources -> Hosted(stringResource(sub.titleRes), onBack) { DataSourcesScreen(viewModel) }
        ForgeSettingsSub.Devices -> Hosted(stringResource(sub.titleRes), onBack) { DevicesScreen(viewModel) }
        ForgeSettingsSub.AppleHealth -> Hosted(stringResource(sub.titleRes), onBack) { AppleHealthScreen(viewModel) }
        ForgeSettingsSub.MiBand -> Hosted(stringResource(sub.titleRes), onBack) { MiBandScreen(viewModel) }
        ForgeSettingsSub.ValuesBySource -> Hosted(stringResource(sub.titleRes), onBack) { FusedRecordRoute(viewModel) }
        ForgeSettingsSub.SelfHostedPush -> Hosted(stringResource(sub.titleRes), onBack) { SelfHostedPushScreen() }
        ForgeSettingsSub.Limitations -> Hosted(stringResource(sub.titleRes), onBack) { NoopLimitationsScreen() }
        ForgeSettingsSub.TestCentre -> Hosted(stringResource(sub.titleRes), onBack) { TestCentreScreen(viewModel) }
        ForgeSettingsSub.Acknowledgements -> ForgeExerciseProviderAcknowledgements(onBack)
        ForgeSettingsSub.ExerciseMedia -> ForgeExerciseMediaSettings(onBack)
        ForgeSettingsSub.ProjectRoadmap -> SettingsColumn {
            PageTitle(stringResource(R.string.forge_roadmap_title), onBack)
            RoadmapPlanSection()
        }
        ForgeSettingsSub.ProjectProblems -> SettingsColumn {
            PageTitle(stringResource(R.string.project_card_problems_title), onBack)
            ProblemsSection(
                onOpenTestCentre = { onOpen(ForgeSettingsSub.TestCentre) },
                onOpenTracker = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ISSUES_URL))) },
                viewModel = viewModel,
            )
        }
        ForgeSettingsSub.ProjectWishes -> SettingsColumn {
            PageTitle(stringResource(R.string.project_card_wishes_title), onBack)
            WishesSection()
        }
        ForgeSettingsSub.RawDonation -> SettingsColumn {
            PageTitle(stringResource(R.string.donation_title), onBack)
            RawDonationSection()
        }
        ForgeSettingsSub.AllSettings -> Hosted(stringResource(sub.titleRes), onBack) {
            SettingsScreen(
                viewModel,
                onOpenTestCentre = { onOpen(ForgeSettingsSub.TestCentre) },
                onOpenBackupSync = { onOpen(ForgeSettingsSub.BackupSync) },
                onOpenSelfHostedPush = { onOpen(ForgeSettingsSub.SelfHostedPush) },
                onOpenStepsCalibration = { onOpen(ForgeSettingsSub.StepsCalibration) },
                // Backups live in Data & Backup alone; the classic card would be a second set of the same buttons.
                cards = ClassicSettingsCard.entries.toSet() - ClassicSettingsCard.Backup,
            )
        }
        ForgeSettingsSub.Charge ->
            Hosted(stringResource(sub.titleRes), onBack) {
                SettingsScreen(viewModel, onOpenSelfHostedPush = { onOpen(ForgeSettingsSub.SelfHostedPush) },
                               cards = sub.cards)
            }
    }
}

/** The scrolling column every Settings screen sits in, clear of the system bars. */
@Composable
internal fun SettingsColumn(scroll: androidx.compose.foundation.ScrollState = rememberScrollState(),
                            content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(scroll)
            .padding(horizontal = ForgeMetrics.screenPadding).widthIn(max = ForgeMetrics.maxContentWidth)
            .navigationBarsPadding().padding(bottom = ForgeMetrics.space4),
        verticalArrangement = Arrangement.spacedBy(ForgeMetrics.gap),
        content = content,
    )
}

/** One hub row as iOS draws it (`ForgeRow`): icon tile, title over subtitle, chevron. */
@Composable
internal fun HubRow(icon: ImageVector, tint: Color, title: String, subtitle: String, compact: Boolean = true, onClick: () -> Unit) {
    val colors = Forge.colors
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = ForgeMetrics.space4, vertical = ForgeMetrics.space3),
        verticalAlignment = Alignment.CenterVertically) {
        // Circular gradient icon, as the focus-area icons.
        if (compact) GradientSquircleIcon(icon, tint, 24.dp) else GradientCircleIcon(icon, tint, 26.dp)
        Spacer(Modifier.width(ForgeMetrics.space3))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
            Text(title, style = Forge.type.body.copy(fontWeight = if (compact) FontWeight.Normal else FontWeight.SemiBold), color = colors.text)
            if (subtitle.isNotEmpty()) Text(subtitle, style = if (compact) Forge.type.subhead else Forge.type.footnote, color = colors.textSecondary)
        }
        Spacer(Modifier.width(ForgeMetrics.space2))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(18.dp))
    }
}

@Composable
internal fun HubDivider() {
    ForgeDivider(startPadding = ForgeMetrics.space4, endPadding = ForgeMetrics.space4)
}

/**
 * One settings card as iOS draws it (`SettingsSection`): a title over its blurb, then the rows. A page with one
 * card leaves the title out, since the page title already names it.
 */
@Composable
internal fun SettingsCard(title: String?, blurb: String?, icon: ImageVector? = null, tint: Color? = null,
                          active: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    ForgeCard(Modifier.fillMaxWidth(), radius = ForgeMetrics.groupedRadius, contentPadding = ForgeMetrics.space5) {
        // `Section2` on iOS: an active automation says ON above its title.
        if (active) {
            Text(stringResource(R.string.forge_sp_on).uppercase(), style = Forge.type.overline, color = Forge.colors.accent)
        }
        if (title != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    GradientSquircleIcon(icon, tint ?: Forge.colors.accent, 22.dp)
                    Spacer(Modifier.width(ForgeMetrics.space2))
                }
                Text(title, style = Forge.type.title2, color = Forge.colors.text)
            }
        }
        if (blurb != null) {
            Text(blurb, style = Forge.type.footnote, color = Forge.colors.textSecondary,
                 modifier = Modifier.padding(top = if (title != null) ForgeMetrics.space1 else 0.dp))
        }
        if (title != null || blurb != null) Spacer(Modifier.height(ForgeMetrics.space3))
        content()
    }
}

@Composable
private fun ProfileSection(profile: ProfileStore, viewModel: AppViewModel, change: (() -> Unit) -> Unit,
                           onOpen: (ForgeSettingsSub) -> Unit, editing: Boolean, onEditing: (Boolean) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val imperial = UnitPrefs.system(context) == UnitSystem.IMPERIAL
    // iOS keeps the fields still until "Edit" (`profileEditing`): plain values, then steppers and pickers.
    SettingsCard(title = null, blurb = stringResource(R.string.forge_settings_profile_detail)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { onEditing(!editing) }) {
                Text(stringResource(if (editing) R.string.forge_profile_done else R.string.forge_profile_edit),
                     style = Forge.type.body.copy(fontWeight = FontWeight.SemiBold), color = Forge.colors.accent)
            }
        }
        // The photo first, as iOS's `profilePhotoRow`: the avatar, Choose or Change, and Remove once one is set. On this
        // phone only (`ProfileAvatarStore`).
        val photoPicker = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) scope.launch { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.noop.ui.ProfileAvatarStore.setAvatarFromUri(context, uri) } }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = ForgeMetrics.space2), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ForgeMetrics.space4)) {
            com.noop.ui.ProfileAvatar(size = 56.dp, contentDescription = null)
            Box(Modifier.weight(1f).heightIn(min = 48.dp).background(Forge.colors.inset, RoundedCornerShape(14.dp))
                    .clickable {
                        photoPicker.launch(androidx.activity.result.PickVisualMediaRequest(
                            androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, contentAlignment = Alignment.Center) {
                Text(stringResource(if (com.noop.ui.ProfileAvatarStore.hasAvatar) R.string.forge_profile_change_photo
                                    else R.string.forge_profile_choose_photo),
                     style = Forge.type.body.copy(fontWeight = FontWeight.SemiBold), color = Forge.colors.accent)
            }
            if (com.noop.ui.ProfileAvatarStore.hasAvatar) {
                TextButton(onClick = { com.noop.ui.ProfileAvatarStore.clearAvatar(context) }) {
                    Text(stringResource(R.string.l10n_settings_screen_remove_photo_c8f5eda8), color = Forge.colors.textSecondary)
                }
            }
        }
        RowDivider()
        // The name More's profile row shows (iOS `ProfileStore.name`); saved as typed, blank clears it. No frame, as iOS.
        var name by remember { mutableStateOf(profile.name) }
        SettingRow(stringResource(R.string.forge_profile_name)) {
            androidx.compose.foundation.text.BasicTextField(
                value = name, onValueChange = { name = it; profile.name = it }, singleLine = true, enabled = editing,
                textStyle = Forge.type.bodyNumber.copy(color = Forge.colors.text, textAlign = TextAlign.End),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Forge.colors.accent),
                decorationBox = { inner ->
                    Box(Modifier.widthIn(min = 120.dp), contentAlignment = Alignment.CenterEnd) {
                        if (name.isEmpty()) Text(stringResource(R.string.forge_profile_name_hint), style = Forge.type.bodyNumber,
                                                 color = Forge.colors.textTertiary)
                        inner()
                    }
                })
        }
        RowDivider()
        // The date of birth is what is stored; the age shown beside it is derived and advances on its own (#146).
        var pickingBirthday by remember { mutableStateOf(false) }
        SettingRow(stringResource(R.string.forge_profile_birthday)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.clickable(enabled = editing) { pickingBirthday = true }) {
                Text(profile.age.toString(), style = Forge.type.bodyNumber, color = Forge.colors.text)
                Text(java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(java.util.Date(profile.dateOfBirthMillis)),
                     style = Forge.type.bodyNumber, color = if (editing) Forge.colors.accent else Forge.colors.text)
            }
        }
        if (pickingBirthday) BirthdayPicker(profile.dateOfBirthMillis, onPick = { ms -> change { profile.dateOfBirthMillis = ms } },
                                            onDismiss = { pickingBirthday = false })
        RowDivider()
        SettingRow(stringResource(R.string.l10n_settings_screen_sex_e301dd60)) {
            var open by remember { mutableStateOf(false) }
            Box {
                Row(Modifier.clickable(enabled = editing) { open = true }, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(SEX_CHOICES.first { it.first == profile.sex }.second), style = Forge.type.bodyNumber,
                         color = if (editing) Forge.colors.accent else Forge.colors.text)
                    if (editing) Icon(Icons.Rounded.UnfoldMore, null, tint = Forge.colors.textTertiary, modifier = Modifier.size(18.dp))
                }
                androidx.compose.material3.DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    SEX_CHOICES.forEach { (tag, label) ->
                        androidx.compose.material3.DropdownMenuItem(text = { Text(stringResource(label)) },
                            onClick = { open = false; change { profile.sex = tag } })
                    }
                }
            }
        }
        RowDivider()
        // With "Use weight from Health Connect" on, the synced reading owns the value (classic Settings).
        val fromHealthConnect = profile.useHealthConnectWeight
        SettingRow(stringResource(R.string.l10n_settings_screen_weight_69c0b815)) {
            if (imperial) {
                val lb = UnitFormatter.kgToPounds(profile.weightKg)
                ProfileStepper(editing, "%.0f lb".format(lb), enabled = !fromHealthConnect,
                        onMinus = { change { profile.weightKg = (lb - 1) / UnitFormatter.POUNDS_PER_KILOGRAM } },
                        onPlus = { change { profile.weightKg = (lb + 1) / UnitFormatter.POUNDS_PER_KILOGRAM } })
            } else {
                ProfileStepper(editing, "%.1f kg".format(profile.weightKg), enabled = !fromHealthConnect,
                        onMinus = { change { profile.weightKg -= 0.5 } }, onPlus = { change { profile.weightKg += 0.5 } })
            }
        }
        if (fromHealthConnect) {
            Text(stringResource(R.string.forge_settings_weight_health_connect), style = Forge.type.caption,
                 color = Forge.colors.textTertiary)
        }
        RowDivider()
        ToggleRow(stringResource(R.string.l10n_settings_screen_use_weight_from_health_connect_c1fe3e2a),
                  stringResource(R.string.l10n_settings_screen_use_weight_from_health_connect_detail_40238f8a),
                  fromHealthConnect) { on ->
            change { profile.useHealthConnectWeight = on }
            // The classic switch pulls the newest reading at once, so the row shows it without waiting for a sync.
            if (on) scope.launch { HealthConnectWeightSync.syncFromRepository(context, viewModel.repo); change {} }
        }
        RowDivider()
        SettingRow(stringResource(R.string.l10n_settings_screen_height_3f608b49)) {
            if (imperial) {
                val (ft, inch) = UnitFormatter.cmToFeetInches(profile.heightCm)
                val inches = UnitFormatter.cmToInches(profile.heightCm).roundToInt()
                ProfileStepper(editing, "$ft′ $inch″",
                        onMinus = { change { profile.heightCm = (inches - 1) * UnitFormatter.CENTIMETERS_PER_INCH } },
                        onPlus = { change { profile.heightCm = (inches + 1) * UnitFormatter.CENTIMETERS_PER_INCH } })
            } else {
                ProfileStepper(editing, "%.0f cm".format(profile.heightCm),
                        onMinus = { change { profile.heightCm -= 1 } }, onPlus = { change { profile.heightCm += 1 } })
            }
        }
        RowDivider()
        // Waist is optional; the first step from "Add" starts at the classic default, as its stepper does.
        val hasWaist = profile.waistCm > 0.0
        SettingRow(stringResource(R.string.l10n_settings_screen_waist_optional_d5356703)) {
            if (imperial) {
                val inches = UnitFormatter.cmToInches(profile.waistCm).roundToInt()
                ProfileStepper(editing, if (hasWaist) "$inches″" else stringResource(if (editing) R.string.forge_settings_add else R.string.forge_profile_not_set),
                        onMinus = { change { profile.waistCm = waistInchesStep(profile.waistCm, up = false) } },
                        onPlus = { change { profile.waistCm = waistInchesStep(profile.waistCm, up = true) } })
            } else {
                ProfileStepper(editing, if (hasWaist) "%.0f cm".format(profile.waistCm) else stringResource(if (editing) R.string.forge_settings_add else R.string.forge_profile_not_set),
                        onMinus = { change { profile.waistCm = waistCmStep(profile.waistCm, up = false) } },
                        onPlus = { change { profile.waistCm = waistCmStep(profile.waistCm, up = true) } })
            }
        }
        Text(stringResource(if (hasWaist) R.string.settings_waist_footnote_set else R.string.settings_waist_footnote_unset),
             style = Forge.type.caption, color = Forge.colors.textTertiary)
        RowDivider()
        // Auto is Tanaka's estimate from the age; a step from Auto starts at that estimate, as iOS does.
        val override = profile.hrMaxOverride
        SettingRow(stringResource(R.string.l10n_settings_screen_max_heart_rate_3d4ed858)) {
            ProfileStepper(editing, if (override > 0) "$override bpm" else stringResource(R.string.forge_settings_hr_auto, profile.hrMaxAuto),
                    onMinus = { change { profile.hrMaxOverride = (if (override > 0) override else profile.hrMaxAuto) - 1 } },
                    onPlus = { change { profile.hrMaxOverride = (if (override > 0) override else profile.hrMaxAuto) + 1 } })
        }
        if (override > 0) {
            TextButton(onClick = { change { profile.hrMaxOverride = 0 } }) {
                Text(stringResource(R.string.forge_settings_hr_use_auto), color = Forge.colors.accent)
            }
        }
    }
    SettingsCard(title = stringResource(R.string.l10n_settings_screen_custom_hr_zones_84736ca5), blurb = null) {
        ToggleRow(stringResource(R.string.l10n_settings_screen_custom_hr_zones_84736ca5),
                  stringResource(R.string.l10n_settings_screen_custom_hr_zones_hint_f7fa3bae),
                  profile.hasCustomHrZones) { change { profile.setCustomHrZonesEnabled(it) } }
        profile.hrZoneThresholds?.forEachIndexed { index, value ->
            RowDivider()
            SettingRow(stringResource(R.string.l10n_settings_screen_zone_starts_a0a60d45, index + 1)) {
                Stepper("$value bpm", onMinus = { change { profile.stepHrZoneThreshold(index, up = false) } },
                        onPlus = { change { profile.stepHrZoneThreshold(index, up = true) } })
            }
        }
    }
}

/** A profile value: plain text while the page is locked, the stepper once "Edit" is on (iOS `profileEditing`). */
@Composable
private fun ProfileStepper(editing: Boolean, value: String, enabled: Boolean = true, onMinus: () -> Unit, onPlus: () -> Unit) {
    if (editing) Stepper(value, enabled, onMinus, onPlus)
    else Text(value, style = Forge.type.bodyNumber, color = Forge.colors.text)
}

/** The date of birth picker: any day from 1900 up to today. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun BirthdayPicker(currentMillis: Long, onPick: (Long) -> Unit, onDismiss: () -> Unit) {
    val utc = java.time.ZoneOffset.UTC
    val local = java.time.ZoneId.systemDefault()
    val initial = java.time.Instant.ofEpochMilli(currentMillis).atZone(local).toLocalDate().atStartOfDay(utc).toInstant().toEpochMilli()
    val state = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = initial,
        yearRange = 1900..java.time.LocalDate.now().year,
        selectableDates = object : androidx.compose.material3.SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= System.currentTimeMillis()
        })
    androidx.compose.material3.DatePickerDialog(onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { ms ->
                    val day = java.time.Instant.ofEpochMilli(ms).atZone(utc).toLocalDate()
                    onPick(day.atStartOfDay(local).toInstant().toEpochMilli())
                }
                onDismiss()
            }) { Text(stringResource(R.string.forge_lay_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.forge_lay_cancel)) } },
    ) { androidx.compose.material3.DatePicker(state = state) }
}

@Composable
private fun LanguageUnitsSection(context: Context, change: (() -> Unit) -> Unit) {
    val language = AppLanguagePrefs.selected(context)
    var picking by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
    SettingsCard(title = stringResource(R.string.settings_language), blurb = null) {
        SettingRow(stringResource(R.string.settings_language)) {
            Text(if (language == AppLanguage.SYSTEM) stringResource(R.string.settings_language_system) else language.autonym,
                 style = Forge.type.body, color = Forge.colors.accent,
                 modifier = Modifier.clickable(role = Role.Button) { picking = true }.padding(vertical = 8.dp))
        }
        SettingRow(stringResource(R.string.l10n_settings_screen_clock_04f6b3ea)) {
            Segmented(listOf(ClockFormatPreference.SYSTEM, ClockFormatPreference.TWELVE_HOUR,
                             ClockFormatPreference.TWENTY_FOUR_HOUR), ClockPrefs.preference(context),
                      label = {
                          when (it) {
                              ClockFormatPreference.TWELVE_HOUR -> stringResource(R.string.l10n_settings_screen_12_hour_41c18ba0)
                              ClockFormatPreference.TWENTY_FOUR_HOUR -> stringResource(R.string.l10n_settings_screen_24_hour_18e86819)
                              else -> stringResource(R.string.settings_language_system)
                          }
                      },
                      onSelect = { change { ClockPrefs.setPreference(context, it) } })
        }
    }
    SettingsCard(title = stringResource(R.string.l10n_settings_screen_units_12748281),
                 blurb = stringResource(R.string.forge_settings_units_blurb)) {
        SettingRow(stringResource(R.string.units_body_measurements)) {
            Segmented(listOf(UnitSystem.METRIC, UnitSystem.IMPERIAL), UnitPrefs.system(context),
                      label = {
                          stringResource(if (it == UnitSystem.METRIC) R.string.onboarding_metric else R.string.onboarding_imperial)
                      },
                      onSelect = { change { NoopPrefs.setUnitSystem(context, it) } })
        }
        SettingRow(stringResource(R.string.units_exercise_distance_pace)) {
            Segmented(listOf(UnitSystem.METRIC, UnitSystem.IMPERIAL), UnitPrefs.distanceSystem(context),
                      label = { stringResource(if (it == UnitSystem.METRIC) R.string.units_kilometres else R.string.units_miles) },
                      onSelect = { change { NoopPrefs.setDistanceUnitSystem(context, it) } })
        }
        // Unset follows the body measurements, which is what the first choice says.
        val temperatureRaw = NoopPrefs.of(context).getString(NoopPrefs.KEY_TEMPERATURE_UNIT, null)
            ?.takeIf { raw -> TemperatureUnit.entries.any { it.raw == raw } } ?: ""
        SettingRow(stringResource(R.string.l10n_settings_screen_temperature_0a9062a9)) {
            Segmented(listOf("", TemperatureUnit.CELSIUS.raw, TemperatureUnit.FAHRENHEIT.raw), temperatureRaw,
                      label = {
                          when (it) {
                              TemperatureUnit.CELSIUS.raw -> "°C"
                              TemperatureUnit.FAHRENHEIT.raw -> "°F"
                              else -> stringResource(R.string.units_follow_body)
                          }
                      },
                      onSelect = { change { NoopPrefs.setTemperatureUnit(context, TemperatureUnit.fromRaw(it)) } })
        }
        SettingRow(stringResource(R.string.l10n_settings_screen_skin_temperature_fc103030)) {
            Segmented(listOf(SkinTempDisplay.Kind.ABSOLUTE, SkinTempDisplay.Kind.DEVIATION), UnitPrefs.skinTempPreferred(context),
                      label = {
                          stringResource(if (it == SkinTempDisplay.Kind.ABSOLUTE) R.string.l10n_settings_screen_temperature_0a9062a9
                                         else R.string.skin_temp_vs_baseline)
                      },
                      onSelect = { change { NoopPrefs.setSkinTempDisplay(context, it) } })
        }
        SettingRow(stringResource(R.string.l10n_settings_screen_effort_scale_81afa9ef)) {
            Segmented(listOf(EffortScale.HUNDRED, EffortScale.WHOOP), UnitPrefs.effortScale(context),
                      label = { if (it == EffortScale.HUNDRED) "0–100" else "0–21" },
                      onSelect = { change { UnitPrefs.setEffortScale(context, it) } })
        }
    }
    if (picking) {
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.settings_choose_language)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    AppLanguage.entries.forEach { option ->
                        Text(if (option == AppLanguage.SYSTEM) stringResource(R.string.settings_language_system) else option.autonym,
                             style = Forge.type.body,
                             color = if (option == language) Forge.colors.accent else Forge.colors.text,
                             modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) {
                                 picking = false
                                 if (option != language) {
                                     // Every string switches at once by recreating the activity, as the classic row does.
                                     AppLanguagePrefs.set(context, option)
                                     context.hostingActivity()?.recreate()
                                 }
                             }.padding(vertical = 12.dp))
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { picking = false }) { Text(stringResource(R.string.forge_cancel)) } },
        )
    }
}
}

@Composable
private fun AppearanceSection(change: (() -> Unit) -> Unit) {
    val context = LocalContext.current
    SettingsCard(title = null, blurb = null) {
        SettingRow(stringResource(R.string.l10n_settings_screen_theme_a797e309)) {
            Segmented(listOf(AppearanceMode.SYSTEM, AppearanceMode.LIGHT, AppearanceMode.DARK), AppearancePrefs.mode,
                      label = {
                          when (it) {
                              AppearanceMode.LIGHT -> stringResource(R.string.settings_theme_light)
                              AppearanceMode.DARK -> stringResource(R.string.settings_theme_dark)
                              AppearanceMode.SYSTEM -> stringResource(R.string.settings_language_system)
                          }
                      },
                      onSelect = { change { AppearancePrefs.set(context, it) } })
        }
        // The launcher icon swaps manifest aliases through the classic helper; the launcher may take a moment.
        SettingRow(stringResource(R.string.l10n_settings_screen_app_icon_abde7a74)) {
            Segmented(listOf(false, true), NoopPrefs.appIconNavy(context),
                      label = { stringResource(if (it) R.string.forge_settings_icon_blue else R.string.forge_settings_icon_titanium) },
                      onSelect = { navy -> change { setAppIcon(context, navy) } })
        }
        // The new design's colour profiles, as iOS's Design card: colourful by default, Stone, Slate and Sage calm.
            SettingRow(stringResource(R.string.forge_ap_color_profile)) {
                Segmented(ForgeColorProfile.entries.toList(), ForgeColorProfile.current,
                          label = { stringResource(when (it) {
                              ForgeColorProfile.Colorful -> R.string.forge_ap_colorful
                              ForgeColorProfile.Stone -> R.string.forge_ap_stone
                              ForgeColorProfile.Slate -> R.string.forge_ap_slate
                              ForgeColorProfile.Sage -> R.string.forge_ap_sage
                          }) },
                          onSelect = { change { ForgeColorProfile.set(context, it) } })
            }
            // iOS shows the accent choice only for the colourful profile; the calm ones bring their own.
            if (ForgeColorProfile.current == ForgeColorProfile.Colorful) {
                SettingRow(stringResource(R.string.forge_ap_accent)) {
                    // A custom colour chosen in the classic settings stays visible as its own choice, so the row never
                    // claims System Blue while the app wears another colour.
                    val accents = listOf("systemBlue", "mint", "whoopBlue") + listOfNotNull("custom".takeIf { ForgeAccent.raw == it })
                    Segmented(accents, ForgeAccent.raw.takeIf { it in accents } ?: "systemBlue",
                              label = { stringResource(when (it) {
                                  "mint" -> R.string.forge_ap_mint
                                  "whoopBlue" -> R.string.forge_ap_whoop_blue
                                  "custom" -> R.string.forge_ap_custom
                                  else -> R.string.forge_ap_system_blue
                              }) },
                              onSelect = { change { ForgeAccent.set(context, it) } })
                }
            }
    }
    BackgroundCard()
    // iOS's Motion card: hold every looping surface still, and choose living or classic score rings.
    SettingsCard(title = stringResource(R.string.forge_ap_motion), blurb = null) {
        var quiet by remember { mutableStateOf(NoopPrefs.quietMotion(context)) }
        ToggleRow(stringResource(R.string.forge_ap_reduce_motion), stringResource(R.string.forge_ap_reduce_motion_note), quiet) { on ->
            quiet = on; change { NoopPrefs.setQuietMotion(context, on) }
        }
        SettingRow(stringResource(R.string.forge_ap_score_rings)) {
            Segmented(ScoreRingStyle.entries.toList(), ScoreRingStyle.current,
                      label = { stringResource(if (it == ScoreRingStyle.Classic) R.string.forge_ap_classic else R.string.forge_ap_living) },
                      onSelect = { change { ScoreRingStyle.set(context, it) } })
        }
        Text(stringResource(R.string.forge_ap_rings_note), style = Forge.type.caption, color = Forge.colors.textTertiary)
    }
}

/**
 * The iOS "Alerts & Reminders" settings, natively: master wrist alerts, calls, timers, per-app buzzes,
 * behaviour and daily reports. Forge-style cards and rows, matching the Appearance section.
 */
@Composable
private fun NotificationsSection(viewModel: AppViewModel, change: (() -> Unit) -> Unit) {
    val context = LocalContext.current
    val live by viewModel.live.collectAsStateWithLifecycle()

    // Seed state from prefs, written through on change.
    var masterEnabled by remember { mutableStateOf(NotifPrefs.getBool(context, NotifPrefs.MASTER, false)) }
    var onlyWhenWorn by remember { mutableStateOf(NotifPrefs.getBool(context, NotifPrefs.WORN, true)) }
    var allOtherApps by remember { mutableStateOf(NotifPrefs.getBool(context, NotifPrefs.ALL_OTHER, false)) }
    var quietHoursEnabled by remember { mutableStateOf(NotifPrefs.getBool(context, NotifPrefs.QUIET, false)) }
    var reportNotices by remember { mutableStateOf(com.noop.notif.ReportAnswerNotifier.isOn(context)) }
    var quietStartMinutes by remember { mutableStateOf(NotifPrefs.getInt(context, NotifPrefs.QUIET_START, 22 * 60)) }
    var quietEndMinutes by remember { mutableStateOf(NotifPrefs.getInt(context, NotifPrefs.QUIET_END, 7 * 60)) }
    var callsEnabled by remember { mutableStateOf(NotifPrefs.getBool(context, NotifPrefs.CALLS_MASTER, false)) }
    var phoneCallsEnabled by remember { mutableStateOf(NotifPrefs.getBool(context, NotifPrefs.CALLS_PHONE, false)) }
    var voipCallsEnabled by remember { mutableStateOf(NotifPrefs.getBool(context, NotifPrefs.CALLS_VOIP, false)) }
    var alarmTimerEnabled by remember { mutableStateOf(NotifPrefs.getBool(context, NotifPrefs.ALARM_TIMER, false)) }
    var callsPattern by remember { mutableStateOf(NotifPrefs.callPattern(context)) }
    var morningReport by remember { mutableStateOf(NoopPrefs.morningReportEnabled(context)) }
    var postWorkoutReport by remember { mutableStateOf(NoopPrefs.postWorkoutReportEnabled(context)) }
    var strainTargetReport by remember { mutableStateOf(NoopPrefs.strainTargetEnabled(context)) }
    var phonePermissionDenied by remember { mutableStateOf(false) }

    val phonePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        phoneCallsEnabled = granted
        phonePermissionDenied = !granted
        NotifPrefs.setBool(context, NotifPrefs.CALLS_PHONE, granted)
    }

    val enabledState: SnapshotStateMap<String, Boolean> = remember {
        mutableStateMapOf<String, Boolean>().apply {
            notifCatalog.forEach { put(it.id, NotifPrefs.appEnabled(context, it.id)) }
        }
    }
    val patternState: SnapshotStateMap<String, BuzzPattern> = remember {
        mutableStateMapOf<String, BuzzPattern>().apply {
            notifCatalog.forEach { put(it.id, NotifPrefs.appPattern(context, it)) }
        }
    }
    val enabledCount = enabledState.values.count { it }

        // MARK: Master card
        SettingsCard(title = null, blurb = null, icon = Icons.Rounded.NotificationsActive) {
            ToggleRow(
                stringResource(R.string.l10n_notifications_settings_screen_enable_wrist_alerts_462b9e0f),
                "Tap your wrist for the apps you pick below, so you can leave your phone.",
                masterEnabled
            ) { on -> change { masterEnabled = on; NotifPrefs.setBool(context, NotifPrefs.MASTER, on) } }


            Spacer(Modifier.height(ForgeMetrics.space2))
            // Status row: strap state + app count + test buzz
            Row(Modifier.fillMaxWidth().padding(vertical = ForgeMetrics.space1),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ForgeMetrics.space2)) {
                // Strap status pill
                val strapTitle = when {
                    live.connected -> "Strap connected"
                    live.bonded -> "Strap idle"
                    else -> "Strap not connected"
                }
                val strapColor = when {
                    live.connected -> Forge.colors.charge
                    live.bonded -> Forge.colors.effort
                    else -> Forge.colors.missing
                }
                Row(Modifier.background(Forge.colors.inset, RoundedCornerShape(50))
                        .padding(horizontal = ForgeMetrics.space2, vertical = ForgeMetrics.space1),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.BluetoothConnected, contentDescription = null,
                         tint = strapColor, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(ForgeMetrics.space1))
                    Text(strapTitle, style = Forge.type.caption, color = Forge.colors.textSecondary)
                }
                Text("${enabledCount} app${if (enabledCount == 1) "" else "s"} on",
                     style = Forge.type.caption, color = Forge.colors.textTertiary)
                Spacer(Modifier.weight(1f))
                // Test buzz button
                Row(Modifier.background(Forge.colors.accent.copy(alpha = 0.12f), RoundedCornerShape(50))
                        .clickable(enabled = live.bonded) { viewModel.buzz(loops = 2) }
                        .padding(horizontal = ForgeMetrics.space3, vertical = ForgeMetrics.space1),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null,
                         tint = Forge.colors.accent, modifier = Modifier.size(14.dp))
                    Text(stringResource(R.string.l10n_notifications_settings_screen_test_buzz_deeab5ae),
                         style = Forge.type.caption, color = Forge.colors.accent)
                }
            }


            Spacer(Modifier.height(ForgeMetrics.space2))
            // Delivery note
            ForgeDeliveryNote()
        }

        // MARK: Calls card
        SettingsCard(title = stringResource(R.string.l10n_notifications_settings_screen_calls_0a19b7e2),
                     blurb = "Tap your wrist for incoming phone calls and strict best-effort VoIP calls.") {
            ToggleRow(
                stringResource(R.string.l10n_notifications_settings_screen_buzz_on_incoming_calls_625804a1),
                "Uses the same quiet hours and behaviour rules.",
                callsEnabled, enabled = masterEnabled
            ) { on ->
                change { callsEnabled = on; NotifPrefs.setBool(context, NotifPrefs.CALLS_MASTER, on) }
                if (!on) CallAlertController.stopAll()
            }

            if (callsEnabled) {
                // Pattern + test row for calls
                Row(Modifier.fillMaxWidth().padding(vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ForgeMetrics.space2)) {
                    Spacer(Modifier.weight(1f))
                    ForgePatternMenu(pattern = callsPattern, enabled = masterEnabled,
                                     onSelect = { p -> callsPattern = p; NotifPrefs.setCallPattern(context, p) })
                    Box(Modifier.size(28.dp).background(Forge.colors.accent.copy(alpha = 0.12f),
                         RoundedCornerShape(8.dp)).clickable(enabled = masterEnabled && live.bonded) { viewModel.buzz(loops = callsPattern.loops) },
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null,
                             tint = Forge.colors.accent, modifier = Modifier.size(15.dp))
                    }
                }
                ToggleRow(
                    stringResource(R.string.l10n_notifications_settings_screen_phone_calls_b79420d9),
                    "Needs Phone permission; NOOP never reads numbers or call logs.",
                    phoneCallsEnabled, enabled = masterEnabled
                ) { value ->
                    if (!value) {
                        phoneCallsEnabled = false
                        phonePermissionDenied = false
                        NotifPrefs.setBool(context, NotifPrefs.CALLS_PHONE, false)
                        CallAlertController.stopSource(CallAlertSource.PHONE)
                        return@ToggleRow
                    }
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        phoneCallsEnabled = true
                        phonePermissionDenied = false
                        NotifPrefs.setBool(context, NotifPrefs.CALLS_PHONE, true)
                    } else {
                        phonePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                    }
                }
                if (phonePermissionDenied) {
                    Text(stringResource(R.string.l10n_notifications_settings_screen_phone_permission_was_denied_so_phone_db0ebdd8),
                         style = Forge.type.caption, color = Forge.colors.missing,
                         modifier = Modifier.padding(bottom = ForgeMetrics.space2))
                }
                ToggleRow(
                    stringResource(R.string.l10n_notifications_settings_screen_voip_calls_96c5a102),
                    "Detects call-style notifications from known calling apps.",
                    voipCallsEnabled, enabled = masterEnabled
                ) { on ->
                    change { voipCallsEnabled = on; NotifPrefs.setBool(context, NotifPrefs.CALLS_VOIP, on) }
                    if (!on) CallAlertController.stopSource(CallAlertSource.VOIP)
                }
            }
        }

        // MARK: Timer/alarm card
        SettingsCard(title = stringResource(R.string.notif_timer_alarm_title),
                     blurb = "Buzz your wrist when your phone's Clock app finishes a timer or rings an alarm.") {
            ToggleRow(
                stringResource(R.string.notif_timer_alarm_title),
                "Requires wrist alerts (above) to be on. Buzzes once when a timer/alarm notification fires.",
                alarmTimerEnabled, enabled = masterEnabled
            ) { on -> change { alarmTimerEnabled = on; NotifPrefs.setBool(context, NotifPrefs.ALARM_TIMER, on) } }
        }

        // MARK: Category cards
        activeCategories.forEach { cat ->
            val catApps = appsIn(cat)
            if (catApps.isEmpty()) return@forEach
            SettingsCard(title = cat.title, blurb = null) {
                catApps.forEach { app ->
                    ForgeAppRow(
                        app = app,
                        enabled = enabledState[app.id] ?: false,
                        pattern = patternState[app.id] ?: app.category.defaultPattern,
                        interactive = masterEnabled,
                        bonded = live.bonded,
                        onToggle = { value ->
                            enabledState[app.id] = value
                            NotifPrefs.setAppEnabled(context, app.id, value)
                        },
                        onPattern = { pattern ->
                            patternState[app.id] = pattern
                            NotifPrefs.setAppPattern(context, app.id, pattern)
                        },
                        onTest = { viewModel.buzz(loops = (patternState[app.id] ?: app.category.defaultPattern).loops) },
                    )
                }
            }
        }

        // MARK: Behaviour card
        SettingsCard(title = stringResource(R.string.l10n_notifications_settings_screen_behaviour_171ca038),
                     blurb = "Fine-tune when alerts reach your wrist.") {
            ToggleRow(
                stringResource(R.string.l10n_notifications_settings_screen_only_buzz_when_worn_6211cee3),
                "Skip alerts when the strap is off your wrist.",
                onlyWhenWorn
            ) { on -> change { onlyWhenWorn = on; NotifPrefs.setBool(context, NotifPrefs.WORN, on) } }
            ToggleRow(
                stringResource(R.string.report_notice_switch),
                stringResource(R.string.report_notice_switch_detail),
                reportNotices
            ) { on -> change { reportNotices = on; com.noop.notif.ReportAnswerNotifier.setOn(context, on) } }
            ToggleRow(
                stringResource(R.string.l10n_notifications_settings_screen_all_other_apps_51a8af2c),
                "Also buzz for apps not listed above. Can be chatty; quiet hours and 'only when worn' still apply.",
                allOtherApps
            ) { on -> change { allOtherApps = on; NotifPrefs.setBool(context, NotifPrefs.ALL_OTHER, on) } }
            ToggleRow(
                stringResource(R.string.l10n_notifications_settings_screen_quiet_hours_706b24d0),
                "Mute wrist alerts overnight.",
                quietHoursEnabled
            ) { on -> change { quietHoursEnabled = on; NotifPrefs.setBool(context, NotifPrefs.QUIET, on) } }
            if (quietHoursEnabled) {
                Row(Modifier.fillMaxWidth().padding(vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.l10n_notifications_settings_screen_from_3f66052a),
                         style = Forge.type.body, color = Forge.colors.text,
                         modifier = Modifier.weight(1f))
                    TimeChip(minutes = quietStartMinutes, accessibilityLabel = "Quiet hours start",
                             onPicked = { quietStartMinutes = it; NotifPrefs.setInt(context, NotifPrefs.QUIET_START, it) })
                    Spacer(Modifier.width(ForgeMetrics.space1))
                    Text("to", style = Forge.type.body, color = Forge.colors.textSecondary)
                    Spacer(Modifier.width(ForgeMetrics.space1))
                    TimeChip(minutes = quietEndMinutes, accessibilityLabel = "Quiet hours end",
                             onPicked = { quietEndMinutes = it; NotifPrefs.setInt(context, NotifPrefs.QUIET_END, it) })
                }
            }
        }

        // MARK: Daily reports card
        SettingsCard(title = stringResource(R.string.l10n_notifications_settings_screen_daily_reports_c1a22a74),
                     blurb = "Optional phone notifications, off by default. Arrive after your strap syncs and NOOP scores the data.") {
            ToggleRow(
                stringResource(R.string.l10n_notifications_settings_screen_morning_recap_45ec05c5),
                "After last night is processed, a notification with your Charge and Rest.",
                morningReport
            ) { on -> change { morningReport = on; NoopPrefs.setMorningReportEnabled(context, on) } }
            ToggleRow(
                stringResource(R.string.l10n_notifications_settings_screen_post_workout_summary_13e488f5),
                "When a new workout syncs in, a notification with its Effort, duration and average heart rate.",
                postWorkoutReport
            ) { on ->
                change { postWorkoutReport = on; NoopPrefs.setPostWorkoutReportEnabled(context, on) }
                if (on) viewModel.seedWorkoutReportFrontier()
            }
            ToggleRow(
                stringResource(R.string.l10n_notifications_settings_screen_optimal_strain_reached_2862ec2b),
                "Once a day, a notification when your Effort reaches the low end of today's optimal strain range.",
                strainTargetReport
            ) { on -> change { strainTargetReport = on; NoopPrefs.setStrainTargetEnabled(context, on) } }
        }
}

/** A Forge-styled delivery note: Notification Access requirement + deep link. */
@Composable
private fun ForgeDeliveryNote() {
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth()
            .background(Forge.colors.inset, RoundedCornerShape(ForgeMetrics.groupedRadius))
            .border(1.dp, Forge.colors.accent.copy(alpha = 0.22f), RoundedCornerShape(ForgeMetrics.groupedRadius))
            .padding(ForgeMetrics.space3),
        verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space2)) {
        Row(horizontalArrangement = Arrangement.spacedBy(ForgeMetrics.space2)) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = Forge.colors.accent,
                 modifier = Modifier.size(16.dp))
            Text(stringResource(R.string.l10n_notifications_settings_screen_wrist_delivery_needs_notification_access_so_2a14e784),
                 style = Forge.type.caption, color = Forge.colors.textSecondary)
        }
        Row(Modifier.clickable {
            runCatching {
                context.startActivity(
                    Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }.padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.OpenInNew, contentDescription = null,
                 tint = Forge.colors.accent, modifier = Modifier.size(14.dp))
            Text(stringResource(R.string.l10n_notifications_settings_screen_open_notification_access_658fd30f),
                 style = Forge.type.caption, color = Forge.colors.accent)
        }
    }
}

/** A Forge-styled app row: app name, status, pattern selector, test button, toggle. */
@Composable
private fun ForgeAppRow(
    app: com.noop.ui.NotifApp,
    enabled: Boolean,
    pattern: BuzzPattern,
    interactive: Boolean,
    bonded: Boolean,
    onToggle: (Boolean) -> Unit,
    onPattern: (BuzzPattern) -> Unit,
    onTest: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().heightIn(min = ForgeMetrics.minHitTarget)
            .padding(horizontal = ForgeMetrics.space1, vertical = ForgeMetrics.space1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ForgeMetrics.space2)) {

        Column(Modifier.weight(1f).alpha(if (interactive) 1f else 0.5f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(app.name, style = Forge.type.body, color = Forge.colors.text)
            if (enabled) {
                Text("Buzzes your wrist",
                     style = Forge.type.caption,
                     color = Forge.colors.accent)
            }
        }
        if (enabled) {
            ForgePatternMenu(pattern = pattern, enabled = interactive,
                              onSelect = onPattern)
            // Test button
            Box(Modifier.size(28.dp).background(Forge.colors.accent.copy(alpha = 0.12f),
                 RoundedCornerShape(8.dp)).clickable(enabled = interactive && bonded) { onTest() },
                contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null,
                     tint = Forge.colors.accent, modifier = Modifier.size(15.dp))
            }
        }
        ToggleCheckbox(checked = enabled, onCheckedChange = { onToggle(it) },
                       enabled = interactive, interactive = true)
    }
}

/** A Forge-styled pattern menu: dropdown with buzz patterns. */
@Composable
private fun ForgePatternMenu(
    pattern: BuzzPattern,
    enabled: Boolean,
    onSelect: (BuzzPattern) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(Modifier.background(Forge.colors.inset, RoundedCornerShape(50))
                .clickable(enabled = enabled) { expanded = true }
                .padding(horizontal = ForgeMetrics.space2, vertical = ForgeMetrics.space1),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = null,
                 tint = Forge.colors.textSecondary, modifier = Modifier.size(12.dp))
            Text(pattern.label, style = Forge.type.caption, color = Forge.colors.textSecondary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
                     modifier = Modifier.background(Forge.colors.surface)) {
            BuzzPattern.entries.forEach { p ->
                DropdownMenuItem(
                    text = { Text(p.label, style = Forge.type.body,
                                 color = if (p == pattern) Forge.colors.accent else Forge.colors.text) },
                    onClick = { onSelect(p); expanded = false },
                )
            }
        }
    }
}

/**
 * The iOS "Cards on Today" card: water gates the water card, its page and hydration goals; the journal switch gates
 * the journal card. Its Dashboard card is above it.
 */
@Composable
private fun TodayCardsSection(change: (() -> Unit) -> Unit) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
    SettingsCard(title = stringResource(R.string.forge_settings_today_cards), blurb = null) {
        ToggleRow(stringResource(R.string.forge_settings_water), stringResource(R.string.forge_settings_water_detail),
                  NoopPrefs.hydrationTracking(context)) { on -> change { NoopPrefs.setHydrationTracking(context, on) } }
        ToggleRow(stringResource(R.string.forge_settings_journal_card), stringResource(R.string.forge_settings_journal_card_detail),
                  NoopPrefs.journalReminderEnabled(context)) { on -> change { NoopPrefs.setJournalReminderEnabled(context, on) } }
    }
}
}

/** The iOS Appearance "Background" card: time-of-day sky, sky behind cards and card transparency. */
@Composable
private fun BackgroundCard() {
    val context = LocalContext.current
    val opacityPercent = (CardAppearance.opacity * 100).roundToInt()
    SettingsCard(title = stringResource(R.string.forge_settings_background), blurb = null) {
        ToggleRow(stringResource(R.string.forge_settings_day_sky), stringResource(R.string.forge_settings_day_sky_detail),
                  ForgeBackground.dayCycle) { ForgeBackground.setDayCycle(context, it) }
        if (ForgeBackground.dayCycle) {
            ToggleRow(stringResource(R.string.forge_settings_sky_behind_cards),
                      stringResource(R.string.forge_settings_sky_behind_cards_detail),
                      ForgeBackground.behindCards) { ForgeBackground.setBehindCards(context, it) }
        }
        // The switch is a shortcut over the same percentage, as on iOS: on starts at 70 % unless already set lower.
        ToggleRow(stringResource(R.string.forge_settings_transparent_cards),
                  stringResource(R.string.forge_settings_transparent_cards_detail), opacityPercent < 100) { on ->
            ForgeBackground.setCardOpacity(context, if (on) (if (opacityPercent >= 100) 70 else opacityPercent) else 100)
        }
        if (opacityPercent < 100) {
            SettingRow(stringResource(R.string.forge_settings_card_transparency)) {
                Text(stringResource(R.string.forge_percent, 100 - opacityPercent), style = Forge.type.bodyNumber, color = Forge.colors.accent)
            }
            Slider(value = (100 - opacityPercent).toFloat(), valueRange = 0f..100f,
                   onValueChange = { ForgeBackground.setCardOpacity(context, 100 - it.roundToInt()) },
                   colors = SliderDefaults.colors(thumbColor = Forge.colors.accent, activeTrackColor = Forge.colors.accent))
            Text(stringResource(R.string.forge_settings_card_transparency_detail), style = Forge.type.caption,
                 color = Forge.colors.textTertiary)
        }
    }
}

@Composable
private fun CalculationsSection(viewModel: AppViewModel, change: (() -> Unit) -> Unit, onOpen: (ForgeSettingsSub) -> Unit) {
    val context = LocalContext.current
    val experiment = remember { PuffinExperiment.from(context) }
    // Day start rescores at once through the view model, as the classic row does.
    val dayCycle = NoopPrefs.dayCycleMode(context)
    Column(verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
    SettingsCard(title = stringResource(R.string.settings_day_cycle_title), blurb = stringResource(R.string.settings_day_cycle_description)) {
        SettingRow(stringResource(R.string.settings_day_cycle_starts)) {
            Segmented(listOf(DayCycleMode.SLEEP_ONSET, DayCycleMode.MIDNIGHT), dayCycle,
                      label = {
                          stringResource(if (it == DayCycleMode.SLEEP_ONSET) R.string.settings_day_cycle_sleep
                                         else R.string.settings_day_cycle_midnight)
                      },
                      onSelect = { change { viewModel.setDayCycleMode(it) } })
        }
        Text(stringResource(if (dayCycle == DayCycleMode.SLEEP_ONSET) R.string.settings_day_cycle_sleep_description
                            else R.string.settings_day_cycle_midnight_description),
             style = Forge.type.caption, color = Forge.colors.textTertiary)
    }
    SettingsCard(title = stringResource(R.string.forge_settings_scores), blurb = null) {
        // No Effort-model switch: the shared core scores Effort with one fitted curve since #2438 and ignores the
        // former Banister preference (`CoreAnalysis.Settings.effortBanister`), as iOS removed its row.
        SettingRow(stringResource(R.string.l10n_settings_screen_hrv_window_e74320b8)) {
            Segmented(listOf(HrvWindow.WHOLE_NIGHT, HrvWindow.DEEP_SLEEP), UnitPrefs.hrvWindow(context),
                      label = { stringResource(if (it == HrvWindow.DEEP_SLEEP) R.string.forge_settings_hrv_deep else R.string.forge_settings_hrv_night) },
                      onSelect = {
                          // The classic row clears the analysis watermark and syncs, so recent nights are scored again.
                          change {
                              UnitPrefs.setHrvWindow(context, it)
                              NoopPrefs.setAnalyzeWatermark(context, "")
                              viewModel.syncNow()
                          }
                          Toast.makeText(context, context.getString(R.string.forge_settings_hrv_rescoring), Toast.LENGTH_LONG).show()
                      })
        }
        Text(stringResource(R.string.l10n_settings_screen_whole_night_is_noop_s_default_fbfff434),
             style = Forge.type.caption, color = Forge.colors.textTertiary)
    }
    SettingsCard(title = stringResource(R.string.forge_settings_sleep), blurb = null) {
        // V3 runs in the shared Swift core; the optional legacy Kotlin screen keeps its V1/V2 choice.
        if (com.noop.core.CoreDailyRows.coreReads(context)) {
            Text(stringResource(R.string.sleep_stager_method), style = Forge.type.body,
                 color = Forge.colors.text)
            Segmented(com.noop.ble.PuffinExperiment.SLEEP_METHODS, experiment.sleepStagerMethod,
                      label = { it.uppercase(java.util.Locale.ROOT) }, onSelect = { method ->
                          change {
                              viewModel.setSleepStagerMethod(method)
                          }
                      })
            Text(stringResource(R.string.sleep_stager_method_detail), style = Forge.type.caption,
                 color = Forge.colors.textTertiary)
        } else {
            ToggleRow(stringResource(R.string.l10n_settings_screen_sleep_staging_v2_a4176770),
                      stringResource(R.string.l10n_settings_screen_a_transparent_cardiorespiratory_recipe_that_recovers_eebe00c2),
                      experiment.experimentalSleepV2) { on -> change { viewModel.setSleepStagerMethod(if (on) "v2" else "v1") } }
        }
        ToggleRow(stringResource(R.string.l10n_settings_screen_motion_aware_wake_refinement_67a91e47),
                  stringResource(R.string.l10n_settings_screen_reviews_each_scored_wake_block_for_537924ea),
                  experiment.motionAwareWake) { on -> change { experiment.motionAwareWake = on } }
        // iOS's Lab switch beside the wake check: hourly stress against the wearer's usual days (display only).
        val stressContext = androidx.compose.ui.platform.LocalContext.current
        var stressBaseline by remember { mutableStateOf(com.noop.ui.NoopPrefs.stressPersonalBaseline(stressContext)) }
        ToggleRow(stringResource(R.string.forge_lab_stress_baseline), stringResource(R.string.forge_lab_stress_baseline_note),
                  stressBaseline) { on -> stressBaseline = on; com.noop.ui.NoopPrefs.setStressPersonalBaseline(stressContext, on) }
    }
    SettingsCard(title = null, blurb = null) {
        LinkRow(stringResource(R.string.l10n_settings_screen_charge_d4e1aee4), stringResource(R.string.forge_settings_charge_detail)) {
            onOpen(ForgeSettingsSub.Charge)
        }
    }
}
}

@Composable
private fun DataBackupSection(viewModel: AppViewModel, onOpen: (ForgeSettingsSub) -> Unit) {
    val backup = rememberBackupActions()
    // The WHOOP-format CSV export, moved here from the classic Backup card, which All settings no longer shows:
    // this card is the one place for backups (CORE-ONLY-PLAN).
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val csvExport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { WhoopCsvExporter.exportZip(context, uri, viewModel.repo, viewModel.activeStrapId) }
            }
            result.fold(
                onSuccess = { msg ->
                    Toast.makeText(context, "$msg Re-import it via Data sources → WHOOP import, on Android or Mac.",
                                   Toast.LENGTH_LONG).show()
                },
                onFailure = { e -> Toast.makeText(context, "CSV export problem: ${e.message}", Toast.LENGTH_LONG).show() },
            )
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
    SettingsCard(title = stringResource(R.string.forge_backup_section), blurb = null) {
        LinkRow(stringResource(R.string.forge_backup_export), stringResource(R.string.forge_backup_export_detail), onClick = backup.export)
        LinkRow(stringResource(R.string.forge_backup_import), stringResource(R.string.forge_backup_import_detail), onClick = backup.import)
        LinkRow(stringResource(R.string.l10n_settings_screen_export_csv_6bce63a3), null) {
            csvExport.launch("noop-export-${java.time.LocalDate.now()}.zip")
        }
        LinkRow(stringResource(R.string.l10n_settings_screen_automatic_backups_8a772f3c),
                stringResource(R.string.forge_settings_auto_backup_detail)) { onOpen(ForgeSettingsSub.BackupSync) }
    }
    SettingsCard(title = stringResource(R.string.forge_settings_imports), blurb = null) {
        LinkRow(stringResource(R.string.nav_data_sources), stringResource(R.string.forge_settings_data_sources_detail)) {
            onOpen(ForgeSettingsSub.DataSources)
        }
        LinkRow(stringResource(R.string.nav_self_hosted_push), stringResource(R.string.push_settings_row_detail)) {
            onOpen(ForgeSettingsSub.SelfHostedPush)
        }
    }
    StepsSourceCard()
}
}

/**
 * Where daily steps come from, as iOS's Devices and data sources picker (`StepsSource`): automatically (the strap's
 * count, then the phone's, then the 4.0's estimate), the strap alone, or Health Connect alone. The one steps reader
 * in the core follows it, so the Today tile, the steps page and AgeLess show the same count.
 */
@Composable
private fun StepsSourceCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var chosen by remember { mutableStateOf("automatic") }
    LaunchedEffect(Unit) {
        chosen = withContext(Dispatchers.IO) { com.noop.core.CorePrefs.read(context).optString(com.noop.core.CorePrefs.STEPS_SOURCE, "automatic") }
            .ifEmpty { "automatic" }
    }
    SettingsCard(title = stringResource(R.string.forge_steps_from), blurb = stringResource(R.string.forge_steps_auto_note)) {
        listOf("automatic" to stringResource(R.string.forge_steps_auto), "strap" to stringResource(R.string.forge_steps_strap),
               "phone" to stringResource(R.string.today_source_health_connect)).forEachIndexed { i, (key, label) ->
            if (i > 0) RowDivider()
            Row(Modifier.fillMaxWidth().selectable(selected = chosen == key, role = androidx.compose.ui.semantics.Role.RadioButton) {
                    if (chosen == key) return@selectable
                    chosen = key
                    scope.launch { withContext(Dispatchers.IO) { com.noop.core.CorePrefs.setStepsSource(context, key) } }
                }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = Forge.type.body, color = Forge.colors.text, modifier = Modifier.weight(1f))
                if (chosen == key) Icon(Icons.Rounded.Check, contentDescription = null, tint = Forge.colors.accent)
            }
        }
    }
}

@Composable
private fun HelpSection(viewModel: AppViewModel, onOpen: (ForgeSettingsSub) -> Unit) {
    val context = LocalContext.current
    val sharing by viewModel.strapLogSharing.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
    SettingsCard(title = stringResource(R.string.forge_settings_guides), blurb = null) {
        LinkRow(stringResource(R.string.l10n_settings_screen_how_noop_works_3396b27a),
                stringResource(R.string.l10n_settings_screen_sleep_sorting_scores_recording_and_where_832378b5)) {
            onOpen(ForgeSettingsSub.HowNoopWorks)
        }
        LinkRow(stringResource(R.string.l10n_settings_screen_how_your_scores_work_21a0e2be),
                stringResource(R.string.l10n_settings_screen_charge_effort_and_rest_and_how_d2c423a4)) {
            onOpen(ForgeSettingsSub.ScoringGuide)
        }
        LinkRow(stringResource(R.string.l10n_settings_screen_whoop_4_0_vs_5_0_2babb05a),
                stringResource(R.string.l10n_settings_screen_what_each_strap_can_read_and_51e7d3fc)) {
            onOpen(ForgeSettingsSub.ModelComparison)
        }
        LinkRow(stringResource(R.string.nav_noop_limitations), null) { onOpen(ForgeSettingsSub.Limitations) }
    }
    SettingsCard(title = stringResource(R.string.forge_settings_diagnostics), blurb = null) {
        LinkRow(stringResource(R.string.nav_test_centre), stringResource(R.string.forge_settings_test_centre_detail)) {
            onOpen(ForgeSettingsSub.TestCentre)
        }
        LinkRow(stringResource(R.string.forge_strap_log_share), stringResource(R.string.forge_strap_log_detail),
                busy = sharing) {
            viewModel.shareStrapLog(context)
        }
    }
}
}

@Composable
private fun LabSection(viewModel: AppViewModel, onOpen: (ForgeSettingsSub) -> Unit) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
    SettingsCard(title = stringResource(R.string.forge_experimental_section), blurb = null) {
        // The redesign's switch stood here until 2026-11-20. It is gone, not hidden: the design ships to
        // everyone and the screens under it are not maintained any more, so a way back only produces
        // reports from pages nobody is looking at (`ForgeDesign.retireTheOldDesign`).
        // The two Lab passes of the shared core, as on iOS: off by default, scored at the next analysis.
        var ageless by remember { mutableStateOf(com.noop.core.CoreFeatures.healthspan(context)) }
        ToggleRow(stringResource(R.string.forge_lab_ageless), stringResource(R.string.forge_lab_ageless_detail), ageless) {
            ageless = it
            com.noop.core.CoreFeatures.setHealthspan(context, it)
        }
        var rhythm by remember { mutableStateOf(com.noop.core.CoreFeatures.rhythmAge(context)) }
        ToggleRow(stringResource(R.string.forge_lab_rhythm), stringResource(R.string.forge_lab_rhythm_detail), rhythm) {
            rhythm = it
            com.noop.core.CoreFeatures.setRhythmAge(context, it)
        }
        var exerciseVO2max by remember { mutableStateOf(com.noop.core.CoreFeatures.exerciseVO2max(context)) }
        ToggleRow(stringResource(R.string.forge_lab_xvo2), stringResource(R.string.forge_lab_xvo2_detail), exerciseVO2max) {
            exerciseVO2max = it
            com.noop.core.CoreFeatures.setExerciseVO2max(context, it)
        }
        // #2438: rated strength sessions add to Effort, as iOS's Lab switch; the flip rescores the whole history.
        var strengthEffort by remember { mutableStateOf(com.noop.core.CoreFeatures.effortStrengthBonus(context)) }
        ToggleRow(stringResource(R.string.forge_lab_strength_effort),
                  stringResource(R.string.forge_lab_strength_effort_detail), strengthEffort) {
            strengthEffort = it
            viewModel.setEffortStrengthBonus(it)
        }
        // Parity plan 1.3: the check that the classic screens' rows and the core's agree. Since Android has no
        // Room store the classic rows come from the core as well (CORE-ONLY-PLAN), so the switch is gone.
        val scope = rememberCoroutineScope()
        var comparison by remember { mutableStateOf<String?>(null) }
        val same = stringResource(R.string.forge_lab_compare_same)
        val unavailable = stringResource(R.string.forge_lab_compare_none)
        val res = LocalContext.current.resources
        TextButton(onClick = {
            scope.launch {
                // The daily rows first, then the workout list: one count over both, naming the first difference.
                val days = viewModel.compareDailyRowsWithCore()
                val workouts = viewModel.compareWorkoutsWithCore()
                val found = if (days == null || workouts == null) null
                    else days.map { listOf(it.day, it.field, it.room, it.core) } +
                         workouts.map { listOf(it.session, it.field, it.room, it.core) }
                comparison = when {
                    found == null -> unavailable
                    found.isEmpty() -> same
                    else -> found.first().let { (where, field, room, core) ->
                        res.getString(R.string.forge_lab_compare_diff, found.size,
                                      res.getString(R.string.forge_join_dot, where,
                                                    res.getString(R.string.forge_join_arrow, res.getString(R.string.forge_join_space, field, room), core)))
                    }
                }
            }
        }) { Text(stringResource(R.string.forge_lab_compare)) }
        comparison?.let { Text(it, style = Forge.type.caption, color = Forge.colors.textSecondary) }
    }
    SettingsCard(title = stringResource(R.string.l10n_settings_screen_health_wellness_93475778),
                 blurb = stringResource(R.string.forge_settings_wellness_detail)) {
        var illnessWatch by remember { mutableStateOf(NoopPrefs.illnessWatch(context)) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_illness_heads_up_97e10035),
                  stringResource(R.string.forge_lab_illness_detail), illnessWatch) {
            illnessWatch = it
            viewModel.setIllnessWatchEnabled(it)
        }
        val profile = remember { ProfileStore.from(context) }
        var cycleHidden by remember { mutableStateOf(NoopPrefs.cycleAwarenessHidden(context)) }
        var cycleTracking by remember { mutableStateOf(NoopPrefs.cycleTracking(context)) }
        if (cycleTracking || cycleOptInApplies(profile.sex)) {
            ToggleRow(stringResource(R.string.l10n_settings_screen_show_cycle_awareness_59709019),
                      stringResource(R.string.forge_lab_cycle_show_detail), !cycleHidden) {
                cycleHidden = !it
                viewModel.setCycleAwarenessHidden(!it)
                if (!it) cycleTracking = false
            }
            if (!cycleHidden) {
                ToggleRow(stringResource(R.string.l10n_settings_screen_cycle_awareness_ffb94783),
                          stringResource(R.string.forge_lab_cycle_detail), cycleTracking) {
                    cycleTracking = it
                    viewModel.setCycleTrackingEnabled(it)
                }
            }
        }
        var hydrationTracking by remember { mutableStateOf(NoopPrefs.hydrationTracking(context)) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_hydration_tracking_579a2b32),
                  stringResource(R.string.forge_lab_hydration_detail), hydrationTracking) {
            hydrationTracking = it
            NoopPrefs.setHydrationTracking(context, it)
        }
        var autoDetectWorkouts by remember { mutableStateOf(NoopPrefs.autoDetectWorkouts(context)) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_auto_detect_workouts_bed4cf2a),
                  stringResource(R.string.forge_lab_autodetect_detail), autoDetectWorkouts) {
            autoDetectWorkouts = it
            NoopPrefs.setAutoDetectWorkouts(context, it)
        }
        var workoutKeepScreenOn by remember {
            mutableStateOf(NoopPrefs.of(context).getBoolean("workoutKeepScreenOn", false))
        }
        ToggleRow(stringResource(R.string.l10n_settings_screen_keep_screen_on_during_a_workout_42d27284),
                  stringResource(R.string.forge_lab_workout_screen_detail), workoutKeepScreenOn) {
            workoutKeepScreenOn = it
            NoopPrefs.of(context).edit().putBoolean("workoutKeepScreenOn", it).apply()
        }
        var liveSessionsBeta by remember { mutableStateOf(LiveSessionPrefs.enabled(context)) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_live_sessions_beta_2ca3a97f),
                  stringResource(R.string.forge_lab_live_sessions_detail), liveSessionsBeta) {
            liveSessionsBeta = it
            LiveSessionPrefs.setEnabled(context, it)
        }
        var stressCheckIn by remember { mutableStateOf(BiofeedbackPrefs.checkInEnabled(context)) }
        var stressAutoNudge by remember { mutableStateOf(BiofeedbackPrefs.autoNudge(context)) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_stress_check_ins_haptic_bf2746ba),
                  stringResource(R.string.forge_lab_stress_detail), stressCheckIn) {
            stressCheckIn = it
            BiofeedbackPrefs.setCheckInEnabled(context, it)
            if (!it) {
                stressAutoNudge = false
                BiofeedbackPrefs.setAutoNudge(context, false)
            }
        }
        if (stressCheckIn) {
            ToggleRow(stringResource(R.string.l10n_settings_screen_offer_a_breath_automatically_6c709dee),
                      stringResource(R.string.forge_lab_stress_nudge_detail), stressAutoNudge) {
                stressAutoNudge = it
                BiofeedbackPrefs.setAutoNudge(context, it)
            }
        }
        var rhythmEnabled by remember { mutableStateOf(RhythmConsent.isEnabled(context)) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_rhythm_experimental_12d357da),
                  stringResource(R.string.forge_lab_rhythm_exp_detail), rhythmEnabled) {
            rhythmEnabled = it
            NoopPrefs.of(context).edit().putBoolean(RhythmConsent.KEY_ENABLED, it).apply()
        }
        var coachSignals by remember { mutableStateOf(NoopPrefs.coachSignals(context)) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_share_on_device_signals_with_the_b3fd747e),
                  stringResource(R.string.forge_lab_coach_signals_detail), coachSignals) {
            coachSignals = it
            NoopPrefs.setCoachSignals(context, it)
        }
    }
    SettingsCard(title = stringResource(R.string.l10n_settings_screen_advanced_4d064726),
                 blurb = stringResource(R.string.forge_settings_advanced_detail)) {
        val advScope = rememberCoroutineScope()
        LinkRow(stringResource(R.string.nav_self_hosted_push),
                stringResource(R.string.push_settings_row_detail)) { onOpen(ForgeSettingsSub.SelfHostedPush) }
        var sleepStagerMethod by remember { mutableStateOf(PuffinExperiment.from(context).sleepStagerMethod) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_sleep_staging_v2_a4176770),
                  stringResource(R.string.forge_lab_sleep_staging_detail), sleepStagerMethod != "v1") {
            val method = if (it) "v2" else "v1"
            sleepStagerMethod = method
            viewModel.setSleepStagerMethod(method)
        }
        var motionAwareWake by remember { mutableStateOf(PuffinExperiment.from(context).motionAwareWake) }
        ToggleRow(stringResource(R.string.l10n_settings_screen_motion_aware_wake_refinement_67a91e47),
                  stringResource(R.string.forge_lab_motion_wake_detail), motionAwareWake) {
            motionAwareWake = it
            PuffinExperiment.from(context).motionAwareWake = it
        }
        var spo2CandidateDisplay by remember { mutableStateOf(NoopPrefs.spo2CandidateDisplay(context)) }
        ToggleRow("Blood Oxygen: strap estimate",
                  stringResource(R.string.forge_lab_spo2_detail), spo2CandidateDisplay) {
            spo2CandidateDisplay = it
            viewModel.setSpo2CandidateDisplay(it)
        }
        var stressPersonalBaseline by remember { mutableStateOf(NoopPrefs.stressPersonalBaseline(context)) }
        ToggleRow("Stress: personal daytime baseline",
                  stringResource(R.string.forge_lab_stress_baseline_detail), stressPersonalBaseline) {
            stressPersonalBaseline = it
            NoopPrefs.setStressPersonalBaseline(context, it)
        }
        Row(Modifier.fillMaxWidth().padding(vertical = ForgeMetrics.space2),
            horizontalArrangement = Arrangement.spacedBy(ForgeMetrics.space2)) {
            TextButton(onClick = {
                advScope.launch {
                    RawSensorExport.export(context, viewModel.repo, viewModel.activeStrapId)
                }
            }) { Text(stringResource(R.string.l10n_settings_screen_export_raw_sensor_data_csv_a171b81e), color = Forge.colors.accent) }
            TextButton(onClick = {
                viewModel.ble.buzzTimeNow(is24h = com.noop.ui.ClockPrefs.uses24Hour(context))
            }) { Text(stringResource(R.string.l10n_settings_screen_buzz_the_time_on_your_strap_06fc879d), color = Forge.colors.accent) }
        }
        TrendsReportExportSection(viewModel)
    }
}
}

@Composable
private fun AboutSection(onOpen: (ForgeSettingsSub) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<UpdateCheck.Result?>(null) }
    var automatic by remember { mutableStateOf(UpdateWatch.isEnabled(context)) }
    Column(verticalArrangement = Arrangement.spacedBy(ForgeMetrics.space1)) {
    SettingsCard(title = null, blurb = null) {
        SettingRow(stringResource(R.string.forge_version, BuildIdentity.uiVersion)) {}
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.l10n_settings_screen_check_automatically_7cd229d2), style = Forge.type.body,
                     color = Forge.colors.text)
                Text(stringResource(R.string.l10n_settings_screen_once_a_day_noop_asks_github_5683aad3),
                     style = Forge.type.caption, color = Forge.colors.textTertiary)
            }
            ToggleCheckbox(checked = automatic, onCheckedChange = { automatic = it; UpdateWatch.setEnabled(context, it) },
)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(enabled = !checking, onClick = {
                checking = true; result = null
                scope.launch { result = UpdateCheck.check(BuildConfig.VERSION_NAME); checking = false }
            }) {
                Text(stringResource(if (checking) R.string.l10n_settings_screen_checking_820d6004
                                    else R.string.l10n_settings_screen_check_for_updates_736b9062),
                     color = Forge.colors.accent)
            }
            Text(
                when (val r = result) {
                    is UpdateCheck.Result.UpToDate -> stringResource(R.string.l10n_settings_screen_you_re_on_the_latest_r_027a82be, r.version)
                    is UpdateCheck.Result.Available -> stringResource(R.string.forge_settings_update_available, r.version)
                    UpdateCheck.Result.Failed -> stringResource(R.string.l10n_settings_screen_couldn_t_check_try_again_b3c885d9)
                    null -> ""
                },
                style = Forge.type.caption, color = Forge.colors.textSecondary, modifier = Modifier.weight(1f),
            )
        }
        (result as? UpdateCheck.Result.Available)?.let { available ->
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(available.url))) }) {
                Text(stringResource(R.string.forge_settings_update_open), color = Forge.colors.accent)
            }
        }
        TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(SOURCE_URL))) }) {
            Text(stringResource(R.string.forge_settings_source), color = Forge.colors.accent)
        }
    }
    SettingsCard(title = null, blurb = null) {
        LinkRow(stringResource(R.string.forge_provider_acknowledgements),
                stringResource(R.string.forge_provider_acknowledgements_detail)) { onOpen(ForgeSettingsSub.Acknowledgements) }
        LinkRow(stringResource(R.string.l10n_settings_screen_what_s_new_4d8dc5fe),
                stringResource(R.string.l10n_settings_screen_recent_changes_and_what_to_expect_3ceb660b)) {
            onOpen(ForgeSettingsSub.WhatsNew)
        }
    }
}
}

/** A labelled row: the label on the left, its control on the right. */
@Composable
internal fun SettingRow(label: String, control: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = ForgeMetrics.minHitTarget), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = Forge.type.body, color = Forge.colors.text, maxLines = 2, overflow = TextOverflow.Ellipsis,
             modifier = Modifier.weight(1f).padding(end = ForgeMetrics.space2))
        control()
    }
}

/** A row that opens something: title over an optional detail line, then a chevron. */
@Composable
internal fun LinkRow(title: String, detail: String?, busy: Boolean = false, onClick: () -> Unit) {
    val colors = Forge.colors
    Row(Modifier.fillMaxWidth().heightIn(min = ForgeMetrics.minHitTarget)
            .clickable(enabled = !busy, role = Role.Button, onClick = onClick)
            .padding(vertical = ForgeMetrics.space2),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = Forge.type.body, color = colors.text)
            if (detail != null) Text(detail, style = Forge.type.caption, color = colors.textSecondary)
        }
        Spacer(Modifier.width(ForgeMetrics.space2))
        if (busy) {
            CircularProgressIndicator(Modifier.size(18.dp), color = colors.textTertiary, strokeWidth = 2.dp)
        } else {
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(18.dp))
        }
    }
}

/** A switch with its title and the line that explains it. */
@Composable
internal fun ToggleRow(title: String, detail: String?, checked: Boolean, enabled: Boolean = true,
                       onChange: (Boolean) -> Unit) {
    // The whole row flips the switch, as a SwiftUI Toggle's label does.
    Row(Modifier.fillMaxWidth().heightIn(min = ForgeMetrics.minHitTarget)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .alpha(if (enabled) 1f else 0.45f)
            .padding(vertical = ForgeMetrics.space1),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = ForgeMetrics.space2), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = Forge.type.body, color = Forge.colors.text)
            if (detail != null) Text(detail, style = Forge.type.caption, color = Forge.colors.textTertiary)
        }
        ToggleCheckbox(checked = checked, onCheckedChange = {}, enabled = enabled, interactive = false)
    }
}

/**
 * A text field in Forge's own colours: the quiet inset grey iOS uses for fields inside a card, not the classic screens'
 * paper tone. A search field on the page itself passes the card surface as [container], so it stands off the canvas.
 */
@Composable
internal fun forgeFieldColors(container: androidx.compose.ui.graphics.Color = Forge.colors.inset) =
    androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = Forge.colors.text,
    unfocusedTextColor = Forge.colors.text,
    disabledTextColor = Forge.colors.textTertiary,
    focusedPlaceholderColor = Forge.colors.textTertiary,
    unfocusedPlaceholderColor = Forge.colors.textTertiary,
    focusedLeadingIconColor = Forge.colors.textSecondary,
    unfocusedLeadingIconColor = Forge.colors.textSecondary,
    cursorColor = Forge.colors.accent,
    focusedBorderColor = Forge.colors.accent,
    unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
    disabledBorderColor = androidx.compose.ui.graphics.Color.Transparent,
    focusedContainerColor = container,
    unfocusedContainerColor = container,
    disabledContainerColor = container,
)


@Composable
internal fun RowDivider() {
    ForgeDivider(topSpacing = ForgeMetrics.space3, bottomSpacing = ForgeMetrics.space3)
}

/** Minus, the value, plus: the iOS stepper the classic Settings mirror. */
@Composable
internal fun Stepper(value: String, enabled: Boolean = true, onMinus: () -> Unit, onPlus: () -> Unit) {
    val colors = Forge.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepButton(Icons.Rounded.Remove, stringResource(R.string.forge_settings_less), enabled, onMinus)
        // An empty value draws the bare pair, as iOS's Stepper does when its label already states the value.
        if (value.isEmpty()) {
            Spacer(Modifier.width(8.dp))
            StepButton(Icons.Rounded.Add, stringResource(R.string.forge_settings_more_step), enabled, onPlus)
            return@Row
        }
        Text(value, style = Forge.type.bodyNumber, color = if (enabled) colors.text else colors.textTertiary,
             textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.widthIn(min = 72.dp).padding(horizontal = 6.dp))
        StepButton(Icons.Rounded.Add, stringResource(R.string.forge_settings_more_step), enabled, onPlus)
    }
}

@Composable
private fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, enabled: Boolean,
                       onClick: () -> Unit) {
    val colors = Forge.colors
    Box(Modifier.size(24.dp).background(colors.inset, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = if (enabled) colors.text else colors.textTertiary,
             modifier = Modifier.size(14.dp))
    }
}

/** A segmented pill: one choice of a few, the chosen one raised. */
@Composable
internal fun <T> Segmented(options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    val colors = Forge.colors
    Row(Modifier.background(colors.inset, RoundedCornerShape(10.dp)).padding(2.dp)) {
        options.forEach { option ->
            val chosen = option == selected
            Text(label(option), style = Forge.type.footnote, color = if (chosen) colors.text else colors.textSecondary,
                 maxLines = 1,
                 modifier = Modifier
                     .background(if (chosen) colors.surface else colors.inset, RoundedCornerShape(8.dp))
                     .clickable(role = Role.RadioButton) { onSelect(option) }
                     .padding(horizontal = 10.dp, vertical = 7.dp))
        }
    }
}


private fun Context.hostingActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
