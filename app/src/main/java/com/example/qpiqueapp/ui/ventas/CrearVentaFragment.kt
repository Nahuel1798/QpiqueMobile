package com.example.qpiqueapp.ui.ventas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentCrearVentaBinding
import com.example.qpiqueapp.modelo.venta.MetodoPago
import com.example.qpiqueapp.ui.productos.CarritoAdapter
import com.example.qpiqueapp.ui.productos.CarritoViewModel
import java.util.ArrayList

class CrearVentaFragment : Fragment() {

    private var _binding: FragmentCrearVentaBinding? = null
    private val binding get() = _binding!!
    private lateinit var carritoViewModel: CarritoViewModel
    private lateinit var crearVentaViewModel: CrearVentaViewModel
    private lateinit var ventasViewModel: VentasViewModel
    private lateinit var adapter: CarritoAdapter
    private var metodoPagoSeleccionado = MetodoPago.EFECTIVO

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCrearVentaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        carritoViewModel = ViewModelProvider(requireActivity())[CarritoViewModel::class.java]
        crearVentaViewModel = ViewModelProvider(requireActivity())[CrearVentaViewModel::class.java]
        ventasViewModel = ViewModelProvider(requireActivity())[VentasViewModel::class.java]

        // Adapter solo lectura para la vista previa de productos
        adapter = CarritoAdapter(ArrayList(), null)
        binding.rvProductosVenta.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProductosVenta.adapter = adapter

        // Observa carrito
        carritoViewModel.carrito.observe(viewLifecycleOwner) { lista ->
            adapter.setLista(ArrayList(lista.orEmpty()))
            val esVacio = lista.isNullOrEmpty()
            binding.tvCarritoVacio.visibility = if (esVacio) View.VISIBLE else View.GONE
            binding.rvProductosVenta.visibility = if (esVacio) View.GONE else View.VISIBLE

            val totalItems = carritoViewModel.getCantidadItems()
            binding.tvCantidadItems.text = getString(R.string.formato_items_total, totalItems)
        }

        // Observa total
        carritoViewModel.total.observe(viewLifecycleOwner) { total ->
            binding.tvTotal.text = getString(R.string.formato_importe, total)
        }

        // Observa cliente seleccionado
        ventasViewModel.clienteSeleccionado.observe(viewLifecycleOwner) { cliente ->
            if (cliente != null) {
                binding.tvClienteNombre.text = getString(
                    R.string.formato_nombre_completo,
                    cliente.nombre,
                    cliente.apellido
                )
                binding.tvClienteEmail.text = cliente.email
                binding.actCliente.setText("${cliente.nombre} ${cliente.apellido}")
                crearVentaViewModel.setCliente(cliente)
            } else {
                binding.tvClienteNombre.text = getString(R.string.sin_cliente_seleccionado)
                binding.tvClienteEmail.text = getString(R.string.sin_cliente_sub)
                binding.actCliente.setText("")
            }
        }

        // Selector de método de pago
        binding.toggleMetodoPago.check(R.id.btnPagoEfectivo)
        binding.toggleMetodoPago.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            metodoPagoSeleccionado = when (checkedId) {
                R.id.btnPagoMercadoPago -> MetodoPago.MERCADO_PAGO
                R.id.btnPagoTarjeta -> MetodoPago.TARJETA
                else -> MetodoPago.EFECTIVO
            }
        }

        // Botón confirmar venta
        binding.btnCrearVenta.setOnClickListener {
            val carrito = carritoViewModel.carrito.value
            if (carrito.isNullOrEmpty()) {
                Toast.makeText(requireContext(), R.string.error_carrito_vacio, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (ventasViewModel.clienteSeleccionado.value == null) {
                Toast.makeText(requireContext(), R.string.error_seleccionar_cliente, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            crearVentaViewModel.crearVenta(carrito, metodoPagoSeleccionado)
        }

        crearVentaViewModel.cargando.observe(viewLifecycleOwner) { guardando ->
            binding.btnCrearVenta.isEnabled = !guardando
            binding.btnCrearVenta.alpha = if (guardando) 0.6f else 1f
            binding.btnCrearVenta.text = if (guardando) {
                getString(R.string.procesando_venta)
            } else {
                getString(R.string.confirmar_venta)
            }
            binding.progressCrearVenta.visibility = if (guardando) View.VISIBLE else View.GONE
        }

        // Observa estado de creación de venta
        crearVentaViewModel.ventaCreada.observe(viewLifecycleOwner) { creada ->
            if (creada == true) {
                Toast.makeText(requireContext(), R.string.venta_creada, Toast.LENGTH_SHORT).show()

                carritoViewModel.limpiarCarrito()
                ventasViewModel.deseleccionarCliente()

                NavHostFragment.findNavController(this)
                    .navigate(
                        R.id.nav_reflow,
                        null,
                        NavOptions.Builder()
                            .setPopUpTo(R.id.mobile_navigation, true)
                            .build()
                    )

                crearVentaViewModel.resetVentaCreada()
            }
        }

        crearVentaViewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
