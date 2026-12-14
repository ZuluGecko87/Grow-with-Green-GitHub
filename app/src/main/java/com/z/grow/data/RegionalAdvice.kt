package com.z.grow.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Places with heavy dew, fog or rain before the first frost ([GrowLocation.humidAutumn]), such as
 * the US Mid-Atlantic in late September and October. Wet nights on dense buds are the main cause of
 * bud rot (botrytis), so these places need faster, mould-resistant strains and some extra care.
 */
object DampAutumn {
    /** Heavy dew usually sets in about this long before the average first frost. */
    const val LEAD_WEEKS = 5L

    /** How far into the dew weeks a harvest can run and still count as a good fit: about two weeks (by about Oct 10 in the Mid-Atlantic). */
    const val TOLERABLE_DAYS = 16L

    private val day: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")

    fun format(date: LocalDate): String = date.format(day)

    /** When heavy dew typically starts this season, or null where autumns are dry or there's no frost to count from. */
    fun start(s: Season): LocalDate? =
        if (s.location.humidAutumn && !s.frostFree) s.firstFrost.minusWeeks(LEAD_WEEKS) else null

    /** The heavy-dew start for this year's season, or next year's once this one is well past. */
    fun upcoming(location: GrowLocation, today: LocalDate): LocalDate? =
        start(location.season(today.year))?.takeIf { !it.isBefore(today.minusMonths(2)) }
            ?: start(location.season(today.year + 1))

    /** Strains growers commonly report as holding up well to damp: airy or tough buds, or bred for wet climates. */
    val resistant: Map<String, String> = mapOf(
        "Durban Poison" to "airy sativa buds that dry quickly",
        "Skunk #1" to "a hardy, fast classic for damp climates",
        "White Widow" to "a reliable, fairly mould-resistant outdoor classic",
        "Northern Lights" to "fast and widely grown in cool, damp northern climates",
        "LSD-25" to "robust and mould tolerant for its size",
        "Jack Herer" to "airy sativa buds that dry quickly",
        "Green Crack" to "fast for a sativa, with buds that dry quickly",
        "Alaskan Thunderfuck" to "bred for Alaska's cool, damp short seasons",
        "Trainwreck" to "airy, fast-growing buds",
    )

    /** Strains whose very dense buds or mildew-prone leaves make them risky where autumns are damp. */
    val prone: Set<String> = setOf(
        "Wedding Cake", "Purple Punch", "Critical", "Critical Kush", "Granddaddy Purple", "Do-Si-Dos", "OG Kush",
    )

    /** What to do about dew and damp in [location], for a plant of this kind. */
    fun advice(location: GrowLocation, today: LocalDate, auto: Boolean, indica: Boolean, strainName: String): List<String> = buildList {
        val dew = upcoming(location, today)
        add(
            (dew?.let { "Where you grow, heavy dew usually sets in from about ${format(it)}, weeks before the first frost. " } ?: "Autumns where you grow are damp. ") +
                "Night after night of wet buds and cool air is what turns colas to grey mould (botrytis, or bud rot).",
        )
        val known = Varieties.strain(strainName)?.name
        when {
            auto -> add("Autos are a good answer here: sow in late spring and they finish in late summer, before the dew.")
            known != null && known in prone -> add("$known has very dense buds that hold water: give it the most airflow and shelter you can, or grow it in a greenhouse.")
            known != null && resistant.containsKey(known) -> add("$known is a good choice here: ${resistant.getValue(known)}.")
            else -> add("Pick strains that finish by early October, with airier buds and a reputation for mould resistance. See \"Recommended for your area\" in the Library.")
        }
        add("Plant where the morning sun reaches first, so dew burns off early, and away from low spots, hedges and walls where cold, damp air settles.")
        add("A clear roof keeps most dew and rain off the buds, because dew forms on surfaces open to the night sky. A simple hoop of greenhouse plastic works; leave the sides open for airflow.")
        add(
            "Space plants well and, from late August, thin the inside: remove small lower shoots (lollipopping) and leaves shading the middle so air moves through." +
                if (indica) " Dense indica colas need this most." else "",
        )
        add("On dewy mornings, gently shake the branches once the sun is up. Don't water or spray from above once buds form.")
        add("From mid-September, check the biggest colas every day or two. A single brown or wilting leaf in a bud, or grey fuzz inside, means rot: cut it out with a margin of healthy material, bag it before moving it, and wipe your scissors.")
        add("If rot keeps spreading and the trichomes are mostly cloudy, harvest early rather than lose the plant. Taking the top colas first lets lower buds finish.")
        add("Humid late-summer nights also bring powdery mildew. Keep leaves dry and treat at the first white spots, in veg or very early flower only.")
        add("Dry indoors with a dehumidifier: autumn air here is too damp to hang buds in a shed or barn.")
    }
}

/** A strain recommended for the user's location, with when it should be ready and why it's picked. */
data class RegionalPick(val strain: LibraryStrain, val harvest: GuideDate?, val reason: String)

object RegionalPicks {
    private const val MAX = 10

    /**
     * Well-known strains that are a good fit for [location]: ones that finish in time (and, where
     * autumns are damp, before the dew gets heavy, and only mould-resistant ones when any fit), earliest first.
     */
    fun forLocation(location: GrowLocation, today: LocalDate = LocalDate.now()): List<RegionalPick> {
        val fits = goodFits(location, today)
        val picked = if (location.humidAutumn) fits.filter { it.third != null }.ifEmpty { fits } else fits
        return picked.take(MAX).map { (strain, harvest, resistance) ->
            val parts = listOfNotNull(
                harvest?.let { h -> "harvest about ${DampAutumn.format(h.from)}" + (h.to?.let { " – ${DampAutumn.format(it)}" } ?: "") },
                resistance?.takeIf { location.humidAutumn } ?: Varieties.strain(strain.name)?.notes?.substringBefore('.')?.lowercase(),
            )
            RegionalPick(strain, harvest, parts.joinToString(" · ").replaceFirstChar { it.uppercase() })
        }
    }

    private fun goodFits(location: GrowLocation, today: LocalDate): List<Triple<LibraryStrain, GuideDate?, String?>> =
        Varieties.strains
            .asSequence()
            .filter { !location.humidAutumn || it.name !in DampAutumn.prone }
            .mapNotNull { known ->
                val strain = LibraryStrain(Catalog.GENERIC, known.name)
                val local = StrainLibrary.guide(strain, null, location, today).local ?: return@mapNotNull null
                if (local.fit != Fit.GOOD) return@mapNotNull null
                val harvest = local.dates.firstOrNull { it.label.startsWith("Harvest") }
                Triple(strain, harvest, DampAutumn.resistant[known.name])
            }
            .sortedWith(
                compareBy<Triple<LibraryStrain, GuideDate?, String?>> { if (location.humidAutumn && it.third == null) 1 else 0 }
                    .thenBy { it.second?.to ?: it.second?.from ?: LocalDate.MAX },
            )
            .toList()
}
