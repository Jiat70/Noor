package com.example.domain.model

enum class Planet(
    val arabicName: String,
    val englishName: String,
    val symbol: String,
    val element: String
) {
    SUN("الشمس", "Sun", "☉", "Fire"),
    MOON("القمر", "Moon", "☽", "Water"),
    MARS("المريخ", "Mars", "♂", "Fire"),
    MERCURY("عطارد", "Mercury", "☿", "Air / Earth"),
    JUPITER("المشتري", "Jupiter", "♃", "Air"),
    VENUS("الزهرة", "Venus", "♀", "Earth / Water"),
    SATURN("زحل", "Saturn", "♄", "Earth"),
    URANUS("أورانوس", "Uranus", "♅", "Air / Ether"),
    NEPTUNE("نبتون", "Neptune", "♆", "Water / Ether"),
    PLUTO("بلوتو", "Pluto", "♇", "Earth / Fire")
}

data class SolarDayBounds(
    val sunriseMillis: Long,
    val sunsetMillis: Long,
    val nextSunriseMillis: Long,
    val planetaryDayOfWeek: Int // Calendar.SUNDAY .. Calendar.SATURDAY
)

data class LunarDayBounds(
    val moonriseMillis: Long,
    val moonsetMillis: Long?,
    val nextMoonriseMillis: Long
)

data class RiseBounds(
    val riseMillis: Long,
    val setMillis: Long?,
    val nextRiseMillis: Long
)

enum class ReadingAnchor(val planet: Planet?, val symbol: String) {
    SUNRISE(Planet.SUN, "☀"),
    MOONRISE(Planet.MOON, "☽"),
    MIDNIGHT_RISE(null, "🕛"),
    JUPITER_RISE(Planet.JUPITER, "♃"),
    VENUS_RISE(Planet.VENUS, "♀"),
    MERCURY_RISE(Planet.MERCURY, "☿"),
    MARS_RISE(Planet.MARS, "♂"),
    SATURN_RISE(Planet.SATURN, "♄"),
    URANUS_RISE(Planet.URANUS, "♅"),
    NEPTUNE_RISE(Planet.NEPTUNE, "♆"),
    PLUTO_RISE(Planet.PLUTO, "♇")
}

data class PlanetaryHourSlot(
    val globalIndex: Int, // 1..24
    val periodHourNumber: Int, // 1..12
    val isDayHour: Boolean,
    val planet: Planet,
    val startMillis: Long,
    val endMillis: Long
)

data class PlanetaryState(
    val dayRuler: Planet,
    val currentSlot: PlanetaryHourSlot,
    val allSlots: List<PlanetaryHourSlot>,
    val solarBounds: SolarDayBounds
)

data class LunarMansion(
    val number: Int, // 1..28
    val arabicName: String,
    val transliteration: String,
    val meaning: String,
    val startDegree: Double,
    val endDegree: Double,
    val siderealSignArabic: String,
    val siderealSignEnglish: String,
    val nature: String
)

data class LunarMansionState(
    val siderealLongitude: Double,
    val tropicalLongitude: Double,
    val ayanamsa: Double,
    val currentMansion: LunarMansion,
    val degreeInMansion: Double,
    val progressFraction: Float,
    val entryMillis: Long,
    val exitMillis: Long,
    val illuminationPercent: Int,
    val allMansions: List<LunarMansion>
)

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..30
    val monthNameArabic: String,
    val monthNameEnglish: String,
    val muharram1SunriseMillis: Long,
    val nextMuharram1SunriseMillis: Long,
    val muharram1MoonriseMillis: Long = muharram1SunriseMillis,
    val nextMuharram1MoonriseMillis: Long = nextMuharram1SunriseMillis
)

data class MovementWindow(
    val number: Int, // 1..114 or 1..99
    val startMillis: Long,
    val endMillis: Long,
    val remainingMillis: Long,
    val progressFraction: Float
)

