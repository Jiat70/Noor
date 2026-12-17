package com.example.data

import com.example.domain.model.CityLocation
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object WorldCitiesCatalog {

    val CITIES: List<CityLocation> = listOf(
        // Saudi Arabia & Arabian Peninsula
        CityLocation("sa_makkah", "Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CityLocation("sa_madinah", "Madinah", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        CityLocation("sa_riyadh", "Riyadh", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        CityLocation("sa_jeddah", "Jeddah", "Saudi Arabia", 21.5433, 39.1728, "Asia/Riyadh"),
        CityLocation("ae_dubai", "Dubai", "United Arab Emirates", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("ae_abudhabi", "Abu Dhabi", "United Arab Emirates", 24.4539, 54.3773, "Asia/Dubai"),
        CityLocation("qa_doha", "Doha", "Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        CityLocation("kw_kuwait", "Kuwait City", "Kuwait", 29.3759, 47.9774, "Asia/Kuwait"),
        CityLocation("bh_manama", "Manama", "Bahrain", 26.2285, 50.5860, "Asia/Bahrain"),
        CityLocation("om_muscat", "Muscat", "Oman", 23.5880, 58.3829, "Asia/Muscat"),
        CityLocation("ye_sanaa", "Sana'a", "Yemen", 15.3694, 44.1910, "Asia/Aden"),

        // Levant & Mesopotamia & Persia
        CityLocation("ps_jerusalem", "Al-Quds (Jerusalem)", "Palestine", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityLocation("jo_amman", "Amman", "Jordan", 31.9454, 35.9284, "Asia/Amman"),
        CityLocation("lb_beirut", "Beirut", "Lebanon", 33.8938, 35.5018, "Asia/Beirut"),
        CityLocation("sy_damascus", "Damascus", "Syria", 33.5138, 36.2765, "Asia/Damascus"),
        CityLocation("iq_baghdad", "Baghdad", "Iraq", 33.3152, 44.3661, "Asia/Baghdad"),
        CityLocation("ir_tehran", "Tehran", "Iran", 35.6892, 51.3890, "Asia/Tehran"),
        CityLocation("ir_mashhad", "Mashhad", "Iran", 36.2605, 59.6168, "Asia/Tehran"),

        // West, North, East & Southern Africa
        CityLocation("ng_lagos", "Lagos", "Nigeria", 6.5244, 3.3792, "Africa/Lagos"),
        CityLocation("ng_abuja", "Abuja", "Nigeria", 9.0765, 7.3986, "Africa/Lagos"),
        CityLocation("ng_kano", "Kano", "Nigeria", 12.0022, 8.5920, "Africa/Lagos"),
        CityLocation("ng_ibadan", "Ibadan", "Nigeria", 7.3775, 3.9470, "Africa/Lagos"),
        CityLocation("ng_ilorin", "Ilorin", "Nigeria", 8.4799, 4.5418, "Africa/Lagos"),
        CityLocation("ng_sokoto", "Sokoto", "Nigeria", 13.0059, 5.2476, "Africa/Lagos"),
        CityLocation("ng_kaduna", "Kaduna", "Nigeria", 10.5105, 7.4165, "Africa/Lagos"),
        CityLocation("ng_portharcourt", "Port Harcourt", "Nigeria", 4.8156, 7.0498, "Africa/Lagos"),
        CityLocation("eg_cairo", "Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        CityLocation("eg_alexandria", "Alexandria", "Egypt", 31.2001, 29.9187, "Africa/Cairo"),
        CityLocation("ma_casablanca", "Casablanca", "Morocco", 33.5731, -7.5898, "Africa/Casablanca"),
        CityLocation("ma_fez", "Fez", "Morocco", 34.0181, -5.0078, "Africa/Casablanca"),
        CityLocation("dz_algiers", "Algiers", "Algeria", 36.7538, 3.0588, "Africa/Algiers"),
        CityLocation("tn_tunis", "Tunis", "Tunisia", 36.8065, 10.1815, "Africa/Tunis"),
        CityLocation("ly_tripoli", "Tripoli", "Libya", 32.8872, 13.1913, "Africa/Tripoli"),
        CityLocation("sd_khartoum", "Khartoum", "Sudan", 15.5007, 32.5599, "Africa/Khartoum"),
        CityLocation("sn_dakar", "Dakar", "Senegal", 14.7167, -17.4677, "Africa/Dakar"),
        CityLocation("gh_accra", "Accra", "Ghana", 5.6037, -0.1870, "Africa/Accra"),
        CityLocation("ci_abidjan", "Abidjan", "Côte d'Ivoire", 5.3600, -4.0083, "Africa/Abidjan"),
        CityLocation("ml_bamako", "Bamako", "Mali", 12.6392, -8.0029, "Africa/Bamako"),
        CityLocation("ne_niamey", "Niamey", "Niger", 13.5116, 2.1254, "Africa/Niamey"),
        CityLocation("cm_yaounde", "Yaoundé", "Cameroon", 3.8480, 11.5021, "Africa/Douala"),
        CityLocation("et_addis", "Addis Ababa", "Ethiopia", 9.0320, 38.7469, "Africa/Addis_Ababa"),
        CityLocation("ke_nairobi", "Nairobi", "Kenya", -1.2921, 36.8219, "Africa/Nairobi"),
        CityLocation("tz_daressalaam", "Dar es Salaam", "Tanzania", -6.7924, 39.2083, "Africa/Dar_es_Salaam"),
        CityLocation("so_mogadishu", "Mogadishu", "Somalia", 2.0469, 45.3182, "Africa/Mogadishu"),
        CityLocation("ug_kampala", "Kampala", "Uganda", 0.3476, 32.5825, "Africa/Kampala"),
        CityLocation("za_johannesburg", "Johannesburg", "South Africa", -26.2041, 28.0473, "Africa/Johannesburg"),
        CityLocation("za_capetown", "Cape Town", "South Africa", -33.9249, 18.4241, "Africa/Johannesburg"),

        // South, Southeast & Central & East Asia
        CityLocation("pk_karachi", "Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityLocation("pk_lahore", "Lahore", "Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        CityLocation("pk_islamabad", "Islamabad", "Pakistan", 33.6844, 73.0479, "Asia/Karachi"),
        CityLocation("in_delhi", "New Delhi", "India", 28.6139, 77.2090, "Asia/Kolkata"),
        CityLocation("in_mumbai", "Mumbai", "India", 19.0760, 72.8777, "Asia/Kolkata"),
        CityLocation("in_hyderabad", "Hyderabad", "India", 17.3850, 78.4867, "Asia/Kolkata"),
        CityLocation("in_lucknow", "Lucknow", "India", 26.8467, 80.9462, "Asia/Kolkata"),
        CityLocation("bd_dhaka", "Dhaka", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
        CityLocation("bd_chattogram", "Chattogram", "Bangladesh", 22.3569, 91.7832, "Asia/Dhaka"),
        CityLocation("af_kabul", "Kabul", "Afghanistan", 34.5553, 69.2075, "Asia/Kabul"),
        CityLocation("uz_tashkent", "Tashkent", "Uzbekistan", 41.2995, 69.2401, "Asia/Tashkent"),
        CityLocation("uz_bukhara", "Bukhara", "Uzbekistan", 39.7747, 64.4286, "Asia/Samarkand"),
        CityLocation("kz_astana", "Astana", "Kazakhstan", 51.1605, 71.4704, "Asia/Almaty"),
        CityLocation("az_baku", "Baku", "Azerbaijan", 40.4093, 49.8671, "Asia/Baku"),
        CityLocation("id_jakarta", "Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("id_surabaya", "Surabaya", "Indonesia", -7.2575, 112.7521, "Asia/Jakarta"),
        CityLocation("id_bandung", "Bandung", "Indonesia", -6.9175, 107.6191, "Asia/Jakarta"),
        CityLocation("my_kl", "Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("sg_singapore", "Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        CityLocation("bn_bsb", "Bandar Seri Begawan", "Brunei", 4.9031, 114.9398, "Asia/Brunei"),
        CityLocation("th_bangkok", "Bangkok", "Thailand", 13.7563, 100.5018, "Asia/Bangkok"),
        CityLocation("ph_manila", "Manila", "Philippines", 14.5995, 120.9842, "Asia/Manila"),
        CityLocation("cn_beijing", "Beijing", "China", 39.9042, 116.4074, "Asia/Shanghai"),
        CityLocation("jp_tokyo", "Tokyo", "Japan", 35.6762, 139.6503, "Asia/Tokyo"),
        CityLocation("kr_seoul", "Seoul", "South Korea", 37.5665, 126.9780, "Asia/Seoul"),

        // Turkey & Europe
        CityLocation("tr_istanbul", "Istanbul", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        CityLocation("tr_ankara", "Ankara", "Turkey", 39.9334, 32.8597, "Europe/Istanbul"),
        CityLocation("tr_konya", "Konya", "Turkey", 37.8746, 32.4932, "Europe/Istanbul"),
        CityLocation("gb_london", "London", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
        CityLocation("gb_birmingham", "Birmingham", "United Kingdom", 52.4862, -1.8904, "Europe/London"),
        CityLocation("fr_paris", "Paris", "France", 48.8566, 2.3522, "Europe/Paris"),
        CityLocation("fr_marseille", "Marseille", "France", 43.2965, 5.3698, "Europe/Paris"),
        CityLocation("de_berlin", "Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
        CityLocation("de_frankfurt", "Frankfurt", "Germany", 50.1109, 8.6821, "Europe/Berlin"),
        CityLocation("es_madrid", "Madrid", "Spain", 40.4168, -3.7038, "Europe/Madrid"),
        CityLocation("es_cordoba", "Córdoba", "Spain", 37.8882, -4.7794, "Europe/Madrid"),
        CityLocation("es_granada", "Granada", "Spain", 37.1773, -3.5986, "Europe/Madrid"),
        CityLocation("it_rome", "Rome", "Italy", 41.9028, 12.4964, "Europe/Rome"),
        CityLocation("nl_amsterdam", "Amsterdam", "Netherlands", 52.3676, 4.9041, "Europe/Amsterdam"),
        CityLocation("be_brussels", "Brussels", "Belgium", 50.8503, 4.3517, "Europe/Brussels"),
        CityLocation("ch_zurich", "Zurich", "Switzerland", 47.3769, 8.5417, "Europe/Zurich"),
        CityLocation("at_vienna", "Vienna", "Austria", 48.2082, 16.3738, "Europe/Vienna"),
        CityLocation("se_stockholm", "Stockholm", "Sweden", 59.3293, 18.0686, "Europe/Stockholm"),
        CityLocation("no_oslo", "Oslo", "Norway", 59.9139, 10.7522, "Europe/Oslo"),
        CityLocation("ba_sarajevo", "Sarajevo", "Bosnia & Herzegovina", 43.8563, 18.4131, "Europe/Sarajevo"),
        CityLocation("ru_moscow", "Moscow", "Russia", 55.7558, 37.6173, "Europe/Moscow"),
        CityLocation("ru_kazan", "Kazan", "Russia", 55.7961, 49.1064, "Europe/Moscow"),

        // Americas & Oceania
        CityLocation("us_nyc", "New York", "United States", 40.7128, -74.0060, "America/New_York"),
        CityLocation("us_chicago", "Chicago", "United States", 41.8781, -87.6298, "America/Chicago"),
        CityLocation("us_houston", "Houston", "United States", 29.7604, -95.3698, "America/Chicago"),
        CityLocation("us_la", "Los Angeles", "United States", 34.0522, -118.2437, "America/Los_Angeles"),
        CityLocation("us_dc", "Washington D.C.", "United States", 38.9072, -77.0369, "America/New_York"),
        CityLocation("ca_toronto", "Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
        CityLocation("ca_montreal", "Montreal", "Canada", 45.5017, -73.5673, "America/Toronto"),
        CityLocation("ca_vancouver", "Vancouver", "Canada", 49.2827, -123.1207, "America/Vancouver"),
        CityLocation("mx_cdmx", "Mexico City", "Mexico", 19.4326, -99.1332, "America/Mexico_City"),
        CityLocation("br_saopaulo", "São Paulo", "Brazil", -23.5505, -46.6333, "America/Sao_Paulo"),
        CityLocation("ar_buenosaires", "Buenos Aires", "Argentina", -34.6037, -58.3816, "America/Argentina/Buenos_Aires"),
        CityLocation("au_sydney", "Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        CityLocation("au_melbourne", "Melbourne", "Australia", -37.8136, 144.9631, "Australia/Melbourne"),
        CityLocation("nz_auckland", "Auckland", "New Zealand", -36.8485, 174.7633, "Pacific/Auckland")
    )

    val COUNTRIES: List<String> = CITIES.map { it.country }.distinct().sorted()

    fun findNearest(lat: Double, lon: Double): CityLocation {
        return CITIES.minByOrNull { haversineKm(lat, lon, it.latitude, it.longitude) } ?: CITIES.first()
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }
}
