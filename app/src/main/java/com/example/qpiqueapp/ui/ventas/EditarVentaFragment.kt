package com.example.qpiqueapp.ui.ventas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentEditarVentaBinding
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.modelo.venta.DetalleVenta
import com.example.qpiqueapp.modelo.venta.MetodoPago
import com.example.qpiqueapp.modelo.venta.Ventas
import java.util.ArrayList
import java.util.Locale

class EditarVentaFragment : Fragment() {

    private var _binding: FragmentEditarVentaBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: EditarVentaViewModel

    private var ventaId = 0
    private val detalles = ArrayList<DetalleVenta>()
    private lateinit var adapter: EditarVentaAdapter
    private var metodoPagoSeleccionado = MetodoPago.EFECTIVO

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarVentaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ViewModel compartido
        viewModel = ViewModelProvider(requireActivity())[EditarVentaViewModel::class.java]

        // Recycler
        adapter = EditarVentaAdapter(
            detalles,
            object : EditarVentaAdapter.OnDetalleChangeListener {
                override fun onCantidadChange() {
                    recalcularTotal()
                }

                override fun onEliminar(detalle: DetalleVenta) {
                    viewModel.eliminarDetalle(detalle)
                }
            }
        )

        binding.recyclerDetalles.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerDetalles.adapter = adapter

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

        observarViewModel()

        val args = arguments
        if (args == null) {
            Toast.makeText(requireContext(), "Error al cargar datos", Toast.LENGTH_LONG).show()
            NavHostFragment.findNavController(this).popBackStack()
            return
        }

        // Cargar venta existente
        if (args.containsKey("ventas")) {
            val venta = args.getSerializable("ventas") as? Ventas

            if (venta != null) {
                ventaId = venta.id

                viewModel.setVentaId(ventaId)

                metodoPagoSeleccionado = MetodoPago.normalizar(venta.metodoPago)
                seleccionarMetodoPago(metodoPagoSeleccionado)

                venta.detalleVentas?.forEach { d ->
                    d.cantidadOriginal = d.cantidad
                }

                venta.detalleVentas?.let { viewModel.setDetalles(it) }
            }
        }

        // Volver del selector
        if (args.containsKey("productos")) {
            @Suppress("UNCHECKED_CAST")
            val productos = args.getSerializable("productos") as? ArrayList<Productos>

            if (productos != null) {
                viewModel.agregarProductos(productos)
            }
        }

        // Acciones
        binding.btnAgregarProducto.setOnClickListener {
            NavHostFragment.findNavController(this)
                .navigate(R.id.action_editarVentaFragment_to_seleccionarVPFragment)
        }

        binding.btnGuardarVenta.setOnClickListener {
            if (detalles.isEmpty()) {
                Toast.makeText(requireContext(), R.string.error_carrito_vacio, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.editarVenta(viewModel.getVentaId(), metodoPagoSeleccionado)
            viewModel.limpiar()
            NavHostFragment.findNavController(this).popBackStack(R.id.nav_reflow, false)
        }
    }

    // Observers
    private fun observarViewModel() {
        viewModel.detalles.observe(viewLifecycleOwner) { lista ->
            detalles.clear()
            detalles.addAll(lista)
            adapter.actualizarLista(lista)
            recalcularTotal()
        }

        viewModel.ventaActualizada.observe(viewLifecycleOwner) { venta ->
            if (venta != null) {
                NavHostFragment.findNavController(this)
                    .popBackStack(R.id.editarVentaFragment, false)
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnGuardarVenta.isEnabled = !loading
        }
    }

    private fun recalcularTotal() {
        var total = 0.0
        for (d in detalles) {
            total += d.cantidad * d.precioUnitario
        }
        binding.txtTotal.text =
            getString(R.string.total) + ": \$ " + String.format(Locale.US, "%.2f", total)
    }

    private fun seleccionarMetodoPago(metodoPago: String) {
        val idBoton = when (MetodoPago.normalizar(metodoPago)) {
            MetodoPago.MERCADO_PAGO -> R.id.btnPagoMercadoPago
            MetodoPago.TARJETA -> R.id.btnPagoTarjeta
            else -> R.id.btnPagoEfectivo
        }
        binding.toggleMetodoPago.check(idBoton)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
