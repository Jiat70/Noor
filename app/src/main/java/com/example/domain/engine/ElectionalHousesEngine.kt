package com.example.domain.engine

import com.example.domain.model.ElectionalHouse
import com.example.domain.model.ElectionalHouseSchedule
import com.example.domain.model.HouseReadingSlot
import com.example.domain.model.MovementWindow

/**
 * Computes the 12 Electional Houses (0°–360°, 30° per house) with classical electional descriptions
 * and maps Qur'an Surahs (1–114) and the 99 Names of Allah (1–99) separately to each house
 * using the Abjad/base-9 step progression: House h -> h, h+9, h+18, ... <= totalItemCount
 * (e.g., House 1: 1, 10, 19, 28, 37, 46, 55, 64, 73, 82, 91, 100, 109).
 * Also computes the 12-Houses Reading schedule where each House's time window is subdivided
 * sequentially across that House's +9 correspondence list.
 */
object ElectionalHousesEngine {

    const val HOUSE_STEP = 9

    val ALL_HOUSES: List<ElectionalHouse> = listOf(
        ElectionalHouse(
            number = 1,
            arabicName = "البيت الأول (الطالع)",
            englishTitle = "1st House — Ascendant & New Beginnings",
            electionalFocus = "Personal Initiation, Identity, Courage & Fresh Ventures",
            description = "Governs the self, vitality, personal appearance, and the auspicious launch of new projects, spiritual resolves, and leadership initiatives.",
            startDegree = 0.0,
            endDegree = 30.0
        ),
        ElectionalHouse(
            number = 2,
            arabicName = "البيت الثاني (المال)",
            englishTitle = "2nd House — Provision, Wealth & Resources",
            electionalFocus = "Trade, Livelihood, Savings, Assets & Lawful Sustenance",
            description = "Governs material sustenance (Rizq), commerce, investments, valued possessions, speech, and securing steady financial foundations.",
            startDegree = 30.0,
            endDegree = 60.0
        ),
        ElectionalHouse(
            number = 3,
            arabicName = "البيت الثالث (الإخوة والبيان)",
            englishTitle = "3rd House — Knowledge, Writing & Short Journeys",
            electionalFocus = "Study, Agreements, Messages, Siblings & Local Travel",
            description = "Governs writing, contracts, eloquence, learning, teaching, communication, neighborhood ties, and safe short-distance journeys.",
            startDegree = 60.0,
            endDegree = 90.0
        ),
        ElectionalHouse(
            number = 4,
            arabicName = "البيت الرابع (الوطن والأصل)",
            englishTitle = "4th House — Home, Family, Land & Foundations",
            electionalFocus = "Property, Building, Heritage, Parents & Inner Peace",
            description = "Governs real estate, laying foundations of a home, agriculture, ancestral roots, family harmony, and serene private sanctuary.",
            startDegree = 90.0,
            endDegree = 120.0
        ),
        ElectionalHouse(
            number = 5,
            arabicName = "البيت الخامس (الأبناء والإبداع)",
            englishTitle = "5th House — Children, Joy, Creativity & Blessings",
            electionalFocus = "Offspring, Artistry, Celebration, Education & Goodwill",
            description = "Governs children, virtuous upbringing, creative expression, gifts, diplomacy, honorable recreation, and heartfelt devotion.",
            startDegree = 120.0,
            endDegree = 150.0
        ),
        ElectionalHouse(
            number = 6,
            arabicName = "البيت السادس (الصحة والخدمة)",
            englishTitle = "6th House — Healing, Discipline & Daily Work",
            electionalFocus = "Medicine, Remedies, Craftsmanship, Service & Routine",
            description = "Governs physical wellness, seeking remedies and healing, daily labor, craftsmanship, organization, and overcoming minor obstacles.",
            startDegree = 150.0,
            endDegree = 180.0
        ),
        ElectionalHouse(
            number = 7,
            arabicName = "البيت السابع (الشراكة والنكاح)",
            englishTitle = "7th House — Marriage, Partnerships & Treaties",
            electionalFocus = "Marriage Contracts, Business Alliances, Diplomacy & Peace",
            description = "Governs marriage (Nikah), business partnerships, treaties, public negotiations, reconciliation, and balanced mutual commitments.",
            startDegree = 180.0,
            endDegree = 210.0
        ),
        ElectionalHouse(
            number = 8,
            arabicName = "البيت الثامن (التحول والأمانات)",
            englishTitle = "8th House — Trusts, Inheritance & Deep Renewal",
            electionalFocus = "Legacies, Shared Trusts, Debt Settlement & Spiritual Depth",
            description = "Governs inheritance, endowments, safeguarding trusts, resolving debts, deep inner transformation, and contemplation of the unseen.",
            startDegree = 210.0,
            endDegree = 240.0
        ),
        ElectionalHouse(
            number = 9,
            arabicName = "البيت التاسع (السفر والحكمة)",
            englishTitle = "9th House — Long Journeys, Wisdom & Sacred Law",
            electionalFocus = "Pilgrimage, Higher Learning, Publishing, Judges & Faith",
            description = "Governs long-distance travel, Hajj/pilgrimage, higher theology, jurisprudence, publishing works, wisdom, and seeking spiritual guidance.",
            startDegree = 240.0,
            endDegree = 270.0
        ),
        ElectionalHouse(
            number = 10,
            arabicName = "البيت العاشر (السلطان والمجد)",
            englishTitle = "10th House — Authority, Career & Noble Standing",
            electionalFocus = "Leadership, Promotion, Public Honor, Governance & Calling",
            description = "Governs vocation, public reputation, leadership appointments, royal/civic petitions, mastery of profession, and lasting achievement.",
            startDegree = 270.0,
            endDegree = 300.0
        ),
        ElectionalHouse(
            number = 11,
            arabicName = "البيت الحادي عشر (الآمال والأصدقاء)",
            englishTitle = "11th House — Hopes, Benefactors & Community",
            electionalFocus = "Fulfilled Aspirations, Noble Friends, Councils & Gains",
            description = "Governs long-term hopes and prayers, loyal allies, community councils, charitable networks, and reaping rewards from past effort.",
            startDegree = 300.0,
            endDegree = 330.0
        ),
        ElectionalHouse(
            number = 12,
            arabicName = "البيت الثاني عشر (الخلوة والصفاء)",
            englishTitle = "12th House — Seclusion, Charity & Spiritual Liberation",
            electionalFocus = "Retreat (Khalwah), Hidden Charity, Forgiveness & Protection",
            description = "Governs spiritual retreat, silent remembrance (Dhikr), secret almsgiving, release from burdens, protection from adversaries, and peaceful closure.",
            startDegree = 330.0,
            endDegree = 360.0
        )
    )

