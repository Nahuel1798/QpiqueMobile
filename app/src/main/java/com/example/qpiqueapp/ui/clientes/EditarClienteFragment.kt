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
import com.example.qpiqueapp.databinding.FragmentEditarClienteBinding
import com.example.qpiqueapp.ui.common.FormValidator
import com.example.qpiqueapp.modelo.clientes.Clientes

class EditarClienteFragment : Fragment() {

    private var _binding: FragmentEditarClienteBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: EditarClienteViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarClienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        vm = ViewModelProvider(this)[EditarClienteViewModel::class.java]

        @Suppress("DEPRECATION")
        val cliente = arguments?.getSerializable("cliente") as? Clientes

        vm.inicializar(cliente)

        observarViewModel()
        configurarUI()
    }

    private fun observarViewModel() {
        vm.cliente.observe(viewLifecycleOwner) { c ->
            if (c != null) {
                binding.etNombre.setText(c.nombre)
                binding.etApellido.setText(c.apellido)
                binding.etTelefono.setText(c.telefono)
                binding.etEmail.setText(c.email)
            }
        }

        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        vm.navegarAtras.observe(viewLifecycleOwner) { volver ->
            if (volver == true) {
                NavHostFragment.findNavController(this).popBackStack()
            }
        }

        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading == true) View.VISIBLE else View.GONE
            binding.btnGuardar.isEnabled = loading != true
        }
    }

    private fun configurarUI() {
        binding.btnGuardar.setOnClickListener {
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

            vm.guardarCambios(nombre, apellido, telefono, email)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
