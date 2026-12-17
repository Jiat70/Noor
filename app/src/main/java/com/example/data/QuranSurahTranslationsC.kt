package com.example.data

import com.example.domain.model.AppLanguage

/**
 * Localized Qur'an Surah meanings (1..114) for Hausa, Yoruba, and Bengali,
 * plus unified language lookup across all 12 supported languages.
 */
internal object QuranSurahTranslationsC {

    val HA = listOf(
        // 1..10
        "Maɓuɗiyar Alƙur'ani", "Saniya", "Iyalan Imran", "Mata", "Tebur mai Abinci", "Dabbobin Kiwo", "Mazauna Kan Katanga", "Ganimar Yaƙi", "Tuba", "Annabi Yunus",
        // 11..20
        "Annabi Hud", "Annabi Yusuf", "Tsawa", "Annabi Ibrahim", "Kwarin Duwatsu (Al-Hijr)", "Zuma", "Tafiyar Dare", "Kogon Dutse", "Maryam", "Ta-Ha",
        // 21..30
        "Annabawa", "Aikin Hajji", "Muminai", "Haske", "Mai Rarrabe Gaskiya da Ƙarya", "Mawaƙa", "Tururuwa", "Labarai", "Gizo-gizo", "Rumawa",
        // 31..40
        "Luqman Mai Hikima", "Sujada", "Rundunonin Haɗin Kai", "Saba'i", "Mahalicci", "Ya-Sin", "Mala'iku Masu Tsaya a Safu", "Sad", "Jama'o'i", "Mai Gafara",
        // 41..50
        "Wadda Aka Bayyana Dalla-dalla", "Shawara", "Ado na Zinariya", "Hayaƙi", "Mai Gurfanawa", "Tuddan Yashi", "Annabi Muhammad ﷺ", "Cin Nasara", "Ɗakuna", "Qaf",
        // 51..60
        "Iskoki Masu Watsawa", "Dutsen Tur", "Tauraro", "Wata", "Mai Yawan Rahama", "Alƙiyama (Al-Waqi'ah)", "Ƙarfe", "Macen da Take Jayayya", "Tattarawa / Fitarwa", "Macen da Aka Jarraba",
        // 61..70
        "Safu", "Ranar Juma'a", "Munafukai", "Ranar Bayyana Asara", "Saki", "Haramtawa", "Mulki", "Alƙalami", "Gaskiyar Alƙiyama", "Matakalan Sama",
        // 71..80
        "Annabi Nuhu", "Aljannu", "Mai Lulluɓa da Tufafi", "Mai Rufe Jikinsa da Mayafi", "Tashin Alƙiyama", "Mutum", "Iskoki da Aka Aiko", "Babban Labari", "Mala'iku Masu Fizgar Rai", "Ya Ɗaure Fuska",
        // 81..90
        "Naɗewar Rana", "Tsagewar Sama", "Masu Rage Ma'auni", "Tsagewar Sama", "Taurarin Sama", "Tauraron Dare", "Maɗaukaki", "Mummunar Ranar Alƙiyama", "Alfijir", "Gari (Makka)",
        // 91..100
        "Rana", "Dare", "Hantsi", "Buɗaɗɗen Ƙirji", "Ɓaure", "Gudan Jini", "Daren Lailatul Qadri", "Hujja Bayyananniya", "Girgizar Ƙasa", "Dawakan Yaƙi Masu Gudu",
        // 101..110
        "Alƙiyama Mai Razanarwa", "Rige-rigen Tara Dukiya", "Zamani", "Mai Zargi da Cin Nama", "Giwa", "Ƙabilar Ƙuraishawa", "Taimako da Kayayyakin Amfani", "Kogi na Aljanna da Alheri Mai Yawa", "Kafirai", "Taimakon Allah",
        // 111..114
        "Igiyar Kaba", "Tsarkake Tauhidi", "Wayewar Gari", "Mutane"
    )

