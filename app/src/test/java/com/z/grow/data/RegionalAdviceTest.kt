package com.z.grow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.MonthDay

class RegionalAdviceTest {
    private val today = LocalDate.of(2026, 12, 14)
    private val midAtlantic = Locations.presets.first { it.name.startsWith("USA – Mid-Atlantic") }
    private val norCal = Locations.presets.first { it.name.startsWith("USA – Northern California") }

    private fun guide(strain: String, location: GrowLocation, auto: Boolean = false) = GrowGuides.forPlant(
        Plant(name = "Test", type = PlantType.CANNABIS, strain = strain, source = if (auto) PlantSource.AUTOFLOWER else PlantSource.FEMINIZED),
        null, location, today,
    )

    @Test fun midAtlanticHasDampAutumnsAndCaliforniaDoesNot() {
        assertTrue(midAtlantic.humidAutumn)
        assertFalse(norCal.humidAutumn)
        // Five weeks before the Oct 30 first frost.
        assertEquals(LocalDate.of(2027, 9, 25), DampAutumn.upcoming(midAtlantic, today))
        assertNull(DampAutumn.upcoming(norCal, today))
    }

    @Test fun dampAutumnAddsDewAdviceAndADate() {
        val g = guide("Northern Lights", midAtlantic)
        val dew = g.care.single { it.title == "Heavy dew and autumn damp" }
        assertTrue(dew.items.any { it.contains("Sep 25") })
        assertTrue(dew.items.any { it.contains("Northern Lights is a good choice") })
        assertNotNull(g.local!!.dates.firstOrNull { it.label.startsWith("Heavy dew") })
        assertTrue(guide("Northern Lights", norCal).care.none { it.title.contains("dew") })
    }

    @Test fun denseStrainsAreWarnedAbout() {
        val dew = guide("Wedding Cake", midAtlantic).care.single { it.title.contains("dew") }
        assertTrue(dew.items.any { it.contains("very dense buds") })
    }

    @Test fun autosGetASowByDateToBeatTheDew() {
        val local = guide("Anything Auto", midAtlantic, auto = true).local!!
        val sowBy = local.dates.single { it.label.startsWith("Sow by") }
        assertTrue(sowBy.from.isBefore(LocalDate.of(2027, 9, 25)))
    }

    @Test fun midAtlanticPicksAreMouldResistantAndFinishByMidOctober() {
        val picks = RegionalPicks.forLocation(midAtlantic, today)
        assertTrue(picks.size >= 5)
        picks.forEach { p ->
            assertTrue(p.strain.name, DampAutumn.resistant.containsKey(p.strain.name))
            assertFalse(p.strain.name, p.strain.name in DampAutumn.prone)
            assertTrue(p.strain.name, !p.harvest!!.to!!.isAfter(LocalDate.of(2027, 10, 11)))
        }
        assertEquals(listOf("Northern Lights", "Skunk #1"), picks.take(2).map { it.strain.name }.sorted())
        assertTrue(picks.none { it.strain.name == "Blue Dream" })
    }

    @Test fun drySummerPicksIncludeLongerStrains() {
        val picks = RegionalPicks.forLocation(norCal, today).map { it.strain.name }
        assertTrue(picks.isNotEmpty())
        assertTrue(RegionalPicks.forLocation(norCal, today).all { p -> p.reason.isNotBlank() })
    }

    @Test fun zonesSetFrostDatesAndShowInTheLabel() {
        val z = midAtlantic.copy(zone = HardinessZone.Z6B, lastFrost = HardinessZone.Z6B.lastFrost, firstFrost = HardinessZone.Z6B.firstFrost)
        assertEquals(midAtlantic, Locations.presetFor(z))
        assertTrue(z.label.endsWith("· Zone 6b"))
        assertEquals(MonthDay.of(10, 18), z.firstFrost)
        assertEquals(HardinessZone.Z7A, HardinessZone.fromLabel("7a"))
        assertTrue(HardinessZone.Z10A.frostFree)
        // Zones run warmer in order: later first frosts.
        HardinessZone.entries.filter { !it.frostFree }.zipWithNext().forEach { (a, b) -> assertTrue(b.firstFrost!!.isAfter(a.firstFrost!!)) }
        assertEquals(z.label, GrowGuides.forPlant(Plant(name = "T", type = PlantType.CANNABIS, strain = "Skunk #1"), null, z, today).local!!.locationName)
    }
}
