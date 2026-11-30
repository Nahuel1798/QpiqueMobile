package com.example.qpiqueapp.ui.productos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentProductosBinding
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos

class ProductosFragment : Fragment() {

    private var _binding: FragmentProductosBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: ProductosViewModel
    private lateinit var adapter: ProductosAdapter
    private lateinit var carritoVM: CarritoViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductosBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[ProductosViewModel::class.java]
        carritoVM = ViewModelProvider(requireActivity())[CarritoViewModel::class.java]

        configurarRecycler()
        observarViewModel()
        configurarBuscador()
        configurarBotones()

        vm.cargarCategorias()
        vm.cargarInicial()

        return binding.root
    }

    private fun configurarRecycler() {
        val columnas = if (resources.getBoolean(R.bool.es_tablet)) 4 else 2
        binding.listaProductos.layoutManager = GridLayoutManager(requireContext(), columnas)

        adapter = ProductosAdapter(
            emptyList(),
            requireContext(),
            layoutInflater,
            object : ProductosAdapter.OnItemClickListener {
                override fun onEditar(producto: Productos) {
                    val b = Bundle()
                    b.putSerializable("producto", producto)
                    NavHostFragment.findNavController(this@ProductosFragment)
                        .navigate(R.id.action_nav_transform_to_editarProductoFragment, b)
                }

                override fun onEliminar(producto: Productos) {
                    val b = Bundle()
                    b.putSerializable("producto", producto)
                    NavHostFragment.findNavController(this@ProductosFragment)
                        .navigate(R.id.action_nav_transform_to_borrarFragment, b)
                }

                override fun onAgregarCarrito(producto: Productos) {
                    carritoVM.agregarProducto(producto)
                    Toast.makeText(requireContext(), R.string.producto_agregado, Toast.LENGTH_SHORT).show()
                }

                override fun onQuitarCarrito(producto: Productos) {
                    carritoVM.quitarProducto(producto)
                    Toast.makeText(requireContext(), R.string.producto_quitado, Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.listaProductos.adapter = adapter

        binding.listaProductos.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (!rv.canScrollVertically(1)) {
                    vm.cargarMas()
                }
            }
        })
    }

    private fun observarViewModel() {
        vm.listaProductos.observe(viewLifecycleOwner) { lista ->
            adapter.setProductos(lista)
            actualizarEstadoVacio()
        }

        vm.cargando.observe(viewLifecycleOwner) { cargando ->
            binding.progressProductos.visibility = if (cargando) View.VISIBLE else View.GONE
            actualizarEstadoVacio()
        }

        vm.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrEmpty()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
            }
        }

        vm.categorias.observe(viewLifecycleOwner) { categorias ->
            val sp: AutoCompleteTextView = binding.spCategorias
            val categoriasAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                categorias
            )
            sp.setAdapter(categoriasAdapter)

            sp.setOnItemClickListener { parent, _, pos, _ ->
                val c = parent.getItemAtPosition(pos) as Categorias
                vm.seleccionarCategoria(if (c.id == 0) null else c.id)
            }
        }

        carritoVM.carrito.observe(viewLifecycleOwner) { lista ->
            val cantidad = carritoVM.getCantidadItems()
            binding.tvContadorCarrito.let {
                it.text = cantidad.toString()
                it.visibility = if (cantidad > 0) View.VISIBLE else View.GONE
            }

            val ids = lista.map { it.id }.toSet()

            adapter.setProductosAgregados(ids)
        }
    }

    private fun actualizarEstadoVacio() {
        binding.emptyState.visibility =
            if (vm.listaProductos.value.isNullOrEmpty() && vm.cargando.value != true) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun configurarBuscador() {
        binding.searchViewProductos.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?): Boolean {
                vm.buscar(q)
                binding.searchViewProductos.clearFocus()
                return true
            }

            override fun onQueryTextChange(t: String?): Boolean {
                if (t.isNullOrEmpty()) vm.buscar(null)
                return true
            }
        })
    }

    private fun configurarBotones() {
        binding.btnNuevoProducto.setOnClickListener {
            NavHostFragment.findNavController(this)
                .navigate(R.id.action_nav_transform_to_crearProductoFragment)
        }

        binding.fabCarrito.setOnClickListener {
            NavHostFragment.findNavController(this)
                .navigate(R.id.action_nav_transform_to_carritoFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
