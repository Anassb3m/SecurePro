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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

// Écran affichant les offres de recrutement filtrées selon le rôle et le compte connecté
class OffresActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: OffreAdapter
    private lateinit var tvAucuneOffre: TextView
    private lateinit var roleUtilisateur: String
    private lateinit var emailUtilisateur: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_offres)

        // Barre d'outils avec bouton retour
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarOffres)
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
        tvAucuneOffre = findViewById(R.id.tvAucuneOffre)

        roleUtilisateur = Permissions.lireRole(this)
        emailUtilisateur = Permissions.lireEmail(this)
        val peutPublier = Permissions.peutPublierOffre(roleUtilisateur)

        // Configuration du RecyclerView (suppression interdite pour un Agent)
        val rvOffres = findViewById<RecyclerView>(R.id.rvOffres)
        rvOffres.layoutManager = LinearLayoutManager(this)
        adapter = OffreAdapter(
            emptyList(),
            peutSupprimer = peutPublier,
            onSupprimerClick = ::confirmerSuppression,
            onOffreClick = { offre ->
                startActivity(Intent(this, OffreDetailActivity::class.java).putExtra("OFFRE_ID", offre.id))
            }
        )
        rvOffres.adapter = adapter

        // Bouton flottant "+" pour publier une offre (Admin et Agence uniquement)
        val fabAjouterOffre = findViewById<FloatingActionButton>(R.id.fabAjouterOffre)
        if (!peutPublier) {
            fabAjouterOffre.visibility = View.GONE
        }
        fabAjouterOffre.setOnClickListener {
            startActivity(Intent(this, PublierOffreActivity::class.java))
        }
    }

    // Rechargement automatique de la liste à chaque retour sur l'écran
    override fun onResume() {
        super.onResume()
        chargerOffres()
    }

    // Charge uniquement les offres autorisées pour ce compte et ce rôle
    private fun chargerOffres() {
        val liste = when (roleUtilisateur) {
            Permissions.ROLE_ADMIN -> dbHelper.getToutesLesOffres()
            Permissions.ROLE_AGENCE -> dbHelper.getOffresParCreateur(emailUtilisateur)
            else -> dbHelper.getOffresPubliees()
        }
        adapter.mettreAJour(liste)
        tvAucuneOffre.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
    }

    // Boîte de dialogue de confirmation avant suppression d'une offre
    private fun confirmerSuppression(offre: Offre) {
        if (!Permissions.peutSupprimerOffre(roleUtilisateur, emailUtilisateur, offre)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_supprimer_offre_titre)
            .setMessage(R.string.dialog_supprimer_offre_message)
            .setPositiveButton(R.string.btn_oui) { _, _ ->
                dbHelper.supprimerOffre(offre.id)
                Toast.makeText(this, R.string.toast_offre_supprimee, Toast.LENGTH_SHORT).show()
                chargerOffres()
            }
            .setNegativeButton(R.string.btn_non, null)
            .show()
    }
}
