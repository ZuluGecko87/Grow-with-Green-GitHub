package com.z.grow.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.z.grow.data.Catalog
import com.z.grow.data.GrowEnvironment
import com.z.grow.data.LibraryStrain
import com.z.grow.data.StrainLibrary

/** The Library tab: browse and research strains, and start a plant from one. */
@Composable
fun StrainLibraryScreen(vm: GrowViewModel, onStartPlant: (LibraryStrain) -> Unit) {
    StrainLibraryBrowser(vm, environment = null, useLabel = "Start a plant with this strain", onUse = onStartPlant, onClose = null)
}

/**
 * The strain library in place of the plant editor's form, which keeps its unsaved edits.
 * (Not a dialog: dialog windows don't get the navigation bar insets, so the end of the list
 * would sit under the navigation bar.) Recommendations are worked out for the plant's [environment].
 */
@Composable
fun StrainLibraryPicker(vm: GrowViewModel, environment: GrowEnvironment?, onPick: (LibraryStrain) -> Unit, onDismiss: () -> Unit) {
    StrainLibraryBrowser(vm, environment, useLabel = "Use this strain", onUse = onPick, onClose = onDismiss)
}

/**
 * Breeders (Generic first), then a breeder's strains, then one strain's recommendations.
 * Searching from the breeder list searches every breeder at once.
 */
@Composable
private fun StrainLibraryBrowser(
    vm: GrowViewModel,
    environment: GrowEnvironment?,
    useLabel: String,
    onUse: (LibraryStrain) -> Unit,
    /** Leaves the library from its first page; null when it's a tab, which has nowhere to go back to. */
    onClose: (() -> Unit)?,
) {
    var breeder by rememberSaveable { mutableStateOf<String?>(null) }
    var strainBreeder by rememberSaveable { mutableStateOf<String?>(null) }
    var strainName by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val selected = strainBreeder?.let { b -> strainName?.let { LibraryStrain(b, it) } }

    val back: () -> Unit = {
        when {
            selected != null -> {
                strainBreeder = null
                strainName = null
            }
            breeder != null -> {
                breeder = null
                query = ""
            }
            else -> onClose?.invoke()
        }
    }
    val atStart = selected == null && breeder == null
    BackHandler(enabled = !atStart || onClose != null, onBack = back)

    val title = when {
        selected != null -> selected.name
        breeder != null -> breeder!!
        else -> "Strain library"
    }
    val tabRoot = atStart && onClose == null
    Scaffold(
        topBar = { GrowTopBar(if (tabRoot) "Library" else title, onBack = if (tabRoot) null else back) },
        // As a tab, the tab bar below already keeps content clear of the navigation bar.
        contentWindowInsets = if (onClose == null) WindowInsets(0) else ScaffoldDefaults.contentWindowInsets,
    ) { padding ->
        if (selected != null) {
            StrainDetail(vm, selected, environment, useLabel, { onUse(selected) }, Modifier.padding(padding).consumeWindowInsets(padding))
            return@Scaffold
        }
        val currentBreeder = breeder
        val browsingBreeders = currentBreeder == null && query.isBlank()
        val results = remember(query, currentBreeder) { if (browsingBreeders) emptyList() else StrainLibrary.search(query, currentBreeder) }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(if (currentBreeder == null) "Search all strains" else "Search $currentBreeder") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Clear, contentDescription = "Clear search") }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (browsingBreeders) {
                item {
                    Text(
                        "Pick a breeder, or Generic for well-known strains, to see recommendations for growing, feeding, watering, harvest and curing.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(StrainLibrary.breeders, key = { it.name }) { b ->
                    LibraryRow(
                        title = b.name,
                        subtitle = if (b.name == Catalog.GENERIC) "${b.strainCount} well-known strains, any breeder" else "${b.strainCount} strains",
                    ) {
                        breeder = b.name
                        query = ""
                    }
                }
            } else {
                if (results.isEmpty()) {
                    item {
                        Text(
                            "No strains match \"${query.trim()}\". You can still type any strain into the plant's Strain field.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 16.dp),
                        )
                    }
                }
                items(results, key = { "${it.breeder}/${it.name}" }) { s ->
                    LibraryRow(
                        title = s.name,
                        subtitle = if (currentBreeder == null) "${s.breeder} · ${s.label}" else s.label,
                    ) {
                        strainBreeder = s.breeder
                        strainName = s.name
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryRow(title: String, subtitle: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun StrainDetail(
    vm: GrowViewModel,
    strain: LibraryStrain,
    environment: GrowEnvironment?,
    useLabel: String,
    onUse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val location = vm.settings.collectAsStateWithLifecycle().value.location
    var editingLocation by remember { mutableStateOf(false) }
    val guide = remember(strain, environment, location) { StrainLibrary.guide(strain, environment, location) }
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            if (strain.isGeneric) "Well-known strain · seeds from many breeders" else "From ${strain.breeder}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onUse, modifier = Modifier.fillMaxWidth()) { Text(useLabel) }
        environment?.let {
            Text(
                "Feeding and watering advice is for ${it.name} (${it.medium.label.lowercase()}).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val description = remember(strain) { strain.description }
        StrainProfileCard(strain.name, description, alwaysExpanded = true)
        GrowGuideCard(guide, onSetLocation = { editingLocation = true }, alwaysExpanded = true)
    }
    if (editingLocation) {
        LocationDialog(location, onChange = { picked -> vm.updateSettings { it.copy(location = picked) } }, onDismiss = { editingLocation = false })
    }
}
