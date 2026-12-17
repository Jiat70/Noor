package com.example.data

import com.example.domain.model.AppLanguage
import com.example.domain.model.Planet

data class LocalizedStrings(
    val appTitle: String,
    val planetaryDayRuler: String,
    val planetaryHourRuler: String,
    val siderealLunarMansion: String,
    val allPlanetaryHours: String,
    val all28Mansions: String,
    val sunrise: String,
    val sunset: String,
    val quranMovementTab: String,
    val names99Tab: String,
    val celestialScheduleTab: String,
    val dailyMovement: String,
    val yearlyMovement: String,
    val startsFromSunrise: String,
    val startsFromMuharram: String,
    val startTime: String,
    val endTime: String,
    val countdownRemaining: String,
    val readFullSurah: String,
    val hideSurahText: String,
    val abjadValueWithoutAl: String,
    val countedLetters: String,
    val autoDetectLocation: String,
    val selectCountryCity: String,
    val selectDateTime: String,
    val liveNow: String,
    val resetToNow: String,
    val languageLabel: String,
    val dayHour: String,
    val nightHour: String,
    val searchPlaceholder: String,
    val downloadOfflineQuran: String,
    val cachedSurahsCount: String,
    val jumpToMuharram1: String,
    val jumpToSunrise: String,
    val sunriseReading: String = "Sunrise Reading",
    val moonriseReading: String = "Moonrise Reading",
    val moonrise: String = "Moonrise",
    val moonset: String = "Moonset",
    val startsFromMoonrise: String = "Starts from Moonrise",
    val startsFromMuharramMoonrise: String = "Starts from 1st Al-Muharram (Moonrise)",
    val jumpToMoonrise: String = "Moonrise",
    val movementListTab: String = "Normal Reading",
    val aspectTableTab: String = "Aspect Table",
    val downloadPdf: String = "Download PDF",
    val sharePdf: String = "Share PDF",
    val electionalHousesTab: String = "12 Houses Reading",
    val normalVsHousesAspectTab: String = "Normal ↔ 12H Aspect"
)

