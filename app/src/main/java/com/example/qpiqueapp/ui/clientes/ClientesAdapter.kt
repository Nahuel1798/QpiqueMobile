package com.example.qpiqueapp.ui.clientes

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.clientes.Clientes

class ClientesAdapter(
    private var listaClientes: List<Clientes>?,
    context: Context,
    private val listener: OnItemClickListener,
    private val clienteSeleccionadoListener: OnClienteSeleccionadoListener,
    private val modoSeleccion: Boolean
) : RecyclerView.Adapter<ClientesAdapter.ClientesViewHolder>() {

    private var selectedPosition = -1

    interface OnItemClickListener {
        fun onEditar(cliente: Clientes)
        fun onEliminar(cliente: Clientes)
    }

    fun interface OnClienteSeleccionadoListener {
        fun onClienteSeleccionado(cliente: Clientes)
    }

    private val layoutInflater: LayoutInflater = LayoutInflater.from(context)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientesViewHolder {
        val itemView = layoutInflater.inflate(R.layout.item_clientes, parent, false)
        return ClientesViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ClientesViewHolder, position: Int) {
        val cliente = listaClientes!![position]

        val telefonoFomateado = String.format("Telefono: " + cliente.telefono)
        val emailFomateado = String.format("Email: " + cliente.email)

        holder.tvNombre.text = cliente.nombre
        holder.tvApellido.text = cliente.apellido
        holder.tvTelefono.text = telefonoFomateado
        holder.tvEmail.text = emailFomateado

        if (modoSeleccion) {
            holder.btnSeleccionar.visibility = View.VISIBLE
            holder.btnEditar.visibility = View.GONE
            holder.btnEliminar.visibility = View.GONE

            holder.btnSeleccionar.setOnClickListener {
                clienteSeleccionadoListener.onClienteSeleccionado(cliente)
            }
        } else {
            holder.btnSeleccionar.visibility = View.GONE
            holder.btnEditar.visibility = View.VISIBLE
            holder.btnEliminar.visibility = View.VISIBLE

            holder.btnEditar.setOnClickListener { listener.onEditar(cliente) }
            holder.btnEliminar.setOnClickListener { listener.onEliminar(cliente) }
        }
    }

    override fun getItemCount(): Int = listaClientes?.size ?: 0

    inner class ClientesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvApellido: TextView = itemView.findViewById(R.id.tvApellido)
        val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        val btnEditar: ImageView = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: ImageView = itemView.findViewById(R.id.btnEliminar)
        val btnSeleccionar: Button = itemView.findViewById(R.id.btnSeleccionarCliente)
    }

    fun setClientes(listaClientes: List<Clientes>?) {
        this.listaClientes = listaClientes
        selectedPosition = -1
        notifyDataSetChanged()
    }
}
