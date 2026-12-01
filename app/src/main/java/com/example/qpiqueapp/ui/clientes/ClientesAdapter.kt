package com.example.qpiqueapp.ui.clientes

import android.content.Context
import android.content.Intent
import android.net.Uri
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
    private val context: Context,
    private val listener: OnItemClickListener,
    private val clienteSeleccionadoListener: OnClienteSeleccionadoListener,
    private val modoSeleccion: Boolean
) : RecyclerView.Adapter<ClientesAdapter.ClientesViewHolder>() {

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
        val cliente = listaClientes?.getOrNull(position) ?: return

        val nombreCompleto = listOfNotNull(cliente.nombre?.trim(), cliente.apellido?.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifEmpty { "Cliente #${cliente.id}" }

        holder.tvNombre.text = nombreCompleto
        holder.tvClienteId.text = context.getString(R.string.cliente_num, cliente.id)

        // Iniciales para el avatar
        val inicialNombre = cliente.nombre?.trim()?.firstOrNull()?.uppercaseChar()?.toString().orEmpty()
        val inicialApellido = cliente.apellido?.trim()?.firstOrNull()?.uppercaseChar()?.toString().orEmpty()
        val iniciales = (inicialNombre + inicialApellido).ifEmpty {
            cliente.nombre?.trim()?.take(2)?.uppercase().orEmpty().ifEmpty { "C" }
        }
        holder.tvIniciales.text = iniciales

        // Teléfono
        if (cliente.telefono.isNullOrBlank()) {
            holder.tvTelefono.text = context.getString(R.string.sin_telefono)
            holder.tvTelefono.setTextColor(context.getColor(R.color.on_surface_variant))
            holder.layoutTelefono.isClickable = false
        } else {
            val tel = cliente.telefono!!.trim()
            holder.tvTelefono.text = tel
            holder.tvTelefono.setTextColor(context.getColor(R.color.on_surface))
            holder.layoutTelefono.isClickable = true
            holder.layoutTelefono.setOnClickListener {
                try {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel"))
                    context.startActivity(intent)
                } catch (_: Exception) {}
            }
        }

        // Email
        if (cliente.email.isNullOrBlank()) {
            holder.tvEmail.text = context.getString(R.string.sin_email)
            holder.tvEmail.setTextColor(context.getColor(R.color.on_surface_variant))
            holder.layoutEmail.isClickable = false
        } else {
            val correo = cliente.email!!.trim()
            holder.tvEmail.text = correo
            holder.tvEmail.setTextColor(context.getColor(R.color.on_surface))
            holder.layoutEmail.isClickable = true
            holder.layoutEmail.setOnClickListener {
                try {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$correo"))
                    context.startActivity(intent)
                } catch (_: Exception) {}
            }
        }

        if (modoSeleccion) {
            holder.btnSeleccionar.visibility = View.VISIBLE
            holder.layoutAcciones.visibility = View.GONE

            val accionSeleccion = View.OnClickListener {
                clienteSeleccionadoListener.onClienteSeleccionado(cliente)
            }
            holder.btnSeleccionar.setOnClickListener(accionSeleccion)
            holder.itemView.setOnClickListener(accionSeleccion)
        } else {
            holder.btnSeleccionar.visibility = View.GONE
            holder.layoutAcciones.visibility = View.VISIBLE

            holder.btnEditar.setOnClickListener { listener.onEditar(cliente) }
            holder.btnEliminar.setOnClickListener { listener.onEliminar(cliente) }
            holder.itemView.setOnClickListener { listener.onEditar(cliente) }
        }
    }

    override fun getItemCount(): Int = listaClientes?.size ?: 0

    class ClientesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvIniciales: TextView = itemView.findViewById(R.id.tvIniciales)
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvClienteId: TextView = itemView.findViewById(R.id.tvClienteId)
        val layoutAcciones: View = itemView.findViewById(R.id.layoutAcciones)
        val btnEditar: ImageView = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: ImageView = itemView.findViewById(R.id.btnEliminar)
        val btnSeleccionar: Button = itemView.findViewById(R.id.btnSeleccionarCliente)
        val layoutTelefono: View = itemView.findViewById(R.id.layoutTelefono)
        val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)
        val layoutEmail: View = itemView.findViewById(R.id.layoutEmail)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
    }

    fun setClientes(listaClientes: List<Clientes>?) {
        this.listaClientes = listaClientes
        notifyDataSetChanged()
    }
}
