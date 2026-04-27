package com.ambient.network

import com.ambient.data.PlacesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApi {

    @GET("maps/api/place/nearbysearch/json")
    suspend fun getNearbyPlaces(
        @Query("location") location: String,
        @Query("radius") radius: Int = 2000,
        @Query("type") type: String = "cafe",
        @Query("key") apiKey: String
    ): PlacesResponse
}