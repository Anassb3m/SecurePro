package com.supmti.securepro

// Modèle représentant une offre de recrutement
data class Offre(
    val id: Long = 0,
    val intitule: String,
    val specialite: String,
    val nombrePostes: Int,
    val entreprise: String,
    val lieu: String,
    val typeContrat: String,
    val regime: String,
    val salaireMin: Int,
    val salaireMax: Int,
    val datePriseFonction: String,
    val exigences: String,
    val statut: StatutOffre,
    val creeParEmail: String = ""
)
