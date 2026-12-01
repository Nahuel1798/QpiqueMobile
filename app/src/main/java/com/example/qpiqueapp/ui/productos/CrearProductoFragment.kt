package com.example.qpiqueapp.ui.productos

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.DialogCodigoBarrasBinding
import com.example.qpiqueapp.databinding.FragmentCrearProductoBinding
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.ui.common.FormValidator
import com.example.qpiqueapp.util.CodigoBarras
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CrearProductoFragment : Fragment() {

    private var _binding: FragmentCrearProductoBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: CrearProductoViewModel
    private var listaCategorias: List<Categorias> = emptyList()
    private var categoriaSeleccionadaId: Int? = null
    private var dialogoCodigo: AlertDialog? = null

    private val selectImageLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val uri = result.data?.data
                vm.setImagen(uri)
            }
        }

    private val solicitarPermisoGuardar: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            val producto = vm.productoCreado.value
            if (concedido && producto != null) {
                guardarCodigoEnGaleria(producto)
            } else if (!concedido) {
                Toast.makeText(requireContext(), R.string.codigo_barras_permiso, Toast.LENGTH_LONG)
                    .show()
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

        configurarUI()
        observarViewModel()

        return binding.root
    }

    private fun configurarUI() {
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

            val categoriaId = categoriaSeleccionadaId
            if (categoriaId == null) {
                binding.tilCategoria.error = getString(R.string.seleccionar_categoria)
                return@setOnClickListener
            }
            binding.tilCategoria.error = null

            vm.crearProducto(nombre, descripcion, precio, stock, categoriaId)
        }
    }

    private fun observarViewModel() {
        vm.categorias.observe(viewLifecycleOwner) { categorias ->
            if (categorias.isNotEmpty()) {
                listaCategorias = categorias
                val nombres = categorias.map { it.nombre.orEmpty() }

                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    nombres
                )
                binding.actvCategoria.setAdapter(adapter)

                binding.actvCategoria.setOnItemClickListener { _, _, position, _ ->
                    if (position in listaCategorias.indices) {
                        categoriaSeleccionadaId = listaCategorias[position].id
                        binding.tilCategoria.error = null
                    }
                }

                // Si aún no hay categoría elegida, preseleccionar la primera por defecto
                if (categoriaSeleccionadaId == null && categorias.isNotEmpty()) {
                    categoriaSeleccionadaId = categorias[0].id
                    binding.actvCategoria.setText(categorias[0].nombre.orEmpty(), false)
                }
            }
        }

        // Imagen seleccionada
        vm.imagenSeleccionada.observe(viewLifecycleOwner) { uri ->
            if (uri != null) {
                binding.layoutPlaceholderImagen.visibility = View.GONE
                binding.ivProductoImagen.visibility = View.VISIBLE
                Glide.with(this)
                    .load(uri)
                    .centerCrop()
                    .into(binding.ivProductoImagen)
            } else {
                binding.layoutPlaceholderImagen.visibility = View.VISIBLE
            }
        }

        // Progreso de guardado
        vm.loading.observe(viewLifecycleOwner) { loading ->
            binding.progress.visibility = if (loading == true) View.VISIBLE else View.GONE
            binding.btnGuardar.isEnabled = loading != true
        }

        // Mensajes
        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                vm.mensajeConsumido()
            }
        }

        // Producto creado: mostrar el código de barras
        vm.productoCreado.observe(viewLifecycleOwner) { producto ->
            if (producto != null) {
                mostrarDialogoCodigoBarras(producto)
            }
        }

        // Navegación atrás
        vm.volverAtras.observe(viewLifecycleOwner) { volver ->
            if (volver == true) {
                NavHostFragment.findNavController(this).popBackStack()
                vm.volverConsumido()
            }
        }
    }

    private fun mostrarDialogoCodigoBarras(producto: Productos) {
        if (dialogoCodigo?.isShowing == true) return

        val codigo = CodigoBarras.codigoProducto(producto.id)
        val imagen = if (codigo.isEmpty()) null else CodigoBarras.generarImagen(codigo)
        if (imagen == null) {
            Toast.makeText(requireContext(), R.string.codigo_barras_error, Toast.LENGTH_LONG).show()
            NavHostFragment.findNavController(this).popBackStack()
            return
        }

        val contenido = DialogCodigoBarrasBinding.inflate(layoutInflater)
        contenido.tvNombreProducto.text = producto.nombre.orEmpty()
        contenido.tvCodigo.text = getString(R.string.codigo_code128, codigo)
        contenido.ivCodigoBarras.setImageBitmap(imagen)

        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.producto_creado_titulo)
            .setView(contenido.root)
            .setPositiveButton(R.string.guardar_imagen, null)
            .setNegativeButton(R.string.listo, null)
            .create()

        dialogo.setCanceledOnTouchOutside(false)
        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                guardarCodigo(producto)
            }
            dialogo.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
                dialogo.dismiss()
                NavHostFragment.findNavController(this).popBackStack()
            }
        }
        dialogo.setOnCancelListener {
            NavHostFragment.findNavController(this).popBackStack()
        }

        dialogoCodigo = dialogo
        dialogo.show()
    }

    private fun guardarCodigo(producto: Productos) {
        val requierePermiso = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED

        if (requierePermiso) {
            solicitarPermisoGuardar.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }

        guardarCodigoEnGaleria(producto)
    }

    private fun guardarCodigoEnGaleria(producto: Productos) {
        val codigo = CodigoBarras.codigoProducto(producto.id)
        val imagen = CodigoBarras.generarImagen(codigo, producto.nombre)
        if (imagen == null) {
            Toast.makeText(requireContext(), R.string.codigo_barras_error, Toast.LENGTH_LONG).show()
            return
        }

        val guardado = CodigoBarras.guardarEnGaleria(
            requireContext(),
            imagen,
            CodigoBarras.nombreArchivo(producto.nombre, codigo)
        )
        imagen.recycle()

        Toast.makeText(
            requireContext(),
            if (guardado) R.string.codigo_barras_guardado else R.string.codigo_barras_error,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        dialogoCodigo?.dismiss()
        dialogoCodigo = null
        super.onDestroyView()
        _binding = null
    }
}
