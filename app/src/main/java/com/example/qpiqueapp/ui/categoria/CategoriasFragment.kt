package com.example.qpiqueapp.ui.categoria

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
import com.example.qpiqueapp.databinding.FragmentCategoriasBinding
import com.example.qpiqueapp.modelo.categoria.Categorias
import java.util.ArrayList

class CategoriasFragment : Fragment() {

    private var _binding: FragmentCategoriasBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: CategoriasViewModel
    private lateinit var adapter: CategoriasAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoriasBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[CategoriasViewModel::class.java]

        configurarUI()
        observarViewModel()

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        vm.cargarCategorias()
    }

    private fun configurarUI() {
        adapter = CategoriasAdapter(
            ArrayList(),
            requireContext(),
            layoutInflater,
            object : CategoriasAdapter.OnItemClickListener {
                override fun onEditar(categoria: Categorias) {
                    vm.seleccionarEditar(categoria)
                }

                override fun onEliminar(categoria: Categorias) {
                    vm.seleccionarEliminar(categoria)
                }
            }
        )
        binding.listaCategorias.layoutManager = LinearLayoutManager(requireContext())
        binding.listaCategorias.adapter = adapter

        binding.fabNuevaCategoria.setOnClickListener {
            vm.nuevoCategoria()
        }

        binding.listaCategorias.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0 && binding.fabNuevaCategoria.isExtended) {
                    binding.fabNuevaCategoria.shrink()
                } else if (dy < 0 && !binding.fabNuevaCategoria.isExtended) {
                    binding.fabNuevaCategoria.extend()
                }
            }
        })

        binding.searchViewCategorias.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                vm.buscar(query)
                binding.searchViewCategorias.clearFocus()
                binding.listaCategorias.scrollToPosition(0)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                vm.buscar(newText)
                return true
            }
        })
    }

    private fun observarViewModel() {
        vm.listaCategorias.observe(viewLifecycleOwner) { categorias ->
            adapter.setCategorias(categorias)
            val total = categorias?.size ?: 0
            if (total > 0) {
                binding.tvTotalCategorias.text = getString(R.string.total_categorias, total)
                binding.tvTotalCategorias.visibility = View.VISIBLE
            } else {
                binding.tvTotalCategorias.visibility = View.GONE
            }
            actualizarEstadoVacio()
        }

        vm.cargando.observe(viewLifecycleOwner) { cargando ->
            val sinDatos = vm.listaCategorias.value.isNullOrEmpty()
            binding.progressBar.visibility = if (cargando && sinDatos) View.VISIBLE else View.GONE
            binding.progressBarTop.visibility = if (cargando && !sinDatos) View.VISIBLE else View.GONE
            actualizarEstadoVacio()
        }

        vm.categoriaSeleccionadaEditar.observe(viewLifecycleOwner) { categoria ->
            if (categoria != null) {
                val bundle = Bundle()
                bundle.putSerializable("categoria", categoria)
                NavHostFragment.findNavController(this)
                    .navigate(
                        R.id.action_nav_settings_to_editarCategoriaFragment,
                        bundle
                    )
                vm.navegarCompletado()
            }
        }

        vm.categoriaSeleccionadaEliminar.observe(viewLifecycleOwner) { categoria ->
            if (categoria != null) {
                val bundle = Bundle()
                bundle.putSerializable("categoria", categoria)
                NavHostFragment.findNavController(this)
                    .navigate(
                        R.id.action_nav_settings_to_eliminarCategoriaFragment,
                        bundle
                    )
                vm.navegarCompletado()
            }
        }

        vm.navegarCrearCategoria.observe(viewLifecycleOwner) { navegar ->
            if (navegar == true) {
                NavHostFragment.findNavController(this)
                    .navigate(R.id.action_nav_settings_to_crearCategoriaFragment)
                vm.navegarCompletado()
            }
        }

        vm.mensajeError.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrEmpty()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
                vm.mensajeErrorVisto()
            }
        }
    }

    private fun actualizarEstadoVacio() {
        val sinDatos = vm.listaCategorias.value.isNullOrEmpty() && vm.cargando.value != true
        binding.layoutEmptyState.visibility = if (sinDatos) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
