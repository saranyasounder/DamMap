package com.example.dammap.ui.map

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.dammap.R
import com.example.dammap.network.RetrofitClient
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MapFragment : Fragment(R.layout.fragment_map) {

    private lateinit var map: MapView

    private val clientId = "gKZ07GQ3QiyB9QS0qWf4EjEsiDhAeRB2"
    private val clientSecret = "O1ygGLbmskRGTQDY"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Configuration.getInstance().userAgentValue = requireContext().packageName

        map = view.findViewById(R.id.map)
        map.setMultiTouchControls(true)

        val mapController = map.controller
        val osuCenter = GeoPoint(44.5637, -123.2794)

        mapController.setZoom(18.0)
        mapController.setCenter(osuCenter)

        // Optional debug marker so we know markers work
        val testMarker = Marker(map)
        testMarker.position = osuCenter
        testMarker.title = "OSU Center Debug Marker"
        map.overlays.add(testMarker)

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

                Log.d("OSU_API", "Requesting locations from OSU API (v2)")

                val response = RetrofitClient.osuApi.getLocations(
                    token = "Bearer $token",
                    campus = "corvallis",
                    type = "building",
                    pageSize = 200
                )

                Log.d("OSU_API", "Response received. Success = ${response.isSuccessful}")

                if (response.isSuccessful) {

                    val locations = response.body()?.data ?: emptyList()

                    Log.d("OSU_API", "Locations loaded: ${locations.size}")

                    for (location in locations) {

                        val lat = location.attributes.latitude
                        val lon = location.attributes.longitude
                        val name = location.attributes.name

                        // Debug line to verify coordinates
                        Log.d("OSU_API", "Building: $name lat=$lat lon=$lon")

                        if (lat != null && lon != null) {

                            val point = GeoPoint(lat, lon)

                            val marker = Marker(map)
                            marker.position = point
                            marker.title = name
                            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                            marker.setOnMarkerClickListener { m, _ ->
                                Toast.makeText(
                                    requireContext(),
                                    m.title,
                                    Toast.LENGTH_SHORT
                                ).show()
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
}
