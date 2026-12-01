package com.example.qpiqueapp.ui.ventas

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.venta.MetodoPago
import com.example.qpiqueapp.modelo.venta.Ventas
import com.example.qpiqueapp.request.ApiClient
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.Locale

class VentasAdapter(
    ventas: List<Ventas>,
    private val context: Context,
    private val inflater: LayoutInflater,
    private val listener: OnItemClickListener?
) : RecyclerView.Adapter<VentasAdapter.VentaViewHolder>() {

    interface OnItemClickListener {
        fun onEditar(ventas: Ventas)
        fun onEliminar(ventas: Ventas)
    }

    private val ventas = ArrayList<Ventas>()
    private var esAdmin: Boolean
    private val expandedIds = mutableSetOf<Int>()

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
        val view = inflater.inflate(R.layout.item_ventas, parent, false)
        return VentaViewHolder(view)
    }

    override fun onBindViewHolder(holder: VentaViewHolder, position: Int) {
        val venta = ventas.getOrNull(position) ?: return

        holder.tvVentaId.text = "Venta #${venta.id}"
        holder.tvVentaTotal.text = String.format(Locale.US, "$ %.2f", venta.total)
        holder.tvVentaFecha.text = formatearFechaHora(venta.fecha)
        holder.tvNombreUsuario.text = "Vendido por: ${venta.usuarioNombre ?: "Mostrador"}"
        holder.tvNombreCliente.text = "Cliente: ${venta.clienteNombre ?: "Consumidor final"}"
        holder.tvMetodoPago.text = context.getString(
            R.string.metodo_pago_venta,
            formatearMetodoPago(venta.metodoPago)
        )

        // Cargar detalles de productos
        holder.detalleAdapter.setDetalles(venta.detalleVentas)

        val cantidadItems = venta.detalleVentas.size
        if (cantidadItems == 0) {
            holder.tvCantidadProductos.text = context.getString(R.string.sin_articulos_en_venta)
            holder.imgExpand.visibility = View.GONE
            holder.btnToggleDetalle.isClickable = false
            holder.rvDetalle.visibility = View.GONE
        } else {
            holder.tvCantidadProductos.text = if (cantidadItems == 1) {
                context.getString(R.string.un_articulo_en_venta)
            } else {
                context.getString(R.string.articulos_en_venta, cantidadItems)
            }
            holder.imgExpand.visibility = View.VISIBLE
            holder.btnToggleDetalle.isClickable = true

            val isExpanded = expandedIds.contains(venta.id)
            holder.rvDetalle.visibility = if (isExpanded) View.VISIBLE else View.GONE
            holder.imgExpand.setImageResource(
                if (isExpanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more
            )

            val toggleListener = View.OnClickListener {
                val pos = holder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    if (expandedIds.contains(venta.id)) {
                        expandedIds.remove(venta.id)
                    } else {
                        expandedIds.add(venta.id)
                    }
                    notifyItemChanged(pos)
                }
            }
            holder.btnToggleDetalle.setOnClickListener(toggleListener)
        }

        holder.btnEliminar.visibility = if (esAdmin) View.VISIBLE else View.GONE
        holder.btnEditar.setOnClickListener {
            listener?.onEditar(venta)
        }
        holder.btnEliminar.setOnClickListener {
            listener?.onEliminar(venta)
        }
    }

    override fun getItemCount(): Int = ventas.size

    class VentaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvVentaId: TextView = itemView.findViewById(R.id.tvVentaId)
        val tvVentaTotal: TextView = itemView.findViewById(R.id.tvVentaTotal)
        val tvVentaFecha: TextView = itemView.findViewById(R.id.tvVentaFecha)
        val tvNombreUsuario: TextView = itemView.findViewById(R.id.tvUsuarioNombre)
        val tvNombreCliente: TextView = itemView.findViewById(R.id.tvClienteNombre)
        val tvMetodoPago: TextView = itemView.findViewById(R.id.tvMetodoPago)
        val btnToggleDetalle: View = itemView.findViewById(R.id.btnToggleDetalle)
        val tvCantidadProductos: TextView = itemView.findViewById(R.id.tvCantidadProductos)
        val imgExpand: ImageView = itemView.findViewById(R.id.imgExpand)
        val rvDetalle: RecyclerView = itemView.findViewById(R.id.rvDetalleVenta)
        val btnEditar: Button = itemView.findViewById(R.id.btnVerDetalle)
        val btnEliminar: Button = itemView.findViewById(R.id.btnBorrarVenta)
        val detalleAdapter: DetalleVentaAdapter = DetalleVentaAdapter()

        init {
            rvDetalle.layoutManager = LinearLayoutManager(itemView.context)
            rvDetalle.adapter = detalleAdapter
            rvDetalle.isNestedScrollingEnabled = false
        }
    }

    private fun formatearMetodoPago(metodoPago: String?): String {
        return when (MetodoPago.normalizar(metodoPago)) {
            MetodoPago.MERCADO_PAGO -> context.getString(R.string.metodo_pago_mercadopago)
            MetodoPago.TARJETA -> context.getString(R.string.metodo_pago_tarjeta)
            else -> context.getString(R.string.metodo_pago_efectivo)
        }
    }

    private fun formatearFechaHora(fechaIso: String?): String {
        if (fechaIso.isNullOrEmpty()) return "-"

        return try {
            val iso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val date: Date = iso.parse(fechaIso) ?: return fechaIso

            val salida = SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault())
            salida.format(date)
        } catch (_: Exception) {
            fechaIso
        }
    }
}
