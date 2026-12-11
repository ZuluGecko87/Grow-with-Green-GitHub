package com.z.grow.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.FilledTonalButton
import com.z.grow.data.DeathReason
import com.z.grow.data.EarnedAchievement
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.z.grow.data.Catalog
import com.z.grow.data.Genetics
import com.z.grow.data.LibraryStrain
import com.z.grow.data.withLibraryStrain
import androidx.compose.ui.res.painterResource
import com.z.grow.R
import com.z.grow.data.GrowData
import com.z.grow.data.GrowEnvironment
import com.z.grow.data.GrowGuides
import com.z.grow.data.GrowStage
import com.z.grow.data.PhotoStore
import com.z.grow.data.Plant
import com.z.grow.data.PlantSource
import com.z.grow.data.PlantType
import com.z.grow.data.TaskKind
import com.z.grow.data.TaskLog
import java.time.LocalDate

@Composable
fun PlantsScreen(data: GrowData, vm: GrowViewModel, onOpen: (Long) -> Unit, onLibrary: () -> Unit) {
    var showArchive by rememberSaveable { mutableStateOf(false) }
    var pendingStage by remember { mutableStateOf<Pair<Plant, GrowStage>?>(null) }
    var editingLog by remember { mutableStateOf<TaskLog?>(null) }
    val plants = if (showArchive) data.archivedPlants else data.activePlants
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun quickLog(plant: Plant, kind: TaskKind) = scope.launch {
        val verb = if (kind == TaskKind.FEED) "Fed" else "Watered"
        if (!vm.quickLog(plant, kind)) {
            snackbar.showSnackbar("${plant.displayName} was already ${verb.lowercase()} today")
            return@launch
        }
        val result = snackbar.showSnackbar("$verb ${plant.displayName}", actionLabel = "Add pH", duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) {
            val today = LocalDate.now().toEpochDay()
            editingLog = vm.data.value.logs.firstOrNull { it.plantId == plant.id && it.epochDay == today && it.kind == kind }
        }
    }

    Scaffold(
        topBar = {
            GrowTopBar("Plants") {
                IconButton(onClick = onLibrary) { Icon(painterResource(R.drawable.ic_library), contentDescription = "Strain library") }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (!showArchive) {
                ExtendedFloatingActionButton(
                    onClick = { onOpen(0) },
                    icon = { Icon(Icons.Filled.Add, null) },
                    text = { Text("Add plant") },
                )
            }
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !showArchive,
                        onClick = { showArchive = false },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                    ) { Text("Active (${data.activePlants.size})") }
                    SegmentedButton(
                        selected = showArchive,
                        onClick = { showArchive = true },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                    ) { Text("Archive (${data.archivedPlants.size})") }
                }
            }
            if (plants.isEmpty()) {
                item {
                    EmptyState(
                        if (showArchive) "No archived plants.\nHarvested and dead plants are kept here with their history."
                        else "No active plants.\nAdd one with its strain, genetics and schedule.",
                    )
                }
            }
            items(plants, key = { it.id }) { plant ->
                PlantCard(
                    plant = plant,
                    environment = data.environment(plant.environmentId),
                    lastPh = data.logsFor(plant.id).firstNotNullOfOrNull { it.ph },
                    badges = data.achievementsFor(plant.id),
                    data = data,
                    onQuickLog = { kind -> quickLog(plant, kind) },
                    onStageChange = { stage ->
                        if (stage.needsDetails) pendingStage = plant to stage
                        else vm.savePlant(plant.movedTo(stage), original = plant)
                    },
                ) { onOpen(plant.id) }
            }
        }
    }

    editingLog?.let { LogEditDialog(it, data, vm) { editingLog = null } }

    pendingStage?.let { (plant, stage) ->
        StageChangeDialog(
            plant = plant,
            target = stage,
            onDismiss = { pendingStage = null },
            onConfirm = {
                vm.savePlant(it, original = plant)
                pendingStage = null
            },
        )
    }
}

