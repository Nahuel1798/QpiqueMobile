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
import java.util.ArrayList
import java.util.Calendar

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
        // ViewModel del Fragment
        viewModel = ViewModelProvider(requireActivity())[VentasViewModel::class.java]

        setupRecycler()
        setupObservers()
        setupListeners()

        // carga inicial
        if (viewModel.ventas.value.isNullOrEmpty()) {
            viewModel.cargarVentas()
        }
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
            binding.progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            actualizarEstadoVacio()
        }

        viewModel.error.observe(viewLifecycleOwner) { mensaje ->
            if (!mensaje.isNullOrEmpty()) {
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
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
                }
                return true
            }
        })

        binding.btnFiltrarFecha.setOnClickListener {
            val c = Calendar.getInstance()

            DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    val fecha = String.format("%04d-%02d-%02d", y, m + 1, d)
                    viewModel.setFechaFiltro(fecha)
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        viewModel.filtroFecha.observe(viewLifecycleOwner) { fecha ->
            binding.btnLimpiarFiltroFecha.visibility =
                if (fecha == null) View.GONE else View.VISIBLE
        }

        binding.btnLimpiarFiltroFecha.setOnClickListener {
            viewModel.limpiarFechaFiltro()
            binding.rvVentas.scrollToPosition(0)
        }
    }

    private fun actualizarEstadoVacio() {
        binding.emptyState.visibility =
            if (viewModel.ventas.value.isNullOrEmpty() && viewModel.isLoading().not()) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
