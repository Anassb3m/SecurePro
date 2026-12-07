package com.supmti.securepro

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

// Écran de connexion (Administrateur, Agence ou Agent)
class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Adaptation de l'en-tête aux barres système
        val entete = findViewById<View>(R.id.enteteLogin)
        val paddingHautInitial = entete.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            entete.setPadding(entete.paddingLeft, paddingHautInitial + bars.top, entete.paddingRight, entete.paddingBottom)
            v.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)

        // Récupération des vues du formulaire
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etMotDePasse = findViewById<EditText>(R.id.etMotDePasse)
        val cbResterConnecte = findViewById<CheckBox>(R.id.cbResterConnecte)
        val btnSeConnecter = findViewById<MaterialButton>(R.id.btnSeConnecter)
        val btnAllerInscription = findViewById<MaterialButton>(R.id.btnAllerInscription)

        // Ouverture de l'écran d'inscription
        btnAllerInscription.setOnClickListener {
            startActivity(Intent(this, InscriptionActivity::class.java))
        }

        // Vérification et connexion au clic sur le bouton
        btnSeConnecter.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val motDePasse = etMotDePasse.text.toString().trim()

            // Contrôle des champs vides
            var valide = true
            if (email.isEmpty()) {
                etEmail.error = getString(R.string.champ_obligatoire)
                valide = false
            }
            if (motDePasse.isEmpty()) {
                etMotDePasse.error = getString(R.string.champ_obligatoire)
                valide = false
            }
            if (!valide) return@setOnClickListener

            // Vérification dans SQLite
            val utilisateur = dbHelper.verifierConnexion(email, motDePasse)
            if (utilisateur == null) {
                Toast.makeText(this, R.string.login_erreur_identifiants, Toast.LENGTH_SHORT).show()
            } else {
                // Sauvegarde du nom, rôle, e-mail et de l'option "Rester connecté"
                val prefs = getSharedPreferences("SecureProPrefs", MODE_PRIVATE)
                prefs.edit()
                    .putBoolean("rester_connecte", cbResterConnecte.isChecked)
                    .putString("nom_admin", utilisateur.nom)
                    .putString("role_utilisateur", utilisateur.role)
                    .putString("email_utilisateur", utilisateur.email)
                    .apply()

                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }
}
