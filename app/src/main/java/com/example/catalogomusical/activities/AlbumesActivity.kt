package com.example.catalogomusical.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.example.catalogomusical.R
import com.example.catalogomusical.adapters.AlbumAdapter
import com.example.catalogomusical.models.Album
import com.example.catalogomusical.models.Generos

class AlbumesActivity : AppCompatActivity() {

    private val database = FirebaseDatabase.getInstance().reference
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AlbumAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSinDatos: TextView
    private lateinit var etBuscar: EditText

    private var listaAlbumes = mutableListOf<Album>()
    private var listaOriginal = mutableListOf<Album>()
    private var filtroGenero: String? = null
    private var filtroArtista: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_canciones)

        findViewById<MaterialToolbar>(R.id.toolbar).apply {
            title = getString(R.string.albumes_title)
            setNavigationOnClickListener { finish() }
        }

        inicializarVistas()
        configurarRecyclerView()
        configurarBusqueda()
        configurarFiltros()
        cargarAlbumes()
    }

    private fun inicializarVistas() {
        recyclerView = findViewById(R.id.recyclerViewCanciones)
        progressBar = findViewById(R.id.progressBar)
        tvSinDatos = findViewById(R.id.tvSinDatos)
        etBuscar = findViewById(R.id.etBuscar)

        tvSinDatos.text = getString(R.string.sin_albumes)

        findViewById<FloatingActionButton>(R.id.fabAgregar).setOnClickListener {
            val intent = Intent(this, AgregarAlbumActivity::class.java)
            startActivity(intent)
        }
    }

    private fun configurarRecyclerView() {
        adapter = AlbumAdapter(listaAlbumes) { album ->
            mostrarDetallesAlbum(album)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun configurarBusqueda() {
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                aplicarFiltros()
            }
        })
    }

    private fun configurarFiltros() {
        findViewById<Chip>(R.id.chipGenero).setOnClickListener {
            mostrarDialogoFiltroGenero()
        }

        findViewById<Chip>(R.id.chipArtista).setOnClickListener {
            mostrarDialogoFiltroArtista()
        }

        findViewById<Chip>(R.id.chipAlbum).visibility = View.GONE
    }

    private fun cargarAlbumes() {
        progressBar.visibility = View.VISIBLE
        tvSinDatos.visibility = View.GONE

        database.child("albumes").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaAlbumes.clear()
                listaOriginal.clear()

                for (albumSnapshot in snapshot.children) {
                    val album = albumSnapshot.getValue(Album::class.java)
                    album?.let {
                        it.id = albumSnapshot.key ?: ""
                        listaAlbumes.add(it)
                        listaOriginal.add(it)
                    }
                }

                listaAlbumes.sortBy { it.nombre }
                listaOriginal.sortBy { it.nombre }

                adapter.actualizarLista(listaAlbumes)
                progressBar.visibility = View.GONE

                if (listaAlbumes.isEmpty()) {
                    tvSinDatos.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@AlbumesActivity,
                    "Error al cargar álbumes: ${error.message}",
                    Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun aplicarFiltros() {
        val textoBusqueda = etBuscar.text.toString()
        var listaFiltrada = listaOriginal.toList()

        if (textoBusqueda.isNotEmpty()) {
            listaFiltrada = listaFiltrada.filter { album ->
                album.nombre.contains(textoBusqueda, ignoreCase = true) ||
                        album.artista.contains(textoBusqueda, ignoreCase = true)
            }
        }

        filtroGenero?.let { genero ->
            listaFiltrada = listaFiltrada.filter { it.genero == genero }
        }

        filtroArtista?.let { artista ->
            listaFiltrada = listaFiltrada.filter { it.artista == artista }
        }

        listaAlbumes.clear()
        listaAlbumes.addAll(listaFiltrada)
        adapter.actualizarLista(listaAlbumes)

        tvSinDatos.visibility = if (listaAlbumes.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun mostrarDialogoFiltroGenero() {
        val generos = Generos.lista.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Filtrar por género")
            .setItems(generos) { _, which ->
                filtroGenero = generos[which]
                aplicarFiltros()
            }
            .setNegativeButton("Limpiar") { _, _ ->
                filtroGenero = null
                aplicarFiltros()
            }
            .show()
    }

    private fun mostrarDialogoFiltroArtista() {
        val artistas = listaOriginal.map { it.artista }.distinct().sorted().toTypedArray()
        if (artistas.isEmpty()) {
            Toast.makeText(this, "No hay artistas disponibles", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Filtrar por artista")
            .setItems(artistas) { _, which ->
                filtroArtista = artistas[which]
                aplicarFiltros()
            }
            .setNegativeButton("Limpiar") { _, _ ->
                filtroArtista = null
                aplicarFiltros()
            }
            .show()
    }

    private fun mostrarDetallesAlbum(album: Album) {
        val intent = Intent(this, DetalleAlbumActivity::class.java)
        intent.putExtra("albumId", album.id)
        intent.putExtra("nombre", album.nombre)
        intent.putExtra("artista", album.artista)
        intent.putExtra("genero", album.genero)
        intent.putExtra("anio", album.anio)
        intent.putExtra("numeroCanciones", album.numeroCanciones)
        startActivity(intent)
    }
}