package com.example.catalogomusical.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.catalogomusical.R
import com.example.catalogomusical.models.Cancion

class CancionAdapter(
    private var canciones: List<Cancion>,
    private val onItemClick: (Cancion) -> Unit
) : RecyclerView.Adapter<CancionAdapter.CancionViewHolder>() {

    // ViewHolder que contiene las vistas de cada item
    class CancionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreCancion)
        val tvArtista: TextView = view.findViewById(R.id.tvArtistaCancion)
        val tvGenero: TextView = view.findViewById(R.id.tvGeneroCancion)
        val tvDuracion: TextView = view.findViewById(R.id.tvDuracionCancion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CancionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_cancion, parent, false)
        return CancionViewHolder(view)
    }

    override fun onBindViewHolder(holder: CancionViewHolder, position: Int) {
        val cancion = canciones[position]

        // Asignar los datos a las vistas
        holder.tvNombre.text = cancion.nombre
        holder.tvArtista.text = cancion.artista
        holder.tvGenero.text = cancion.genero
        holder.tvDuracion.text = cancion.duracion

        // Configurar el click en el item
        holder.itemView.setOnClickListener {
            onItemClick(cancion)
        }
    }

    override fun getItemCount(): Int = canciones.size

    // Método para actualizar la lista de canciones
    fun actualizarLista(nuevaLista: List<Cancion>) {
        canciones = nuevaLista
        notifyDataSetChanged()
    }

    // Método para filtrar canciones
    fun filtrar(texto: String) {
        val listaFiltrada = if (texto.isEmpty()) {
            canciones
        } else {
            canciones.filter { cancion ->
                cancion.nombre.contains(texto, ignoreCase = true) ||
                        cancion.artista.contains(texto, ignoreCase = true) ||
                        cancion.album.contains(texto, ignoreCase = true) ||
                        cancion.genero.contains(texto, ignoreCase = true)
            }
        }
        actualizarLista(listaFiltrada)
    }
}