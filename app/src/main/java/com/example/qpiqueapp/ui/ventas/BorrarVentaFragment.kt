package com.example.qpiqueapp.ui.ventas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.databinding.FragmentBorrarVentaBinding
import com.example.qpiqueapp.modelo.venta.Ventas

class BorrarVentaFragment : Fragment() {

    private var _binding: FragmentBorrarVentaBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: BorrarVentasViewModel
    private var venta: Ventas? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBorrarVentaBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[BorrarVentasViewModel::class.java]

        // Recibir argumento
        if (arguments != null) {
            venta = arguments?.getSerializable("ventas") as? Ventas
        }

        val ventaActual = venta
        if (ventaActual == null) {
            NavHostFragment.findNavController(this).popBackStack()
            return binding.root
        }

        // Mostrar mensaje
        binding.tvMensaje.text = "¿Desea eliminar la venta " + ventaActual.id + "?"

        // Confirmar borrado
        binding.btnConfirmar.setOnClickListener { vm.eliminarVenta(ventaActual.id) }

        // Cancelar
        binding.btnCancelar.setOnClickListener {
            NavHostFragment.findNavController(this).popBackStack()
        }

        vm.eliminado.observe(viewLifecycleOwner) { ok ->
            if (ok) {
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
