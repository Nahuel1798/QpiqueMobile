package com.example.qpiqueapp.ui.clientes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentCrearClienteBinding
import com.example.qpiqueapp.ui.common.FormValidator

class CrearClienteFragment : Fragment() {

    private var _binding: FragmentCrearClienteBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: CrearClienteViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCrearClienteBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[CrearClienteViewModel::class.java]

        configurarUI()
        observarViewModel()

        return binding.root
    }

    private fun configurarUI() {
        binding.btnGuardarCliente.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()
            val apellido = binding.etApellido.text.toString().trim()
            val telefono = binding.etTelefono.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()

            val valido = FormValidator()
                .requerido(binding.tilNombre, binding.etNombre, nombre, getString(R.string.nombre))
                .requerido(binding.tilApellido, binding.etApellido, apellido, getString(R.string.apellido))
                .telefono(binding.tilTelefono, binding.etTelefono, telefono)
                .email(binding.tilEmail, binding.etEmail, email)
                .validar()

            if (!valido) return@setOnClickListener

            vm.guardarCliente(nombre, apellido, telefono, email)
        }
    }

    private fun observarViewModel() {
        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        vm.navegarAtras.observe(viewLifecycleOwner) { navegar ->
            if (navegar == true) {
                NavHostFragment.findNavController(this).popBackStack()
            }
        }

        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading == true) View.VISIBLE else View.GONE
            binding.btnGuardarCliente.isEnabled = loading != true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
