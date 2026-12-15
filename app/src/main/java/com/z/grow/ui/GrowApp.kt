package com.z.grow.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import android.net.Uri
import com.z.grow.data.LibraryStrain
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.z.grow.R

private enum class Tab(val route: String, val label: String) {
    CALENDAR("calendar", "Calendar"),
    PLANTS("plants", "Plants"),
    LIBRARY("library", "Library"),
    JOURNAL("journal", "Journal"),
    ENVIRONMENTS("environments", "Spaces"),
}

/** Opens a screen; a double tap won't stack a second copy of it. */
private fun NavController.open(route: String) = navigate(route) { launchSingleTop = true }

@Composable
fun GrowApp(vm: GrowViewModel = viewModel()) {
    val nav = rememberNavController()
    val data by vm.data.collectAsStateWithLifecycle()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val unlocks = remember { mutableStateListOf<GrowViewModel.Unlock>() }
    LaunchedEffect(vm) { vm.unlocked.collect { unlocks.add(it) } }
    unlocks.firstOrNull()?.let { unlock ->
        AchievementUnlockedDialog(unlock, onDismiss = { unlocks.removeAt(0) })
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (Tab.entries.any { it.route == route }) {
                TabBar(route) { tab ->
                    nav.navigate(tab.route) {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = Tab.CALENDAR.route, modifier = Modifier.padding(padding)) {
            composable(Tab.CALENDAR.route) {
                CalendarScreen(
                    data = data,
                    vm = vm,
                    onAddEnvironment = { nav.open("environment/0") },
                    onAddPlant = { nav.open("plant/0") },
                    onOpenJournal = { nav.open("journal/$it") },
                    onNewJournal = { day -> nav.open("journal/0?day=$day") },
                    onSettings = { nav.open("settings") },
                    onAchievements = { nav.open("achievements") },
                )
            }
            composable(Tab.PLANTS.route) {
                PlantsScreen(data, vm, onOpen = { nav.open("plant/$it") })
            }
            composable(Tab.JOURNAL.route) {
                JournalScreen(data, vm, onOpen = { nav.open("journal/$it") }, onNew = { nav.open("journal/0") })
            }
            composable(Tab.ENVIRONMENTS.route) {
                EnvironmentsScreen(data, onOpen = { nav.open("environment/$it") })
            }
            composable(
                "plant/{id}?breeder={breeder}&strain={strain}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("breeder") {
                        type = NavType.StringType
                        nullable = true
                    },
                    navArgument("strain") {
                        type = NavType.StringType
                        nullable = true
                    },
                ),
            ) {
                val args = requireNotNull(it.arguments)
                val id = args.getLong("id")
                val breeder = args.getString("breeder")
                val strain = args.getString("strain")
                PlantEditScreen(
                    id = id,
                    initialStrain = if (breeder != null && strain != null) LibraryStrain(breeder, strain) else null,
                    data = data,
                    vm = vm,
                    onDone = { nav.popBackStack() },
                    onNewJournal = { nav.open("journal/0?plant=$id") },
                    onOpenJournal = { entryId -> nav.open("journal/$entryId") },
                )
            }
            composable("environment/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                EnvironmentEditScreen(it.arguments?.getLong("id") ?: 0L, vm, onDone = { nav.popBackStack() })
            }
            composable(
                "journal/{id}?day={day}&plant={plant}",
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("day") {
                        type = NavType.LongType
                        defaultValue = Long.MIN_VALUE
                    },
                    navArgument("plant") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                ),
            ) {
                val args = requireNotNull(it.arguments)
                JournalEditScreen(
                    id = args.getLong("id"),
                    initialDay = args.getLong("day").takeIf { day -> day != Long.MIN_VALUE },
                    initialPlantId = args.getLong("plant").takeIf { plant -> plant != 0L },
                    data = data,
                    vm = vm,
                    onDone = { nav.popBackStack() },
                )
            }
            composable(Tab.LIBRARY.route) {
                StrainLibraryScreen(
                    vm = vm,
                    onStartPlant = { s -> nav.open("plant/0?breeder=${Uri.encode(s.breeder)}&strain=${Uri.encode(s.name)}") },
                )
            }
            composable("achievements") {
                AchievementsScreen(data, onBack = { nav.popBackStack() })
            }
            composable("settings") {
                SettingsScreen(vm, onBack = { nav.popBackStack() })
            }
        }
    }
}

/**
 * An iOS-style tab bar: flat, with a hairline on top, small labels under the icons, and the
 * selected tab tinted green rather than highlighted.
 */
@Composable
private fun TabBar(route: String?, onSelect: (Tab) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth().navigationBarsPadding().height(54.dp).selectableGroup()) {
                Tab.entries.forEach { tab ->
                    val selected = route == tab.route
                    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelect(tab) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        val icon = Modifier.size(26.dp)
                        when (tab) {
                            Tab.CALENDAR -> Icon(Icons.Filled.DateRange, null, icon, tint = color)
                            Tab.PLANTS -> Icon(painterResource(R.drawable.ic_sprout), null, icon, tint = color)
                            Tab.LIBRARY -> Icon(painterResource(R.drawable.ic_library), null, icon, tint = color)
                            Tab.JOURNAL -> Icon(Icons.Filled.Edit, null, icon, tint = color)
                            Tab.ENVIRONMENTS -> Icon(Icons.Filled.Home, null, icon, tint = color)
                        }
                        Text(tab.label, style = MaterialTheme.typography.labelSmall, color = color, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
    }
}
