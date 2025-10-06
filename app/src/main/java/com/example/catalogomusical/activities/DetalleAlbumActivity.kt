package com.example.catalogomusical.activities

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.example.catalogomusical.R

class DetalleAlbumActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_album)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        val nombre = intent.getStringExtra("nombre") ?: ""
        val artista = intent.getStringExtra("artista") ?: ""
        val genero = intent.getStringExtra("genero") ?: ""
        val anio = intent.getIntExtra("anio", 0)
        val numeroCanciones = intent.getIntExtra("numeroCanciones", 0)

        findViewById<TextView>(R.id.tvNombreDetalle).text = nombre
        findViewById<TextView>(R.id.tvArtistaDetalle).text = artista
        findViewById<TextView>(R.id.tvGeneroDetalle).text = genero
        findViewById<TextView>(R.id.tvAnioDetalle).text = if (anio > 0) anio.toString() else "N/A"
        findViewById<TextView>(R.id.tvCancionesDetalle).text = "$numeroCanciones canciones"
    }
}