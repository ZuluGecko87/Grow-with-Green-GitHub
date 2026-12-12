package com.z.grow.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.z.grow.data.Fit
import com.z.grow.data.GrowGuide
import com.z.grow.data.GuideDate
import java.time.LocalDate
import java.time.MonthDay
import java.time.format.DateTimeFormatter

private val GuideDay: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")

fun formatGuideDay(date: LocalDate): String = date.format(GuideDay)

fun formatMonthDay(day: MonthDay): String = day.atYear(2001).format(GuideDay)

private fun GuideDate.text(): String = to?.let { "${formatGuideDay(from)} – ${formatGuideDay(it)}" } ?: formatGuideDay(from)

@Composable
private fun Fit.color(): Color = when (this) {
    Fit.GOOD -> FeedColor
    Fit.FAIR -> LightColor
    Fit.POOR -> MaterialTheme.colorScheme.error
}

/**
 * Growing guide for a plant or library strain. Collapsed to a summary until tapped, unless
 * [alwaysExpanded], where there's nothing else on the page to make room for.
 */
@Composable
fun GrowGuideCard(guide: GrowGuide, onSetLocation: () -> Unit, modifier: Modifier = Modifier, alwaysExpanded: Boolean = false) {
    var expandedState by rememberSaveable { mutableStateOf(false) }
    val expanded = alwaysExpanded || expandedState
    val local = guide.local
    val small = MaterialTheme.typography.bodySmall
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                Modifier.fillMaxWidth().clickable(enabled = !alwaysExpanded) { expandedState = !expandedState },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("🌱 Growing guide: ${guide.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(guide.summary, style = small, color = muted)
                }
                if (!alwaysExpanded) {
                    Icon(
                        if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Hide guide" else "Show guide",
                    )
                }
            }
            val fit = local?.fit
            if (local != null && fit != null) {
                AssistChip(
                    onClick = { expandedState = true },
                    label = { Text("${fit.label} · ${local.locationName}", style = MaterialTheme.typography.labelMedium) },
                    colors = AssistChipDefaults.assistChipColors(labelColor = fit.color()),
                )
            }
            if (!expanded) {
                TextButton(onClick = { expandedState = true }) {
                    Text(if (guide.care.isEmpty()) "Show sowing dates and best practices" else "Show dates, feeding, watering, harvest and curing")
                }
                return@Column
            }

            Text(guide.basis, style = small, color = muted)
            guide.notes?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }

            GuideHeading("Where it grows best outdoors")
            Text(guide.climate, style = MaterialTheme.typography.bodyMedium)

            GuideHeading("Sowing times for your location")
            if (local == null) {
                Text("Choose where you grow in Settings to see sowing dates worked out for your latitude and frost dates.", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onSetLocation) { Text("Set your location") }
            } else {
                Text("${local.locationName} · ${local.seasonLabel}", style = small, color = muted)
                if (fit != null) {
                    Text(fit.label, style = MaterialTheme.typography.bodyMedium, color = fit.color(), fontWeight = FontWeight.SemiBold)
                }
                if (local.fitReason.isNotBlank()) Text(local.fitReason, style = MaterialTheme.typography.bodyMedium)
                local.dates.forEach { date ->
                    Row(Modifier.fillMaxWidth()) {
                        Text(date.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(date.text(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                }
                local.notes.forEach { Bullet(it) }
                Text("Dates are estimates from average frost dates; check your local forecast before planting out.", style = small, color = muted)
                TextButton(onClick = onSetLocation) { Text("Change location") }
            }

            GuideHeading("Best practices")
            guide.practices.forEach { Bullet(it) }

            guide.care.forEach { section ->
                GuideHeading(section.title)
                section.items.forEach { Bullet(it) }
            }
        }
    }
}

@Composable
internal fun GuideHeading(text: String) {
    HorizontalDivider(Modifier.padding(top = 6.dp))
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
}

@Composable
internal fun Bullet(text: String) {
    Row {
        Text("•", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(14.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
