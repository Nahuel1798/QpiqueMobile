package com.example.qpiqueapp.ui.usuarios

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.GridLayoutManager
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

        vm.cargarInicial()

        return binding.root
    }

    private fun configurarRecycler() {
        val glm = GridLayoutManager(requireContext(), 2)
        binding.listaUsuarios.layoutManager = glm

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
        vm.usuarios.observe(viewLifecycleOwner, adapter::setUsuarios)

        vm.mensaje.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                vm.mensajeConsumido()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
