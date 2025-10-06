package com.example.catalogomusical.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DatabaseReference
import com.example.catalogomusical.R
import com.example.catalogomusical.models.Album
import com.example.catalogomusical.models.Generos

class AgregarAlbumActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var etNombre: EditText
    private lateinit var etArtista: EditText
    private lateinit var spinnerGenero: Spinner
    private lateinit var etAnio: EditText
    private lateinit var etNumeroCanciones: EditText
    private lateinit var btnGuardar: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_album)

        database = FirebaseDatabase.getInstance().reference

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        inicializarVistas()
        configurarSpinnerGenero()

        btnGuardar.setOnClickListener {
            guardarAlbum()
        }
    }

    private fun inicializarVistas() {
        etNombre = findViewById(R.id.etNombre)
        etArtista = findViewById(R.id.etArtista)
        spinnerGenero = findViewById(R.id.spinnerGenero)
        etAnio = findViewById(R.id.etAnio)
        etNumeroCanciones = findViewById(R.id.etNumeroCanciones)
        btnGuardar = findViewById(R.id.btnGuardar)
    }

    private fun configurarSpinnerGenero() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            Generos.lista
        )
        spinnerGenero.adapter = adapter
    }

    private fun guardarAlbum() {
        val nombre = etNombre.text.toString().trim()
        val artista = etArtista.text.toString().trim()
        val genero = spinnerGenero.selectedItem.toString()
        val anioStr = etAnio.text.toString().trim()
        val numeroCancionesStr = etNumeroCanciones.text.toString().trim()

        if (nombre.isEmpty()) {
            etNombre.error = "Ingrese el nombre del álbum"
            etNombre.requestFocus()
            return
        }

        if (artista.isEmpty()) {
            etArtista.error = "Ingrese el nombre del artista"
            etArtista.requestFocus()
            return
        }

        val anio = if (anioStr.isEmpty()) {
            0
        } else {
            try {
                anioStr.toInt()
            } catch (e: Exception) {
                etAnio.error = "Ingrese un año válido"
                etAnio.requestFocus()
                return
            }
        }

        val numeroCanciones = if (numeroCancionesStr.isEmpty()) {
            0
        } else {
            numeroCancionesStr.toIntOrNull() ?: 0
        }

        val album = Album(
            nombre = nombre,
            artista = artista,
            genero = genero,
            anio = anio,
            numeroCanciones = numeroCanciones,
            portada = ""
        )

        btnGuardar.isEnabled = false
        btnGuardar.text = "Guardando..."

        val albumId = database.child("albumes").push().key
        if (albumId != null) {
            album.id = albumId
            database.child("albumes").child(albumId).setValue(album)
                .addOnSuccessListener {
                    Toast.makeText(this, "Álbum guardado exitosamente",
                        Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error al guardar: ${e.message}",
                        Toast.LENGTH_SHORT).show()
                    btnGuardar.isEnabled = true
                    btnGuardar.text = "Guardar Álbum"
                }
        }
    }
}