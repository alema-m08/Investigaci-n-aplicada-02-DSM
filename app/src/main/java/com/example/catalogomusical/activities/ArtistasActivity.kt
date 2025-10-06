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
import com.example.catalogomusical.adapters.ArtistaAdapter
import com.example.catalogomusical.models.Artista
import com.example.catalogomusical.models.Generos
import com.example.catalogomusical.activities.AgregarArtistaActivity
import com.example.catalogomusical.activities.DetalleArtistaActivity

class ArtistasActivity : AppCompatActivity() {

    private val database = FirebaseDatabase.getInstance().reference
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ArtistaAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var tvSinDatos: TextView
    private lateinit var etBuscar: EditText

    private var listaArtistas = mutableListOf<Artista>()
    private var listaOriginal = mutableListOf<Artista>()
    private var filtroGenero: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_canciones)

        findViewById<MaterialToolbar>(R.id.toolbar).apply {
            title = getString(R.string.artistas_title)
            setNavigationOnClickListener { finish() }
        }

        inicializarVistas()
        configurarRecyclerView()
        configurarBusqueda()
        configurarFiltros()
        cargarArtistas()
    }

    private fun inicializarVistas() {
        recyclerView = findViewById(R.id.recyclerViewCanciones)
        progressBar = findViewById(R.id.progressBar)
        tvSinDatos = findViewById(R.id.tvSinDatos)
        etBuscar = findViewById(R.id.etBuscar)

        tvSinDatos.text = "No hay artistas disponibles"

        findViewById<FloatingActionButton>(R.id.fabAgregar).setOnClickListener {
            val intent = Intent(this, AgregarArtistaActivity::class.java)
            startActivity(intent)
        }
    }

    private fun configurarRecyclerView() {
        adapter = ArtistaAdapter(listaArtistas) { artista ->
            mostrarDetallesArtista(artista)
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

        findViewById<Chip>(R.id.chipArtista).visibility = View.GONE
        findViewById<Chip>(R.id.chipAlbum).visibility = View.GONE
    }

    private fun cargarArtistas() {
        progressBar.visibility = View.VISIBLE
        tvSinDatos.visibility = View.GONE

        database.child("artistas").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaArtistas.clear()
                listaOriginal.clear()

                for (artistaSnapshot in snapshot.children) {
                    val artista = artistaSnapshot.getValue(Artista::class.java)
                    artista?.let {
                        it.id = artistaSnapshot.key ?: ""
                        listaArtistas.add(it)
                        listaOriginal.add(it)
                    }
                }

                listaArtistas.sortBy { it.nombre }
                listaOriginal.sortBy { it.nombre }

                adapter.actualizarLista(listaArtistas)
                progressBar.visibility = View.GONE

                if (listaArtistas.isEmpty()) {
                    tvSinDatos.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@ArtistasActivity,
                    "Error al cargar artistas: ${error.message}",
                    Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun aplicarFiltros() {
        val textoBusqueda = etBuscar.text.toString()
        var listaFiltrada = listaOriginal.toList()

        if (textoBusqueda.isNotEmpty()) {
            listaFiltrada = listaFiltrada.filter { artista ->
                artista.nombre.contains(textoBusqueda, ignoreCase = true) ||
                        artista.pais.contains(textoBusqueda, ignoreCase = true)
            }
        }

        filtroGenero?.let { genero ->
            listaFiltrada = listaFiltrada.filter { it.genero == genero }
        }

        listaArtistas.clear()
        listaArtistas.addAll(listaFiltrada)
        adapter.actualizarLista(listaArtistas)

        tvSinDatos.visibility = if (listaArtistas.isEmpty()) View.VISIBLE else View.GONE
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

    private fun mostrarDetallesArtista(artista: Artista) {
        val intent = Intent(this, DetalleArtistaActivity::class.java)
        intent.putExtra("artistaId", artista.id)
        intent.putExtra("nombre", artista.nombre)
        intent.putExtra("genero", artista.genero)
        intent.putExtra("pais", artista.pais)
        intent.putExtra("numeroAlbumes", artista.numeroAlbumes)
        intent.putExtra("biografia", artista.biografia)
        startActivity(intent)
    }
}