package com.supmti.securepro

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

// Écran unique utilisé pour ajouter ou modifier un agent (protégé par permissions)
class AjoutAgentActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var agentId: Long = -1L
    private var matriculeExistant: String = ""
    private lateinit var roleUtilisateur: String
    private lateinit var emailUtilisateur: String

    private lateinit var etNom: EditText
    private lateinit var etPrenom: EditText
    private lateinit var etTelephone: EditText
    private lateinit var etEmailAgent: EditText
    private lateinit var etVille: EditText
    private lateinit var spinnerSpecialite: Spinner
    private lateinit var etExperience: EditText
    private lateinit var rgStatut: RadioGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        roleUtilisateur = Permissions.lireRole(this)
        emailUtilisateur = Permissions.lireEmail(this)
        agentId = intent.getLongExtra("ID", -1L)

        // Une agence n'a pas le droit de créer ou modifier des agents
        if (Permissions.estAgence(roleUtilisateur)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Un Agent qui crée son propre profil ne doit pas contourner son propre compte
        if (Permissions.estAgent(roleUtilisateur) && agentId == -1L && emailUtilisateur.isEmpty()) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_ajout_agent)

        // Barre d'outils avec retour
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarAjoutAgent)
        toolbar.setNavigationOnClickListener { finish() }

        // Adaptation aux barres système
        val paddingHautInitial = toolbar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            toolbar.setPadding(toolbar.paddingLeft, paddingHautInitial + bars.top, toolbar.paddingRight, toolbar.paddingBottom)
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)

        // Liaison des champs du formulaire
        etNom = findViewById(R.id.etNom)
        etPrenom = findViewById(R.id.etPrenom)
        etTelephone = findViewById(R.id.etTelephone)
        etEmailAgent = findViewById(R.id.etEmailAgent)
        etVille = findViewById(R.id.etVille)
        spinnerSpecialite = findViewById(R.id.spinnerSpecialite)
        etExperience = findViewById(R.id.etExperience)
        rgStatut = findViewById(R.id.rgStatut)

        // Remplissage du Spinner avec la liste fixe des spécialités
        val adaptateurSpinner = ArrayAdapter.createFromResource(
            this,
            R.array.specialites_array,
            android.R.layout.simple_spinner_item
        )
        adaptateurSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSpecialite.adapter = adaptateurSpinner

        // Si un ID est reçu, on passe en mode modification
        if (agentId != -1L) {
            toolbar.title = getString(R.string.titre_modifier_agent)
            chargerDonneesAgent()
        } else if (Permissions.estAgent(roleUtilisateur)) {
            // Un Agent qui crée sa fiche garde son propre e-mail verrouillé
            val nomPrefill = intent.getStringExtra("NOM_PREFILL")
            etEmailAgent.setText(emailUtilisateur)
            etEmailAgent.isEnabled = false
            if (!nomPrefill.isNullOrEmpty()) etNom.setText(nomPrefill)
        }

        // Un Agent modifiant son profil ne peut pas changer son e-mail de liaison
        if (Permissions.estAgent(roleUtilisateur)) {
            etEmailAgent.isEnabled = false
        }

        // Enregistrement au clic sur le bouton
        findViewById<MaterialButton>(R.id.btnEnregistrerAgent).setOnClickListener {
            enregistrerAgent()
        }
    }

    // Pré-remplit les champs avec les données de l'agent à modifier après vérification des droits
    private fun chargerDonneesAgent() {
        val agent = dbHelper.getAgentParId(agentId)
        if (agent == null) {
            Toast.makeText(this, R.string.erreur_chargement, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Vérifie que l'utilisateur a bien le droit de modifier cette fiche
        if (!Permissions.peutModifierAgent(roleUtilisateur, emailUtilisateur, agent)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        matriculeExistant = agent.matricule
        etNom.setText(agent.nom)
        etPrenom.setText(agent.prenom)
        etTelephone.setText(agent.telephone)
        etEmailAgent.setText(agent.email)
        etVille.setText(agent.ville)
        etExperience.setText(agent.experience.toString())

        // Sélection de la spécialité dans le Spinner
        val specialites = resources.getStringArray(R.array.specialites_array)
        val index = specialites.indexOf(agent.specialite)
        if (index >= 0) {
            spinnerSpecialite.setSelection(index)
        }

        // Sélection du bouton radio correspondant au statut
        when (agent.statut) {
            getString(R.string.statut_affecte) -> rgStatut.check(R.id.rbAffecte)
            getString(R.string.statut_indisponible) -> rgStatut.check(R.id.rbIndisponible)
            else -> rgStatut.check(R.id.rbDisponible)
        }
    }

    // Vérifie qu'un champ texte n'est pas vide
    private fun verifierChampNonVide(champ: EditText): Boolean {
        if (champ.text.toString().trim().isEmpty()) {
            champ.error = getString(R.string.champ_obligatoire)
            return false
        }
        return true
    }

    // Valide le formulaire puis effectue un INSERT ou un UPDATE dans SQLite
    private fun enregistrerAgent() {
        var valide = true
        if (!verifierChampNonVide(etNom)) valide = false
        if (!verifierChampNonVide(etPrenom)) valide = false
        if (!verifierChampNonVide(etTelephone)) valide = false
        if (!verifierChampNonVide(etEmailAgent)) valide = false
        if (!verifierChampNonVide(etVille)) valide = false
        if (!verifierChampNonVide(etExperience)) valide = false
        if (!valide) return

        val experience = etExperience.text.toString().trim().toIntOrNull()
        if (experience == null) {
            etExperience.error = getString(R.string.champ_obligatoire)
            return
        }

        val statutChoisi = when (rgStatut.checkedRadioButtonId) {
            R.id.rbAffecte -> getString(R.string.statut_affecte)
            R.id.rbIndisponible -> getString(R.string.statut_indisponible)
            else -> getString(R.string.statut_disponible)
        }

        val emailFinal = if (Permissions.estAgent(roleUtilisateur)) {
            emailUtilisateur
        } else {
            etEmailAgent.text.toString().trim()
        }

        val agent = Agent(
            id = if (agentId != -1L) agentId else 0L,
            matricule = matriculeExistant,
            nom = etNom.text.toString().trim(),
            prenom = etPrenom.text.toString().trim(),
            telephone = etTelephone.text.toString().trim(),
            email = emailFinal,
            ville = etVille.text.toString().trim(),
            specialite = spinnerSpecialite.selectedItem.toString(),
            experience = experience,
            statut = statutChoisi
        )

        if (agentId != -1L) {
            dbHelper.modifierAgent(agent)
            Toast.makeText(this, R.string.toast_agent_modifie, Toast.LENGTH_SHORT).show()
        } else {
            dbHelper.ajouterAgent(agent)
            Toast.makeText(this, R.string.toast_agent_ajoute, Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
