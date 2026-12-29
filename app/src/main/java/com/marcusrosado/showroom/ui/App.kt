package com.marcusrosado.showroom.ui

import android.app.UiModeManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.marcusrosado.showroom.Catalog
import com.marcusrosado.showroom.Element
import com.marcusrosado.showroom.Tab
import com.marcusrosado.showroom.data.Brightness
import com.marcusrosado.showroom.data.ColorStore
import com.marcusrosado.showroom.data.People
import com.marcusrosado.showroom.data.Updates
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** How the browser shows a tab. */
enum class Look { Gallery, List }

/** What was asked for: an element, and the specimen on its page if it was found by that name. */
data class Pick(val element: Element, val specimen: String? = null, val from: Rect? = null)

@Composable
fun App(
    colors: ColorStore, people: People, updates: Updates, intro: IntroStore, wanted: String?, arrived: () -> Boolean, onOpened: () -> Unit,
) {
    val choice by colors.choice.collectAsStateWithLifecycle()
    val shots by people.shots.collectAsStateWithLifecycle()

    LifecycleResumeEffect(people) {
        people.refresh()
        onPauseOrDispose { }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(updates, lifecycle) { lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) { updates.keepLooking() } }
    // The logo comes before any of this code, in the brightness Android knows of.
    val context = LocalContext.current
    LaunchedEffect(choice.brightness) {
        context.getSystemService(UiModeManager::class.java).setApplicationNightMode(
            when (choice.brightness) {
                Brightness.System -> UiModeManager.MODE_NIGHT_AUTO
                Brightness.Light -> UiModeManager.MODE_NIGHT_NO
                Brightness.Dark -> UiModeManager.MODE_NIGHT_YES
            },
        )
    }

    ShowroomTheme(choice) {
        CompositionLocalProvider(LocalPeople provides shots) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.page) {
                Rooms(colors, people, updates, intro, wanted, arrived, onOpened)
            }
        }
    }
}

private val PicksSaver: Saver<androidx.compose.runtime.snapshots.SnapshotStateMap<Tab, String>, Any> = listSaver(
    save = { map -> map.flatMap { listOf(it.key.name, it.value) } },
    restore = { flat ->
        mutableStateMapOf<Tab, String>().apply { flat.chunked(2).forEach { (tab, id) -> tabNamed(tab)?.let { put(it, id) } } }
    },
)

// Android hands what an older version saved to the version that replaced it, so a tab is kept by
// name: one that is gone would crash the app as an enum.
private val TabSaver: Saver<MutableState<Tab>, String> = Saver(
    save = { it.value.name },
    restore = { mutableStateOf(tabNamed(it) ?: Tab.entries.first()) },
)

private fun tabNamed(name: String): Tab? = Tab.entries.firstOrNull { it.name == name }