    val YO = listOf(
        // 1..10
        "Ìṣípayá / Ìbẹ̀rẹ̀", "Màlúù", "Ìdílé Imran", "Àwọn Obìnrin", "Tábìlì Oúnjẹ", "Àwọn Ẹran-Ọ̀sìn", "Àwọn Ibi Gíga", "Ìkógun Ogun", "Ìrònúpìwàdà", "Ànábì Yúnúsì",
        // 11..20
        "Ànábì Húdù", "Ànábì Yúsúfù", "Àrá", "Ànábì Íbírálímù", "Àfonífojì Olókúta (Al-Hijr)", "Oyin", "Ìrìn-Àjò Òru", "Ihò Àpáta", "Màríyámù", "Ta-Ha",
        // 21..30
        "Àwọn Ànábì", "Ìrìn-Àjò Mímọ́ (Hájì)", "Àwọn Onígbàgbọ́", "Ìmọ́lẹ̀", "Ìpínyà Òtítọ́ àti Irọ́", "Àwọn Akéwì", "Èèrà", "Àwọn Ìtàn", "Alántakùn", "Àwọn Ará Róòmù",
        // 31..40
        "Lúkímánì Ọlọ́gbọ́n", "Ìforíbalẹ̀", "Àwọn Ẹgbẹ́ Ọ̀tá", "Ìlú Saba", "Ẹlẹ́dàá", "Ya-Sin", "Àwọn Tí Ó Tò Lẹ́sẹẹsẹ", "Sad", "Àwọn Ẹgbẹ́", "Olùdáríjì",
        // 41..50
        "Àwọn Ẹsẹ Tí A Ṣàlàyé Rẹ̀", "Ìjíròrò", "Ọ̀ṣọ́ Wúrà", "Èéfín", "Ẹni Tí Ó Kúnlẹ̀", "Àwọn Òkè Iyanrìn", "Ànábì Mùhámmàd ﷺ", "Ìṣẹ́gun", "Àwọn Yàrá", "Qaf",
        // 51..60
        "Afẹ́fẹ́ Tí Ń Fọ́nká", "Òkè Tur", "Ìràwọ̀", "Òṣùpá", "Aláàánú Jùlọ", "Ọjọ́ Ìdájọ́ Tí Kò Ṣeé Yẹ̀", "Irin", "Obìnrin Tí Ó Ń Jiyàn", "Ìkójọpọ̀ / Ìlé-Kúrò", "Obìnrin Tí A Dánwò",
        // 61..70
        "Ìtòlẹ́sẹẹsẹ", "Ọjọ́ Ẹtì (Júmọ̀à)", "Àwọn Alágàbàgebè", "Ọjọ́ Ìfihàn Àdánù", "Ìkọ̀sílẹ̀", "Èèwọ̀", "Ìjọba / Ọlá", "Kálámù (Ìkọ̀wé)", "Òtítọ́ Tí Kò Ṣeé Yẹ̀", "Àwọn Àtẹ̀gùn Ọ̀run",
        // 71..80
        "Ànábì Núhù", "Àwọn Ànjọ̀nnú", "Ẹni Tí Ó Bo Ara Rẹ̀ Lásọ", "Ẹni Tí Ó Fi Aṣọ Bo Ara", "Àjíǹde", "Ènìyàn", "Àwọn Afẹ́fẹ́ Tí A Rán", "Ìròyìn Nlá", "Àwọn Mọ́láíkà Tí Ń Fà-Ẹ̀mí", "Ó Rọjú",
        // 81..90
        "Ìṣókùnkùn Oòrùn", "Ìfọ́ Ọ̀run", "Àwọn Alárèéké", "Ìya-Sọ́tọ̀ Ọ̀run", "Àwọn Ẹgbẹ́ Ìràwọ̀", "Ìràwọ̀ Òru", "Ọ̀gá-Ògo Jùlọ", "Ọjọ́ Tí Ń Bo Gbogbo Nǹkan", "Àfẹ̀mọ́júmọ́", "Ìlú (Mẹ́kà)",
        // 91..100
        "Oòrùn", "Òru", "Àárọ̀ Ọjọ́", "Ìmúgbòòrò Àyà", "Igi Ọ̀pọ̀tọ́", "Ẹ̀jẹ̀ Dídì", "Òru Qadr (Agbára)", "Ẹ̀rí Tó Hàn Gbangba", "Ìmìtìtì Ilẹ̀", "Àwọn Ẹṣin Ogun Tí Ń Sá",
        // 101..110
        "Ìjìyà Tí Ń Lu Kíkankíkan", "Ìdíje Ọrọ̀", "Àkókò / Ìrọ̀lẹ́", "Afọ̀rọ̀-kẹ́yìn", "Erin", "Ẹ̀yà Quraish", "Ìrànlọ́wọ́ Kékeré", "Ọ̀pọ̀lọpọ̀ Oore", "Àwọn Aláìgbàgbọ́", "Ìrànlọ́wọ́ Ọlọ́run",
        // 111..114
        "Okùn Ọ̀pẹ", "Ìgbàgbọ́ Mímọ́ (Ìṣọ̀kan Ọlọ́run)", "Ìmọ́lẹ̀ Òwúrọ̀", "Aráyé / Àwọn Ènìyàn"
    )

