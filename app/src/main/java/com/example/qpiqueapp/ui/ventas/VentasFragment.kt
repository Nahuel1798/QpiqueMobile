package com.example.qpiqueapp.ui.ventas

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentVentasBinding
import com.example.qpiqueapp.modelo.venta.Ventas
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Calendar
import java.util.Date
import java.util.Locale

class VentasFragment : Fragment() {

    private var _binding: FragmentVentasBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: VentasViewModel
    private lateinit var adapter: VentasAdapter
    private lateinit var layoutManager: LinearLayoutManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVentasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel = ViewModelProvider(requireActivity())[VentasViewModel::class.java]

        setupRecycler()
        setupObservers()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        viewModel.recargar()
    }

    private fun setupRecycler() {
        adapter = VentasAdapter(
            ArrayList(),
            requireContext(),
            layoutInflater,
            object : VentasAdapter.OnItemClickListener {
                override fun onEditar(ventas: Ventas) {
                    val b = Bundle()
                    b.putSerializable("ventas", ventas)
                    NavHostFragment.findNavController(this@VentasFragment)
                        .navigate(R.id.action_nav_reflow_to_editarVentaFragment, b)
                }

                override fun onEliminar(ventas: Ventas) {
                    val b = Bundle()
                    b.putSerializable("ventas", ventas)
                    NavHostFragment.findNavController(this@VentasFragment)
                        .navigate(R.id.action_nav_reflow_to_borrarVentaFragment, b)
                }
            }
        )

        layoutManager = LinearLayoutManager(requireContext())
        binding.rvVentas.layoutManager = layoutManager
        binding.rvVentas.adapter = adapter

        binding.rvVentas.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return

                val visible = layoutManager.childCount
                val total = layoutManager.itemCount
                val first = layoutManager.findFirstVisibleItemPosition()

                if (!viewModel.isLoading() &&
                    !viewModel.isLastPage() &&
                    visible + first >= total - 2
                ) {
                    viewModel.cargarVentas()
                }
            }
        })
    }

    private fun setupObservers() {
        viewModel.ventas.observe(viewLifecycleOwner) { lista ->
            adapter.setVentas(lista)
            actualizarEstadoVacio()
        }

        viewModel.cargandoLiveData.observe(viewLifecycleOwner) { cargando ->
            val sinDatos = viewModel.ventas.value.isNullOrEmpty()
            binding.progressBar.visibility = if (cargando && sinDatos) View.VISIBLE else View.GONE
            binding.progressBarTop.visibility = if (cargando && !sinDatos) View.VISIBLE else View.GONE
            actualizarEstadoVacio()
        }

        viewModel.totalVentas.observe(viewLifecycleOwner) { total ->
            if (total != null && total > 0) {
                binding.tvTotalVentas.text = getString(R.string.total_ventas, total)
                binding.tvTotalVentas.visibility = View.VISIBLE
            } else {
                binding.tvTotalVentas.visibility = View.GONE
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrEmpty()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.filtroFecha.observe(viewLifecycleOwner) { fecha ->
            if (fecha == null) {
                binding.btnFiltrarFecha.text = getString(R.string.filtrar_fecha)
                binding.btnLimpiarFiltroFecha.visibility = View.GONE
            } else {
                val fechaFormateada = formatearFechaCorta(fecha)
                binding.btnFiltrarFecha.text = getString(R.string.fecha_filtro_formato, fechaFormateada)
                binding.btnLimpiarFiltroFecha.visibility = View.VISIBLE
            }
        }
    }

    private fun setupListeners() {
        binding.searchViewVentas.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.buscar(query)
                binding.searchViewVentas.clearFocus()
                binding.rvVentas.scrollToPosition(0)
                return true
            }

            override fun onQueryTextChange(text: String?): Boolean {
                if (text.isNullOrEmpty()) {
                    viewModel.buscar(null)
                    binding.rvVentas.scrollToPosition(0)
                }
                return true
            }
        })

        binding.btnFiltrarFecha.setOnClickListener {
            val c = Calendar.getInstance()

            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    val fecha = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                    viewModel.setFechaFiltro(fecha)
                    binding.rvVentas.scrollToPosition(0)
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.btnFiltrarHoy.setOnClickListener {
            val c = Calendar.getInstance()
            val hoy = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH) + 1,
                c.get(Calendar.DAY_OF_MONTH)
            )
            viewModel.setFechaFiltro(hoy)
            binding.rvVentas.scrollToPosition(0)
        }

        binding.btnLimpiarFiltroFecha.setOnClickListener {
            viewModel.limpiarFechaFiltro()
            binding.rvVentas.scrollToPosition(0)
        }
    }

    private fun formatearFechaCorta(fechaIso: String): String {
        return try {
            val sdfEntrada = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date: Date = sdfEntrada.parse(fechaIso) ?: return fechaIso
            val sdfSalida = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdfSalida.format(date)
        } catch (_: Exception) {
            fechaIso
        }
    }

    private fun actualizarEstadoVacio() {
        val sinDatos = viewModel.ventas.value.isNullOrEmpty() && !viewModel.isLoading()
        binding.layoutEmptyState.visibility = if (sinDatos) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
