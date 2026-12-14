package com.z.grow.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** How well a plant suits the user's outdoor location. */
enum class Fit(val label: String) {
    GOOD("Good fit for your area"),
    FAIR("Possible with care"),
    POOR("Poor fit outdoors"),
}

/** A titled group of recommendations, such as feeding or curing. */
data class GuideSection(val title: String, val items: List<String>)

/** A line of the sowing calendar: one date, or a range. */
data class GuideDate(val label: String, val from: LocalDate, val to: LocalDate? = null)

/** Advice for one plant: what it is, where it thrives, how to grow it and, with a location, when. */
data class GrowGuide(
    val title: String,
    val summary: String,
    /** Where the figures come from, so the user knows how far to trust them. */
    val basis: String,
    /** Strain- or variety-specific notes, if we know it. */
    val notes: String?,
    /** Climates and regions where it does best outdoors. */
    val climate: String,
    val practices: List<String>,
    /** Sowing dates for the user's location; null when no location is set. */
    val local: LocalGuide?,
    /** Feeding, watering, harvest and curing advice, where we have it. */
    val care: List<GuideSection> = emptyList(),
)

data class LocalGuide(
    val locationName: String,
    /** e.g. "2027 season" or "2026–27 season". */
    val seasonLabel: String,
    val fit: Fit?,
    val fitReason: String,
    val dates: List<GuideDate>,
    val notes: List<String>,
)

object GrowGuides {
    /** Breeders whose whole lineup is autoflowering, even where names don't say "Auto". */
    private val autoOnlyBreeders = setOf("mephisto genetics", "night owl seeds")

    private val cannabisGenetics = setOf(
        Genetics.INDICA, Genetics.INDICA_DOMINANT, Genetics.HYBRID, Genetics.SATIVA_DOMINANT, Genetics.SATIVA,
    )

    fun forPlant(
        plant: Plant,
        environment: GrowEnvironment?,
        location: GrowLocation?,
        today: LocalDate = LocalDate.now(),
    ): GrowGuide {
        val ctx = GuideContext(plant, environment, location, today)
        return when (plant.type) {
            PlantType.CANNABIS -> cannabis(ctx)
            PlantType.TOMATO -> tomato(ctx)
            PlantType.PEPPER -> pepper(ctx)
            PlantType.HERB -> herb(ctx)
            PlantType.LEAFY_GREEN -> leafyGreen(ctx)
            PlantType.MICROGREENS -> microgreens(ctx)
            else -> general(ctx)
        }
    }

    fun isAutoflower(plant: Plant): Boolean =
        plant.source == PlantSource.AUTOFLOWER ||
            plant.genetics == Genetics.RUDERALIS ||
            Regex("\\bauto(flower(ing)?|matic)?\\b", RegexOption.IGNORE_CASE).containsMatchIn(plant.strain) ||
            plant.manufacturer.trim().lowercase() in autoOnlyBreeders ||
            // Some autos don't say so in their name (Royal Queen's Quick One, Easy Bud…).
            BreederFigures.lookup(plant.manufacturer, plant.strain)?.autoflower == true

    private class GuideContext(val plant: Plant, val environment: GrowEnvironment?, val location: GrowLocation?, val today: LocalDate) {
        val medium: GrowMedium? get() = environment?.medium

        /**
         * Builds the local guide for the next season that's still usable: the first one whose
         * last sowing date ([LocalPlan.lastSowing]) hasn't passed.
         */
        fun local(build: (Season) -> LocalPlan): LocalGuide? {
            val loc = location ?: return null
            val (p, year) = (today.year - 1..today.year + 1).asSequence()
                .map { build(loc.season(it)) to it }
                .firstOrNull { (candidate, _) -> !candidate.lastSowing.isBefore(today) }
                ?: (build(loc.season(today.year + 1)) to today.year + 1)
            val seasonLabel = if (loc.southern) "$year–${(year + 1) % 100} season" else "$year season"
            val envNote = when (environment?.type) {
                EnvironmentType.INDOOR -> "This plant is in an indoor space, so you can start it any time. These outdoor dates are for reference."
                EnvironmentType.GREENHOUSE -> "In a greenhouse you can usually plant out 2–4 weeks earlier, and keep going 2–4 weeks later, than these outdoor dates."
                else -> null
            }
            return LocalGuide(loc.label, seasonLabel, p.fit, p.fitReason, p.dates, listOfNotNull(envNote) + p.notes)
        }
    }

    private class LocalPlan(
        val fit: Fit?,
        val fitReason: String,
        val dates: List<GuideDate>,
        val notes: List<String>,
        val lastSowing: LocalDate,
    )

    private fun weeks(n: Int): Long = n * 7L

    private fun phAdvice(medium: GrowMedium?, soil: String): String = when (medium) {
        GrowMedium.LIVING_SOIL -> "Living soil buffers its own pH (around $soil): water with clean, dechlorinated water and feed the soil, not the plant."
        GrowMedium.SOIL -> "In soil, keep water pH around $soil."
        GrowMedium.COCO, GrowMedium.SOILLESS, GrowMedium.HYDRO, GrowMedium.ROCKWOOL, GrowMedium.AQUAPONIC ->
            "In ${medium.label.lowercase()}, keep pH between 5.5 and 6.5 and feed a little with most waterings."
        else -> "Keep pH around $soil in soil, or 5.5–6.5 in coco and hydro."
    }

    private fun range(r: IntRange) = if (r.first == r.last) "${r.first}" else "${r.first}–${r.last}"

    // ---------------------------------------------------------------- cannabis

    private enum class Lean { INDICA, HYBRID, SATIVA }