data class AbjadLetterValue(
    val letter: Char,
    val value: Int
)

data class AbjadResult(
    val originalArabic: String,
    val countedArabicWithoutAl: String,
    val totalValue: Int,
    val breakdown: List<AbjadLetterValue>
)

data class CityLocation(
    val id: String,
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isAutoDetected: Boolean = false
)

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val isRtl: Boolean = false
) {
    EN("en", "English", "English", false),
    AR("ar", "Arabic", "العربية", true),
    FR("fr", "French", "Français", false),
    ES("es", "Spanish", "Español", false),
    TR("tr", "Turkish", "Türkçe", false),
    UR("ur", "Urdu", "اردو", true),
    ID("id", "Indonesian", "Bahasa Indonesia", false),
    MS("ms", "Malay", "Bahasa Melayu", false),
    DE("de", "German", "Deutsch", false),
    HA("ha", "Hausa", "Hausa", false),
    YO("yo", "Yoruba", "Yorùbá", false),
    BN("bn", "Bengali", "বাংলা", false)
}

enum class CelestialAspectType(
    val englishName: String,
    val arabicName: String,
    val symbol: String,
    val targetAngle: Double
) {
    CONJUNCTION("Conjunction", "الاقتران", "☌", 0.0),
    SEXTILE("Sextile", "التسديس", "⚹", 60.0),
    SQUARE("Square", "التربيع", "□", 90.0),
    TRINE("Trine", "التثليث", "△", 120.0),
    OPPOSITION("Opposition", "المقابلة", "☍", 180.0)
}

data class AspectMatch(
    val number: Int,
    val degree: Double,
    val signedDelta: Double, // -180.0..+180.0 from reference item
    val orbDegrees: Double
)

data class AspectGroup(
    val type: CelestialAspectType,
    val matches: List<AspectMatch>
)

data class AspectMatrixRow(
    val number: Int,
    val degree: Double,
    val conjunction: List<AspectMatch>,
    val sextile: List<AspectMatch>,
    val square: List<AspectMatch>,
    val trine: List<AspectMatch>,
    val opposition: List<AspectMatch>
)

data class ElectionalHouse(
    val number: Int, // 1..12
    val arabicName: String,
    val englishTitle: String,
    val electionalFocus: String,
    val description: String,
    val startDegree: Double,
    val endDegree: Double
)

data class HouseReadingSlot(
    val houseNumber: Int,
    val stepIndexInHouse: Int,
    val totalStepsInHouse: Int,
    val itemNumber: Int,
    val window: MovementWindow
)

data class ElectionalHouseSchedule(
    val house: ElectionalHouse,
    val houseWindow: MovementWindow,
    val isActiveHouse: Boolean,
    val correspondingNumbers: List<Int>,
    val itemSlots: List<HouseReadingSlot> = emptyList(),
    val activeItemSlot: HouseReadingSlot? = null
)

data class CrossReadingAspectEvent(
    val aspectType: CelestialAspectType,
    val orbDegrees: Double,
    val signedDeltaDegrees: Double,
    val normalItemNumber: Int,
    val normalDegree: Double,
    val normalWindow: MovementWindow,
    val houseNumber: Int,
    val houseSlot: HouseReadingSlot,
    val houseItemDegree: Double,
    val overlapStartMillis: Long,
    val overlapEndMillis: Long,
    val isLiveNow: Boolean
)

data class LiveCrossReadingComparison(
    val normalItemNumber: Int,
    val normalDegree: Double,
    val normalWindow: MovementWindow,
    val houseNumber: Int,
    val houseSlot: HouseReadingSlot,
    val houseItemDegree: Double,
    val signedDeltaDegrees: Double,
    val nearestAspectType: CelestialAspectType,
    val orbToNearestAspect: Double,
    val isInAspectOrb: Boolean,
    val overlapStartMillis: Long,
    val overlapEndMillis: Long,
    val overlapRemainingMillis: Long
)
