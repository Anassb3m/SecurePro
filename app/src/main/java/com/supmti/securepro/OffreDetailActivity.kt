package com.supmti.securepro

import android.content.Intent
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

class OffreDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var offre: Offre
    private lateinit var roleUtilisateur: String
    private lateinit var emailUtilisateur: String
    private lateinit var btnPostuler: MaterialButton
    private lateinit var tvStatutCandidature: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_offre_detail)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDetailOffre)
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
        val offreId = intent.getLongExtra("OFFRE_ID", -1L)
        val offreChargee = dbHelper.getOffreParId(offreId)
        if (offreChargee == null || !peutConsulter(offreChargee)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        offre = offreChargee

        findViewById<TextView>(R.id.tvDetailIntituleOffre).text = offre.intitule
        findViewById<TextView>(R.id.tvDetailEntrepriseOffre).text = offre.entreprise
        findViewById<TextView>(R.id.tvDetailLieuOffre).text = offre.lieu
        findViewById<TextView>(R.id.tvDetailSpecialiteOffre).text = offre.specialite
        findViewById<TextView>(R.id.tvDetailConditionsOffre).text = getString(
            R.string.format_offre_conditions,
            offre.typeContrat,
            offre.regime
        )
        findViewById<TextView>(R.id.tvDetailRemunerationOffre).text = getString(
            R.string.format_salaire,
            offre.salaireMin,
            offre.salaireMax
        )
        findViewById<TextView>(R.id.tvDetailDateOffre).text = offre.datePriseFonction
        findViewById<TextView>(R.id.tvDetailPostesOffre).text = getString(R.string.format_postes, offre.nombrePostes)
        findViewById<TextView>(R.id.tvDetailExigencesOffre).text = offre.exigences.ifBlank {
            getString(R.string.valeur_aucune)
        }

        btnPostuler = findViewById(R.id.btnPostuler)
        tvStatutCandidature = findViewById(R.id.tvStatutCandidature)
        btnPostuler.visibility = if (Permissions.estAgent(roleUtilisateur)) View.VISIBLE else View.GONE
        btnPostuler.setOnClickListener { traiterClicPostuler() }
    }

    override fun onResume() {
        super.onResume()
        if (::offre.isInitialized && ::btnPostuler.isInitialized) {
            actualiserEtatCandidature()
        }
    }

    private fun peutConsulter(offre: Offre): Boolean {
        return when (roleUtilisateur) {
            Permissions.ROLE_ADMIN -> true
            Permissions.ROLE_AGENCE -> offre.creeParEmail.equals(emailUtilisateur, ignoreCase = true)
            Permissions.ROLE_AGENT -> offre.statut == StatutOffre.PUBLIEE
            else -> false
        }
    }

    private fun actualiserEtatCandidature() {
        val candidature = dbHelper.getCandidaturePourOffre(offre.id, emailUtilisateur)
        if (candidature != null) {
            btnPostuler.isEnabled = false
            btnPostuler.text = getString(R.string.toast_candidature_deja_envoyee)
            tvStatutCandidature.visibility = View.VISIBLE
            tvStatutCandidature.text = getString(
                R.string.format_candidature_statut,
                libelleStatut(candidature.statut)
            )
            return
        }

        tvStatutCandidature.visibility = View.GONE
        btnPostuler.isEnabled = true
        btnPostuler.text = if (dbHelper.getAgentParEmail(emailUtilisateur) == null) {
            getString(R.string.btn_completer_profil)
        } else {
            getString(R.string.btn_postuler)
        }
    }

    private fun traiterClicPostuler() {
        if (dbHelper.getAgentParEmail(emailUtilisateur) == null) {
            startActivity(Intent(this, AjoutAgentActivity::class.java).apply {
                putExtra("EMAIL_PREFILL", emailUtilisateur)
                putExtra("NOM_PREFILL", Permissions.lireNom(this@OffreDetailActivity))
            })
            return
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_postuler_titre)
            .setMessage(getString(R.string.dialog_postuler_message, offre.intitule))
            .setPositiveButton(R.string.btn_postuler) { _, _ ->
                val resultat = dbHelper.postuler(offre.id, emailUtilisateur)
                if (resultat > 0) {
                    Toast.makeText(this, R.string.toast_candidature_envoyee, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.toast_candidature_deja_envoyee, Toast.LENGTH_SHORT).show()
                }
                actualiserEtatCandidature()
            }
            .setNegativeButton(R.string.btn_non, null)
            .show()
    }

    private fun libelleStatut(statut: StatutCandidature): String {
        return when (statut) {
            StatutCandidature.EN_ATTENTE -> getString(R.string.statut_candidature_attente)
            StatutCandidature.ACCEPTEE -> getString(R.string.statut_candidature_acceptee)
            StatutCandidature.REFUSEE -> getString(R.string.statut_candidature_refusee)
        }
    }
}