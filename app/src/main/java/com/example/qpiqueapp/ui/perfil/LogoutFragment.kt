package com.example.qpiqueapp.ui.perfil

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.qpiqueapp.databinding.FragmentLogoutBinding
import com.example.qpiqueapp.ui.login.LoginActivity

class LogoutFragment : Fragment() {

    private var _binding: FragmentLogoutBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: LogoutViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLogoutBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[LogoutViewModel::class.java]

        observarViewModel()

        // Pedimos confirmación apenas entra al fragment
        vm.solicitarLogout()

        return binding.root
    }

    private fun observarViewModel() {
        vm.mostrarDialogo.observe(viewLifecycleOwner) { mostrar ->
            if (mostrar != null && mostrar) {
                mostrarDialogoConfirmacion()
            }
        }

        vm.redirigirLogin.observe(viewLifecycleOwner) { redirigir ->
            if (redirigir != null && redirigir) {
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
    }

    private fun mostrarDialogoConfirmacion() {
        AlertDialog.Builder(requireContext())
            .setTitle("Cerrar sesión")
            .setMessage("¿Seguro que deseas cerrar sesión?")
            .setPositiveButton("Sí") { _, _ -> vm.cerrarSesion() }
            .setNegativeButton("Cancelar") { _, _ ->
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
            .setCancelable(false)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