    private fun cannabis(ctx: GuideContext): GrowGuide {
        val plant = ctx.plant
        val known = Varieties.strain(plant.strain)
        val published = BreederFigures.lookup(plant.manufacturer, plant.strain)
        val auto = isAutoflower(plant)
        val chosen = plant.genetics.takeIf { it in cannabisGenetics }
        val genetics = chosen ?: published?.genetics ?: known?.genetics ?: Genetics.HYBRID
        val lean = when (genetics) {
            Genetics.INDICA, Genetics.INDICA_DOMINANT -> Lean.INDICA
            Genetics.SATIVA, Genetics.SATIVA_DOMINANT -> Lean.SATIVA
            else -> Lean.HYBRID
        }
        val flowerWeeks = published?.flowerWeeks?.takeIf { !auto } ?: known?.flowerWeeks ?: when (genetics) {
            Genetics.INDICA -> 7..9
            Genetics.INDICA_DOMINANT -> 8..9
            Genetics.SATIVA_DOMINANT -> 9..11
            Genetics.SATIVA -> 10..14
            else -> 8..10
        }
        val autoWeeks = published?.seedToHarvestWeeks ?: when (lean) {
            Lean.INDICA -> 9..11
            Lean.HYBRID -> 10..12
            Lean.SATIVA -> 11..13
        }
        // Some breeders give an auto's flowering phase rather than its whole cycle.
        val autoFlowerWeeks = published?.flowerWeeks?.takeIf { auto }

        val summary = if (auto) {
            "Autoflower · ${genetics.label} · " +
                (autoFlowerWeeks?.let { "flowers for about ${range(it)} weeks · " } ?: "") +
                "about ${range(autoWeeks)} weeks from seed to harvest"
        } else {
            "Photoperiod · ${genetics.label} · about ${range(flowerWeeks)} weeks of flowering"
        }
        val strainName = plant.strain.trim()
        val citation = BreederFigures.citation(plant.manufacturer)
        val basis = when {
            published != null && citation != null -> {
                val timed = (if (auto) published.seedToHarvestWeeks ?: published.flowerWeeks else published.flowerWeeks) != null
                val what = when {
                    published.genetics != null && timed -> "Genetics and timing"
                    published.genetics != null -> "Genetics"
                    else -> "Timing"
                }
                "$what from $citation." +
                    (if (!timed) " Flowering time isn't published, so it's estimated from the genetics." else "") +
                    (if (auto && published.seedToHarvestWeeks == null) " Seed to harvest is estimated." else "") +
                    " Phenotypes and conditions vary."
            }
            known != null -> "Typical figures for ${known.name}${if (auto) " (autoflower versions run on their own clock)" else ""}. Your breeder's notes may differ."
            chosen != null -> "Based on the genetics you picked. Breeder notes for ${strainName.ifBlank { "this strain" }} will be more precise."
            else -> "Genetics aren't set, so this assumes a balanced hybrid. Set Genetics above for a better estimate."
        }

        val climate = if (auto) {
            "Autoflowers grow outdoors almost anywhere with ${autoWeeks.last}–${autoWeeks.last + 2} frost-free weeks and plenty of sun: " +
                "from Canada, Scandinavia and the UK to the Mediterranean and Australia. In long, warm seasons you can fit two or three runs, " +
                "and they yield most under long midsummer days."
        } else {
            when (lean) {
                Lean.INDICA ->
                    "Does best outdoors in temperate climates from about 35° to 50° latitude — Northern California, the Pacific Northwest, " +
                        "southern Canada, the UK, the Netherlands and central Europe — and in dry Mediterranean climates. It finishes from late " +
                        "September to early October (late March to April in the southern hemisphere), ahead of most autumn rain and frost."
                Lean.HYBRID ->
                    "Does best in warm-temperate and Mediterranean climates, roughly 30° to 45° latitude: California, Spain, southern France, " +
                        "Italy, Greece, South Africa's Western Cape and southern Australia. It needs dry weather into mid-October " +
                        "(mid-April in the southern hemisphere)."
                Lean.SATIVA ->
                    "Does best in warm climates with long, frost-free autumns, roughly below 35° latitude: Southern California, Spain's " +
                        "Mediterranean coast, Morocco, South Africa, Australia, Mexico, the Caribbean, Colombia and Southeast Asia. Flowering " +
                        "runs into late October or November (April–May in the southern hemisphere), so farther from the equator it only finishes " +
                        "where the first frost comes late and autumns stay dry. Check the sowing times for your location below."
            }
        }

        val practices = buildList {
            add("Give it full sun: at least 6 hours of direct light outdoors, ideally 8 or more.")
            add(phAdvice(ctx.medium, "6.0–7.0"))
            if (auto) {
                add("Sow straight into the final container (11–20 L / 3–5 gal or larger): autos can't make up days lost to transplant shock.")
                add("Train gently: low-stress bending is fine, but avoid topping after week 3 and heavy defoliation.")
                add("Indoors, run 18/6 or 20/4 from seed to harvest — no flip to 12/12 needed.")
            } else {
                add("Outdoors, start in small pots and plant out after the last frost into a big container (50 L / 15 gal or more) or the ground.")
                val stretch = when (lean) {
                    Lean.INDICA -> "about 1.5×"
                    Lean.HYBRID -> "1.5–2×"
                    Lean.SATIVA -> "2–3×"
                }
                add("Indoors, veg under 18/6, then flip to 12/12 to flower. Expect plants to grow $stretch taller after the flip.")
                add("Top or bend (LST) during veg for an even canopy with more main colas.")
            }
            when (lean) {
                Lean.INDICA -> add("Dense buds are prone to bud rot: thin inner leaves for airflow and harvest before long autumn rains.")
                Lean.HYBRID -> add("Support heavy branches with stakes or a trellis by mid-flower.")
                Lean.SATIVA -> add("Plan for height: stake or trellis early, and give it the longest season you can.")
            }
            if (ctx.plant.source == PlantSource.REGULAR) {
                add("Regular seeds are about half male. Check at pre-flower and remove males before they release pollen.")
            }
            add("Outdoors, check for caterpillars and bud rot every few days from mid-flower, and remove any brown, mushy buds at once.")
        }

        val care = listOf(
            GuideSection("Feeding", cannabisFeeding(ctx.medium, lean, auto)),
            GuideSection("Watering", cannabisWatering(ctx.medium, lean, auto)),
            GuideSection("Harvest", cannabisHarvest(lean, auto, flowerWeeks, autoWeeks, autoFlowerWeeks)),
            GuideSection("Drying & curing", cannabisCuring(lean)),
        ) + listOfNotNull(
            ctx.location?.takeIf { it.humidAutumn && ctx.environment?.type != EnvironmentType.INDOOR }?.let { loc ->
                GuideSection(
                    "Heavy dew and autumn damp",
                    DampAutumn.advice(loc, ctx.today, auto, lean == Lean.INDICA, known?.name ?: strainName),
                )
            },
        )
        val local = ctx.local { s -> if (auto) autoPlan(s, autoWeeks) else photoPlan(s, lean, flowerWeeks) }
        return GrowGuide(strainName.ifBlank { "Cannabis" }, summary, basis, known?.notes, climate, practices, local, care)
    }

