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
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentCrearCategoriaBinding
import com.example.qpiqueapp.ui.common.FormValidator

class CrearCategoriaFragment : Fragment() {

    private var _binding: FragmentCrearCategoriaBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: CrearCategoriaViewModel

    private val imagePicker: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val uri = result.data?.data
                vm.onImagenSeleccionada(uri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCrearCategoriaBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[CrearCategoriaViewModel::class.java]

        vm.abrirSelectorImagen.observe(viewLifecycleOwner) { abrir ->
            if (abrir == true) {
                val intent = Intent(Intent.ACTION_GET_CONTENT)
                intent.type = "image/*"
                imagePicker.launch(intent)
                vm.eventoImagenConsumido()
            }
        }

        vm.imagenSeleccionada.observe(viewLifecycleOwner) { uri ->
            if (uri != null) {
                binding.ivImagenCategoria.setImageURI(uri)
            }
        }

        vm.creado.observe(viewLifecycleOwner) { ok ->
            if (ok == true) {
                Toast.makeText(requireContext(), "Categoría creada correctamente", Toast.LENGTH_SHORT).show()
                vm.creadoConsumido()
                requireActivity().onBackPressed()
            }
        }

        vm.error.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                vm.errorMostrado()
            }
        }

        binding.btnSeleccionarImagen.setOnClickListener {
            vm.solicitarSeleccionImagen()
        }

        binding.btnGuardarCategoria.setOnClickListener {
            val nombre = binding.etNombreCategoria.text.toString().trim()
            val valido = FormValidator()
                .requerido(
                    binding.tilNombreCategoria,
                    binding.etNombreCategoria,
                    nombre,
                    getString(R.string.nombre_categoria)
                )
                .validar()

            if (valido) vm.crearCategoria(nombre)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
