package com.example.qpiqueapp.ui.ventas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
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
import com.example.qpiqueapp.databinding.FragmentSeleccionarVPBinding
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos
import java.util.ArrayList

class SeleccionarVPFragment : Fragment() {

    private var _binding: FragmentSeleccionarVPBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: SeleccionarVPVIewModel
    private lateinit var adapter: SeleccionarProductoAdapter
    private var primeraSeleccion = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSeleccionarVPBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[SeleccionarVPVIewModel::class.java]

        // Inicializar el adapter
        val glm = GridLayoutManager(context, 2)
        binding.listaVP.layoutManager = glm

        adapter = SeleccionarProductoAdapter(
            ArrayList(),
            requireContext()
        )

        binding.listaVP.adapter = adapter

        binding.listaVP.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (!rv.canScrollVertically(1)) {
                    vm.cargarMas()
                }
            }
        })

        val autoCompleteTextView: AutoCompleteTextView = binding.spCategorias

        vm.categorias.observe(viewLifecycleOwner) { categorias ->
            val lista = categorias ?: return@observe
            if (lista.isEmpty()) return@observe

            val categoriaAdapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                lista
            )
            autoCompleteTextView.setAdapter(categoriaAdapter)
            // Listener para cuando el usuario selecciona un item
            autoCompleteTextView.setOnItemClickListener { parent, _, position, _ ->
                val categoriaSeleccionada = parent.getItemAtPosition(position) as? Categorias
                if (categoriaSeleccionada != null) {
                    val categoriaId = if (categoriaSeleccionada.id == 0) null else categoriaSeleccionada.id
                    vm.seleccionarCategoria(categoriaId)
                }
            }
        }

        // Productos
        vm.productosSeleccionados.observe(viewLifecycleOwner) { productos ->
            adapter.setProductos(productos)
        }

        // Cargas iniciales
        vm.cargarCategorias()
        vm.cargarProductos()

        // Buscador
        binding.searchViewProducts.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                vm.buscar(query)
                binding.searchViewProducts.clearFocus()
                binding.listaVP.scrollToPosition(0)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    vm.buscar("")
                    binding.listaVP.scrollToPosition(0)
                }
                return true
            }
        })

        // Selección de categoría
        binding.spCategorias.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (primeraSeleccion) {
                    primeraSeleccion = false
                    return
                }

                val categoria = parent.getItemAtPosition(position) as? Categorias
                if (categoria != null) {
                    val categoriaId = if (categoria.id == 0) null else categoria.id
                    vm.seleccionarCategoria(categoriaId)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
            }
        }

        binding.buttonDone.setOnClickListener {
            val seleccionados = ArrayList(adapter.seleccionados)

            if (seleccionados.isEmpty()) {
                Toast.makeText(
                    context,
                    "Seleccioná al menos un producto",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val bundle = Bundle()
            bundle.putSerializable("productos", seleccionados)

            NavHostFragment.findNavController(this@SeleccionarVPFragment)
                .navigate(
                    R.id.action_seleccionarVPFragment_to_editarVentaFragment,
                    bundle
                )
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
