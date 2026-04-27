package com.ambient.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ambient.data.Place
import com.ambient.repository.PlacesRepository
import com.ambient.utils.LocationHelper
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val locationHelper = LocationHelper(application)

    private val _location = MutableLiveData<Location?>()
    val location: LiveData<Location?> = _location

    private val repository = PlacesRepository()

    private val _places = MutableLiveData<List<Place>>()
    private val selectedCategories = MutableLiveData<Set<String>>(setOf("INDOOR", "OUTDOOR"))

    val places: LiveData<List<Place>> = _places

    val filteredPlaces: LiveData<List<Place>> = androidx.lifecycle.MediatorLiveData<List<Place>>().apply {
        addSource(_places) { places ->
            value = filterByCategories(places, selectedCategories.value ?: emptySet())
        }
        addSource(selectedCategories) { categories ->
            value = filterByCategories(_places.value ?: emptyList(), categories)
        }
    }

    fun toggleCategory(category: String, isChecked: Boolean) {
        val current = selectedCategories.value?.toMutableSet() ?: mutableSetOf()
        if (isChecked) current.add(category) else current.remove(category)
        selectedCategories.value = current
    }

    private fun filterByCategories(places: List<Place>, categories: Set<String>): List<Place> {
        if (categories.isEmpty()) return emptyList()
        return places.filter { categories.contains(getPlaceCategory(it)) }
    }

    fun fetchLocation() {
        locationHelper.getCurrentLocation {
            _location.postValue(it)
        }
    }

    fun fetchPlaces(lat: Double, lng: Double) {
        viewModelScope.launch {
            try {
                val result = repository.fetchPlaces(lat, lng)
                val gems = filterHiddenGems(result)
                _places.postValue(gems)
            } catch (e: Exception) {
                e.printStackTrace()
                _places.postValue(emptyList())
            }
        }
    }

    private fun filterHiddenGems(places: List<Place>): List<Place> {
        return places.filter { place ->
            val rating = place.rating ?: 0.0
            val reviews = place.userRatingsTotal ?: 0
            val isGood = rating >= 3.5 && reviews >= 20

            val isNotHousing = place.types?.none {
                it.contains("lodging") || it.contains("real_estate") || it.contains("chs")
            } ?: true

            isGood && isNotHousing
        }
    }

    private fun getPlaceCategory(place: Place): String {
        val types = place.types ?: emptyList()
        return when {
            types.any { it.contains("park") || it.contains("tourist_attraction") || it.contains("natural_feature") } -> "OUTDOOR"
            else -> "INDOOR"
        }
    }
}