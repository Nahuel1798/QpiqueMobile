package com.example.qpiqueapp.ui.productos

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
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
import com.example.qpiqueapp.databinding.FragmentEditarProductoBinding
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.request.ApiClient
import com.example.qpiqueapp.ui.common.FormValidator

class EditarProductoFragment : Fragment() {

    private var _binding: FragmentEditarProductoBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: EditarProductoViewModel

    private var listaCategorias: List<Categorias> = emptyList()

    private var categoriaIdProducto: Int? = null
    private var categoriasCargadas = false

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
        _binding = FragmentEditarProductoBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[EditarProductoViewModel::class.java]

//        configurarPermisos();

        val producto = arguments?.getSerializable("producto") as? Productos
        vm.inicializar(producto)

        vm.cargarCategorias()

        // Observer categorías
        vm.categorias.observe(viewLifecycleOwner) { cats ->
            listaCategorias = cats
            categoriasCargadas = true

            val nombres = mutableListOf<String>()
            for (c in cats) {
                nombres.add(c.nombre ?: "")
            }

            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                nombres
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spCategoria.adapter = adapter

            seleccionarCategoriaSiSePuede()
        }

        // Observer producto
        vm.producto.observe(viewLifecycleOwner) { p ->
            if (p == null) return@observe

            binding.etNombre.setText(p.nombre)
            binding.etDescripcion.setText(p.descripcion)
            binding.etPrecio.setText(p.precio.toString())
            binding.etStock.setText(p.stock.toString())
            categoriaIdProducto = p.CategoriaId

            // Spinner
            seleccionarCategoriaSiSePuede()

            // Imagen
            if (vm.imagenSeleccionada.value == null) {
                val url = ApiClient.urlImagen(p.imagenUrl)

                Glide.with(this)
                    .load(url)
                    .placeholder(R.drawable.ic_productos)
                    .circleCrop()
                    .into(binding.ivImagen)
            }
        }

        vm.imagenSeleccionada.observe(viewLifecycleOwner) { uri ->
            if (uri != null) {
                Glide.with(this)
                    .load(uri)
                    .circleCrop()
                    .placeholder(R.drawable.ic_productos)
                    .into(binding.ivImagen)
            }
        }

        vm.loading.observe(viewLifecycleOwner) { l ->
            binding.progress.visibility = if (l == true) View.VISIBLE else View.GONE
            binding.btnGuardar.isEnabled = l != true
        }

        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                vm.mensajeConsumido()
            }
        }

        vm.volverAtras.observe(viewLifecycleOwner) { volver ->
            if (volver == true) {
                NavHostFragment.findNavController(this).popBackStack()
                vm.volverConsumido()
            }
        }

        // Botones
        val abrirSelectorImagen = View.OnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            selectImageLauncher.launch(intent)
        }

        binding.btnCambiarImagen.setOnClickListener(abrirSelectorImagen)
        binding.flImagenContainer.setOnClickListener(abrirSelectorImagen)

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

            val posicion = binding.spCategoria.selectedItemPosition
            if (posicion !in listaCategorias.indices) {
                Toast.makeText(
                    requireContext(),
                    R.string.no_hay_categorias,
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            vm.guardarCambios(nombre, descripcion, precio, stock, listaCategorias[posicion].id)
        }

        return binding.root
    }

    private fun seleccionarCategoriaSiSePuede() {
        if (!categoriasCargadas || categoriaIdProducto == null) return

        for (i in listaCategorias.indices) {
            if (listaCategorias[i].id == categoriaIdProducto) {
                binding.spCategoria.setSelection(i)
                break
            }
            Log.d(
                "EDITAR",
                "Spinner ID=" + listaCategorias[i].id + " Producto ID=" + categoriaIdProducto
            )
        }
    }

//    private fun configurarPermisos() {
//        val rol = ApiClient.leerRol(requireContext())
//        if (rol == null) return
//
//        if (!rol.equals("Administrador", ignoreCase = true)) {
//            binding.etNombre.isEnabled = false
//            binding.etNombre.isFocusable = false
//            binding.etNombre.isClickable = false
//            binding.tilNombre.helperText = "Solo administradores pueden modificar el nombre"
//
//            binding.etDescripcion.isEnabled = false
//            binding.etDescripcion.isFocusable = false
//            binding.etDescripcion.isClickable = false
//            binding.tilDescripcion.helperText = "Solo administradores pueden modificar la descripción"
//
//            binding.etPrecio.isEnabled = false
//            binding.etPrecio.isFocusable = false
//            binding.etPrecio.isClickable = false
//            binding.tilPrecio.helperText = "Solo administradores pueden modificar el precio"
//        }
//    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
