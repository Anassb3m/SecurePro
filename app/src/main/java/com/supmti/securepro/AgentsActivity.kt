package com.supmti.securepro

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

// Écran affichant la liste des agents (tous pour l'Admin, disponibles uniquement pour l'Agence)
class AgentsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: AgentAdapter
    private lateinit var etRechercheAgent: EditText
    private lateinit var tvAucunAgent: TextView
    private var roleUtilisateur: String = Permissions.ROLE_AGENT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Contrôle de permission : un Agent ne peut pas parcourir la liste des autres agents
        roleUtilisateur = Permissions.lireRole(this)
        if (!Permissions.peutVoirListeAgents(roleUtilisateur)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_agents)

        // Barre d'outils avec bouton retour
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarAgents)
        toolbar.setNavigationOnClickListener { finish() }
        if (Permissions.estAgence(roleUtilisateur)) {
            toolbar.setTitle(R.string.btn_consulter_agents)
        }

        // Adaptation aux barres système
        val paddingHautInitial = toolbar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            toolbar.setPadding(toolbar.paddingLeft, paddingHautInitial + bars.top, toolbar.paddingRight, toolbar.paddingBottom)
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)
        etRechercheAgent = findViewById(R.id.etRechercheAgent)
        tvAucunAgent = findViewById(R.id.tvAucunAgent)

        // Configuration du RecyclerView
        val rvAgents = findViewById<RecyclerView>(R.id.rvAgents)
        rvAgents.layoutManager = LinearLayoutManager(this)
        adapter = AgentAdapter(emptyList()) { agent ->
            val intent = Intent(this, AgentDetailActivity::class.java)
            intent.putExtra("ID", agent.id)
            startActivity(intent)
        }
        rvAgents.adapter = adapter

        // Filtrage en direct lors de la saisie dans la barre de recherche
        etRechercheAgent.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                chargerAgents()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Bouton flottant "+" réservé à l'Administrateur
        val fabAjouterAgent = findViewById<FloatingActionButton>(R.id.fabAjouterAgent)
        if (!Permissions.peutAjouterAgent(roleUtilisateur)) {
            fabAjouterAgent.visibility = View.GONE
        }
        fabAjouterAgent.setOnClickListener {
            startActivity(Intent(this, AjoutAgentActivity::class.java))
        }
    }

    // Rechargement automatique de la liste à chaque retour sur l'écran
    override fun onResume() {
        super.onResume()
        chargerAgents()
    }

    // Interroge SQLite selon les droits du rôle (tous ou uniquement disponibles)
    private fun chargerAgents() {
        val recherche = etRechercheAgent.text.toString()
        val liste = if (Permissions.estAdmin(roleUtilisateur)) {
            dbHelper.rechercherAgents(recherche)
        } else {
            dbHelper.rechercherAgentsDisponibles(recherche)
        }
        adapter.mettreAJour(liste)
        tvAucunAgent.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
    }
}
