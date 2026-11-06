package com.example.data

import android.content.Context
import com.example.model.Couplet
import com.example.model.Ghazal
import com.example.util.PersianNumerals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.security.SecureRandom

class HafezRepository(private val context: Context) {
    private val secureRandom = SecureRandom()
    private val mutex = Mutex()

    companion object {
        @Volatile
        private var cachedGhazals: List<Ghazal>? = null
    }

    suspend fun getAllGhazals(): List<Ghazal> {
        cachedGhazals?.let { return it }
        return mutex.withLock {
            cachedGhazals?.let { return it }
            val loaded = withContext(Dispatchers.IO) {
                loadFromAssets()
            }
            cachedGhazals = loaded
            loaded
        }
    }

    fun loadFromAssetsBlocking(): List<Ghazal> {
        cachedGhazals?.let { return it }
        val loaded = loadFromAssets()
        cachedGhazals = loaded
        return loaded
    }

    private fun loadFromAssets(): List<Ghazal> {
        val jsonText = context.assets.open("data/hafez.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val jsonArray = JSONArray(jsonText)
        val result = ArrayList<Ghazal>(jsonArray.length())

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val id = obj.optInt("id", i + 1)
            val numberFa = obj.optString("numberFa", PersianNumerals.toPersian(id))
            val title = obj.optString("title", "غزل شمارهٔ $numberFa")
            val firstLine = obj.optString("firstLine", "")
            val tafsir = obj.optString("tafsir", "")

            val coupletsJson = obj.getJSONArray("couplets")
            val couplets = ArrayList<Couplet>(coupletsJson.length())
            val rawPoemBuilder = StringBuilder(256)
            for (j in 0 until coupletsJson.length()) {
                val cObj = coupletsJson.getJSONObject(j)
                val m1 = cObj.optString("m1", "")
                val m2 = cObj.optString("m2", "")
                couplets.add(Couplet(m1 = m1, m2 = m2))
                rawPoemBuilder.append(m1).append(' ').append(m2).append(' ')
            }

            // Pre-normalize once during initial background load so search is O(1) string scan with zero allocations
            val precomputedSearch = PersianNumerals.normalizeForSearch(
                "$id $title $rawPoemBuilder $tafsir"
            )

            result.add(
                Ghazal(
                    id = id,
                    numberFa = numberFa,
                    title = title,
                    firstLine = firstLine,
                    couplets = couplets,
                    tafsir = tafsir,
                    searchIndexText = precomputedSearch
                )
            )
        }
        return result
    }

    fun drawCryptographicRandomGhazal(
        allGhazals: List<Ghazal>,
        drawnIdsInSession: Set<Int>
    ): Ghazal {
        require(allGhazals.isNotEmpty()) { "Ghazal dataset cannot be empty" }
        val pool = if (drawnIdsInSession.size < allGhazals.size) {
            allGhazals.filterNot { it.id in drawnIdsInSession }
        } else {
            allGhazals
        }
        val randomIndex = secureRandom.nextInt(pool.size)
        return pool[randomIndex]
    }
}
