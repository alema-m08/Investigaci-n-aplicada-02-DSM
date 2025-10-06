package com.example.catalogomusical.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.catalogomusical.R
import com.example.catalogomusical.models.Album

class AlbumAdapter(
    private var albumes: List<Album>,
    private val onItemClick: (Album) -> Unit
) : RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder>() {

    class AlbumViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreAlbum)
        val tvArtista: TextView = view.findViewById(R.id.tvArtistaAlbum)
        val tvAnio: TextView = view.findViewById(R.id.tvAnioAlbum)
        val tvCanciones: TextView = view.findViewById(R.id.tvCancionesAlbum)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlbumViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_album, parent, false)
        return AlbumViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlbumViewHolder, position: Int) {
        val album = albumes[position]

        holder.tvNombre.text = album.nombre
        holder.tvArtista.text = album.artista
        holder.tvAnio.text = album.anio.toString()
        holder.tvCanciones.text = "${album.numeroCanciones} canciones"

        holder.itemView.setOnClickListener {
            onItemClick(album)
        }
    }

    override fun getItemCount(): Int = albumes.size

    fun actualizarLista(nuevaLista: List<Album>) {
        albumes = nuevaLista
        notifyDataSetChanged()
    }
}