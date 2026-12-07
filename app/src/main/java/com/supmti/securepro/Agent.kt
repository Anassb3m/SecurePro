package com.supmti.securepro

// Modèle représentant un agent de sécurité
data class Agent(
    val id: Long = 0,
    val matricule: String,
    val nom: String,
    val prenom: String,
    val telephone: String,
    val email: String,
    val ville: String,
    val specialite: String,
    val experience: Int,
    val statut: String
)
