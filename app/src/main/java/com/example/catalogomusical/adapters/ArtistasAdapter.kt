package com.example.catalogomusical.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.catalogomusical.R
import com.example.catalogomusical.models.Artista

class ArtistaAdapter(
    private var artistas: List<Artista>,
    private val onItemClick: (Artista) -> Unit
) : RecyclerView.Adapter<ArtistaAdapter.ArtistaViewHolder>() {

    class ArtistaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreArtista)
        val tvGenero: TextView = view.findViewById(R.id.tvGeneroArtista)
        val tvPais: TextView = view.findViewById(R.id.tvPaisArtista)
        val tvAlbumes: TextView = view.findViewById(R.id.tvAlbumesArtista)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtistaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_artista, parent, false)
        return ArtistaViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ArtistaViewHolder, position: Int) {
        val artista = artistas[position]

        holder.tvNombre.text = artista.nombre
        holder.tvGenero.text = artista.genero
        holder.tvPais.text = artista.pais
        holder.tvAlbumes.text = "${artista.numeroAlbumes} álbumes"

        holder.itemView.setOnClickListener {
            onItemClick(artista)
        }
    }

    override fun getItemCount(): Int = artistas.size

    fun actualizarLista(nuevaLista: List<Artista>) {
        artistas = nuevaLista
        notifyDataSetChanged()
    }
}