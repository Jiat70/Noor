package com.example.domain.engine

import com.example.domain.model.AbjadLetterValue
import com.example.domain.model.AbjadResult

/**
 * Eastern (Mashriqi) Abjad (Hisab al-Jummal) calculator.
 * Explicitly excludes the definite article "ال" (Al-) from each name/word as requested.
 */
object AbjadCalculator {

    private val LETTER_VALUES: Map<Char, Int> = mapOf(
        'ا' to 1, 'أ' to 1, 'إ' to 1, 'آ' to 1, 'ء' to 1, 'ٱ' to 1,
        'ب' to 2,
        'ج' to 3,
        'د' to 4,
        'ه' to 5, 'ة' to 5,
        'و' to 6, 'ؤ' to 6,
        'ز' to 7,
        'ح' to 8,
        'ط' to 9,
        'ي' to 10, 'ى' to 10, 'ئ' to 10,
        'ك' to 20,
        'ل' to 30,
        'م' to 40,
        'ن' to 50,
        'س' to 60,
        'ع' to 70,
        'ف' to 80,
        'ص' to 90,
        'ق' to 100,
        'ر' to 200,
        'ش' to 300,
        'ت' to 400,
        'ث' to 500,
        'خ' to 600,
        'ذ' to 700,
        'ض' to 800,
        'ظ' to 900,
        'غ' to 1000
    )

    fun calculateWithoutAl(arabicName: String): AbjadResult {
        // Strip tashkeel / harakat / tatweel while keeping spaces so we can strip leading "ال" per word
        val cleaned = buildString {
            for (ch in arabicName) {
                if (ch == ' ' || LETTER_VALUES.containsKey(ch)) {
                    append(ch)
                }
            }
        }.trim()

        val tokens = cleaned.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val strippedTokens = tokens.map { token ->
            when {
                // Handle conjunction "وال..." e.g. "والإكرام" -> strip "ال" leaving "وإكرام"
                token.startsWith("وال") && token.length > 3 -> "و" + token.substring(3)
                // Strip leading "ال" from every word token (including "الله" -> "له" or any "الـ..." name)
                token.startsWith("ال") && token.length > 2 -> token.substring(2)
                else -> token
            }
        }

        val normalizedWithoutAl = strippedTokens.joinToString(" ")
        val breakdown = mutableListOf<AbjadLetterValue>()
        var total = 0

        for (ch in normalizedWithoutAl) {
            val value = LETTER_VALUES[ch]
            if (value != null) {
                total += value
                breakdown.add(AbjadLetterValue(letter = ch, value = value))
            }
        }

        return AbjadResult(
            originalArabic = arabicName,
            countedArabicWithoutAl = normalizedWithoutAl,
            totalValue = total,
            breakdown = breakdown
        )
    }
}
