package com.example.qpiqueapp.ui.usuarios

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentEditarUsuarioBinding
import com.example.qpiqueapp.ui.common.FormValidator

class EditarUsuarioFragment : Fragment() {

    private var _binding: FragmentEditarUsuarioBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: EditarUsuarioViewModel
    private var usuarioId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarUsuarioBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[EditarUsuarioViewModel::class.java]

        // Spinner roles
        // Los valores se envían al servidor, por eso no se traducen.
        val roles = arrayOf("Sin rol", "Administrador", "Empleado")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            roles
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spRol.adapter = adapter

        val id = arguments?.getString("usuarioId")
        usuarioId = id

        if (id == null) {
            Toast.makeText(context, "Usuario no encontrado", Toast.LENGTH_LONG).show()
            NavHostFragment.findNavController(this).popBackStack()
            return binding.root
        }

        vm.cargarUsuarioPorId(id)

        // Observers
        vm.perfil.observe(viewLifecycleOwner) { perfil ->
            if (perfil == null) return@observe

            binding.etNombre.setText(perfil.nombre)
            binding.etApellido.setText(perfil.apellido)
            binding.etEmail.setText(perfil.email)

            val rolesPerfil = perfil.roles
            when {
                rolesPerfil.isNullOrEmpty() -> binding.spRol.setSelection(0) // Sin rol
                rolesPerfil?.contains("Administrador") == true -> binding.spRol.setSelection(1)
                rolesPerfil?.contains("Empleado") == true -> binding.spRol.setSelection(2)
                else -> binding.spRol.setSelection(0) // fallback
            }
        }

        vm.loading.observe(viewLifecycleOwner) { l ->
            binding.progressBar.visibility = if (l == true) View.VISIBLE else View.GONE
            binding.btnGuardar.isEnabled = l != true
        }

        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                vm.mensajeConsumido()
            }
        }

        vm.volverAtras.observe(viewLifecycleOwner) { volver ->
            if (volver == true) {
                NavHostFragment.findNavController(this).popBackStack()
                vm.volverConsumido()
            }
        }

        // Guardar
        binding.btnGuardar.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()
            val apellido = binding.etApellido.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val rolSeleccionado = binding.spRol.selectedItem.toString()

            val valido = FormValidator()
                .requerido(binding.tilNombre, binding.etNombre, nombre, getString(R.string.nombre))
                .requerido(binding.tilApellido, binding.etApellido, apellido, getString(R.string.apellido))
                .requerido(binding.tilEmail, binding.etEmail, email, getString(R.string.email))
                .email(binding.tilEmail, binding.etEmail, email)
                .validar()

            if (!valido) return@setOnClickListener

            if (rolSeleccionado == "Sin rol") {
                Toast.makeText(
                    context,
                    "Si el usuario tiene un rol asignado, no se podrá eliminar hasta quitarlo",
                    Toast.LENGTH_SHORT
                ).show()
            }

            vm.guardarCambios(nombre, apellido, email, rolSeleccionado)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
