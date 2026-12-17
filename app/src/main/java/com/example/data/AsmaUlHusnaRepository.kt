package com.example.data

import com.example.domain.engine.AbjadCalculator
import com.example.domain.model.AbjadResult
import com.example.domain.model.AppLanguage

data class AsmaName(
    val number: Int, // 1..99
    val arabic: String,
    val transliteration: String,
    val englishMeaning: String,
    val abjadWithoutAl: AbjadResult
) {
    fun meaning(language: AppLanguage): String =
        AsmaMeaningTranslations.meaningFor(number, englishMeaning, language)
}

object AsmaUlHusnaRepository {

    private val RAW_NAMES: List<Triple<String, String, String>> = listOf(
        Triple("الرَّحْمٰنُ", "Ar-Rahman", "The Most Merciful"),
        Triple("الرَّحِيمُ", "Ar-Rahim", "The Most Compassionate"),
        Triple("الْمَلِكُ", "Al-Malik", "The Sovereign King"),
        Triple("الْقُدُّوسُ", "Al-Quddus", "The Most Sacred / Holy"),
        Triple("السَّلَامُ", "As-Salam", "The Source of Peace"),
        Triple("الْمُؤْمِنُ", "Al-Mu'min", "The Granter of Security"),
        Triple("الْمُهَيْمِنُ", "Al-Muhaymin", "The Guardian & Overseer"),
        Triple("الْعَزِيزُ", "Al-Aziz", "The Almighty"),
        Triple("الْجَبَّارُ", "Al-Jabbar", "The Compeller"),
        Triple("الْمُتَكَبِّرُ", "Al-Mutakabbir", "The Supreme in Majesty"),
        Triple("الْخَالِقُ", "Al-Khaliq", "The Creator"),
        Triple("الْبَارِئُ", "Al-Bari'", "The Evolver / Maker"),
        Triple("الْمُصَوِّرُ", "Al-Musawwir", "The Fashioner of Forms"),
        Triple("الْغَفَّارُ", "Al-Ghaffar", "The Perpetual Forgiver"),
        Triple("الْقَهَّارُ", "Al-Qahhar", "The Subduer"),
        Triple("الْوَهَّابُ", "Al-Wahhab", "The Supreme Bestower"),
        Triple("الرَّزَّاقُ", "Ar-Razzaq", "The Total Provider"),
        Triple("الْفَتَّاحُ", "Al-Fattah", "The Opener / Judge"),
        Triple("الْعَلِيمُ", "Al-Alim", "The All-Knowing"),
        Triple("الْقَابِضُ", "Al-Qabid", "The Withholder"),
        Triple("الْبَاسِطُ", "Al-Basit", "The Extender"),
        Triple("الْخَافِضُ", "Al-Khafid", "The Reducer / Humbler"),
        Triple("الرَّافِعُ", "Ar-Rafi'", "The Exalter"),
        Triple("الْمُعِزُّ", "Al-Mu'izz", "The Honourer"),
        Triple("الْمُذِلُّ", "Al-Mudhill", "The Dishonourer"),
        Triple("السَّمِيعُ", "As-Sami'", "The All-Hearing"),
        Triple("الْبَصِيرُ", "Al-Basir", "The All-Seeing"),
        Triple("الْحَكَمُ", "Al-Hakam", "The Impartial Judge"),
        Triple("الْعَدْلُ", "Al-Adl", "The Utterly Just"),
        Triple("اللَّطِيفُ", "Al-Latif", "The Subtle One"),
        Triple("الْخَبِيرُ", "Al-Khabir", "The All-Aware"),
        Triple("الْحَلِيمُ", "Al-Halim", "The Most Forbearing"),
        Triple("الْعَظِيمُ", "Al-Azim", "The Magnificent"),
        Triple("الْغَفُورُ", "Al-Ghafur", "The Great Forgiver"),
        Triple("الشَّكُورُ", "Ash-Shakur", "The Most Appreciative"),
        Triple("الْعَلِيُّ", "Al-Aliyy", "The Most High"),
        Triple("الْكَبِيرُ", "Al-Kabir", "The Most Great"),
        Triple("الْحَفِيظُ", "Al-Hafiz", "The Preserver"),
        Triple("الْمُقِيتُ", "Al-Muqit", "The Sustainer"),
        Triple("الْحَسِيبُ", "Al-Hasib", "The Reckoner"),
        Triple("الْجَلِيلُ", "Al-Jalil", "The Majestic"),
        Triple("الْكَرِيمُ", "Al-Karim", "The Most Generous"),
        Triple("الرَّقِيبُ", "Ar-Raqib", "The Watchful"),
        Triple("الْمُجِيبُ", "Al-Mujib", "The Responsive One"),
        Triple("الْوَاسِعُ", "Al-Wasi'", "The All-Encompassing"),
        Triple("الْحَكِيمُ", "Al-Hakim", "The All-Wise"),
        Triple("الْوَدُودُ", "Al-Wadud", "The Most Loving"),
        Triple("الْمَجِيدُ", "Al-Majid", "The Glorious"),
        Triple("الْبَاعِثُ", "Al-Ba'ith", "The Resurrector"),
        Triple("الشَّهِيدُ", "Ash-Shahid", "The All-Witnessing"),
        Triple("الْحَقُّ", "Al-Haqq", "The Absolute Truth"),
        Triple("الْوَكِيلُ", "Al-Wakil", "The Trustee & Disposer"),
        Triple("الْقَوِيُّ", "Al-Qawiyy", "The All-Strong"),
        Triple("الْمَتِينُ", "Al-Matin", "The Firm & Steadfast"),
        Triple("الْوَلِيُّ", "Al-Waliyy", "The Protecting Associate"),
        Triple("الْحَمِيدُ", "Al-Hamid", "The Praiseworthy"),
        Triple("الْمُحْصِي", "Al-Muhsi", "The All-Enumerating"),
        Triple("الْمُبْدِئُ", "Al-Mubdi'", "The Originator"),
        Triple("الْمُعِيدُ", "Al-Mu'id", "The Restorer"),
        Triple("الْمُحْيِي", "Al-Muhyi", "The Giver of Life"),
        Triple("الْمُمِيتُ", "Al-Mumit", "The Bringer of Death"),
        Triple("الْحَيُّ", "Al-Hayy", "The Ever-Living"),
        Triple("الْقَيُّومُ", "Al-Qayyum", "The Sustainer of All"),
        Triple("الْوَاجِدُ", "Al-Wajid", "The Perceiver / Finder"),
        Triple("الْمَاجِدُ", "Al-Majid", "The Illustrious & Noble"),
        Triple("الْوَاحِدُ", "Al-Wahid", "The One"),
        Triple("الْأَحَدُ", "Al-Ahad", "The Unique / Indivisible"),
        Triple("الصَّمَدُ", "As-Samad", "The Eternal Refuge"),
        Triple("الْقَادِرُ", "Al-Qadir", "The Omnipotent"),
        Triple("الْمُقْتَدِرُ", "Al-Muqtadir", "The Creator of All Power"),
        Triple("الْمُقَدِّمُ", "Al-Muqaddim", "The Expediter"),
        Triple("الْمُؤَخِّرُ", "Al-Mu'akhkhir", "The Delayer"),
        Triple("الْأَوَّلُ", "Al-Awwal", "The First"),
        Triple("الْآخِرُ", "Al-Akhir", "The Last"),
        Triple("الظَّاهِرُ", "Az-Zahir", "The Manifest"),
        Triple("الْبَاطِنُ", "Al-Batin", "The Hidden One"),
        Triple("الْوَالِي", "Al-Wali", "The Governor / Patron"),
        Triple("الْمُتَعَالِي", "Al-Muta'ali", "The Self-Exalted"),
        Triple("الْبَرُّ", "Al-Barr", "The Source of Goodness"),
        Triple("التَّوَّابُ", "At-Tawwab", "The Ever-Pardoning"),
        Triple("الْمُنْتَقِمُ", "Al-Muntaqim", "The Avenger"),
        Triple("الْعَفُوُّ", "Al-Afuww", "The Pardoner"),
        Triple("الرَّؤُوفُ", "Ar-Ra'uf", "The Most Kind"),
        Triple("مَالِكُ الْمُلْكِ", "Malik al-Mulk", "Master of the Kingdom"),
        Triple("ذُو الْجَلَالِ وَالْإِكْرَامِ", "Dhul-Jalali wal-Ikram", "Possessor of Majesty & Honour"),
        Triple("الْمُقْسِطُ", "Al-Muqsit", "The Equitable"),
        Triple("الْجَامِعُ", "Al-Jami'", "The Gatherer"),
        Triple("الْغَنِيُّ", "Al-Ghaniyy", "The Self-Sufficient"),
        Triple("الْمُغْنِي", "Al-Mughni", "The Enricher"),
        Triple("الْمَانِعُ", "Al-Mani'", "The Withholder / Shielder"),
        Triple("الضَّارُّ", "Ad-Darr", "The Distresser"),
        Triple("النَّافِعُ", "An-Nafi'", "The Propitious Benefactor"),
        Triple("النُّورُ", "An-Nur", "The Light"),
        Triple("الْهَادِي", "Al-Hadi", "The Guide"),
        Triple("الْبَدِيعُ", "Al-Badi'", "The Incomparable Originator"),
        Triple("الْبَاقِي", "Al-Baqi", "The Ever-Surviving"),
        Triple("الْوَارِثُ", "Al-Warith", "The Inheritor"),
        Triple("الرَّشِيدُ", "Ar-Rashid", "The Guide to the Right Path"),
        Triple("الصَّبُورُ", "As-Sabur", "The Patient")
    )

    val ALL_NAMES: List<AsmaName> = RAW_NAMES.mapIndexed { idx, (ar, tr, en) ->
        AsmaName(
            number = idx + 1,
            arabic = ar,
            transliteration = tr,
            englishMeaning = en,
            abjadWithoutAl = AbjadCalculator.calculateWithoutAl(ar)
        )
    }

    fun byNumber(number: Int): AsmaName = ALL_NAMES[(number - 1).coerceIn(0, 98)]

    fun localizedMeaning(number: Int, language: AppLanguage): String =
        byNumber(number).meaning(language)
}
