package com.iu.spritfinder.favorites

import android.content.Context

/**
 * Speichert nur, WELCHE Tankstelle Favorit ist (ID/Name) und den zuletzt bekannten
 * Preis fuer den Preis-Alarm. Das ist bewusst KEINE lokale Tankstellen-Datenbank -
 * alle Tankstellendaten selbst kommen immer live von der API.
 */
class FavoriteManager(context: Context) {

    private val prefs = context.getSharedPreferences("spritfinder_prefs", Context.MODE_PRIVATE)

    fun setFavorite(id: String, name: String) {
        prefs.edit()
            .putString(KEY_FAVORITE_ID, id)
            .putString(KEY_FAVORITE_NAME, name)
            .remove(KEY_LAST_PRICE) // Preis-Historie zuruecksetzen bei neuem Favoriten
            .apply()
    }

    fun clearFavorite() {
        prefs.edit()
            .remove(KEY_FAVORITE_ID)
            .remove(KEY_FAVORITE_NAME)
            .remove(KEY_LAST_PRICE)
            .apply()
    }

    fun getFavoriteId(): String? = prefs.getString(KEY_FAVORITE_ID, null)

    fun getFavoriteName(): String? = prefs.getString(KEY_FAVORITE_NAME, null)

    fun isFavorite(id: String): Boolean = getFavoriteId() == id

    fun getLastKnownPrice(): Double? {
        val value = prefs.getFloat(KEY_LAST_PRICE, -1f)
        return if (value < 0) null else value.toDouble()
    }

    fun setLastKnownPrice(price: Double) {
        prefs.edit().putFloat(KEY_LAST_PRICE, price.toFloat()).apply()
    }

    companion object {
        private const val KEY_FAVORITE_ID = "favorite_id"
        private const val KEY_FAVORITE_NAME = "favorite_name"
        private const val KEY_LAST_PRICE = "favorite_last_price"
    }
}
