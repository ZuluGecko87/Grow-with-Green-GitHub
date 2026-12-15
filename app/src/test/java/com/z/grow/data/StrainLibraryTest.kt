package com.z.grow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StrainLibraryTest {
    private val today = LocalDate.of(2026, 12, 11)

    private fun GrowGuide.section(title: String) = care.first { it.title == title }.items

    @Test fun genericComesFirstAndEveryBreederHasStrains() {
        val breeders = StrainLibrary.breeders
        assertEquals(Catalog.GENERIC, breeders.first().name)
        assertEquals(Varieties.strains.size, StrainLibrary.strains(Catalog.GENERIC).size)
        assertTrue(breeders.any { it.name == "FastBuds" })
        breeders.forEach { b ->
            assertTrue(b.name, b.strainCount > 0)
            assertEquals(b.name, b.strainCount, StrainLibrary.strains(b.name).size)
        }
        val rest = breeders.drop(1).map { it.name.lowercase() }
        assertEquals(rest.sorted(), rest)
    }

    @Test fun searchFindsStrainsAcrossBreedersAndGenericAliases() {
        val blueDream = StrainLibrary.search("blue dream")
        assertTrue(blueDream.any { it.isGeneric && it.name == "Blue Dream" })
        assertTrue(blueDream.any { it.breeder == "FastBuds" && it.name == "Blue Dream Auto" })
        assertEquals("Girl Scout Cookies", StrainLibrary.search("GSC", Catalog.GENERIC).single().name)
        assertTrue(StrainLibrary.search("blue dream", "Mephisto Genetics").none { it.breeder != "Mephisto Genetics" })
        assertTrue(StrainLibrary.search("no such strain zz").isEmpty())
    }

    @Test fun breederStrainsPickUpKnownFiguresAndAutoflowering() {
        val auto = LibraryStrain("FastBuds", "Blue Dream Auto")
        assertTrue(auto.autoflower)
        assertEquals("Blue Dream", auto.known?.name)
        assertEquals("Autoflower · Sativa-dominant hybrid", auto.label)
        val photo = LibraryStrain(Catalog.GENERIC, "Northern Lights")
        assertFalse(photo.autoflower)
        assertEquals("Photoperiod · Indica · 7–8 weeks flowering", photo.label)
    }

    @Test fun pickingAStrainSetsGeneticsAndSeedType() {
        val plant = Plant(name = "Mine", type = PlantType.TOMATO, source = PlantSource.AUTOFLOWER, genetics = Genetics.HEIRLOOM)
        val picked = plant.withLibraryStrain(LibraryStrain(Catalog.GENERIC, "Blue Dream"))
        assertEquals(PlantType.CANNABIS, picked.type)
        assertEquals(Catalog.GENERIC, picked.manufacturer)
        assertEquals("Blue Dream", picked.strain)
        assertEquals(Genetics.SATIVA_DOMINANT, picked.genetics)
        assertEquals(PlantSource.FEMINIZED, picked.source)
        assertEquals("Mine", picked.name)

        val auto = picked.withLibraryStrain(LibraryStrain("Mephisto Genetics", "Double Grape"))
        assertEquals(PlantSource.AUTOFLOWER, auto.source)
        assertEquals(Genetics.UNKNOWN, auto.genetics)

        // Genetics the user set for the same strain are kept.
        val set = auto.copy(genetics = Genetics.INDICA_DOMINANT)
        assertEquals(Genetics.INDICA_DOMINANT, set.withLibraryStrain(LibraryStrain("Mephisto Genetics", "Double Grape")).genetics)
    }

    @Test fun guidesCoverFeedingWateringHarvestAndCuring() {
        val guide = StrainLibrary.guide(LibraryStrain(Catalog.GENERIC, "Northern Lights"), null, null, today)
        assertEquals(listOf("Feeding", "Watering", "Harvest", "Drying & curing"), guide.care.map { it.title })
        assertTrue(guide.care.all { it.items.isNotEmpty() })
        assertTrue(guide.section("Harvest").any { it.contains("20–30% amber") })
        assertTrue(guide.section("Harvest").first().contains("7–8 weeks after the flip"))

        val sativa = StrainLibrary.guide(LibraryStrain(Catalog.GENERIC, "Durban Poison"), null, null, today)
        assertTrue(sativa.section("Harvest").any { it.contains("5–10% amber") })

        val auto = StrainLibrary.guide(LibraryStrain("FastBuds", "Northern Lights Auto"), null, null, today)
        assertTrue(auto.section("Harvest").first().contains("after the seed sprouts"))
        assertTrue(auto.section("Feeding").any { it.contains("light feeders") })
    }

    @Test fun adviceFollowsTheGrowingMedium() {
        val strain = LibraryStrain(Catalog.GENERIC, "Gelato")
        val coco = GrowEnvironment(name = "Tent", type = EnvironmentType.INDOOR, medium = GrowMedium.COCO)
        val cocoGuide = StrainLibrary.guide(strain, coco, null, today)
        assertTrue(cocoGuide.section("Feeding").first().contains("Cal-Mag"))
        assertTrue(cocoGuide.section("Watering").first().contains("runoff"))

        val living = GrowEnvironment(name = "Bed", type = EnvironmentType.OUTDOOR, medium = GrowMedium.LIVING_SOIL)
        val livingGuide = StrainLibrary.guide(strain, living, null, today)
        assertTrue(livingGuide.section("Feeding").any { it.contains("doesn't need a flush") })
        assertTrue(livingGuide.section("Feeding").none { it.startsWith("Typical strength") })
    }

    @Test fun unknownStrainsSayWhereToLook() {
        val guide = StrainLibrary.guide(LibraryStrain("Mephisto Genetics", "Double Grape"), null, null, today)
        assertTrue(guide.basis.contains("Mephisto Genetics"))
        assertNull(guide.notes)
        assertEquals("Typical figures for Blue Dream. Your breeder's notes may differ.", StrainLibrary.guide(LibraryStrain(Catalog.GENERIC, "Blue Dream"), null, null, today).basis)
    }

    @Test fun everyLibraryStrainProducesAGuide() {
        val location = Locations.presets.first { it.name.startsWith("USA – Mid-Atlantic") }
        StrainLibrary.breeders.forEach { b ->
            StrainLibrary.strains(b.name).forEach { s ->
                val guide = StrainLibrary.guide(s, null, location, today)
                assertEquals(s.name, guide.title)
                // Feeding, watering, harvest, curing, plus dew advice for the Mid-Atlantic's damp autumns.
                assertEquals("${b.name} ${s.name}", 5, guide.care.size)
                assertEquals("Heavy dew and autumn damp", guide.care.last().title)
            }
        }
    }
}
