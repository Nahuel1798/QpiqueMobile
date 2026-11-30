package com.example.qpiqueapp.ui.productos

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.request.ApiClient

class ProductosAdapter(
    productos: List<Productos>?,
    context: Context,
    inflater: LayoutInflater,
    listener: OnItemClickListener?
) : RecyclerView.Adapter<ProductosAdapter.ProductosViewHolder>() {

    interface OnItemClickListener {
        fun onEditar(producto: Productos)
        fun onEliminar(producto: Productos)
        fun onAgregarCarrito(producto: Productos)
        fun onQuitarCarrito(producto: Productos)
    }

    private var listaProductos = productos
    private val context = context
    private val inflater = LayoutInflater.from(context)
    private val productosAgregadosIds = mutableSetOf<Int>()
    private val listener = listener
    private var esAdmin: Boolean

    init {
        val rol = ApiClient.leerRol(context)
        esAdmin = rol.contains("Administrador", ignoreCase = true)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductosViewHolder {
        val itemView = inflater.inflate(R.layout.item_productos, parent, false)
        return ProductosViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ProductosViewHolder, position: Int) {
        val producto = listaProductos!![position]

        // Configurar los datos en las vistas
        holder.tvNombre.text = producto.nombre
        holder.tvDescripcion.text = producto.descripcion
        // Formatear el precio
        val precioFormateado = "\$ %.2f".format(producto.precio)
        holder.tvPrecio.text = precioFormateado
        // Formatear el stock
        val stock = producto.stock
        if (stock <= 0) {
            holder.tvStock.text = context.getString(R.string.sin_stock)
            holder.tvStock.setTextColor(ContextCompat.getColor(context, R.color.red))
            holder.btnAgregarCarrito.isEnabled = false
            holder.btnAgregarCarrito.alpha = 0.5f
        } else if (stock <= 5) {
            holder.tvStock.text = context.getString(R.string.stock_bajo, stock)
            holder.tvStock.setTextColor(ContextCompat.getColor(context, R.color.orange))
            holder.btnAgregarCarrito.isEnabled = true
            holder.btnAgregarCarrito.alpha = 1f
        } else {
            holder.tvStock.text = context.getString(R.string.stock_formato, stock)
            holder.tvStock.setTextColor(ContextCompat.getColor(context, R.color.green))
            holder.btnAgregarCarrito.isEnabled = true
            holder.btnAgregarCarrito.alpha = 1f
        }

        // Cargar la imagen desde la URL con Glide
        Glide.with(holder.itemView)
            .load(ApiClient.urlImagen(producto.imagenUrl))
            .placeholder(R.drawable.ic_productos)
            .error(R.drawable.ic_productos)
            .into(holder.imgPortada)

        actualizarBotonCarrito(holder.btnAgregarCarrito, producto)
        holder.btnAgregarCarrito.setOnClickListener {
            if (listener != null) {
                // El ViewModel es la fuente de verdad: su observador actualiza el estado
                // del botón cuando el carrito cambia (también si no hay stock).
                if (productosAgregadosIds.contains(producto.id)) {
                    listener.onQuitarCarrito(producto)
                } else {
                    listener.onAgregarCarrito(producto)
                }
            }
        }
        if (esAdmin) {
            holder.btnEliminar.visibility = View.VISIBLE
            holder.btnEditar.visibility = View.VISIBLE
        } else {
            holder.btnEliminar.visibility = View.GONE
            holder.btnEditar.visibility = View.GONE
        }
        holder.btnEditar.setOnClickListener {
            if (listener != null) {
                listener.onEditar(producto)
            }
        }
        holder.btnEliminar.setOnClickListener {
            if (listener != null) {
                listener.onEliminar(producto)
            }
        }
    }

    override fun getItemCount(): Int = listaProductos?.size ?: 0

    private fun actualizarBotonCarrito(boton: Button, producto: Productos) {
        boton.text = context.getString(
            if (productosAgregadosIds.contains(producto.id)) R.string.quitar else R.string.agregar
        )
        boton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_shopping_cart, 0, 0, 0)
    }

    inner class ProductosViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        val tvStock: TextView = itemView.findViewById(R.id.tvStock)
        val imgPortada: ImageView = itemView.findViewById(R.id.imgPortada)
        val btnEditar: ImageView = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: ImageView = itemView.findViewById(R.id.btnEliminar)
        val btnAgregarCarrito: Button = itemView.findViewById(R.id.btnAgregarCarrito)
    }

    fun setProductos(listaProductos: List<Productos>?) {
        this.listaProductos = listaProductos
        notifyDataSetChanged()
    }

    fun setProductosAgregados(ids: Set<Int>?) {
        productosAgregadosIds.clear()
        if (ids != null) {
            productosAgregadosIds.addAll(ids)
        }
        notifyDataSetChanged()
    }
}