object AppLocalization {
    fun strings(lang: AppLanguage): LocalizedStrings = when (lang) {
        AppLanguage.AR -> LocalizedStrings(
            appTitle = "نور الفلك",
            planetaryDayRuler = "كوكب اليوم",
            planetaryHourRuler = "ساعة الكوكب",
            siderealLunarMansion = "منزلة القمر (الفلك النجمي)",
            allPlanetaryHours = "الساعات الفلكية (٢٤ ساعة)",
            all28Mansions = "منازل القمر الـ ٢٨ (نجمي)",
            sunrise = "الشروق",
            sunset = "الغروب",
            quranMovementTab = "حركة السور",
            names99Tab = "الأسماء الحسنى",
            celestialScheduleTab = "الفلك والإعدادات",
            dailyMovement = "القراءة اليومية (من الشروق)",
            yearlyMovement = "القراءة السنوية (من ١ محرم)",
            startsFromSunrise = "تبدأ من شروق الشمس",
            startsFromMuharram = "تبدأ من غرة المحرم",
            startTime = "وقت البداية",
            endTime = "وقت النهاية",
            countdownRemaining = "الوقت المتبقي",
            readFullSurah = "عرض نص السورة كاملاً",
            hideSurahText = "إخفاء نص السورة",
            abjadValueWithoutAl = "حساب الجُمّل (بدون ال)",
            countedLetters = "الحروف المحسوبة",
            autoDetectLocation = "تحديد الموقع تلقائياً",
            selectCountryCity = "اختيار الدولة والمدينة",
            selectDateTime = "تحديد التاريخ والوقت",
            liveNow = "مباشر الآن",
            resetToNow = "العودة للوقت الحالي",
            languageLabel = "اللغة العالمية",
            dayHour = "ساعة نهارية",
            nightHour = "ساعة ليلية",
            searchPlaceholder = "بحث...",
            downloadOfflineQuran = "حفظ السور للقراءة بدون إنترنت",
            cachedSurahsCount = "سور محفوظة",
            jumpToMuharram1 = "١ محرم",
            jumpToSunrise = "الشروق",
            sunriseReading = "قراءة الشروق",
            moonriseReading = "قراءة طلوع القمر",
            moonrise = "طلوع القمر",
            moonset = "غروب القمر",
            startsFromMoonrise = "تبدأ من طلوع القمر",
            startsFromMuharramMoonrise = "تبدأ من غرة المحرم (طلوع القمر)",
            jumpToMoonrise = "طلوع القمر",
            movementListTab = "القراءة العادية",
            aspectTableTab = "جدول الاتصالات",
            downloadPdf = "تحميل PDF",
            sharePdf = "مشاركة PDF",
            electionalHousesTab = "قراءة البيوت الـ ١٢",
            normalVsHousesAspectTab = "اتصالات العادية ↔ البيوت"
        )
        AppLanguage.FR -> LocalizedStrings(
            appTitle = "Noor Falak",
            planetaryDayRuler = "Maître du Jour",
            planetaryHourRuler = "Heure Planétaire",
            siderealLunarMansion = "Mansion Lunaire Sidérale",
            allPlanetaryHours = "24 Heures Planétaires",
            all28Mansions = "28 Mansions Lunaires Sidérales",
            sunrise = "Lever du soleil",
            sunset = "Coucher du soleil",
            quranMovementTab = "Sourates",
            names99Tab = "99 Noms",
            celestialScheduleTab = "Ciel & Réglages",
            dailyMovement = "Mouvement Quotidien",
            yearlyMovement = "Mouvement Annuel",
            startsFromSunrise = "Débute au lever du soleil",
            startsFromMuharram = "Débute le 1er Al-Muharram",
            startTime = "Début",
            endTime = "Fin",
            countdownRemaining = "Compte à rebours",
            readFullSurah = "Lire le texte arabe complet",
            hideSurahText = "Masquer le texte",
            abjadValueWithoutAl = "Valeur Abjad (sans ال)",
            countedLetters = "Lettres comptées",
            autoDetectLocation = "Détecter la position",
            selectCountryCity = "Pays et Ville",
            selectDateTime = "Date et Heure",
            liveNow = "En direct",
            resetToNow = "Maintenant",
            languageLabel = "Langue universelle",
            dayHour = "Heure de Jour",
            nightHour = "Heure de Nuit",
            searchPlaceholder = "Rechercher...",
            downloadOfflineQuran = "Mettre en cache les 114 sourates",
            cachedSurahsCount = "sourates hors ligne",
            jumpToMuharram1 = "1er Muharram",
            jumpToSunrise = "Lever",
            sunriseReading = "Lecture Lever du Soleil",
            moonriseReading = "Lecture Lever de Lune",
            moonrise = "Lever de lune",
            moonset = "Coucher de lune",
            startsFromMoonrise = "Débute au lever de lune",
            startsFromMuharramMoonrise = "Débute le 1er Al-Muharram (Lever de lune)",
            jumpToMoonrise = "Lever de lune"
        )
        AppLanguage.ES -> LocalizedStrings(
            appTitle = "Noor Falak",
            planetaryDayRuler = "Regente del Día",
            planetaryHourRuler = "Hora Planetaria",
            siderealLunarMansion = "Mansión Lunar Sideral",
            allPlanetaryHours = "24 Horas Planetarias",
            all28Mansions = "28 Mansiones Lunares Siderales",
            sunrise = "Amanecer",
            sunset = "Atardecer",
            quranMovementTab = "Suras del Corán",
            names99Tab = "99 Nombres",
            celestialScheduleTab = "Cielo y Ajustes",
            dailyMovement = "Movimiento Diario",
            yearlyMovement = "Movimiento Anual",
            startsFromSunrise = "Inicia al amanecer",
            startsFromMuharram = "Inicia el 1 de Al-Muharram",
            startTime = "Inicio",
            endTime = "Fin",
            countdownRemaining = "Cuenta regresiva",
            readFullSurah = "Mostrar texto árabe completo",
            hideSurahText = "Ocultar texto",
            abjadValueWithoutAl = "Valor Abjad (sin ال)",
            countedLetters = "Letras contadas",
            autoDetectLocation = "Detectar ubicación",
            selectCountryCity = "País y Ciudad",
            selectDateTime = "Fecha y Hora",
            liveNow = "En vivo",
            resetToNow = "Ahora",
            languageLabel = "Idioma universal",
            dayHour = "Hora Diurna",
            nightHour = "Hora Nocturna",
            searchPlaceholder = "Buscar...",
            downloadOfflineQuran = "Guardar las 114 suras sin conexión",
            cachedSurahsCount = "suras guardadas",
            jumpToMuharram1 = "1 Muharram",
            jumpToSunrise = "Amanecer",
            sunriseReading = "Lectura del Amanecer",
            moonriseReading = "Lectura Salida de Luna",
            moonrise = "Salida de luna",
            moonset = "Puesta de luna",
            startsFromMoonrise = "Inicia al salir la luna",
            startsFromMuharramMoonrise = "Inicia el 1 de Al-Muharram (Salida de luna)",
            jumpToMoonrise = "Salida de luna"
        )
        AppLanguage.TR -> LocalizedStrings(
            appTitle = "Noor Falak",
            planetaryDayRuler = "Günün Yıldızı",
            planetaryHourRuler = "Gezegen Saati",
            siderealLunarMansion = "Yıldızıl Ay Menzili",
            allPlanetaryHours = "24 Gezegen Saati",
            all28Mansions = "28 Yıldızıl Ay Menzili",
            sunrise = "Gündoğumu",
            sunset = "Günbatımı",
            quranMovementTab = "Sureler",
            names99Tab = "Esmaül Hüsna",
            celestialScheduleTab = "Gök & Ayarlar",
            dailyMovement = "Günlük Döngü",
            yearlyMovement = "Yıllık Döngü",
            startsFromSunrise = "Gündoğumunda başlar",
            startsFromMuharram = "1 Muharrem'de başlar",
            startTime = "Başlangıç",
            endTime = "Bitiş",
            countdownRemaining = "Kalan Süre",
            readFullSurah = "Tam Arapça Metni Göster",
            hideSurahText = "Metni Gizle",
            abjadValueWithoutAl = "Ebced Değeri (ال hariç)",
            countedLetters = "Sayılan Harfler",
            autoDetectLocation = "Konumu Otomatik Algıla",
            selectCountryCity = "Ülke ve Şehir Seç",
            selectDateTime = "Tarih ve Saat Seç",
            liveNow = "Canlı",
            resetToNow = "Şimdiye Dön",
            languageLabel = "Evrensel Dil",
            dayHour = "Gündüz Saati",
            nightHour = "Gece Saati",
            searchPlaceholder = "Ara...",
            downloadOfflineQuran = "114 Sureyi Çevrimdışı Kaydet",
            cachedSurahsCount = "sure kaydedildi",
            jumpToMuharram1 = "1 Muharrem",
            jumpToSunrise = "Gündoğumu",
            sunriseReading = "Gündoğumu Okuması",
            moonriseReading = "Ay Doğumu Okuması",
            moonrise = "Ay Doğumu",
            moonset = "Ay Batımı",
            startsFromMoonrise = "Ay doğumunda başlar",
            startsFromMuharramMoonrise = "1 Muharrem'de başlar (Ay Doğumu)",
            jumpToMoonrise = "Ay Doğumu"
        )
        AppLanguage.UR -> LocalizedStrings(
            appTitle = "نورِ فلک",
            planetaryDayRuler = "حاکمِ یوم",
            planetaryHourRuler = "حاکمِ ساعت",
            siderealLunarMansion = "نجمی منزلِ قمر",
            allPlanetaryHours = "۲۴ فلکی ساعات",
            all28Mansions = "۲۸ نجمی منازلِ قمر",
            sunrise = "طلوعِ آفتاب",
            sunset = "غروبِ آفتاب",
            quranMovementTab = "سورتوں کی حرکت",
            names99Tab = "اسمائے حسنیٰ",
            celestialScheduleTab = "فلکیات و ترتیبات",
            dailyMovement = "روزانہ گردش (طلوع سے)",
            yearlyMovement = "سالانہ گردش (یکم محرم سے)",
            startsFromSunrise = "طلوعِ آفتاب سے شروع",
            startsFromMuharram = "یکم محرم سے شروع",
            startTime = "آغاز",
            endTime = "اختتام",
            countdownRemaining = "باقی وقت",
            readFullSurah = "مکمل عربی متن دیکھیں",
            hideSurahText = "متن چھپائیں",
            abjadValueWithoutAl = "عددِ ابجد (بغیر ال)",
            countedLetters = "شمار شدہ حروف",
            autoDetectLocation = "خودکار مقام",
            selectCountryCity = "ملک اور شہر منتخب کریں",
            selectDateTime = "تاریخ اور وقت",
            liveNow = "براہِ راست",
            resetToNow = "موجودہ وقت",
            languageLabel = "عالمی زبان",
            dayHour = "دن کی ساعت",
            nightHour = "رات کی ساعت",
            searchPlaceholder = "تلاش کریں...",
            downloadOfflineQuran = "مکمل قرآن آف لائن محفوظ کریں",
            cachedSurahsCount = "سورتیں محفوظ",
            jumpToMuharram1 = "یکم محرم",
            jumpToSunrise = "طلوع",
            sunriseReading = "طلوعِ آفتاب قراءت",
            moonriseReading = "طلوعِ قمر قراءت",
            moonrise = "طلوعِ قمر",
            moonset = "غروبِ قمر",
            startsFromMoonrise = "طلوعِ قمر سے شروع",
            startsFromMuharramMoonrise = "یکم محرم سے شروع (طلوعِ قمر)",
            jumpToMoonrise = "طلوعِ قمر"
        )
        AppLanguage.ID, AppLanguage.MS -> LocalizedStrings(
            appTitle = "Noor Falak",
            planetaryDayRuler = "Penguasa Hari",
            planetaryHourRuler = "Jam Planet",
            siderealLunarMansion = "Manzilah Bulan Sidereal",
            allPlanetaryHours = "24 Jam Planet",
            all28Mansions = "28 Manzilah Bulan Sidereal",
            sunrise = "Terbit Matahari",
            sunset = "Terbenam",
            quranMovementTab = "Surah Al-Qur'an",
            names99Tab = "99 Asmaul Husna",
            celestialScheduleTab = "Falak & Pengaturan",
            dailyMovement = "Gerakan Harian",
            yearlyMovement = "Gerakan Tahunan",
            startsFromSunrise = "Dimulai saat Matahari Terbit",
            startsFromMuharram = "Dimulai 1 Al-Muharram",
            startTime = "Mulai",
            endTime = "Selesai",
            countdownRemaining = "Hitung Mundur",
            readFullSurah = "Tampilkan Teks Arab Lengkap",
            hideSurahText = "Sembunyikan Teks",
            abjadValueWithoutAl = "Nilai Abjad (tanpa ال)",
            countedLetters = "Huruf Dihitung",
            autoDetectLocation = "Deteksi Lokasi Otomatis",
            selectCountryCity = "Pilih Negara & Kota",
            selectDateTime = "Pilih Tanggal & Waktu",
            liveNow = "Langsung",
            resetToNow = "Waktu Sekarang",
            languageLabel = "Bahasa Universal",
            dayHour = "Jam Siang",
            nightHour = "Jam Malam",
            searchPlaceholder = "Cari...",
            downloadOfflineQuran = "Simpan 114 Surah Offline",
            cachedSurahsCount = "surah tersimpan",
            jumpToMuharram1 = "1 Muharram",
            jumpToSunrise = "Terbit",
            sunriseReading = "Bacaan Terbit Matahari",
            moonriseReading = "Bacaan Terbit Bulan",
            moonrise = "Terbit Bulan",
            moonset = "Terbenam Bulan",
            startsFromMoonrise = "Dimulai saat Bulan Terbit",
            startsFromMuharramMoonrise = "Dimulai 1 Al-Muharram (Bulan Terbit)",
            jumpToMoonrise = "Terbit Bulan"
        )
        AppLanguage.DE -> LocalizedStrings(
            appTitle = "Noor Falak",
            planetaryDayRuler = "Tagesherrscher",
            planetaryHourRuler = "Planetenstunde",
            siderealLunarMansion = "Siderische Mondstation",
            allPlanetaryHours = "24 Planetenstunden",
            all28Mansions = "28 Siderische Mondstationen",
            sunrise = "Sonnenaufgang",
            sunset = "Sonnenuntergang",
            quranMovementTab = "Koran-Suren",
            names99Tab = "99 Namen",
            celestialScheduleTab = "Himmel & Optionen",
            dailyMovement = "Tägliche Bewegung",
            yearlyMovement = "Jährliche Bewegung",
            startsFromSunrise = "Beginnt bei Sonnenaufgang",
            startsFromMuharram = "Beginnt am 1. Al-Muharram",
            startTime = "Beginn",
            endTime = "Ende",
            countdownRemaining = "Verbleibende Zeit",
            readFullSurah = "Vollständigen arabischen Text anzeigen",
            hideSurahText = "Text ausblenden",
            abjadValueWithoutAl = "Abdschad-Wert (ohne ال)",
            countedLetters = "Gezählte Buchstaben",
            autoDetectLocation = "Standort automatisch erkennen",
            selectCountryCity = "Land & Stadt wählen",
            selectDateTime = "Datum & Uhrzeit wählen",
            liveNow = "Live",
            resetToNow = "Jetzt",
            languageLabel = "Weltsprache",
            dayHour = "Tagstunde",
            nightHour = "Nachtstunde",
            searchPlaceholder = "Suchen...",
            downloadOfflineQuran = "Alle 114 Suren offline speichern",
            cachedSurahsCount = "Suren gespeichert",
            jumpToMuharram1 = "1. Muharram",
            jumpToSunrise = "Aufgang",
            sunriseReading = "Sonnenaufgang-Lesung",
            moonriseReading = "Mondaufgang-Lesung",
            moonrise = "Mondaufgang",
            moonset = "Monduntergang",
            startsFromMoonrise = "Beginnt bei Mondaufgang",
            startsFromMuharramMoonrise = "Beginnt am 1. Al-Muharram (Mondaufgang)",
            jumpToMoonrise = "Mondaufgang"
        )
        AppLanguage.HA -> LocalizedStrings(
            appTitle = "Noor Falak",
            planetaryDayRuler = "Tauraron Rana",
            planetaryHourRuler = "Sa'ar Tauraro",
            siderealLunarMansion = "Manzilar Wata (Sidereal)",
            allPlanetaryHours = "Sa'o'in Falaki 24",
            all28Mansions = "Manzilolin Wata 28",
            sunrise = "Fitowar Rana",
            sunset = "Faɗuwar Rana",
            quranMovementTab = "Surorin Alƙur'ani",
            names99Tab = "Sunayen Allah 99",
            celestialScheduleTab = "Falaki & Saiti",
            dailyMovement = "Karatun Kullum",
            yearlyMovement = "Karatun Shekara",
            startsFromSunrise = "Yana farawa daga fitowar rana",
            startsFromMuharram = "Yana farawa 1 ga Al-Muharram",
            startTime = "Lokacin Fara",
            endTime = "Lokacin Ƙarewa",
            countdownRemaining = "Lokacin da ya rage",
            readFullSurah = "Nuna Cikakken Rubutun Larabci",
            hideSurahText = "Ɓoye Rubutun",
            abjadValueWithoutAl = "Ƙimar Abjad (ba tare da ال ba)",
            countedLetters = "Haruffan da aka ƙidaya",
            autoDetectLocation = "Gano Wuri Kai Tsaye",
            selectCountryCity = "Zaɓi Ƙasa da Gari",
            selectDateTime = "Zaɓi Kwanan Wata da Lokaci",
            liveNow = "Kai Tsaye",
            resetToNow = "Yanzu",
            languageLabel = "Harshen Duniya",
            dayHour = "Sa'ar Rana",
            nightHour = "Sa'ar Dare",
            searchPlaceholder = "Bincika...",
            downloadOfflineQuran = "Ajiye Surori 114 don Karatu Ba Tare da Yanar Gizo ba",
            cachedSurahsCount = "surori ajiyayyu",
            jumpToMuharram1 = "1 Muharram",
            jumpToSunrise = "Fitowar Rana",
            sunriseReading = "Karatun Fitowar Rana",
            moonriseReading = "Karatun Fitowar Wata",
            moonrise = "Fitowar Wata",
            moonset = "Faɗuwar Wata",
            startsFromMoonrise = "Yana farawa daga fitowar wata",
            startsFromMuharramMoonrise = "Yana farawa 1 Al-Muharram (Fitowar Wata)",
            jumpToMoonrise = "Fitowar Wata"
        )
        AppLanguage.YO -> LocalizedStrings(
            appTitle = "Noor Falak",
            planetaryDayRuler = "Alakoso Ọjọ",
            planetaryHourRuler = "Alakoso Wakati",
            siderealLunarMansion = "Ibùdó Oṣùpá (Sidereal)",
            allPlanetaryHours = "Wakati Oorun ati Oṣupa 24",
            all28Mansions = "Ibùdó Oṣùpá 28",
            sunrise = "Ìlà-Oòrùn",
            sunset = "Ìwọ̀-Oòrùn",
            quranMovementTab = "Àwọn Súra",
            names99Tab = "Orúkọ Ọlọ́run 99",
            celestialScheduleTab = "Ìràwọ̀ & Ètò",
            dailyMovement = "Ìṣípo Ojoojúmọ́",
            yearlyMovement = "Ìṣípo Ọdọọdún",
            startsFromSunrise = "Bẹ̀rẹ̀ láti ìlà-oòrùn",
            startsFromMuharram = "Bẹ̀rẹ̀ láti 1 Al-Muharram",
            startTime = "Ìbẹ̀rẹ̀",
            endTime = "Ìparí",
            countdownRemaining = "Àkókò Tó Kù",
            readFullSurah = "Fi Gbogbo Ọ̀rọ̀ Lárúbáwá Hàn",
            hideSurahText = "Fi Ọ̀rọ̀ Pamọ́",
            abjadValueWithoutAl = "Ìṣirò Abjad (láìsí ال)",
            countedLetters = "Àwọn Lẹ́tà Tí A Kà",
            autoDetectLocation = "Ṣàwárí Ipò Fúnra Rẹ̀",
            selectCountryCity = "Yan Orílẹ̀-èdè & Ìlú",
            selectDateTime = "Yan Ọjọ́ & Àkókò",
            liveNow = "Lọ́wọ́lọ́wọ́",
            resetToNow = "Padà sí Báyìí",
            languageLabel = "Èdè Àgbáyé",
            dayHour = "Wákàtí Ọ̀sán",
            nightHour = "Wákàtí Òru",
            searchPlaceholder = "Ṣàwárí...",
            downloadOfflineQuran = "Fi Gbogbo Súra 114 Pamọ́",
            cachedSurahsCount = "súra pamọ́",
            jumpToMuharram1 = "1 Muharram",
            jumpToSunrise = "Ìlà-Oòrùn",
            sunriseReading = "Kíkà Ìlà-Oòrùn",
            moonriseReading = "Kíkà Ìyọ-Oṣùpá",
            moonrise = "Ìyọ-Oṣùpá",
            moonset = "Ìwọ̀-Oṣùpá",
            startsFromMoonrise = "Bẹ̀rẹ̀ láti ìyọ-oṣùpá",
            startsFromMuharramMoonrise = "Bẹ̀rẹ̀ láti 1 Al-Muharram (Ìyọ-Oṣùpá)",
            jumpToMoonrise = "Ìyọ-Oṣùpá"
        )
        AppLanguage.BN -> LocalizedStrings(
            appTitle = "নূর ফলক",
            planetaryDayRuler = "দিনের গ্রহ অধিপতি",
            planetaryHourRuler = "ঘণ্টার গ্রহ অধিপতি",
            siderealLunarMansion = "নাক্ষত্রিক চন্দ্র মঞ্জিল",
            allPlanetaryHours = "২৪টি গ্রহীয় ঘণ্টা",
            all28Mansions = "২৮টি নাক্ষত্রিক চন্দ্র মঞ্জিল",
            sunrise = "সূর্যোদয়",
            sunset = "সূর্যাস্ত",
            quranMovementTab = "কুরআন সূরা",
            names99Tab = "৯৯ আসমাউল হুসনা",
            celestialScheduleTab = "জ্যোতির্বিদ্যা ও সেটিংস",
            dailyMovement = "দৈনিক আবর্তন",
            yearlyMovement = "বার্ষিক আবর্তন",
            startsFromSunrise = "সূর্যোদয় থেকে শুরু",
            startsFromMuharram = "১লা মহররম থেকে শুরু",
            startTime = "শুরুর সময়",
            endTime = "শেষের সময়",
            countdownRemaining = "অবশিষ্ট সময়",
            readFullSurah = "সম্পূর্ণ আরবি পাঠ দেখুন",
            hideSurahText = "পাঠ লুকান",
            abjadValueWithoutAl = "আবজাদ মান (ال ব্যতীত)",
            countedLetters = "গণনাকৃত অক্ষর",
            autoDetectLocation = "স্বয়ংক্রিয় অবস্থান",
            selectCountryCity = "দেশ ও শহর নির্বাচন",
            selectDateTime = "তারিখ ও সময় নির্বাচন",
            liveNow = "লাইভ",
            resetToNow = "এখন",
            languageLabel = "বিশ্বজনীন ভাষা",
            dayHour = "দিনের ঘণ্টা",
            nightHour = "রাতের ঘণ্টা",
            searchPlaceholder = "অনুসন্ধান...",
            downloadOfflineQuran = "অফলাইনের জন্য ১১৪ সূরা সংরক্ষণ করুন",
            cachedSurahsCount = "সূরা সংরক্ষিত",
            jumpToMuharram1 = "১ মহররম",
            jumpToSunrise = "সূর্যোদয়",
            sunriseReading = "সূর্যোদয় পাঠ",
            moonriseReading = "চন্দ্রোদয় পাঠ",
            moonrise = "চন্দ্রোদয়",
            moonset = "চন্দ্রাস্ত",
            startsFromMoonrise = "চন্দ্রোদয় থেকে শুরু",
            startsFromMuharramMoonrise = "১লা মহররম থেকে শুরু (চন্দ্রোদয়)",
            jumpToMoonrise = "চন্দ্রোদয়"
        )
        else -> LocalizedStrings(
            appTitle = "Noor Falak",
            planetaryDayRuler = "Planetary Day Ruler",
            planetaryHourRuler = "Planetary Hour Ruler",
            siderealLunarMansion = "Sidereal Lunar Mansion",
            allPlanetaryHours = "24 Planetary Hours",
            all28Mansions = "28 Sidereal Lunar Mansions",
            sunrise = "Sunrise",
            sunset = "Sunset",
            quranMovementTab = "Qur'an Surahs",
            names99Tab = "99 Names",
            celestialScheduleTab = "Celestial & Setup",
            dailyMovement = "Daily Movement",
            yearlyMovement = "Yearly Movement",
            startsFromSunrise = "Starts from Sunrise",
            startsFromMuharram = "Starts from 1st Al-Muharram",
            startTime = "Start Time",
            endTime = "End Time",
            countdownRemaining = "Countdown",
            readFullSurah = "Display Full Arabic Surah",
            hideSurahText = "Hide Arabic Text",
            abjadValueWithoutAl = "Abjad Value (excluding ال)",
            countedLetters = "Counted Letters",
            autoDetectLocation = "Auto-Detect Location",
            selectCountryCity = "Countries & Cities",
            selectDateTime = "Select Date & Time",
            liveNow = "LIVE",
            resetToNow = "Reset to Live",
            languageLabel = "Universal Language",
            dayHour = "Day Hour",
            nightHour = "Night Hour",
            searchPlaceholder = "Search...",
            downloadOfflineQuran = "Cache All 114 Surahs Offline",
            cachedSurahsCount = "Surahs cached",
            jumpToMuharram1 = "1 Al-Muharram",
            jumpToSunrise = "Sunrise",
            sunriseReading = "Sunrise Reading",
            moonriseReading = "Moonrise Reading",
            moonrise = "Moonrise",
            moonset = "Moonset",
            startsFromMoonrise = "Starts from Moonrise",
            startsFromMuharramMoonrise = "Starts from 1st Al-Muharram (Moonrise)",
            jumpToMoonrise = "Moonrise"
        )
    }