    private fun cannabisFeeding(medium: GrowMedium?, lean: Lean, auto: Boolean): List<String> = buildList {
        add(
            when (medium) {
                GrowMedium.LIVING_SOIL ->
                    "Living soil feeds the plant through its soil life: top-dress with compost or dry amendments every 3–4 weeks, and add a " +
                        "bloom top-dress (more phosphorus and potassium) ${if (auto) "around week 4" else "at the flip to flower"}. Skip bottled salts."
                GrowMedium.SOIL ->
                    "Fresh potting soil with fertiliser usually carries a plant for 3–4 weeks. After that, feed at about half strength every second or third watering."
                GrowMedium.COCO, GrowMedium.SOILLESS, GrowMedium.ROCKWOOL ->
                    "${medium.label} holds almost no nutrients: feed a little with most waterings from the first true leaves, and add Cal-Mag, which it tends to lock up."
                GrowMedium.HYDRO, GrowMedium.AQUAPONIC ->
                    "In ${medium.label.lowercase()} systems nutrients go straight to the roots: check EC and pH daily and change the reservoir every 7–14 days."
                else ->
                    "In soil, fresh potting mix feeds the plant for its first 3–4 weeks; in coco or hydro, feed a little with most waterings from the first true leaves."
            },
        )
        if (medium != GrowMedium.LIVING_SOIL) {
            add(
                if (auto) {
                    "Autos are light feeders: about half to three-quarters of the photoperiod strength (EC 0.8–1.4), starting gently around week 2."
                } else {
                    "Typical strength (EC): 0.4–0.8 for seedlings, 1.0–1.6 in veg and 1.4–2.0 in flower. Start low and raise it only while leaves stay deep green with clean tips."
                },
            )
        }
        add(
            "Use a higher-nitrogen feed in veg. " +
                (if (auto) "Once pistils show (around week 4), " else "From 2–3 weeks after the flip, ") +
                "cut nitrogen and raise phosphorus and potassium: too much nitrogen late in flower leaves harsh, green-tasting buds.",
        )
        add(
            when (lean) {
                Lean.INDICA -> "Indica-leaning plants are usually hungry in flower, since dense buds need plenty of potassium. Feed toward the upper end, and back off at the first burnt tips."
                Lean.HYBRID -> "Balanced hybrids usually do well on a middle-of-the-range feed."
                Lean.SATIVA -> "Sativa-leaning plants are usually lighter feeders: stay at the lower end of the range, especially with nitrogen once flowering starts."
            },
        )
        add("Read the leaves: pale lower leaves mean hungry (usually nitrogen), burnt or clawed tips mean too much, and rusty spots or yellowing between veins on new growth often point to calcium or magnesium, especially under LEDs.")
        add(
            when (medium) {
                GrowMedium.LIVING_SOIL -> "Living soil doesn't need a flush before harvest: just water as usual."
                GrowMedium.SOIL -> "Ease off feeding in the last 1–2 weeks and let the plant use up what's in the soil."
                else -> "In the last 1–2 weeks many growers switch to plain, pH-adjusted water (a flush), or ease right off the feed in soil."
            },
        )
    }

    private fun cannabisWatering(medium: GrowMedium?, lean: Lean, auto: Boolean): List<String> = buildList {
        add(
            when (medium) {
                GrowMedium.COCO, GrowMedium.SOILLESS ->
                    "Water coco often and never let it dry out completely: once roots fill the pot, water to 10–20% runoff every day or two (daily for big plants in flower)."
                GrowMedium.ROCKWOOL ->
                    "Don't let rockwool dry out: water little and often, aiming for 10–20% runoff over the day."
                GrowMedium.HYDRO, GrowMedium.AQUAPONIC ->
                    "Keep the reservoir at 18–21 °C (65–70 °F) with an air stone: warm, still water holds little oxygen and invites root rot."
                GrowMedium.LIVING_SOIL ->
                    "Keep living soil evenly moist, never soggy or bone dry, so the soil life keeps working. A mulch layer on top slows drying."
                else ->
                    "Water deeply until a little runs out the bottom, then wait until the top 2–3 cm (1 inch) is dry and the pot feels light: usually every 2–4 days, more often in flower and heat. Constantly wet roots invite rot and fungus gnats."
            },
        )
        add(
            if (auto) {
                "Autos sit in their final pot from day one: water a small circle around the seedling and widen it as roots spread, so the whole pot never sits wet."
            } else {
                "Seedlings need very little: water a small circle around the stem until roots reach the edge of the pot. Overwatering is the most common way to lose them."
            },
        )
        add("Use room-temperature, pH-adjusted water. Let heavily chlorinated tap water stand overnight, or filter it.")
        add("Water need peaks in mid-flower, when a big plant can drink several litres (about a gallon) a day. Water early in the day and keep water off the buds.")
        when (lean) {
            Lean.INDICA -> add("Dense buds hold moisture: water in the morning so humidity drops by night, and keep humidity under 50% in late flower to prevent bud rot.")
            Lean.SATIVA -> add("Tall sativa-leaning plants with big root systems drink a lot in the stretch: check pots daily then, and don't let them wilt.")
            Lean.HYBRID -> add("Keep humidity around 40–50% in late flower to keep bud rot away.")
        }
        add("Use the plant's watering schedule as a reminder, then check the pot rather than the calendar: lift it or push a finger in before you water.")
    }

