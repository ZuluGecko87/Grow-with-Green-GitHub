package com.z.grow.data

import java.time.LocalDate
import java.time.MonthDay
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin

/**
 * Where the user grows outdoors: used to work out sowing dates. Frost dates are the average
 * last frost of spring and first frost of autumn; null for both means the area rarely freezes.
 */
data class GrowLocation(
    val name: String,
    /** Degrees, negative in the southern hemisphere. */
    val latitude: Double,
    val lastFrost: MonthDay?,
    val firstFrost: MonthDay?,
    /** Heavy dew, fog or rain in the weeks before the first frost: the main cause of bud rot. */
    val humidAutumn: Boolean = false,
    /** USDA hardiness zone the frost dates were taken from, if the user picked one. */
    val zone: HardinessZone? = null,
) {
    /** The name with the zone, e.g. "USA – Mid-Atlantic (…) · Zone 7a". */
    val label: String get() = zone?.let { "$name · Zone ${it.label}" } ?: name
    val southern: Boolean get() = latitude < 0
    val frostFree: Boolean get() = lastFrost == null || firstFrost == null
    val tropical: Boolean get() = abs(latitude) < 15

    /** The growing season that starts in [year] (spring of [year] in the north, spring of [year] in the south). */
    fun season(year: Int): Season {
        val start = if (southern) LocalDate.of(year, 7, 1) else LocalDate.of(year, 1, 1)
        fun inSeason(day: MonthDay): LocalDate {
            val date = day.atYear(year)
            return if (date.isBefore(start)) day.atYear(year + 1) else date
        }
        val solstice = if (southern) LocalDate.of(year, 12, 21) else LocalDate.of(year, 6, 21)
        return if (frostFree) {
            Season(this, start, start.plusDays(45), start.plusMonths(11).plusDays(14), solstice, frostFree = true)
        } else {
            val last = inSeason(requireNotNull(lastFrost))
            var first = inSeason(requireNotNull(firstFrost))
            if (!first.isAfter(last)) first = first.plusYears(1)
            Season(this, start, last, first, solstice, frostFree = false)
        }
    }
}

/**
 * One year's outdoor season. In frost-free places [lastFrost] and [firstFrost] are stand-ins
 * (mid-February and mid-December, or the southern equivalents) so the same rules apply.
 */
data class Season(
    val location: GrowLocation,
    /** Jan 1 in the north, Jul 1 in the south. */
    val start: LocalDate,
    val lastFrost: LocalDate,
    val firstFrost: LocalDate,
    /** Midsummer: the longest day. */
    val solstice: LocalDate,
    val frostFree: Boolean,
) {
    /** A northern-hemisphere calendar date moved six months for southern locations. */
    fun at(month: Int, day: Int): LocalDate {
        val north = LocalDate.of(start.year, month, day)
        return if (location.southern) north.plusMonths(6) else north
    }

    fun dayLength(date: LocalDate) = DayLength.hours(location.latitude, date)

    /** First day from [from] up to the solstice with at least [hours] of daylight, or null. */
    fun firstDayWithAtLeast(hours: Double, from: LocalDate = start): LocalDate? =
        generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(solstice) }.firstOrNull { dayLength(it) >= hours }

    /** First day after the solstice with less than [hours] of daylight. */
    fun firstDayBelow(hours: Double): LocalDate =
        generateSequence(solstice) { it.plusDays(1) }.take(200).firstOrNull { dayLength(it) < hours } ?: solstice.plusDays(200)
}

object DayLength {
    /** Hours from sunrise to sunset (sun's upper edge, with refraction) at [latitude] on [date]. */
    fun hours(latitude: Double, date: LocalDate): Double {
        val lat = Math.toRadians(latitude.coerceIn(-89.0, 89.0))
        val declination = Math.toRadians(23.44) * sin(2 * Math.PI * (284 + date.dayOfYear) / 365.0)
        val altitude = Math.toRadians(-0.833)
        val cosH = (sin(altitude) - sin(lat) * sin(declination)) / (cos(lat) * cos(declination))
        return when {
            cosH <= -1 -> 24.0
            cosH >= 1 -> 0.0
            else -> 2 * Math.toDegrees(acos(cosH)) / 15.0
        }
    }
}

/**
 * USDA plant hardiness zones, with the average last spring and first autumn frost commonly
 * published for each. Zones are set by winter lows, so frost dates within a zone vary by a week
 * or two; 10a and warmer rarely freeze.
 */
enum class HardinessZone(val label: String, val lastFrost: MonthDay?, val firstFrost: MonthDay?) {
    Z3A("3a", MonthDay.of(5, 25), MonthDay.of(9, 10)),
    Z3B("3b", MonthDay.of(5, 20), MonthDay.of(9, 15)),
    Z4A("4a", MonthDay.of(5, 15), MonthDay.of(9, 20)),
    Z4B("4b", MonthDay.of(5, 10), MonthDay.of(9, 25)),
    Z5A("5a", MonthDay.of(5, 5), MonthDay.of(10, 1)),
    Z5B("5b", MonthDay.of(4, 30), MonthDay.of(10, 7)),
    Z6A("6a", MonthDay.of(4, 25), MonthDay.of(10, 12)),
    Z6B("6b", MonthDay.of(4, 18), MonthDay.of(10, 18)),
    Z7A("7a", MonthDay.of(4, 10), MonthDay.of(10, 25)),
    Z7B("7b", MonthDay.of(4, 3), MonthDay.of(11, 1)),
    Z8A("8a", MonthDay.of(3, 25), MonthDay.of(11, 8)),
    Z8B("8b", MonthDay.of(3, 15), MonthDay.of(11, 15)),
    Z9A("9a", MonthDay.of(3, 1), MonthDay.of(11, 30)),
    Z9B("9b", MonthDay.of(2, 15), MonthDay.of(12, 10)),
    Z10A("10a", null, null),
    Z10B("10b", null, null),
    Z11("11+", null, null),
    ;

