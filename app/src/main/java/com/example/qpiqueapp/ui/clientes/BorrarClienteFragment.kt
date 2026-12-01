package com.example.qpiqueapp.ui.clientes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.databinding.FragmentBorrarClienteBinding
import com.example.qpiqueapp.modelo.clientes.Clientes

class BorrarClienteFragment : Fragment() {

    private var _binding: FragmentBorrarClienteBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: BorrarClienteViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBorrarClienteBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[BorrarClienteViewModel::class.java]

        @Suppress("DEPRECATION")
        val cliente = arguments?.getSerializable("cliente") as Clientes

        val nombreCompleto = listOfNotNull(cliente.nombre?.trim(), cliente.apellido?.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
        binding.tvMensaje.text = "¿Desea eliminar el cliente $nombreCompleto?"

        configurarUI(cliente)
        observarViewModel()

        return binding.root
    }

    private fun configurarUI(cliente: Clientes) {
        binding.btnConfirmar.setOnClickListener {
            vm.eliminarCliente(cliente.id)
        }

        binding.btnCancelar.setOnClickListener {
            NavHostFragment.findNavController(this).popBackStack()
        }
    }

    private fun observarViewModel() {
        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading == true) View.VISIBLE else View.GONE
            binding.btnConfirmar.isEnabled = loading != true
        }

        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
        }

        vm.navegarAtras.observe(viewLifecycleOwner) { volver ->
            if (volver == true) {
                NavHostFragment.findNavController(this).popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
