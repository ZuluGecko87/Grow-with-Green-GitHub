package com.z.grow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BreederFiguresTest {
    private val today = LocalDate.of(2026, 12, 11)

    private fun plant(breeder: String, strain: String, genetics: Genetics = Genetics.UNKNOWN) =
        Plant(name = "Test", type = PlantType.CANNABIS, strain = strain, manufacturer = breeder, genetics = genetics)

    @Test fun everyLineParsesAndEveryBreederIsInTheLibrary() {
        BreederFigures.breeders.forEach { breeder ->
            val figures = BreederFigures.strains(breeder)
            assertTrue(breeder, figures.isNotEmpty())
            assertTrue(breeder, StrainLibrary.breeders.any { it.name == breeder })
            figures.forEach { f ->
                assertTrue(f.name, f.genetics != null || f.flowerWeeks != null || f.seedToHarvestWeeks != null || f.autoflower)
                listOfNotNull(f.flowerWeeks, f.seedToHarvestWeeks).forEach { w -> assertTrue(f.name, w.first in 4..16 && w.last >= w.first) }
                if (!f.autoflower) assertNull(f.name, f.seedToHarvestWeeks)
            }
        }
        assertTrue(BreederFigures.breeders.sumOf { BreederFigures.strains(it).size } > 150)
    }

    @Test fun namesMatchIgnoringSpacingPunctuationAndSeedWords() {
        assertEquals("Afghan Hashplant Auto", BreederFigures.lookup("Barney's Farm", "Afghan Hash Plant Auto")?.name)
        assertEquals("Afghan Hashplant Auto", BreederFigures.lookup("barney's farm", "Afghan Hashplant Automatic Feminized")?.name)
        assertEquals("GOAT'lato Auto", BreederFigures.lookup("Royal Queen Seeds", "Goatlato Auto")?.name)
        // Auto and photoperiod versions are different strains.
        assertTrue(BreederFigures.lookup("Royal Queen Seeds", "Northern Light Auto")!!.autoflower)
        assertFalse(BreederFigures.lookup("Royal Queen Seeds", "Northern Light Feminized")!!.autoflower)
        // Figures belong to their breeder.
        assertNull(BreederFigures.lookup("FastBuds", "Northern Light Auto"))
        assertNull(BreederFigures.lookup("", "Northern Light"))
    }

    @Test fun autosWithoutAutoInTheirNameAreDetected() {
        assertTrue(GrowGuides.isAutoflower(plant("Royal Queen Seeds", "Quick One")))
        assertTrue(GrowGuides.isAutoflower(plant("Royal Queen Seeds", "Royal Bluematic")))
        assertFalse(GrowGuides.isAutoflower(plant("Royal Queen Seeds", "Wedding Cake")))
    }

    @Test fun guidesUseTheBreedersFigures() {
        val photo = GrowGuides.forPlant(plant("Royal Queen Seeds", "Wedding Cake"), null, null, today)
        assertEquals("Photoperiod · Indica · about 8–9 weeks of flowering", photo.summary)
        assertTrue(photo.basis.startsWith("Genetics and timing from Royal Queen Seeds' website."))

        val auto = GrowGuides.forPlant(plant("Barney's Farm", "Glue Gelato Auto"), null, null, today)
        assertEquals("Autoflower · Indica-dominant hybrid · about 10–12 weeks from seed to harvest", auto.summary)

        // Royal Queen gives autos' flowering phase only, so seed to harvest stays an estimate.
        val rqsAuto = GrowGuides.forPlant(plant("Royal Queen Seeds", "Northern Light Auto"), null, null, today)
        assertTrue(rqsAuto.summary.contains("flowers for about 6–8 weeks"))
        assertTrue(rqsAuto.basis.contains("Seed to harvest is estimated"))
        assertTrue(rqsAuto.care.first { it.title == "Harvest" }.items.first().contains("after about 6–8 weeks of flowering"))

        // Genetics only: timing comes from the genetics.
        val geneticsOnly = GrowGuides.forPlant(plant("Barney's Farm", "Girl Scout Cookies"), null, null, today)
        assertTrue(geneticsOnly.summary.startsWith("Photoperiod · Indica-dominant hybrid"))
        assertTrue(geneticsOnly.basis.contains("Flowering time isn't published"))
    }

    @Test fun geneticsTheUserPicksStillWin() {
        val guide = GrowGuides.forPlant(plant("Royal Queen Seeds", "Wedding Cake", Genetics.SATIVA), null, null, today)
        assertTrue(guide.summary.startsWith("Photoperiod · Sativa · about 8–9 weeks"))
    }

    @Test fun libraryAddsPublishedStrainsWithoutDuplicates() {
        val rqs = StrainLibrary.strains("Royal Queen Seeds")
        assertTrue(rqs.any { it.name == "Wedding Cake" })
        assertEquals(1, rqs.count { BreederFigures.key(it.name) == BreederFigures.key("Northern Light Auto") })
        val barneys = StrainLibrary.strains("Barney's Farm")
        assertEquals(1, barneys.count { BreederFigures.key(it.name) == BreederFigures.key("Afghan Hashplant Auto") })

        val quickOne = rqs.first { it.name == "Quick One" }
        assertEquals("Autoflower · Indica · 5–6 weeks flowering", quickOne.label)
        val picked = Plant().withLibraryStrain(quickOne)
        assertEquals(Genetics.INDICA, picked.genetics)
        assertEquals(PlantSource.AUTOFLOWER, picked.source)
    }
}
