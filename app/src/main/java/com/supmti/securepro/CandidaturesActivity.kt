package com.supmti.securepro

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class CandidaturesActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: CandidatureAdapter
    private lateinit var tvAucuneCandidature: TextView
    private lateinit var roleUtilisateur: String
    private lateinit var emailUtilisateur: String
    private var modeAgence = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_candidatures)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarCandidatures)
        toolbar.setNavigationOnClickListener { finish() }
        val paddingHautInitial = toolbar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            toolbar.setPadding(toolbar.paddingLeft, paddingHautInitial + bars.top, toolbar.paddingRight, toolbar.paddingBottom)
            view.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        roleUtilisateur = Permissions.lireRole(this)
        emailUtilisateur = Permissions.lireEmail(this)
        modeAgence = Permissions.estAgence(roleUtilisateur)
        if (!modeAgence && !Permissions.estAgent(roleUtilisateur)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        toolbar.setTitle(if (modeAgence) R.string.titre_candidatures_agence else R.string.titre_mes_candidatures)
        dbHelper = DatabaseHelper(this)
        tvAucuneCandidature = findViewById(R.id.tvAucuneCandidature)
        adapter = CandidatureAdapter(emptyList(), modeAgence) { candidature ->
            startActivity(Intent(this, CandidatureDetailActivity::class.java)
                .putExtra("CANDIDATURE_ID", candidature.id))
        }
        findViewById<RecyclerView>(R.id.rvCandidatures).apply {
            layoutManager = LinearLayoutManager(this@CandidaturesActivity)
            adapter = this@CandidaturesActivity.adapter
        }
    }

    override fun onResume() {
        super.onResume()
        if (::dbHelper.isInitialized) chargerCandidatures()
    }

    private fun chargerCandidatures() {
        val candidatures = if (modeAgence) {
            dbHelper.getCandidaturesParAgence(emailUtilisateur)
        } else {
            dbHelper.getCandidaturesParAgent(emailUtilisateur)
        }
        adapter.mettreAJour(candidatures)
        tvAucuneCandidature.setText(
            if (modeAgence) R.string.aucune_candidature_agence else R.string.aucune_candidature_agent
        )
        tvAucuneCandidature.visibility = if (candidatures.isEmpty()) View.VISIBLE else View.GONE
    }
}