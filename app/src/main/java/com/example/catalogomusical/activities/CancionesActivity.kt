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
import com.example.catalogomusical.activities.AgregarCancionActivity
import com.example.catalogomusical.adapters.CancionAdapter
import com.example.catalogomusical.models.Cancion
import com.example.catalogomusical.models.Generos

class CancionesActivity : AppCompatActivity() {

    private val database = FirebaseDatabase.getInstance().reference
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CancionAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSinDatos: TextView
    private lateinit var etBuscar: EditText

    private var listaCanciones = mutableListOf<Cancion>()
    private var listaOriginal = mutableListOf<Cancion>()
    private var filtroGenero: String? = null
    private var filtroArtista: String? = null
    private var filtroAlbum: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_canciones)

        inicializarVistas()
        configurarRecyclerView()
        configurarBusqueda()
        configurarFiltros()
        cargarCanciones()
    }

    private fun inicializarVistas() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        recyclerView = findViewById(R.id.recyclerViewCanciones)
        progressBar = findViewById(R.id.progressBar)
        tvSinDatos = findViewById(R.id.tvSinDatos)
        etBuscar = findViewById(R.id.etBuscar)

        findViewById<FloatingActionButton>(R.id.fabAgregar).setOnClickListener {
            val intent = Intent(this, AgregarCancionActivity::class.java)
            startActivity(intent)
        }
    }

    private fun configurarRecyclerView() {
        adapter = CancionAdapter(listaCanciones) { cancion ->
            mostrarDetallesCancion(cancion)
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

        findViewById<Chip>(R.id.chipAlbum).setOnClickListener {
            mostrarDialogoFiltroAlbum()
        }
    }

    private fun cargarCanciones() {
        progressBar.visibility = View.VISIBLE
        tvSinDatos.visibility = View.GONE

        database.child("canciones").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaCanciones.clear()
                listaOriginal.clear()

                for (cancionSnapshot in snapshot.children) {
                    val cancion = cancionSnapshot.getValue(Cancion::class.java)
                    cancion?.let {
                        it.id = cancionSnapshot.key ?: ""
                        listaCanciones.add(it)
                        listaOriginal.add(it)
                    }
                }

                listaCanciones.sortBy { it.nombre }
                listaOriginal.sortBy { it.nombre }

                adapter.actualizarLista(listaCanciones)
                progressBar.visibility = View.GONE

                if (listaCanciones.isEmpty()) {
                    tvSinDatos.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@CancionesActivity,
                    "Error al cargar canciones: ${error.message}",
                    Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun aplicarFiltros() {
        val textoBusqueda = etBuscar.text.toString()

        var listaFiltrada = listaOriginal.toList()

        if (textoBusqueda.isNotEmpty()) {
            listaFiltrada = listaFiltrada.filter { cancion ->
                cancion.nombre.contains(textoBusqueda, ignoreCase = true) ||
                        cancion.artista.contains(textoBusqueda, ignoreCase = true) ||
                        cancion.album.contains(textoBusqueda, ignoreCase = true)
            }
        }

        filtroGenero?.let { genero ->
            listaFiltrada = listaFiltrada.filter { it.genero == genero }
        }

        filtroArtista?.let { artista ->
            listaFiltrada = listaFiltrada.filter { it.artista == artista }
        }

        filtroAlbum?.let { album ->
            listaFiltrada = listaFiltrada.filter { it.album == album }
        }

        listaCanciones.clear()
        listaCanciones.addAll(listaFiltrada)
        adapter.actualizarLista(listaCanciones)

        tvSinDatos.visibility = if (listaCanciones.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun mostrarDialogoFiltroGenero() {
        val generos = Generos.lista.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Filtrar por género")
            .setItems(generos) { _, which ->
                filtroGenero = generos[which]
                aplicarFiltros()
                Toast.makeText(this, "Filtrando por: ${generos[which]}",
                    Toast.LENGTH_SHORT).show()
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

    private fun mostrarDialogoFiltroAlbum() {
        val albumes = listaOriginal.map { it.album }.distinct().sorted().toTypedArray()

        if (albumes.isEmpty()) {
            Toast.makeText(this, "No hay álbumes disponibles", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Filtrar por álbum")
            .setItems(albumes) { _, which ->
                filtroAlbum = albumes[which]
                aplicarFiltros()
            }
            .setNegativeButton("Limpiar") { _, _ ->
                filtroAlbum = null
                aplicarFiltros()
            }
            .show()
    }

    private fun mostrarDetallesCancion(cancion: Cancion) {
        val intent = Intent(this, DetalleCancionActivity::class.java)
        intent.putExtra("cancionId", cancion.id)
        intent.putExtra("nombre", cancion.nombre)
        intent.putExtra("artista", cancion.artista)
        intent.putExtra("album", cancion.album)
        intent.putExtra("genero", cancion.genero)
        intent.putExtra("duracion", cancion.duracion)
        intent.putExtra("anio", cancion.anio)
        startActivity(intent)
    }
}