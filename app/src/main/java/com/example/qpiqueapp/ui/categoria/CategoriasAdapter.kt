package com.example.qpiqueapp.ui.categoria

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.categoria.Categorias
import com.example.qpiqueapp.request.ApiClient

class CategoriasAdapter(
    private var listaCategorias: List<Categorias>?,
    private val context: Context,
    @Suppress("UNUSED_PARAMETER") inflater: LayoutInflater,
    private val listener: OnItemClickListener?
) : RecyclerView.Adapter<CategoriasAdapter.CategoriasViewHolder>() {

    interface OnItemClickListener {
        fun onEditar(categoria: Categorias)
        fun onEliminar(categoria: Categorias)
    }

    private val layoutInflater: LayoutInflater = LayoutInflater.from(context)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoriasViewHolder {
        val itemView = layoutInflater.inflate(R.layout.item_categorias, parent, false)
        return CategoriasViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: CategoriasViewHolder, position: Int) {
        val categoria = listaCategorias?.getOrNull(position) ?: return

        holder.tvNombre.text = categoria.nombre.orEmpty()
        holder.tvCategoriaId.text = "Categoría #${categoria.id}"

        Glide.with(holder.itemView)
            .load(ApiClient.urlImagen(categoria.imagenUrl))
            .placeholder(R.drawable.bg_image_placeholder)
            .error(R.drawable.ic_categoria)
            .into(holder.imgPortada)

        holder.itemView.setOnClickListener {
            listener?.onEditar(categoria)
        }

        holder.btnEditar.setOnClickListener {
            listener?.onEditar(categoria)
        }

        holder.btnEliminar.setOnClickListener {
            listener?.onEliminar(categoria)
        }
    }

    override fun getItemCount(): Int = listaCategorias?.size ?: 0

    class CategoriasViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvCategoriaId: TextView = itemView.findViewById(R.id.tvCategoriaId)
        val imgPortada: ImageView = itemView.findViewById(R.id.imgPortada)
        val btnEditar: ImageView = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: ImageView = itemView.findViewById(R.id.btnEliminar)
    }

    fun setCategorias(listaCategorias: List<Categorias>?) {
        this.listaCategorias = listaCategorias
        notifyDataSetChanged()
    }
}
