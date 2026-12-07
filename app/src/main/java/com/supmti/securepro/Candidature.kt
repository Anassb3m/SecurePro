package com.supmti.securepro

enum class StatutCandidature {
    EN_ATTENTE,
    ACCEPTEE,
    REFUSEE
}

data class Candidature(
    val id: Long = 0,
    val offreId: Long,
    val agentEmail: String,
    val agentNom: String,
    val agentPrenom: String,
    val agentMatricule: String,
    val agentTelephone: String,
    val agentVille: String,
    val agentSpecialite: String,
    val agentExperience: Int,
    val offreIntitule: String,
    val entreprise: String,
    val dateCandidature: String,
    val statut: StatutCandidature
)