package com.ambient.data

import com.google.gson.annotations.SerializedName

data class PlacesResponse(
    @SerializedName("results") val results: List<Place>
)

data class Place(
    @SerializedName("name") val name: String,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("user_ratings_total") val userRatingsTotal: Int?,
    @SerializedName("geometry") val geometry: Geometry,
    @SerializedName("types") val types: List<String>?
)

data class Geometry(
    @SerializedName("location") val location: LocationData
)

data class LocationData(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lng") val lng: Double
)
