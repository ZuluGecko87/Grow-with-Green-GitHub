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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.z.grow.data.StrainDescription

/**
 * What a strain is like: lineage, terpenes, aroma, effects, colours, height, difficulty and the
 * conditions it wants. Collapsed to one line until tapped, unless [alwaysExpanded].
 */
@Composable
fun StrainProfileCard(title: String, description: StrainDescription, modifier: Modifier = Modifier, alwaysExpanded: Boolean = false) {
    var expandedState by rememberSaveable { mutableStateOf(false) }
    val expanded = alwaysExpanded || expandedState
    val profile = description.profile
    val small = MaterialTheme.typography.bodySmall
    val body = MaterialTheme.typography.bodyMedium
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                Modifier.fillMaxWidth().clickable(enabled = !alwaysExpanded) { expandedState = !expandedState },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("🧬 Strain profile: $title", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    val line = profile?.let { p -> "${p.terpenes.joinToString(", ") { it.label }} · ${p.effects}" }
                        ?: "${description.height.label} height · growing conditions"
                    Text(line, style = small, color = muted)
                }
                if (!alwaysExpanded) {
                    Icon(
                        if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) "Hide profile" else "Show profile",
                    )
                }
            }
            if (!expanded) return@Column

            if (profile == null) {
                Text(
                    "We don't have a description of this strain's terpenes, effects or looks yet. Height and conditions below are typical for its genetics.",
                    style = small,
                    color = muted,
                )
            } else {
                description.profileOf?.let {
                    Text("Profile of $it. This breeder's version may differ, especially in height and timing.", style = small, color = muted)
                }
                Fact("Lineage", profile.lineage)
                Fact("Aroma & flavour", profile.aroma)
                Fact("Effects", profile.effects)
                Fact("Colours", profile.colours)
                Fact("Difficulty", profile.difficulty.label)
                Fact("Yield", profile.yield.label)

                GuideHeading("Terpenes")
                profile.terpenes.forEach { t ->
                    Bullet("${t.label}: ${t.aroma} (also in ${t.alsoFoundIn})")
                }
                Text(
                    "The terpenes most often reported for this strain. Lab results vary by phenotype, grow and cure; effects vary from person to person.",
                    style = small,
                    color = muted,
                )
            }

            GuideHeading("Height")
            Text("${description.height.label}: ${description.height.detail}", style = body)
            Text(description.heightNote, style = small, color = muted)

            GuideHeading("Environment")
            profile?.environment?.let { Text(it, style = body) }
            description.conditions.forEach { c ->
                Column(Modifier.padding(top = 2.dp)) {
                    Text(c.stage, style = body, fontWeight = FontWeight.SemiBold)
                    Text("${c.temperature} · ${c.humidity}", style = body)
                    Text("Light ${c.light}", style = small, color = muted)
                }
            }
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(118.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
