package com.example.dammap.ui.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.dammap.R
import com.example.dammap.network.RetrofitClient
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

class MapFragment : Fragment(R.layout.fragment_map) {

    private lateinit var map: MapView
    private lateinit var myLocationButton: FloatingActionButton

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private var myLocationOverlay: MyLocationNewOverlay? = null

    private val clientId = "gKZ07GQ3QiyB9QS0qWf4EjEsiDhAeRB2"
    private val clientSecret = "O1ygGLbmskRGTQDY"

    private val foodLocations = mutableListOf<Pair<String, GeoPoint>>()
    private val buildingMarkers = mutableListOf<Marker>()
    private var selectedPlaceName: String? = null

    interface FavoritesDrawerHost {
        fun refreshFavoritesDrawer()
    }

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
            val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineGranted || coarseGranted) {
                enableMyLocation()
            } else {
                Snackbar.make(
                    requireView(),
                    "Location permission denied",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        selectedPlaceName = arguments?.getString("selected_place_name")

        Configuration.getInstance().userAgentValue = requireContext().packageName

        map = view.findViewById(R.id.map)
        myLocationButton = view.findViewById(R.id.myLocationButton)

        map.setMultiTouchControls(true)

        val osuCenter = GeoPoint(44.5637, -123.2794)
        map.controller.setZoom(18.0)
        map.controller.setCenter(osuCenter)

        myLocationButton.setOnClickListener {
            if (hasLocationPermission()) {
                centerOnCurrentLocation()
            } else {
                requestLocationPermission()
            }
        }

        if (hasLocationPermission()) {
            enableMyLocation()
        } else {
            requestLocationPermission()
        }

        loadLocations()
    }

    override fun onResume() {
        super.onResume()
        map.onResume()

        if (::map.isInitialized) {
            if (hasLocationPermission()) {
                enableMyLocation()
            }
            loadLocations()
        }
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }

    override fun onDestroyView() {
        myLocationOverlay?.disableMyLocation()
        super.onDestroyView()
    }

    private fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineGranted || coarseGranted
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun enableMyLocation() {
        if (myLocationOverlay == null) {
            val provider = GpsMyLocationProvider(requireContext())
            myLocationOverlay = MyLocationNewOverlay(provider, map).apply {
                enableMyLocation()
            }
            map.overlays.add(myLocationOverlay)
        } else {
            myLocationOverlay?.enableMyLocation()
            if (!map.overlays.contains(myLocationOverlay)) {
                map.overlays.add(myLocationOverlay)
            }
        }

        map.invalidate()
    }

    private fun centerOnCurrentLocation() {
        val myLocation = myLocationOverlay?.myLocation
        if (myLocation != null) {
            val point = GeoPoint(myLocation.latitude, myLocation.longitude)
            map.controller.animateTo(point)
            map.controller.setZoom(18.5)
            map.invalidate()
        } else {
            Snackbar.make(
                requireView(),
                "Current location not available yet",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadLocations() {
        lifecycleScope.launch {
            try {
                val currentUserId = getCurrentUserId()
                Log.d("MAP_USER", "Loading map for user: $currentUserId")

                val tokenResponse = RetrofitClient.oauthApi.getToken(
                    clientId = clientId,
                    clientSecret = clientSecret
                )

                val token = tokenResponse.access_token

                loadFoodLocations(token)

                val response = RetrofitClient.osuApi.getLocations(
                    token = "Bearer $token",
                    campus = "corvallis",
                    type = "building",
                    pageSize = 200
                )

                if (response.isSuccessful) {
                    val locations = response.body()?.data ?: emptyList()
                    val favorites = loadFavoritesForCurrentUser()

                    buildingMarkers.forEach { map.overlays.remove(it) }
                    buildingMarkers.clear()

                    var selectedMarker: Marker? = null

                    for (location in locations) {
                        val lat = location.attributes.latitude
                        val lon = location.attributes.longitude
                        val name = location.attributes.name

                        if (lat != null && lon != null) {
                            val point = GeoPoint(lat, lon)

                            val marker = Marker(map).apply {
                                position = point
                                title = name
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            }

                            updateMarkerIcon(marker, favorites.contains(name))

                            marker.setOnMarkerClickListener { clickedMarker, _ ->
                                clickedMarker.showInfoWindow()

                                val nearest = findNearestFood(point)
                                val currentlyFavorited = isFavoriteForCurrentUser(name)
                                val actionText = if (currentlyFavorited) "Unfavorite" else "Favorite"

                                Snackbar.make(
                                    map,
                                    "Nearest food: ${nearest.first} (%.2f miles)".format(nearest.second),
                                    Snackbar.LENGTH_LONG
                                ).setAction(actionText) {
                                    val nowFavorited = toggleFavoriteForCurrentUser(name)
                                    updateMarkerIcon(clickedMarker as Marker, nowFavorited)
                                    map.invalidate()

                                    val message = if (nowFavorited) {
                                        "$name added to favorites ⭐"
                                    } else {
                                        "$name removed from favorites"
                                    }

                                    Snackbar.make(map, message, Snackbar.LENGTH_SHORT).show()
                                    (activity as? FavoritesDrawerHost)?.refreshFavoritesDrawer()
                                }.show()

                                true
                            }

                            if (name == selectedPlaceName) {
                                selectedMarker = marker
                            }

                            map.overlays.add(marker)
                            buildingMarkers.add(marker)
                        }
                    }

                    myLocationOverlay?.let {
                        if (!map.overlays.contains(it)) {
                            map.overlays.add(it)
                        }
                    }

                    selectedMarker?.let { marker ->
                        map.controller.setZoom(19.0)
                        map.controller.setCenter(marker.position)
                        marker.showInfoWindow()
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

    private suspend fun loadFoodLocations(token: String) {
        val response = RetrofitClient.osuApi.getLocations(
            token = "Bearer $token",
            campus = "corvallis",
            type = "dining",
            pageSize = 200
        )

        if (response.isSuccessful) {
            val locations = response.body()?.data ?: emptyList()
            foodLocations.clear()

            for (location in locations) {
                val lat = location.attributes.latitude
                val lon = location.attributes.longitude
                val name = location.attributes.name

                if (lat != null && lon != null) {
                    foodLocations.add(Pair(name, GeoPoint(lat, lon)))
                }
            }
        }
    }

    private fun findNearestFood(point: GeoPoint): Pair<String, Double> {
        if (foodLocations.isEmpty()) {
            return Pair("No dining location found", 0.0)
        }

        var nearestName = ""
        var nearestDistance = Double.MAX_VALUE

        for ((name, foodPoint) in foodLocations) {
            val distance = point.distanceToAsDouble(foodPoint)
            if (distance < nearestDistance) {
                nearestDistance = distance
                nearestName = name
            }
        }

        val miles = nearestDistance / 1609.34
        return Pair(nearestName, miles)
    }

    private fun updateMarkerIcon(marker: Marker, isFavorited: Boolean) {
        val icon: Drawable? = if (isFavorited) {
            ContextCompat.getDrawable(requireContext(), R.drawable.ic_star)
        } else {
            ContextCompat.getDrawable(requireContext(), R.drawable.ic_building_marker)
        }
        marker.icon = icon
    }

    private fun getCurrentUserId(): String {
        return auth.currentUser?.uid ?: "guest"
    }

    private fun getFavoritesKeyForCurrentUser(): String {
        return "places_${getCurrentUserId()}"
    }

    private fun toggleFavoriteForCurrentUser(name: String): Boolean {
        val prefs = requireContext().getSharedPreferences("dammap_favorites", Context.MODE_PRIVATE)
        val favoritesKey = getFavoritesKeyForCurrentUser()
        val favorites = prefs.getStringSet(favoritesKey, emptySet())?.toMutableSet()
            ?: mutableSetOf()

        val nowFavorited = if (favorites.contains(name)) {
            favorites.remove(name)
            false
        } else {
            favorites.add(name)
            true
        }

        prefs.edit().putStringSet(favoritesKey, favorites).apply()
        return nowFavorited
    }

    private fun isFavoriteForCurrentUser(name: String): Boolean {
        return loadFavoritesForCurrentUser().contains(name)
    }

    private fun loadFavoritesForCurrentUser(): Set<String> {
        val prefs = requireContext().getSharedPreferences("dammap_favorites", Context.MODE_PRIVATE)
        val favoritesKey = getFavoritesKeyForCurrentUser()
        return prefs.getStringSet(favoritesKey, emptySet()) ?: emptySet()
    }
}