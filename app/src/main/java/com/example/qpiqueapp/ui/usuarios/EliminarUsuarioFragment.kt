package com.example.qpiqueapp.ui.usuarios

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.databinding.FragmentEliminarUsuarioBinding
import com.example.qpiqueapp.modelo.perfil.PerfilDto

class EliminarUsuarioFragment : Fragment() {

    private var _binding: FragmentEliminarUsuarioBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: EliminarUsuarioViewModel
    private lateinit var usuario: PerfilDto

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEliminarUsuarioBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[EliminarUsuarioViewModel::class.java]

        usuario = arguments?.getSerializable("usuario") as PerfilDto

        binding.tvMensaje.text =
            "¿Desea eliminar el usuario ${usuario.nombre} ${usuario.apellido}?"

        binding.btnConfirmar.setOnClickListener {
            vm.eliminarUsuario(usuario.id)
        }

        binding.btnCancelar.setOnClickListener {
            NavHostFragment.findNavController(this).popBackStack()
        }

        // Loading
        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility =
                if (loading == true) View.VISIBLE else View.GONE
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
