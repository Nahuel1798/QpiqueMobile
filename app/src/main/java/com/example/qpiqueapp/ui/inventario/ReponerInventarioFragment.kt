package com.example.qpiqueapp.ui.inventario

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.DialogReponerStockBinding
import com.example.qpiqueapp.databinding.FragmentReponerInventarioBinding
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.ui.inventario.ReponerInventarioViewModel.FiltroStock
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ReponerInventarioFragment : Fragment() {

    private var _binding: FragmentReponerInventarioBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: ReponerInventarioViewModel
    private lateinit var adapter: ReponerInventarioAdapter

    private var dialogoReponer: AlertDialog? = null
    private var productoPendienteId: Int? = null
    private var dialogoAutomaticoMostrado = false
    private var primeraCarga = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReponerInventarioBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[ReponerInventarioViewModel::class.java]

        productoPendienteId = arguments?.getInt(ARG_PRODUCTO_ID, -1)?.takeIf { it > 0 }

        configurarRecycler()
        configurarBuscador()
        configurarFiltros()
        observarViewModel()

        binding.btnReintentarReponer.setOnClickListener { vm.cargar(forzar = true) }

        vm.cargar()

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        // Al volver a esta pantalla refrescamos para no mostrar stock viejo.
        if (primeraCarga) {
            primeraCarga = false
        } else {
            vm.cargar(forzar = true)
        }
    }

    private fun configurarRecycler() {
        adapter = ReponerInventarioAdapter(
            requireContext(),
            layoutInflater,
            object : ReponerInventarioAdapter.OnReponerClickListener {
                override fun onReponer(producto: Productos) {
                    mostrarDialogoReponer(producto)
                }
            }
        )

        binding.rvReponer.layoutManager = LinearLayoutManager(requireContext())
        binding.rvReponer.adapter = adapter
    }

    private fun configurarBuscador() {
        binding.searchViewReponer.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                vm.buscar(query)
                binding.searchViewReponer.clearFocus()
                binding.rvReponer.scrollToPosition(0)
                return true
            }

            override fun onQueryTextChange(text: String?): Boolean {
                if (text.isNullOrEmpty()) {
                    vm.buscar(null)
                    binding.rvReponer.scrollToPosition(0)
                }
                return true
            }
        })
    }

    private fun configurarFiltros() {
        binding.chipGroupFiltros.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipSinStock -> vm.seleccionarFiltro(FiltroStock.SIN_STOCK)
                R.id.chipStockBajo -> vm.seleccionarFiltro(FiltroStock.STOCK_BAJO)
                else -> vm.seleccionarFiltro(FiltroStock.TODOS)
            }
        }
    }

    private fun observarViewModel() {
        vm.productos.observe(viewLifecycleOwner) { lista ->
            adapter.setProductos(lista)
            actualizarEstadoVacio()
            enfocarProductoPendiente(lista)
        }

        vm.cargando.observe(viewLifecycleOwner) { cargando ->
            val activo = cargando == true
            val sinDatos = vm.productos.value.isNullOrEmpty()
            binding.progressReponer.visibility = if (activo && sinDatos) View.VISIBLE else View.GONE
            binding.progressReponerTop.visibility = if (activo && !sinDatos) View.VISIBLE else View.GONE
            actualizarEstadoVacio()
        }

        vm.totalReponer.observe(viewLifecycleOwner) {
            actualizarResumen()
        }

        vm.totalSinStock.observe(viewLifecycleOwner) {
            actualizarResumen()
        }

        vm.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrEmpty()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
            }
            actualizarEstadoVacio()
            actualizarResumen()
        }

        vm.mensaje.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrEmpty()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
                vm.mensajeConsumido()
            }
        }

        vm.reponiendoId.observe(viewLifecycleOwner) { id ->
            adapter.setReponiendo(id)
        }
    }

    private fun actualizarResumen() {
        val porReponer = vm.totalReponer.value ?: 0
        val sinStock = vm.totalSinStock.value ?: 0
        val hayError = !vm.error.value.isNullOrEmpty()

        binding.tvResumen.visibility = if (hayError) View.GONE else View.VISIBLE
        binding.tvResumen.text = if (porReponer == 0) {
            getString(R.string.reponer_resumen_ok)
        } else {
            getString(R.string.reponer_resumen, porReponer, sinStock)
        }
    }

    private fun actualizarEstadoVacio() {
        val vacio = vm.productos.value.isNullOrEmpty() && vm.cargando.value != true
        binding.layoutEmptyReponer.visibility = if (vacio) View.VISIBLE else View.GONE

        if (!vacio) return

        val mensajeError = vm.error.value
        if (!mensajeError.isNullOrEmpty()) {
            binding.tvEmptyTitulo.text = getString(R.string.reponer_error_titulo)
            binding.tvEmptySub.text = mensajeError
            binding.btnReintentarReponer.visibility = View.VISIBLE
            return
        }

        binding.btnReintentarReponer.visibility = View.GONE

        val filtroActivo = (vm.filtro.value ?: FiltroStock.TODOS) != FiltroStock.TODOS
        if (filtroActivo) {
            binding.tvEmptyTitulo.text = getString(R.string.reponer_filtro_vacio)
            binding.tvEmptySub.text = getString(R.string.reponer_filtro_vacio_sub)
        } else {
            binding.tvEmptyTitulo.text = getString(R.string.reponer_vacio)
            binding.tvEmptySub.text = getString(
                R.string.reponer_vacio_sub,
                ReponerInventarioViewModel.UMBRAL_STOCK
            )
        }
    }

    private fun enfocarProductoPendiente(lista: List<Productos>) {
        val id = productoPendienteId ?: return
        if (dialogoAutomaticoMostrado) return

        val indice = lista.indexOfFirst { it.id == id }
        if (indice < 0) return

        dialogoAutomaticoMostrado = true
        binding.rvReponer.scrollToPosition(indice)
        binding.rvReponer.post {
            if (_binding != null && isAdded) {
                mostrarDialogoReponer(lista[indice])
            }
        }
    }

    private fun mostrarDialogoReponer(producto: Productos) {
        if (dialogoReponer?.isShowing == true) return
        if (vm.reponiendoId.value != null) {
            Toast.makeText(requireContext(), R.string.reponer_espera, Toast.LENGTH_SHORT).show()
            return
        }

        val contenido = DialogReponerStockBinding.inflate(layoutInflater)
        contenido.tvProducto.text = producto.nombre.orEmpty()
        contenido.tvStockActual.text = getString(R.string.reponer_stock_actual, producto.stock)
        contenido.etCantidad.setText(CANTIDAD_POR_DEFECTO.toString())
        contenido.etCantidad.setSelection(contenido.etCantidad.text?.length ?: 0)
        actualizarNuevoStock(contenido, producto.stock)

        contenido.etCantidad.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                contenido.tilCantidad.error = null
                actualizarNuevoStock(contenido, producto.stock)
            }
        })

        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.reponer_stock_titulo)
            .setView(contenido.root)
            .setPositiveButton(R.string.inicio_reponer, null)
            .setNegativeButton(R.string.cancelar, null)
            .create()

        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val cantidad = contenido.etCantidad.text?.toString()?.trim()?.toIntOrNull()
                if (cantidad == null || cantidad <= 0) {
                    contenido.tilCantidad.error = getString(R.string.reponer_error_cantidad)
                    return@setOnClickListener
                }

                contenido.tilCantidad.error = null
                vm.reponerStock(producto, cantidad)
                dialogo.dismiss()
            }
        }
        dialogo.setOnDismissListener { dialogoReponer = null }

        dialogoReponer = dialogo
        dialogo.show()
    }

    private fun actualizarNuevoStock(contenido: DialogReponerStockBinding, stockActual: Int) {
        val cantidad = contenido.etCantidad.text?.toString()?.trim()?.toIntOrNull()
        if (cantidad != null && cantidad > 0) {
            contenido.tvNuevoStock.text =
                getString(R.string.reponer_nuevo_stock, stockActual + cantidad)
        } else {
            contenido.tvNuevoStock.text = getString(R.string.reponer_cantidad_ayuda)
        }
    }

    override fun onDestroyView() {
        dialogoReponer?.dismiss()
        dialogoReponer = null
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_PRODUCTO_ID = "productoId"
        private const val CANTIDAD_POR_DEFECTO = 10
    }
}
