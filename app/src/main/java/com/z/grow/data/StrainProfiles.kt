package com.z.grow.data

// Descriptions of well-known strains as commonly reported by breeders, seed banks and lab-tested
// strain databases. Terpenes are the ones most often reported as dominant; lab results vary by
// phenotype, grow and cure. Effects are what users commonly report and vary from person to person.

enum class Terpene(val label: String, val aroma: String, val alsoFoundIn: String) {
    MYRCENE("Myrcene", "earthy, musky, ripe fruit", "mango, hops and lemongrass"),
    LIMONENE("Limonene", "citrus peel", "lemon and orange rind"),
    CARYOPHYLLENE("Caryophyllene", "black pepper, spice and wood", "black pepper and cloves"),
    PINENE("Pinene", "pine and fresh resin", "pine needles and rosemary"),
    TERPINOLENE("Terpinolene", "fresh, floral, piney and slightly fruity", "lilac, nutmeg and apples"),
    LINALOOL("Linalool", "floral, lavender", "lavender"),
    HUMULENE("Humulene", "woody, earthy and hoppy", "hops and sage"),
    OCIMENE("Ocimene", "sweet, herbal and woody", "basil, mint and orchids"),
}

enum class PlantHeight(val label: String, val detail: String) {
    COMPACT("Compact", "about 60–100 cm (2–3 ft) indoors, 1–1.5 m (3–5 ft) outdoors"),
    MEDIUM("Medium", "about 90–140 cm (3–4.5 ft) indoors, 1.5–2.5 m (5–8 ft) outdoors"),
    TALL("Tall", "about 1.2–2 m (4–6.5 ft) indoors, 2.5–4 m (8–13 ft) outdoors"),
}

enum class Difficulty(val label: String) { EASY("Easy"), MODERATE("Moderate"), ADVANCED("Advanced") }

enum class YieldLevel(val label: String) { MODEST("Modest"), MEDIUM("Medium"), HIGH("High") }

/** What a well-known strain is like: where it came from, how it smells, looks, grows and feels. */
data class StrainProfile(
    val lineage: String,
    val terpenes: List<Terpene>,
    val aroma: String,
    val effects: String,
    val colours: String,
    val height: PlantHeight,
    val difficulty: Difficulty,
    val yield: YieldLevel,
    /** What this strain in particular needs from its environment, beyond the usual ranges. */
    val environment: String,
)

/** Target conditions for one stage of growth. */
data class GrowCondition(val stage: String, val temperature: String, val humidity: String, val light: String)

/** Everything the library shows about a strain; [profile] is null for strains we have no description for. */
data class StrainDescription(
    val profile: StrainProfile?,
    /** The well-known strain the profile belongs to, when it was matched from a breeder's version. */
    val profileOf: String?,
    val height: PlantHeight,
    val heightNote: String,
    val conditions: List<GrowCondition>,
)

object StrainProfiles {
    private val M = Terpene.MYRCENE
    private val L = Terpene.LIMONENE
    private val C = Terpene.CARYOPHYLLENE
    private val P = Terpene.PINENE
    private val T = Terpene.TERPINOLENE
    private val Li = Terpene.LINALOOL
    private val H = Terpene.HUMULENE
    private val O = Terpene.OCIMENE

