package com.aleprojects.memorama

data class Carta(
    val id: Int,
    val imagenResId: Int,
    var estaVolteada: Boolean = false,
    var estaEmparejada: Boolean = false
)
