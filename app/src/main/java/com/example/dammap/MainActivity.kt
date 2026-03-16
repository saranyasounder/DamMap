package com.example.dammap

import android.os.Bundle
import android.view.Menu
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.dammap.ui.login.LoginFragment
import com.example.dammap.ui.map.MapFragment
import com.example.dammap.ui.welcome.WelcomeFragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import com.google.firebase.FirebaseApp

class MainActivity : AppCompatActivity(), MapFragment.FavoritesDrawerHost {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toolbar: MaterialToolbar

    companion object {
        private const val FAVORITES_GROUP_ID = 200
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)
        setContentView(R.layout.activity_main)

        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        toolbar = findViewById(R.id.topBar)

        toolbar.setNavigationOnClickListener {
            if (drawerLayout.getDrawerLockMode(GravityCompat.START) == DrawerLayout.LOCK_MODE_UNLOCKED) {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        setupDrawer()

        if (savedInstanceState == null) {
            val prefs = getSharedPreferences("dammap_auth", MODE_PRIVATE)
            val loggedIn = prefs.getBoolean("logged_in", false)

            if (loggedIn) {
                showWelcomeScreen()
            } else {
                showLoginScreen()
            }
        }
    }

    private fun setupDrawer() {
        navigationView.setNavigationItemSelectedListener { item ->
            when {
                item.itemId == R.id.nav_map -> {
                    showMapScreen()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                item.itemId == R.id.nav_logout -> {
                    logout()
                    true
                }

                item.groupId == FAVORITES_GROUP_ID -> {
                    val placeName = item.title.toString()

                    val fragment = MapFragment().apply {
                        arguments = Bundle().apply {
                            putString("selected_place_name", placeName)
                        }
                    }

                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .commit()

                    toolbar.visibility = View.VISIBLE
                    navigationView.visibility = View.VISIBLE
                    drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)

                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                else -> false
            }
        }
    }

    fun showLoginScreen() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, LoginFragment())
            .commit()

        toolbar.visibility = View.GONE
        navigationView.visibility = View.GONE
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)

        navigationView.menu.clear()
        navigationView.inflateMenu(R.menu.drawer_menu)
    }

    fun showWelcomeScreen() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, WelcomeFragment())
            .commit()

        toolbar.visibility = View.GONE
        navigationView.visibility = View.GONE
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)

        navigationView.menu.clear()
        navigationView.inflateMenu(R.menu.drawer_menu)
    }

    fun showMapScreen() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, MapFragment())
            .commit()

        toolbar.visibility = View.VISIBLE
        navigationView.visibility = View.VISIBLE
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED)

        refreshFavoritesDrawer()
    }

    override fun refreshFavoritesDrawer() {
        val menu = navigationView.menu

        menu.clear()
        navigationView.inflateMenu(R.menu.drawer_menu)

        val favorites = loadFavoritesForCurrentUser()

        if (favorites.isNotEmpty()) {
            val subMenu = menu.addSubMenu("Favorite Locations")

            favorites.sorted().forEachIndexed { index, placeName ->
                subMenu.add(FAVORITES_GROUP_ID, Menu.NONE, index, placeName)
                    .setIcon(R.drawable.ic_star)
            }
        }
    }

    private fun getCurrentUserId(): String? {
        val prefs = getSharedPreferences("dammap_auth", MODE_PRIVATE)
        return prefs.getString("current_user_id", null)
    }

    private fun loadFavoritesForCurrentUser(): Set<String> {
        val userId = getCurrentUserId() ?: return emptySet()
        val prefs = getSharedPreferences("dammap_favorites", MODE_PRIVATE)
        return prefs.getStringSet("places_$userId", emptySet()) ?: emptySet()
    }

    private fun logout() {
        val authPrefs = getSharedPreferences("dammap_auth", MODE_PRIVATE)
        authPrefs.edit().clear().apply()

        drawerLayout.closeDrawers()

        navigationView.menu.clear()
        navigationView.inflateMenu(R.menu.drawer_menu)

        showLoginScreen()
    }
}