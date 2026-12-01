package com.example.qpiqueapp.ui.productos

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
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
import java.util.Locale

class ProductosAdapter(
    productos: List<Productos>?,
    private val context: Context,
    private val inflater: LayoutInflater,
    private val listener: OnItemClickListener?
) : RecyclerView.Adapter<ProductosAdapter.ProductosViewHolder>() {

    interface OnItemClickListener {
        fun onEditar(producto: Productos)
        fun onEliminar(producto: Productos)
        fun onAgregarCarrito(producto: Productos)
        fun onQuitarCarrito(producto: Productos)
        fun onVerCodigoBarras(producto: Productos)
    }

    private var listaProductos = productos
    private val productosAgregadosIds = mutableSetOf<Int>()
    private val esAdmin: Boolean

    init {
        val rol = ApiClient.leerRol(context)
        esAdmin = rol.contains("Administrador", ignoreCase = true)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductosViewHolder {
        val itemView = inflater.inflate(R.layout.item_productos, parent, false)
        return ProductosViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ProductosViewHolder, position: Int) {
        val producto = listaProductos?.getOrNull(position) ?: return

        holder.tvNombre.text = producto.nombre.orEmpty()
        holder.tvDescripcion.text = producto.descripcion.orEmpty()

        holder.tvPrecio.text = String.format(Locale.US, "$ %.2f", producto.precio)

        // Estado del Stock y Badge
        val stock = producto.stock
        when {
            stock <= 0 -> {
                holder.tvStockBadge.text = context.getString(R.string.sin_stock)
                holder.tvStockBadge.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.red)
                )
                holder.btnAgregarCarrito.isEnabled = false
                holder.btnAgregarCarrito.alpha = 0.5f
            }
            stock <= 5 -> {
                holder.tvStockBadge.text = context.getString(R.string.stock_bajo, stock)
                holder.tvStockBadge.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.orange)
                )
                holder.btnAgregarCarrito.isEnabled = true
                holder.btnAgregarCarrito.alpha = 1f
            }
            else -> {
                holder.tvStockBadge.text = context.getString(R.string.stock_formato, stock)
                holder.tvStockBadge.backgroundTintList = ColorStateList.valueOf(
                    Color.parseColor("#B3141E2E")
                )
                holder.btnAgregarCarrito.isEnabled = true
                holder.btnAgregarCarrito.alpha = 1f
            }
        }

        // Cargar imagen con Glide
        Glide.with(holder.itemView)
            .load(ApiClient.urlImagen(producto.imagenUrl))
            .placeholder(R.drawable.bg_image_placeholder)
            .error(R.drawable.ic_productos)
            .into(holder.imgPortada)

        // Botón Agregar / Quitar del carrito
        val estaAgregado = productosAgregadosIds.contains(producto.id)
        if (estaAgregado) {
            holder.btnAgregarCarrito.text = context.getString(R.string.quitar)
            holder.btnAgregarCarrito.setBackgroundColor(ContextCompat.getColor(context, R.color.error_container))
            holder.btnAgregarCarrito.setTextColor(ContextCompat.getColor(context, R.color.on_error_container))
        } else {
            holder.btnAgregarCarrito.text = context.getString(R.string.agregar)
            holder.btnAgregarCarrito.setBackgroundColor(ContextCompat.getColor(context, R.color.primary_light))
            holder.btnAgregarCarrito.setTextColor(ContextCompat.getColor(context, R.color.primary))
        }

        holder.btnAgregarCarrito.setOnClickListener {
            if (listener != null) {
                if (productosAgregadosIds.contains(producto.id)) {
                    listener.onQuitarCarrito(producto)
                } else {
                    listener.onAgregarCarrito(producto)
                }
            }
        }

        holder.btnCodigoBarras.setOnClickListener { listener?.onVerCodigoBarras(producto) }

        // Acciones de administración
        if (esAdmin) {
            holder.layoutAdminAcciones.visibility = View.VISIBLE
            holder.btnEditar.setOnClickListener { listener?.onEditar(producto) }
            holder.btnEliminar.setOnClickListener { listener?.onEliminar(producto) }
        } else {
            holder.layoutAdminAcciones.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = listaProductos?.size ?: 0

    class ProductosViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        val tvStockBadge: TextView = itemView.findViewById(R.id.tvStockBadge)
        val imgPortada: ImageView = itemView.findViewById(R.id.imgPortada)
        val layoutAdminAcciones: View = itemView.findViewById(R.id.layoutAdminAcciones)
        val btnCodigoBarras: ImageView = itemView.findViewById(R.id.btnCodigoBarras)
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