    private val profiles: Map<String, StrainProfile> = mapOf(
        "Northern Lights" to StrainProfile(
            "Afghani landrace × Thai", listOf(M, C, P),
            "Earthy and piney with sweet spice", "Deeply relaxing, calm and sleepy",
            "Dense, resin-coated green buds with orange pistils; some phenotypes show purple in cool nights",
            PlantHeight.COMPACT, Difficulty.EASY, YieldLevel.HIGH,
            "Tolerates cooler nights and short seasons well; fairly resistant to mould and pests.",
        ),
        "Blue Dream" to StrainProfile(
            "Blueberry × Haze", listOf(M, P, C),
            "Sweet blueberry with herbal, earthy notes", "Uplifting, creative and gently relaxing",
            "Bright green, chunky colas with orange pistils and a light frost",
            PlantHeight.TALL, Difficulty.EASY, YieldLevel.HIGH,
            "Loves warm, sunny weather and lots of root space. Stretches a lot: top or train it early.",
        ),
        "OG Kush" to StrainProfile(
            "Commonly cited as Chemdawg × Hindu Kush (with Lemon Thai)", listOf(M, L, C),
            "Fuel, pine and lemon over earth", "Euphoric, relaxed and stress-relieving",
            "Lime-green, dense buds with light orange pistils",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Wants warmth, steady feeding and good airflow; prone to powdery mildew in humid conditions.",
        ),
        "Gorilla Glue #4" to StrainProfile(
            "Chem's Sister × Sour Dubb × Chocolate Diesel", listOf(C, M, L),
            "Diesel and pine with earthy, chocolate-coffee notes", "Heavy, euphoric and strongly relaxing",
            "Green buds almost white with resin",
            PlantHeight.MEDIUM, Difficulty.EASY, YieldLevel.HIGH,
            "Stretches up to double after the flip; support branches. Extremely sticky, so it's smelly in flower: plan carbon filtering indoors.",
        ),
        "Gelato" to StrainProfile(
            "Sunset Sherbet × Thin Mint Girl Scout Cookies", listOf(C, L, M),
            "Sweet, creamy, citrus and berry", "Euphoric, relaxed and uplifted",
            "Purple and green buds with bright orange pistils",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Night temperatures 5–8 °C below day in late flower bring out its purple. Keep humidity moderate.",
        ),
        "Wedding Cake" to StrainProfile(
            "Triangle Kush × Animal Mints (also listed as Cherry Pie × GSC)", listOf(L, C, M),
            "Vanilla, sweet dough and pepper", "Relaxed, euphoric and calm",
            "Dense green buds with heavy white frost and occasional purple",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.HIGH,
            "Dense buds: keep flower humidity at 40–45% and air moving through the canopy.",
        ),
        "Girl Scout Cookies" to StrainProfile(
            "OG Kush × Durban Poison", listOf(C, L, H),
            "Sweet, earthy and minty", "Euphoric with full-body relaxation",
            "Green buds with purple leaves and orange pistils",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MODEST,
            "Likes warm, stable temperatures; cooler nights deepen the purple. Yields are modest, so train for more tops.",
        ),
        "Sour Diesel" to StrainProfile(
            "Commonly cited as Chemdawg 91 × Super Skunk", listOf(C, M, L),
            "Pungent diesel with citrus", "Energising, uplifting and focused",
            "Lime-green, spear-shaped airy buds with orange pistils",
            PlantHeight.TALL, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Needs plenty of vertical space and a long, warm season. Very strong smell in flower.",
        ),
        "White Widow" to StrainProfile(
            "Brazilian sativa landrace × South Indian indica", listOf(M, C, P),
            "Earthy, woody and piney", "Euphoric, energetic and balanced",
            "Green buds coated in white crystals",
            PlantHeight.MEDIUM, Difficulty.EASY, YieldLevel.MEDIUM,
            "Hardy and fairly mould resistant; copes with temperate outdoor climates.",
        ),
        "Amnesia Haze" to StrainProfile(
            "Haze lines with Afghani, Hawaiian, Thai and Jamaican landraces", listOf(T, C, M),
            "Citrus and lemon with earthy spice", "Energetic, cerebral and uplifting",
            "Light-green, long and foxtailing colas",
            PlantHeight.TALL, Difficulty.ADVANCED, YieldLevel.HIGH,
            "Long flowering and big stretch: needs height, a long warm autumn and patience.",
        ),
        "Zkittlez" to StrainProfile(
            "Grape Ape × Grapefruit (and an unknown third parent)", listOf(C, H, Li),
            "Sweet, fruity candy and berries", "Calm, happy and relaxed",
            "Purple and green buds with a heavy frost",
            PlantHeight.COMPACT, Difficulty.EASY, YieldLevel.MEDIUM,
            "Cool nights bring out purple. Low-stress training fills out its compact frame.",
        ),
        "Purple Punch" to StrainProfile(
            "Larry OG × Granddaddy Purple", listOf(C, L, M),
            "Grape candy and blueberry muffin", "Sedating and relaxing",
            "Deep purple buds with orange pistils",
            PlantHeight.COMPACT, Difficulty.EASY, YieldLevel.MEDIUM,
            "Dense buds: keep humidity under 45% late in flower. Cooler nights deepen the colour.",
        ),
        "Runtz" to StrainProfile(
            "Zkittlez × Gelato", listOf(C, L, Li),
            "Sweet, fruity candy", "Euphoric and relaxed",
            "Dense purple and green buds with a thick frost",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Prefers warm, stable conditions and moderate feeding; sensitive to overfeeding.",
        ),
        "Blueberry" to StrainProfile(
            "Afghani × Thai × Purple Thai", listOf(M, C, P),
            "Sweet blueberry", "Relaxed, euphoric and sleepy",
            "Blue-purple hues with orange pistils",
            PlantHeight.COMPACT, Difficulty.EASY, YieldLevel.MEDIUM,
            "Tolerates cooler climates; colours best with cold nights near harvest.",
        ),
        "AK-47" to StrainProfile(
            "Colombian × Mexican × Thai × Afghani", listOf(M, P, C),
            "Earthy, sweet, skunky and floral", "Mellow, cerebral and relaxed",
            "Frosty green buds with orange pistils",
            PlantHeight.MEDIUM, Difficulty.EASY, YieldLevel.HIGH,
            "Forgiving and fairly quick; strong smell in flower.",
        ),
        "Jack Herer" to StrainProfile(
            "Haze × (Northern Lights #5 × Shiva Skunk)", listOf(T, C, P),
            "Pine, spice, wood and citrus", "Clear-headed, creative and energetic",
            "Light-green, frosty buds",
            PlantHeight.TALL, Difficulty.MODERATE, YieldLevel.HIGH,
            "Needs room to stretch and a warm autumn outdoors.",
        ),
        "Granddaddy Purple" to StrainProfile(
            "Purple Urkle × Big Bud", listOf(M, C, P),
            "Grape and berry", "Relaxing, sleepy and stress-relieving",
            "Deep purple buds with white frost",
            PlantHeight.COMPACT, Difficulty.EASY, YieldLevel.HIGH,
            "Cool nights bring out its purple. Dense buds can rot in wet autumns.",
        ),
        "Pineapple Express" to StrainProfile(
            "Trainwreck × Hawaiian", listOf(C, P, M),
            "Pineapple, mango and cedar", "Energetic, happy and creative",
            "Green buds with orange pistils",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.HIGH,
            "Thrives in Mediterranean-style warmth with plenty of sun.",
        ),
        "Bruce Banner" to StrainProfile(
            "OG Kush × Strawberry Diesel", listOf(M, C, L),
            "Diesel with sweet strawberry and earth", "Euphoric and creative, then relaxing",
            "Dense, frosty green buds",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.HIGH,
            "Stretches noticeably in early flower; give it support and strong light.",
        ),
        "Do-Si-Dos" to StrainProfile(
            "OGKB (Girl Scout Cookies) × Face Off OG", listOf(L, C, Li),
            "Sweet, earthy, minty and floral", "Relaxed and sedating",
            "Lime-green and purple buds with a heavy frost",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Dense, frosty buds: keep humidity down in late flower.",
        ),
        "Mimosa" to StrainProfile(
            "Clementine × Purple Punch", listOf(L, M, C),
            "Citrus and tropical fruit", "Uplifting, focused and happy",
            "Green buds with orange pistils and some purple",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.HIGH,
            "Vigorous; likes warm, sunny conditions.",
        ),
        "Super Lemon Haze" to StrainProfile(
            "Lemon Skunk × Super Silver Haze", listOf(T, C, L),
            "Zesty lemon and sweet citrus", "Energetic and uplifting",
            "Light-green, frosty buds",
            PlantHeight.TALL, Difficulty.MODERATE, YieldLevel.HIGH,
            "Long flowering and tall: needs vertical space and a warm autumn.",
        ),
        "Skunk #1" to StrainProfile(
            "Afghani × Acapulco Gold × Colombian Gold", listOf(M, C, P),
            "Skunky, sweet and earthy", "Uplifting and relaxed",
            "Green buds with orange pistils",
            PlantHeight.MEDIUM, Difficulty.EASY, YieldLevel.HIGH,
            "Hardy, fast and forgiving: a good first plant. Very smelly in flower.",
        ),
        "Critical Kush" to StrainProfile(
            "Critical Mass × OG Kush", listOf(M, C, L),
            "Earthy, spicy and woody", "Relaxed and sleepy",
            "Dense green buds with orange pistils",
            PlantHeight.MEDIUM, Difficulty.EASY, YieldLevel.HIGH,
            "Heavy colas risk bud rot: keep humidity low and support branches.",
        ),
        "Critical" to StrainProfile(
            "Big Bud × Skunk #1", listOf(M, C, P),
            "Sweet, earthy and skunky", "Relaxed and happy",
            "Big, dense green colas",
            PlantHeight.MEDIUM, Difficulty.EASY, YieldLevel.HIGH,
            "Heavy colas risk bud rot: keep humidity low and support branches.",
        ),
        "Cheese" to StrainProfile(
            "A Skunk #1 phenotype from the UK", listOf(M, C, P),
            "Pungent, sharp cheese and skunk", "Relaxed and happy",
            "Green buds with orange pistils",
            PlantHeight.MEDIUM, Difficulty.EASY, YieldLevel.MEDIUM,
            "Very strong smell: use a carbon filter indoors.",
        ),
        "Tangie" to StrainProfile(
            "California Orange × Skunk", listOf(M, T, C),
            "Tangerine and citrus", "Uplifting, energetic and creative",
            "Green buds with bright orange pistils",
            PlantHeight.TALL, Difficulty.MODERATE, YieldLevel.HIGH,
            "Suits warm climates; stretches a lot after the flip.",
        ),
        "Durban Poison" to StrainProfile(
            "South African landrace from Durban", listOf(T, M, O),
            "Sweet, anise and pine", "Energetic, clear and focused",
            "Light-green, resinous buds",
            PlantHeight.TALL, Difficulty.EASY, YieldLevel.MEDIUM,
            "Loves sun and dry heat; quick for a sativa.",
        ),
        "Trainwreck" to StrainProfile(
            "Mexican and Thai sativas × Afghani", listOf(T, M, P),
            "Lemon, pine and spice", "Euphoric and energetic",
            "Light-green buds with orange pistils",
            PlantHeight.TALL, Difficulty.MODERATE, YieldLevel.HIGH,
            "Fast-growing and tall; give branches support.",
        ),
        "Chemdawg" to StrainProfile(
            "Origin unknown (seeds famously traded at a 1991 concert)", listOf(C, M, L),
            "Diesel, chemical and earthy", "Euphoric, cerebral and relaxed",
            "Green, frosty buds",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Stretchy; likes warm, dry conditions. Very strong smell.",
        ),
        "Gorilla Cookies" to StrainProfile(
            "Gorilla Glue #4 × Thin Mint Girl Scout Cookies", listOf(C, L, M),
            "Earthy, sweet and piney", "Relaxed and euphoric",
            "Frosty green buds with purple hints",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Resinous and fairly compact; keep airflow up.",
        ),
        "Green Crack" to StrainProfile(
            "Skunk #1 × an unknown indica", listOf(M, C, O),
            "Mango, citrus and sweet", "Energetic and focused",
            "Green buds with orange pistils",
            PlantHeight.TALL, Difficulty.EASY, YieldLevel.HIGH,
            "Fast for a sativa, with good outdoor yields in warm climates.",
        ),
        "Lemon Haze" to StrainProfile(
            "Lemon Skunk × Silver Haze", listOf(T, L, C),
            "Lemon peel and citrus", "Uplifting and energetic",
            "Light-green, frosty buds",
            PlantHeight.TALL, Difficulty.MODERATE, YieldLevel.HIGH,
            "Tall with long flowering; needs a long, warm autumn.",
        ),
        "Moby Dick" to StrainProfile(
            "Haze × White Widow", listOf(M, P, C),
            "Citrus, vanilla and eucalyptus", "Energetic and euphoric",
            "Large, frosty green colas",
            PlantHeight.TALL, Difficulty.MODERATE, YieldLevel.HIGH,
            "Very big plants and yields in sunny, warm climates; plan for the height.",
        ),
        "Gelato #41" to StrainProfile(
            "Sunset Sherbet × Thin Mint Girl Scout Cookies", listOf(C, L, Li),
            "Sweet citrus, lavender and pepper", "Relaxed and euphoric",
            "Purple and green buds with orange pistils",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Cooler nights in late flower bring out the purple.",
        ),
        "LSD-25" to StrainProfile(
            "Mazar-I-Sharif × Skunk #1", listOf(M, C, P),
            "Earthy, skunky and sweet", "Cerebral and euphoric",
            "Green buds with purple hints",
            PlantHeight.MEDIUM, Difficulty.EASY, YieldLevel.HIGH,
            "Robust and mould tolerant for its size.",
        ),
        "Gorilla Zkittlez" to StrainProfile(
            "Gorilla Glue #4 × Zkittlez", listOf(C, L, H),
            "Sweet fruit with diesel", "Relaxed and happy",
            "Purple and green, resinous buds",
            PlantHeight.COMPACT, Difficulty.EASY, YieldLevel.MEDIUM,
            "Compact and resinous; colours in cool nights.",
        ),
        "Cherry Pie" to StrainProfile(
            "Granddaddy Purple × Durban Poison", listOf(M, C, P),
            "Sweet and sour cherry", "Relaxed and happy",
            "Purple buds with orange pistils",
            PlantHeight.COMPACT, Difficulty.EASY, YieldLevel.MEDIUM,
            "Compact and quick; suits temperate climates.",
        ),
        "Strawberry Cough" to StrainProfile(
            "Commonly cited as Strawberry Fields × Haze", listOf(M, C, P),
            "Sweet strawberry", "Uplifting and energetic",
            "Green buds with red-orange pistils",
            PlantHeight.TALL, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Likes a warm, dry autumn; stretches in flower.",
        ),
        "Alaskan Thunderfuck" to StrainProfile(
            "Northern California sativa crossed with Russian genetics, developed in Alaska's Matanuska Valley", listOf(T, C, M),
            "Pine, lemon and earthy skunk, with a hint of diesel", "Energetic, euphoric and creative",
            "Light-green buds thick with trichomes and orange pistils",
            PlantHeight.MEDIUM, Difficulty.MODERATE, YieldLevel.MEDIUM,
            "Hardier in cool weather than most sativas, but still wants a dry finish. Keep airflow up as the buds fill out.",
        ),
    )

