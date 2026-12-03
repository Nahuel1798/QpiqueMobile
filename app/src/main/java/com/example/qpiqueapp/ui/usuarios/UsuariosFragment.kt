package com.example.qpiqueapp.ui.usuarios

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
import com.example.qpiqueapp.databinding.FragmentUsuariosBinding
import com.example.qpiqueapp.modelo.perfil.PerfilDto

class UsuariosFragment : Fragment() {

    private var _binding: FragmentUsuariosBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: UsuariosViewModel
    private lateinit var adapter: UsuariosAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsuariosBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(requireActivity())[UsuariosViewModel::class.java]

        configurarRecycler()
        configurarBusqueda()
        observarViewModel()

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        // Refresca al volver de editar/eliminar un usuario.
        vm.recargar()
    }

    private fun configurarRecycler() {
        binding.listaUsuarios.layoutManager = LinearLayoutManager(requireContext())

        adapter = UsuariosAdapter(
            ArrayList(),
            requireContext(),
            LayoutInflater.from(requireContext()),
            object : UsuariosAdapter.OnItemClickListener {
                override fun onEditar(usuario: PerfilDto) {
                    val b = Bundle()
                    b.putString("usuarioId", usuario.id)
                    NavHostFragment.findNavController(this@UsuariosFragment)
                        .navigate(
                            R.id.action_usuariosFragment2_to_editarUsuarioFragment,
                            b
                        )
                }

                override fun onEliminar(usuario: PerfilDto) {
                    val b = Bundle()
                    b.putSerializable("usuario", usuario)
                    NavHostFragment.findNavController(this@UsuariosFragment)
                        .navigate(
                            R.id.action_usuariosFragment2_to_eliminarUsuarioFragment,
                            b
                        )
                }
            }
        )

        binding.listaUsuarios.adapter = adapter

        binding.listaUsuarios.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    if (!rv.canScrollVertically(1)) {
                        vm.cargarMas()
                    }
                }
            }
        )
    }

    private fun configurarBusqueda() {
        binding.searchViewUsuario.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    vm.buscar(query)
                    binding.searchViewUsuario.clearFocus()
                    binding.listaUsuarios.scrollToPosition(0)
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    if (newText.isNullOrEmpty()) {
                        vm.buscar("")
                        binding.listaUsuarios.scrollToPosition(0)
                    }
                    return true
                }
            }
        )
    }

    private fun observarViewModel() {
        vm.usuarios.observe(viewLifecycleOwner) { lista ->
            adapter.setUsuarios(lista)
            actualizarEstadoVacio()
        }

        vm.cargando.observe(viewLifecycleOwner) { cargando ->
            binding.progressBar.visibility = if (cargando) View.VISIBLE else View.GONE
            actualizarEstadoVacio()
        }

        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                vm.mensajeConsumido()
            }
        }
    }

    private fun actualizarEstadoVacio() {
        val sinDatos = vm.usuarios.value.isNullOrEmpty() && vm.cargando.value != true
        binding.emptyState.visibility = if (sinDatos) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
