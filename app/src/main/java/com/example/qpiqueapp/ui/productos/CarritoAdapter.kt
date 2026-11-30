package com.example.qpiqueapp.ui.productos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.request.ApiClient
import com.google.android.material.button.MaterialButton

class CarritoAdapter(
    productos: List<Productos>?,
    listener: OnEliminarClick?
) : RecyclerView.Adapter<CarritoAdapter.ViewHolder>() {

    interface OnEliminarClick {
        fun onEliminar(producto: Productos)
        fun onCantidadCambiada()
    }

    private var lista = productos
    private val listener = listener

    fun setLista(lista: List<Productos>?) {
        this.lista = lista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_carrito, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pro = lista!![position]

        holder.nombre.text = pro.nombre
        holder.cantidad.text =
            holder.itemView.context.getString(R.string.formato_cantidad, pro.cantidad)
        holder.stock.text =
            holder.itemView.context.getString(R.string.formato_stock, pro.stock)

        val url = ApiClient.urlImagen(pro.imagenUrl)

        Glide.with(holder.itemView.context)
            .load(url)
            .placeholder(R.drawable.ic_productos)
            .error(R.drawable.ic_productos)
            .into(holder.imagen)

        if (listener != null) {
            holder.btnEliminar.setOnClickListener { listener.onEliminar(pro) }

            holder.btnSumar.setOnClickListener {
                val pos = holder.adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val p = lista!![pos]
                    if (p.cantidad < p.stock) {
                        p.cantidad = p.cantidad + 1
                        notifyItemChanged(pos)
                        listener.onCantidadCambiada()
                    }
                }
            }

            holder.btnRestar.setOnClickListener {
                val pos = holder.adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val p = lista!![pos]
                    if (p.cantidad > 1) {
                        p.cantidad = p.cantidad - 1
                        notifyItemChanged(pos)
                        listener.onCantidadCambiada()
                    }
                }
            }
        } else {
            holder.btnEliminar.visibility = View.GONE
            holder.btnSumar.visibility = View.GONE
            holder.btnRestar.visibility = View.GONE
        }

        holder.btnRestar.isEnabled = pro.cantidad > 1

        val subtotal = pro.precio * pro.cantidad
        holder.precio.text =
            holder.itemView.context.getString(R.string.formato_importe, subtotal)
    }

    override fun getItemCount(): Int = lista?.size ?: 0

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nombre: TextView = itemView.findViewById(R.id.tvNombreProducto)
        val precio: TextView = itemView.findViewById(R.id.tvPrecioUnitario)
        val cantidad: TextView = itemView.findViewById(R.id.tvCantidad)
        val stock: TextView = itemView.findViewById(R.id.tvStock)
        val btnSumar: ImageButton = itemView.findViewById(R.id.btnSumar)
        val btnRestar: ImageButton = itemView.findViewById(R.id.btnRestar)
        val btnEliminar: MaterialButton = itemView.findViewById(R.id.btnEliminarItem)
        val imagen: ImageView = itemView.findViewById(R.id.imgProducto)
    }
}