    /** The profile for [strainName] or the well-known strain it's a version of, e.g. "Blue Dream Auto". */
    fun profile(strainName: String): StrainProfile? = Varieties.strain(strainName)?.let { profiles[it.name] }

    /** Names of every well-known strain with a profile. */
    val profiledStrains: Set<String> get() = profiles.keys

    fun describe(strainName: String, genetics: Genetics?, autoflower: Boolean): StrainDescription {
        val known = Varieties.strain(strainName)
        val profile = known?.let { profiles[it.name] }
        val lean = genetics ?: known?.genetics
        val (height, heightNote) = when {
            autoflower -> {
                val h = if (lean == Genetics.SATIVA || lean == Genetics.SATIVA_DOMINANT) PlantHeight.MEDIUM else PlantHeight.COMPACT
                h to "Autoflowers usually stay smaller than photoperiod plants: most finish at 60–120 cm (2–4 ft)."
            }
            profile != null -> profile.height to "Typical for ${known?.name ?: strainName.trim()}; training and pot size change it a lot."
            else -> when (lean) {
                Genetics.INDICA, Genetics.INDICA_DOMINANT -> PlantHeight.COMPACT
                Genetics.SATIVA, Genetics.SATIVA_DOMINANT -> PlantHeight.TALL
                else -> PlantHeight.MEDIUM
            } to "Typical for its genetics; training and pot size change it a lot."
        }
        val profileOf = known?.name?.takeIf { profile != null && !it.equals(strainName.trim(), ignoreCase = true) }
        return StrainDescription(profile, profileOf, height, heightNote, conditions(lean, autoflower))
    }

