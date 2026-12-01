package com.example.qpiqueapp.ui.perfil

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.Navigation
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentPerfilBinding
import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.example.qpiqueapp.request.ApiClient
import com.example.qpiqueapp.ui.login.LoginActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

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

        observarViewModel()
        configurarBotones()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvInfoServidor.text = ApiClient.baseUrl
        vm.cargarPerfil()
    }

    override fun onResume() {
        super.onResume()
        // Si el usuario regresa tras editar su perfil, refresca los datos automáticamente
        vm.cargarPerfil(forzar = true)
    }

    private fun observarViewModel() {
        vm.cargando.observe(viewLifecycleOwner) { cargando ->
            if (cargando == true && vm.perfilLiveData.value == null) {
                binding.layoutLoading.visibility = View.VISIBLE
                binding.layoutContenido.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
            } else if (cargando == false) {
                binding.layoutLoading.visibility = View.GONE
            }
        }

        vm.perfilLiveData.observe(viewLifecycleOwner) { perfil ->
            if (perfil == null) return@observe

            binding.layoutLoading.visibility = View.GONE
            binding.layoutError.visibility = View.GONE
            binding.layoutContenido.visibility = View.VISIBLE

            actualizarVistaPerfil(perfil)
        }

        vm.errorLiveData.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                if (vm.perfilLiveData.value == null) {
                    binding.layoutLoading.visibility = View.GONE
                    binding.layoutContenido.visibility = View.GONE
                    binding.layoutError.visibility = View.VISIBLE
                    binding.tvErrorMensaje.text = error
                } else {
                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun actualizarVistaPerfil(perfil: PerfilDto) {
        val nombreCompleto = listOfNotNull(perfil.nombre, perfil.apellido)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { getString(R.string.nombre_usuario) }

        binding.tvNombre.text = nombreCompleto
        binding.tvInfoNombre.text = nombreCompleto

        // Nombre de usuario / handle
        val username = perfil.userName?.trim().orEmpty()
        if (username.isNotEmpty()) {
            val handle = if (username.startsWith("@")) username else "@$username"
            binding.tvUsername.text = handle
            binding.tvUsername.visibility = View.VISIBLE
            binding.tvInfoUsername.text = handle
            binding.rowInfoUsername.visibility = View.VISIBLE
            binding.dividerUsername.visibility = View.VISIBLE
        } else {
            binding.tvUsername.visibility = View.GONE
            binding.rowInfoUsername.visibility = View.GONE
            binding.dividerUsername.visibility = View.GONE
        }

        // Correo electrónico
        val email = perfil.email.orEmpty().ifBlank { "-" }
        binding.tvEmail.text = email
        binding.tvInfoEmail.text = email

        // Roles asignados
        val rolesTexto = if (perfil.roles.isNotEmpty()) {
            perfil.roles.joinToString(", ")
        } else {
            getString(R.string.sin_rol_titulo)
        }
        binding.tvRoles.text = rolesTexto
        binding.tvInfoRoles.text = rolesTexto

        // Chips visuales para los roles en la tarjeta principal
        renderizarChipsRoles(perfil.roles)

        // Servidor conectado
        binding.tvInfoServidor.text = ApiClient.baseUrl

        // Avatar
        val avatarUrl = ApiClient.urlImagen(perfil.avatar)
        Glide.with(this)
            .load(avatarUrl)
            .placeholder(R.drawable.ic_person)
            .error(R.drawable.ic_person)
            .circleCrop()
            .into(binding.ivProfileAvatar)
    }

    private fun renderizarChipsRoles(roles: List<String>) {
        binding.layoutRolesChips.removeAllViews()
        val listaRoles = roles.ifEmpty { listOf(getString(R.string.sin_rol_titulo)) }

        val padH = resources.getDimensionPixelSize(R.dimen.space_12)
        val padV = resources.getDimensionPixelSize(R.dimen.space_4)
        val marginEnd = resources.getDimensionPixelSize(R.dimen.space_8)

        for (rol in listaRoles) {
            val chip = TextView(requireContext()).apply {
                text = rol
                setBackgroundResource(R.drawable.bg_role_chip)
                setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setTypeface(typeface, Typeface.BOLD)
                setPadding(padH, padV, padH, padV)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, marginEnd, 0)
                }
            }
            binding.layoutRolesChips.addView(chip)
        }
    }

    private fun configurarBotones() {
        val abrirEditarPerfil = View.OnClickListener { v ->
            Navigation.findNavController(v)
                .navigate(R.id.action_perfilFragment_to_editarFragment)
        }

        binding.btnEditProfile.setOnClickListener(abrirEditarPerfil)
        binding.btnAvatarBadge.setOnClickListener(abrirEditarPerfil)
        binding.ivProfileAvatar.setOnClickListener(abrirEditarPerfil)

        binding.btnReintentar.setOnClickListener {
            vm.cargarPerfil(forzar = true)
        }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_titulo)
                .setMessage(R.string.logout_mensaje)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.logout_confirmar) { _, _ ->
                    ApiClient.cerrarSesion(requireContext())
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
