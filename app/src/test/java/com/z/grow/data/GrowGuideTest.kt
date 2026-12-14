package com.z.grow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.Month
import java.time.MonthDay

class GrowGuideTest {
    private val today = LocalDate.of(2026, 12, 11)
    private fun preset(prefix: String) = Locations.presets.first { it.name.startsWith(prefix) }
    private val norCal = preset("USA – Northern California")
    private val uk = preset("UK & Ireland")
    private val prairies = preset("Canada – Prairies")
    private val melbourne = preset("Australia – Melbourne")
    private val thailand = preset("Thailand")

    private fun cannabis(strain: String, genetics: Genetics = Genetics.UNKNOWN, source: PlantSource = PlantSource.FEMINIZED, breeder: String = "") =
        Plant(name = "Test", type = PlantType.CANNABIS, strain = strain, genetics = genetics, source = source, manufacturer = breeder)

    private fun GrowGuide.date(label: String) = requireNotNull(local).dates.first { it.label.startsWith(label) }

    @Test fun dayLengthMatchesKnownValues() {
        // About 15 hours at 40°N on the June solstice, 12 at the equinox, and roughly 12 all year at the equator.
        assertEquals(15.0, DayLength.hours(40.0, LocalDate.of(2027, 6, 21)), 0.2)
        assertEquals(12.1, DayLength.hours(40.0, LocalDate.of(2027, 3, 20)), 0.2)
        assertEquals(12.1, DayLength.hours(0.0, LocalDate.of(2027, 12, 21)), 0.1)
        assertTrue(DayLength.hours(-35.0, LocalDate.of(2027, 12, 21)) > 14.0)
    }

    @Test fun knownStrainsMatchIgnoringSeedWords() {
        assertEquals("Northern Lights", Varieties.strain("Northern Lights Auto")?.name)
        assertEquals("Gorilla Glue #4", Varieties.strain("GG4")?.name)
        assertEquals("Do-Si-Dos", Varieties.strain("Do si Dos Auto")?.name)
        assertEquals("Skunk #1", Varieties.strain("Skunk #1 Feminized")?.name)
        assertNull(Varieties.strain("Blue Dream Cake"))
        assertEquals("Sungold", Varieties.variety(PlantType.TOMATO, "sun gold")?.name)
    }

    @Test fun autoflowerIsDetectedFromSourceNameOrBreeder() {
        assertTrue(GrowGuides.isAutoflower(cannabis("Northern Lights Auto")))
        assertTrue(GrowGuides.isAutoflower(cannabis("Anything", source = PlantSource.AUTOFLOWER)))
        assertTrue(GrowGuides.isAutoflower(cannabis("Double Grape", breeder = "Mephisto Genetics")))
        assertFalse(GrowGuides.isAutoflower(cannabis("Biscotti Gelato", breeder = "FastBuds")))
        assertFalse(GrowGuides.isAutoflower(cannabis("Autumn Haze")))
    }

    @Test fun noLocationMeansNoSowingDates() {
        val guide = GrowGuides.forPlant(cannabis("Blue Dream"), null, null, today)
        assertNull(guide.local)
        assertEquals("Typical figures for Blue Dream. Your breeder's notes may differ.", guide.basis)
        assertTrue(guide.climate.isNotBlank())
        assertTrue(guide.practices.isNotEmpty())
    }

    @Test fun indicaFinishesBeforeFrostInNorthernCalifornia() {
        val guide = GrowGuides.forPlant(cannabis("Northern Lights"), null, norCal, today)
        val local = requireNotNull(guide.local)
        assertEquals("2027 season", local.seasonLabel)
        assertEquals(Fit.GOOD, local.fit)
        val plantOut = guide.date("Plant outside").from
        assertTrue(plantOut.isAfter(LocalDate.of(2027, 4, 15)))
        assertTrue(plantOut.isBefore(LocalDate.of(2027, 5, 15)))
        val onset = guide.date("Flowering starts").from
        assertEquals(Month.AUGUST, onset.month)
        val harvest = guide.date("Harvest")
        assertTrue(requireNotNull(harvest.to).isBefore(LocalDate.of(2027, 11, 1)))
    }

    @Test fun sativaThatFitsTheMidAtlanticDoesNotSayItWont() {
        val guide = GrowGuides.forPlant(cannabis("Blue Dream"), null, preset("USA – Mid-Atlantic"), today)
        val local = requireNotNull(guide.local)
        // It beats the frost; only the heavy dew keeps it from a good fit.
        assertEquals(Fit.FAIR, local.fit)
        assertTrue(local.fitReason, local.fitReason.contains("dew"))
        assertFalse(guide.climate.contains("too late"))
        assertTrue(local.notes.any { it.contains("finish") && it.contains("mould") })
    }

