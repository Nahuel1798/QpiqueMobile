package com.example.qpiqueapp.ui.ventas

import android.content.ContentValues
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.ItemDetalleVentaEditarBinding
import com.example.qpiqueapp.modelo.venta.DetalleVenta
import com.example.qpiqueapp.request.ApiClient

class EditarVentaAdapter(
    private val detalles: MutableList<DetalleVenta>,
    private val listener: OnDetalleChangeListener
) : RecyclerView.Adapter<EditarVentaAdapter.ViewHolder>() {

    interface OnDetalleChangeListener {
        fun onCantidadChange()
        fun onEliminar(detalle: DetalleVenta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDetalleVentaEditarBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val detalle = detalles[position]

        holder.binding.txtProducto.text = detalle.productoNombre
        holder.binding.txtPrecio.text = "\$ " + detalle.precioUnitario
        holder.binding.tvCantidad.text = detalle.cantidad.toString()
        holder.binding.txtStock.text = "Stock: " + detalle.stock

        val url = ApiClient.urlImagen(detalle.imagenUrl)

        Glide.with(holder.itemView)
            .load(url)
            .placeholder(R.drawable.ic_productos)
            .error(R.drawable.ic_clientes)
            .into(holder.binding.imgProducto)

        // Restar
        holder.binding.btnRestar.setOnClickListener {
            val cantidad = detalle.cantidad

            if (cantidad > 1) {
                detalle.cantidad = cantidad - 1
                holder.binding.tvCantidad.text = detalle.cantidad.toString()
                listener.onCantidadChange()
            }
        }

        // Sumar con control de stock
        holder.binding.btnSumar.setOnClickListener {
            val cantidadActual = detalle.cantidad
            val stock = detalle.stock
            val original = detalle.cantidadOriginal

            val stockEditable = stock + original

            // No me llegaba bien el stock(problema solucionado no mandaba el stock en la api)

            Log.d(
                ContentValues.TAG,
                "SUMAR -> Producto: " + detalle.productoNombre +
                    " | StockBD=$stock" +
                    " | Original=$original" +
                    " | Actual=$cantidadActual" +
                    " | Editable=$stockEditable"
            )

            if (cantidadActual < stockEditable) {
                detalle.cantidad = cantidadActual + 1
                holder.binding.tvCantidad.text = detalle.cantidad.toString()
                listener.onCantidadChange()
            } else {
                Toast.makeText(
                    holder.itemView.context,
                    "No hay más stock disponible",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Eliminar
        holder.binding.btnEliminar.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                listener.onEliminar(detalles[pos])
            }
        }
    }

    override fun getItemCount(): Int = detalles.size

    inner class ViewHolder(val binding: ItemDetalleVentaEditarBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun actualizarLista(nueva: List<DetalleVenta>) {
        detalles.clear()
        detalles.addAll(nueva)
        notifyDataSetChanged()
    }
}