@Composable
private fun PlantCard(
    plant: Plant,
    environment: GrowEnvironment?,
    lastPh: Double?,
    badges: List<EarnedAchievement>,
    data: GrowData,
    onQuickLog: (TaskKind) -> Unit,
    onStageChange: (GrowStage) -> Unit,
    onClick: () -> Unit,
) {
    val today = LocalDate.now().toEpochDay()
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            PlantAvatar(plant, size = 72)
            Column(Modifier.weight(1f).padding(start = 16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(plant.displayName, style = MaterialTheme.typography.titleMedium)
                val lineage = listOf(
                    plant.strain.takeIf { it.isNotBlank() && it != plant.displayName },
                    plant.manufacturer.takeIf { it.isNotBlank() },
                ).filterNotNull().joinToString(" · ")
                if (lineage.isNotEmpty()) Text(lineage, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${plant.type.label} · ${plant.genetics.label} · ${plant.source.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StageButton(plant.stage, onStageChange)
                StageStatus(plant, environment, data, today)
                lastPh?.let { Text("Last pH %.1f".format(it), style = MaterialTheme.typography.bodySmall, color = WaterColor) }
                if (plant.stage.isGrowing) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        FilledTonalButton(onClick = { onQuickLog(TaskKind.WATER) }) { Text("💧 Water") }
                        FilledTonalButton(onClick = { onQuickLog(TaskKind.FEED) }) { Text("🧪 Feed") }
                    }
                }
                BadgeRow(badges, Modifier.padding(top = 4.dp))
            }
        }
    }
}

/** Stage-specific progress: grow day and next tasks, drying/curing countdown, or archive details. */
@Composable
private fun StageStatus(plant: Plant, environment: GrowEnvironment?, data: GrowData, today: Long) {
    val small = MaterialTheme.typography.bodySmall
    val accent = MaterialTheme.colorScheme.primary
    when (plant.stage) {
        GrowStage.DRYING, GrowStage.CURING -> {
            val done = plant.stageDoneDay ?: today
            val total = (done - plant.stageStart).coerceAtLeast(1)
            val elapsed = (today - plant.stageStart).coerceIn(0, total)
            val progress = when (plant.stage) {
                GrowStage.DRYING -> "Drying day ${elapsed + 1} of ${plant.dryDays}"
                else -> "Curing week ${elapsed / 7 + 1} of ${plant.cureWeeks}"
            }
            Text(
                if (today >= done) "${plant.stage.label} complete — ready for the next step" else "$progress · done ${formatDay(done)}",
                style = small,
                color = if (today >= done) MilestoneColor else accent,
            )
            LinearProgressIndicator(
                progress = { elapsed.toFloat() / total },
                color = MilestoneColor,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )
        }
        GrowStage.HARVESTED -> Text("Harvested ${formatDay(plant.stageStart)}", style = small, color = accent)
        GrowStage.DEAD -> {
            Text(
                "Died ${formatDay(plant.stageStart)} · ${(plant.deathReason ?: DeathReason.OTHER).label}",
                style = small,
                color = MaterialTheme.colorScheme.error,
            )
            if (plant.deathNotes.isNotBlank()) Text(plant.deathNotes, style = small)
        }
        else -> {
            val day = today - plant.startEpochDay + 1
            val dayLabel = if (day >= 1) "Day $day" else "Starts ${formatDay(plant.startEpochDay)}"
            Text("$dayLabel · ${environment?.name ?: "No environment"}", style = small, color = accent)
            val projection = data.projection(plant)
            val overdue = listOfNotNull(projection.next(TaskKind.WATER), projection.next(TaskKind.FEED))
                .firstOrNull { (day, due) -> day == today && due.overdueDays > 0 }
            if (overdue != null) {
                val (_, due) = overdue
                Text(
                    "${due.kind.label} overdue by ${due.overdueDays} day${if (due.overdueDays == 1) "" else "s"}",
                    style = small,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                )
            }
            val upcoming = listOfNotNull(
                projection.next(TaskKind.WATER)?.let { "Water ${dueLabel(it.first, today)}" },
                projection.next(TaskKind.FEED)?.let { "Feed ${dueLabel(it.first, today)}" },
            ).joinToString(" · ")
            if (upcoming.isNotEmpty()) Text("Next: $upcoming", style = small)
        }
    }
}

