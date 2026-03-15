package com.example.dammap.ui.map

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.dammap.R
import com.example.dammap.network.RetrofitClient
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MapFragment : Fragment(R.layout.fragment_map) {

    private lateinit var map: MapView

    private val clientId = "gKZ07GQ3QiyB9QS0qWf4EjEsiDhAeRB2"
    private val clientSecret = "O1ygGLbmskRGTQDY"

    // store food locations
    private val foodLocations = mutableListOf<Pair<String, GeoPoint>>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Configuration.getInstance().userAgentValue = requireContext().packageName

        map = view.findViewById(R.id.map)
        map.setMultiTouchControls(true)

        val mapController = map.controller
        val osuCenter = GeoPoint(44.5637, -123.2794)

        mapController.setZoom(18.0)
        mapController.setCenter(osuCenter)

        loadLocations()
    }

    private fun loadLocations() {

        lifecycleScope.launch {

            try {

                Log.d("OSU_API", "Requesting OAuth token")

                val tokenResponse = RetrofitClient.oauthApi.getToken(
                    clientId = clientId,
                    clientSecret = clientSecret
                )

                val token = tokenResponse.access_token

                Log.d("OSU_API", "Token received")

                // load dining locations first
                loadFoodLocations(token)

                Log.d("OSU_API", "Requesting building locations")

                val response = RetrofitClient.osuApi.getLocations(
                    token = "Bearer $token",
                    campus = "corvallis",
                    type = "building",
                    pageSize = 200
                )

                Log.d("OSU_API", "Response received. Success = ${response.isSuccessful}")

                if (response.isSuccessful) {

                    val locations = response.body()?.data ?: emptyList()

                    Log.d("OSU_API", "Buildings loaded: ${locations.size}")

                    val favorites = loadFavorites()

                    for (location in locations) {

                        val lat = location.attributes.latitude
                        val lon = location.attributes.longitude
                        val name = location.attributes.name

                        Log.d("OSU_API", "Building: $name lat=$lat lon=$lon")

                        if (lat != null && lon != null) {

                            val point = GeoPoint(lat, lon)

                            val marker = Marker(map)
                            marker.position = point
                            marker.title = name
                            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                            // ⭐ show star icon if favorited
                            if (favorites.contains(name)) {
                                marker.icon = resources.getDrawable(R.drawable.ic_star, null)
                            }

                            marker.setOnMarkerClickListener { m, _ ->

                                m.showInfoWindow()

                                val nearest = findNearestFood(point)

                                Snackbar.make(
                                    map,
                                    "Nearest food: ${nearest.first} (%.2f miles)".format(nearest.second),
                                    Snackbar.LENGTH_LONG
                                )
                                    .setAction("Favorite") {

                                        saveFavorite(name)

                                        m.icon = resources.getDrawable(R.drawable.ic_star, null)

                                        Snackbar.make(
                                            map,
                                            "$name added to favorites ⭐",
                                            Snackbar.LENGTH_SHORT
                                        ).show()
                                    }
                                    .show()

                                true
                            }

                            map.overlays.add(marker)
                        }
                    }

                    map.invalidate()

                } else {

                    Log.e("OSU_API", "API request failed: ${response.code()}")

                }

            } catch (e: Exception) {

                Log.e("OSU_API", "Exception occurred", e)

            }
        }
    }

    // load dining locations
    private suspend fun loadFoodLocations(token: String) {

        val response = RetrofitClient.osuApi.getLocations(
            token = "Bearer $token",
            campus = "corvallis",
            type = "dining",
            pageSize = 200
        )

        if (response.isSuccessful) {

            val locations = response.body()?.data ?: emptyList()

            for (location in locations) {

                val lat = location.attributes.latitude
                val lon = location.attributes.longitude
                val name = location.attributes.name

                if (lat != null && lon != null) {
                    foodLocations.add(Pair(name, GeoPoint(lat, lon)))
                }
            }

            Log.d("OSU_API", "Food locations loaded: ${foodLocations.size}")
        }
    }

    // compute nearest food
    private fun findNearestFood(point: GeoPoint): Pair<String, Double> {

        var nearestName = ""
        var nearestDistance = Double.MAX_VALUE

        for (food in foodLocations) {

            val distance = point.distanceToAsDouble(food.second)

            if (distance < nearestDistance) {
                nearestDistance = distance
                nearestName = food.first
            }
        }

        val miles = nearestDistance / 1609.34

        return Pair(nearestName, miles)
    }

    //  save favorite using SharedPreferences
    private fun saveFavorite(name: String) {

        val prefs = requireContext().getSharedPreferences("dammap_favorites", Context.MODE_PRIVATE)

        val favorites = prefs.getStringSet("places", mutableSetOf()) ?: mutableSetOf()

        val updated = favorites.toMutableSet()
        updated.add(name)

        prefs.edit().putStringSet("places", updated).apply()
    }

    //  load favorites using star
    private fun loadFavorites(): Set<String> {

        val prefs = requireContext().getSharedPreferences("dammap_favorites", Context.MODE_PRIVATE)

        return prefs.getStringSet("places", emptySet()) ?: emptySet()
    }
}