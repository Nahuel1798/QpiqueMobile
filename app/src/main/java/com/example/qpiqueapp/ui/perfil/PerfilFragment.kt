package com.example.qpiqueapp.ui.perfil

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.Navigation
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentPerfilBinding
import com.example.qpiqueapp.request.ApiClient

class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: PerfilViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[PerfilViewModel::class.java]

        val prefs: SharedPreferences = requireContext().getSharedPreferences("auth", 0)

        val token = prefs.getString("jwt", null)

        if (token != null) {
            vm.cargarPerfil(token)
        } else {
            Toast.makeText(requireContext(), "No hay sesión activa", Toast.LENGTH_SHORT).show()
        }

        observarViewModel()
        configurarBotones()

        return binding.root
    }

    private fun observarViewModel() {
        vm.perfilLiveData.observe(viewLifecycleOwner) { perfil ->
            if (perfil == null) return@observe

            binding.tvNombre.text = "${perfil.nombre} ${perfil.apellido}"
            binding.tvEmail.text = perfil.email
            binding.tvRoles.text = perfil.roles.joinToString(", ")

            val avatarUrl = ApiClient.urlImagen(perfil.avatar)

            Glide.with(requireContext())
                .load(avatarUrl)
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .circleCrop()
                .into(binding.ivProfileAvatar)
        }

        vm.errorLiveData.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurarBotones() {
        binding.btnLogout.setOnClickListener { v ->
            Navigation.findNavController(v)
                .navigate(R.id.action_perfilFragment_to_logoutFragment)
        }

        binding.btnEditProfile.setOnClickListener { v ->
            Navigation.findNavController(v)
                .navigate(R.id.action_perfilFragment_to_editarFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
