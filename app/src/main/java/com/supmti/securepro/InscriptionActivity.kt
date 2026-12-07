package com.supmti.securepro

import android.os.Bundle
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

// Écran d'inscription permettant de créer un compte Administrateur, Agence ou Agent
class InscriptionActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inscription)

        // Barre d'outils avec bouton retour
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarInscription)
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

        val etNom = findViewById<EditText>(R.id.etNomInscription)
        val etEmail = findViewById<EditText>(R.id.etEmailInscription)
        val etMotDePasse = findViewById<EditText>(R.id.etMotDePasseInscription)
        val rgRole = findViewById<RadioGroup>(R.id.rgRoleInscription)
        val btnCreerCompte = findViewById<MaterialButton>(R.id.btnCreerCompte)

        btnCreerCompte.setOnClickListener {
            val nom = etNom.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val motDePasse = etMotDePasse.text.toString().trim()

            // Validation des champs obligatoires
            var valide = true
            if (nom.isEmpty()) {
                etNom.error = getString(R.string.champ_obligatoire)
                valide = false
            }
            if (email.isEmpty()) {
                etEmail.error = getString(R.string.champ_obligatoire)
                valide = false
            }
            if (motDePasse.isEmpty()) {
                etMotDePasse.error = getString(R.string.champ_obligatoire)
                valide = false
            }
            if (!valide) return@setOnClickListener

            // Vérification que l'e-mail n'existe pas déjà
            if (dbHelper.emailExiste(email)) {
                etEmail.error = getString(R.string.erreur_email_existe)
                return@setOnClickListener
            }

            // Lecture du rôle sélectionné (seuls Agent et Agence sont ouverts à l'inscription)
            val roleChoisi = when (rgRole.checkedRadioButtonId) {
                R.id.rbRoleAgence -> Permissions.ROLE_AGENCE
                else -> Permissions.ROLE_AGENT
            }

            dbHelper.ajouterUtilisateur(
                Utilisateur(
                    nom = nom,
                    email = email,
                    motDePasse = motDePasse,
                    role = roleChoisi
                )
            )

            Toast.makeText(this, R.string.toast_compte_cree, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
