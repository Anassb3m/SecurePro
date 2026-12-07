package com.supmti.securepro

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView

// Écran principal : tableau de bord avec données et droits limités selon le rôle connecté
class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var roleUtilisateur: String
    private lateinit var emailUtilisateur: String
    private lateinit var nomUtilisateur: String

    private lateinit var tvTotalAgents: TextView
    private lateinit var tvAgentsDisponibles: TextView
    private lateinit var tvAgentsAffectes: TextView
    private lateinit var tvOffresPubliees: TextView
    private lateinit var tvLabelStat1: TextView
    private lateinit var tvLabelStat2: TextView
    private lateinit var tvLabelStat3: TextView
    private lateinit var tvLabelStat4: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Configuration de la barre d'outils
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarMain)
        setSupportActionBar(toolbar)

        // Adaptation aux barres système
        val paddingHautInitial = toolbar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            toolbar.setPadding(toolbar.paddingLeft, paddingHautInitial + bars.top, toolbar.paddingRight, toolbar.paddingBottom)
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)
        nomUtilisateur = Permissions.lireNom(this)
        roleUtilisateur = Permissions.lireRole(this)
        emailUtilisateur = Permissions.lireEmail(this)

        // Vérification de session valide
        if (emailUtilisateur.isEmpty()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val tvBonjour = findViewById<TextView>(R.id.tvBonjour)
        tvBonjour.text = getString(R.string.dashboard_bonjour, nomUtilisateur)

        val tvSousTitre = findViewById<TextView>(R.id.tvSousTitreDashboard)
        val tvTitreCarteAgents = findViewById<TextView>(R.id.tvTitreCarteAgents)
        val tvDescCarteAgents = findViewById<TextView>(R.id.tvDescCarteAgents)
        val tvDescCarteOffres = findViewById<TextView>(R.id.tvDescCarteOffres)
        val cardGestionRoles = findViewById<MaterialCardView>(R.id.cardGestionRoles)
        val cardCandidatures = findViewById<MaterialCardView>(R.id.cardCandidatures)
        val tvTitreCarteCandidatures = findViewById<TextView>(R.id.tvTitreCarteCandidatures)
        val tvDescCarteCandidatures = findViewById<TextView>(R.id.tvDescCarteCandidatures)

        // Liaison des compteurs et libellés des 4 cartes
        tvTotalAgents = findViewById(R.id.tvTotalAgents)
        tvAgentsDisponibles = findViewById(R.id.tvAgentsDisponibles)
        tvAgentsAffectes = findViewById(R.id.tvAgentsAffectes)
        tvOffresPubliees = findViewById(R.id.tvOffresPubliees)
        tvLabelStat1 = findViewById(R.id.tvLabelStat1)
        tvLabelStat2 = findViewById(R.id.tvLabelStat2)
        tvLabelStat3 = findViewById(R.id.tvLabelStat3)
        tvLabelStat4 = findViewById(R.id.tvLabelStat4)

        // Adaptation de l'interface selon les permissions du rôle
        when (roleUtilisateur) {
            Permissions.ROLE_ADMIN -> {
                tvSousTitre.setText(R.string.espace_admin)
                cardGestionRoles.visibility = View.VISIBLE
            }
            Permissions.ROLE_AGENCE -> {
                tvSousTitre.setText(R.string.espace_agence)
                tvTitreCarteAgents.setText(R.string.btn_consulter_agents)
                tvDescCarteAgents.setText(R.string.btn_consulter_agents_desc)
                tvDescCarteOffres.setText(R.string.btn_mes_offres_desc)
                cardCandidatures.visibility = View.VISIBLE
                tvTitreCarteCandidatures.setText(R.string.btn_candidatures_agence)
                tvDescCarteCandidatures.setText(R.string.btn_candidatures_agence_desc)
                cardGestionRoles.visibility = View.GONE
            }
            else -> {
                tvSousTitre.setText(R.string.espace_agent)
                tvTitreCarteAgents.setText(R.string.btn_mon_profil)
                tvDescCarteAgents.setText(R.string.btn_mon_profil_desc)
                tvDescCarteOffres.setText(R.string.btn_offres_agent_desc)
                cardCandidatures.visibility = View.VISIBLE
                tvTitreCarteCandidatures.setText(R.string.btn_mes_candidatures)
                tvDescCarteCandidatures.setText(R.string.btn_mes_candidatures_desc)
                cardGestionRoles.visibility = View.GONE
            }
        }

        // Carte 1 : agents (Admin), agents disponibles (Agence) ou profil personnel (Agent)
        findViewById<MaterialCardView>(R.id.cardGererAgents).setOnClickListener {
            if (Permissions.estAgent(roleUtilisateur)) {
                ouvrirProfilAgent(emailUtilisateur, nomUtilisateur)
            } else {
                startActivity(Intent(this, AgentsActivity::class.java))
            }
        }

        // Carte 2 : offres de recrutement (filtrées selon le rôle)
        findViewById<MaterialCardView>(R.id.cardOffresRecrutement).setOnClickListener {
            startActivity(Intent(this, OffresActivity::class.java))
        }

        cardCandidatures.setOnClickListener {
            startActivity(Intent(this, CandidaturesActivity::class.java))
        }

        // Carte 3 : gestion des rôles (Administrateur uniquement)
        cardGestionRoles.setOnClickListener {
            startActivity(Intent(this, UtilisateursActivity::class.java))
        }
    }

    // Ouvre la fiche de l'agent connecté (ou l'écran de création si son profil n'existe pas encore)
    private fun ouvrirProfilAgent(email: String, nomComplet: String) {
        val agent = dbHelper.getAgentParEmail(email)
        if (agent != null) {
            val intent = Intent(this, AgentDetailActivity::class.java)
            intent.putExtra("ID", agent.id)
            startActivity(intent)
        } else {
            val intent = Intent(this, AjoutAgentActivity::class.java)
            intent.putExtra("EMAIL_PREFILL", email)
            intent.putExtra("NOM_PREFILL", nomComplet)
            startActivity(intent)
        }
    }

    // Actualisation des statistiques à chaque retour sur l'écran
    override fun onResume() {
        super.onResume()
        chargerStatistiques()
    }

    // Charge uniquement les indicateurs autorisés pour le compte connecté
    private fun chargerStatistiques() {
        when (roleUtilisateur) {
            Permissions.ROLE_ADMIN -> {
                tvLabelStat1.setText(R.string.stat_total_agents)
                tvLabelStat2.setText(R.string.stat_disponibles)
                tvLabelStat3.setText(R.string.stat_affectes)
                tvLabelStat4.setText(R.string.stat_offres_publiees)

                tvTotalAgents.text = dbHelper.compterAgents().toString()
                tvAgentsDisponibles.text = dbHelper.compterAgentsParStatut(getString(R.string.statut_disponible)).toString()
                tvAgentsAffectes.text = dbHelper.compterAgentsParStatut(getString(R.string.statut_affecte)).toString()
                tvOffresPubliees.text = dbHelper.compterOffresPubliees().toString()
            }
            Permissions.ROLE_AGENCE -> {
                tvLabelStat1.setText(R.string.btn_consulter_agents)
                tvLabelStat2.setText(R.string.stat_mes_offres)
                tvLabelStat3.setText(R.string.stat_mes_publiees)
                tvLabelStat4.setText(R.string.stat_mes_brouillons)

                tvTotalAgents.text = dbHelper.compterAgentsParStatut(getString(R.string.statut_disponible)).toString()
                tvAgentsDisponibles.text = dbHelper.compterOffresParCreateur(emailUtilisateur).toString()
                tvAgentsAffectes.text = dbHelper.compterOffresParCreateurEtStatut(emailUtilisateur, StatutOffre.PUBLIEE).toString()
                tvOffresPubliees.text = dbHelper.compterOffresParCreateurEtStatut(emailUtilisateur, StatutOffre.BROUILLON).toString()
            }
            else -> {
                val monProfil = dbHelper.getAgentParEmail(emailUtilisateur)
                tvLabelStat1.setText(R.string.stat_mon_matricule)
                tvLabelStat2.setText(R.string.stat_mon_statut)
                tvLabelStat3.setText(R.string.stat_mon_experience)
                tvLabelStat4.setText(R.string.stat_offres_publiees)

                tvTotalAgents.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                tvAgentsDisponibles.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                tvAgentsAffectes.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)

                tvTotalAgents.text = monProfil?.matricule ?: getString(R.string.valeur_vide)
                tvAgentsDisponibles.text = monProfil?.statut ?: getString(R.string.statut_a_completer)
                tvAgentsAffectes.text = if (monProfil != null) {
                    getString(R.string.format_experience, monProfil.experience)
                } else {
                    getString(R.string.valeur_vide)
                }
                tvOffresPubliees.text = dbHelper.compterOffresPubliees().toString()
            }
        }
    }

    // Affichage du menu de la barre d'outils
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    // Gestion du clic sur "Déconnexion"
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_deconnexion) {
            val prefs = getSharedPreferences("SecureProPrefs", MODE_PRIVATE)
            prefs.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}