    @Test fun longSativaIsAPoorFitInTheCanadianPrairies() {
        val guide = GrowGuides.forPlant(cannabis("Amnesia Haze"), null, prairies, today)
        assertEquals(Fit.POOR, guide.local?.fit)
    }

    @Test fun autoflowersFitShortSeasons() {
        val guide = GrowGuides.forPlant(cannabis("Northern Lights Auto"), null, prairies, today)
        val local = requireNotNull(guide.local)
        assertEquals(Fit.GOOD, local.fit)
        val sow = guide.date("Sow outdoors")
        assertTrue(sow.from.isAfter(LocalDate.of(2027, 5, 25)))
        assertTrue(requireNotNull(sow.to).isBefore(LocalDate.of(2027, 7, 1)))
    }

    @Test fun southernHemisphereSeasonSpansTheNewYear() {
        // In December the Melbourne season that started in spring 2026 is still under way.
        val guide = GrowGuides.forPlant(cannabis("Critical Kush"), null, melbourne, LocalDate.of(2026, 8, 1))
        val local = requireNotNull(guide.local)
        assertEquals("2026–27 season", local.seasonLabel)
        assertEquals(Month.OCTOBER, guide.date("Plant outside").from.month)
        assertTrue(guide.date("Harvest").from.year == 2027)
        assertEquals(Month.MAY, guide.date("Average first frost").from.month)
    }

    @Test fun pastSowingWindowsRollToNextSeason() {
        val guide = GrowGuides.forPlant(cannabis("White Widow"), null, uk, LocalDate.of(2027, 8, 1))
        assertEquals("2028 season", guide.local?.seasonLabel)
    }

    @Test fun tropicsGetSeasonAdviceInsteadOfFloweringDates() {
        val guide = GrowGuides.forPlant(cannabis("Durban Poison"), null, thailand.copy(latitude = 10.0), today)
        val local = requireNotNull(guide.local)
        assertEquals(Fit.GOOD, local.fit)
        assertTrue(local.dates.none { it.label.startsWith("Flowering") })
    }

    @Test fun tomatoesStartIndoorsBeforeLastFrost() {
        val plant = Plant(name = "T", type = PlantType.TOMATO, strain = "Early Girl")
        val guide = GrowGuides.forPlant(plant, null, uk, today)
        val start = guide.date("Start seeds indoors")
        assertEquals(LocalDate.of(2027, 3, 6), start.from)
        assertEquals(LocalDate.of(2027, 3, 20), start.to)
        assertEquals(Fit.GOOD, guide.local?.fit)
        assertNotNull(guide.notes)
    }

    @Test fun lateTomatoFitDependsOnSeasonLength() {
        val plant = Plant(name = "T", type = PlantType.TOMATO, strain = "Brandywine")
        // 94 days from planting out to frost: enough for the fastest Brandywines only.
        val tight = GrowLocation("Tight", 55.0, MonthDay.of(6, 1), MonthDay.of(9, 10))
        assertEquals(Fit.FAIR, GrowGuides.forPlant(plant, null, tight, today).local?.fit)
        val tooShort = GrowLocation("Too short", 55.0, MonthDay.of(6, 1), MonthDay.of(8, 20))
        assertEquals(Fit.POOR, GrowGuides.forPlant(plant, null, tooShort, today).local?.fit)
    }

    @Test fun indoorEnvironmentAddsANote() {
        val env = GrowEnvironment(name = "Tent", type = EnvironmentType.INDOOR, medium = GrowMedium.COCO)
        val guide = GrowGuides.forPlant(cannabis("Gelato"), env, uk, today)
        assertTrue(guide.local!!.notes.first().contains("indoor"))
        assertTrue(guide.practices.any { it.contains("coco") })
    }

    @Test fun everyPlantTypeAndPresetProducesAGuide() {
        PlantType.entries.forEach { type ->
            Locations.presets.forEach { location ->
                val guide = GrowGuides.forPlant(Plant(name = "P", type = type), null, location, today)
                assertTrue(guide.title.isNotBlank())
                guide.local?.dates?.forEach { d -> d.to?.let { assertFalse("${type.label} ${location.name} ${d.label}", it.isBefore(d.from)) } }
            }
        }
    }
}
