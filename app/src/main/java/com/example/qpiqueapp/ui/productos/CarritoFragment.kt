package com.example.qpiqueapp.ui.productos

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
import com.example.qpiqueapp.databinding.FragmentCarritoBinding
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.ui.ventas.CrearVentaViewModel
import com.example.qpiqueapp.ui.ventas.VentasViewModel

class CarritoFragment : Fragment() {

    private var _binding: FragmentCarritoBinding? = null
    private val binding get() = _binding!!

    private lateinit var carritoVM: CarritoViewModel
    private lateinit var ventasVM: VentasViewModel
    private lateinit var crearVentaVM: CrearVentaViewModel

    private lateinit var adapter: CarritoAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCarritoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        carritoVM = ViewModelProvider(requireActivity())[CarritoViewModel::class.java]
        ventasVM = ViewModelProvider(requireActivity())[VentasViewModel::class.java]
        crearVentaVM = ViewModelProvider(requireActivity())[CrearVentaViewModel::class.java]

        adapter = CarritoAdapter(
            emptyList<Productos>(),
            object : CarritoAdapter.OnEliminarClick {
                override fun onEliminar(producto: Productos) {
                    carritoVM.quitarProducto(producto)
                }

                override fun onCantidadCambiada() {
                    carritoVM.actualizarCantidad()
                }
            }
        )

        binding.rvCarrito.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCarrito.adapter = adapter

        // Carrito
        carritoVM.carrito.observe(viewLifecycleOwner) { lista ->
            adapter.setLista(lista)
            binding.layoutVacio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }

        // Total
        carritoVM.total.observe(viewLifecycleOwner) { total ->
            binding.tvTotal.text = getString(R.string.formato_importe, total)
        }

        // Mensajes
        carritoVM.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                carritoVM.mensajeConsumido()
            }
        }

        // Cliente seleccionado
        ventasVM.clienteSeleccionado.observe(viewLifecycleOwner) { cliente ->
            if (cliente != null) {
                binding.cardCliente.visibility = View.VISIBLE
                binding.tvClienteNombre.text = getString(
                    R.string.formato_nombre_completo,
                    cliente.nombre,
                    cliente.apellido
                )
                binding.tvClienteEmail.text = cliente.email
                binding.btnSeleccionarCliente.text = getString(R.string.cambiar_cliente)
            } else {
                binding.cardCliente.visibility = View.GONE
                binding.btnSeleccionarCliente.text = getString(R.string.seleccionar_cliente)
            }
        }

        // Venta creada
        crearVentaVM.ventaCreada.observe(viewLifecycleOwner) { creada ->
            if (creada == true) {
                carritoVM.limpiarCarrito()
                NavHostFragment.findNavController(this).popBackStack()
                crearVentaVM.resetVentaCreada()
            }
        }

        // Botones
        binding.btnSeleccionarCliente.setOnClickListener {
            val args = Bundle()
            args.putBoolean("modoSeleccion", true)
            NavHostFragment.findNavController(this)
                .navigate(R.id.action_carritoFragment_to_nav_slideshow, args)
        }

        binding.btnQuitarCliente.setOnClickListener {
            ventasVM.deseleccionarCliente()
            Toast.makeText(
                requireContext(),
                R.string.cliente_deseleccionado,
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnConfirmarCompra.setOnClickListener {
            if (carritoVM.getCantidadItems() == 0) return@setOnClickListener

            if (ventasVM.clienteSeleccionado.value == null) {
                Toast.makeText(
                    requireContext(),
                    R.string.error_seleccionar_cliente,
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            NavHostFragment.findNavController(this)
                .navigate(R.id.action_carritoFragment_to_crearVentaFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
