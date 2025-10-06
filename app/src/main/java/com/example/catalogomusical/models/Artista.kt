package com.example.catalogomusical.models

data class Artista(
    var id: String = "",
    val nombre: String = "",
    val genero: String = "",
    val pais: String = "",
    val numeroAlbumes: Int = 0,
    val biografia: String = "",
    val foto: String = ""
) {
    constructor() : this("", "", "", "", 0, "", "")
}