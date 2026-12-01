package com.example.qpiqueapp.ui.productos

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.DialogCodigoBarrasBinding
import com.example.qpiqueapp.databinding.FragmentProductosBinding
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.request.ApiClient
import com.example.qpiqueapp.util.CodigoBarras
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProductosFragment : Fragment() {

    private var _binding: FragmentProductosBinding? = null
    private val binding get() = _binding!!
    private lateinit var vm: ProductosViewModel
    private lateinit var adapter: ProductosAdapter
    private lateinit var carritoVM: CarritoViewModel
    private var dialogoCodigo: AlertDialog? = null
    private var productoCodigoPendiente: Productos? = null

    private val solicitarPermisoGuardar: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            val producto = productoCodigoPendiente
            if (concedido && producto != null) {
                guardarCodigoEnGaleria(producto)
            } else if (!concedido) {
                Toast.makeText(requireContext(), R.string.codigo_barras_permiso, Toast.LENGTH_LONG).show()
            }
            productoCodigoPendiente = null
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductosBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[ProductosViewModel::class.java]
        carritoVM = ViewModelProvider(requireActivity())[CarritoViewModel::class.java]

        configurarRecycler()
        observarViewModel()
        configurarBuscador()
        configurarBotones()

        vm.cargarCategorias()
        vm.cargarInicial()

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        // Asegurar que si hubo cambios en productos (crear/editar/borrar) se refresquen
        if (vm.listaProductos.value.isNullOrEmpty()) {
            vm.cargarInicial()
        }
    }

    private fun configurarRecycler() {
        val columnas = if (resources.getBoolean(R.bool.es_tablet)) 4 else 2
        binding.listaProductos.layoutManager = GridLayoutManager(requireContext(), columnas)

        adapter = ProductosAdapter(
            emptyList(),
            requireContext(),
            layoutInflater,
            object : ProductosAdapter.OnItemClickListener {
                override fun onEditar(producto: Productos) {
                    val b = Bundle()
                    b.putSerializable("producto", producto)
                    NavHostFragment.findNavController(this@ProductosFragment)
                        .navigate(R.id.action_nav_transform_to_editarProductoFragment, b)
                }

                override fun onEliminar(producto: Productos) {
                    val b = Bundle()
                    b.putSerializable("producto", producto)
                    NavHostFragment.findNavController(this@ProductosFragment)
                        .navigate(R.id.action_nav_transform_to_borrarFragment, b)
                }

                override fun onAgregarCarrito(producto: Productos) {
                    carritoVM.agregarProducto(producto)
                    Toast.makeText(requireContext(), R.string.producto_agregado, Toast.LENGTH_SHORT).show()
                }

                override fun onQuitarCarrito(producto: Productos) {
                    carritoVM.quitarProducto(producto)
                    Toast.makeText(requireContext(), R.string.producto_quitado, Toast.LENGTH_SHORT).show()
                }

                override fun onVerCodigoBarras(producto: Productos) {
                    mostrarDialogoCodigoBarras(producto)
                }
            }
        )

        binding.listaProductos.adapter = adapter

        binding.listaProductos.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0 && binding.fabNuevoProducto.isExtended) {
                    binding.fabNuevoProducto.shrink()
                } else if (dy < 0 && !binding.fabNuevoProducto.isExtended) {
                    binding.fabNuevoProducto.extend()
                }

                if (!rv.canScrollVertically(1)) {
                    vm.cargarMas()
                }
            }
        })
    }

    private fun observarViewModel() {
        vm.listaProductos.observe(viewLifecycleOwner) { lista ->
            adapter.setProductos(lista)
            actualizarEstadoVacio()
        }

        vm.cargando.observe(viewLifecycleOwner) { cargando ->
            val sinDatos = vm.listaProductos.value.isNullOrEmpty()
            binding.progressProductos.visibility = if (cargando && sinDatos) View.VISIBLE else View.GONE
            binding.progressProductosTop.visibility = if (cargando && !sinDatos) View.VISIBLE else View.GONE
            actualizarEstadoVacio()
        }

        vm.total.observe(viewLifecycleOwner) { total ->
            if (total != null && total > 0) {
                binding.tvTotalProductos.text = getString(R.string.total_productos, total)
                binding.tvTotalProductos.visibility = View.VISIBLE
            } else {
                binding.tvTotalProductos.visibility = View.GONE
            }
        }

        vm.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrEmpty()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
            }
        }

        vm.categorias.observe(viewLifecycleOwner) { categorias ->
            val chipGroup = binding.chipGroupCategorias
            chipGroup.removeAllViews()

            val categoriaSeleccionada = vm.categoriaSeleccionadaId.value

            categorias.forEach { cat ->
                val chip = com.google.android.material.chip.Chip(requireContext()).apply {
                    text = cat.nombre
                    isCheckable = true
                    isClickable = true
                    id = View.generateViewId()

                    val matchesSelection = if (cat.id == 0) {
                        categoriaSeleccionada == null
                    } else {
                        categoriaSeleccionada == cat.id
                    }
                    isChecked = matchesSelection

                    setOnClickListener {
                        val nuevoId = if (cat.id == 0) null else cat.id
                        vm.seleccionarCategoria(nuevoId)
                        binding.listaProductos.scrollToPosition(0)
                    }
                }
                chipGroup.addView(chip)
            }
        }

        carritoVM.carrito.observe(viewLifecycleOwner) { lista ->
            val cantidad = carritoVM.getCantidadItems()
            binding.tvContadorCarrito.let {
                it.text = cantidad.toString()
                it.visibility = if (cantidad > 0) View.VISIBLE else View.GONE
            }

            val ids = lista.map { it.id }.toSet()
            adapter.setProductosAgregados(ids)
        }
    }

    private fun actualizarEstadoVacio() {
        val sinDatos = vm.listaProductos.value.isNullOrEmpty() && vm.cargando.value != true
        binding.layoutEmptyState.visibility = if (sinDatos) View.VISIBLE else View.GONE
    }

    private fun configurarBuscador() {
        binding.searchViewProductos.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?): Boolean {
                vm.buscar(q)
                binding.searchViewProductos.clearFocus()
                binding.listaProductos.scrollToPosition(0)
                return true
            }

            override fun onQueryTextChange(t: String?): Boolean {
                if (t.isNullOrEmpty()) {
                    vm.buscar(null)
                    binding.listaProductos.scrollToPosition(0)
                }
                return true
            }
        })
    }

    private fun configurarBotones() {
        val rol = ApiClient.leerRol(requireContext())
        val esAdmin = rol.contains("Administrador", ignoreCase = true)
        binding.fabNuevoProducto.visibility = if (esAdmin) View.VISIBLE else View.GONE

        binding.fabNuevoProducto.setOnClickListener {
            NavHostFragment.findNavController(this)
                .navigate(R.id.action_nav_transform_to_crearProductoFragment)
        }

        binding.fabCarrito.setOnClickListener {
            NavHostFragment.findNavController(this)
                .navigate(R.id.action_nav_transform_to_carritoFragment)
        }
    }

    private fun mostrarDialogoCodigoBarras(producto: Productos) {
        if (dialogoCodigo?.isShowing == true) return

        val codigo = CodigoBarras.codigoProducto(producto.id)
        val imagen = if (codigo.isEmpty()) null else CodigoBarras.generarImagen(codigo, producto.nombre)
        if (imagen == null) {
            Toast.makeText(requireContext(), R.string.codigo_barras_error, Toast.LENGTH_LONG).show()
            return
        }

        val contenido = DialogCodigoBarrasBinding.inflate(layoutInflater)
        contenido.tvNombreProducto.text = producto.nombre.orEmpty()
        contenido.tvCodigo.text = getString(R.string.codigo_code128, codigo)
        contenido.ivCodigoBarras.setImageBitmap(imagen)

        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.codigo_barras_producto)
            .setView(contenido.root)
            .setPositiveButton(R.string.guardar_imagen, null)
            .setNegativeButton(R.string.listo, null)
            .create()

        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                guardarCodigo(producto)
            }
            dialogo.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
                dialogo.dismiss()
            }
        }
        dialogo.setOnDismissListener { dialogoCodigo = null }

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
            productoCodigoPendiente = producto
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
