package com.example.qpiqueapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.example.qpiqueapp.databinding.ActivityMainBinding
import com.example.qpiqueapp.request.ApiClient
import com.example.qpiqueapp.ui.productos.CarritoViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    private var esAdmin = false
    private var alertasStock = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.configurarBaseUrl(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_content_main) as? NavHostFragment
            ?: return
        navController = navHostFragment.navController

        // Recuperamos el rol desde SharedPreferences
        val rol = ApiClient.leerRol(this)
        esAdmin = rol.contains("Administrador", ignoreCase = true)
        val sinRol = rol.equals("SIN_ROL", ignoreCase = true) || rol.equals("Sin rol", ignoreCase = true)

        // El menú lateral puede vivir en el Drawer (>=600dp) o en el contenido fijo (>=1240dp).
        val navigationView: NavigationView? = findViewById(R.id.nav_view)

        configurarHeader()
        configurarCarrito()

        // Ocultamos las opciones de administrador en cualquier variante del menú.
        listOf(
            navigationView?.menu,
            binding.appBarMain.contentMain.bottomNavView?.menu
        ).forEach { menu ->
            if (!esAdmin && menu != null) {
                menu.findItem(R.id.nav_settings)?.isVisible = false
                menu.findItem(R.id.usuariosFragment2)?.isVisible = false
                menu.findItem(R.id.nav_gestion)?.isVisible = false
            }
        }

        navigationView?.let { NavigationUI.setupWithNavController(it, navController) }
        binding.appBarMain.contentMain.bottomNavView?.let { bottomNav ->
            NavigationUI.setupWithNavController(bottomNav, navController)
            bottomNav.setOnItemSelectedListener { item ->
                if (item.itemId == R.id.nav_gestion) {
                    mostrarMenuGestion()
                    false
                } else {
                    NavigationUI.onNavDestinationSelected(item, navController)
                }
            }
        }

        // La navegación inferior solo se muestra en las pantallas principales.
        val pantallasPrincipales = setOf(
            R.id.nav_inicio, R.id.nav_transform, R.id.nav_reflow,
            R.id.nav_slideshow, R.id.perfilFragment
        )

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
                    irAInicio()
                }
            }
        }
    }

    private fun configurarHeader() {
        val header = binding.appBarMain.appHeader
        header.tvHeaderTurno.text = subtituloHeader()

        header.btnHeaderNotificaciones.setOnClickListener {
            if (alertasStock > 0) {
                navegarDestino(R.id.reponerInventarioFragment)
            } else {
                irAInicio()
                Toast.makeText(this, R.string.inicio_sin_alertas, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurarCarrito() {
        val carritoVM = ViewModelProvider(this)[CarritoViewModel::class.java]
        val header = binding.appBarMain.appHeader

        header.btnHeaderCarrito.setOnClickListener {
            navegarDestino(R.id.carritoFragment)
        }

        carritoVM.carrito.observe(this) {
            val cantidad = carritoVM.getCantidadItems()
            header.tvHeaderCarritoBadge.visibility =
                if (cantidad > 0) View.VISIBLE else View.GONE
            header.tvHeaderCarritoBadge.text =
                if (cantidad > 99) "99+" else cantidad.toString()
        }
    }

    private fun subtituloHeader(): String {
        val area = getString(
            if (esAdmin) R.string.header_area_admin else R.string.header_area_mostrador
        )
        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val turno = getString(
            if (hora < 14) R.string.header_turno_manana else R.string.header_turno_tarde
        )
        return "$area · $turno"
    }

    private fun mostrarMenuGestion() {
        val opciones = arrayOf(
            getString(R.string.menu_settings),
            getString(R.string.menu_usuarios)
        )

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.menu_gestion)
            .setItems(opciones) { _, posicion ->
                val destino = if (posicion == 0) {
                    R.id.nav_settings
                } else {
                    R.id.usuariosFragment2
                }
                navegarDestino(destino)
            }
            .show()
    }

    private fun navegarDestino(destino: Int) {
        navController.navigate(
            destino,
            null,
            NavOptions.Builder()
                .setLaunchSingleTop(true)
                .build()
        )
    }

    private fun irAInicio() {
        if (navController.currentDestination?.id == R.id.nav_inicio) return
        navController.navigate(
            R.id.nav_inicio,
            null,
            NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setPopUpTo(R.id.nav_inicio, false)
                .build()
        )
    }

    /** El inicio informa cuántos productos tienen stock bajo para el punto del header. */
    fun actualizarAlertasStock(cantidad: Int) {
        alertasStock = cantidad
        binding.appBarMain.appHeader.dotNotificaciones.visibility =
            if (cantidad > 0) View.VISIBLE else View.GONE
    }
}
