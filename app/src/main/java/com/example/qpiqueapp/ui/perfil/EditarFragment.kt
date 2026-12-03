package com.example.qpiqueapp.ui.perfil

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentEditarBinding
import com.example.qpiqueapp.request.ApiClient
import com.example.qpiqueapp.ui.common.FormValidator

class EditarFragment : Fragment() {

    private var _binding: FragmentEditarBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: EditarViewModel
    private var avatarUri: Uri? = null

    private val selectImageLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                avatarUri = result.data?.data

                Glide.with(this)
                    .load(avatarUri)
                    .circleCrop()
                    .into(binding.ivAvatar)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[EditarViewModel::class.java]

        observarViewModel()
        configurarBotones()

        vm.cargarPerfil()

        return binding.root
    }

    private fun observarViewModel() {
        vm.perfilLiveData.observe(viewLifecycleOwner) { perfil ->
            if (perfil == null) return@observe

            binding.etNombre.setText(perfil.nombre)
            binding.etApellido.setText(perfil.apellido)
            binding.etEmail.setText(perfil.email)

            if (avatarUri != null) return@observe

            val avatarUrl = ApiClient.urlImagen(perfil.avatar)

            Glide.with(this)
                .load(avatarUrl)
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .circleCrop()
                .into(binding.ivAvatar)
        }

        vm.mensaje.observe(viewLifecycleOwner) { mensaje ->
            if (mensaje != null) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
            }
        }

        vm.loading.observe(viewLifecycleOwner) { cargando ->
            binding.progressBar.visibility = if (cargando == true) View.VISIBLE else View.GONE
            binding.btnGuardar.isEnabled = cargando != true
        }

        vm.actualizado.observe(viewLifecycleOwner) { ok ->
            if (ok == true) {
                NavHostFragment.findNavController(this).navigateUp()
                vm.actualizado.value = false
            }
        }
    }

    private fun configurarBotones() {
        val abrirSelectorImagen = View.OnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            intent.type = "image/*"
            selectImageLauncher.launch(intent)
        }

        binding.btnCambiarImagen.setOnClickListener(abrirSelectorImagen)
        binding.flAvatarContainer.setOnClickListener(abrirSelectorImagen)

        binding.btnGuardar.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()
            val apellido = binding.etApellido.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()

            val valido = FormValidator()
                .requerido(binding.tilNombre, binding.etNombre, nombre, getString(R.string.nombre))
                .requerido(binding.tilApellido, binding.etApellido, apellido, getString(R.string.apellido))
                .requerido(binding.tilEmail, binding.etEmail, email, getString(R.string.email))
                .email(binding.tilEmail, binding.etEmail, email)
                .validar()

            if (valido) vm.actualizarPerfil(nombre, apellido, email, avatarUri)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
