package com.ambient.repository

import com.ambient.data.Place
import com.ambient.network.RetrofitInstance

class PlacesRepository {

    suspend fun fetchPlaces(lat: Double, lng: Double): List<Place> {
        val response = RetrofitInstance.api.getNearbyPlaces(
            location = "$lat,$lng",
            apiKey = "AIzaSyDtR91lV-fqwQmS60x6QphxlrGra6tRoxQ"
        )
        return response.results
    }
}