package com.iu.spritfinder.repository

import com.iu.spritfinder.BuildConfig
import com.iu.spritfinder.model.Station
import com.iu.spritfinder.model.StationDetailDto
import com.iu.spritfinder.model.toStation
import com.iu.spritfinder.network.RetrofitInstance

/**
 * Holt Daten ausschliesslich live von der Tankerkoenig API.
 * Es gibt bewusst KEINE lokale Datenbank / kein Caching der Tankstellen.
 */
class StationRepository {

    private val api = RetrofitInstance.api
    private val apiKey = BuildConfig.TANKERKOENIG_API_KEY

    suspend fun getNearbyStations(lat: Double, lng: Double, radiusKm: Double = 5.0): List<Station> {
        val response = api.getStationsNearby(lat = lat, lng = lng, radiusKm = radiusKm, apiKey = apiKey)
        if (!response.ok) return emptyList()
        return response.stations?.map { it.toStation() } ?: emptyList()
    }

    suspend fun getStationDetail(id: String): StationDetailDto? {
        val response = api.getStationDetail(id = id, apiKey = apiKey)
        if (!response.ok) return null
        return response.station
    }
}
