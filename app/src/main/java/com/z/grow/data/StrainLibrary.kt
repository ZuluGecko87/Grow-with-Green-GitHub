package com.z.grow.data

import java.time.LocalDate

/** A strain in the library: one of a breeder's lineup, or a well-known strain under [Catalog.GENERIC]. */
data class LibraryStrain(val breeder: String, val name: String) {
    val isGeneric: Boolean get() = breeder == Catalog.GENERIC

    /** Typical figures, when the name matches a strain we know (ignoring words like "Auto" or "Fem"). */
    val known: KnownStrain? get() = Varieties.strain(name)

    /** The breeder's own published figures, when we have them. */
    val published: StrainFigures? get() = BreederFigures.lookup(breeder, name)

    val genetics: Genetics? get() = published?.genetics ?: known?.genetics

    val autoflower: Boolean get() = GrowGuides.isAutoflower(Plant(type = PlantType.CANNABIS, strain = name, manufacturer = breeder))

    /** Lineage, terpenes, effects, looks, height and growing conditions. */
    val description: StrainDescription get() = StrainProfiles.describe(name, genetics, autoflower)

    /** One line for lists, e.g. "Autoflower · Indica" or "Photoperiod · Sativa-dominant hybrid · 9–10 weeks flowering". */
    val label: String
        get() {
            val p = published
            val auto = autoflower
            val timing = when {
                auto && p?.seedToHarvestWeeks != null -> "${span(p.seedToHarvestWeeks)} weeks seed to harvest"
                p?.flowerWeeks != null -> "${span(p.flowerWeeks)} weeks flowering"
                !auto -> known?.flowerWeeks?.let { "${span(it)} weeks flowering" }
                else -> null
            }
            return listOfNotNull(if (auto) "Autoflower" else "Photoperiod", genetics?.label, timing).joinToString(" · ")
        }

    private fun span(w: IntRange) = if (w.first == w.last) "${w.first}" else "${w.first}–${w.last}"
}

object StrainLibrary {
    data class Breeder(val name: String, val strainCount: Int)

    private val lineups: Map<String, List<String>> by lazy {
        // Lineups, plus strains a breeder publishes figures for that the lineup missed.
        (breederStrains.keys + BreederFigures.breeders).associateWith { breeder ->
            (breederStrains[breeder].orEmpty() + BreederFigures.strains(breeder).map { it.name })
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { BreederFigures.key(it) }
                .sortedBy { it.lowercase() }
        }
    }

    /** Generic first, then every breeder whose lineup we have, A to Z. */
    val breeders: List<Breeder> by lazy {
        listOf(Breeder(Catalog.GENERIC, Varieties.strains.size)) +
            lineups.map { (name, strains) -> Breeder(name, strains.size) }.sortedBy { it.name.lowercase() }
    }

    fun strains(breeder: String): List<LibraryStrain> =
        if (breeder == Catalog.GENERIC) {
            Varieties.strains.map { LibraryStrain(Catalog.GENERIC, it.name) }.sortedBy { it.name.lowercase() }
        } else {
            lineups[breeder].orEmpty().map { LibraryStrain(breeder, it) }
        }

    /**
     * Strains whose name contains [query], within one [breeder] or across the whole library.
     * Generic strains also match on their aliases, so "GSC" finds Girl Scout Cookies, and on
     * their terpenes, aroma and effects.
     */
    fun search(query: String, breeder: String? = null): List<LibraryStrain> {
        val q = query.trim()
        val pool = if (breeder != null) strains(breeder) else breeders.flatMap { strains(it.name) }
        if (q.isEmpty()) return pool
        return pool.filter { s ->
            s.name.contains(q, ignoreCase = true) ||
                (s.isGeneric && s.known?.aliases.orEmpty().any { it.contains(q, ignoreCase = true) }) ||
                // Well-known strains also match on terpenes, aroma and effects, e.g. "limonene" or "grape".
                (s.isGeneric && StrainProfiles.profile(s.name)?.let { p ->
                    p.terpenes.any { it.label.contains(q, ignoreCase = true) } ||
                        p.aroma.contains(q, ignoreCase = true) ||
                        p.effects.contains(q, ignoreCase = true)
                } == true)
        }
    }

    /** Recommendations for a strain, for the given environment (if it's going into one) and location. */
    fun guide(
        strain: LibraryStrain,
        environment: GrowEnvironment?,
        location: GrowLocation?,
        today: LocalDate = LocalDate.now(),
    ): GrowGuide {
        val plant = Plant().withLibraryStrain(strain)
        val guide = GrowGuides.forPlant(plant, environment, location, today)
        if (strain.known != null || strain.published != null) return guide
        val source = if (strain.isGeneric) "the strain's breeder" else strain.breeder
        return guide.copy(
            basis = "We don't have typical figures for ${strain.name} yet, so this assumes a balanced hybrid. Check $source's notes for its flowering time.",
        )
    }
}

/**
 * This plant set up as [strain]: cannabis from that breeder, with the strain's genetics when we
 * know them, and autoflower or feminized seed to match. Other details are kept.
 */
fun Plant.withLibraryStrain(strain: LibraryStrain): Plant {
    val known = strain.genetics
    val source = when {
        strain.autoflower -> PlantSource.AUTOFLOWER
        source == PlantSource.AUTOFLOWER -> PlantSource.FEMINIZED
        else -> source
    }
    return copy(
        type = PlantType.CANNABIS,
        manufacturer = strain.breeder,
        strain = strain.name,
        // Keep genetics the user set for this same strain; a different strain we don't know starts unset.
        genetics = known ?: if (this.strain.trim().equals(strain.name, ignoreCase = true)) genetics else Genetics.UNKNOWN,
        source = source,
    )
}
