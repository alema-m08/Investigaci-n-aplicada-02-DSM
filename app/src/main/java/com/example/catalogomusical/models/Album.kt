package com.example.catalogomusical.models

// Modelo para Álbum
data class Album(
    var id: String = "",
    val nombre: String = "",
    val artista: String = "",
    val genero: String = "",
    val anio: Int = 0,
    val numeroCanciones: Int = 0,
    val portada: String = ""
) {
    constructor() : this("", "", "", "", 0, 0, "")
}