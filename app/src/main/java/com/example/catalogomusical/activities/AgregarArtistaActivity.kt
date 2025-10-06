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
import com.example.catalogomusical.models.Artista
import com.example.catalogomusical.models.Generos

class AgregarArtistaActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var etNombre: EditText
    private lateinit var spinnerGenero: Spinner
    private lateinit var etPais: EditText
    private lateinit var etNumeroAlbumes: EditText
    private lateinit var etBiografia: EditText
    private lateinit var btnGuardar: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_artista)

        // Inicializar Realtime Database
        database = FirebaseDatabase.getInstance().reference

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        inicializarVistas()
        configurarSpinnerGenero()

        btnGuardar.setOnClickListener {
            guardarArtista()
        }
    }

    private fun inicializarVistas() {
        etNombre = findViewById(R.id.etNombre)
        spinnerGenero = findViewById(R.id.spinnerGenero)
        etPais = findViewById(R.id.etPais)
        etNumeroAlbumes = findViewById(R.id.etNumeroAlbumes)
        etBiografia = findViewById(R.id.etBiografia)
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

    private fun guardarArtista() {
        val nombre = etNombre.text.toString().trim()
        val genero = spinnerGenero.selectedItem.toString()
        val pais = etPais.text.toString().trim()
        val numeroAlbumesStr = etNumeroAlbumes.text.toString().trim()
        val biografia = etBiografia.text.toString().trim()

        if (nombre.isEmpty()) {
            etNombre.error = "Ingrese el nombre del artista"
            etNombre.requestFocus()
            return
        }

        if (pais.isEmpty()) {
            etPais.error = "Ingrese el país"
            etPais.requestFocus()
            return
        }

        val numeroAlbumes = if (numeroAlbumesStr.isEmpty()) {
            0
        } else {
            numeroAlbumesStr.toIntOrNull() ?: 0
        }

        val artista = Artista(
            nombre = nombre,
            genero = genero,
            pais = pais,
            numeroAlbumes = numeroAlbumes,
            biografia = biografia,
            foto = ""
        )

        btnGuardar.isEnabled = false
        btnGuardar.text = "Guardando..."

        // Generar ID único y guardar en Realtime Database
        val artistaId = database.child("artistas").push().key
        if (artistaId != null) {
            artista.id = artistaId
            database.child("artistas").child(artistaId).setValue(artista)
                .addOnSuccessListener {
                    Toast.makeText(this, "Artista guardado exitosamente",
                        Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error al guardar: ${e.message}",
                        Toast.LENGTH_SHORT).show()
                    btnGuardar.isEnabled = true
                    btnGuardar.text = "Guardar Artista"
                }
        }
    }
}