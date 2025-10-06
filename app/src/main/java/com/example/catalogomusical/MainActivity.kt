package com.example.catalogomusical

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.catalogomusical.activities.AlbumesActivity
import com.example.catalogomusical.activities.ArtistasActivity
import com.example.catalogomusical.activities.CancionesActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ocultar el ActionBar para un diseño más limpio
        supportActionBar?.hide()

        // Configurar los clicks de los botones
        configurarBotones()
    }

    private fun configurarBotones() {
        // Botón para ir a Canciones
        findViewById<MaterialCardView>(R.id.btnCanciones).setOnClickListener {
            val intent = Intent(this, CancionesActivity::class.java)
            startActivity(intent)
        }

        // Botón para ir a Álbumes
        findViewById<MaterialCardView>(R.id.btnAlbumes).setOnClickListener {
            val intent = Intent(this, AlbumesActivity::class.java)
            startActivity(intent)
        }

        // Botón para ir a Artistas
        findViewById<MaterialCardView>(R.id.btnArtistas).setOnClickListener {
            val intent = Intent(this, ArtistasActivity::class.java)
            startActivity(intent)
        }
    }
}

