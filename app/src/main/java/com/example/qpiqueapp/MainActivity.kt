package com.example.qpiqueapp

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.example.qpiqueapp.databinding.ActivityMainBinding
import com.example.qpiqueapp.request.ApiClient
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var mAppBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.configurarBaseUrl(this)

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.appBarMain.toolbar)
        // Inicializamos el NavController
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_content_main) as? NavHostFragment
            ?: return
        val navController = navHostFragment.navController

        // Recuperamos el rol desde SharedPreferences
        val rol = ApiClient.leerRol(this)
        val esAdmin = rol.contains("Administrador", ignoreCase = true)
        val sinRol = rol.equals("SIN_ROL", ignoreCase = true) || rol.equals("Sin rol", ignoreCase = true)

        // El menú puede vivir en el Drawer (>=600dp) o en el contenido fijo (>=1240dp).
        val navigationView: NavigationView? = findViewById(R.id.nav_view)
        val drawerLayout: DrawerLayout? = findViewById(R.id.drawer_layout)

        val configuracion = AppBarConfiguration.Builder(
            R.id.nav_transform, R.id.nav_reflow, R.id.nav_slideshow,
            R.id.nav_settings, R.id.perfilFragment, R.id.usuariosFragment2
        )
        if (drawerLayout != null) configuracion.setOpenableLayout(drawerLayout)
        mAppBarConfiguration = configuracion.build()

        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration)

        // Ocultamos las opciones de administrador en cualquier variante del menú.
        listOf(
            navigationView?.menu,
            binding.appBarMain.contentMain.bottomNavView?.menu
        ).forEach { menu ->
            if (!esAdmin && menu != null) {
                menu.findItem(R.id.nav_settings)?.isVisible = false
                menu.findItem(R.id.usuariosFragment2)?.isVisible = false
            }
        }

        navigationView?.let { NavigationUI.setupWithNavController(it, navController) }
        binding.appBarMain.contentMain.bottomNavView?.let {
            NavigationUI.setupWithNavController(it, navController)
        }

        // La navegación inferior solo se muestra en las pantallas principales.
        val pantallasPrincipales = setOf(
            R.id.nav_transform, R.id.nav_reflow, R.id.nav_slideshow,
            R.id.nav_settings, R.id.usuariosFragment2, R.id.perfilFragment
        )

        // Listener para bloquear navegación directa a fragmentos prohibidos
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.appBarMain.contentMain.bottomNavView?.visibility =
                if (destination.id in pantallasPrincipales) View.VISIBLE else View.GONE

            if (sinRol) {
                if (destination.id != R.id.sinRolFragment) {
                    navController.navigate(
                        R.id.sinRolFragment,
                        null,
                        NavOptions.Builder().setPopUpTo(destination.id, true).build()
                    )
                }
                return@addOnDestinationChangedListener
            }
            if (!esAdmin) {
                val destId = destination.id
                if (destId == R.id.nav_settings || destId == R.id.usuariosFragment2) {
                    Toast.makeText(this, R.string.sin_permisos, Toast.LENGTH_SHORT).show()
                    navController.navigate(R.id.nav_transform)
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val result = super.onCreateOptionsMenu(menu)
        val navView = findViewById<NavigationView>(R.id.nav_view)
        if (navView == null) {
            menuInflater.inflate(R.menu.overflow, menu)
        }
        return result
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val navController: NavController =
            Navigation.findNavController(this, R.id.nav_host_fragment_content_main)
        when (item.itemId) {
            R.id.nav_settings -> navController.navigate(R.id.nav_settings)
            R.id.menu_usuario -> navController.navigate(R.id.perfilFragment)
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController: NavController =
            Navigation.findNavController(this, R.id.nav_host_fragment_content_main)
        return NavigationUI.navigateUp(navController, mAppBarConfiguration) ||
            super.onSupportNavigateUp()
    }
}
