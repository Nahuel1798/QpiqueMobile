package com.example.qpiqueapp.ui.usuarios

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.qpiqueapp.R
import com.example.qpiqueapp.modelo.perfil.PerfilDto
import com.example.qpiqueapp.request.ApiClient

class UsuariosAdapter(
    listaUsuarios: List<PerfilDto>,
    context: Context,
    inflater: LayoutInflater,
    private val listener: OnItemClickListener
) : RecyclerView.Adapter<UsuariosAdapter.UsuariosViewHolder>() {

    private var listaUsuariosActual: List<PerfilDto>? = listaUsuarios
    private val layoutInflater: LayoutInflater = LayoutInflater.from(context)

    interface OnItemClickListener {
        fun onEditar(usuario: PerfilDto)
        fun onEliminar(usuario: PerfilDto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuariosViewHolder {
        val itemView = layoutInflater.inflate(R.layout.item_usuarios, parent, false)
        return UsuariosViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: UsuariosViewHolder, position: Int) {
        val usuario = listaUsuariosActual?.get(position) ?: return

        holder.tvNombre.text = usuario.nombre
        holder.tvApellido.text = usuario.apellido
        holder.tvEmail.text = usuario.email
        holder.tvRoles.text = usuario.roles?.joinToString(", ")

        val urlAvatar = ApiClient.urlImagen(usuario.avatar)

        Glide.with(holder.itemView)
            .load(urlAvatar)
            .placeholder(R.drawable.ic_person)
            .error(R.drawable.ic_person)
            .into(holder.imgAvatar)

        holder.btnEditar.setOnClickListener { listener.onEditar(usuario) }
        holder.btnEliminar.setOnClickListener { listener.onEliminar(usuario) }
    }

    override fun getItemCount(): Int {
        return listaUsuariosActual?.size ?: 0
    }

    inner class UsuariosViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvApellido: TextView = itemView.findViewById(R.id.tvApellido)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        val tvRoles: TextView = itemView.findViewById(R.id.tvRoles)
        val btnEditar: ImageView = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: ImageView = itemView.findViewById(R.id.btnEliminar)
        val imgAvatar: ImageView = itemView.findViewById(R.id.imgAvatar)
    }

    fun setUsuarios(listaUsuarios: List<PerfilDto>) {
        this.listaUsuariosActual = listaUsuarios
        notifyDataSetChanged()
    }
}
