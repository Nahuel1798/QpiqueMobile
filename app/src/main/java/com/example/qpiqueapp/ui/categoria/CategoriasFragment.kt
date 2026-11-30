package com.example.qpiqueapp.ui.categoria

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.GridLayoutManager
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
        binding.listaCategorias.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.listaCategorias.adapter = adapter

        vm.listaCategorias.observe(viewLifecycleOwner) { categorias ->
            adapter.setCategorias(categorias)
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

        binding.btnNuevoCliente.setOnClickListener { vm.nuevoCategoria() }

        vm.cargarCategorias()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
