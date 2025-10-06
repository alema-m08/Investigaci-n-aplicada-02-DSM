package com.example.catalogomusical.activities

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.example.catalogomusical.R

class DetalleCancionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_cancion)

        // Configurar toolbar
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        // Obtener datos del Intent
        val nombre = intent.getStringExtra("nombre") ?: ""
        val artista = intent.getStringExtra("artista") ?: ""
        val album = intent.getStringExtra("album") ?: ""
        val genero = intent.getStringExtra("genero") ?: ""
        val duracion = intent.getStringExtra("duracion") ?: ""
        val anio = intent.getIntExtra("anio", 0)

        // Mostrar los datos
        findViewById<TextView>(R.id.tvNombreDetalle).text = nombre
        findViewById<TextView>(R.id.tvArtistaDetalle).text = artista
        findViewById<TextView>(R.id.tvAlbumDetalle).text = album
        findViewById<TextView>(R.id.tvGeneroDetalle).text = genero
        findViewById<TextView>(R.id.tvDuracionDetalle).text = duracion
        findViewById<TextView>(R.id.tvAnioDetalle).text = if (anio > 0) anio.toString() else "N/A"
    }
}