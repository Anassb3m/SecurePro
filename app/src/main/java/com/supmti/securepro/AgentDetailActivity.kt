package com.supmti.securepro

import android.content.Intent
import android.net.Uri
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

// Écran affichant les détails d'un agent et ses actions selon les permissions du rôle
class AgentDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var agentId: Long = -1L
    private var agentCourant: Agent? = null
    private lateinit var roleUtilisateur: String
    private lateinit var emailUtilisateur: String

    private lateinit var tvDetailInitiales: TextView
    private lateinit var tvDetailNom: TextView
    private lateinit var tvDetailMatricule: TextView
    private lateinit var tvDetailStatut: TextView
    private lateinit var tvDetailTelephone: TextView
    private lateinit var tvDetailEmail: TextView
    private lateinit var tvDetailVille: TextView
    private lateinit var tvDetailSpecialite: TextView
    private lateinit var tvDetailExperience: TextView
    private lateinit var btnAppeler: MaterialButton
    private lateinit var btnMessage: MaterialButton
    private lateinit var btnModifierProfil: MaterialButton
    private lateinit var btnSupprimerAgent: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agent_detail)

        // Barre d'outils avec bouton retour
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDetailAgent)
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
        agentId = intent.getLongExtra("ID", -1L)
        roleUtilisateur = Permissions.lireRole(this)
        emailUtilisateur = Permissions.lireEmail(this)

        // Contrôle immédiat d'existence et de permission dès l'ouverture
        val agentInitial = dbHelper.getAgentParId(agentId)
        if (agentInitial == null) {
            Toast.makeText(this, R.string.erreur_chargement, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        if (!Permissions.peutVoirFicheAgent(roleUtilisateur, emailUtilisateur, agentInitial)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Liaison des vues de texte
        tvDetailInitiales = findViewById(R.id.tvDetailInitiales)
        tvDetailNom = findViewById(R.id.tvDetailNom)
        tvDetailMatricule = findViewById(R.id.tvDetailMatricule)
        tvDetailStatut = findViewById(R.id.tvDetailStatut)
        tvDetailTelephone = findViewById(R.id.tvDetailTelephone)
        tvDetailEmail = findViewById(R.id.tvDetailEmail)
        tvDetailVille = findViewById(R.id.tvDetailVille)
        tvDetailSpecialite = findViewById(R.id.tvDetailSpecialite)
        tvDetailExperience = findViewById(R.id.tvDetailExperience)

        btnAppeler = findViewById(R.id.btnAppeler)
        btnMessage = findViewById(R.id.btnMessage)
        btnModifierProfil = findViewById(R.id.btnModifierProfil)
        btnSupprimerAgent = findViewById(R.id.btnSupprimerAgent)

        // Bouton Appeler (Intent implicite ACTION_DIAL)
        btnAppeler.setOnClickListener {
            val agent = agentCourant ?: return@setOnClickListener
            if (!Permissions.peutContacterAgent(roleUtilisateur)) return@setOnClickListener
            val intentAppel = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${agent.telephone}"))
            startActivity(intentAppel)
        }

        // Bouton Message (Intent implicite ACTION_SENDTO)
        btnMessage.setOnClickListener {
            val agent = agentCourant ?: return@setOnClickListener
            if (!Permissions.peutContacterAgent(roleUtilisateur)) return@setOnClickListener
            val intentSms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${agent.telephone}"))
            startActivity(intentSms)
        }

        // Bouton Modifier le profil
        btnModifierProfil.setOnClickListener {
            val agent = agentCourant ?: return@setOnClickListener
            if (!Permissions.peutModifierAgent(roleUtilisateur, emailUtilisateur, agent)) {
                Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intentModif = Intent(this, AjoutAgentActivity::class.java)
            intentModif.putExtra("ID", agentId)
            startActivity(intentModif)
        }

        // Bouton Supprimer avec confirmation par AlertDialog
        btnSupprimerAgent.setOnClickListener {
            if (!Permissions.peutSupprimerAgent(roleUtilisateur)) {
                Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            confirmerSuppression()
        }
    }

    // Recharge les infos à chaque retour (utile après une modification)
    override fun onResume() {
        super.onResume()
        chargerAgent()
    }

    // Charge l'agent depuis SQLite et vérifie le droit de consultation
    private fun chargerAgent() {
        val agent = dbHelper.getAgentParId(agentId)
        if (agent == null) {
            Toast.makeText(this, R.string.erreur_chargement, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Contrôle strict d'accès : un Agent ne voit que sa fiche, une Agence que les disponibles
        if (!Permissions.peutVoirFicheAgent(roleUtilisateur, emailUtilisateur, agent)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        agentCourant = agent

        // Adaptation des boutons visibles selon les permissions
        btnAppeler.visibility = if (Permissions.peutContacterAgent(roleUtilisateur)) View.VISIBLE else View.GONE
        btnMessage.visibility = if (Permissions.peutContacterAgent(roleUtilisateur)) View.VISIBLE else View.GONE
        btnModifierProfil.visibility = if (Permissions.peutModifierAgent(roleUtilisateur, emailUtilisateur, agent)) View.VISIBLE else View.GONE
        btnSupprimerAgent.visibility = if (Permissions.peutSupprimerAgent(roleUtilisateur)) View.VISIBLE else View.GONE

        tvDetailInitiales.text = AgentAdapter.extraireInitiales(agent.prenom, agent.nom)
        tvDetailNom.text = "${agent.prenom} ${agent.nom}"
        tvDetailMatricule.text = agent.matricule
        AgentAdapter.appliquerStyleStatut(tvDetailStatut, agent.statut)

        tvDetailTelephone.text = agent.telephone
        tvDetailEmail.text = agent.email
        tvDetailVille.text = agent.ville
        tvDetailSpecialite.text = agent.specialite
        tvDetailExperience.text = if (agent.experience <= 1) {
            getString(R.string.format_experience_un, agent.experience)
        } else {
            getString(R.string.format_experience, agent.experience)
        }
    }

    // Affiche une boîte de dialogue de confirmation avant suppression
    private fun confirmerSuppression() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_supprimer_agent_titre)
            .setMessage(R.string.dialog_supprimer_agent_message)
            .setPositiveButton(R.string.btn_oui) { _, _ ->
                dbHelper.supprimerAgent(agentId)
                Toast.makeText(this, R.string.toast_agent_supprime, Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton(R.string.btn_non, null)
            .show()
    }
}
