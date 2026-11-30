package com.example.qpiqueapp.ui.productos

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentCrearProductoBinding
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.ui.common.FormValidator

class CrearProductoFragment : Fragment() {

    private var _binding: FragmentCrearProductoBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: CrearProductoViewModel
    private var listaCategorias: List<Categorias> = emptyList()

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
        _binding = FragmentCrearProductoBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[CrearProductoViewModel::class.java]

        if (savedInstanceState == null) {
            vm.cargarCategorias()
        }

        vm.categorias.observe(viewLifecycleOwner) { categorias ->
            if (categorias.isNotEmpty()) {
                listaCategorias = categorias

                val nombresCategorias = mutableListOf<String>()
                for (c in categorias) {
                    nombresCategorias.add(c.nombre ?: "")
                }

                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    nombresCategorias
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spCategorias.adapter = adapter
            }
        }

        // Imagen
        vm.imagenSeleccionada.observe(viewLifecycleOwner) { uri ->
            if (uri != null) {
                Glide.with(this)
                    .load(uri)
                    .circleCrop()
                    .placeholder(R.drawable.ic_productos)
                    .into(binding.ivProductoImagen)
            }
        }

        // Mensajes
        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                vm.mensajeConsumido()
            }
        }

        // Volver
        vm.volverAtras.observe(viewLifecycleOwner) { volver ->
            if (volver == true) {
                NavHostFragment.findNavController(this).popBackStack()
                vm.volverConsumido()
            }
        }

        // Botones
        binding.btnSeleccionarImagen.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            selectImageLauncher.launch(intent)
        }

        binding.btnGuardar.setOnClickListener {
            val nombre = binding.etNombre.text.toString().trim()
            val descripcion = binding.etDescripcion.text.toString().trim()
            val precio = binding.etPrecio.text.toString().trim()
            val stock = binding.etStock.text.toString().trim()

            val valido = FormValidator()
                .requerido(binding.tilNombre, binding.etNombre, nombre, getString(R.string.nombre_producto))
                .numero(binding.tilPrecio, binding.etPrecio, precio, getString(R.string.precio), decimales = true)
                .numero(binding.tilStock, binding.etStock, stock, getString(R.string.stock_disponible))
                .validar()

            if (!valido) return@setOnClickListener

            val pos = binding.spCategorias.selectedItemPosition
            if (pos !in listaCategorias.indices) {
                Toast.makeText(requireContext(), R.string.no_hay_categorias, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            vm.crearProducto(nombre, descripcion, precio, stock, listaCategorias[pos].id)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