    fun correspondingNumbersForHouse(houseNumber: Int, totalItemCount: Int): List<Int> {
        if (houseNumber !in 1..12 || totalItemCount < houseNumber) return emptyList()
        return generateSequence(houseNumber) { it + HOUSE_STEP }
            .takeWhile { it <= totalItemCount }
            .toList()
    }

    fun buildSchedule(
        epochMillis: Long,
        periodStartMillis: Long,
        periodEndMillis: Long,
        totalItemCount: Int
    ): List<ElectionalHouseSchedule> {
        val houseWindows = HijriCalendarEngine.computeAllWindows(
            epochMillis = epochMillis,
            periodStartMillis = periodStartMillis,
            periodEndMillis = periodEndMillis,
            totalCount = 12
        )
        val activeHouseWin = HijriCalendarEngine.computeCurrentMovement(
            epochMillis = epochMillis,
            periodStartMillis = periodStartMillis,
            periodEndMillis = periodEndMillis,
            totalCount = 12
        )

        return ALL_HOUSES.map { house ->
            val hWin = houseWindows[house.number - 1]
            val isActiveHouse = house.number == activeHouseWin.number
            val numbers = correspondingNumbersForHouse(house.number, totalItemCount)
            val slots = computeHouseSlots(
                houseNumber = house.number,
                numbers = numbers,
                houseStartMillis = hWin.startMillis,
                houseEndMillis = hWin.endMillis,
                epochMillis = epochMillis
            )
            val activeSlot = if (isActiveHouse && slots.isNotEmpty()) {
                slots.firstOrNull { epochMillis >= it.window.startMillis && epochMillis < it.window.endMillis }
                    ?: if (epochMillis < hWin.startMillis) slots.first() else slots.last()
            } else {
                null
            }

            ElectionalHouseSchedule(
                house = house,
                houseWindow = hWin,
                isActiveHouse = isActiveHouse,
                correspondingNumbers = numbers,
                itemSlots = slots,
                activeItemSlot = activeSlot
            )
        }
    }

    private fun computeHouseSlots(
        houseNumber: Int,
        numbers: List<Int>,
        houseStartMillis: Long,
        houseEndMillis: Long,
        epochMillis: Long
    ): List<HouseReadingSlot> {
        if (numbers.isEmpty()) return emptyList()
        val count = numbers.size
        val duration = (houseEndMillis - houseStartMillis).coerceAtLeast(1L)

        return numbers.mapIndexed { idx, itemNum ->
            val start = houseStartMillis + (duration * idx) / count
            val end = if (idx == count - 1) houseEndMillis else houseStartMillis + (duration * (idx + 1)) / count
            val slotDur = (end - start).coerceAtLeast(1L)
            val rem = when {
                epochMillis < start -> slotDur
                epochMillis >= end -> 0L
                else -> end - epochMillis
            }
            val prog = when {
                epochMillis < start -> 0f
                epochMillis >= end -> 1f
                else -> ((epochMillis - start).toDouble() / slotDur.toDouble()).toFloat().coerceIn(0f, 1f)
            }
            HouseReadingSlot(
                houseNumber = houseNumber,
                stepIndexInHouse = idx,
                totalStepsInHouse = count,
                itemNumber = itemNum,
                window = MovementWindow(
                    number = itemNum,
                    startMillis = start,
                    endMillis = end,
                    remainingMillis = rem,
                    progressFraction = prog
                )
            )
        }
    }
}
