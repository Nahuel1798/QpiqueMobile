package com.example.qpiqueapp.ui.clientes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentClientesBinding
import com.example.qpiqueapp.modelo.clientes.Clientes
import com.example.qpiqueapp.ui.ventas.VentasViewModel
import java.util.ArrayList

class ClientesFragment : Fragment() {

    private var _binding: FragmentClientesBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: ClientesViewModel
    private lateinit var adapter: ClientesAdapter
    private lateinit var ventasViewModel: VentasViewModel
    private var modoSeleccion = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClientesBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[ClientesViewModel::class.java]
        ventasViewModel = ViewModelProvider(requireActivity())[VentasViewModel::class.java]

        if (arguments != null) {
            modoSeleccion = arguments?.getBoolean("modoSeleccion", false) ?: false
        }

        configurarUI()
        observarViewModel()

        vm.cargarInicial()

        return binding.root
    }

    private fun configurarUI() {
        binding.listaClientes.layoutManager = LinearLayoutManager(requireContext())

        binding.layoutModoSeleccion.visibility = if (modoSeleccion) View.VISIBLE else View.GONE

        adapter = ClientesAdapter(
            ArrayList(),
            requireContext(),
            object : ClientesAdapter.OnItemClickListener {
                override fun onEditar(cliente: Clientes) {
                    if (modoSeleccion) {
                        Toast.makeText(
                            requireContext(),
                            "Primero debe seleccionar un cliente",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    val bundle = Bundle()
                    bundle.putSerializable("cliente", cliente)

                    NavHostFragment.findNavController(this@ClientesFragment)
                        .navigate(
                            R.id.action_nav_slideshow_to_editarClienteFragment,
                            bundle
                        )
                }

                override fun onEliminar(cliente: Clientes) {
                    if (modoSeleccion) {
                        Toast.makeText(
                            requireContext(),
                            "Primero debe seleccionar un cliente",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    val bundle = Bundle()
                    bundle.putSerializable("cliente", cliente)

                    NavHostFragment.findNavController(this@ClientesFragment)
                        .navigate(
                            R.id.action_nav_slideshow_to_borrarClienteFragment,
                            bundle
                        )
                }
            },
            { clienteSeleccionado ->
                ventasViewModel.setClienteSeleccionado(clienteSeleccionado)

                val nombreCompleto = listOfNotNull(
                    clienteSeleccionado.nombre?.trim(),
                    clienteSeleccionado.apellido?.trim()
                ).filter { it.isNotEmpty() }.joinToString(" ")

                Toast.makeText(
                    requireContext(),
                    "$nombreCompleto seleccionado",
                    Toast.LENGTH_SHORT
                ).show()

                NavHostFragment.findNavController(this@ClientesFragment).navigateUp()
            },
            modoSeleccion
        )
        binding.listaClientes.adapter = adapter

        binding.fabNuevoCliente.setOnClickListener {
            NavHostFragment.findNavController(this)
                .navigate(R.id.action_nav_slideshow_to_crearClienteFragment)
        }

        binding.listaClientes.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0 && binding.fabNuevoCliente.isExtended) {
                    binding.fabNuevoCliente.shrink()
                } else if (dy < 0 && !binding.fabNuevoCliente.isExtended) {
                    binding.fabNuevoCliente.extend()
                }

                if (!recyclerView.canScrollVertically(1)) {
                    vm.cargarMas()
                }
            }
        })

        binding.searchViewClientes.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                vm.buscar(query)
                binding.searchViewClientes.clearFocus()
                binding.listaClientes.scrollToPosition(0)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    vm.buscar(null)
                    binding.listaClientes.scrollToPosition(0)
                }
                return true
            }
        })
    }

    private fun observarViewModel() {
        vm.listaClientes.observe(viewLifecycleOwner) { clientes ->
            adapter.setClientes(clientes)
            actualizarEstadoVacio()
        }

        vm.cargando.observe(viewLifecycleOwner) { cargando ->
            val sinDatos = vm.listaClientes.value.isNullOrEmpty()
            binding.progressBar.visibility = if (cargando && sinDatos) View.VISIBLE else View.GONE
            binding.progressBarTop.visibility = if (cargando && !sinDatos) View.VISIBLE else View.GONE
            actualizarEstadoVacio()
        }

        vm.total.observe(viewLifecycleOwner) { total ->
            if (total != null && total > 0) {
                binding.tvTotalClientes.text = getString(R.string.total_clientes, total)
                binding.tvTotalClientes.visibility = View.VISIBLE
            } else {
                binding.tvTotalClientes.visibility = View.GONE
            }
        }

        vm.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrEmpty()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun actualizarEstadoVacio() {
        val sinDatos = vm.listaClientes.value.isNullOrEmpty() && vm.cargando.value != true
        binding.layoutEmptyState.visibility = if (sinDatos) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
