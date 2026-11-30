package com.example.qpiqueapp.ui.ventas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.venta.DetalleVenta
import com.example.qpiqueapp.request.ApiClient
import java.util.ArrayList

class DetalleVentaAdapter : RecyclerView.Adapter<DetalleVentaAdapter.DetalleViewHolder>() {

    private val detalles = ArrayList<DetalleVenta>()

    fun setDetalles(nuevosDetalles: List<DetalleVenta>?) {
        detalles.clear()

        if (nuevosDetalles != null) {
            detalles.addAll(nuevosDetalles)
        }

        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DetalleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_detalleventa, parent, false)
        return DetalleViewHolder(view)
    }

    override fun onBindViewHolder(holder: DetalleViewHolder, position: Int) {
        val d = detalles[position]

        holder.tvNombre.text = d.productoNombre
        holder.tvCantidadPrecio.text = "${d.cantidad} x \$${d.precioUnitario}"

        val subtotal = d.cantidad * d.precioUnitario
        holder.tvSubtotal.text = "\$$subtotal"

        Glide.with(holder.itemView)
            .load(ApiClient.urlImagen(d.imagenUrl))
            .placeholder(R.drawable.ic_productos)
            .error(R.drawable.ic_productos)
            .into(holder.imgProducto)
    }

    override fun getItemCount(): Int = detalles.size

    inner class DetalleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val imgProducto: ImageView = itemView.findViewById(R.id.imgProducto)
        val tvNombre: TextView = itemView.findViewById(R.id.tvProductoNombre)
        val tvCantidadPrecio: TextView = itemView.findViewById(R.id.tvCantidadPrecio)
        val tvSubtotal: TextView = itemView.findViewById(R.id.tvSubtotal)
    }
}