    fun planetName(planet: Planet, lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> planet.arabicName
        AppLanguage.FR -> when (planet) {
            Planet.SUN -> "Soleil"
            Planet.MOON -> "Lune"
            Planet.MARS -> "Mars"
            Planet.MERCURY -> "Mercure"
            Planet.JUPITER -> "Jupiter"
            Planet.VENUS -> "Vénus"
            Planet.SATURN -> "Saturne"
            Planet.URANUS -> "Uranus"
            Planet.NEPTUNE -> "Neptune"
            Planet.PLUTO -> "Pluton"
        }
        AppLanguage.ES -> when (planet) {
            Planet.SUN -> "Sol"
            Planet.MOON -> "Luna"
            Planet.MARS -> "Marte"
            Planet.MERCURY -> "Mercurio"
            Planet.JUPITER -> "Júpiter"
            Planet.VENUS -> "Venus"
            Planet.SATURN -> "Saturno"
            Planet.URANUS -> "Urano"
            Planet.NEPTUNE -> "Neptuno"
            Planet.PLUTO -> "Plutón"
        }
        AppLanguage.TR -> when (planet) {
            Planet.SUN -> "Güneş"
            Planet.MOON -> "Ay"
            Planet.MARS -> "Merih (Mars)"
            Planet.MERCURY -> "Utarit (Merkür)"
            Planet.JUPITER -> "Müşteri (Jüpiter)"
            Planet.VENUS -> "Zühre (Venüs)"
            Planet.SATURN -> "Zühal (Satürn)"
            Planet.URANUS -> "Uranüs"
            Planet.NEPTUNE -> "Neptün"
            Planet.PLUTO -> "Plüton"
        }
        else -> "${planet.englishName} (${planet.arabicName})"
    }

