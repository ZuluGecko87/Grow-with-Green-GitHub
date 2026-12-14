package com.z.grow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.z.grow.data.GrowLocation
import com.z.grow.data.HardinessZone
import com.z.grow.data.Locations
import java.time.LocalDate
import java.time.MonthDay
import kotlin.math.abs

private const val NOT_SET = "Not set"
private const val CUSTOM = "Custom location…"
private const val CUSTOM_NAME = "My garden"

fun GrowLocation.describe(): String {
    val lat = "%.1f° %s".format(abs(latitude), if (southern) "S" else "N")
    val last = lastFrost
    val first = firstFrost
    val parts = listOfNotNull(
        lat,
        zone?.let { "Zone ${it.label}" },
        if (last == null || first == null) "frost-free" else "last frost ~${formatMonthDay(last)} · first frost ~${formatMonthDay(first)}",
        "damp autumns".takeIf { humidAutumn },
    )
    return parts.joinToString(" · ")
}

private fun defaultFrosts(southern: Boolean): Pair<MonthDay, MonthDay> =
    if (southern) MonthDay.of(10, 1) to MonthDay.of(4, 30) else MonthDay.of(5, 1) to MonthDay.of(10, 15)

/** Picks the outdoor location used for sowing dates: a preset region or the user's own figures. */
@Composable
fun LocationSettings(location: GrowLocation?, onChange: (GrowLocation?) -> Unit) {
    val preset = Locations.presetFor(location)
    var custom by rememberSaveable { mutableStateOf(location != null && preset == null) }
    val options = listOf(NOT_SET) + Locations.presets.map { it.name } + CUSTOM
    val selected = when {
        custom -> CUSTOM
        location == null -> NOT_SET
        else -> preset?.name ?: CUSTOM
    }
    DropdownField("Where you grow", options, selected, { it }) { choice ->
        when (choice) {
            NOT_SET -> {
                custom = false
                onChange(null)
            }
            CUSTOM -> {
                custom = true
                // Start from the current region's figures so only what differs needs changing.
                val base = location ?: defaultFrosts(false).let { (last, first) -> GrowLocation(CUSTOM_NAME, 45.0, last, first) }
                onChange(base.copy(name = if (preset != null) CUSTOM_NAME else base.name))
                // Zones and the damp-autumn setting carry over, so a preset can be fine-tuned.
            }
            else -> {
                custom = false
                onChange(Locations.presets.first { it.name == choice })
            }
        }
    }
    if (location != null && !location.southern && !location.tropical) ZoneField(location, preset, onChange)
    if (custom && location != null) CustomLocationFields(location, onChange)
    location?.let {
        Text(it.describe(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
    }
}

/**
 * Optional USDA hardiness zone: sets frost dates from the zone, on top of a preset region (which
 * keeps its latitude and damp-autumn setting) or a custom location.
 */
@Composable
private fun ZoneField(location: GrowLocation, preset: GrowLocation?, onChange: (GrowLocation) -> Unit) {
    val options = listOf<HardinessZone?>(null) + HardinessZone.entries
    DropdownField(
        "USDA hardiness zone (optional)",
        options,
        location.zone,
        { zone -> zone?.let { "Zone ${it.label}" + if (it.frostFree) " · frost-free" else " · last frost ~${formatMonthDay(it.lastFrost!!)}, first ~${formatMonthDay(it.firstFrost!!)}" } ?: if (preset != null) "Region average" else "Not set" },
    ) { zone ->
        onChange(
            when {
                zone != null -> location.copy(zone = zone, lastFrost = zone.lastFrost, firstFrost = zone.firstFrost)
                // Back to the region's own frost dates.
                preset != null -> preset
                else -> location.copy(zone = null)
            },
        )
    }
    Text(
        "Look up your zone by ZIP code at planthardiness.ars.usda.gov. It sets average frost dates for your zone; " +
            "for exact dates, choose Custom location and enter your own.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun CustomLocationFields(location: GrowLocation, onChange: (GrowLocation) -> Unit) {
    var latitudeText by rememberSaveable { mutableStateOf("%.1f".format(abs(location.latitude))) }
    val parsed = latitudeText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..66.0 }
    // Frost dates put aside while frost-free is on: (southern, last frost, first frost).
    var setAsideFrosts by rememberSaveable { mutableStateOf<Triple<Boolean, MonthDay, MonthDay>?>(null) }

    OutlinedTextField(
        value = location.name,
        onValueChange = { onChange(location.copy(name = it)) },
        label = { Text("Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = latitudeText,
            onValueChange = { text ->
                latitudeText = text
                text.replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..66.0 }?.let { value ->
                    onChange(location.copy(latitude = if (location.southern) -value else value))
                }
            },
            label = { Text("Latitude (°)") },
            isError = parsed == null,
            supportingText = { Text(if (parsed == null) "Enter 0 to 66" else "From any map app") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        SegmentedControl(
            options = listOf(false, true),
            selected = location.southern,
            label = { south -> if (south) "South" else "North" },
            modifier = Modifier.weight(1f).padding(start = 12.dp),
        ) { south ->
            if (location.southern != south) {
                val (last, first) = defaultFrosts(south)
                onChange(
                    location.copy(
                        latitude = -location.latitude,
                        lastFrost = location.lastFrost?.let { last },
                        firstFrost = location.firstFrost?.let { first },
                    ),
                )
            }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Frost-free", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Turn on if it rarely or never freezes where you grow.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        GrowSwitch(
            checked = location.frostFree,
            onCheckedChange = { on ->
                if (on) {
                    val last = location.lastFrost
                    val first = location.firstFrost
                    if (last != null && first != null) setAsideFrosts = Triple(location.southern, last, first)
                    onChange(location.copy(lastFrost = null, firstFrost = null, zone = null))
                } else {
                    // Bring back the dates set before frost-free was turned on, if the hemisphere hasn't changed.
                    val (last, first) = setAsideFrosts
                        ?.takeIf { it.first == location.southern }
                        ?.let { it.second to it.third }
                        ?: defaultFrosts(location.southern)
                    onChange(location.copy(lastFrost = last, firstFrost = first, zone = null))
                }
            },
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Heavy dew or damp autumns", style = MaterialTheme.typography.bodyLarge)
            Text(
                "Turn on if dew, fog or rain soak plants in the weeks before the first frost. Adds bud-rot advice and favours faster, mould-resistant strains.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        GrowSwitch(checked = location.humidAutumn, onCheckedChange = { onChange(location.copy(humidAutumn = it)) })
    }
    val last = location.lastFrost
    val first = location.firstFrost
    if (last != null && first != null) {
        val year = LocalDate.now().year
        val format = { day: Long -> formatGuideDay(LocalDate.ofEpochDay(day)) }
        DateField("Average last spring frost", last.atYear(year).toEpochDay(), format) {
            onChange(location.copy(lastFrost = MonthDay.from(LocalDate.ofEpochDay(it)), zone = null))
        }
        DateField("Average first autumn frost", first.atYear(year).toEpochDay(), format) {
            onChange(location.copy(firstFrost = MonthDay.from(LocalDate.ofEpochDay(it)), zone = null))
        }
        Text(
            "Local gardening groups, extension services and weather services publish average frost dates. The year doesn't matter.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Picks the growing location from a screen that has unsaved edits of its own (a dialog rather
 * than the Settings screen, so those edits are kept). Changes are saved as they're made.
 */
@Composable
fun LocationDialog(location: GrowLocation?, onChange: (GrowLocation?) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Where do you grow?") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Sowing dates are worked out from your latitude and average frost dates. You can change this later in Settings.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                LocationSettings(location, onChange)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
    )
}
