package com.example.qpiqueapp.ui.ventas

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.request.ApiClient
import com.google.android.material.button.MaterialButton
import java.util.ArrayList
import java.util.HashSet

class SeleccionarProductoAdapter(
    listaProductos: List<Productos>?,
    context: Context
) : RecyclerView.Adapter<SeleccionarProductoAdapter.ViewHolder>() {

    private var listaProductos: List<Productos>? = listaProductos
    val seleccionados = ArrayList<Productos>()
    private val context = context
    private val inflater = LayoutInflater.from(context)
    private val productosAgregadosIds = HashSet<Int>()

    fun setProductos(listaProductos: List<Productos>?) {
        this.listaProductos = listaProductos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val itemView = inflater.inflate(R.layout.item_productos, parent, false)
        return ViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val producto = listaProductos?.get(position) ?: return

        holder.tvNombre.text = producto.nombre
        holder.tvDescripcion.text = producto.descripcion
        holder.tvPrecio.text = "\$ " + producto.precio
        holder.tvStock.text = "Stock: " + producto.stock

        val urlImagen = ApiClient.urlImagen(producto.imagenUrl)

        Glide.with(holder.itemView.context)
            .load(urlImagen)
            .placeholder(R.drawable.ic_productos)
            .error(R.drawable.ic_productos)
            .into(holder.imgPortada)

        // Ocultar botones admin
        holder.btnEditar.visibility = View.GONE
        holder.btnEliminar.visibility = View.GONE

        val estaSeleccionado = seleccionados.contains(producto)

        holder.btnAgregar.text = if (estaSeleccionado) "Quitar" else "Agregar"

        holder.btnAgregar.setOnClickListener {
            if (seleccionados.contains(producto)) {
                seleccionados.remove(producto)
            } else {
                seleccionados.add(producto)
            }
            notifyItemChanged(position)
        }
    }

    override fun getItemCount(): Int = listaProductos?.size ?: 0

    inner class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {

        val tvNombre: TextView = v.findViewById(R.id.tvNombre)
        val tvDescripcion: TextView = v.findViewById(R.id.tvDescripcion)
        val tvPrecio: TextView = v.findViewById(R.id.tvPrecio)
        val tvStock: TextView = v.findViewById(R.id.tvStock)
        val imgPortada: ImageView = v.findViewById(R.id.imgPortada)
        val btnEditar: ImageView = v.findViewById(R.id.btnEditar)
        val btnEliminar: ImageView = v.findViewById(R.id.btnEliminar)
        val btnAgregar: MaterialButton = v.findViewById(R.id.btnAgregarCarrito)
    }
}