    private fun cannabisHarvest(lean: Lean, auto: Boolean, flowerWeeks: IntRange, autoWeeks: IntRange, autoFlowerWeeks: IntRange?): List<String> = buildList {
        add(
            if (auto) {
                "Expect harvest about ${range(autoWeeks)} weeks after the seed sprouts" +
                    (autoFlowerWeeks?.let { ", after about ${range(it)} weeks of flowering" } ?: "") +
                    ". Some autos run longer: go by the trichomes, not the calendar."
            }
            else "Expect harvest about ${range(flowerWeeks)} weeks after the flip to 12/12 (or after flowering starts outdoors). Go by the trichomes, not the calendar.",
        )
        add(
            when (lean) {
                Lean.INDICA -> "Check trichomes with a 60× loupe on the buds, not the sugar leaves. For the heavier, more relaxing effect indicas are grown for, wait until they're mostly cloudy with 20–30% amber."
                Lean.HYBRID -> "Check trichomes with a 60× loupe on the buds, not the sugar leaves. Harvest when most are cloudy with 10–20% amber."
                Lean.SATIVA -> "Check trichomes with a 60× loupe on the buds, not the sugar leaves. For a brighter, more uplifting effect, harvest when most are cloudy with only 5–10% amber."
            },
        )
        add("Most pistils (hairs) turning orange-brown and curling in is an early sign; clear trichomes mean it's not ready yet.")
        if (lean == Lean.SATIVA) add("Sativas often ripen top-down: you can take the tops first and give the lower buds another week.")
        add("Outdoors, harvest ahead of long rain or a hard frost, even a few days early: rot spreads fast through ripe buds.")
        add("Wet-trim right after the chop if your drying room is humid; hang whole branches and trim once dry if it's dry, for a slower dry and better flavour.")
    }

    private fun cannabisCuring(lean: Lean): List<String> = buildList {
        add("Dry in the dark at about 15–21 °C (60–70 °F) and 55–62% humidity, with gentle air movement in the room but not blowing on the buds, for 7–14 days.")
        add("It's ready when small stems snap rather than bend and buds feel dry outside but still slightly springy.")
        when (lean) {
            Lean.INDICA -> add("Dense indica buds dry slowly from the inside. If the humidity in the jar climbs past 65% within hours, take them out and hang them another day or two.")
            Lean.SATIVA -> add("Airy, foxtailed sativa buds dry fast: keep the room at the cool, humid end of the range so they take at least a week.")
            Lean.HYBRID -> add("Aim for a slow dry of 10 days or more: fast-dried buds taste grassy and harsh.")
        }
        add("Trim, then fill airtight glass jars about three-quarters full.")
        add("Open the jars for a few minutes once or twice a day in the first week (burping), every few days in weeks 2–3, then weekly.")
        add("Aim for 58–62% humidity in the jar: a small hygrometer or a 62% humidity pack helps. Above 65% risks mould, so let the buds air out for a few hours.")
        add("Cure for at least 2 weeks; flavour and smoothness keep improving for 4–8 weeks. Store the jars somewhere cool and dark.")
        add("Move the plant to the Drying stage and then Curing, and the app will count down the days for you.")
    }

    private fun photoPlan(s: Season, lean: Lean, flowerWeeks: IntRange): LocalPlan {
        if (s.location.tropical) {
            val from = s.at(3, 1)
            val to = s.at(5, 15)
            val fit = if (lean == Lean.SATIVA) Fit.GOOD else Fit.FAIR
            return LocalPlan(
                fit = fit,
                fitReason = if (lean == Lean.SATIVA) "Sativas are at home near the equator." else "Indica-leaning plants flower early and stay small this close to the equator, and dense buds struggle in humid heat.",
                dates = listOf(GuideDate("Sow", from, to)),
                notes = listOf(
                    "Near the equator days stay close to 12 hours all year, so photoperiod plants start flowering within a few weeks of sowing. " +
                        "Many growers add a few hours of light at night for the first month so plants can grow first.",
                    "Time the harvest for the drier months if your area has a rainy season.",
                ),
                lastSowing = to,
            )
        }
        val longDays = s.firstDayWithAtLeast(13.0)
        val plantOut = if (s.frostFree) longDays ?: s.at(3, 21) else maxOf(s.lastFrost.plusDays(7), longDays ?: s.lastFrost)
        var latest = s.solstice.minusDays(14)
        if (latest.isBefore(plantOut)) latest = plantOut
        val threshold = minOf(14.0, s.dayLength(s.solstice) - 0.5)
        val onset = s.firstDayBelow(threshold)
        val harvestFrom = onset.plusDays(weeks(flowerWeeks.first))
        val harvestTo = onset.plusDays(weeks(flowerWeeks.last))

        val dew = DampAutumn.start(s)
        val (fit, reason) = when {
            s.frostFree -> Fit.GOOD to "No hard frost here, so it has time to finish."
            !harvestTo.isAfter(s.firstFrost.minusDays(7)) -> {
                val spare = ChronoUnit.WEEKS.between(harvestTo, s.firstFrost)
                val beforeFrost = "Should finish about $spare week${if (spare == 1L) "" else "s"} before the average first frost"
                if (dew != null && harvestTo.isAfter(dew.plusDays(DampAutumn.TOLERABLE_DAYS))) {
                    Fit.FAIR to "$beforeFrost, but harvest runs well into the heavy-dew weeks (from about ${DampAutumn.format(dew)}), " +
                        "when bud rot is the main risk. A faster, mould-resistant strain or a clear roof over the plants is safer."
                } else {
                    Fit.GOOD to "$beforeFrost."
                }
            }
            !harvestFrom.isAfter(s.firstFrost) -> Fit.FAIR to "Finishes close to the first frost: be ready to cover plants or harvest a little early. A greenhouse or a faster strain is safer."
            else -> Fit.POOR to "Probably won't finish before the first frost outdoors. Try a greenhouse, a faster indica or an autoflower."
        }
        val dates = buildList {
            add(GuideDate("Start seeds indoors", plantOut.minusDays(28), plantOut.minusDays(14)))
            add(GuideDate("Plant outside", plantOut))
            add(GuideDate("Latest sowing for a good-sized plant", latest))
            add(GuideDate("Flowering starts (approx.)", onset))
            add(GuideDate("Harvest (approx.)", harvestFrom, harvestTo))
            dew?.let { add(GuideDate("Heavy dew season starts (approx.)", it)) }
            if (!s.frostFree) add(GuideDate("Average first frost", s.firstFrost))
        }
        val notes = buildList {
            if (dew != null && fit == Fit.GOOD && harvestTo.isAfter(dew)) {
                add("Harvest lands as the heavy dew starts: check the biggest buds every day or two in the last weeks.")
            }
            add("Photoperiod plants start flowering once nights grow long enough after midsummer, whenever they were sown. Earlier starts make bigger plants, not earlier harvests.")
            if (s.frostFree) add("Don't plant out much earlier than shown: on short spring days young plants can start flowering early.")
            if (lean == Lean.SATIVA && abs(s.location.latitude) > 42) add("Sativas often run into autumn rain and cold this far from the equator.")
            else if (lean == Lean.SATIVA && abs(s.location.latitude) > 35 && fit != Fit.POOR) {
                add("You're farther from the equator than this strain likes, but your first frost comes late enough for it to finish. Autumn damp is the bigger risk here: give it airflow and check the biggest buds for mould in the last weeks.")
            }
        }
        return LocalPlan(fit, reason, dates, notes, latest)
    }

