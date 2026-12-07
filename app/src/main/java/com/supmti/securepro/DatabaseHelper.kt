package com.supmti.securepro

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Classe unique pour gérer la base de données SQLite de SecurePro
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, NOM_BDD, null, VERSION_BDD) {

    companion object {
        private const val NOM_BDD = "securepro.db"
        private const val VERSION_BDD = 4

        // Noms des tables
        private const val TABLE_UTILISATEURS = "utilisateurs"
        private const val TABLE_AGENTS = "agents"
        private const val TABLE_OFFRES = "offres"
        private const val TABLE_CANDIDATURES = "candidatures"
    }

    // Création des 3 tables et insertion des données de départ
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_UTILISATEURS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                mot_de_passe TEXT NOT NULL,
                role TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_AGENTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                matricule TEXT NOT NULL,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                telephone TEXT NOT NULL,
                email TEXT NOT NULL,
                ville TEXT NOT NULL,
                specialite TEXT NOT NULL,
                experience INTEGER NOT NULL,
                statut TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_OFFRES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                intitule TEXT NOT NULL,
                specialite TEXT NOT NULL,
                nombre_postes INTEGER NOT NULL,
                entreprise TEXT NOT NULL,
                lieu TEXT NOT NULL,
                type_contrat TEXT NOT NULL,
                regime TEXT NOT NULL,
                salaire_min INTEGER NOT NULL,
                salaire_max INTEGER NOT NULL,
                date_prise_fonction TEXT NOT NULL,
                exigences TEXT NOT NULL,
                statut TEXT NOT NULL,
                cree_par_email TEXT NOT NULL
            )
            """.trimIndent()
        )

        creerTableCandidatures(db)

        insererDonneesInitiales(db)
    }

    // Ajoute la table des candidatures sans effacer les comptes, agents ou offres existants
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 4) {
            creerTableCandidatures(db)
        }
    }

    private fun creerTableCandidatures(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_CANDIDATURES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                offre_id INTEGER NOT NULL,
                agent_email TEXT NOT NULL COLLATE NOCASE,
                agent_nom TEXT NOT NULL,
                agent_prenom TEXT NOT NULL,
                agent_matricule TEXT NOT NULL,
                agent_telephone TEXT NOT NULL,
                agent_ville TEXT NOT NULL,
                agent_specialite TEXT NOT NULL,
                agent_experience INTEGER NOT NULL,
                date_candidature TEXT NOT NULL,
                statut TEXT NOT NULL DEFAULT 'EN_ATTENTE',
                UNIQUE(offre_id, agent_email)
            )
            """.trimIndent()
        )
    }

    // Insertion des 3 comptes (Admin, Agence, Agent), des 5 agents et des 2 offres d'exemple
    private fun insererDonneesInitiales(db: SQLiteDatabase) {
        val utilisateursInitiaux = listOf(
            Utilisateur(nom = "Admin", email = "admin@securepro.ci", motDePasse = "admin123", role = Permissions.ROLE_ADMIN),
            Utilisateur(nom = "ABC SARL", email = "agence@securepro.ci", motDePasse = "agence123", role = Permissions.ROLE_AGENCE),
            Utilisateur(nom = "Jean Dupont", email = "agent@securepro.ci", motDePasse = "agent123", role = Permissions.ROLE_AGENT)
        )
        for (utilisateur in utilisateursInitiaux) {
            val valeurs = ContentValues().apply {
                put("nom", utilisateur.nom)
                put("email", utilisateur.email)
                put("mot_de_passe", utilisateur.motDePasse)
                put("role", utilisateur.role)
            }
            db.insert(TABLE_UTILISATEURS, null, valeurs)
        }

        // 5 agents d'exemple à Abidjan
        val agentsInitiaux = listOf(
            Agent(
                matricule = "AGT-001",
                nom = "Dupont",
                prenom = "Jean",
                telephone = "+225 07 11 22 33 44",
                email = "agent@securepro.ci",
                ville = "Abidjan",
                specialite = "Surveillance & contrôle d'accès",
                experience = 5,
                statut = "Disponible"
            ),
            Agent(
                matricule = "AGT-002",
                nom = "Traoré",
                prenom = "Marie",
                telephone = "+225 05 22 33 44 55",
                email = "marie.traore@securepro.ci",
                ville = "Abidjan",
                specialite = "Vidéosurveillance",
                experience = 4,
                statut = "Affecté"
            ),
            Agent(
                matricule = "AGT-003",
                nom = "Koffi",
                prenom = "Paul",
                telephone = "+225 01 33 44 55 66",
                email = "paul.koffi@securepro.ci",
                ville = "Abidjan",
                specialite = "Rondes de nuit",
                experience = 3,
                statut = "Disponible"
            ),
            Agent(
                matricule = "AGT-004",
                nom = "Diallo",
                prenom = "Aminata",
                telephone = "+225 07 44 55 66 77",
                email = "aminata.diallo@securepro.ci",
                ville = "Abidjan",
                specialite = "Surveillance & contrôle d'accès",
                experience = 2,
                statut = "Indisponible"
            ),
            Agent(
                matricule = "AGT-005",
                nom = "Konan",
                prenom = "Marc",
                telephone = "+225 05 55 66 77 88",
                email = "marc.konan@securepro.ci",
                ville = "Abidjan",
                specialite = "Maître-chien",
                experience = 6,
                statut = "Disponible"
            )
        )
        for (agent in agentsInitiaux) {
            db.insert(TABLE_AGENTS, null, agentVersContentValues(agent))
        }

        // 2 offres d'exemple associées chacune à leur créateur
        val offresInitiales = listOf(
            Offre(
                intitule = "Agent de Surveillance & Ronde",
                specialite = "Surveillance & contrôle d'accès",
                nombrePostes = 3,
                entreprise = "ABC SARL",
                lieu = "Abidjan, Plateau",
                typeContrat = "CDI",
                regime = "Jour",
                salaireMin = 120000,
                salaireMax = 160000,
                datePriseFonction = "2026-05-01",
                exigences = "Certification CQP-APS obligatoire, Expérience min. 2 ans",
                statut = StatutOffre.PUBLIEE,
                creeParEmail = "agence@securepro.ci"
            ),
            Offre(
                intitule = "Agent Maître-Chien de Nuit",
                specialite = "Maître-chien",
                nombrePostes = 2,
                entreprise = "Port Autonome d'Abidjan",
                lieu = "Abidjan, Treichville",
                typeContrat = "CDD",
                regime = "Nuit",
                salaireMin = 150000,
                salaireMax = 200000,
                datePriseFonction = "2026-05-15",
                exigences = "Certification CQP-APS obligatoire, Permis B requis, Aptitude travail de nuit",
                statut = StatutOffre.BROUILLON,
                creeParEmail = "admin@securepro.ci"
            )
        )
        for (offre in offresInitiales) {
            db.insert(TABLE_OFFRES, null, offreVersContentValues(offre))
        }
    }

    // --- UTILISATEURS ET RÔLES ---

    // Vérifie les identifiants lors de la connexion et retourne l'utilisateur trouvé
    fun verifierConnexion(email: String, motDePasse: String): Utilisateur? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_UTILISATEURS WHERE email = ? AND mot_de_passe = ?",
            arrayOf(email, motDePasse)
        )
        var utilisateur: Utilisateur? = null
        if (cursor.moveToNext()) {
            utilisateur = curseurVersUtilisateur(cursor)
        }
        cursor.close()
        return utilisateur
    }

    // Vérifie si une adresse e-mail est déjà enregistrée
    fun emailExiste(email: String): Boolean {
        val total = compterParRequete(
            "SELECT COUNT(*) FROM $TABLE_UTILISATEURS WHERE email = ?",
            arrayOf(email)
        )
        return total > 0
    }

    // Enregistre un nouvel utilisateur (Agence ou Agent)
    fun ajouterUtilisateur(utilisateur: Utilisateur): Long {
        val db = writableDatabase
        val valeurs = ContentValues().apply {
            put("nom", utilisateur.nom)
            put("email", utilisateur.email)
            put("mot_de_passe", utilisateur.motDePasse)
            put("role", utilisateur.role)
        }
        return db.insert(TABLE_UTILISATEURS, null, valeurs)
    }

    // Récupère la liste des comptes utilisateurs (réservé à l'Administrateur)
    fun getTousLesUtilisateurs(): List<Utilisateur> {
        val liste = mutableListOf<Utilisateur>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_UTILISATEURS ORDER BY id ASC", null)
        while (cursor.moveToNext()) {
            liste.add(curseurVersUtilisateur(cursor))
        }
        cursor.close()
        return liste
    }

    // Modifie le rôle d'un utilisateur (réservé à l'Administrateur)
    fun modifierRoleUtilisateur(id: Long, nouveauRole: String): Int {
        val db = writableDatabase
        val valeurs = ContentValues().apply {
            put("role", nouveauRole)
        }
        return db.update(TABLE_UTILISATEURS, valeurs, "id = ?", arrayOf(id.toString()))
    }

    // Supprime un compte utilisateur par son identifiant
    fun supprimerUtilisateur(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_UTILISATEURS, "id = ?", arrayOf(id.toString()))
    }

    // --- STATISTIQUES DU TABLEAU DE BORD ---

    // Exécute une requête COUNT et retourne le résultat
    private fun compterParRequete(requete: String, arguments: Array<String>? = null): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(requete, arguments)
        var total = 0
        if (cursor.moveToNext()) {
            total = cursor.getInt(0)
        }
        cursor.close()
        return total
    }

    // Compte le nombre total d'agents
    fun compterAgents(): Int {
        return compterParRequete("SELECT COUNT(*) FROM $TABLE_AGENTS")
    }

    // Compte les agents selon leur statut (Disponible, Affecté, Indisponible)
    fun compterAgentsParStatut(statut: String): Int {
        return compterParRequete(
            "SELECT COUNT(*) FROM $TABLE_AGENTS WHERE statut = ?",
            arrayOf(statut)
        )
    }

    // Compte uniquement les offres publiées (toutes entreprises)
    fun compterOffresPubliees(): Int {
        return compterParRequete(
            "SELECT COUNT(*) FROM $TABLE_OFFRES WHERE statut = ?",
            arrayOf(StatutOffre.PUBLIEE.name)
        )
    }

    // Compte les offres créées par une agence donnée
    fun compterOffresParCreateur(email: String): Int {
        return compterParRequete(
            "SELECT COUNT(*) FROM $TABLE_OFFRES WHERE cree_par_email = ?",
            arrayOf(email)
        )
    }

    // Compte les offres d'une agence selon un statut (PUBLIEE ou BROUILLON)
    fun compterOffresParCreateurEtStatut(email: String, statut: StatutOffre): Int {
        return compterParRequete(
            "SELECT COUNT(*) FROM $TABLE_OFFRES WHERE cree_par_email = ? AND statut = ?",
            arrayOf(email, statut.name)
        )
    }

    // --- GESTION DES AGENTS ---

    // Récupère la liste complète des agents (réservé à l'Administrateur)
    fun getTousLesAgents(): List<Agent> {
        val liste = mutableListOf<Agent>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_AGENTS ORDER BY id ASC", null)
        while (cursor.moveToNext()) {
            liste.add(curseurVersAgent(cursor))
        }
        cursor.close()
        return liste
    }

    // Recherche parmi tous les agents (Administrateur)
    fun rechercherAgents(recherche: String): List<Agent> {
        if (recherche.isBlank()) {
            return getTousLesAgents()
        }
        val liste = mutableListOf<Agent>()
        val motif = "%${recherche.trim()}%"
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_AGENTS WHERE nom LIKE ? OR prenom LIKE ? OR matricule LIKE ? ORDER BY id ASC",
            arrayOf(motif, motif, motif)
        )
        while (cursor.moveToNext()) {
            liste.add(curseurVersAgent(cursor))
        }
        cursor.close()
        return liste
    }

    // Récupère uniquement les agents disponibles (pour les agences)
    fun getAgentsDisponibles(): List<Agent> {
        val liste = mutableListOf<Agent>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_AGENTS WHERE statut = ? ORDER BY id ASC",
            arrayOf("Disponible")
        )
        while (cursor.moveToNext()) {
            liste.add(curseurVersAgent(cursor))
        }
        cursor.close()
        return liste
    }

    // Recherche uniquement parmi les agents disponibles (pour les agences)
    fun rechercherAgentsDisponibles(recherche: String): List<Agent> {
        if (recherche.isBlank()) {
            return getAgentsDisponibles()
        }
        val liste = mutableListOf<Agent>()
        val motif = "%${recherche.trim()}%"
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_AGENTS WHERE statut = ? AND (nom LIKE ? OR prenom LIKE ? OR matricule LIKE ?) ORDER BY id ASC",
            arrayOf("Disponible", motif, motif, motif)
        )
        while (cursor.moveToNext()) {
            liste.add(curseurVersAgent(cursor))
        }
        cursor.close()
        return liste
    }

    // Récupère un agent à partir de son identifiant
    fun getAgentParId(id: Long): Agent? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_AGENTS WHERE id = ?",
            arrayOf(id.toString())
        )
        var agent: Agent? = null
        if (cursor.moveToNext()) {
            agent = curseurVersAgent(cursor)
        }
        cursor.close()
        return agent
    }

    // Récupère un agent à partir de son adresse e-mail (pour le compte Agent)
    fun getAgentParEmail(email: String): Agent? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_AGENTS WHERE email = ? LIMIT 1",
            arrayOf(email)
        )
        var agent: Agent? = null
        if (cursor.moveToNext()) {
            agent = curseurVersAgent(cursor)
        }
        cursor.close()
        return agent
    }

    // Ajoute un nouvel agent avec génération automatique du matricule
    fun ajouterAgent(agent: Agent): Long {
        val db = writableDatabase
        val matriculeFinal = if (agent.matricule.isBlank()) {
            genererMatricule(db)
        } else {
            agent.matricule
        }
        val valeurs = agentVersContentValues(agent.copy(matricule = matriculeFinal))
        return db.insert(TABLE_AGENTS, null, valeurs)
    }

    // Met à jour les informations d'un agent existant
    fun modifierAgent(agent: Agent): Int {
        val db = writableDatabase
        val valeurs = agentVersContentValues(agent)
        return db.update(TABLE_AGENTS, valeurs, "id = ?", arrayOf(agent.id.toString()))
    }

    // Supprime un agent par son identifiant
    fun supprimerAgent(id: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_AGENTS, "id = ?", arrayOf(id.toString()))
    }

    // Génère un matricule unique de type AGT-006
    private fun genererMatricule(db: SQLiteDatabase): String {
        val cursor = db.rawQuery("SELECT MAX(id) FROM $TABLE_AGENTS", null)
        var maxId = 0L
        if (cursor.moveToNext()) {
            maxId = cursor.getLong(0)
        }
        cursor.close()
        val prochainNumero = maxId + 1
        return "AGT-" + prochainNumero.toString().padStart(3, '0')
    }

    // --- GESTION DES OFFRES ---

    // Récupère toutes les offres (Administrateur)
    fun getToutesLesOffres(): List<Offre> {
        val liste = mutableListOf<Offre>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_OFFRES ORDER BY id DESC", null)
        while (cursor.moveToNext()) {
            liste.add(curseurVersOffre(cursor))
        }
        cursor.close()
        return liste
    }

    // Récupère uniquement les offres créées par une agence donnée
    fun getOffresParCreateur(email: String): List<Offre> {
        val liste = mutableListOf<Offre>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_OFFRES WHERE cree_par_email = ? ORDER BY id DESC",
            arrayOf(email)
        )
        while (cursor.moveToNext()) {
            liste.add(curseurVersOffre(cursor))
        }
        cursor.close()
        return liste
    }

    // Récupère uniquement les offres publiées (pour les agents)
    fun getOffresPubliees(): List<Offre> {
        val liste = mutableListOf<Offre>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_OFFRES WHERE statut = ? ORDER BY id DESC",
            arrayOf(StatutOffre.PUBLIEE.name)
        )
        while (cursor.moveToNext()) {
            liste.add(curseurVersOffre(cursor))
        }
        cursor.close()
        return liste
    }

    fun getOffreParId(id: Long): Offre? {
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_OFFRES WHERE id = ?",
            arrayOf(id.toString())
        )
        val offre = if (cursor.moveToFirst()) curseurVersOffre(cursor) else null
        cursor.close()
        return offre
    }

    fun getCandidaturePourOffre(offreId: Long, agentEmail: String): Candidature? {
        return rechercherCandidatures(
            "c.offre_id = ? AND c.agent_email = ? COLLATE NOCASE",
            arrayOf(offreId.toString(), agentEmail)
        ).firstOrNull()
    }

    fun getCandidaturesParAgent(agentEmail: String): List<Candidature> {
        return rechercherCandidatures(
            "c.agent_email = ? COLLATE NOCASE",
            arrayOf(agentEmail)
        )
    }

    fun getCandidaturesParAgence(emailAgence: String): List<Candidature> {
        return rechercherCandidatures(
            "o.cree_par_email = ? COLLATE NOCASE",
            arrayOf(emailAgence)
        )
    }

    fun getCandidatureParId(id: Long): Candidature? {
        return rechercherCandidatures("c.id = ?", arrayOf(id.toString())).firstOrNull()
    }

    fun postuler(offreId: Long, agentEmail: String): Long {
        val offre = getOffreParId(offreId) ?: return -1
        if (offre.statut != StatutOffre.PUBLIEE) return -1
        val agent = getAgentParEmail(agentEmail) ?: return -1
        val valeurs = ContentValues().apply {
            put("offre_id", offreId)
            put("agent_email", agent.email)
            put("agent_nom", agent.nom)
            put("agent_prenom", agent.prenom)
            put("agent_matricule", agent.matricule)
            put("agent_telephone", agent.telephone)
            put("agent_ville", agent.ville)
            put("agent_specialite", agent.specialite)
            put("agent_experience", agent.experience)
            put("date_candidature", java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(java.util.Date()))
            put("statut", StatutCandidature.EN_ATTENTE.name)
        }
        return writableDatabase.insertWithOnConflict(
            TABLE_CANDIDATURES,
            null,
            valeurs,
            SQLiteDatabase.CONFLICT_IGNORE
        )
    }

    fun mettreAJourStatutCandidature(id: Long, emailAgence: String, statut: StatutCandidature): Int {
        if (statut == StatutCandidature.EN_ATTENTE) return 0
        val valeurs = ContentValues().apply { put("statut", statut.name) }
        return writableDatabase.update(
            TABLE_CANDIDATURES,
            valeurs,
            "id = ? AND statut = ? AND offre_id IN (SELECT id FROM $TABLE_OFFRES WHERE cree_par_email = ? COLLATE NOCASE)",
            arrayOf(id.toString(), StatutCandidature.EN_ATTENTE.name, emailAgence)
        )
    }

    // Ajoute une nouvelle offre de recrutement
    fun ajouterOffre(offre: Offre): Long {
        val db = writableDatabase
        return db.insert(TABLE_OFFRES, null, offreVersContentValues(offre))
    }

    // Supprime une offre par son identifiant
    fun supprimerOffre(id: Long): Int {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_CANDIDATURES, "offre_id = ?", arrayOf(id.toString()))
            val resultat = db.delete(TABLE_OFFRES, "id = ?", arrayOf(id.toString()))
            db.setTransactionSuccessful()
            return resultat
        } finally {
            db.endTransaction()
        }
    }

    private fun rechercherCandidatures(condition: String, arguments: Array<String>): List<Candidature> {
        val liste = mutableListOf<Candidature>()
        val cursor = readableDatabase.rawQuery(
            """
            SELECT c.id, c.offre_id, c.agent_email, c.agent_nom, c.agent_prenom,
                   c.agent_matricule, c.agent_telephone, c.agent_ville, c.agent_specialite,
                   c.agent_experience, c.date_candidature, c.statut,
                   o.intitule AS offre_intitule, o.entreprise
            FROM $TABLE_CANDIDATURES c
            INNER JOIN $TABLE_OFFRES o ON o.id = c.offre_id
            WHERE $condition
            ORDER BY c.id DESC
            """.trimIndent(),
            arguments
        )
        while (cursor.moveToNext()) {
            liste.add(curseurVersCandidature(cursor))
        }
        cursor.close()
        return liste
    }

    // --- FONCTIONS DE CONVERSION ---

    // Construit un objet Utilisateur à partir du Cursor
    private fun curseurVersUtilisateur(cursor: Cursor): Utilisateur {
        return Utilisateur(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            nom = cursor.getString(cursor.getColumnIndexOrThrow("nom")),
            email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
            motDePasse = cursor.getString(cursor.getColumnIndexOrThrow("mot_de_passe")),
            role = cursor.getString(cursor.getColumnIndexOrThrow("role"))
        )
    }

    // Convertit un objet Agent en ContentValues pour SQLite
    private fun agentVersContentValues(agent: Agent): ContentValues {
        return ContentValues().apply {
            put("matricule", agent.matricule)
            put("nom", agent.nom)
            put("prenom", agent.prenom)
            put("telephone", agent.telephone)
            put("email", agent.email)
            put("ville", agent.ville)
            put("specialite", agent.specialite)
            put("experience", agent.experience)
            put("statut", agent.statut)
        }
    }

    // Construit un objet Agent à partir d'une ligne du Cursor
    private fun curseurVersAgent(cursor: Cursor): Agent {
        return Agent(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            matricule = cursor.getString(cursor.getColumnIndexOrThrow("matricule")),
            nom = cursor.getString(cursor.getColumnIndexOrThrow("nom")),
            prenom = cursor.getString(cursor.getColumnIndexOrThrow("prenom")),
            telephone = cursor.getString(cursor.getColumnIndexOrThrow("telephone")),
            email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
            ville = cursor.getString(cursor.getColumnIndexOrThrow("ville")),
            specialite = cursor.getString(cursor.getColumnIndexOrThrow("specialite")),
            experience = cursor.getInt(cursor.getColumnIndexOrThrow("experience")),
            statut = cursor.getString(cursor.getColumnIndexOrThrow("statut"))
        )
    }

    // Convertit un objet Offre en ContentValues pour SQLite
    private fun offreVersContentValues(offre: Offre): ContentValues {
        return ContentValues().apply {
            put("intitule", offre.intitule)
            put("specialite", offre.specialite)
            put("nombre_postes", offre.nombrePostes)
            put("entreprise", offre.entreprise)
            put("lieu", offre.lieu)
            put("type_contrat", offre.typeContrat)
            put("regime", offre.regime)
            put("salaire_min", offre.salaireMin)
            put("salaire_max", offre.salaireMax)
            put("date_prise_fonction", offre.datePriseFonction)
            put("exigences", offre.exigences)
            put("statut", offre.statut.name)
            put("cree_par_email", offre.creeParEmail)
        }
    }

    // Construit un objet Offre à partir d'une ligne du Cursor
    private fun curseurVersOffre(cursor: Cursor): Offre {
        val statutTexte = cursor.getString(cursor.getColumnIndexOrThrow("statut"))
        return Offre(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            intitule = cursor.getString(cursor.getColumnIndexOrThrow("intitule")),
            specialite = cursor.getString(cursor.getColumnIndexOrThrow("specialite")),
            nombrePostes = cursor.getInt(cursor.getColumnIndexOrThrow("nombre_postes")),
            entreprise = cursor.getString(cursor.getColumnIndexOrThrow("entreprise")),
            lieu = cursor.getString(cursor.getColumnIndexOrThrow("lieu")),
            typeContrat = cursor.getString(cursor.getColumnIndexOrThrow("type_contrat")),
            regime = cursor.getString(cursor.getColumnIndexOrThrow("regime")),
            salaireMin = cursor.getInt(cursor.getColumnIndexOrThrow("salaire_min")),
            salaireMax = cursor.getInt(cursor.getColumnIndexOrThrow("salaire_max")),
            datePriseFonction = cursor.getString(cursor.getColumnIndexOrThrow("date_prise_fonction")),
            exigences = cursor.getString(cursor.getColumnIndexOrThrow("exigences")),
            statut = StatutOffre.valueOf(statutTexte),
            creeParEmail = cursor.getString(cursor.getColumnIndexOrThrow("cree_par_email"))
        )
    }

    private fun curseurVersCandidature(cursor: Cursor): Candidature {
        return Candidature(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            offreId = cursor.getLong(cursor.getColumnIndexOrThrow("offre_id")),
            agentEmail = cursor.getString(cursor.getColumnIndexOrThrow("agent_email")),
            agentNom = cursor.getString(cursor.getColumnIndexOrThrow("agent_nom")),
            agentPrenom = cursor.getString(cursor.getColumnIndexOrThrow("agent_prenom")),
            agentMatricule = cursor.getString(cursor.getColumnIndexOrThrow("agent_matricule")),
            agentTelephone = cursor.getString(cursor.getColumnIndexOrThrow("agent_telephone")),
            agentVille = cursor.getString(cursor.getColumnIndexOrThrow("agent_ville")),
            agentSpecialite = cursor.getString(cursor.getColumnIndexOrThrow("agent_specialite")),
            agentExperience = cursor.getInt(cursor.getColumnIndexOrThrow("agent_experience")),
            offreIntitule = cursor.getString(cursor.getColumnIndexOrThrow("offre_intitule")),
            entreprise = cursor.getString(cursor.getColumnIndexOrThrow("entreprise")),
            dateCandidature = cursor.getString(cursor.getColumnIndexOrThrow("date_candidature")),
            statut = StatutCandidature.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("statut")))
        )
    }
}
