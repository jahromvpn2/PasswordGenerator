package ir.tavilramz.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/** One archived password with an optional custom name. */
data class ArchiveEntry(
    val id: Long,
    val name: String,
    val password: String,
    val createdAt: Long
)

/**
 * Local persistence: the app-lock PIN (stored as a SHA-256 hash)
 * and the password archive (JSON list, unlimited entries).
 * Everything stays on the device.
 */
object Storage {

    private const val PREFS = "tavilramz_prefs"
    private const val KEY_PIN = "pin_hash"
    private const val KEY_ARCHIVE = "archive"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun sha256(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    // ---------------- PIN ----------------

    fun hasPin(ctx: Context): Boolean = prefs(ctx).getString(KEY_PIN, null) != null

    fun checkPin(ctx: Context, pin: String): Boolean =
        prefs(ctx).getString(KEY_PIN, null) == sha256(pin)

    fun savePin(ctx: Context, pin: String) {
        prefs(ctx).edit().putString(KEY_PIN, sha256(pin)).apply()
    }

    fun clearPin(ctx: Context) {
        prefs(ctx).edit().remove(KEY_PIN).apply()
    }

    // ---------------- Archive ----------------

    fun loadArchive(ctx: Context): List<ArchiveEntry> {
        val raw = prefs(ctx).getString(KEY_ARCHIVE, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                ArchiveEntry(
                    id = o.getLong("id"),
                    name = o.optString("name"),
                    password = o.getString("password"),
                    createdAt = o.getLong("createdAt")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveArchive(ctx: Context, list: List<ArchiveEntry>) {
        val arr = JSONArray()
        for (e in list) {
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("name", e.name)
                    .put("password", e.password)
                    .put("createdAt", e.createdAt)
            )
        }
        prefs(ctx).edit().putString(KEY_ARCHIVE, arr.toString()).apply()
    }

    /** Strictly increasing id, so two entries never collide. */
    private fun newId(list: List<ArchiveEntry>): Long {
        var id = System.currentTimeMillis()
        val maxId = list.maxOfOrNull { it.id } ?: 0L
        if (id <= maxId) id = maxId + 1
        return id
    }

    /**
     * Adds an entry at the top. Explicitly named saves always create a new
     * entry (unlimited archive); unnamed copies only refresh an existing
     * identical entry instead of piling up duplicates.
     */
    fun addEntry(ctx: Context, password: String, name: String = ""): List<ArchiveEntry> {
        val list = loadArchive(ctx).toMutableList()
        val now = System.currentTimeMillis()
        val existing = if (name.isEmpty()) {
            list.firstOrNull { it.password == password && it.name.isEmpty() }
        } else {
            null
        }
        val entry = if (existing != null) {
            list.remove(existing)
            existing.copy(createdAt = now)
        } else {
            ArchiveEntry(id = newId(list), name = name, password = password, createdAt = now)
        }
        list.add(0, entry)
        saveArchive(ctx, list)
        return list
    }

    fun renameEntry(ctx: Context, id: Long, name: String): List<ArchiveEntry> {
        val list = loadArchive(ctx).map { if (it.id == id) it.copy(name = name) else it }
        saveArchive(ctx, list)
        return list
    }

    fun removeEntry(ctx: Context, id: Long): List<ArchiveEntry> {
        val list = loadArchive(ctx).filter { it.id != id }
        saveArchive(ctx, list)
        return list
    }

    fun clearArchive(ctx: Context): List<ArchiveEntry> {
        prefs(ctx).edit().remove(KEY_ARCHIVE).apply()
        return emptyList()
    }
}
