package com.supmti.securepro

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import java.util.Calendar

// Écran de création et de publication d'une offre (réservé à l'Admin et à l'Agence)
class PublierOffreActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var nombrePostes: Int = 1
    private var datePriseFonction: String = ""
    private lateinit var roleUtilisateur: String
    private lateinit var emailUtilisateur: String

    private lateinit var etIntituleOffre: EditText
    private lateinit var spinnerSpecialiteOffre: Spinner
    private lateinit var tvNombrePostes: TextView
    private lateinit var etEntreprise: EditText
    private lateinit var etLieu: EditText
    private lateinit var rgTypeContrat: RadioGroup
    private lateinit var rgRegime: RadioGroup
    private lateinit var etSalaireMin: EditText
    private lateinit var etSalaireMax: EditText
    private lateinit var btnChoisirDate: MaterialButton
    private lateinit var cbExigenceCqp: CheckBox
    private lateinit var cbExigencePermis: CheckBox
    private lateinit var cbExigenceExperience: CheckBox
    private lateinit var cbExigenceNuit: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Contrôle de permission : un Agent ne peut pas publier d'offre
        roleUtilisateur = Permissions.lireRole(this)
        emailUtilisateur = Permissions.lireEmail(this)
        if (!Permissions.peutPublierOffre(roleUtilisateur)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_publier_offre)

        // Barre d'outils avec retour
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarPublierOffre)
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

        // Liaison des vues du formulaire
        etIntituleOffre = findViewById(R.id.etIntituleOffre)
        spinnerSpecialiteOffre = findViewById(R.id.spinnerSpecialiteOffre)
        tvNombrePostes = findViewById(R.id.tvNombrePostes)
        etEntreprise = findViewById(R.id.etEntreprise)
        etLieu = findViewById(R.id.etLieu)
        rgTypeContrat = findViewById(R.id.rgTypeContrat)
        rgRegime = findViewById(R.id.rgRegime)
        etSalaireMin = findViewById(R.id.etSalaireMin)
        etSalaireMax = findViewById(R.id.etSalaireMax)
        btnChoisirDate = findViewById(R.id.btnChoisirDate)
        cbExigenceCqp = findViewById(R.id.cbExigenceCqp)
        cbExigencePermis = findViewById(R.id.cbExigencePermis)
        cbExigenceExperience = findViewById(R.id.cbExigenceExperience)
        cbExigenceNuit = findViewById(R.id.cbExigenceNuit)

        // Pré-remplissage du nom de l'entreprise pour un compte Agence
        if (Permissions.estAgence(roleUtilisateur)) {
            etEntreprise.setText(Permissions.lireNom(this))
        }

        // Remplissage du Spinner avec la liste fixe des spécialités
        val adaptateurSpinner = ArrayAdapter.createFromResource(
            this,
            R.array.specialites_array,
            android.R.layout.simple_spinner_item
        )
        adaptateurSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSpecialiteOffre.adapter = adaptateurSpinner

        // Sélecteur - / + du nombre de postes
        tvNombrePostes.text = nombrePostes.toString()
        findViewById<MaterialButton>(R.id.btnMoinsPostes).setOnClickListener {
            if (nombrePostes > 1) {
                nombrePostes--
                tvNombrePostes.text = nombrePostes.toString()
            }
        }
        findViewById<MaterialButton>(R.id.btnPlusPostes).setOnClickListener {
            nombrePostes++
            tvNombrePostes.text = nombrePostes.toString()
        }

        // Ouverture du DatePickerDialog pour la date de prise de poste
        btnChoisirDate.setOnClickListener {
            ouvrirSelecteurDate()
        }

        // Bouton Publier (statut PUBLIEE)
        findViewById<MaterialButton>(R.id.btnPublierOffre).setOnClickListener {
            enregistrerOffre(StatutOffre.PUBLIEE)
        }

        // Bouton Enregistrer comme brouillon (statut BROUILLON)
        findViewById<MaterialButton>(R.id.btnEnregistrerBrouillon).setOnClickListener {
            enregistrerOffre(StatutOffre.BROUILLON)
        }
    }

    // Affiche le DatePickerDialog et stocke la date au format yyyy-mm-dd
    private fun ouvrirSelecteurDate() {
        val calendrier = Calendar.getInstance()
        val dialog = DatePickerDialog(
            this,
            { _, annee, mois, jour ->
                val moisFormate = (mois + 1).toString().padStart(2, '0')
                val jourFormate = jour.toString().padStart(2, '0')
                datePriseFonction = "$annee-$moisFormate-$jourFormate"
                btnChoisirDate.text = datePriseFonction
            },
            calendrier.get(Calendar.YEAR),
            calendrier.get(Calendar.MONTH),
            calendrier.get(Calendar.DAY_OF_MONTH)
        )
        dialog.show()
    }

    // Vérifie qu'un champ EditText obligatoire n'est pas vide
    private fun verifierChampNonVide(champ: EditText): Boolean {
        if (champ.text.toString().trim().isEmpty()) {
            champ.error = getString(R.string.champ_obligatoire)
            return false
        }
        return true
    }

    // Valide le formulaire puis insère l'offre associée au compte créateur dans SQLite
    private fun enregistrerOffre(statut: StatutOffre) {
        var valide = true
        if (!verifierChampNonVide(etIntituleOffre)) valide = false
        if (!verifierChampNonVide(etEntreprise)) valide = false
        if (!verifierChampNonVide(etLieu)) valide = false
        if (!verifierChampNonVide(etSalaireMin)) valide = false
        if (!verifierChampNonVide(etSalaireMax)) valide = false
        if (!valide) return

        val salaireMin = etSalaireMin.text.toString().trim().toIntOrNull()
        val salaireMax = etSalaireMax.text.toString().trim().toIntOrNull()
        if (salaireMin == null || salaireMax == null) {
            if (salaireMin == null) etSalaireMin.error = getString(R.string.champ_obligatoire)
            if (salaireMax == null) etSalaireMax.error = getString(R.string.champ_obligatoire)
            return
        }
        if (salaireMax < salaireMin) {
            etSalaireMax.error = getString(R.string.erreur_salaire_invalide)
            return
        }

        if (datePriseFonction.isEmpty()) {
            Toast.makeText(this, R.string.erreur_date_obligatoire, Toast.LENGTH_SHORT).show()
            return
        }

        // Récupération du type de contrat
        val typeContrat = when (rgTypeContrat.checkedRadioButtonId) {
            R.id.rbCdd -> getString(R.string.contrat_cdd)
            R.id.rbTemporaire -> getString(R.string.contrat_temporaire)
            else -> getString(R.string.contrat_cdi)
        }

        // Récupération du régime horaire
        val regime = when (rgRegime.checkedRadioButtonId) {
            R.id.rbNuit -> getString(R.string.regime_nuit)
            R.id.rb24_48 -> getString(R.string.regime_24_48)
            else -> getString(R.string.regime_jour)
        }

        // Récupération des exigences cochées séparées par une virgule
        val casesExigences = listOf(cbExigenceCqp, cbExigencePermis, cbExigenceExperience, cbExigenceNuit)
        val exigences = casesExigences
            .filter { it.isChecked }
            .joinToString(", ") { it.text.toString() }

        val offre = Offre(
            intitule = etIntituleOffre.text.toString().trim(),
            specialite = spinnerSpecialiteOffre.selectedItem.toString(),
            nombrePostes = nombrePostes,
            entreprise = etEntreprise.text.toString().trim(),
            lieu = etLieu.text.toString().trim(),
            typeContrat = typeContrat,
            regime = regime,
            salaireMin = salaireMin,
            salaireMax = salaireMax,
            datePriseFonction = datePriseFonction,
            exigences = exigences,
            statut = statut,
            creeParEmail = emailUtilisateur
        )

        dbHelper.ajouterOffre(offre)

        val messageSucces = if (statut == StatutOffre.PUBLIEE) {
            R.string.toast_offre_publiee
        } else {
            R.string.toast_offre_brouillon
        }
        Toast.makeText(this, messageSucces, Toast.LENGTH_SHORT).show()
        finish()
    }
}