    fun anchorShortLabel(anchor: com.example.domain.model.ReadingAnchor, lang: AppLanguage): String {
        val str = strings(lang)
        return when (anchor) {
            com.example.domain.model.ReadingAnchor.SUNRISE -> str.sunrise
            com.example.domain.model.ReadingAnchor.MOONRISE -> str.moonrise
            com.example.domain.model.ReadingAnchor.MIDNIGHT_RISE -> when (lang) {
                AppLanguage.AR -> "طالع ١٢ منتصف الليل"
                AppLanguage.FR -> "Lever 00h (Minuit)"
                AppLanguage.ES -> "Salida 12 AM"
                AppLanguage.TR -> "00:00 Doğumu"
                AppLanguage.UR -> "طلوعِ نصف شب (12 AM)"
                AppLanguage.ID -> "Terbit 12 AM"
                AppLanguage.MS -> "Terbit 12 AM"
                AppLanguage.DE -> "00:00 Aufgang"
                AppLanguage.HA -> "Fitowar 12 AM"
                AppLanguage.YO -> "Ìyọ 12 AM"
                AppLanguage.BN -> "১২ AM উদয়"
                AppLanguage.EN -> "12 AM Rise"
            }
            com.example.domain.model.ReadingAnchor.JUPITER_RISE -> when (lang) {
                AppLanguage.AR -> "طالع المشتري"
                AppLanguage.FR -> "Lever Jupiter"
                AppLanguage.ES -> "Salida Júpiter"
                AppLanguage.TR -> "Müşteri Doğumu"
                AppLanguage.UR -> "طلوعِ مشتری"
                else -> "Jupiter Rise"
            }
            com.example.domain.model.ReadingAnchor.VENUS_RISE -> when (lang) {
                AppLanguage.AR -> "طالع الزهرة"
                AppLanguage.FR -> "Lever Vénus"
                AppLanguage.ES -> "Salida Venus"
                AppLanguage.TR -> "Zühre Doğumu"
                AppLanguage.UR -> "طلوعِ زہرہ"
                else -> "Venus Rise"
            }
            com.example.domain.model.ReadingAnchor.MERCURY_RISE -> when (lang) {
                AppLanguage.AR -> "طالع عطارد"
                AppLanguage.FR -> "Lever Mercure"
                AppLanguage.ES -> "Salida Mercurio"
                AppLanguage.TR -> "Utarit Doğumu"
                AppLanguage.UR -> "طلوعِ عطارد"
                else -> "Mercury Rise"
            }
            com.example.domain.model.ReadingAnchor.MARS_RISE -> when (lang) {
                AppLanguage.AR -> "طالع المريخ"
                AppLanguage.FR -> "Lever Mars"
                AppLanguage.ES -> "Salida Marte"
                AppLanguage.TR -> "Merih Doğumu"
                AppLanguage.UR -> "طلوعِ مریخ"
                else -> "Mars Rise"
            }
            com.example.domain.model.ReadingAnchor.SATURN_RISE -> when (lang) {
                AppLanguage.AR -> "طالع زحل"
                AppLanguage.FR -> "Lever Saturne"
                AppLanguage.ES -> "Salida Saturno"
                AppLanguage.TR -> "Zühal Doğumu"
                AppLanguage.UR -> "طلوعِ زحل"
                else -> "Saturn Rise"
            }
            com.example.domain.model.ReadingAnchor.URANUS_RISE -> when (lang) {
                AppLanguage.AR -> "طالع أورانوس"
                AppLanguage.FR -> "Lever Uranus"
                AppLanguage.ES -> "Salida Urano"
                AppLanguage.TR -> "Uranüs Doğumu"
                AppLanguage.UR -> "طلوعِ یورینس"
                else -> "Uranus Rise"
            }
            com.example.domain.model.ReadingAnchor.NEPTUNE_RISE -> when (lang) {
                AppLanguage.AR -> "طالع نبتون"
                AppLanguage.FR -> "Lever Neptune"
                AppLanguage.ES -> "Salida Neptuno"
                AppLanguage.TR -> "Neptün Doğumu"
                AppLanguage.UR -> "طلوعِ نیپچون"
                else -> "Neptune Rise"
            }
            com.example.domain.model.ReadingAnchor.PLUTO_RISE -> when (lang) {
                AppLanguage.AR -> "طالع بلوتو"
                AppLanguage.FR -> "Lever Pluton"
                AppLanguage.ES -> "Salida Plutón"
                AppLanguage.TR -> "Plüton Doğumu"
                AppLanguage.UR -> "طلوعِ پلوٹو"
                else -> "Pluto Rise"
            }
        }
    }