@Composable
private fun Rooms(
    colors: ColorStore, people: People, updates: Updates, intro: IntroStore, wanted: String?, arrived: () -> Boolean, onOpened: () -> Unit,
) {
    val plan = rememberPlan()
    var tab by rememberSaveable(saver = TabSaver) { mutableStateOf(Tab.Controls) }
    var open by rememberSaveable { mutableStateOf(false) }
    var look by rememberSaveable { mutableStateOf(Look.Gallery) }
    var coloring by rememberSaveable { mutableStateOf(false) }
    var about by rememberSaveable { mutableStateOf(false) }
    // Not over an element that something else asked for.
    val first = rememberSaveable { !intro.seen && wanted == null }
    // The page the intro was opened at, while it is.
    var introduced by rememberSaveable { mutableStateOf(if (first) 0 else null) }
    // The page and the number of the example whose code is open.
    var coded by rememberSaveable { mutableStateOf<Pair<String, Int>?>(null) }
    val offer by updates.offer.collectAsStateWithLifecycle()
    val picks = rememberSaveable(saver = PicksSaver) { mutableStateMapOf() }
    // A page left open in a tab that an update took away has nothing to go back to.
    if (open && picks[tab] == null) open = false
    var focus by remember { mutableStateOf<String?>(null) }
    var origin by remember { mutableStateOf<Rect?>(null) }
    var follow by remember { mutableStateOf<String?>(null) }
    // Goes up with everything that is picked, so a page can tell a new visit from the phone being turned.
    var visit by rememberSaveable { mutableIntStateOf(0) }

    val shown = Catalog.byId[picks[tab]] ?: Catalog.elements(tab).first()
    val pick: (Pick) -> Unit = {
        tab = Catalog.tabOf(it.element)
        picks[tab] = it.element.id
        focus = it.specimen
        origin = it.from
        // Without a place it came from, it was not tapped in the list.
        follow = it.element.id.takeIf { _ -> it.from == null }
        visit++
        open = true
    }

    LaunchedEffect(wanted) {
        Catalog.byId[wanted ?: return@LaunchedEffect]?.let { pick(Pick(it)) }
        onOpened()
    }

    // Back from any other tab comes home first. The detail's own back sits on top of this one.
    BackHandler(enabled = tab != Tab.Controls && !(open && !plan.two)) { tab = Tab.Controls; open = false }

    val goTo: (Tab) -> Unit = { if (it != tab) { tab = it; open = false; focus = null; visit++ } }
    val pages = rememberSaveableStateHolder()
    val motion = MaterialTheme.motionScheme

    Shell(
        plan = plan,
        open = open,
        origin = origin,
        onClose = { open = false },
        nav = {
            if (plan.rail) {
                WideNavigationRail(
                    colors = WideNavigationRailDefaults.colors(containerColor = MaterialTheme.colorScheme.page),
                    arrangement = Arrangement.Center,
                ) {
                    Tab.entries.forEach { t ->
                        WideNavigationRailItem(
                            selected = t == tab,
                            onClick = { goTo(t) },
                            icon = { Sym(if (t == tab) t.iconFill else t.icon) },
                            label = { Text(t.label) },
                            railExpanded = false,
                        )
                    }
                }
            } else {
                ShortNavigationBar(containerColor = MaterialTheme.colorScheme.page) {
                    Tab.entries.forEach { t ->
                        ShortNavigationBarItem(
                            selected = t == tab,
                            onClick = { goTo(t) },
                            icon = { Sym(if (t == tab) t.iconFill else t.icon) },
                            label = {
                                // One line at every text size.
                                Text(
                                    t.label, maxLines = 1, softWrap = false,
                                    autoSize = TextAutoSize.StepBased(8.sp, LocalTextStyle.current.fontSize, 0.5.sp),
                                )
                            },
                        )
                    }
                }
            }
        },
        list = {
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), initialScale = 0.96f)) togetherWith
                        fadeOut(motion.fastEffectsSpec())
                },
                label = "tab",
            ) { t ->
                pages.SaveableStateProvider(t.name) {
                    Browser(
                        tab = t,
                        look = look,
                        onLook = { look = it },
                        selected = if (plan.two) shown.id else null,
                        wide = plan.rail,
                        covered = (open && !plan.two) || introduced != null,
                        follow = follow,
                        onFollowed = { follow = null },
                        onPick = pick,
                        onColors = { coloring = true },
                        onAbout = { about = true },
                    )
                }
            }
        },
        detail = {
            CompositionLocalProvider(LocalBack provides if (plan.two) null else ({ open = false })) {
                AnimatedContent(
                    targetState = shown,
                    contentKey = { it.id },
                    transitionSpec = {
                        if (!plan.two && !open) {
                            fadeIn(androidx.compose.animation.core.snap()) togetherWith fadeOut(androidx.compose.animation.core.snap())
                        } else {
                            (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), initialScale = 0.94f)) togetherWith
                                fadeOut(motion.fastEffectsSpec())
                        }
                    },
                    label = "detail",
                ) { element ->
                    pages.SaveableStateProvider(element.id) {
                        ElementScreen(
                            element = element,
                            focus = focus.takeIf { element == shown },
                            visit = visit.takeIf { element == shown },
                            onColors = { coloring = true },
                            onPick = { pick(Pick(it)) },
                            onCode = { coded = element.id to it.index },
                        )
                    }
                }
            }
        },
    )

    if (coloring) ColorSheet(colors, plan.seam, onDismiss = { coloring = false })
    coded?.let { (id, index) ->
        val element = Catalog.byId[id]
        val specimen = element?.specimens?.firstOrNull { it.index == index }
        if (specimen != null) CodeSheet(element, specimen, plan.seam, onDismiss = { coded = null })
    }
    if (about) About(
        updates, plan.seam, photos = people.allowed,
        onIntro = { about = false; introduced = it }, onDismiss = { about = false },
    )
    introduced?.let { start ->
        val opening = remember { first && !intro.seen }
        Overlay(origin = null, onClosed = { introduced = null }, first = opening) {
            Intro(people, plan.seam, start, opening, arrived, onDone = intro::done)
        }
    }

    // A sheet has a window of its own, over the page an update opens.
    LaunchedEffect(offer?.release) { if (offer != null) { coloring = false; about = false; coded = null } }
    // Skipping empties the offer at once, and the page still has to draw itself on its way out.
    var last by remember { mutableStateOf(offer) }
    if (offer != null) last = offer
    if (introduced == null) last?.let { shownOffer ->
        key(shownOffer.release.version) {
            Overlay(origin = null, onClosed = { updates.notNow(); last = null }) { UpdatePage(shownOffer, updates, plan.seam) }
        }
    }
}
