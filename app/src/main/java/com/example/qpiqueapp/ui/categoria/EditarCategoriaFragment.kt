package com.example.qpiqueapp.ui.categoria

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
import com.example.qpiqueapp.databinding.FragmentEditarCategoriaBinding
import com.example.qpiqueapp.ui.common.FormValidator
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.request.ApiClient

class EditarCategoriaFragment : Fragment() {

    private var _binding: FragmentEditarCategoriaBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: EditarCategoriaViewModel

    private val selectImageLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val uri = result.data?.data
                vm.setImagen(uri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarCategoriaBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[EditarCategoriaViewModel::class.java]

        @Suppress("DEPRECATION")
        val categoria = arguments?.getSerializable("categoria") as? Categorias
        vm.inicializar(categoria)

        vm.categoria.observe(viewLifecycleOwner) { c ->
            if (c != null) {
                binding.etNombre.setText(c.nombre)

                Glide.with(this)
                    .load(ApiClient.urlImagen(c.imagenUrl))
                    .placeholder(R.drawable.ic_categoria)
                    .circleCrop()
                    .into(binding.ivImagenActual)
            }
        }

        vm.imagenSeleccionada.observe(viewLifecycleOwner) { uri ->
            if (uri != null) {
                Glide.with(this)
                    .load(uri)
                    .circleCrop()
                    .into(binding.ivImagenActual)
            }
        }

        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading == true) View.VISIBLE else View.GONE
            binding.btnGuardar.isEnabled = loading != true
        }

        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                vm.mensajeConsumido()
            }
        }

        vm.volverAtras.observe(viewLifecycleOwner) { volver ->
            if (volver == true) {
                NavHostFragment.findNavController(this).navigateUp()
                vm.volverConsumido()
            }
        }

        binding.btnCambiarImagen.setOnClickListener { abrirGaleria() }
        binding.flImagenContainer.setOnClickListener { abrirGaleria() }

        binding.btnGuardar.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()
            val valido = FormValidator()
                .requerido(
                    binding.tilNombre,
                    binding.etNombre,
                    nombre,
                    getString(R.string.nombre_categoria)
                )
                .validar()

            if (valido) vm.guardarCambios(requireContext(), nombre)
        }

        return binding.root
    }

    private fun abrirGaleria() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        selectImageLauncher.launch(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
