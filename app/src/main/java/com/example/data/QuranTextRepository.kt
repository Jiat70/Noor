package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val ayahsJoined: String, // separated by '\n'
    val updatedAtMillis: Long
)

@Dao
interface CachedSurahDao {
    @Query("SELECT * FROM cached_surahs WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): CachedSurahEntity?

    @Query("SELECT surahNumber FROM cached_surahs")
    suspend fun getCachedSurahNumbers(): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CachedSurahEntity)
}

@Database(entities = [CachedSurahEntity::class], version = 1, exportSchema = false)
abstract class NoorFalakDatabase : RoomDatabase() {
    abstract fun cachedSurahDao(): CachedSurahDao

    companion object {
        @Volatile
        private var INSTANCE: NoorFalakDatabase? = null

        fun getInstance(context: Context): NoorFalakDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoorFalakDatabase::class.java,
                    "noor_falak_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

@JsonClass(generateAdapter = true)
data class AlQuranSurahResponse(
    val code: Int,
    val status: String,
    val data: AlQuranSurahData?
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahData(
    val number: Int,
    val name: String,
    val ayahs: List<AlQuranAyah>
)

@JsonClass(generateAdapter = true)
data class AlQuranAyah(
    val number: Int,
    val numberInSurah: Int,
    val text: String
)

interface AlQuranCloudService {
    @GET("v1/surah/{number}/quran-uthmani")
    suspend fun getSurahUthmani(@Path("number") surahNumber: Int): AlQuranSurahResponse
}

sealed interface SurahTextState {
    data object Loading : SurahTextState
    data class Ready(val ayahs: List<String>, val fromOfflineCache: Boolean) : SurahTextState
    data class Error(val message: String) : SurahTextState
}

class QuranTextRepository(context: Context) {
    private val dao = NoorFalakDatabase.getInstance(context).cachedSurahDao()

    private val api: AlQuranCloudService by lazy {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranCloudService::class.java)
    }

    suspend fun getSurahAyahs(surahNumber: Int): SurahTextState = withContext(Dispatchers.IO) {
        // 1. Check Room persistent cache first (most complete Uthmani script)
        val cached = dao.getSurah(surahNumber)
        if (cached != null && cached.ayahsJoined.isNotBlank()) {
            val lines = cached.ayahsJoined.split("\n").filter { it.isNotBlank() }
            return@withContext SurahTextState.Ready(lines, fromOfflineCache = true)
        }

        // 2. Try fetching complete Uthmani text from AlQuran Cloud API and persist to Room
        val networkResult = runCatching {
            val response = api.getSurahUthmani(surahNumber)
            val ayahs = response.data?.ayahs.orEmpty().map { cleanBismillahPrefix(surahNumber, it.numberInSurah, it.text) }
            if (ayahs.isNotEmpty()) {
                dao.upsert(
                    CachedSurahEntity(
                        surahNumber = surahNumber,
                        ayahsJoined = ayahs.joinToString("\n"),
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
                ayahs
            } else {
                emptyList()
            }
        }

        val fetched = networkResult.getOrNull()
        if (!fetched.isNullOrEmpty()) {
            return@withContext SurahTextState.Ready(fetched, fromOfflineCache = false)
        }

        // 3. Fallback to bundled offline Surahs if offline
        val bundled = BundledSurahTexts.OFFLINE_SURAHS[surahNumber]
        if (bundled != null) {
            return@withContext SurahTextState.Ready(bundled, fromOfflineCache = true)
        }

        SurahTextState.Error(
            networkResult.exceptionOrNull()?.localizedMessage ?: "Unable to load Surah text offline"
        )
    }

    suspend fun getCachedSurahCount(): Int = withContext(Dispatchers.IO) {
        val dbSet = dao.getCachedSurahNumbers().toSet()
        (dbSet + BundledSurahTexts.OFFLINE_SURAHS.keys).size
    }

    suspend fun prefetchAllSurahs(onProgress: (Int, Int) -> Unit) = withContext(Dispatchers.IO) {
        val existing = dao.getCachedSurahNumbers().toMutableSet()
        var done = existing.size
        onProgress(done, 114)
        for (num in 1..114) {
            if (!existing.contains(num)) {
                runCatching {
                    val response = api.getSurahUthmani(num)
                    val ayahs = response.data?.ayahs.orEmpty().map {
                        cleanBismillahPrefix(num, it.numberInSurah, it.text)
                    }
                    if (ayahs.isNotEmpty()) {
                        dao.upsert(
                            CachedSurahEntity(
                                surahNumber = num,
                                ayahsJoined = ayahs.joinToString("\n"),
                                updatedAtMillis = System.currentTimeMillis()
                            )
                        )
                        existing.add(num)
                    }
                }
                done = existing.size
                onProgress(done, 114)
            }
        }
    }

    private fun cleanBismillahPrefix(surahNumber: Int, ayahNumber: Int, raw: String): String {
        val trimmed = raw.trim()
        if (surahNumber == 1 || surahNumber == 9 || ayahNumber != 1) return trimmed
        val uthmaniBismillah = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
        val simpleBismillah = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        return when {
            trimmed.startsWith(uthmaniBismillah) -> trimmed.removePrefix(uthmaniBismillah).trim()
            trimmed.startsWith(simpleBismillah) -> trimmed.removePrefix(simpleBismillah).trim()
            else -> trimmed
        }.ifEmpty { trimmed }
    }
}
