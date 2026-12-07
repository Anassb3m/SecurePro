package com.supmti.securepro

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

class CandidatureDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var candidature: Candidature
    private lateinit var roleUtilisateur: String
    private lateinit var emailUtilisateur: String
    private lateinit var tvStatut: TextView
    private lateinit var btnAccepter: MaterialButton
    private lateinit var btnRefuser: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_candidature_detail)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDetailCandidature)
        toolbar.setNavigationOnClickListener { finish() }
        val paddingHautInitial = toolbar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            toolbar.setPadding(toolbar.paddingLeft, paddingHautInitial + bars.top, toolbar.paddingRight, toolbar.paddingBottom)
            view.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)
        roleUtilisateur = Permissions.lireRole(this)
        emailUtilisateur = Permissions.lireEmail(this)
        val id = intent.getLongExtra("CANDIDATURE_ID", -1L)
        val candidatureAutorisee = when (roleUtilisateur) {
            Permissions.ROLE_AGENCE -> dbHelper.getCandidaturesParAgence(emailUtilisateur).firstOrNull { it.id == id }
            Permissions.ROLE_AGENT -> dbHelper.getCandidaturesParAgent(emailUtilisateur).firstOrNull { it.id == id }
            else -> null
        }
        if (candidatureAutorisee == null) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        candidature = candidatureAutorisee
        afficherCandidature()
    }

    private fun afficherCandidature() {
        val offre = dbHelper.getOffreParId(candidature.offreId)
        if (offre == null) {
            finish()
            return
        }

        findViewById<TextView>(R.id.tvNomDetailCandidat).text =
            "${candidature.agentPrenom} ${candidature.agentNom}"
        findViewById<TextView>(R.id.tvMatriculeDetailCandidat).text =
            getString(R.string.format_candidat_matricule, candidature.agentMatricule)
        findViewById<TextView>(R.id.tvSpecialiteDetailCandidat).text =
            getString(R.string.format_candidat_specialite, candidature.agentSpecialite)
        findViewById<TextView>(R.id.tvExperienceDetailCandidat).text =
            getString(R.string.format_candidat_experience, candidature.agentExperience)
        findViewById<TextView>(R.id.tvContactDetailCandidat).text = getString(
            R.string.format_candidat_contact,
            candidature.agentTelephone,
            candidature.agentEmail
        )
        findViewById<TextView>(R.id.tvOffreDetailCandidature).text = candidature.offreIntitule
        findViewById<TextView>(R.id.tvEntrepriseDetailCandidature).text = candidature.entreprise
        findViewById<TextView>(R.id.tvLieuDetailCandidature).text = offre.lieu
        findViewById<TextView>(R.id.tvDateDetailCandidature).text = getString(
            R.string.format_candidature_date,
            candidature.dateCandidature
        )

        tvStatut = findViewById(R.id.tvStatutDetailCandidature)
        btnAccepter = findViewById(R.id.btnAccepterCandidature)
        btnRefuser = findViewById(R.id.btnRefuserCandidature)
        actualiserStatut()
        val gestionAgence = Permissions.estAgence(roleUtilisateur)
        val decisionEnAttente = candidature.statut == StatutCandidature.EN_ATTENTE
        btnAccepter.visibility = if (gestionAgence && decisionEnAttente) View.VISIBLE else View.GONE
        btnRefuser.visibility = if (gestionAgence && decisionEnAttente) View.VISIBLE else View.GONE
        btnAccepter.setOnClickListener { confirmerDecision(StatutCandidature.ACCEPTEE) }
        btnRefuser.setOnClickListener { confirmerDecision(StatutCandidature.REFUSEE) }
    }

    private fun actualiserStatut() {
        val libelle = when (candidature.statut) {
            StatutCandidature.EN_ATTENTE -> getString(R.string.statut_candidature_attente)
            StatutCandidature.ACCEPTEE -> getString(R.string.statut_candidature_acceptee)
            StatutCandidature.REFUSEE -> getString(R.string.statut_candidature_refusee)
        }
        tvStatut.text = getString(R.string.format_candidature_statut, libelle)
    }

    private fun confirmerDecision(statut: StatutCandidature) {
        val message = if (statut == StatutCandidature.ACCEPTEE) {
            R.string.dialog_accepter_candidature
        } else {
            R.string.dialog_refuser_candidature
        }
        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton(R.string.btn_oui) { _, _ ->
                val resultat = dbHelper.mettreAJourStatutCandidature(candidature.id, emailUtilisateur, statut)
                if (resultat > 0) {
                    candidature = candidature.copy(statut = statut)
                    val toast = if (statut == StatutCandidature.ACCEPTEE) {
                        R.string.toast_candidature_acceptee
                    } else {
                        R.string.toast_candidature_refusee
                    }
                    Toast.makeText(this, toast, Toast.LENGTH_SHORT).show()
                    afficherCandidature()
                } else {
                    Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton(R.string.btn_non, null)
            .show()
    }
}