    private fun autoPlan(s: Season, autoWeeks: IntRange): LocalPlan {
        if (s.location.tropical) {
            return LocalPlan(
                fit = Fit.GOOD,
                fitReason = "Warm all year, so autoflowers can be sown any month.",
                dates = emptyList(),
                notes = listOf(
                    "Sow any time of year. Plan so harvest lands in drier weather if your area has a rainy season.",
                    "Seed to harvest takes about ${range(autoWeeks)} weeks.",
                ),
                lastSowing = s.start.plusYears(1).minusDays(1),
            )
        }
        val earliest = if (s.frostFree) s.firstDayWithAtLeast(12.0) ?: s.at(3, 21) else s.lastFrost.plusDays(7)
        val beforeFrost = s.firstFrost.minusDays(weeks(autoWeeks.last) + 7)
        // Without frost the limit is shortening days: sowings after late summer stay tiny.
        val latest = if (s.frostFree) minOf(beforeFrost, s.at(8, 15)) else beforeFrost
        if (latest.isBefore(earliest)) {
            return LocalPlan(
                fit = Fit.POOR,
                fitReason = "The frost-free season is shorter than an autoflower needs (about ${autoWeeks.last} weeks). Start it indoors or in a greenhouse.",
                dates = listOf(GuideDate("Average last frost", s.lastFrost), GuideDate("Average first frost", s.firstFrost)),
                notes = emptyList(),
                lastSowing = earliest,
            )
        }
        val runs = (ChronoUnit.DAYS.between(earliest, latest) / weeks(autoWeeks.last)).toInt() + 1
        val dates = buildList {
            add(GuideDate("Sow outdoors", earliest, latest))
            add(GuideDate("Harvest of the first sowing (approx.)", earliest.plusDays(weeks(autoWeeks.first)), earliest.plusDays(weeks(autoWeeks.last))))
            val dew = DampAutumn.start(s)
            val beatTheDew = dew?.minusDays(weeks(autoWeeks.last))
            if (beatTheDew != null && !beatTheDew.isBefore(earliest) && beatTheDew.isBefore(latest)) {
                add(GuideDate("Sow by, to harvest before the heavy dew", beatTheDew))
            }
            dew?.let { add(GuideDate("Heavy dew season starts (approx.)", it)) }
            if (!s.frostFree) add(GuideDate("Average first frost", s.firstFrost))
        }
        val notes = buildList {
            if (DampAutumn.start(s) != null) {
                add("Autos sown in late spring finish in late summer, before the dew and autumn damp that rot photoperiod buds here.")
            }
            add("Sow where it will finish: autos don't need a transplant. Late-spring sowings get the longest days and the biggest plants; later sowings stay smaller.")
            if (s.frostFree) add("Under about 12 hours of daylight (winter) autos stay small, so sow from spring to late summer.")
        }
        val reason = if (runs >= 2) "Time for about $runs back-to-back runs outdoors." else "Time for one run outdoors."
        return LocalPlan(Fit.GOOD, reason, dates, notes, latest)
    }

    // ---------------------------------------------------------------- garden crops

    /** Warm-season crops started indoors and planted out after frost (tomatoes, peppers, basil). */
    private fun warmPlan(
        s: Season,
        days: IntRange?,
        sowWeeksBefore: IntRange,
        plantOutDaysAfter: IntRange,
        hotClimateNote: String,
    ): LocalPlan {
        val hot = s.frostFree && abs(s.location.latitude) < 30
        if (hot) {
            val dates = listOf(
                GuideDate("Sow (spring crop)", s.at(1, 1), s.at(2, 15)),
                GuideDate("Plant out (spring crop)", s.at(2, 1), s.at(3, 31)),
                GuideDate("Sow (autumn crop)", s.at(7, 15), s.at(8, 15)),
                GuideDate("Plant out (autumn crop)", s.at(8, 15), s.at(9, 15)),
            )
            return LocalPlan(Fit.GOOD, "Frost-free, so two crops a year are possible.", dates, listOf(hotClimateNote), s.at(8, 15))
        }
        val sowFrom: LocalDate
        val sowTo: LocalDate
        val outFrom: LocalDate
        val outTo: LocalDate
        if (s.frostFree) {
            sowFrom = s.at(1, 15)
            sowTo = s.at(3, 15)
            outFrom = s.at(3, 1)
            outTo = s.at(5, 31)
        } else {
            sowFrom = s.lastFrost.minusDays(weeks(sowWeeksBefore.last))
            sowTo = s.lastFrost.minusDays(weeks(sowWeeksBefore.first))
            outFrom = s.lastFrost.plusDays(plantOutDaysAfter.first.toLong())
            outTo = s.lastFrost.plusDays(plantOutDaysAfter.last.toLong())
        }
        val dates = buildList {
            add(GuideDate("Start seeds indoors", sowFrom, sowTo))
            add(GuideDate("Plant outside", outFrom, outTo))
            if (days != null) add(GuideDate("First harvest (approx.)", outFrom.plusDays(days.first.toLong()), outTo.plusDays(days.last.toLong())))
            if (!s.frostFree) add(GuideDate("Average first frost", s.firstFrost))
        }
        val (fit, reason) = when {
            s.frostFree -> Fit.GOOD to "No hard frost here, so the season is long enough."
            days == null -> null to ""
            else -> {
                val season = ChronoUnit.DAYS.between(outFrom, s.firstFrost)
                when {
                    season >= days.last + 21 -> Fit.GOOD to "About $season days from planting out to first frost: plenty for this variety."
                    season >= days.first -> Fit.FAIR to "A tight season for this variety: plant out as early as you safely can and warm the soil with black plastic or a cloche."
                    else -> Fit.POOR to "Only about $season days from planting out to first frost. Pick an earlier variety or grow it under cover."
                }
            }
        }
        return LocalPlan(fit, reason, dates, emptyList(), outTo)
    }

