package com.example.qpiqueapp.ui.ventas

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.venta.Ventas
import com.example.qpiqueapp.request.ApiClient
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Locale

class VentasAdapter(
    ventas: List<Ventas>,
    context: Context,
    inflater: LayoutInflater,
    private val listener: OnItemClickListener?
) : RecyclerView.Adapter<VentasAdapter.VentaViewHolder>() {

    interface OnItemClickListener {
        fun onEditar(ventas: Ventas)
        fun onEliminar(ventas: Ventas)
    }

    private val ventas = ArrayList<Ventas>()
    private val context = context
    private val inflater = inflater
    private var esAdmin: Boolean

    init {
        this.ventas.addAll(ventas)

        val rol = ApiClient.leerRol(context)
        esAdmin = rol.contains("Administrador", ignoreCase = true)
    }

    fun setVentas(nuevasVentas: List<Ventas>) {
        ventas.clear()
        ventas.addAll(nuevasVentas)
        notifyDataSetChanged()
    }

    fun addVentas(nuevasVentas: List<Ventas>?) {
        if (nuevasVentas.isNullOrEmpty()) return

        val start = ventas.size
        ventas.addAll(nuevasVentas)
        notifyItemRangeInserted(start, nuevasVentas.size)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VentaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ventas, parent, false)
        return VentaViewHolder(view)
    }

    override fun onBindViewHolder(holder: VentaViewHolder, position: Int) {
        val venta = ventas[position]

        holder.tvVentaId.text = "Venta #" + venta.id
        holder.tvVentaTotal.text = "\$ " + venta.total
        holder.tvVentaFecha.text = formatearFechaHora(venta.fecha)
        holder.tvNombreUsuario.text = "Vendido por: " + venta.usuarioNombre
        holder.tvNombreCliente.text = "Cliente: " + venta.clienteNombre

        // Cargar detalles de la venta
        holder.detalleAdapter.setDetalles(venta.detalleVentas)

        holder.btnEliminar.visibility = if (esAdmin) View.VISIBLE else View.GONE
        holder.btnEditar.setOnClickListener {
            listener?.onEditar(venta)
        }
        holder.btnEliminar.setOnClickListener {
            listener?.onEliminar(venta)
        }
    }

    override fun getItemCount(): Int = ventas.size

    inner class VentaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvVentaId: TextView = itemView.findViewById(R.id.tvVentaId)
        val tvVentaTotal: TextView = itemView.findViewById(R.id.tvVentaTotal)
        val tvVentaFecha: TextView = itemView.findViewById(R.id.tvVentaFecha)
        val tvNombreUsuario: TextView = itemView.findViewById(R.id.tvUsuarioNombre)
        val tvNombreCliente: TextView = itemView.findViewById(R.id.tvClienteNombre)
        val rvDetalle: RecyclerView = itemView.findViewById(R.id.rvDetalleVenta)
        val btnEditar: Button = itemView.findViewById(R.id.btnVerDetalle)
        val btnEliminar: Button = itemView.findViewById(R.id.btnBorrarVenta)
        val detalleAdapter: DetalleVentaAdapter

        init {
            // Recycler interno
            detalleAdapter = DetalleVentaAdapter()
            rvDetalle.layoutManager = LinearLayoutManager(itemView.context)
            rvDetalle.adapter = detalleAdapter
            rvDetalle.isNestedScrollingEnabled = false
            rvDetalle.setHasFixedSize(false)
        }
    }

    // Formatear fecha y hora
    private fun formatearFechaHora(fechaIso: String?): String {
        if (fechaIso.isNullOrEmpty()) return "-"

        return try {
            val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date: Date = iso.parse(fechaIso) ?: return fechaIso

            val salida = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            salida.format(date)
        } catch (e: Exception) {
            fechaIso
        }
    }
}
