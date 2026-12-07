package com.supmti.securepro

// Modèle représentant un utilisateur (Administrateur, Agence ou Agent)
data class Utilisateur(
    val id: Long = 0,
    val nom: String,
    val email: String,
    val motDePasse: String,
    val role: String
)
