package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.JsonReader
import android.util.JsonToken
import com.example.model.Couplet
import com.example.model.Ghazal
import com.example.model.GhazalSummary
import com.example.util.PersianNumerals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.security.SecureRandom

class HafezRepository(context: Context) {
    private val appContext = context.applicationContext
    private val secureRandom by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { SecureRandom() }
    private val dbMutex = Mutex()

    companion object {
        private const val EXPECTED_GHAZAL_COUNT = 495
        private const val IO_BUFFER_BYTES = 16 * 1024
        private const val DB_ASSET_PATH = "data/falush_divan.db"
        private const val LEGACY_DB_LOCAL_NAME = "falush_divan_v1.db"
        private const val DB_LOCAL_NAME = "falush_divan_v2.db"
        private const val MIN_VALID_DB_BYTES = 200_000L

        @Volatile
        private var cachedGhazals: List<Ghazal>? = null

        @Volatile
        private var cachedSummaries: List<GhazalSummary>? = null

        @Volatile
        private var cachedDatabase: SQLiteDatabase? = null

        private val dbOpenLock = Any()
        private val jsonLoadLock = Any()
    }

    /**
     * Loads lightweight Ghazal summaries (<2ms via precompiled SQLite DB, falling back to JSON
     * only if the DB asset is unavailable). Avoids loading full couplets/tafsir/search blobs on startup.
     */
    suspend fun getGhazalSummaries(): List<GhazalSummary> {
        cachedSummaries?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedSummaries?.let { return@withContext it }
            val fromDb = runCatching {
                val db = ensureDatabaseOpen()
                queryAllSummaries(db)
            }.getOrNull()

            if (!fromDb.isNullOrEmpty()) {
                cachedSummaries = fromDb
                return@withContext fromDb
            }

            val all = getAllGhazals()
            val mapped = all.map { it.toSummary() }
            cachedSummaries = mapped
            mapped
        }
    }

    /**
     * Fetches a single Ghazal by ID in <1ms using primary key lookup on the SQLite DB.
     */
    suspend fun getGhazalById(id: Int): Ghazal? {
        cachedGhazals?.let { all ->
            return all.getOrNull(id - 1)?.takeIf { it.id == id } ?: all.find { it.id == id }
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val db = ensureDatabaseOpen()
                queryGhazalById(db, id)
            }.getOrNull() ?: getAllGhazals().let { all ->
                all.getOrNull(id - 1)?.takeIf { it.id == id } ?: all.find { it.id == id }
            }
        }
    }

    /**
     * Fetches an ordered adjacent Ghazal (delta = +1 or -1 with wrap-around).
     */
    suspend fun getAdjacentGhazal(currentId: Int, delta: Int, totalCount: Int): Ghazal? {
        val count = if (totalCount > 0) totalCount else EXPECTED_GHAZAL_COUNT
        val zeroBased = (currentId - 1).coerceIn(0, count - 1)
        val targetIndex = ((zeroBased + delta) % count + count) % count
        val targetId = targetIndex + 1
        return getGhazalById(targetId)
    }

    /**
     * Draws a cryptographically random Ghazal excluding [drawnIdsInSession], loading only the
     * single chosen row from SQLite rather than parsing the entire corpus.
     */
    suspend fun drawCryptographicRandomGhazalById(
        totalCount: Int,
        drawnIdsInSession: Set<Int>
    ): Ghazal {
        val count = if (totalCount > 0) totalCount else EXPECTED_GHAZAL_COUNT
        val selectedId = withContext(Dispatchers.Default) {
            pickRandomId(count, drawnIdsInSession)
        }
        return getGhazalById(selectedId)
            ?: getAllGhazals().let { drawCryptographicRandomGhazal(it, drawnIdsInSession) }
    }

    /**
     * Searches summaries natively in SQLite C `INSTR` with exact numeric ID matching,
     * Persian/Arabic normalization, ZWNJ-free compound fallback, and relevance ranking.
     */
    suspend fun searchSummaries(rawQuery: String): List<GhazalSummary> {
        val allSummaries = getGhazalSummaries()
        if (rawQuery.isBlank()) return allSummaries

        val normalized = PersianNumerals.normalizeForSearch(rawQuery)
        if (normalized.isEmpty()) return allSummaries

        val queryNumber = normalized.toIntOrNull()
        if (queryNumber != null) {
            val exact = allSummaries.getOrNull(queryNumber - 1)?.takeIf { it.id == queryNumber }
                ?: allSummaries.find { it.id == queryNumber }
            return if (exact != null) listOf(exact) else emptyList()
        }

        return withContext(Dispatchers.IO) {
            val dbResult = runCatching {
                val db = ensureDatabaseOpen()
                querySearchSummaries(db, normalized, PersianNumerals.normalizeCompact(rawQuery))
            }.getOrNull()

            if (dbResult != null) {
                dbResult
            } else {
                val all = getAllGhazals()
                filterGhazalsInMemory(all, normalized, PersianNumerals.normalizeCompact(rawQuery))
                    .map { it.toSummary() }
            }
        }
    }

    suspend fun getAllGhazals(): List<Ghazal> {
        cachedGhazals?.let { return it }
        return dbMutex.withLock {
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
        synchronized(jsonLoadLock) {
            cachedGhazals?.let { return it }
            val loaded = loadFromAssets()
            cachedGhazals = loaded
            return loaded
        }
    }

    private fun ensureDatabaseOpen(): SQLiteDatabase {
        cachedDatabase?.takeIf { it.isOpen }?.let { return it }
        synchronized(dbOpenLock) {
            cachedDatabase?.takeIf { it.isOpen }?.let { return it }
            // Remove legacy v1 DB so upgraded users receive the updated offline tafsir corpus.
            File(appContext.noBackupFilesDir, LEGACY_DB_LOCAL_NAME).takeIf { it.exists() }?.delete()
            File(appContext.noBackupFilesDir, "$LEGACY_DB_LOCAL_NAME.tmp").takeIf { it.exists() }?.delete()
            val targetFile = File(appContext.noBackupFilesDir, DB_LOCAL_NAME)
            if (!targetFile.exists() || targetFile.length() < MIN_VALID_DB_BYTES) {
                targetFile.parentFile?.mkdirs()
                val tmpFile = File(appContext.noBackupFilesDir, "$DB_LOCAL_NAME.tmp")
                appContext.assets.open(DB_ASSET_PATH).use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        input.copyTo(output, IO_BUFFER_BYTES)
                    }
                }
                if (targetFile.exists()) {
                    targetFile.delete()
                }
                if (!tmpFile.renameTo(targetFile)) {
                    tmpFile.copyTo(targetFile, overwrite = true)
                    tmpFile.delete()
                }
            }
            val db = SQLiteDatabase.openDatabase(
                targetFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            cachedDatabase = db
            return db
        }
    }

    private fun queryAllSummaries(db: SQLiteDatabase): List<GhazalSummary> {
        val result = ArrayList<GhazalSummary>(EXPECTED_GHAZAL_COUNT)
        db.rawQuery(
            "SELECT id, number_fa, title, couplets_count_fa, preview_verse FROM ghazals ORDER BY id ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    GhazalSummary(
                        id = cursor.getInt(0),
                        numberFa = cursor.getString(1),
                        title = cursor.getString(2),
                        coupletsCountFa = cursor.getString(3),
                        previewVerse = cursor.getString(4)
                    )
                )
            }
        }
        return result
    }

    private fun queryGhazalById(db: SQLiteDatabase, id: Int): Ghazal? {
        db.rawQuery(
            "SELECT id, number_fa, title, couplets_blob, tafsir FROM ghazals WHERE id = ? LIMIT 1",
            arrayOf(id.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            val couplets = decodeCouplets(cursor.getString(3))
            return Ghazal(
                id = cursor.getInt(0),
                numberFa = cursor.getString(1),
                title = cursor.getString(2),
                firstLine = couplets.firstOrNull()?.m1.orEmpty(),
                couplets = couplets,
                tafsir = cursor.getString(4)
            )
        }
    }

    private fun querySearchSummaries(
        db: SQLiteDatabase,
        normalized: String,
        compactQuery: String
    ): List<GhazalSummary> {
        val tokens = if (normalized.indexOf(' ') >= 0) {
            normalized.split(' ').filter { it.isNotEmpty() }
        } else {
            listOf(normalized)
        }

        val whereClauses = ArrayList<String>(tokens.size)
        val args = ArrayList<String>(tokens.size * 3 + 2)
        for (i in tokens.indices) {
            val token = tokens[i]
            if (isAsciiDigits(token)) {
                whereClauses.add(
                    "(INSTR(' ' || title_norm || ' ', ' ' || ? || ' ') > 0 " +
                        "OR INSTR(' ' || verses_norm || ' ', ' ' || ? || ' ') > 0 " +
                        "OR INSTR(' ' || tafsir_norm || ' ', ' ' || ? || ' ') > 0)"
                )
            } else {
                whereClauses.add(
                    "(INSTR(title_norm, ?) > 0 OR INSTR(verses_norm, ?) > 0 OR INSTR(tafsir_norm, ?) > 0)"
                )
            }
            args.add(token)
            args.add(token)
            args.add(token)
        }
        args.add(normalized)
        args.add(normalized)

        val sql = buildString {
            append("SELECT id, number_fa, title, couplets_count_fa, preview_verse FROM ghazals WHERE ")
            append(whereClauses.joinToString(" AND "))
            append(" ORDER BY (INSTR(title_norm, ?) > 0) DESC, (INSTR(verses_norm, ?) > 0) DESC, id ASC")
        }

        val primaryHits = ArrayList<GhazalSummary>(64)
        db.rawQuery(sql, args.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) {
                primaryHits.add(
                    GhazalSummary(
                        id = cursor.getInt(0),
                        numberFa = cursor.getString(1),
                        title = cursor.getString(2),
                        coupletsCountFa = cursor.getString(3),
                        previewVerse = cursor.getString(4)
                    )
                )
            }
        }
        if (primaryHits.isNotEmpty() || compactQuery.isEmpty()) {
            return primaryHits
        }

        // Secondary pass: matches ZWNJ-omitted Persian compounds ("میرود", "صاحبدلان")
        // and Alef-madda keyboard omissions ("اسمان") across all tokens.
        val compactTokens = tokens.mapNotNull { token ->
            PersianNumerals.normalizeCompact(token).takeIf { it.isNotEmpty() }
        }
        if (compactTokens.isEmpty()) return emptyList()

        val compactClauses = compactTokens.joinToString(" AND ") { "INSTR(compact_all, ?) > 0" }
        val compactSql =
            "SELECT id, number_fa, title, couplets_count_fa, preview_verse FROM ghazals WHERE $compactClauses ORDER BY id ASC"
        val fallbackHits = ArrayList<GhazalSummary>(32)
        db.rawQuery(compactSql, compactTokens.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) {
                fallbackHits.add(
                    GhazalSummary(
                        id = cursor.getInt(0),
                        numberFa = cursor.getString(1),
                        title = cursor.getString(2),
                        coupletsCountFa = cursor.getString(3),
                        previewVerse = cursor.getString(4)
                    )
                )
            }
        }
        return fallbackHits
    }

    private fun decodeCouplets(blob: String): List<Couplet> {
        if (blob.isEmpty()) return emptyList()
        val result = ArrayList<Couplet>(10)
        var start = 0
        val len = blob.length
        while (start <= len) {
            val recEnd = blob.indexOf('\u001E', start).let { if (it < 0) len else it }
            val sep = blob.indexOf('\u001F', start)
            if (sep in start until recEnd) {
                result.add(
                    Couplet(
                        m1 = blob.substring(start, sep),
                        m2 = blob.substring(sep + 1, recEnd)
                    )
                )
            } else if (recEnd > start) {
                result.add(Couplet(m1 = blob.substring(start, recEnd), m2 = ""))
            }
            if (recEnd >= len) break
            start = recEnd + 1
        }
        return result
    }

    private fun pickRandomId(total: Int, drawnIdsInSession: Set<Int>): Int {
        if (drawnIdsInSession.isEmpty() || drawnIdsInSession.size >= total) {
            return secureRandom.nextInt(total) + 1
        }
        if (drawnIdsInSession.size * 2 < total) {
            repeat(8) {
                val candidate = secureRandom.nextInt(total) + 1
                if (candidate !in drawnIdsInSession) {
                    return candidate
                }
            }
        }
        val pool = IntArray(total - drawnIdsInSession.size)
        var idx = 0
        for (id in 1..total) {
            if (id !in drawnIdsInSession) {
                pool[idx++] = id
            }
        }
        return if (idx == 0) {
            secureRandom.nextInt(total) + 1
        } else {
            pool[secureRandom.nextInt(idx)]
        }
    }

    private fun filterGhazalsInMemory(
        all: List<Ghazal>,
        normalized: String,
        compactQuery: String
    ): List<Ghazal> {
        val tokens = if (normalized.indexOf(' ') >= 0) {
            normalized.split(' ').filter { it.isNotEmpty() }
        } else {
            listOf(normalized)
        }
        val matches = ArrayList<Ghazal>(64)
        for (i in all.indices) {
            val g = all[i]
            val haystack = g.searchIndexText
            var ok = true
            for (tIdx in tokens.indices) {
                val token = tokens[tIdx]
                val hit = if (isAsciiDigits(token)) {
                    containsWordToken(haystack, token)
                } else {
                    haystack.contains(token)
                }
                if (!hit) {
                    ok = false
                    break
                }
            }
            if (ok) matches.add(g)
        }
        if (matches.isNotEmpty() || compactQuery.isEmpty()) return matches

        val compactTokens = tokens.mapNotNull { PersianNumerals.normalizeCompact(it).takeIf { c -> c.isNotEmpty() } }
        for (i in all.indices) {
            val compactHaystack = PersianNumerals.normalizeCompact(all[i].searchIndexText)
            if (compactTokens.all { compactHaystack.contains(it) }) {
                matches.add(all[i])
            }
        }
        return matches
    }

    private fun containsWordToken(haystack: String, token: String): Boolean {
        var idx = haystack.indexOf(token)
        while (idx >= 0) {
            val startOk = idx == 0 || haystack[idx - 1] == ' '
            val endPos = idx + token.length
            val endOk = endPos == haystack.length || haystack[endPos] == ' '
            if (startOk && endOk) return true
            idx = haystack.indexOf(token, idx + 1)
        }
        return false
    }

    private fun isAsciiDigits(s: String): Boolean {
        if (s.isEmpty()) return false
        for (i in 0 until s.length) {
            if (s[i] !in '0'..'9') return false
        }
        return true
    }

    private fun loadFromAssets(): List<Ghazal> {
        val result = ArrayList<Ghazal>(EXPECTED_GHAZAL_COUNT)
        val searchBuilder = StringBuilder(1024)

        appContext.assets.open("data/hafez.json").use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8).buffered(IO_BUFFER_BYTES)).use { reader ->
                reader.beginArray()
                var index = 0
                while (reader.hasNext()) {
                    result.add(readGhazal(reader, index, searchBuilder))
                    index++
                }
                reader.endArray()
            }
        }
        return result
    }

    private fun readGhazal(
        reader: JsonReader,
        index: Int,
        searchBuilder: StringBuilder
    ): Ghazal {
        var id = index + 1
        var numberFa: String? = null
        var title: String? = null
        var firstLine = ""
        var tafsir = ""
        var couplets: List<Couplet> = emptyList()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = if (reader.peek() == JsonToken.NULL) {
                    reader.nextNull()
                    index + 1
                } else {
                    reader.nextInt()
                }
                "numberFa" -> numberFa = nextStringOrNull(reader)
                "title" -> title = nextStringOrNull(reader)
                "firstLine" -> firstLine = nextStringOrNull(reader).orEmpty()
                "tafsir" -> tafsir = nextStringOrNull(reader).orEmpty()
                "couplets" -> couplets = readCouplets(reader)
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        val resolvedNumberFa = numberFa ?: PersianNumerals.toPersian(id)
        val resolvedTitle = title ?: "غزل شمارهٔ $resolvedNumberFa"

        searchBuilder.setLength(0)
        searchBuilder.append(id).append(' ')
        PersianNumerals.appendNormalized(searchBuilder, resolvedTitle)
        searchBuilder.append(' ')
        for (i in couplets.indices) {
            val couplet = couplets[i]
            PersianNumerals.appendNormalized(searchBuilder, couplet.m1)
            searchBuilder.append(' ')
            PersianNumerals.appendNormalized(searchBuilder, couplet.m2)
            searchBuilder.append(' ')
        }
        PersianNumerals.appendNormalized(searchBuilder, tafsir)

        return Ghazal(
            id = id,
            numberFa = resolvedNumberFa,
            title = resolvedTitle,
            firstLine = firstLine,
            couplets = couplets,
            tafsir = tafsir,
            searchIndexText = searchBuilder.toString().trim()
        )
    }

    private fun readCouplets(reader: JsonReader): List<Couplet> {
        val couplets = ArrayList<Couplet>(12)
        reader.beginArray()
        while (reader.hasNext()) {
            var m1 = ""
            var m2 = ""
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "m1" -> m1 = nextStringOrNull(reader).orEmpty()
                    "m2" -> m2 = nextStringOrNull(reader).orEmpty()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            couplets.add(Couplet(m1 = m1, m2 = m2))
        }
        reader.endArray()
        return couplets
    }

    private fun nextStringOrNull(reader: JsonReader): String? {
        return if (reader.peek() == JsonToken.NULL) {
            reader.nextNull()
            null
        } else {
            reader.nextString()
        }
    }

    fun drawCryptographicRandomGhazal(
        allGhazals: List<Ghazal>,
        drawnIdsInSession: Set<Int>
    ): Ghazal {
        require(allGhazals.isNotEmpty()) { "Ghazal dataset cannot be empty" }
        val total = allGhazals.size
        if (drawnIdsInSession.isEmpty() || drawnIdsInSession.size >= total) {
            return allGhazals[secureRandom.nextInt(total)]
        }

        if (drawnIdsInSession.size * 2 < total) {
            repeat(8) {
                val candidate = allGhazals[secureRandom.nextInt(total)]
                if (candidate.id !in drawnIdsInSession) {
                    return candidate
                }
            }
        }

        val pool = ArrayList<Ghazal>(total - drawnIdsInSession.size)
        for (i in allGhazals.indices) {
            val ghazal = allGhazals[i]
            if (ghazal.id !in drawnIdsInSession) {
                pool.add(ghazal)
            }
        }
        return if (pool.isEmpty()) {
            allGhazals[secureRandom.nextInt(total)]
        } else {
            pool[secureRandom.nextInt(pool.size)]
        }
    }
}
