package com.z.grow.data

// Genetics and timing as breeders publish them, read December 2026 from the breeders' own sites
// or, where those block automated reading, from a large retailer that copies the breeder's specs.
// Only stated figures are recorded; "-" means the source didn't give one.
//
// Line format:  Strain | genetics | type | flowering weeks | seed-to-harvest weeks
//   genetics: I indica, ID indica-dominant, H balanced hybrid, SD sativa-dominant, S sativa
//             (from the stated indica/sativa shares, ignoring any ruderalis share)
//   type:     P photoperiod, A autoflower
//   weeks:    a range like 8-9, or one number

/** Figures a breeder publishes for one strain. */
data class StrainFigures(
    val name: String,
    val genetics: Genetics?,
    val autoflower: Boolean,
    /** Flowering time: after the flip for photoperiods, the flowering phase for autos. */
    val flowerWeeks: IntRange?,
    /** Whole cycle from seed to harvest (autoflowers). */
    val seedToHarvestWeeks: IntRange?,
)

internal object BreederFigures {
    private class Source(val citation: String, val lines: String)

    private val sources: Map<String, Source> = mapOf(
        "Royal Queen Seeds" to Source(
            "Royal Queen Seeds' website",
            """
The 2019 | SD | P | 9 | -
Super Boof | H | P | 8-9 | -
Permanent Marker | ID | P | 8-9 | -
Green Gelato | H | P | 8-9 | -
White Widow | H | P | 8-9 | -
Cookies Gelato | H | P | 8-9 | -
Royal Gorilla | H | P | 8-9 | -
Critical Kush | I | P | 8-9 | -
Grape Ape | I | P | 7-9 | -
Cherry Pie | ID | P | 8-9 | -
Do-Si-Dos | ID | P | 8-9 | -
Purple Punch | I | P | 8-9 | -
Mexican Rush | S | P | 9-10 | -
Sticky Queen | ID | P | 8-9 | -
Pink Runtz | H | P | 8-9 | -
Fat Banana | ID | P | 8-9 | -
HulkBerry | SD | P | 9-10 | -
Legendary OG Punch | ID | P | 8-9 | -
Granddaddy Purple | ID | P | 8-9 | -
Dynamite Diesel | ID | P | 9-10 | -
Trainwreck | S | P | 9 | -
Gelato 44 | ID | P | 8-9 | -
Pink Gorilla | ID | P | 8-9 | -
Punch Pie | I | P | 7-9 | -
Blue Gelato | I | P | 9-10 | -
Mimosa | SD | P | 9 | -
Tangie | SD | P | 9 | -
Wedding Gelato | ID | P | 8-9 | -
Tropicana Cookies Purple | SD | P | 8-9 | -
Northern Light | I | P | 8-9 | -
Haze Berry | SD | P | 9-10 | -
Watermelon | I | P | 7-8 | -
Blue Cheese | ID | P | 8-9 | -
Critical | ID | P | 7-9 | -
El Patron | SD | P | 9 | -
AMG - Amnesia Mac Ganja | S | P | 9-10 | -
Cereal Milk | SD | P | 8-9 | -
Forbidden Fruit | ID | P | 8-9 | -
Purple Queen | ID | P | 8-9 | -
Royal Cookies | I | P | 8-9 | -
Pink Mist | SD | P | 9 | -
Lemon Skunk | H | P | 8-9 | -
Apple Fritter | ID | P | 8-9 | -
Fruit Spirit | ID | P | 9 | -
Amnesia Haze | SD | P | 9-10 | -
Alien OG | H | P | 8-9 | -
Larry OG | H | P | 8-9 | -
Skunk XL | H | P | 8-9 | -
Royal Skywalker | ID | P | 9 | -
Wedding Cake | I | P | 8-9 | -
Royal Runtz | H | P | 8-9 | -
Sundae Driver | H | P | 9-10 | -
Wedding Crasher | H | P | 9 | -
Shogun | SD | P | 9-10 | -
Triple G | I | P | 8-9 | -
Tropical Mirage | ID | P | 8-9 | -
Biscotti | I | P | 8-9 | -
Sweet ZZ | I | P | 7-9 | -
Sticky Queen Auto | ID | A | 8-9 | -
Mexican Rush Auto | S | A | 8-9 | -
Blue Cheese Auto | H | A | 6-7 | -
Royal Haze Auto | SD | A | 8-9 | -
Mimosa Auto | SD | A | 7-8 | -
Royal Bluematic | I | A | 7-8 | -
Royal Creamatic | I | A | 8-9 | -
Green Gelato Auto | H | A | 7-8 | -
Northern Light Auto | I | A | 6-8 | -
North Thunderfuck Auto | H | A | 8-9 | -
Triple G Auto | I | A | 8-9 | -
Haze Berry Auto | SD | A | 8-9 | -
Special Queen 1 Auto | H | A | 6-8 | -
Sweet ZZ Auto | ID | A | 6-7 | -
Sweet Skunk Auto | I | A | 8-9 | -
Cherry Pie Auto | ID | A | 7-9 | -
Tropicana Cookies Purple Auto | SD | A | 8-9 | -
Trainwreck Auto | S | A | 8-9 | -
Royal Cheese Auto | ID | A | 7-8 | -
Granddaddy Purple Auto | ID | A | 8-9 | -
Pink Runtz Auto | H | A | 7-9 | -
Grape Ape Auto | I | A | 8-9 | -
White Widow Auto | H | A | 7-8 | -
NYC Sour D Auto | SD | A | 8-9 | -
GOAT'lato Auto | ID | A | 7-9 | -
Corkscrew Auto | H | A | 8-9 | -
Fat Banana Auto | ID | A | 7-8 | -
Cookies Gelato Auto | ID | A | 8-9 | -
Royal Runtz Auto | H | A | 7-8 | -
Royal Cookies Auto | ID | A | 7-9 | -
Watermelon Auto | ID | A | 6-7 | -
Apple Fritter Auto | ID | A | 8-9 | -
Royal Critical Auto | ID | A | 6-7 | -
Sherbet Queen Auto | ID | A | 6-7 | -
HulkBerry Auto | SD | A | 6-8 | -
Purple Queen Auto | I | A | 6-7 | -
Royal Gorilla Auto | ID | A | 6-8 | -
Wedding Cake Auto | ID | A | 7-8 | -
Royal Dwarf | H | A | 6-7 | -
Pink Mist Auto | SD | A | 8-9 | -
Easy Bud | ID | A | 5-6 | -
Purple Lemonade Auto | ID | A | 7-9 | -
Quick One | I | A | 5-6 | -
Diesel Auto | H | A | 8-9 | -
Bubble Kush Auto | I | A | 6-8 | -
Amnesia Haze Auto | SD | A | 7-8 | -
Do-Si-Dos Auto | ID | A | 7-8 | -
Royal Jack Auto | H | A | 7-8 | -
Purple Punch Auto | ID | A | 7-8 | -
Royal Kush Auto | ID | A | 7-8 | -
Royal AK Auto | H | A | 6-8 | -
Mimosa Cookies Auto | SD | A | 7-8 | -
""",
        ),
        "Barney's Farm" to Source(
            "Barney's Farm's specs (as listed by Seedsman)",
            """
El Mero | I | P | 9-11 | -
Afghan Hashplant Auto | I | A | - | 10-12
Trainwreck | SD | P | 8-10 | -
Super Boof | H | P | 8-10 | -
Skywalker OG Auto | ID | A | - | 8-10
Blue Dream | SD | P | 9-11 | -
Bruce Banner | SD | P | 9-11 | -
Girl Scout Cookies | ID | P | - | -
Pineapple Express | SD | P | - | -
Acapulco Gold | SD | P | 9-11 | -
Cookies Kush | ID | P | 8-10 | -
Liberty Haze | SD | P | 9-11 | -
Tangerine Dream | SD | P | 8-10 | -
Critical Kush | ID | P | 8-10 | -
Wedding Cake | ID | P | 7-9 | -
Gorilla Zkittlez | ID | P | 8-10 | -
Runtz | H | P | 8-10 | -
White Runtz | H | P | 8-10 | -
Mimosa x Orange Punch | ID | P | 7-9 | -
Purple Punch x Lemon Drizzle | ID | P | - | -
Strawberry Lemonade | SD | P | 9-11 | -
Pineapple Chunk | ID | P | 8-10 | -
G13 Haze | SD | P | 9-11 | -
Amnesia Lemon | SD | P | 9-11 | -
Glue Gelato Auto | ID | A | - | 10-12
LSD Auto | ID | A | - | 8-10
Tangerine Dream Auto | SD | A | - | 10-12
Cookies Kush Auto | ID | A | - | 10-12
Runtz Auto | ID | A | - | 8-10
Gorilla Zkittlez Auto | ID | A | - | 10-12
Purple Punch Auto | ID | A | - | -
Pineapple Express Auto | ID | A | - | 8-10
Mimosa x Orange Punch Auto | ID | A | - | 8-10
""",
        ),
        "Kannabia" to Source(
            "Kannabia's website",
            """
Afrodite | SD | P | 8-9 | -
Amnesia Haze Go Fast | S | P | 8-9 | -
RS11 | ID | P | 9 | -
Amnesia Dream XL Auto | SD | A | - | 10-13
Lemon Haze Auto | SD | A | - | 9-10
""",
        ),
        "Sensi Seeds" to Source(
            "Sensi Seeds' website",
            """
Skunk #1 | ID | P | 6-7 | -
Jack Herer | H | P | 8-12 | -
Sensi Skunk Auto | I | A | - | -
Sticky Orange XXL Auto | I | A | 6-7 | -
""",
        ),
        "FastBuds" to Source(
            "FastBuds' specs (as listed by Seedsman)",
            """
Gary Sherbet | H | P | 9-11 | -
Purple Lemonade RF3 Auto | ID | A | - | 8-10
""",
        ),
        "Exotic Genetix" to Source(
            "Exotic Genetix's specs (as listed by Seeds Here Now)",
            """
Double D's | H | P | 8-10 | -
Mystic Magic | H | P | 7-9 | -
Falcon Berry | ID | P | 8-9 | -
Nut Buster | H | P | 8-10 | -
Luxuriotti | ID | P | 8-9 | -
Lip Smacker | ID | P | 8-9 | -
Citrus Berry | ID | P | 8-9 | -
""",
        ),
    )

