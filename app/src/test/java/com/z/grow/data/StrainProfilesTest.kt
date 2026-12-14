package com.z.grow.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StrainProfilesTest {
    @Test fun everyWellKnownStrainHasAProfile() {
        Varieties.strains.forEach { s ->
            val p = assertNotNullProfile(s.name)
            assertTrue(s.name, p.terpenes.size in 2..4)
            listOf(p.lineage, p.aroma, p.effects, p.colours, p.environment).forEach { assertTrue(s.name, it.isNotBlank()) }
        }
        assertEquals(Varieties.strains.map { it.name }.toSet(), StrainProfiles.profiledStrains)
    }

    @Test fun alaskanThunderfuckIsFoundByItsOtherNames() {
        listOf("Alaskan Thunderfuck", "Alaskan Thunder Fuck", "ATF", "Matanuska Thunderfuck", "Alaskan Thunderfuck Auto").forEach {
            assertEquals(it, "Alaskan Thunderfuck", Varieties.strain(it)?.name)
        }
        assertNotNull(StrainProfiles.profile("ATF"))
    }

    private fun assertNotNullProfile(name: String): StrainProfile {
        val p = StrainProfiles.profile(name)
        assertNotNull(name, p)
        return p!!
    }

    @Test fun breederVersionsShareTheProfileAndSayWhose() {
        val d = StrainProfiles.describe("Blue Dream Auto", Genetics.SATIVA_DOMINANT, autoflower = true)
        assertNotNull(d.profile)
        assertEquals("Blue Dream", d.profileOf)
        // Autos stay smaller than the photoperiod's "tall".
        assertEquals(PlantHeight.MEDIUM, d.height)
        assertNull(StrainProfiles.describe("Blue Dream", null, autoflower = false).profileOf)
        assertEquals(PlantHeight.TALL, StrainProfiles.describe("Blue Dream", null, autoflower = false).height)
    }

    @Test fun unknownStrainsStillGetHeightAndConditions() {
        val d = StrainProfiles.describe("Totally New Cross", Genetics.INDICA, autoflower = false)
        assertNull(d.profile)
        assertEquals(PlantHeight.COMPACT, d.height)
        assertEquals(4, d.conditions.size)
        assertTrue(d.conditions.first { it.stage == "Flowering" }.humidity.startsWith("40–45%"))
        assertTrue(d.conditions.first { it.stage == "Flowering" }.light.startsWith("12/12"))
        val auto = StrainProfiles.describe("Totally New Cross Auto", null, autoflower = true)
        assertTrue(auto.conditions.first { it.stage == "Flowering" }.light.contains("18/6"))
    }

    @Test fun libraryFindsWellKnownStrainsByTerpeneAndAroma() {
        val byTerpene = StrainLibrary.search("terpinolene", Catalog.GENERIC).map { it.name }
        assertTrue("Jack Herer" in byTerpene)
        assertTrue("Durban Poison" in byTerpene)
        assertTrue("Purple Punch" !in byTerpene)
        assertTrue("Granddaddy Purple" in StrainLibrary.search("grape", Catalog.GENERIC).map { it.name })
    }
}