    private fun tomato(ctx: GuideContext): GrowGuide {
        val v = Varieties.variety(PlantType.TOMATO, ctx.plant.strain)
        val days = v?.days ?: 70..85
        val name = v?.name ?: ctx.plant.strain.trim().ifBlank { "Tomato" }
        return GrowGuide(
            title = name,
            summary = "Tomato · about ${range(days)} days from transplant to first ripe fruit",
            basis = if (v != null) "Typical figures for ${v.name}." else "General tomato figures. Your seed packet's days to maturity will be more precise.",
            notes = v?.notes,
            climate = "Grows outdoors wherever summers are warm and sunny for 3 months or more: days of 21–29 °C (70–85 °F) and nights above 10 °C (50 °F). " +
                "It thrives in Mediterranean climates, much of the US and southern Canada, southern and central Europe, Australia and New Zealand. " +
                "In cool, short summers choose early varieties; in hot climates it fruits best in spring and autumn.",
            practices = listOf(
                "Full sun: 8 hours or more.",
                phAdvice(ctx.medium, "6.2–6.8"),
                "Harden seedlings off over 7–10 days before planting out, and plant deep: roots grow along the buried stem.",
                "Water deeply and evenly; swings between dry and wet cause blossom-end rot and split fruit. Mulch to keep moisture steady.",
                "Stake or cage at planting. Indeterminate types keep growing all season, so pinch side shoots to one or two main stems.",
                "Feed a balanced fertiliser until flowering, then a higher-potassium tomato feed.",
                "Remove leaves touching the soil and water at the base to slow early blight and septoria.",
            ),
            local = ctx.local { s ->
                warmPlan(s, days, 6..8, 7..21, "In hot climates fruit stops setting once days pass about 32 °C (90 °F), so grow through spring and again in autumn rather than midsummer.")
            },
        )
    }

    private fun pepper(ctx: GuideContext): GrowGuide {
        val v = Varieties.variety(PlantType.PEPPER, ctx.plant.strain)
        val days = v?.days ?: 70..85
        val superhot = days.last >= 100
        val name = v?.name ?: ctx.plant.strain.trim().ifBlank { "Pepper" }
        return GrowGuide(
            title = name,
            summary = "Pepper · about ${range(days)} days from transplant to first ripe fruit",
            basis = if (v != null) "Typical figures for ${v.name}." else "General pepper figures. Your seed packet's days to maturity will be more precise.",
            notes = v?.notes,
            climate = "Loves heat: grows best outdoors with long, hot summers (days 24–32 °C / 75–90 °F) such as the US South and Southwest, Mexico, " +
                "the Mediterranean, India, Southeast Asia and northern Australia. In cooler climates (UK, northern Europe, Canada) " +
                (if (superhot) "superhots really need a greenhouse or polytunnel." else "it does best in a greenhouse or a sunny, sheltered spot."),
            practices = listOf(
                "Full sun and warmth. Germinate seeds at 27–30 °C (80–85 °F) with a heat mat: germination can take ${if (superhot) "2–4" else "1–3"} weeks.",
                phAdvice(ctx.medium, "6.0–6.8"),
                "Don't plant out until nights stay above 13 °C (55 °F): cold soil stalls peppers for weeks.",
                "Water evenly and mulch; fluctuations cause blossom-end rot. Ease off a little once fruit is ripening for more heat.",
                "Go light on nitrogen once flowering starts, or you'll get leaves instead of fruit.",
                "Stake larger plants: a full fruit load can snap branches.",
                "In frost-free areas peppers are perennial: cut back after harvest for a second season.",
            ),
            local = ctx.local { s ->
                warmPlan(
                    s,
                    days,
                    if (superhot) 10..12 else 8..10,
                    14..28,
                    "Peppers handle heat better than tomatoes, but flowers drop in heat waves above about 35 °C (95 °F): give afternoon shade in midsummer.",
                )
            },
        )
    }

    private enum class HerbKind { WARM, COOL, PARSLEY, PERENNIAL }

    private fun herbKind(name: String?): HerbKind? = when (name) {
        "Genovese Basil", "Thai Basil" -> HerbKind.WARM
        "Cilantro", "Dill" -> HerbKind.COOL
        "Italian Parsley", "Curly Parsley" -> HerbKind.PARSLEY
        "Mint", "Rosemary", "Thyme", "Oregano", "Chives", "Sage" -> HerbKind.PERENNIAL
        else -> null
    }

