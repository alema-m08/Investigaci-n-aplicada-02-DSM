package com.example.catalogomusical.activities

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.example.catalogomusical.R

class DetalleArtistaActivity : AppCompatActivity() {

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_artista)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        val nombre = intent.getStringExtra("nombre") ?: ""
        val genero = intent.getStringExtra("genero") ?: ""
        val pais = intent.getStringExtra("pais") ?: ""
        val numeroAlbumes = intent.getIntExtra("numeroAlbumes", 0)
        val biografia = intent.getStringExtra("biografia") ?: ""

        findViewById<TextView>(R.id.tvNombreDetalle).text = nombre
        findViewById<TextView>(R.id.tvGeneroDetalle).text = genero
        findViewById<TextView>(R.id.tvPaisDetalle).text = pais
        findViewById<TextView>(R.id.tvAlbumesDetalle).text = "$numeroAlbumes álbumes"

        val tvBiografia = findViewById<TextView>(R.id.tvBiografiaDetalle)
        if (biografia.isNotEmpty()) {
            tvBiografia.text = biografia
        } else {
            tvBiografia.text = "Sin biografía disponible"
        }
    }
}