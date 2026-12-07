package com.supmti.securepro

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

// Écran réservé à l'Administrateur pour gérer les rôles et accès des comptes
class UtilisateursActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: UtilisateurAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Contrôle strict de permission : réservé uniquement à l'Administrateur
        val role = Permissions.lireRole(this)
        if (!Permissions.peutGererRoles(role)) {
            Toast.makeText(this, R.string.acces_refuse, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContentView(R.layout.activity_utilisateurs)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarUtilisateurs)
        toolbar.setNavigationOnClickListener { finish() }

        val paddingHautInitial = toolbar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            toolbar.setPadding(toolbar.paddingLeft, paddingHautInitial + bars.top, toolbar.paddingRight, toolbar.paddingBottom)
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)
        val emailCourant = Permissions.lireEmail(this)

        val rvUtilisateurs = findViewById<RecyclerView>(R.id.rvUtilisateurs)
        rvUtilisateurs.layoutManager = LinearLayoutManager(this)
        adapter = UtilisateurAdapter(
            utilisateurs = emptyList(),
            emailCourant = emailCourant,
            onChangerRoleClick = { utilisateur -> ouvrirDialogueRole(utilisateur) },
            onSupprimerClick = { utilisateur -> confirmerSuppression(utilisateur) }
        )
        rvUtilisateurs.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        chargerUtilisateurs()
    }

    private fun chargerUtilisateurs() {
        adapter.mettreAJour(dbHelper.getTousLesUtilisateurs())
    }

    // Permet à l'Administrateur d'attribuer un nouveau rôle à un compte
    private fun ouvrirDialogueRole(utilisateur: Utilisateur) {
        val roles = arrayOf(Permissions.ROLE_AGENT, Permissions.ROLE_AGENCE, Permissions.ROLE_ADMIN)
        val indexActuel = roles.indexOf(utilisateur.role).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_changer_role_titre, utilisateur.nom))
            .setSingleChoiceItems(roles, indexActuel) { dialog, choix ->
                dbHelper.modifierRoleUtilisateur(utilisateur.id, roles[choix])
                Toast.makeText(this, R.string.toast_role_modifie, Toast.LENGTH_SHORT).show()
                chargerUtilisateurs()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.btn_annuler, null)
            .show()
    }

    // Confirmation avant suppression d'un compte utilisateur
    private fun confirmerSuppression(utilisateur: Utilisateur) {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_supprimer_utilisateur_titre)
            .setMessage(R.string.dialog_supprimer_utilisateur_message)
            .setPositiveButton(R.string.btn_oui) { _, _ ->
                dbHelper.supprimerUtilisateur(utilisateur.id)
                Toast.makeText(this, R.string.toast_utilisateur_supprime, Toast.LENGTH_SHORT).show()
                chargerUtilisateurs()
            }
            .setNegativeButton(R.string.btn_non, null)
            .show()
    }
}
