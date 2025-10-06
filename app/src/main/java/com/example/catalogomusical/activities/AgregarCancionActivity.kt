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
import com.example.catalogomusical.models.Cancion
import com.example.catalogomusical.models.Generos

class AgregarCancionActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var etNombre: EditText
    private lateinit var etArtista: EditText
    private lateinit var etAlbum: EditText
    private lateinit var spinnerGenero: Spinner
    private lateinit var etDuracion: EditText
    private lateinit var etAnio: EditText
    private lateinit var btnGuardar: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_cancion)

        // Inicializar Realtime Database
        database = FirebaseDatabase.getInstance().reference

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        inicializarVistas()
        configurarSpinnerGenero()

        btnGuardar.setOnClickListener {
            guardarCancion()
        }
    }

    private fun inicializarVistas() {
        etNombre = findViewById(R.id.etNombre)
        etArtista = findViewById(R.id.etArtista)
        etAlbum = findViewById(R.id.etAlbum)
        spinnerGenero = findViewById(R.id.spinnerGenero)
        etDuracion = findViewById(R.id.etDuracion)
        etAnio = findViewById(R.id.etAnio)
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

    private fun guardarCancion() {
        val nombre = etNombre.text.toString().trim()
        val artista = etArtista.text.toString().trim()
        val album = etAlbum.text.toString().trim()
        val genero = spinnerGenero.selectedItem.toString()
        val duracion = etDuracion.text.toString().trim()
        val anioStr = etAnio.text.toString().trim()

        if (nombre.isEmpty()) {
            etNombre.error = "Ingrese el nombre de la canción"
            etNombre.requestFocus()
            return
        }

        if (artista.isEmpty()) {
            etArtista.error = "Ingrese el nombre del artista"
            etArtista.requestFocus()
            return
        }

        if (album.isEmpty()) {
            etAlbum.error = "Ingrese el nombre del álbum"
            etAlbum.requestFocus()
            return
        }

        if (duracion.isEmpty()) {
            etDuracion.error = "Ingrese la duración (ej: 3:45)"
            etDuracion.requestFocus()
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

        val cancion = Cancion(
            nombre = nombre,
            artista = artista,
            album = album,
            genero = genero,
            duracion = duracion,
            anio = anio
        )

        btnGuardar.isEnabled = false
        btnGuardar.text = "Guardando..."

        // Generar ID único y guardar
        val cancionId = database.child("canciones").push().key
        if (cancionId != null) {
            cancion.id = cancionId
            database.child("canciones").child(cancionId).setValue(cancion)
                .addOnSuccessListener {
                    Toast.makeText(this, "Canción guardada exitosamente",
                        Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error al guardar: ${e.message}",
                        Toast.LENGTH_SHORT).show()
                    btnGuardar.isEnabled = true
                    btnGuardar.text = "Guardar Canción"
                }
        }
    }
}