    private fun herb(ctx: GuideContext): GrowGuide {
        val v = Varieties.variety(PlantType.HERB, ctx.plant.strain)
        val kind = herbKind(v?.name)
        val name = v?.name ?: ctx.plant.strain.trim().ifBlank { "Herb" }
        val climate = when (kind) {
            HerbKind.WARM -> "A heat lover: thrives outdoors in warm summers anywhere, from the Mediterranean and US South to Southeast Asia (where it grows year-round). Cold nights below 10 °C (50 °F) blacken leaves."
            HerbKind.COOL -> "A cool-season herb: best in mild spring and autumn weather in temperate climates, and through winter in Mediterranean and subtropical ones. Bolts quickly in summer heat."
            HerbKind.PARSLEY -> "Grows in almost any temperate climate, from the UK and northern Europe to the Mediterranean, and handles light frost. Struggles in tropical heat."
            HerbKind.PERENNIAL -> "A hardy Mediterranean-style perennial (mint and chives are even hardier): does best in sunny, well-drained spots across temperate and Mediterranean climates."
            null -> "Most culinary herbs grow well outdoors in temperate and Mediterranean climates with full sun and well-drained soil."
        }
        return GrowGuide(
            title = name,
            summary = "Herb · " + when (kind) {
                HerbKind.WARM -> "tender annual"
                HerbKind.COOL -> "cool-season annual"
                HerbKind.PARSLEY -> "hardy biennial, grown as an annual"
                HerbKind.PERENNIAL -> "perennial"
                null -> "check the packet for hardiness"
            } + (v?.let { " · first harvest about ${range(it.days)} days from seed" } ?: ""),
            basis = if (v != null) "Typical figures for ${v.name}." else "General herb advice. Your seed packet will have specifics.",
            notes = v?.notes,
            climate = climate,
            practices = listOf(
                "At least 6 hours of sun; Mediterranean herbs (rosemary, thyme, oregano, sage) want more and prefer lean soil.",
                phAdvice(ctx.medium, "6.0–7.0"),
                "Harvest often, taking no more than a third of the plant at a time: regular cutting keeps it bushy.",
                "Pinch off flower buds on leafy herbs (basil, cilantro, mint) to keep leaves coming, unless you want seeds.",
                "Water when the top few centimetres are dry; most herbs dislike soggy roots, woody ones especially.",
            ),
            local = ctx.local { s ->
                when (kind) {
                    HerbKind.WARM -> warmPlan(s, null, 4..6, 7..21, "In the tropics basil grows year-round; replace plants as they get woody.")
                    HerbKind.COOL -> coolPlan(s, v?.days ?: 45..60, directSow = true)
                    HerbKind.PARSLEY -> coolPlan(s, v?.days ?: 70..90, directSow = false)
                    HerbKind.PERENNIAL, null -> perennialPlan(s)
                }
            },
        )
    }

    private fun perennialPlan(s: Season): LocalPlan {
        if (s.frostFree) {
            val dates = listOf(
                GuideDate("Plant out (spring)", s.at(2, 1), s.at(4, 15)),
                GuideDate("Plant out (autumn)", s.at(9, 15), s.at(11, 15)),
            )
            return LocalPlan(Fit.GOOD, "Mild winters suit perennial herbs.", dates, listOf("Avoid planting in the hottest months."), s.at(11, 15))
        }
        val dates = listOf(
            GuideDate("Start seeds indoors", s.lastFrost.minusDays(weeks(10)), s.lastFrost.minusDays(weeks(8))),
            GuideDate("Plant outside", s.lastFrost, s.lastFrost.plusDays(21)),
        )
        val cold = abs(s.location.latitude) > 50
        return LocalPlan(
            if (cold) Fit.FAIR else Fit.GOOD,
            if (cold) "Hardy herbs are fine here; rosemary and sage need winter protection or a pot you can move indoors." else "Perennial herbs suit this climate.",
            dates,
            listOf("Seed is slow for woody herbs: nursery plants or cuttings are quicker."),
            s.lastFrost.plusDays(21),
        )
    }

    /** Cool-season crops sown in spring and again for autumn (greens, cilantro, dill, parsley). */
    private fun coolPlan(s: Season, days: IntRange, directSow: Boolean, frostHardy: Boolean = false): LocalPlan {
        if (s.frostFree) {
            val dates = listOf(
                GuideDate("Sow (late winter)", s.at(1, 15), s.at(2, 28)),
                GuideDate("Sow (autumn)", s.at(9, 15), s.at(11, 30)),
            )
            val tropical = s.location.tropical
            return LocalPlan(
                if (tropical) Fit.FAIR else Fit.GOOD,
                if (tropical) "Hot all year: grow in the coolest months, with afternoon shade, and choose heat-tolerant types." else "Grow it through the cool months.",
                dates,
                listOf("Summer heat makes it bolt (and lettuce germinates poorly above about 27 °C / 80 °F), so skip the hottest months."),
                s.at(11, 30),
            )
        }
        val spring = if (directSow) {
            val early = if (frostHardy) 42L else 28L
            GuideDate("Sow outdoors (spring)", s.lastFrost.minusDays(early), s.lastFrost.plusDays(14))
        } else {
            GuideDate("Start seeds indoors", s.lastFrost.minusDays(weeks(10)), s.lastFrost.minusDays(weeks(6)))
        }
        val autumnFrom = s.firstFrost.minusDays(days.last + 28L)
        val autumnTo = s.firstFrost.minusDays(days.first + (if (frostHardy) 0L else 14L))
        val dates = buildList {
            add(spring)
            if (!directSow) add(GuideDate("Plant outside", s.lastFrost.minusDays(14), s.lastFrost.plusDays(14)))
            add(GuideDate("Harvest from (approx.)", spring.from.plusDays(days.first.toLong())))
            if (autumnTo.isAfter(autumnFrom)) add(GuideDate("Sow again for autumn", autumnFrom, autumnTo))
            add(GuideDate("Average first frost", s.firstFrost))
        }
        return LocalPlan(
            Fit.GOOD,
            "Cool-season crop: fits spring and autumn here.",
            dates,
            listOf("Sow a little every 2–3 weeks for a steady supply; give afternoon shade once days get hot."),
            if (autumnTo.isAfter(autumnFrom)) autumnTo else spring.to ?: spring.from,
        )
    }

