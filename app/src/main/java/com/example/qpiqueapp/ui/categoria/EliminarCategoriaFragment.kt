package com.example.qpiqueapp.ui.categoria

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.databinding.FragmentEliminarCategoriaBinding
import com.example.qpiqueapp.modelo.categoria.Categorias

class EliminarCategoriaFragment : Fragment() {

    private var _binding: FragmentEliminarCategoriaBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: EliminarCategoriaViewModel
    private lateinit var categoria: Categorias

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEliminarCategoriaBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[EliminarCategoriaViewModel::class.java]

        @Suppress("DEPRECATION")
        categoria = arguments?.getSerializable("categoria") as Categorias

        binding.tvMensaje.text = "¿Desea eliminar la categoría " + categoria.nombre + "?"

        binding.btnConfirmar.setOnClickListener {
            vm.eliminarCategoria(categoria.id)
        }

        binding.btnCancelar.setOnClickListener {
            NavHostFragment.findNavController(this).popBackStack()
        }

        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading == true) View.VISIBLE else View.GONE
            binding.btnConfirmar.isEnabled = loading != true
        }

        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            }
        }

        vm.eliminado.observe(viewLifecycleOwner) { ok ->
            if (ok == true) {
                NavHostFragment.findNavController(this).popBackStack()
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
