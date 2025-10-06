package com.example.catalogomusical.models


// Modelo para Canción
data class Cancion(
    var id: String = "",
    val nombre: String = "",
    val artista: String = "",
    val album: String = "",
    val genero: String = "",
    val duracion: String = "",
    val anio: Int = 0
) {
    // Constructor vacío necesario para Firebase
    constructor() : this("", "", "", "", "", "", 0)
}

// Enumeración de géneros musicales