    private fun leafyGreen(ctx: GuideContext): GrowGuide {
        val v = Varieties.variety(PlantType.LEAFY_GREEN, ctx.plant.strain)
        val days = v?.days ?: 45..60
        val name = v?.name ?: ctx.plant.strain.trim().ifBlank { "Leafy greens" }
        val hardy = v?.name in setOf("Lacinato Kale", "Swiss Chard", "Spinach")
        return GrowGuide(
            title = name,
            summary = "Leafy green · cool-season · about ${range(days)} days from sowing",
            basis = if (v != null) "Typical figures for ${v.name}." else "General figures for salad greens. Your seed packet will be more precise.",
            notes = v?.notes,
            climate = "A cool-season crop: best at 10–24 °C (50–75 °F). Thrives in spring and autumn across temperate climates — the UK and northern Europe, " +
                "the Pacific Northwest, Canada, New Zealand — and through winter in Mediterranean and subtropical ones. Most types bolt in summer heat.",
            practices = listOf(
                "Full sun in spring and autumn; part shade in warm weather.",
                phAdvice(ctx.medium, "6.0–7.0"),
                "Keep soil evenly moist: drought makes leaves bitter and triggers bolting.",
                "Nitrogen drives leaf growth: work in compost before sowing and feed lightly every few weeks.",
                "Harvest outer leaves and let the centre keep growing, or cut whole heads in the cool of the morning.",
                "Net against slugs, aphids and cabbage caterpillars (on kale and bok choy).",
            ),
            local = ctx.local { s -> coolPlan(s, days, directSow = true, frostHardy = hardy) },
        )
    }

    private fun microgreens(ctx: GuideContext): GrowGuide {
        val v = Varieties.variety(PlantType.MICROGREENS, ctx.plant.strain)
        val days = v?.days ?: 7..14
        return GrowGuide(
            title = v?.name ?: ctx.plant.strain.trim().ifBlank { "Microgreens" },
            summary = "Microgreens · ready in about ${range(days)} days",
            basis = if (v != null) "Typical figures for ${v.name}." else "General microgreen figures.",
            notes = v?.notes,
            climate = "Grown indoors on a windowsill or under a light, so they suit any climate, any time of year. Best at 18–24 °C (65–75 °F).",
            practices = listOf(
                "Sow densely on a shallow tray of moist mix or a hemp mat; press seeds in rather than covering them.",
                "Keep them dark (a second tray on top, with a little weight) for 2–4 days until they lift the lid, then give bright light 12–16 hours a day.",
                "Water from below to keep leaves dry and prevent damping off; keep air moving with a small fan.",
                "Harvest with scissors just above the soil when the first leaves open, before true leaves get big.",
            ),
            local = ctx.location?.let {
                LocalGuide(it.name, "Any time", Fit.GOOD, "Grown indoors, so sow any time of year.", emptyList(), emptyList())
            },
        )
    }

    private fun general(ctx: GuideContext): GrowGuide {
        val type = ctx.plant.type
        val name = ctx.plant.strain.trim().ifBlank { type.label }
        val (climate, practices) = when (type) {
            PlantType.HOUSEPLANT ->
                "Houseplants are grown indoors; most are tropical and like 18–27 °C (65–80 °F), bright indirect light and some humidity. Many can summer outdoors in shade once nights stay above 13 °C (55 °F)." to listOf(
                    "Bright, indirect light for most; direct sun only for succulents and cacti.",
                    "Water when the top few centimetres are dry; empty saucers so roots never sit in water.",
                    "Feed lightly in spring and summer only, and repot when roots circle the pot.",
                )
            PlantType.FLOWER ->
                "Depends on the flower. Most annual flowers grow outdoors anywhere with a frost-free summer of 2–3 months; perennials vary by hardiness." to listOf(
                    "Check the packet: hardy annuals can be sown outdoors a few weeks before the last frost, tender ones go out after it.",
                    phAdvice(ctx.medium, "6.0–7.0"),
                    "Deadhead spent flowers to keep new ones coming.",
                    "Feed with a low-nitrogen, higher-potassium fertiliser once buds form.",
                )
            PlantType.FRUIT ->
                "Depends on the fruit: berries and tree fruit need winter chill in temperate climates, while melons and citrus need long, hot summers." to listOf(
                    "Full sun and well-drained soil for nearly all fruit.",
                    phAdvice(ctx.medium, "6.0–7.0"),
                    "Water deeply during flowering and fruit set; inconsistent water drops or splits fruit.",
                    "Thin heavy fruit sets for bigger, better fruit and less branch damage.",
                )
            else ->
                "Check the seed packet or nursery tag for the climate it prefers." to listOf(
                    "Match light to the plant: most edibles want 6–8 hours of sun.",
                    phAdvice(ctx.medium, "6.0–7.0"),
                    "Water when the top few centimetres are dry, and mulch outdoors to keep moisture even.",
                )
        }
        return GrowGuide(
            title = name,
            summary = type.label,
            basis = "General advice for ${type.label.lowercase()} plants. Your seed packet or nursery tag will be more specific.",
            notes = null,
            climate = climate,
            practices = practices,
            local = if (type == PlantType.HOUSEPLANT) null else ctx.local { s -> frostWindow(s, type) },
        )
    }

    private fun frostWindow(s: Season, type: PlantType): LocalPlan {
        if (s.frostFree) {
            return LocalPlan(null, "", emptyList(), listOf("No hard frost here: plant in spring or autumn and avoid the hottest months."), s.at(11, 30))
        }
        val frostFreeDays = ChronoUnit.DAYS.between(s.lastFrost, s.firstFrost)
        val dates = buildList {
            if (type == PlantType.FLOWER) add(GuideDate("Start tender annuals indoors", s.lastFrost.minusDays(weeks(8)), s.lastFrost.minusDays(weeks(6))))
            add(GuideDate("Average last frost", s.lastFrost))
            add(GuideDate("Plant tender plants outside", s.lastFrost.plusDays(7), s.lastFrost.plusDays(28)))
            add(GuideDate("Average first frost", s.firstFrost))
        }
        return LocalPlan(null, "", dates, listOf("About $frostFreeDays frost-free days a year here."), s.lastFrost.plusDays(28))
    }
}