    fun anchorStartDescription(
        anchor: com.example.domain.model.ReadingAnchor,
        isYearly: Boolean,
        lang: AppLanguage
    ): String {
        val label = anchorShortLabel(anchor, lang)
        return if (isYearly) {
            when (lang) {
                AppLanguage.AR -> "تبدأ من غرة المحرم ($label)"
                AppLanguage.FR -> "Débute le 1er Al-Muharram ($label)"
                AppLanguage.ES -> "Inicia el 1 de Al-Muharram ($label)"
                AppLanguage.TR -> "1 Muharrem'de başlar ($label)"
                AppLanguage.UR -> "یکم محرم سے شروع ($label)"
                else -> "Starts from 1st Al-Muharram ($label)"
            }
        } else {
            when (lang) {
                AppLanguage.AR -> "تبدأ من $label"
                AppLanguage.FR -> "Débute à : $label"
                AppLanguage.ES -> "Inicia en $label"
                AppLanguage.TR -> "Başlangıç: $label"
                AppLanguage.UR -> "آغاز: $label"
                else -> "Starts from $label"
            }
        }
    }

    fun aspectLabel(type: com.example.domain.model.CelestialAspectType, lang: AppLanguage): String = when (lang) {
        com.example.domain.model.AppLanguage.AR -> type.arabicName
        com.example.domain.model.AppLanguage.FR -> when (type) {
            com.example.domain.model.CelestialAspectType.CONJUNCTION -> "Conjonction"
            com.example.domain.model.CelestialAspectType.SEXTILE -> "Sextile"
            com.example.domain.model.CelestialAspectType.SQUARE -> "Carré"
            com.example.domain.model.CelestialAspectType.TRINE -> "Trigone"
            com.example.domain.model.CelestialAspectType.OPPOSITION -> "Opposition"
        }
        com.example.domain.model.AppLanguage.ES -> when (type) {
            com.example.domain.model.CelestialAspectType.CONJUNCTION -> "Conjunción"
            com.example.domain.model.CelestialAspectType.SEXTILE -> "Sextil"
            com.example.domain.model.CelestialAspectType.SQUARE -> "Cuadratura"
            com.example.domain.model.CelestialAspectType.TRINE -> "Trígono"
            com.example.domain.model.CelestialAspectType.OPPOSITION -> "Oposición"
        }
        com.example.domain.model.AppLanguage.TR -> when (type) {
            com.example.domain.model.CelestialAspectType.CONJUNCTION -> "Kavuşum"
            com.example.domain.model.CelestialAspectType.SEXTILE -> "Altmışlık"
            com.example.domain.model.CelestialAspectType.SQUARE -> "Kare"
            com.example.domain.model.CelestialAspectType.TRINE -> "Üçgen"
            com.example.domain.model.CelestialAspectType.OPPOSITION -> "Karşıt"
        }
        com.example.domain.model.AppLanguage.UR -> when (type) {
            com.example.domain.model.CelestialAspectType.CONJUNCTION -> "قران"
            com.example.domain.model.CelestialAspectType.SEXTILE -> "تسدیس"
            com.example.domain.model.CelestialAspectType.SQUARE -> "تربیع"
            com.example.domain.model.CelestialAspectType.TRINE -> "تثلیث"
            com.example.domain.model.CelestialAspectType.OPPOSITION -> "مقابلہ"
        }
        else -> type.englishName
    }
}
