package com.z.grow.data

// Typical figures for well-known strains and garden varieties, as commonly published by
// breeders and seed companies. They're starting points: conditions and seed lots vary.

/** A well-known cannabis strain; [flowerWeeks] is flowering time of the photoperiod version. */
data class KnownStrain(
    val name: String,
    val genetics: Genetics,
    val flowerWeeks: IntRange,
    val notes: String,
    val aliases: List<String> = emptyList(),
)

/** A garden variety; [days] is days to first harvest (from transplant for tomatoes and peppers, from sowing otherwise). */
data class KnownVariety(
    val name: String,
    val days: IntRange,
    val notes: String,
    val aliases: List<String> = emptyList(),
)

internal object Varieties {
    val strains = listOf(
        KnownStrain("Northern Lights", Genetics.INDICA, 7..8, "Compact, quick and forgiving. One of the best choices for short, cool northern summers."),
        KnownStrain("Blue Dream", Genetics.SATIVA_DOMINANT, 9..10, "Vigorous and tall with big yields in warm, sunny climates like California and the Mediterranean."),
        KnownStrain("OG Kush", Genetics.HYBRID, 8..9, "Likes warmth and dry air; prone to powdery mildew where summers are humid.", listOf("OG")),
        KnownStrain("Gorilla Glue #4", Genetics.HYBRID, 8..9, "Very resinous and stretches a lot after flowering starts. Stake or trellis heavy branches.", listOf("Gorilla Glue", "GG4", "GG #4", "Original Glue")),
        KnownStrain("Gelato", Genetics.HYBRID, 8..9, "Medium height. Best colour and flavour with warm days and cooler nights."),
        KnownStrain("Wedding Cake", Genetics.INDICA_DOMINANT, 8..9, "Dense, heavy buds: keep air moving to prevent bud rot."),
        KnownStrain("Girl Scout Cookies", Genetics.HYBRID, 9..10, "Modest yields; likes a warm, dry autumn.", listOf("GSC", "Cookies")),
        KnownStrain("Sour Diesel", Genetics.SATIVA_DOMINANT, 10..11, "Tall and stretchy. Needs a long, warm season and room to grow.", listOf("Sour D")),
        KnownStrain("White Widow", Genetics.HYBRID, 8..9, "Hardy and fairly mould resistant: a reliable outdoor classic in temperate climates."),
        KnownStrain("Amnesia Haze", Genetics.SATIVA, 10..12, "Very tall with long flowering. Needs a long, warm autumn to finish.", listOf("Amnesia")),
        KnownStrain("Zkittlez", Genetics.INDICA_DOMINANT, 8..9, "Compact. Cool nights bring out purple colours.", listOf("Skittlez")),
        KnownStrain("Purple Punch", Genetics.INDICA_DOMINANT, 8..9, "Compact with dense buds that purple in cool nights. Watch humidity late in flower."),
        KnownStrain("Runtz", Genetics.HYBRID, 8..9, "Moderate height; prefers warm, stable conditions."),
        KnownStrain("Blueberry", Genetics.INDICA_DOMINANT, 8..9, "Compact; tolerates cooler climates and colours blue-purple in cold nights."),
        KnownStrain("AK-47", Genetics.HYBRID, 8..9, "Easy and fairly fast for a sativa-leaning hybrid.", listOf("AK 47", "AK")),
        KnownStrain("Jack Herer", Genetics.SATIVA_DOMINANT, 9..10, "Tall; give it space and a warm autumn.", listOf("Jack")),
        KnownStrain("Granddaddy Purple", Genetics.INDICA, 8..9, "Compact; purples in cool nights. Dense buds can rot in wet autumns.", listOf("GDP", "Grand Daddy Purple")),
        KnownStrain("Pineapple Express", Genetics.SATIVA_DOMINANT, 8..9, "Vigorous; does best in Mediterranean-style warmth."),
        KnownStrain("Bruce Banner", Genetics.SATIVA_DOMINANT, 8..9, "Vigorous with big yields; stretches noticeably in early flower."),
        KnownStrain("Do-Si-Dos", Genetics.INDICA_DOMINANT, 8..9, "Dense and frosty buds: keep humidity down late in flower.", listOf("Dosidos", "Do Si Dos")),
        KnownStrain("Mimosa", Genetics.SATIVA_DOMINANT, 8..9, "Vigorous; likes warm, sunny weather."),
        KnownStrain("Super Lemon Haze", Genetics.SATIVA_DOMINANT, 9..10, "Tall with long flowering; needs a warm autumn.", listOf("SLH")),
        KnownStrain("Skunk #1", Genetics.HYBRID, 7..8, "Hardy, fast and forgiving: a good first outdoor plant.", listOf("Skunk", "Skunk 1", "Skunk No 1")),
        KnownStrain("Critical Kush", Genetics.INDICA_DOMINANT, 7..8, "Fast and heavy-yielding. Big dense colas risk rot in wet autumns."),
        KnownStrain("Critical", Genetics.INDICA_DOMINANT, 7..8, "Fast and heavy-yielding. Big dense colas risk rot in wet autumns.", listOf("Critical+", "Critical Plus")),
        KnownStrain("Cheese", Genetics.INDICA_DOMINANT, 8..9, "Easy to grow, with a very strong smell.", listOf("UK Cheese")),
        KnownStrain("Tangie", Genetics.SATIVA_DOMINANT, 9..10, "Tall with a citrus aroma; suits warm climates."),
        KnownStrain("Durban Poison", Genetics.SATIVA, 8..9, "South African landrace: tall but quick for a sativa. Loves sun and dry heat.", listOf("Durban")),
        KnownStrain("Trainwreck", Genetics.SATIVA_DOMINANT, 8..10, "Fast-growing and tall; give branches support."),
        KnownStrain("Chemdawg", Genetics.HYBRID, 9..10, "Stretchy; does best with warm, dry weather.", listOf("Chem Dawg", "Chemdog")),
        KnownStrain("Gorilla Cookies", Genetics.INDICA_DOMINANT, 8..9, "Resinous and fairly compact; keep airflow up."),
        KnownStrain("Green Crack", Genetics.SATIVA_DOMINANT, 7..9, "Fast for a sativa, with good outdoor yields in warm climates."),
        KnownStrain("Lemon Haze", Genetics.SATIVA_DOMINANT, 9..10, "Tall; needs a long warm autumn."),
        KnownStrain("Moby Dick", Genetics.SATIVA_DOMINANT, 9..10, "Very large plants and yields in sunny, warm climates."),
        KnownStrain("Gelato #41", Genetics.HYBRID, 8..9, "Medium height. Best colour and flavour with warm days and cooler nights.", listOf("Gelato 41")),
        KnownStrain("LSD-25", Genetics.INDICA_DOMINANT, 8..9, "Robust and mould tolerant for its size.", listOf("LSD")),
        KnownStrain("Gorilla Zkittlez", Genetics.INDICA_DOMINANT, 8..9, "Compact and resinous; colours in cool nights."),
        KnownStrain("Cherry Pie", Genetics.INDICA_DOMINANT, 8..9, "Compact and quick; suits temperate climates."),
        KnownStrain("Strawberry Cough", Genetics.SATIVA_DOMINANT, 9..10, "Tall; likes a warm, dry autumn."),
        KnownStrain(
            "Alaskan Thunderfuck", Genetics.SATIVA_DOMINANT, 8..9,
            "Bred for Alaska's short summers: copes with cool nights better than most sativas.",
            listOf("Alaskan Thunder Fuck", "ATF", "Matanuska Thunderfuck", "Matanuska Thunder Fuck", "Matanuska Tundra", "Alaskan Thunder"),
        ),
    )

