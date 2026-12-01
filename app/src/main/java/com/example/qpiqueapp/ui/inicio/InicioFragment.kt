package com.example.qpiqueapp.ui.inicio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.MainActivity
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentInicioBinding
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.venta.Ventas
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InicioFragment : Fragment() {

    private var _binding: FragmentInicioBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: InicioViewModel
    private var primeraCarga = true
    private var contenidoVisible = false

    private val localeAr = Locale.forLanguageTag("es-AR")
    private val formatoEntero = NumberFormat.getIntegerInstance(localeAr)
    private val formatoMoneda = NumberFormat.getCurrencyInstance(localeAr)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[InicioViewModel::class.java]
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvInicioFecha.text = fechaDeHoy()
        configurarAcciones()
        observarViewModel()
        vm.cargar()
    }

    override fun onResume() {
        super.onResume()
        // Refresca el resumen al volver de reponer inventario o de otra pantalla.
        if (primeraCarga) {
            primeraCarga = false
        } else {
            vm.cargar(forzar = true)
        }
    }

    private fun configurarAcciones() {
        binding.btnNuevaVenta.setOnClickListener { navegar(R.id.action_nav_inicio_to_escanearCodigoFragment) }
        binding.btnIngresarStock.setOnClickListener { navegar(R.id.reponerInventarioFragment) }
        binding.tvVerTodosStock.setOnClickListener { navegar(R.id.reponerInventarioFragment) }
        binding.btnReintentar.setOnClickListener { vm.cargar(forzar = true) }
    }

    private fun observarViewModel() {
        vm.cargando.observe(viewLifecycleOwner) { cargando ->
            val activo = cargando == true
            binding.progressInicio.visibility = if (activo) View.VISIBLE else View.GONE
            if (!activo) contenidoVisible = true

            // En la primera carga ocultamos el contenido; en refrescos lo mantenemos visible.
            binding.contenidoInicio.visibility =
                if (activo && !contenidoVisible) View.GONE else View.VISIBLE
        }

        vm.error.observe(viewLifecycleOwner) { mensaje ->
            val hayError = !mensaje.isNullOrEmpty()
            binding.tvInicioError.text = mensaje
            binding.tvInicioError.visibility = if (hayError) View.VISIBLE else View.GONE
            binding.btnReintentar.visibility = if (hayError) View.VISIBLE else View.GONE
        }

        vm.ventasHoy.observe(viewLifecycleOwner) { ventas ->
            renderizarVentas(ventas.orEmpty())
        }

        vm.stockBajo.observe(viewLifecycleOwner) { productos ->
            renderizarStock(productos.orEmpty())
        }

        vm.alertasStock.observe(viewLifecycleOwner) { cantidad ->
            val total = cantidad ?: 0
            binding.tvStockCount.text = String.format(localeAr, "%d", total)
            binding.tvStockCount.visibility = if (total > 0) View.VISIBLE else View.GONE
            (activity as? MainActivity)?.actualizarAlertasStock(total)
        }
    }

    private fun renderizarVentas(ventas: List<Ventas>) {
        val operaciones = ventas.size
        val total = ventas.sumOf { it.total }
        val articulos = ventas.sumOf { venta ->
            venta.detalleVentas.sumOf { it.cantidad }
        }
        val ticketPromedio = if (operaciones > 0) total / operaciones else 0.0

        binding.tvVentasTotal.text = dinero(total)
        binding.tvOperaciones.text = if (operaciones == 0) {
            getString(R.string.inicio_sin_operaciones)
        } else {
            resources.getQuantityString(
                R.plurals.inicio_operaciones,
                operaciones,
                operaciones
            )
        }
        binding.tvArticulosTotal.text = getString(R.string.inicio_unidades, articulos)
        binding.tvTicketPromedio.text =
            getString(R.string.inicio_ticket_promedio, dinero(ticketPromedio))

        val ultimas = ventas
            .sortedByDescending { it.fecha.orEmpty() }
            .take(5)
        renderizarUltimasVentas(ultimas)
    }

    private fun renderizarUltimasVentas(ventas: List<Ventas>) {
        binding.llUltimasVentas.removeAllViews()

        val sinVentas = ventas.isEmpty()
        binding.cardUltimasVentas.visibility = if (sinVentas) View.GONE else View.VISIBLE
        binding.tvSinVentas.visibility = if (sinVentas) View.VISIBLE else View.GONE
        if (sinVentas) return

        ventas.forEachIndexed { index, venta ->
            val item = layoutInflater.inflate(
                R.layout.item_inicio_venta,
                binding.llUltimasVentas,
                false
            )

            val articulos = venta.detalleVentas.sumOf { it.cantidad }
            val detalleArticulos = resources.getQuantityString(
                R.plurals.inicio_articulos_venta,
                articulos,
                articulos
            )

            item.findViewById<TextView>(R.id.tvVentaTitulo).text =
                getString(R.string.inicio_venta_titulo, venta.id, detalleArticulos)

            val cliente = venta.clienteNombre
                ?.takeIf { it.isNotBlank() }
                ?: getString(R.string.inicio_cliente_mostrador)
            item.findViewById<TextView>(R.id.tvVentaDetalle).text =
                getString(R.string.inicio_venta_detalle, horaDeVenta(venta.fecha), cliente)

            item.findViewById<TextView>(R.id.tvVentaTotal).text =
                formatoMoneda.format(venta.total)

            item.findViewById<View>(R.id.divisorVenta).visibility =
                if (index == ventas.lastIndex) View.GONE else View.VISIBLE

            item.findViewById<View>(R.id.filaVenta).setOnClickListener {
                navegar(R.id.nav_reflow)
            }

            binding.llUltimasVentas.addView(item)
        }
    }

    private fun renderizarStock(productos: List<Productos>) {
        binding.llStockItems.removeAllViews()

        val sinStockBajo = productos.isEmpty()
        binding.llSinStock.visibility = if (sinStockBajo) View.VISIBLE else View.GONE
        if (sinStockBajo) return

        productos.forEach { producto ->
            val item = layoutInflater.inflate(
                R.layout.item_inicio_stock,
                binding.llStockItems,
                false
            )

            item.findViewById<TextView>(R.id.tvStockCodigo).text =
                getString(R.string.inicio_producto_id, producto.id)
            item.findViewById<TextView>(R.id.tvStockNombre).text =
                producto.nombre.orEmpty()

            val badge = item.findViewById<TextView>(R.id.tvStockBadge)
            if (producto.stock <= 0) {
                badge.text = getString(R.string.inicio_sin_stock_badge)
                badge.setBackgroundResource(R.drawable.bg_badge_error)
                badge.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.on_error_container)
                )
            } else {
                badge.text = getString(R.string.inicio_quedan, producto.stock)
                badge.setBackgroundResource(R.drawable.bg_badge_warning)
                badge.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.on_warning_container)
                )
            }

            item.findViewById<MaterialButton>(R.id.btnReponer).setOnClickListener {
                val args = bundleOf("productoId" to producto.id)
                navegar(R.id.reponerInventarioFragment, args)
            }

            binding.llStockItems.addView(item)
        }
    }

    private fun navegar(destino: Int, args: Bundle? = null) {
        if (!isAdded) return
        NavHostFragment.findNavController(this).navigate(destino, args)
    }

    private fun dinero(valor: Double): String =
        getString(R.string.inicio_moneda, formatoEntero.format(valor))

    private fun fechaDeHoy(): String {
        val formato = SimpleDateFormat("EEE d MMM", localeAr)
        return formato.format(Date()).replaceFirstChar { it.uppercase(localeAr) }
    }

    private fun horaDeVenta(fecha: String?): String {
        if (fecha.isNullOrBlank()) return "--:--"

        val formatos = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss"
        )

        for (patron in formatos) {
            try {
                val parsed = SimpleDateFormat(patron, Locale.getDefault()).parse(fecha)
                if (parsed != null) {
                    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(parsed)
                }
            } catch (_: Exception) {
                // Probamos con el siguiente formato.
            }
        }
        return "--:--"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
