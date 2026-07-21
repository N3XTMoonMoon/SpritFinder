package com.iu.spritfinder.network

import com.iu.spritfinder.model.StationDetailResponse
import com.iu.spritfinder.model.StationListResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Schnittstelle zur Tankerkoenig API (https://creativecommons.tankerkoenig.de/)
 * Es wird ausschliesslich live von der API gelesen, keine lokale Datenhaltung.
 */
interface TankerkoenigApi {

    @GET("json/list.php")
    suspend fun getStationsNearby(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("rad") radiusKm: Double = 5.0,
        @Query("sort") sort: String = "dist",
        @Query("type") type: String = "all",
        @Query("apikey") apiKey: String
    ): StationListResponse

    @GET("json/detail.php")
    suspend fun getStationDetail(
        @Query("id") id: String,
        @Query("apikey") apiKey: String
    ): StationDetailResponse
}
