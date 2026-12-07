package com.supmti.securepro

import android.content.Context

// Centralise la gestion des rôles et des permissions d'accès dans l'application
object Permissions {

    const val ROLE_ADMIN = "Administrateur"
    const val ROLE_AGENCE = "Agence"
    const val ROLE_AGENT = "Agent"

    private const val NOM_PREFS = "SecureProPrefs"

    // Lit le rôle de l'utilisateur connecté (par défaut Agent = droits minimaux)
    fun lireRole(context: Context): String {
        val prefs = context.getSharedPreferences(NOM_PREFS, Context.MODE_PRIVATE)
        return prefs.getString("role_utilisateur", ROLE_AGENT) ?: ROLE_AGENT
    }

    // Lit l'e-mail de l'utilisateur connecté
    fun lireEmail(context: Context): String {
        val prefs = context.getSharedPreferences(NOM_PREFS, Context.MODE_PRIVATE)
        return prefs.getString("email_utilisateur", "") ?: ""
    }

    // Lit le nom de l'utilisateur connecté
    fun lireNom(context: Context): String {
        val prefs = context.getSharedPreferences(NOM_PREFS, Context.MODE_PRIVATE)
        return prefs.getString("nom_admin", "") ?: ""
    }

    fun estAdmin(role: String): Boolean = (role == ROLE_ADMIN)

    fun estAgence(role: String): Boolean = (role == ROLE_AGENCE)

    fun estAgent(role: String): Boolean = (role == ROLE_AGENT)

    // Seul l'administrateur peut gérer les rôles des autres utilisateurs
    fun peutGererRoles(role: String): Boolean {
        return role == ROLE_ADMIN
    }

    // L'administrateur et l'agence peuvent consulter une liste d'agents (l'agence ne voit que les disponibles)
    fun peutVoirListeAgents(role: String): Boolean {
        return role == ROLE_ADMIN || role == ROLE_AGENCE
    }

    // Seul l'administrateur peut créer un nouvel agent depuis la liste
    fun peutAjouterAgent(role: String): Boolean {
        return role == ROLE_ADMIN
    }

    // L'administrateur peut modifier tout agent ; l'agent ne peut modifier que sa propre fiche
    fun peutModifierAgent(role: String, emailUtilisateur: String, agent: Agent): Boolean {
        return when (role) {
            ROLE_ADMIN -> true
            ROLE_AGENT -> agent.email.equals(emailUtilisateur, ignoreCase = true)
            else -> false
        }
    }

    // Seul l'administrateur peut supprimer un agent
    fun peutSupprimerAgent(role: String): Boolean {
        return role == ROLE_ADMIN
    }

    // L'administrateur et l'agence peuvent appeler ou envoyer un SMS à un agent
    fun peutContacterAgent(role: String): Boolean {
        return role == ROLE_ADMIN || role == ROLE_AGENCE
    }

    // Contrôle si l'utilisateur a le droit d'ouvrir la fiche d'un agent précis
    fun peutVoirFicheAgent(role: String, emailUtilisateur: String, agent: Agent): Boolean {
        return when (role) {
            ROLE_ADMIN -> true
            ROLE_AGENCE -> agent.statut == "Disponible"
            ROLE_AGENT -> agent.email.equals(emailUtilisateur, ignoreCase = true)
            else -> false
        }
    }

    // L'administrateur et l'agence peuvent publier des offres
    fun peutPublierOffre(role: String): Boolean {
        return role == ROLE_ADMIN || role == ROLE_AGENCE
    }

    // L'administrateur peut supprimer toute offre ; l'agence ne peut supprimer que ses propres offres
    fun peutSupprimerOffre(role: String, emailUtilisateur: String, offre: Offre): Boolean {
        return when (role) {
            ROLE_ADMIN -> true
            ROLE_AGENCE -> offre.creeParEmail.equals(emailUtilisateur, ignoreCase = true)
            else -> false
        }
    }
}