    /** Target temperature, humidity and light for each stage, adjusted for dense indica buds and autos. */
    fun conditions(genetics: Genetics?, autoflower: Boolean): List<GrowCondition> {
        val dense = genetics == Genetics.INDICA || genetics == Genetics.INDICA_DOMINANT
        val vegLight = if (autoflower) "18/6 or 20/4, 300–600 PPFD" else "18/6, 400–600 PPFD"
        val flowerLight = if (autoflower) "Keep 18/6 or 20/4, 600–900 PPFD" else "12/12, 600–900 PPFD"
        return listOf(
            GrowCondition("Seedling", "20–25 °C (68–77 °F)", "65–70% RH", if (autoflower) "18/6 or 20/4, 200–300 PPFD" else "18/6, 200–300 PPFD"),
            GrowCondition("Vegetative", "22–28 °C (72–82 °F)", "50–65% RH", vegLight),
            GrowCondition(
                "Flowering",
                "20–26 °C (68–79 °F); nights 4–8 °C cooler",
                if (dense) "40–45% RH (dense buds)" else "40–50% RH",
                flowerLight,
            ),
            GrowCondition("Last 2 weeks", "18–24 °C (64–75 °F)", "35–45% RH", if (autoflower) "As before" else "12/12; some growers dim slightly"),
        )
    }
}
