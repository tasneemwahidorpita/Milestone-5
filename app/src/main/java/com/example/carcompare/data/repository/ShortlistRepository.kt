package com.example.carcompare.data.repository

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CarShortlist(
    val id: String,
    val name: String,
    val focus: String,
    val tag: String,
    val carIds: List<Int>,
    val updatedAt: Long
)

/** Local, per-account storage for named car shortlists. */
object ShortlistRepository {
    private const val PREFS = "car_compare_prefs"
    private fun key(userId: String) = "shortlists_$userId"

    fun load(context: Context, userId: String): List<CarShortlist> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key(userId), "[]")
        val array = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        return (0 until array.length()).mapNotNull { index ->
            runCatching {
                val item = array.getJSONObject(index)
                val ids = item.optJSONArray("carIds") ?: JSONArray()
                CarShortlist(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    focus = item.optString("focus"),
                    tag = item.optString("tag"),
                    carIds = (0 until ids.length()).mapNotNull { ids.optInt(it, -1).takeIf { id -> id > 0 } },
                    updatedAt = item.optLong("updatedAt")
                )
            }.getOrNull()
        }
    }

    fun save(context: Context, userId: String, items: List<CarShortlist>) {
        val array = JSONArray()
        items.forEach { shortlist ->
            array.put(JSONObject().apply {
                put("id", shortlist.id)
                put("name", shortlist.name)
                put("focus", shortlist.focus)
                put("tag", shortlist.tag)
                put("carIds", JSONArray(shortlist.carIds))
                put("updatedAt", shortlist.updatedAt)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key(userId), array.toString()).apply()
    }

    fun newId() = UUID.randomUUID().toString()
}
