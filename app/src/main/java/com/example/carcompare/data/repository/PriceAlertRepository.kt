package com.example.carcompare.data.repository

import android.content.Context
import com.example.carcompare.data.model.ShowroomDeal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** Device-local demo persistence for price overrides, user subscriptions and in-app alerts. */
object PriceAlertRepository {
    private const val PREFS = "price_drop_alerts"
    private const val SUBSCRIPTIONS = "subscriptions_"
    private const val EVENTS = "events_"
    private const val OVERRIDE = "price_"
    private var appContext: Context? = null
    private val _revision = MutableStateFlow(0)
    val revision = _revision.asStateFlow()

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    /** Migrate the single-user ID used by the older offline sign-in fallback to its stable ID. */
    fun migrateSingleLegacyUser(stableUserId: String) {
        val store = prefs() ?: return
        val currentKey = SUBSCRIPTIONS + stableUserId
        if (store.contains(currentKey)) return
        val legacyKeys = store.all.keys.filter {
            it.startsWith(SUBSCRIPTIONS) && it.removePrefix(SUBSCRIPTIONS).startsWith("usr_db_")
        }
        if (legacyKeys.size != 1) return

        val oldUserId = legacyKeys.single().removePrefix(SUBSCRIPTIONS)
        val oldSubscriptions = store.getStringSet(legacyKeys.single(), mutableSetOf<String>()).orEmpty()
        val oldEvents = store.getString(EVENTS + oldUserId, "[]") ?: "[]"
        appContext?.getSharedPreferences("car_compare_prefs", Context.MODE_PRIVATE)?.let { wishlistPrefs ->
            val legacyWishlistKey = "wishlist_$oldUserId"
            wishlistPrefs.getString(legacyWishlistKey, null)?.let { savedCars ->
                wishlistPrefs.edit()
                    .putString("wishlist_$stableUserId", savedCars)
                    .remove(legacyWishlistKey)
                    .apply()
            }
        }
        store.edit()
            .putStringSet(currentKey, oldSubscriptions.toMutableSet())
            .putString(EVENTS + stableUserId, oldEvents)
            .remove(legacyKeys.single())
            .remove(EVENTS + oldUserId)
            .apply()
        _revision.value++
    }

    fun currentPrice(deal: ShowroomDeal): Long? {
        val baseline = deal.priceBdt ?: return null
        return prefs()?.getLong(OVERRIDE + deal.url.hashCode(), baseline) ?: baseline
    }

    fun lowestPrice(carId: Int, fallback: Double): Double =
        ShowroomDealRepository.forCar(carId).mapNotNull { currentPrice(it) }.minOrNull()?.toDouble() ?: fallback

    fun isSubscribed(userId: String, carId: Int): Boolean =
        carId in prefs()?.getStringSet(SUBSCRIPTIONS + userId, mutableSetOf<String>()).orEmpty().mapNotNull { it.toIntOrNull() }

    fun toggleSubscription(userId: String, carId: Int): Boolean {
        val store = prefs() ?: return false
        val ids = store.getStringSet(SUBSCRIPTIONS + userId, mutableSetOf<String>()).orEmpty().toMutableSet()
        val enabled = if (ids.remove(carId.toString())) false else { ids.add(carId.toString()); true }
        store.edit().putStringSet(SUBSCRIPTIONS + userId, ids).apply()
        _revision.value++
        return enabled
    }

    /** Returns the number of subscribed users who received an in-app price-drop event. */
    fun dropPrice(deal: ShowroomDeal, newPrice: Long): Int {
        val store = prefs() ?: return 0
        val oldPrice = currentPrice(deal) ?: return 0
        if (newPrice <= 0 || newPrice >= oldPrice) return 0
        store.edit().putLong(OVERRIDE + deal.url.hashCode(), newPrice).apply()
        var notified = 0
        store.all.keys.filter { it.startsWith(SUBSCRIPTIONS) }.forEach { key ->
            val userId = key.removePrefix(SUBSCRIPTIONS)
            val ids = store.getStringSet(key, mutableSetOf<String>()).orEmpty()
            if (deal.carId.toString() in ids) {
                val eventsKey = EVENTS + userId
                val events = readEvents(store.getString(eventsKey, "[]"))
                events.put(JSONObject().apply {
                    put("carId", deal.carId)
                    put("title", deal.title)
                    put("showroom", deal.showroom)
                    put("oldPrice", oldPrice)
                    put("newPrice", newPrice)
                    put("time", System.currentTimeMillis())
                    put("read", false)
                    put("url", deal.url)
                })
                store.edit().putString(eventsKey, events.toString()).apply()
                notified++
            }
        }
        _revision.value++
        return notified
    }

    fun events(userId: String): List<PriceDropEvent> {
        val store = prefs() ?: return emptyList()
        val array = readEvents(store.getString(EVENTS + userId, "[]"))
        return (0 until array.length()).mapNotNull { index ->
            runCatching { array.getJSONObject(index).toPriceDropEvent() }.getOrNull()
        }.sortedByDescending { it.timeMillis }
    }

    fun unreadCount(userId: String): Int = events(userId).count { !it.read }

    fun markRead(userId: String) {
        val store = prefs() ?: return
        val array = readEvents(store.getString(EVENTS + userId, "[]"))
        for (index in 0 until array.length()) array.optJSONObject(index)?.put("read", true)
        store.edit().putString(EVENTS + userId, array.toString()).apply()
        _revision.value++
    }

    fun restoreAllPrices(): Int {
        val store = prefs() ?: return 0
        val editor = store.edit()
        var restored = 0
        store.all.keys.filter { it.startsWith(OVERRIDE) }.forEach { key -> editor.remove(key); restored++ }
        // Restoring the original prices invalidates the drop notifications generated by those overrides.
        store.all.keys.filter { it.startsWith(EVENTS) }.forEach { key -> editor.remove(key) }
        editor.apply()
        _revision.value++
        return restored
    }

    private fun prefs() = appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun readEvents(json: String?): JSONArray = runCatching { JSONArray(json ?: "[]") }.getOrElse { JSONArray() }

    private fun JSONObject.toPriceDropEvent() = PriceDropEvent(
        carId = getInt("carId"),
        title = getString("title"),
        showroom = getString("showroom"),
        oldPriceBdt = getLong("oldPrice"),
        newPriceBdt = getLong("newPrice"),
        timeMillis = getLong("time"),
        read = optBoolean("read", false),
        url = optString("url")
    )
}

data class PriceDropEvent(
    val carId: Int,
    val title: String,
    val showroom: String,
    val oldPriceBdt: Long,
    val newPriceBdt: Long,
    val timeMillis: Long,
    val read: Boolean,
    val url: String
)
