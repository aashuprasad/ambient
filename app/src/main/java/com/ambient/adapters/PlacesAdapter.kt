package com.ambient.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ambient.R
import com.ambient.data.Place

class PlacesAdapter(private val places: List<Place>) :
    RecyclerView.Adapter<PlacesAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.placeName)
        val rating: TextView = view.findViewById(R.id.placeRating)
        val tag: TextView = view.findViewById(R.id.placeTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_place, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = places.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val place = places[position]

        val rating = place.rating ?: 0.0
        val reviews = place.userRatingsTotal ?: 0

        holder.name.text = place.name
        holder.rating.text = "⭐ $rating ($reviews reviews)"

        // 🔥 Smart Tag Logic
        holder.tag.text = when {
            rating >= 4.5 && reviews < 150 -> "🔥 Underrated Gem"
            reviews < 100 -> "😌 Quiet Spot"
            else -> "⭐ Worth Visiting"
        }
    }
}