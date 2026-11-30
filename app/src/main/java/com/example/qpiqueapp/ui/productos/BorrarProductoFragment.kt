package com.example.qpiqueapp.ui.productos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.databinding.FragmentBorrarProductoBinding
import com.example.qpiqueapp.modelo.productos.Productos

class BorrarProductoFragment : Fragment() {

    private var _binding: FragmentBorrarProductoBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: BorrarProductoViewModel
    private lateinit var producto: Productos

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBorrarProductoBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[BorrarProductoViewModel::class.java]

        producto = arguments?.getSerializable("producto") as Productos

        binding.tvMensaje.text = "¿Desea eliminar el producto ${producto.nombre}?"

        binding.btnConfirmar.setOnClickListener {
            vm.eliminarProducto(producto.id)
        }

        binding.btnCancelar.setOnClickListener {
            NavHostFragment.findNavController(this).popBackStack()
        }

        // Loading
        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading == true) View.VISIBLE else View.GONE
            binding.btnConfirmar.isEnabled = loading != true
        }

        // Mensajes
        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            }
        }

        // Navegación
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