    private val genetics = mapOf(
        "I" to Genetics.INDICA,
        "ID" to Genetics.INDICA_DOMINANT,
        "H" to Genetics.HYBRID,
        "SD" to Genetics.SATIVA_DOMINANT,
        "S" to Genetics.SATIVA,
    )

    private fun weeks(text: String): IntRange? {
        if (text == "-") return null
        val parts = text.split("-").map { it.trim().toInt() }
        return parts.first()..parts.last()
    }

    private fun parse(line: String): StrainFigures {
        val f = line.split("|").map { it.trim() }
        require(f.size == 5) { "Bad figures line: $line" }
        return StrainFigures(
            name = f[0],
            genetics = if (f[1] == "-") null else requireNotNull(genetics[f[1]]) { "Bad genetics in: $line" },
            autoflower = when (f[2]) {
                "A" -> true
                "P" -> false
                else -> error("Bad type in: $line")
            },
            flowerWeeks = weeks(f[3]),
            seedToHarvestWeeks = weeks(f[4]),
        )
    }

    private val autoWords = setOf("automatic", "autoflower", "autoflowering", "autoflowered")
    private val dropWords = setOf("feminized", "feminised", "fem", "seeds", "seed", "regular", "reg", "photoperiod", "limited", "edition")

    /**
     * Compares strain names ignoring case, spacing, punctuation and words that only describe the
     * seed, so "Afghan Hash Plant Automatic Feminized" matches "Afghan Hashplant Auto". Unlike
     * [Varieties], "auto" is kept: a breeder's auto and photoperiod versions differ.
     */
    fun key(name: String): String =
        name.lowercase()
            .replace("'", "")
            .split(Regex("[^a-z0-9]+"))
            .filter { it.isNotEmpty() && it !in dropWords }
            .joinToString("") { if (it in autoWords) "auto" else it }

    private val byBreeder: Map<String, Map<String, StrainFigures>> by lazy {
        sources.mapValues { (_, source) ->
            source.lines.lines().map { it.trim() }.filter { it.isNotEmpty() }.map(::parse).associateBy { key(it.name) }
        }
    }

    private fun breederKey(breeder: String): String? = sources.keys.firstOrNull { it.equals(breeder.trim(), ignoreCase = true) }

    fun lookup(breeder: String, strain: String): StrainFigures? {
        val b = breederKey(breeder) ?: return null
        val k = key(strain)
        if (k.isEmpty()) return null
        return byBreeder.getValue(b)[k]
    }

    /** Where a breeder's figures come from, for the guide to say. */
    fun citation(breeder: String): String? = breederKey(breeder)?.let { sources.getValue(it).citation }

    /** Every strain we have figures for from [breeder]. */
    fun strains(breeder: String): List<StrainFigures> = breederKey(breeder)?.let { byBreeder.getValue(it).values.toList() }.orEmpty()

    val breeders: Set<String> get() = sources.keys
}