    val frostFree: Boolean get() = lastFrost == null

    companion object {
        fun fromLabel(label: String?): HardinessZone? = entries.firstOrNull { it.label == label }
    }
}

/** Ready-made regions with typical frost dates; users can also enter their own. */
object Locations {
    private fun md(month: Int, day: Int) = MonthDay.of(month, day)
    private fun place(name: String, lat: Double, last: MonthDay?, first: MonthDay?, humidAutumn: Boolean = false) =
        GrowLocation(name, lat, last, first, humidAutumn)

    /** The preset [location] was picked from, zone or not; null for a custom location. */
    fun presetFor(location: GrowLocation?): GrowLocation? =
        location?.let { l -> presets.firstOrNull { it.name == l.name && it.latitude == l.latitude } }

    val presets: List<GrowLocation> = listOf(
        // North America
        place("USA – Pacific Northwest (Seattle, Portland)", 46.5, md(4, 1), md(11, 1), humidAutumn = true),
        place("USA – Northern California (Emerald Triangle)", 40.0, md(4, 15), md(11, 1)),
        place("USA – Southern California", 34.0, null, null),
        place("USA – Southwest (Phoenix, Las Vegas)", 34.5, md(2, 20), md(12, 1)),
        place("USA – Colorado Front Range", 39.7, md(5, 10), md(10, 1)),
        place("USA – Midwest (Chicago, Detroit)", 42.0, md(5, 1), md(10, 15), humidAutumn = true),
        place("USA – Northeast (New York, Boston)", 41.5, md(4, 20), md(10, 25), humidAutumn = true),
        place("USA – Mid-Atlantic (Philadelphia, Baltimore, DC)", 39.5, md(4, 10), md(10, 30), humidAutumn = true),
        place("USA – Southeast (Atlanta, Carolinas)", 34.5, md(3, 25), md(11, 5), humidAutumn = true),
        place("USA – Texas (Austin, Dallas)", 31.5, md(3, 10), md(11, 20)),
        place("USA – Florida", 28.0, null, null, humidAutumn = true),
        place("USA – Hawaii", 20.5, null, null),
        place("Canada – BC coast (Vancouver, Victoria)", 49.3, md(4, 1), md(11, 1), humidAutumn = true),
        place("Canada – Southern Ontario & Quebec", 44.0, md(5, 10), md(10, 10), humidAutumn = true),
        place("Canada – Prairies (Calgary, Winnipeg)", 51.0, md(5, 25), md(9, 15)),
        place("Canada – Atlantic (Halifax)", 44.6, md(5, 15), md(10, 15), humidAutumn = true),
        place("Mexico – Central highlands", 20.0, null, null),
        place("Caribbean (Jamaica, Puerto Rico)", 18.0, null, null),
        // Europe
        place("UK & Ireland", 52.5, md(5, 1), md(10, 20), humidAutumn = true),
        place("Netherlands & Belgium", 52.0, md(4, 25), md(10, 25), humidAutumn = true),
        place("Germany, Austria & Switzerland", 50.0, md(5, 15), md(10, 15), humidAutumn = true),
        place("Scandinavia (south)", 59.5, md(5, 20), md(9, 25), humidAutumn = true),
        place("France (north & centre)", 47.0, md(4, 20), md(10, 25), humidAutumn = true),
        place("France (Mediterranean)", 43.5, md(3, 15), md(11, 20)),
        place("Spain & Portugal (coast)", 38.5, null, null),
        place("Spain (interior, Madrid)", 40.4, md(4, 10), md(11, 10)),
        place("Italy (north)", 45.0, md(4, 10), md(10, 31), humidAutumn = true),
        place("Italy (south) & Greece", 38.5, md(2, 28), md(12, 1)),
        place("Eastern Europe (Poland, Czechia)", 51.0, md(5, 10), md(10, 5), humidAutumn = true),
        // Africa, Middle East & Asia
        place("Morocco & North Africa", 34.0, null, null),
        place("Israel & Levant coast", 32.0, null, null),
        place("South Africa – Western Cape", -33.9, null, null),
        place("South Africa – Highveld (Johannesburg)", -26.2, md(9, 15), md(5, 15)),
        place("India – Himalayan foothills", 31.5, md(3, 15), md(11, 15)),
        place("Thailand & Southeast Asia", 15.0, null, null),
        place("Japan (Tokyo, Osaka)", 35.5, md(3, 15), md(12, 1), humidAutumn = true),
        // Oceania & South America
        place("Australia – Sydney & NSW coast", -33.9, null, null),
        place("Australia – Melbourne & Victoria", -37.8, md(9, 20), md(5, 20)),
        place("Australia – Brisbane & Queensland", -27.5, null, null),
        place("Australia – Perth", -32.0, null, null),
        place("Australia – Tasmania", -42.9, md(11, 1), md(4, 15), humidAutumn = true),
        place("New Zealand – North Island", -37.0, md(9, 15), md(5, 31), humidAutumn = true),
        place("New Zealand – South Island", -43.5, md(10, 25), md(4, 20), humidAutumn = true),
        place("Chile – Central (Santiago)", -33.4, md(9, 30), md(5, 1)),
        place("Argentina & Uruguay (Buenos Aires, Montevideo)", -34.6, md(8, 31), md(6, 1)),
        place("Brazil – South (Porto Alegre, Curitiba)", -28.0, md(9, 1), md(6, 1), humidAutumn = true),
        place("Colombia (Andean valleys)", 6.0, null, null),
    )
}