@Composable
fun PlantEditScreen(
    id: Long,
    data: GrowData,
    vm: GrowViewModel,
    onDone: () -> Unit,
    /** For a new plant started from the strain library. */
    initialStrain: LibraryStrain? = null,
    onNewJournal: () -> Unit,
    onOpenJournal: (Long) -> Unit,
) {
    val context = LocalContext.current
    val location = vm.settings.collectAsStateWithLifecycle().value.location
    var form by remember {
        mutableStateOf(if (id == 0L) Plant().let { p -> initialStrain?.let { p.withLibraryStrain(it).copy(name = it.name) } ?: p } else null)
    }
    var browsingLibrary by remember { mutableStateOf(false) }
    var original by remember { mutableStateOf<Plant?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var editingLog by remember { mutableStateOf<TaskLog?>(null) }
    var stageDialog by remember { mutableStateOf<GrowStage?>(null) }
    var editingLocation by remember { mutableStateOf(false) }
    LaunchedEffect(id) {
        if (id != 0L) {
            val loaded = vm.plant(id) ?: Plant()
            original = loaded
            form = loaded
        }
    }

    /** Deletes a profile photo picked in this session that won't be kept. */
    fun dropUnsavedPhoto(fileName: String?) {
        if (fileName != null && fileName != original?.photoFileName) PhotoStore.delete(context, listOf(fileName))
    }
    val picker = rememberPhotoPicker(maxItems = 1) { names ->
        val current = form ?: return@rememberPhotoPicker
        dropUnsavedPhoto(current.photoFileName)
        form = current.copy(photoFileName = names.first())
    }
    val discard = {
        dropUnsavedPhoto(form?.photoFileName)
        onDone()
    }
    BackHandler(onBack = discard)
    // Hoisted so the form keeps its scroll position while the strain library covers it.
    val formScroll = rememberScrollState()

    if (browsingLibrary) {
        StrainLibraryPicker(
            vm = vm,
            environment = form?.let { data.environment(it.environmentId) },
            onPick = { picked ->
                form = form?.let { p -> p.withLibraryStrain(picked).let { if (it.name.isBlank()) it.copy(name = picked.name) else it } }
                browsingLibrary = false
            },
            onDismiss = { browsingLibrary = false },
        )
        return
    }

    Scaffold(
        topBar = {
            GrowTopBar(if (id == 0L) "New plant" else "Edit plant", onBack = discard) {
                if (id != 0L) {
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Filled.Delete, "Delete plant") }
                }
            }
        },
    ) { padding ->
        val f = form
        if (f == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(formScroll)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                PlantAvatar(f, size = 132)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
                    OutlinedButton(onClick = picker.takePhoto) { Text("Take photo") }
                    OutlinedButton(onClick = picker.choose) { Text("Choose photo") }
                }
                if (id != 0L) {
                    Text(
                        "Each new profile photo is saved to the journal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            SectionTitle("Plant")
            OutlinedTextField(
                value = f.name,
                onValueChange = { form = f.copy(name = it) },
                label = { Text("Plant name") },
                placeholder = { Text("e.g. Big Bertha") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            DropdownField("Plant type", PlantType.entries, f.type, { it.label }) { form = f.copy(type = it) }

            SectionTitle("Genetics")
            SuggestField(
                label = "Manufacturer / breeder",
                value = f.manufacturer,
                suggestions = Catalog.manufacturers(f.type),
                onValueChange = { form = f.copy(manufacturer = it) },
                placeholder = "Pick one or type your own",
            )
            SuggestField(
                label = "Strain / variety",
                value = f.strain,
                suggestions = Catalog.strains(
                    type = f.type,
                    manufacturer = f.manufacturer,
                    userStrains = data.plants
                        .filter { it.id != f.id && it.manufacturer.trim().equals(f.manufacturer.trim(), ignoreCase = true) }
                        .map { it.strain },
                ),
                onValueChange = { form = f.copy(strain = it) },
                placeholder = "Pick one or type your own",
            )
            OutlinedButton(onClick = { browsingLibrary = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(painterResource(R.drawable.ic_library), contentDescription = null)
                Text("Browse strain library", Modifier.padding(start = 8.dp))
            }
            DropdownField("Genetics", Genetics.entries, f.genetics, { it.label }) { form = f.copy(genetics = it) }
            DropdownField("Started from", PlantSource.entries, f.source, { it.label }) { form = f.copy(source = it) }
            val environment = data.environment(f.environmentId)
            val guide = remember(f.type, f.strain, f.genetics, f.source, f.manufacturer, environment, location) {
                GrowGuides.forPlant(f, environment, location)
            }
            GrowGuideCard(guide, onSetLocation = { editingLocation = true })

            SectionTitle("Grow")
            DropdownField(
                label = "Environment",
                options = listOf<GrowEnvironment?>(null) + data.environments,
                selected = data.environment(f.environmentId),
                optionLabel = { it?.let { env -> "${env.name} (${env.type.label})" } ?: "None" },
            ) { form = f.copy(environmentId = it?.id) }
            DropdownField("Stage", GrowStage.entries, f.stage, { it.label }) { stage ->
                when {
                    stage == f.stage -> Unit
                    stage.needsDetails -> stageDialog = stage
                    else -> form = f.movedTo(stage)
                }
            }
            if (!f.stage.isGrowing) {
                DateField("${f.stage.label} since", f.stageStart) { form = f.copy(stageStartEpochDay = it) }
                StageDetailsFields(f) { form = it }
            }
            DateField("Start date", f.startEpochDay) { form = f.copy(startEpochDay = it) }

            SectionTitle("Schedule")
            DayStepper("Water", f.waterEveryDays, { form = f.copy(waterEveryDays = it) })
            DayStepper("Feed nutrients", f.feedEveryDays, { form = f.copy(feedEveryDays = it) })
            Text(
                "Each logged watering restarts the countdown, so watering early or late moves the schedule. Missed waterings show as overdue. On feed days the plant gets the environment's nutrient mix.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Reminders for this plant", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Included in the daily reminder (turn it on in Settings).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = f.remindersEnabled, onCheckedChange = { form = f.copy(remindersEnabled = it) })
            }

            OutlinedTextField(
                value = f.notes,
                onValueChange = { form = f.copy(notes = it) },
                label = { Text("Notes") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    vm.savePlant(f, original)
                    onDone()
                },
                enabled = f.name.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Save plant") }

            if (id != 0L) PlantHistory(id, data, onNewJournal, onOpenJournal, onEditLog = { editingLog = it })
        }
    }

    editingLog?.let { LogEditDialog(it, data, vm) { editingLog = null } }

    if (editingLocation) {
        LocationDialog(location, onChange = { picked -> vm.updateSettings { it.copy(location = picked) } }, onDismiss = { editingLocation = false })
    }

    val current = form
    val target = stageDialog
    if (current != null && target != null) {
        StageChangeDialog(
            plant = current,
            target = target,
            onDismiss = { stageDialog = null },
            onConfirm = {
                form = it
                stageDialog = null
            },
        )
    }

    if (confirmDelete) {
        ConfirmDeleteDialog(
            what = "this plant",
            onConfirm = {
                form?.let { vm.deletePlant(it) }
                confirmDelete = false
                onDone()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun PlantHistory(
    plantId: Long,
    data: GrowData,
    onNewJournal: () -> Unit,
    onOpenJournal: (Long) -> Unit,
    onEditLog: (TaskLog) -> Unit,
) {
    val timeline = data.timeline(plantId)
    SectionTitle("History")
    val phs = data.logsFor(plantId).mapNotNull { it.ph }.take(5)
    if (phs.isNotEmpty()) {
        Text(
            "Average pH (last ${phs.size}): %.1f".format(phs.average()),
            style = MaterialTheme.typography.bodyMedium,
            color = WaterColor,
        )
    }
    OutlinedButton(onClick = onNewJournal, modifier = Modifier.fillMaxWidth()) { Text("Add journal entry for this plant") }
    if (timeline.isEmpty()) {
        Text("Nothing logged yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    timeline.take(30).forEach { TimelineCard(it, data, onOpenEntry = onOpenJournal, onEditLog = onEditLog) }
    if (timeline.size > 30) {
        Text(
            "Showing the latest 30. See the Journal tab for everything.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Shows the current stage; tapping it picks a new one without opening the editor. */
@Composable
private fun StageButton(stage: GrowStage, onChange: (GrowStage) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        AssistChip(
            onClick = { open = true },
            label = { Text(stage.label) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Change stage") },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                trailingIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            GrowStage.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    leadingIcon = if (option == stage) ({ Icon(Icons.Filled.Check, contentDescription = null) }) else null,
                    onClick = {
                        open = false
                        if (option != stage) onChange(option)
                    },
                )
            }
        }
    }
}

private fun dueLabel(day: Long, today: Long) = when (day - today) {
    0L -> "today"
    1L -> "tomorrow"
    else -> formatDay(day)
}