    val varieties: Map<PlantType, List<KnownVariety>> = mapOf(
        PlantType.TOMATO to listOf(
            KnownVariety("Cherokee Purple", 75..85, "Heirloom beefsteak, indeterminate: needs a tall cage. Fruit can crack after heavy rain."),
            KnownVariety("Brandywine", 80..100, "Late, large heirloom; sets fruit poorly in extreme heat. Needs a long warm season."),
            KnownVariety("San Marzano", 78..85, "Indeterminate paste tomato. Even watering prevents blossom-end rot."),
            KnownVariety("Sungold", 57..65, "Early, vigorous orange cherry. Pick at first colour to avoid splitting.", listOf("Sun Gold")),
            KnownVariety("Roma", 73..80, "Determinate paste tomato that ripens in a flush: good for sauce."),
            KnownVariety("Early Girl", 50..62, "Early slicer: a good choice for short or cool summers."),
            KnownVariety("Better Boy", 70..75, "Disease-resistant hybrid slicer with heavy yields."),
            KnownVariety("Big Beef", 70..75, "Hybrid beefsteak with broad disease resistance."),
            KnownVariety("Black Krim", 70..80, "Crimean heirloom; best colour and flavour in hot sun. Prone to cracking."),
            KnownVariety("Green Zebra", 75..80, "Green-striped and tangy. Pick when it blushes yellow."),
            KnownVariety("Mortgage Lifter", 80..90, "Huge pink beefsteak heirloom; needs a long season and strong support."),
            KnownVariety("Celebrity", 65..70, "Semi-determinate, disease-resistant hybrid that copes well with heat."),
            KnownVariety("Sweet 100", 60..70, "Extremely prolific cherry. Indeterminate: needs strong support."),
        ),
        PlantType.PEPPER to listOf(
            KnownVariety("Jalapeño", 70..80, "Reliable and productive. Slight dryness while fruiting makes it hotter.", listOf("Jalapeno")),
            KnownVariety("California Wonder", 70..75, "Classic bell. Needs steady water; turns red if left on the plant."),
            KnownVariety("Habanero", 90..100, "Slow and heat-loving: start early."),
            KnownVariety("Serrano", 75..80, "Tall and very productive."),
            KnownVariety("Cayenne", 70..75, "Long thin pods that dry well."),
            KnownVariety("Shishito", 60..65, "Early and very productive; pick small and often."),
            KnownVariety("Poblano", 65..75, "Large plant; dried red pods are anchos."),
            KnownVariety("Thai", 80..90, "Compact with many small upright pods; great in pots."),
            KnownVariety("Ghost Pepper", 100..120, "Superhot and very slow: needs a long, hot season.", listOf("Bhut Jolokia")),
            KnownVariety("Carolina Reaper", 90..120, "Superhot and slow: needs a long, hot season."),
            KnownVariety("Scotch Bonnet", 90..120, "Caribbean pepper that loves heat and humidity."),
            KnownVariety("Banana Pepper", 65..70, "Early and mild: good for short seasons."),
        ),
        PlantType.HERB to listOf(
            KnownVariety("Genovese Basil", 60..70, "Pinch off flower spikes to keep leaves coming. Hates cold nights.", listOf("Basil", "Sweet Basil")),
            KnownVariety("Thai Basil", 60..70, "More heat tolerant than sweet basil. Pinch off flowers."),
            KnownVariety("Cilantro", 45..70, "Bolts quickly in heat and long days: sow little and often.", listOf("Coriander")),
            KnownVariety("Italian Parsley", 70..90, "Slow to germinate: soak seeds overnight. Tolerates light frost.", listOf("Flat Leaf Parsley", "Parsley")),
            KnownVariety("Curly Parsley", 70..90, "Slow to germinate: soak seeds overnight. Tolerates light frost."),
            KnownVariety("Dill", 40..60, "Dislikes transplanting: sow where it will grow."),
            KnownVariety("Mint", 80..90, "Spreads aggressively: grow it in a pot."),
            KnownVariety("Rosemary", 85..100, "Perennial; slow from seed (cuttings are faster). Protect below about −7 °C (20 °F)."),
            KnownVariety("Thyme", 85..95, "Perennial that likes poor, well-drained soil and full sun."),
            KnownVariety("Oregano", 80..90, "Perennial; flavour is strongest in full sun and lean soil."),
            KnownVariety("Chives", 75..85, "Hardy perennial; cut back after flowering for fresh growth."),
            KnownVariety("Sage", 75..90, "Perennial that needs sharp drainage; don't overwater."),
        ),
        PlantType.LEAFY_GREEN to listOf(
            KnownVariety("Buttercrunch Lettuce", 55..65, "Heat-tolerant butterhead, slow to bolt.", listOf("Buttercrunch")),
            KnownVariety("Romaine", 65..75, "Needs cool weather to head up; bolts in heat."),
            KnownVariety("Black Seeded Simpson", 40..50, "Fast loose-leaf lettuce: cut-and-come-again."),
            KnownVariety("Lacinato Kale", 60..65, "Very cold hardy; flavour sweetens after frost.", listOf("Dinosaur Kale", "Tuscan Kale")),
            KnownVariety("Swiss Chard", 50..60, "Handles both heat and light frost; harvest outer leaves.", listOf("Chard")),
            KnownVariety("Spinach", 40..45, "Bolts in long, warm days: grow it in spring and autumn."),
            KnownVariety("Arugula", 35..40, "Very fast; peppery and quick to bolt in heat.", listOf("Rocket")),
            KnownVariety("Bok Choy", 45..50, "Bolts in heat or after cold snaps; best in autumn.", listOf("Pak Choi")),
        ),
        PlantType.MICROGREENS to listOf(
            KnownVariety("Broccoli", 8..12, "Mild; one of the most nutritious microgreens."),
            KnownVariety("Radish", 7..10, "Fast and spicy; very easy."),
            KnownVariety("Sunflower", 8..12, "Soak seeds 8–12 hours; harvest before true leaves."),
            KnownVariety("Pea Shoots", 10..14, "Soak seeds 8–12 hours; cut above the lowest leaf for a regrow.", listOf("Pea")),
            KnownVariety("Mustard", 8..12, "Fast and peppery."),
            KnownVariety("Amaranth", 10..14, "Slow and delicate; likes warmth and light misting."),
        ),
    )

    /** Strips punctuation and words that only describe the seed (auto, feminized, XL…). */
    private val seedWords = setOf(
        "auto", "autoflower", "autoflowering", "automatic", "fem", "feminized", "feminised", "ff", "fast", "xl",
        "f1", "bx", "s1", "regular", "reg", "cbd", "version",
    )

    private fun key(name: String): String =
        name.lowercase()
            .replace("#", " ")
            .split(Regex("[^a-z0-9+]+"))
            .filter { it.isNotEmpty() && it !in seedWords }
            .joinToString(" ")

    fun strain(name: String): KnownStrain? {
        val k = key(name)
        if (k.isEmpty()) return null
        return strains.firstOrNull { s -> (listOf(s.name) + s.aliases).any { key(it) == k } }
    }

    fun variety(type: PlantType, name: String): KnownVariety? {
        val k = key(name)
        if (k.isEmpty()) return null
        return varieties[type].orEmpty().firstOrNull { v -> (listOf(v.name) + v.aliases).any { key(it) == k } }
    }
}