    val BN = listOf(
        // 1..10
        "সূচনা", "গাভী", "ইমরানের পরিবার", "নারী", "খাদ্যপূর্ণ দস্তরখান", "গবাদিপশু", "উচ্চ স্থানসমূহ", "যুদ্ধলব্ধ সম্পদ", "তাওবা / ক্ষমা", "নবী ইউনুস",
        // 11..20
        "নবী হুদ", "নবী ইউসুফ", "বজ্রনাদ", "নবী ইব্রাহিম", "পাথুরে উপত্যকা (হিজর)", "মৌমাছি", "নৈশ ভ্রমণ", "গুহা", "মারইয়াম", "ত্বা-হা",
        // 21..30
        "নবীগণ", "হজ্জ", "মুমিনগণ", "আলো", "সত্য-মিথ্যার পার্থক্যকারী", "কবিগণ", "পিঁপড়া", "কাহিনীসমূহ", "মাকড়সা", "রোমান জাতি",
        // 31..40
        "লুকমান", "সিজদা", "সম্মিলিত বাহিনী", "সাবা জাতি", "স্রষ্টা", "ইয়া-সিন", "সারিবদ্ধ ফেরেশতাগণ", "সোয়াদ", "দলসমূহ", "ক্ষমাকারী",
        // 41..50
        "সুস্পষ্ট বিবরণ", "পরামর্শ", "স্বর্ণালংকার", "ধোঁয়া", "নতজানু", "বালুর পাহাড়", "নবী মুহাম্মদ ﷺ", "বিজয়", "কক্ষসমূহ", "ক্বাফ",
        // 51..60
        "বিক্ষেপকারী বায়ু", "তূর পর্বত", "নক্ষত্র", "চাঁদ", "পরম করুণাময়", "নিশ্চিত ঘটনা (কিয়ামত)", "লোহা", "বাদানুবাদকারিণী নারী", "সমাবেশ / নির্বাসন", "পরীক্ষিত নারী",
        // 61..70
        "সারিবদ্ধ", "জুমুআহ (শুক্রবার)", "মুনাফিকগণ", "লাভ-ক্ষতির প্রকাশ", "তালাক", "নিষিদ্ধকরণ", "সার্বভৌমত্ব", "কলম", "অনিবার্য সত্য", "আরোহণের সোপান",
        // 71..80
        "নবী নূহ", "জ্বিন", "বস্ত্রাবৃত", "চাদর আবৃত", "পুনরুত্থান", "মানুষ", "প্রেরিত বায়ু", "মহাসংবাদ", "প্রাণ হরণকারী ফেরেশতা", "তিনি ভ্রূকুঞ্চিত করলেন",
        // 81..90
        "সূর্য নিষ্প্রভ হওয়া", "আকাশ বিদীর্ণ হওয়া", "মাপে কম দানকারী", "আকাশ ফেটে যাওয়া", "নক্ষত্রপুঞ্জ", "রাতের আগন্তুক", "সর্বোচ্চ", "আচ্ছন্নকারী কিয়ামত", "ভোর", "নগরী (মক্কা)",
        // 91..100
        "সূর্য", "রাত্রি", "পূর্বাহ্ণ", "বক্ষ প্রশস্তকরণ", "ডুমুর", "রক্তপিণ্ড", "মহিমান্বিত রজনী", "সুস্পষ্ট প্রমাণ", "ভূমিকম্প", "ছুটে চলা অশ্বরাজি",
        // 101..110
        "মহাপ্রলয়", "প্রাচুর্যের প্রতিযোগিতা", "সময় / মহাকাল", "পরনিন্দাকারী", "হাতি", "কুরাইশ গোত্র", "নিত্যপ্রয়োজনীয় সাহায্য", "প্রাচুর্য / হাউজে কাউসার", "কাফিরগণ", "আল্লাহর সাহায্য",
        // 111..114
        "খেজুরের আঁশের রশি", "একনিষ্ঠ তাওহীদ", "উষার আলো", "মানবজাতি"
    )
}

object QuranSurahTranslations {
    private val BY_LANGUAGE: Map<AppLanguage, List<String>> = mapOf(
        AppLanguage.AR to QuranSurahTranslationsA.AR,
        AppLanguage.FR to QuranSurahTranslationsA.FR,
        AppLanguage.ES to QuranSurahTranslationsA.ES,
        AppLanguage.TR to QuranSurahTranslationsA.TR,
        AppLanguage.UR to QuranSurahTranslationsB.UR,
        AppLanguage.ID to QuranSurahTranslationsB.ID,
        AppLanguage.MS to QuranSurahTranslationsB.MS,
        AppLanguage.DE to QuranSurahTranslationsB.DE,
        AppLanguage.HA to QuranSurahTranslationsC.HA,
        AppLanguage.YO to QuranSurahTranslationsC.YO,
        AppLanguage.BN to QuranSurahTranslationsC.BN
    )

    fun meaningFor(number: Int, englishFallback: String, language: AppLanguage): String {
        if (language == AppLanguage.EN) return englishFallback
        val list = BY_LANGUAGE[language] ?: return englishFallback
        return list.getOrNull(number - 1) ?: englishFallback
    }
}
