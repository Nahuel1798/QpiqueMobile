package com.example.qpiqueapp.ui.inventario

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.productos.Productos
import com.example.qpiqueapp.request.ApiClient
import com.google.android.material.button.MaterialButton
import java.util.Locale

class ReponerInventarioAdapter(
    private val context: Context,
    private val inflater: LayoutInflater,
    private val listener: OnReponerClickListener
) : RecyclerView.Adapter<ReponerInventarioAdapter.ViewHolder>() {

    interface OnReponerClickListener {
        fun onReponer(producto: Productos)
    }

    private var productos: List<Productos> = emptyList()
    private var reponiendoId: Int? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = inflater.inflate(R.layout.item_reponer_inventario, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val producto = productos.getOrNull(position) ?: return

        holder.tvNombre.text = producto.nombre.orEmpty()

        val categoria = producto.CategoriaNombre
            ?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.reponer_sin_categoria)
        holder.tvDetalle.text = context.getString(
            R.string.reponer_detalle,
            categoria,
            String.format(Locale.US, "$ %.2f", producto.precio)
        )

        if (producto.stock <= 0) {
            holder.tvStockBadge.text = context.getString(R.string.inicio_sin_stock_badge)
            holder.tvStockBadge.setBackgroundResource(R.drawable.bg_badge_error)
            holder.tvStockBadge.setTextColor(
                ContextCompat.getColor(context, R.color.on_error_container)
            )
        } else {
            holder.tvStockBadge.text = context.getString(R.string.inicio_quedan, producto.stock)
            holder.tvStockBadge.setBackgroundResource(R.drawable.bg_badge_warning)
            holder.tvStockBadge.setTextColor(
                ContextCompat.getColor(context, R.color.on_warning_container)
            )
        }

        Glide.with(holder.itemView)
            .load(ApiClient.urlImagen(producto.imagenUrl))
            .placeholder(R.drawable.bg_image_placeholder)
            .error(R.drawable.ic_inventory)
            .into(holder.imgProducto)

        val reponiendo = reponiendoId == producto.id
        holder.btnReponer.isEnabled = !reponiendo
        holder.btnReponer.text = context.getString(
            if (reponiendo) R.string.reponiendo else R.string.inicio_reponer
        )

        val abrirDialogo = View.OnClickListener {
            if (!reponiendo) listener.onReponer(producto)
        }
        holder.btnReponer.setOnClickListener(abrirDialogo)
        holder.itemView.setOnClickListener(abrirDialogo)
    }

    override fun getItemCount(): Int = productos.size

    fun setProductos(lista: List<Productos>) {
        productos = lista
        notifyDataSetChanged()
    }

    fun setReponiendo(id: Int?) {
        if (reponiendoId == id) return
        reponiendoId = id
        notifyDataSetChanged()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProducto: ImageView = itemView.findViewById(R.id.imgProducto)
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvDetalle: TextView = itemView.findViewById(R.id.tvDetalle)
        val tvStockBadge: TextView = itemView.findViewById(R.id.tvStockBadge)
        val btnReponer: MaterialButton = itemView.findViewById(R.id.btnReponer)
    }
}
